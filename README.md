# Chrono Runner

Chrono Runner là game hành động 2D pixel art viết bằng Java và Swing. Một hoặc hai người chơi trên cùng bàn phím chọn nhân vật, di chuyển qua các bệ một chiều và cùng đánh boss trong hai đấu trường.

## Chạy trên Windows

Cần **JDK 17 trở lên**, với `java` và `javac` có trong `PATH`. Game dùng Java SE và chạy trong cửa sổ desktop, với tài nguyên đã có sẵn trong project.

```powershell
.\build.bat
.\run.bat
```

`run.bat` tự build nếu chưa có bản biên dịch. Chạy lại `build.bat` sau khi thay đổi mã Java. Để thử trận đấu với miễn sát thương chiến đấu cho cả hai người chơi, chạy `run-godmode.cmd`. Mở lại bằng `run.bat` để chơi ở chế độ thường.

## Cách chơi

- Ở menu chính, chọn **Chơi**, dùng **Trái/Phải** để chuyển giữa **1P** và **2P**, rồi nhấn **Enter**. Trong 2P, hai người phối hợp đánh boss.
- Ở màn chọn nhân vật, P1 dùng **A/D**, **J** để chốt và **K** để chọn lại. P2 dùng **Trái/Phải**, **Numpad 1** để chốt và **Numpad 2** để chọn lại. Khi cả hai lượt chọn cần thiết đã chốt, nhấn **Enter** để sang chọn chương.
- **Tiếp tục** ở menu mở màn chọn chương tại chương cao nhất đã mở. **Hướng dẫn chơi** có phần phím, combo và mục tiêu.
- **Cốt truyện** mở bản đồ toàn màn. Bấm **PSK**, **GOAT** hoặc **Refund Gaming** để xem hồ sơ Phan Sĩ Kiên, Ronaldo hoặc Độ Mixi. Chọn **Ga Trung Chuyển** hoặc **Vết Nứt Thời Gian** để đọc câu chuyện của địa điểm. Cũng có thể dùng **←/→** hoặc **A/D** để chọn và **Enter** hoặc **Space** để mở. Nút **Bản đồ** quay lại bản đồ. **Esc** quay lại từng màn.

| Hành động | P1 | P2 |
| --- | --- | --- |
| Di chuyển | A / D | Trái / Phải |
| Nhảy, nhấn lại để nhảy đôi | W | Numpad 0 |
| Dash / né | K | Numpad 3 |
| Đánh thường → Heavy → Launcher | J → J → J | Numpad 1 → 1 → 1 |
| Đỡ đòn | S | Mũi tên xuống |
| Nạp năng lượng khi đứng yên trên sàn | Giữ L | Giữ Numpad Enter |
| Kỹ năng U / I / O | U / I / O | Numpad 4 / 5 / 6 |
| Tạm dừng | Esc | Esc |

Bấm riêng từng nhịp để nối combo. Có thể nối sớm ở phần thu đòn sau khi đánh trúng, hoặc nối trong vòng **0,60 giây** sau khi động tác kết thúc. Ba đòn trả **5 / 7 / 10 EN** khi trúng. U, I và O tiêu tốn lần lượt **20 / 30 / 100 EN** và có hồi chiêu riêng. Đỡ chịu được một đòn trong cửa sổ **0,5 giây**, với hồi chiêu **2 giây**.

| Nhân vật | U · 20 EN | I · 30 EN | O · 100 EN |
| --- | --- | --- | --- |
| Phan Sĩ Kiên | **Chrono Shot** · phóng lưỡi kiếm năng lượng | **Time Slash** · chém tầm xa | **Timeline Break** · đòn kiếm diện rộng |
| Ronaldo | **Power Shot** · sút bóng | **Step-over Burst** · đột phá bằng động tác đảo chân | **Siuu Bicycle Kick** · ngả bàn đèn |
| Độ Mixi | **Ném Khô Gà** · ném hộp khổng lồ | **Phun Khói** · phun đám khói về phía trước | **Gọi Điện** · hiện ảnh gọi điện và sét đánh mục tiêu |

### Đấu trường và tiến trình

| Chương | Đấu trường | Boss |
| --- | --- | --- |
| 01 · Quá Khứ | Thác nước, sàn đá và các bệ đá nổi | **The Time Guardian** dùng tạo hình PhyschoBoss, có sóng xung kích phía trước, thùng lăn phát nổ và xung tròn gây choáng. |
| 02 · Tương Lai | Cao tốc hậu tận thế, với các bệ bê tông treo | **The Void Core** dùng tạo hình Daddy, có loạt tia điện, xung gây chậm, lao húc và sóng âm hai hướng. |

Hạ boss để thắng. Thắng Chương 1 mở Chương 2. Khi toàn bộ người chơi bị hạ, màn **Game Over** cho phép chơi lại từ đầu chương. **Pause**, **Game Over** và **Victory** hiển thị trên khung cảnh trận đấu. Tiến trình mở chương và tùy chọn rung được ghi vào `saves/progress.properties`.

**Special Chapter — Tàn Tích Đảo Nổi**. Ở màn chọn chương, nhấn **F** hoặc bấm thẻ **Special Chapter** để vào đấu trường riêng của Frieza. Người chơi có thể nhảy xuyên các bệ đá từ dưới lên và đáp trên mặt bệ. Hạ lần lượt **Frieza → Golden Frieza → Black Frieza** để thắng thử thách. Phím **Enter** bắt đầu trận boss của chương đang chọn.

## Cấu trúc project

```text
Chrono Runner/
├── src/chronorunner/      Mã Java
│   ├── core/              Vòng lặp, input, camera và trạng thái phiên chơi
│   ├── ui/                Menu, chọn nhân vật/chương, HUD và màn kết quả
│   ├── world/             Cấu hình đấu trường, bệ, điểm spawn và giới hạn
│   ├── entity/            Player, boss, projectile và hiệu ứng trong trận
│   ├── combat/            Đòn đánh, hitbox, hurtbox và phòng thủ
│   └── animation/, gfx/   Phát hoạt ảnh, đọc sprite và vẽ pixel
├── assets/                Tài nguyên game tải
│   ├── backgrounds/       Ảnh nền hai đấu trường
│   ├── bosses/            Sprite và metadata hai boss đang dùng
│   ├── effects/           Sprite hiệu ứng
│   ├── players/           Sprite nhân vật và bộ dự phòng chung
│   └── ui/                Ảnh menu, chọn chương, cốt truyện và thanh máu boss
├── art/                   Ảnh nguồn, dữ liệu cắt sprite và đầu vào đóng gói
├── tools/
│   ├── asset-pipeline/    Công cụ xử lý ảnh, dựng frame
│   └── checks/            Kiểm thử Java chạy không cần cửa sổ
├── saves/                 Tiến trình và cài đặt cục bộ
└── out/                   Class đã biên dịch, danh sách javac và kết quả kiểm thử
```

Các bộ sprite hiện tại là **V4** cho Phan Sĩ Kiên và Ronaldo, **V5** cho Độ Mixi và cả hai boss. Loader đọc các frame `<animation>_1.png`, `_2.png`, … theo thứ tự và dùng `animation.properties` để căn pivot và thời gian hoạt ảnh. Bộ ảnh nguồn và tệp đầu vào cho công cụ tái xuất nằm trong `art/`.

Xem [cách chạy kiểm thử và đóng gói asset](tools/README.md).
