# Nguồn hoạt ảnh V4

`source/` chứa ảnh gốc và prompt. `metadata/source-measurements.json` ghi tọa độ cắt đã đo. `base/` giữ cấu hình thời gian của các phiên bản trước và các frame Light 2/Light 3 cần để tái xuất đúng ba nhân vật.

Chạy `python tools/asset-pipeline/PrepareV4Runtime.py` từ gốc project để tái xuất Phan Sĩ Kiên và Ronaldo vào `assets/players/`. Bộ nền của Độ Mixi được xuất vào `art/animations/do-mixi-design/base-v4/` để công cụ V5 ghép thêm thiết kế hiện tại. Khi chỉ cần đóng gói một nhân vật, dùng `--actors=phan_si_kien` hoặc ID tương ứng. Công cụ cũng hỗ trợ xuất bản thử V4 của boss vào `out/art/legacy-bosses/`.

Gameplay dùng các frame đã đóng gói trong `assets/`. Các ảnh xem trước của công cụ nằm ở `out/art/`. Xem [hướng dẫn công cụ](../../../tools/README.md).
