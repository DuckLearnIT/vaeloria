"""Chỗ để dữ liệu trung gian (map.npz, roads.json, erode.so, ảnh xem thử). Mặc định là .work ở gốc repo, đổi bằng biến môi trường VAELORIA_WORK."""
import os
WORK = os.path.abspath(os.environ.get('VAELORIA_WORK', os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../.work')))
os.makedirs(WORK, exist_ok=True)
