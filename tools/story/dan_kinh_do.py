"""Dân nền Kinh đô Bạch Thành (48 người kd_), lời nói theo khu và 9 điểm thú nuôi trong thành."""

_SKINS = ('dan_anh', 'dan_ba', 'dan_banh', 'dan_co', 'dan_cu', 'alba', 'anders', 'bernd', 'berta', 'corin')
_TEN_NAM = ('Binh', 'Cường', 'Dũng', 'Đức', 'Hải', 'Hiếu', 'Hùng', 'Khang', 'Khôi', 'Lâm', 'Long', 'Minh', 'Nam', 'Nghĩa', 'Nhân', 'Phong', 'Phúc', 'Quân', 'Quang', 'Sơn', 'Tài', 'Thắng', 'Thành', 'Thiện')
_TEN_NU = ('An', 'Chi', 'Diễm', 'Diệp', 'Hà', 'Hạnh', 'Hoa', 'Hương', 'Lan', 'Linh', 'Mai', 'My', 'Nga', 'Ngọc', 'Nhi', 'Oanh', 'Phương', 'Quỳnh', 'Tâm', 'Thảo', 'Thu', 'Trang', 'Trinh', 'Vy')

# 3 nhóm mốc theo 3 khu: Hạ Thành (bậc 1), Trung Thành (bậc 2), Đỉnh Đồi (bậc 3)
_HA = ('cho_loi', 'cho_dao1', 'cho_dao2', 'cho_tuan', 'dau_truong', 'tram_truong', 'ren_lon', 'grimma_cho')
_TRUNG = ('nt_quang', 'nt_tre', 'nt_cua', 'nt_rao', 'nt_ban', 'nt_tay', 'hv_san', 'san_khau')
_DINH = ('bt_plaza', 'bt_flower', 'bt_cloth', 'bt_kids', 'bt_bard', 'bt_smithy', 'vuon_ho', 'vuon_ban')

_NGHE = (
    ('Thương nhân', 'hips'), ('Thợ khuân vác', 'work'), ('Người đi chợ', 'stand'), ('Thợ đá', 'work'),
    ('Học đồ', 'read'), ('Thợ may', 'work'), ('Lính tuần', 'stand'), ('Nhạc công phố', 'stand'),
    ('Người bán hoa', 'hips'), ('Thư lại', 'read'), ('Thợ bánh', 'work'), ('Khách bộ hành', 'stand'),
)

def _them_dan():
    khu_ds = (('Hạ Thành', _HA), ('Trung Thành', _TRUNG), ('Đỉnh Đồi', _DINH))
    idx = 0
    for khu_i, (khu_ten, mocs) in enumerate(khu_ds):
        for j in range(16):  # 16 người mỗi khu = 48 người kd_
            idx += 1
            nu = (idx % 2 == 0)
            ten = _TEN_NU[(idx // 2 - 1) % len(_TEN_NU)] if nu else _TEN_NAM[(idx // 2) % len(_TEN_NAM)]
            nghe, pose = _NGHE[(idx + khu_i * 3) % len(_NGHE)]
            a1 = mocs[j % len(mocs)]
            a2 = mocs[(j + 3) % len(mocs)]
            a3 = mocs[(j + 5) % len(mocs)]
            stations = [
                dict(at=a1, pose=pose, t=[0, 6000]),
                dict(at=a2, pose='stand', t=[6000, 12000]),
                dict(at=a3, pose='hips', t=[12000, 24000]),
            ]
            npc(f'kd_{idx:02d}', ten, f'{nghe} · {khu_ten}', stations, slim=nu, skin=_SKINS[idx % len(_SKINS)])

_them_dan()

# Lời nói đời thường theo 3 khu
CHAT['solo'].extend([
    'Hôm nay hàng từ Bến Liễu về trễ nửa buổi.',
    'Trời quang thế này mà trên đồi vẫn có gió lạnh.',
    'Ai đi Chợ Đá Trắng nhớ ghé sạp vải mới mở nhé.',
    'Chuông Sảnh Trắng sáng nay đổ đủ ba hồi rồi.',
    'Mấy bậc thang lên Trung Thành đi quen cũng đỡ mỏi.',
    'Nghe bảo tối nay Nhà Hát có vở mới, đông lắm.',
])

# 9 điểm thú nuôi / chim bồ câu trong thành
for _at, _kind in (
    ('bt_plaza', 'cat'), ('bt_flower', 'cat'), ('vuon_ho', 'cat'),
    ('nt_quang', 'cat'), ('nt_ban', 'dog'), ('hv_san', 'cat'),
    ('cho_loi', 'cat'), ('tram_truong', 'horse'), ('dau_truong', 'dog'),
):
    HERD.append(dict(at=_at, kind=_kind, count=1, radius=8))
