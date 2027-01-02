"""Làm mượt địa hình lục địa: xóa nhiễu 1-2 khối lồi/lõm, giữ sắc nét vách đá và bờ sông, thu gọn đốm cover rời rạc."""
import numpy as np
from scipy import ndimage as nd
from regions import SEA


def smooth_float(H, cliff, river, dr, land):
    """Làm mượt độ cao liên tục ở vùng đồng bằng và đồi thoai thoải; giữ nguyên vách đá cứng, lòng sông và đường đã gọt."""
    H = H.astype(np.float32, copy=False)
    gentle = (
        np.clip(1.0 - cliff * 2.4, 0.0, 1.0)
        * np.clip((river - 3.0) / 8.0, 0.0, 1.0)
        * np.clip((dr - 2.0) / 6.0, 0.0, 1.0)
        * np.clip((land - 6.0) / 14.0, 0.0, 1.0)
    ).astype(np.float32)
    # Làm mượt hai tầng: xóa gợn sóng 4-8 khối ở đồng cỏ nhưng giữ đúng dáng đồi lớn.
    S = nd.gaussian_filter(H, 2.2)
    return (H * (1.0 - gentle) + S * gentle).astype(np.float32)


def clean_bumps(IH, cliff, river, land, passes=4):
    """Khử triệt để các ô lồi hoặc lõm 1-2 khối cô lập trên lưới nguyên, không đụng vách đá dựng đứng hay lòng sông."""
    out = IH.astype(np.int16, copy=True)
    # Vùng được làm sạch: đất liền trên mực nước biển, cách bờ sông >= 3.5 ô, không phải vách đá quá gắt.
    mask = (land > 4.0) & (river >= 3.5) & (out >= SEA + 1) & (cliff < 0.55)

    # Bước 1: Lọc hình thái nhẹ (opening + closing 5x5) chỉ áp dụng trong phạm vi lệch tối đa +-1 khối
    # để gạt sạch mô đất 1-2 khối và lấp hố 1-2 khối trên đồng cỏ/đồi nhẹ.
    gentle = mask & (cliff < 0.35)
    opened = nd.grey_opening(out, size=5)
    closed = nd.grey_closing(opened, size=5)
    morph = np.where(gentle & (np.abs(closed - out) <= 1), closed, out).astype(np.int16)
    out = morph

    # Bước 2: Lặp loại bỏ mọi điểm lồi/lõm cô lập 1x1 hoặc 2x1 so với 8 hàng xóm.
    # Một ô bị coi là lồi (hoặc lõm) nếu >= 6/8 hàng xóm thấp hơn (hoặc cao hơn) nó, hoặc 3/4 hàng xóm chính đều khác.
    h, w = out.shape
    inner = mask[1:-1, 1:-1]
    for _ in range(passes):
        c = out[1:-1, 1:-1]
        n = out[:-2, 1:-1]
        s = out[2:, 1:-1]
        w_ = out[1:-1, :-2]
        e = out[1:-1, 2:]
        nw = out[:-2, :-2]
        ne = out[:-2, 2:]
        sw = out[2:, :-2]
        se = out[2:, 2:]

        lower4 = (n < c).astype(np.uint8) + (s < c).astype(np.uint8) + (w_ < c).astype(np.uint8) + (e < c).astype(np.uint8)
        higher4 = (n > c).astype(np.uint8) + (s > c).astype(np.uint8) + (w_ > c).astype(np.uint8) + (e > c).astype(np.uint8)
        lower8 = lower4 + (nw < c).astype(np.uint8) + (ne < c).astype(np.uint8) + (sw < c).astype(np.uint8) + (se < c).astype(np.uint8)
        higher8 = higher4 + (nw > c).astype(np.uint8) + (ne > c).astype(np.uint8) + (sw > c).astype(np.uint8) + (se > c).astype(np.uint8)

        # Chỉ sửa các mấu lồi/lõm nhẹ (chênh 1 khối so với hàng xóm) để tránh bào mòn đỉnh núi nhọn.
        max_n4 = np.maximum(np.maximum(n, s), np.maximum(w_, e))
        min_n4 = np.minimum(np.minimum(n, s), np.minimum(w_, e))

        bump = inner & ((lower4 >= 3) | (lower8 >= 6)) & (c - min_n4 <= 2) & (c - max_n4 <= 1)
        pit = inner & ((higher4 >= 3) | (higher8 >= 6)) & (max_n4 - c <= 2) & (min_n4 - c <= 1)

        if not (bump.any() or pit.any()):
            break
        nxt = c.copy()
        nxt[bump] -= 1
        nxt[pit] += 1
        out[1:-1, 1:-1] = nxt

    return out


def clean_cover(cov, land, river, IH, min_patch=10):
    """Bỏ các đốm đá/sỏi rời rạc quá nhỏ trên đồng cỏ để mặt đất không bị lấm tấm ngẫu nhiên."""
    out = cov.copy()
    # Chỉ lọc mảng đất liền khô (không đụng đáy sông/biển)
    dry = (land > 4.0) & (river > 3.0) & (IH >= SEA)
    # Lọc median 7x7 nhẹ hơn trên mảng đất khô giúp đường viền đá/sỏi gom cụm tự nhiên
    med = nd.median_filter(out, size=7)
    out = np.where(dry & (out != 0) & (med == 0), 0, out)
    # Xóa nốt các cụm nhỏ hơn min_patch ô trên đất khô
    nz = dry & (out != 0)
    if nz.any():
        lbl, n = nd.label(nz)
        if n > 0:
            sizes = np.bincount(lbl.ravel())
            small = sizes < min_patch
            small[0] = False
            out[small[lbl]] = 0
    return out
