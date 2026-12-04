# Công cụ phát triển

Chạy các lệnh bên dưới từ thư mục gốc. Kết quả build, ảnh kiểm thử, contact sheet và atlas tạo lại được ghi vào `out/`.

## Kiểm thử game

Build game, rồi biên dịch các bài kiểm tra sau bằng PowerShell:

```powershell
.\build.bat
$checks = (Get-ChildItem -LiteralPath tools/checks -Filter *.java).FullName
javac -encoding UTF-8 -cp out -d out $checks
```

Ví dụ chạy kiểm tra luồng menu, địa hình và bộ chiêu hai boss:

```powershell
java '-Djava.awt.headless=true' -cp out MenuFlowCheck
java '-Djava.awt.headless=true' -cp out ChapterOneMapCheck
java '-Djava.awt.headless=true' -cp out ChapterTwoMapCheck
java '-Djava.awt.headless=true' -cp out PhyschoMovesCheck
java '-Djava.awt.headless=true' -cp out DaddyBossCheck
```

| Phần kiểm tra | Lớp |
| --- | --- |
| Chọn nhân vật, chọn chương, hướng dẫn chơi | `MenuFlowCheck` |
| Sàn, bệ một chiều, biên đấu trường và vị trí spawn | `ChapterOneMapCheck`, `ChapterTwoMapCheck` |
| Combo, năng lượng, đỡ đòn và nhịp phản công của boss | `MeleeChainControlsCheck`, `MeleeFairnessCheck`, `PlayerDefenseCheck` |
| Bộ chiêu và sprite nhân vật | `IdentitySkillsCheck`, `DoMixiDesignCheck`, `PhanSwordSkillsCheck` |
| Bộ chiêu và sprite boss | `PhyschoBossCheck`, `PhyschoMovesCheck`, `DaddyBossCheck` |
| Dừng trận, kết quả và thanh máu boss | `OverlayScreensCheck`, `BossBarPreview` |

Để kiểm tra miễn sát thương cùng kết quả ở chế độ thường:

```powershell
java -cp out GodModeCheck false
java '-Dchronorunner.godMode=true' -cp out GodModeCheck true
```

## Đóng gói asset

Tạo lại frame từ ảnh nguồn trong `art/` cần Python **3.10+**, Pillow, NumPy và SciPy. Game có thể chạy trực tiếp với tài nguyên đã đóng gói trong `assets/`.

```powershell
python -m pip install Pillow NumPy SciPy
python tools/asset-pipeline/PrepareV4Runtime.py
python tools/asset-pipeline/PrepareDoMixiDesign.py
python tools/asset-pipeline/PrepareSwordFX.py
python tools/asset-pipeline/PreparePhyschoBoss.py
python tools/asset-pipeline/PrepareDaddyBoss.py
```

- `PrepareV4Runtime.py` đóng gói Phan Sĩ Kiên và Ronaldo, áp lại pose kiếm của Phan, rồi xuất bộ nền V4 của Độ Mixi vào `art/animations/do-mixi-design/base-v4/`. Chạy `PrepareDoMixiDesign.py` tiếp theo để cập nhật bộ V5 mà game dùng.
- `PrepareSwordFX.py` tạo frame hiệu ứng kiếm và khói. `PreparePhyschoBoss.py` và `PrepareDaddyBoss.py` đóng gói hai bộ boss V5 từ ảnh nguồn tương ứng.
- `extract_player_frames.py --preview` tạo lại bộ dự phòng `chrono_runner` từ sheet nguồn. `Pixelize.java` là công cụ xử lý ảnh đầu vào, chạy bằng `java tools/asset-pipeline/Pixelize.java --help`.
