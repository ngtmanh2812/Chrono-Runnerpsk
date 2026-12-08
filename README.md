# Chrono Runner

Game hành động đối kháng 2D pixel art viết bằng Java và Swing. Chơi một mình, cùng bạn đánh boss hoặc đấu 1v1 trên cùng bàn phím. Cả ba chế độ dùng chung 10 nhân vật với bộ chiêu riêng.

## Chạy trên Windows

Cài **JDK 17 trở lên** và bảo đảm `java`, `javac` có trong `PATH`. Mở PowerShell ở thư mục dự án rồi chạy:

```powershell
.\run.bat
```

Game dùng tài nguyên có sẵn trong `assets/`. Lần chạy đầu sẽ tự biên dịch vào `out/`. Sau khi sửa mã Java, chạy `.\build.bat` trước khi mở lại game. Dùng `.\run-godmode.cmd` để thử đánh boss với miễn sát thương trong Solo và Co-op.

## Bắt đầu chơi

1. Đặt con trỏ ở **Chơi** rồi dùng **Trái/Phải** để chọn **1P Solo**, **2P Co-op** hoặc **1v1 PvP**. Nhấn **Enter** để chọn nhân vật.
2. P1 dùng **WASD**, P2 dùng **phím mũi tên** để di chuyển giữa các ô. Ở bộ phím Classic, P1 khóa bằng **J** và bỏ khóa bằng **K**. P2 dùng **F/G** hoặc **Numpad 1/2**. Bạn cũng có thể bấm chuột vào ô nhân vật. Trong Co-op, nhấn **Tab** để đổi giữa Classic và Laptop.
3. Khi đã khóa đủ lượt chọn, nhấn **Enter** để sang màn chọn chương hoặc bản đồ. Dùng **A/D** hoặc **Trái/Phải** để đổi đấu trường. Nhấn **Enter** để vào trận.

**Tiếp tục** mở màn chọn chương tại chương cao nhất đã mở. **Cốt truyện** mở bản đồ để xem hồ sơ ba nhân vật chính và đọc về Ga Trung Chuyển, Vết Nứt Thời Gian. **Hướng dẫn chơi** hiển thị điều khiển và luật chiến đấu. Trong đoạn hội thoại, nhấn **Enter** để tiến tiếp hoặc **Tab** để bỏ qua.

## Điều khiển trong trận

| Hành động | P1 Classic | P2 Classic | P1 Laptop | P2 Laptop |
| --- | --- | --- | --- | --- |
| Di chuyển | A / D | ← / → | A / D | ← / → |
| Nhảy và nhảy đôi | W | Numpad 0 hoặc ↑ | W | ↑ |
| Đánh thường → Heavy → Launcher | J | Numpad 1 hoặc `,` | F | J |
| Lướt | K | Numpad 3 hoặc `.` | G | K |
| Đỡ đòn | S | ↓ | S | ↓ |
| Nạp EN khi đứng yên trên sàn | Giữ L | Giữ Numpad Enter hoặc `/` | Giữ V | Giữ L |
| Kỹ năng 1 / 2 / 3 | U / I / O | Numpad 4 / 5 / 6 hoặc `[` / `]` / `\` | Q / E / R | U / I / O |
| Tạm dừng | Esc | Esc | Esc | Esc |

Solo và PvP dùng Classic. Hai cột Laptop áp dụng khi chọn bộ phím Laptop trong 2P Co-op.

- **Combo.** Bấm đánh theo từng nhịp để nối đòn thường, Heavy và Launcher. Trúng đòn hồi lần lượt **5 / 7 / 10 EN**. Số sát thương hiện ở điểm trúng đòn và bộ đếm combo hiện từ **2 hit**.
- **Năng lượng.** Tối đa **100 EN**. Ba kỹ năng tốn **20 / 30 / 100 EN** và có thời gian hồi riêng.
- **Perfect Parry.** Đỡ thường chặn một đòn trong cửa sổ **0,5 giây**, với hồi chiêu **2 giây**. Đỡ trong **0,15 giây** trước lúc trúng đòn hồi **25 EN**, làm choáng bên tấn công và kích hoạt làm chậm thời gian trong **1 giây**. Người phản đòn vẫn di chuyển với tốc độ bình thường.
- **Hitstop.** Đòn mạnh và chiêu cuối có nhịp khựng khi trúng. Trong 1v1, hitstop lúc trao đổi đòn được giới hạn ở **2 khung hình**, khoảng **33 ms**.

## Nhân vật và kỹ năng

| Nhân vật | Kỹ năng 1 | Kỹ năng 2 | Kỹ năng 3 |
| --- | --- | --- | --- |
| Phan Sĩ Kiên | Chrono Shot | Time Slash | Timeline Break |
| Ronaldo | Power Shot | Step-over Burst | Siuu Bicycle Kick |
| Độ Mixi | Ném Khô Gà | Phun Khói | Gọi Điện |
| Son Goku | Ki Blast Volley | Kamehameha | Spirit Bomb |
| Vegeta | Big Bang Attack | Galick Gun | Final Flash |
| IShowSpeed | Bark Shockwave | Flaming Volley | Siuuu Overdrive |
| Asuna Yuuki | Shooting Star | Linear Blitz | Mother's Rosario |
| Frieza | Death Beam | Tail Slam | Death Ball |
| Luffy | Jet Pistol | Red Hawk | King Kong Gun |
| Naruto | Shadow Clone | Rasengan | Rasenshuriken |

## Đấu trường và tiến trình

| Màn | Địa hình | Trận boss ở Solo và Co-op |
| --- | --- | --- |
| **Chương 1 · Quá Khứ** | Thác nước, sàn đá và bệ nổi | **The Time Guardian** dùng xung kích, thùng lăn phát nổ và xung tròn gây choáng. Thắng trận mở Chương 2. |
| **Chương 2 · Tương Lai** | Cao tốc đổ nát và bệ bê tông | **The Void Core** dùng tia điện, sóng âm và các đòn lao. Thắng trận mở **True Ending**. |
| **Special Chapter · Tàn Tích Đảo Nổi** | Tàn tích và bệ đá nổi | Hạ lần lượt **Frieza → Golden Frieza → Black Frieza** để hiện màn **Chiến thắng**. Chọn thẻ Special Chapter hoặc nhấn **F**, rồi **Enter** để vào trận. |

Bạn có thể nhảy xuyên bệ một chiều từ dưới lên và đáp trên mặt bệ. Trong **1v1 PvP**, cả ba đấu trường mở sẵn và chỉ có hai người chơi. HP của cả hai được nhân đôi. Màn kết quả cho phép đấu lại, đổi nhân vật hoặc về menu.

Tiến trình mở chương và tùy chọn cục bộ được lưu trong `saves/progress.properties`.

## Cấu trúc dự án

| Đường dẫn | Nội dung |
| --- | --- |
| `src/chronorunner/` | Mã Java của vòng lặp game, màn hình, đấu trường, nhân vật và chiến đấu |
| `assets/` | Sprite, ảnh nền, hiệu ứng, font và giao diện game tải khi chạy |
| `art/` | Ảnh nguồn và dữ liệu để tái xuất asset |
| `tools/asset-pipeline/` | Công cụ tạo frame và đóng gói ảnh |
| `tools/checks/` | Kiểm thử Java chạy không cần cửa sổ |
| `saves/` | Tiến trình và cài đặt trên máy |
| `out/` | File biên dịch và kết quả kiểm thử được tạo lại khi cần |

Xem [hướng dẫn kiểm thử và đóng gói asset](tools/README.md).
