package chronorunner.ui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import chronorunner.core.GameSession;
import chronorunner.entity.character.CharacterFactory;

/**
 * Character-specific Vietnamese dialogue scripts for pre-match intros,
 * post-boss outros, and 1v1 PvP trash-talk banters.
 */
public final class DialogueScripts {

    public enum PortraitKind { PLAYER, BOSS }

    public record Line(
            String speaker,
            String portraitKey,
            PortraitKind kind,
            boolean rightSide,
            Color accent,
            String text
    ) {}

    private static final Color PSK_COLOR = new Color(56, 218, 255);
    private static final Color RON_COLOR = new Color(255, 78, 96);
    private static final Color MIXI_COLOR = new Color(255, 178, 54);
    private static final Color GUARDIAN_COLOR = new Color(255, 148, 52);
    private static final Color VOID_COLOR = new Color(118, 224, 255);
    private static final Color FRIEZA_COLOR = new Color(214, 102, 255);

    private DialogueScripts() {
    }

    private static Color heroColor(int charIndex) {
        return switch (charIndex) {
            case 1 -> RON_COLOR;
            case 2 -> MIXI_COLOR;
            case 3 -> new Color(255, 148, 38);
            case 4 -> new Color(186, 98, 255);
            case 5 -> new Color(255, 86, 56);
            case 6 -> new Color(255, 128, 212);
            case 7 -> FRIEZA_COLOR;
            case 8 -> new Color(244, 72, 58);
            case 9 -> new Color(255, 156, 40);
            default -> PSK_COLOR;
        };
    }

    private static Line heroLine(int charIndex, boolean rightSide, String text) {
        return new Line(
                CharacterFactory.nameOf(charIndex).toUpperCase(),
                CharacterFactory.idOf(charIndex),
                PortraitKind.PLAYER,
                rightSide,
                heroColor(charIndex),
                text
        );
    }

    private static Line bossLine(String bossName, Color color, String text) {
        return new Line(bossName.toUpperCase(), bossName, PortraitKind.BOSS, true, color, text);
    }

    /** Pre-battle dialogue for PvE (Solo / Co-op) or 1v1 PvP. */
    public static List<Line> preMatch(GameSession session) {
        if (session.isPvp()) {
            return pvpIntro(session.characterIndex[0], session.characterIndex[1]);
        }
        int p1 = session.characterIndex[0];
        List<Line> lines = new ArrayList<>();
        if (p1 >= 3) {
            if (session.friezaChallenge) {
                lines.add(bossLine("Frieza", FRIEZA_COLOR, "Ngươi đã đến tận đây để khiêu chiến ta sao?"));
            } else if (session.chapter == 2) {
                lines.add(bossLine("The Void Core", VOID_COLOR, "PHÁT HIỆN KẺ XÂM NHẬP. KÍCH HOẠT PHÒNG VỆ."));
            } else {
                lines.add(bossLine("The Time Guardian", GUARDIAN_COLOR, "Ai dám bước vào tàn tích này?"));
            }
            lines.add(heroLine(p1, false, "Ta đến đây vì vết nứt thời gian. Nếu ngươi cản đường, ta sẽ tự mở lối."));
        } else if (session.friezaChallenge) {
            lines.addAll(friezaIntro(p1));
        } else if (session.chapter == 2) {
            lines.addAll(voidCoreIntro(p1));
        } else {
            lines.addAll(timeGuardianIntro(p1));
        }

        if (session.isCoop()) {
            int p2 = session.characterIndex[1];
            lines.add(heroLine(p2, false, coopAssistLine(p2)));
        }
        return lines;
    }

    /** Post-battle dialogue after defeating a boss (before Victory / True Ending). */
    public static List<Line> postBossVictory(GameSession session) {
        if (session.friezaChallenge) return List.of();
        int p1 = session.characterIndex[0];
        List<Line> lines = new ArrayList<>();
        if (session.chapter == 2) {
            lines.add(bossLine("The Void Core", VOID_COLOR,
                    "HỆ THỐNG... QUÁ TẢI... MẠCH HƯ KHÔNG ĐANG SỤP ĐỔ..."));
            lines.add(heroLine(p1, false, switch (p1) {
                case 1 -> "Trận đấu kết thúc! Cánh cổng trở về đã mở ra — đã đến lúc ăn mừng chiến thắng này!";
                case 2 -> "Xong cái lõi máy móc này rồi! Về làm nồi lẩu ăn mừng thôi anh em ơi!";
                case 0 -> "Lõi Hư Không đã tan vỡ. Dòng thời gian đang tự khâu lại... nhưng sao bầu trời phía xa vẫn còn dư chấn?";
                default -> "Lõi Hư Không đã sụp đổ. Đã đến lúc trở về.";
            }));
            return lines;
        }
        lines.add(bossLine("The Time Guardian", GUARDIAN_COLOR,
                "Khá lắm... Nhưng nguồn gốc thực sự của vết nứt nằm ở Đô Thị Tương Lai. Hãy tự mình kiểm chứng."));
        lines.add(heroLine(p1, false, switch (p1) {
            case 1 -> "Tương lai à? Dù đối thủ phía trước là cỗ máy gì đi nữa, tôi cũng sẽ ghi bàn quyết định!";
            case 2 -> "Ông Vệ Thần nói sớm có phải đỡ mất công gõ không. Đi sang Tương Lai xem máy móc làm ăn kiểu gì nào!";
            case 0 -> "Đúng như mình phán đoán — sự cố không đến từ quá khứ. Điểm đến tiếp theo: Thành Phố Tương Lai.";
            default -> "Vậy câu trả lời nằm ở Thành Phố Tương Lai. Ta sẽ đến đó.";
        }));
        return lines;
    }

    private static List<Line> timeGuardianIntro(int hero) {
        List<Line> out = new ArrayList<>();
        if (hero == 1) {
            out.add(bossLine("The Time Guardian", GUARDIAN_COLOR,
                    "Kẻ lạ mặt mặc áo đấu đỏ... Ngươi định dùng quả bóng kia để chống lại bánh răng cổ đại sao?"));
            out.add(heroLine(1, false,
                    "Đừng xem thường! Tôi đã chinh phục mọi sân cỏ trên thế giới, tàn tích cổ đại này cũng không ngoại lệ!"));
            out.add(bossLine("The Time Guardian", GUARDIAN_COLOR,
                    "Ngạo mạn. Để xem đôi chân nhanh nhất thế giới có thoát nổi sóng xung kích thời gian không!"));
            out.add(heroLine(1, false,
                    "Bắt đầu hiệp một thôi! Chuẩn bị đón cú Siuu Bicycle Kick đi!"));
        } else if (hero == 2) {
            out.add(bossLine("The Time Guardian", GUARDIAN_COLOR,
                    "Ta là Vệ Thần Thời Gian! Kẻ nào dám cầm hộp khô gà xông vào thánh địa cổ đại?!"));
            out.add(heroLine(2, false,
                    "Ui giời, mới sáng ra đã gặp quả boss đeo đồng hồ cồng kềnh thế anh zai? Stream đang đông, đánh nhanh cho anh em xem nào!"));
            out.add(bossLine("The Time Guardian", GUARDIAN_COLOR,
                    "Vô lễ! Ta sẽ nghiền nát ngươi cùng đám khói mờ ám kia!"));
            out.add(heroLine(2, false,
                    "Nói nhiều thế, nếm thử hũ khô gà nhà làm trước đi rồi nói chuyện tiếp!"));
        } else {
            out.add(heroLine(0, false,
                    "Đồng hồ cổ đại ở đây bị đảo chiều hoàn toàn... Vết nứt thời gian bắt nguồn ngay từ lõi năng lượng phía trước."));
            out.add(bossLine("The Time Guardian", GUARDIAN_COLOR,
                    "Dừng bước, Kiếm Sĩ Thời Gian. Không ai được phép chạm vào dòng chảy lịch sử khi chưa bước qua xác ta."));
            out.add(heroLine(0, false,
                    "Tôi không đến để phá hủy quá khứ — tôi đến để sửa sai. Nếu ông cản đường, thanh kiếm này sẽ mở lối!"));
        }
        return out;
    }

    private static List<Line> voidCoreIntro(int hero) {
        List<Line> out = new ArrayList<>();
        if (hero == 1) {
            out.add(bossLine("The Void Core", VOID_COLOR,
                    "PHÁT HIỆN THỰC THỂ TỐC ĐỘ CAO. XÁC SUẤT SÓNG SÓT CỦA NGƯƠI: 0,07%."));
            out.add(heroLine(1, false,
                    "Số 7 là con số may mắn của tôi đấy! Máy móc các ngươi không bao giờ tính nổi tinh thần của nhà vô địch đâu!"));
            out.add(bossLine("The Void Core", VOID_COLOR,
                    "KÍCH HOẠT CHẾ ĐỘ THANH TRỪ. SÓNG ÂM VÀ TIA ĐIỆN SẴN SÀNG."));
            out.add(heroLine(1, false,
                    "Cứ phóng hết tới đây — tôi sẽ đảo chân vượt qua toàn bộ!"));
        } else if (hero == 2) {
            out.add(bossLine("The Void Core", VOID_COLOR,
                    "CẢNH BÁO: TÍN HIỆU ÂM THANH BẤT THƯỜNG. PHÁT HIỆN MỤC TIÊU NGUY HIỂM CẤP ĐỘ STREAMER."));
            out.add(heroLine(2, false,
                    "Gì mà toàn máy móc đèn LED nhấp nháy như phòng net cỏ thế này? Tắt bớt điện đi không tốn tiền điện anh ơi!"));
            out.add(bossLine("The Void Core", VOID_COLOR,
                    "KHÔNG THỂ PHÂN TÍCH NGÔN NGỮ. TIẾN HÀNH XÓA SỔ KHỎI DÒNG THỜI GIAN."));
            out.add(heroLine(2, false,
                    "Hư hỏng quá rồi, để anh gọi một cuộc điện thoại reset lại cái server tương lai này luôn!"));
        } else {
            out.add(heroLine(0, false,
                    "Thành phố tương lai đã bị Lõi Hư Không nuốt chửng. Chính cỗ máy này đã xé toạc ranh giới giữa các thế giới!"));
            out.add(bossLine("The Void Core", VOID_COLOR,
                    "PHAN SĨ KIÊN. NGƯƠI ĐANG CHỐNG LẠI KẾT CỤC TẤT YẾU CỦA VŨ TRỤ."));
            out.add(heroLine(0, false,
                    "Kết cục duy nhất hôm nay là ngươi bị ngắt nguồn vĩnh viễn. Lên đi — Time Slash!"));
        }
        return out;
    }

    private static List<Line> friezaIntro(int hero) {
        List<Line> out = new ArrayList<>();
        if (hero == 1) {
            out.add(bossLine("Frieza", FRIEZA_COLOR,
                    "Hô hô hô... Một kẻ đá bóng lạc vào Tàn Tích Đảo Nổi? Ta sẽ cho ngươi biết nỗi tuyệt vọng của vũ trụ."));
            out.add(heroLine(1, false,
                    "Dù ngươi có biến hình bao nhiêu lần, tôi vẫn sẽ chạy nhanh hơn, sút mạnh hơn và giành chiến thắng cuối cùng!"));
            out.add(bossLine("Frieza", FRIEZA_COLOR,
                    "Thú vị đấy! Hãy cố sống sót qua dạng đầu tiên này trước khi ta phô diễn ánh vàng và bóng tối tối thượng!"));
        } else if (hero == 2) {
            out.add(bossLine("Frieza", FRIEZA_COLOR,
                    "Ồ? Một sinh vật Trái Đất dám nhìn thẳng vào Đại Đế Frieza mà không run sợ sao?"));
            out.add(heroLine(2, false,
                    "Ôi anh Frieza! Em xem Dragon Ball từ bé, nghe đồn anh có tận 3 mạng từ trắng lên vàng rồi sang đen đúng không?"));
            out.add(bossLine("Frieza", FRIEZA_COLOR,
                    "Ngươi biết quá nhiều rồi đấy, tên sâu bọ lắm lời. Chuẩn bị tan biến thành tro bụi đi!"));
            out.add(heroLine(2, false,
                    "Chào anh em bộ tộc nhé, hôm nay mình test độ cứng của Đại Đế Vũ Trụ bằng hũ khô gà!"));
        } else {
            out.add(heroLine(0, false,
                    "Năng lượng này không thuộc về Trái Đất... Vết nứt thời gian đã kéo cả bạo chúa vũ trụ Frieza tới đây!"));
            out.add(bossLine("Frieza", FRIEZA_COLOR,
                    "Hô hô hô! Mảnh đất này thật hợp để ta thử nghiệm sức mạnh mới. Thanh kiếm nhỏ bé kia định làm gì ta đây?"));
            out.add(heroLine(0, false,
                    "Chỉ cần căn đúng nhịp Perfect Parry, ngay cả đòn hủy diệt hành tinh cũng sẽ bị thời gian chặn đứng!"));
        }
        return out;
    }

    private static String coopAssistLine(int p2) {
        return switch (p2) {
            case 1 -> "Đừng lo, tôi yểm trợ cánh phải rồi! Hai chúng ta phối hợp dứt điểm gọn gàng thôi!";
            case 2 -> "Có anh đứng sau cover rồi em ơi, cứ lao lên tạo đột biến đi, việc gánh dame để anh lo!";
            default -> "Tôi sẽ giữ nhịp và tạo khoảng trống. Cùng nhau khép lại vết nứt này nào!";
        };
    }

    private static List<Line> pvpIntro(int p1, int p2) {
        List<Line> out = new ArrayList<>();
        if (p1 == p2) {
            out.add(heroLine(p1, false, "Gì đây, bản sao từ dòng thời gian khác à? Để xem ai mới là hàng thật!"));
            out.add(heroLine(p2, true, "Đừng nói nhiều, vào kèo 1v1 là biết ngay ai mới là bản chính!"));
            return out;
        }
        if ((p1 == 8 && p2 == 9) || (p1 == 9 && p2 == 8)) {
            boolean luffyLeft = p1 == 8;
            out.add(heroLine(8, !luffyLeft, "Shishishi! Cậu là ninja mặc đồ cam phải không? Tôi sẽ trở thành Vua Hải Tặc — lên đấu một trận hết mình đi!"));
            out.add(heroLine(9, luffyLeft, "Dattebayo! Còn tớ sẽ trở thành Hokage! Xem chiêu Rasenshuriken của tớ có thổi bay chiếc mũ rơm của cậu không nhé!"));
            return out;
        }
        if ((p1 == 8 && p2 == 3) || (p1 == 3 && p2 == 8)) {
            boolean luffyLeft = p1 == 8;
            out.add(heroLine(8, !luffyLeft, "Ồ! Cậu trông mạnh cực kỳ luôn đấy Goku! Đánh xong trận này đi ăn thịt nướng với băng tôi nhé!"));
            out.add(heroLine(3, luffyLeft, "Haha nhất trí luôn Luffy! Nhưng trước hết để tớ thử xem cú đấm Haki của cậu cứng cỡ nào!"));
            return out;
        }
        if ((p1 == 9 && p2 == 3) || (p1 == 3 && p2 == 9)) {
            boolean narutoLeft = p1 == 9;
            out.add(heroLine(9, !narutoLeft, "Đấu với chiến binh Saiyan mạnh nhất vũ trụ sao? Tuyệt đỉnh! Đa Trọng Ảnh Phân Thân Chi Thuật!"));
            out.add(heroLine(3, narutoLeft, "Thuật phân thân của cậu thú vị thật đấy Naruto! Chuẩn bị đón Kamehameha nhé!"));
            return out;
        }
        if (p1 == 8 || p2 == 8) {
            boolean luffyRight = p2 == 8;
            int other = luffyRight ? p1 : p2;
            out.add(heroLine(8, luffyRight, "Gomu Gomu no... Tôi là Monkey D. Luffy! Cẩn thận không ăn trọn cú Red Hawk đấy nhé!"));
            out.add(heroLine(other, !luffyRight, switch (other) {
                case 1 -> "Người cao su à? Thú vị đấy — để xem tốc độ của tôi hay nắm đấm của cậu nhanh hơn!";
                case 2 -> "Luffy ơi giữ chặt cái mũ rơm nhé, anh mà gọi điện một phát là sét đánh xù tóc luôn đấy!";
                case 4 -> "Tên hải tặc ngốc nghếch kia, cao su thì chịu nổi bao nhiêu độ từ Final Flash của ta?!";
                case 5 -> "YO LUFFY!! Vua Hải Tặc sang đấu 1v1 luôn à?! Kèo này cháy khét lẹt — LET'S GO!";
                case 6 -> "Haki của cậu áp lực thật đấy... Nhưng kiếm của tôi sẽ không bỏ lỡ bất kỳ kẽ hở nào!";
                case 7 -> "Hô hô hô, một tên hải tặc Trái Đất định đấm Đại Đế Vũ Trụ sao? Nực cười!";
                default -> "Cơ thể cao su kèm Haki bá vương... Mình phải căn chuẩn Perfect Parry mới xoay chuyển được thế trận!";
            }));
            return out;
        }
        if (p1 == 9 || p2 == 9) {
            boolean narutoRight = p2 == 9;
            int other = narutoRight ? p1 : p2;
            out.add(heroLine(9, narutoRight, "Tớ là Uzumaki Naruto — Hokage tương lai của Làng Lá! Đừng hòng xem thường Rasengan của tớ, Dattebayo!"));
            out.add(heroLine(other, !narutoRight, switch (other) {
                case 1 -> "Nhẫn thuật đối đầu bóng đá đỉnh cao — hãy cho khán giả xem một trận chiến để đời!";
                case 2 -> "Naruto phân thân ra nhiều thế thì chia cho anh bớt vài ông ra đóng hàng khô gà nhé!";
                case 4 -> "Mấy trò phân thân trẻ con đó chẳng làm chậm được Hoàng tử Saiyan đâu!";
                case 5 -> "NARUTOOO!! Nhẫn giả Làng Lá đấu với tốc độ của IShowSpeed — bật chế độ siêu tốc thôi!";
                case 6 -> "Nhẫn thuật phong độn mạnh thật đấy! Nhưng tốc độ Tia Chớp của tôi cũng không hề kém cạnh!";
                case 7 -> "Hô hô hô, cầu năng lượng nhỏ xíu kia mà đòi so với Death Ball hủy diệt hành tinh của ta sao?";
                default -> "Nguồn chakra gió đang xoáy cực mạnh... Kiếm Thời Gian sẵn sàng nghênh chiến!";
            }));
            return out;
        }
        if ((p1 == 7 && p2 == 3) || (p1 == 3 && p2 == 7)) {
            boolean friezaLeft = p1 == 7;
            out.add(heroLine(7, !friezaLeft, "Hô hô hô... Cuối cùng cũng được tái đấu với ngươi, tên khỉ Saiyan Son Goku! Lần này ta sẽ không nương tay!"));
            out.add(heroLine(3, friezaLeft, "Frieza! Dù ngươi mạnh lên bao nhiêu, tớ cũng sẽ đánh bại ngươi một lần nữa. Lên đi!"));
            return out;
        }
        if ((p1 == 7 && p2 == 4) || (p1 == 4 && p2 == 7)) {
            boolean friezaLeft = p1 == 7;
            out.add(heroLine(4, friezaLeft, "Frieza! Món nợ của hành tinh Vegeta hôm nay ta sẽ đòi lại đủ bằng Final Flash!"));
            out.add(heroLine(7, !friezaLeft, "Hô hô hô, Hoàng tử Vegeta vẫn kiêu ngạo như ngày nào. Để xem ngươi chịu được mấy tia Death Beam!"));
            return out;
        }
        if (p1 == 7 || p2 == 7) {
            boolean friezaRight = p2 == 7;
            int other = friezaRight ? p1 : p2;
            out.add(heroLine(7, friezaRight, "Hô hô hô... Vinh hạnh cho ngươi khi được đấu 1v1 trực tiếp với Đại Đế Frieza!"));
            out.add(heroLine(other, !friezaRight, switch (other) {
                case 1 -> "Đại đế vũ trụ thì sao chứ? Trên sân đấu này, tốc độ và ý chí mới là kẻ chiến thắng!";
                case 2 -> "Ôi anh Frieza sang hẳn chế độ 1v1 solo à? Để em tiếp chiêu bằng hũ khô gà đặc sản nhé!";
                case 5 -> "YO FRIEZA!! Anh bạn đầu tím này ngầu đấy nhưng đừng hòng chặn nổi cú sút lửa của tôi — SEWEY!";
                case 6 -> "Hào quang lạnh lẽo thật... Nhưng tôi sẽ không lùi bước trước bất kỳ kẻ thống trị nào!";
                default -> "Dù là ở Special Chapter hay 1v1, thanh kiếm thời gian này vẫn sẽ khắc chế ngươi!";
            }));
            return out;
        }
        if ((p1 == 5 && p2 == 6) || (p1 == 6 && p2 == 5)) {
            boolean speedLeft = p1 == 5;
            out.add(heroLine(5, !speedLeft, "YO! Tia Chớp Asuna đúng không?! Để xem thanh kiếm của cô có nhanh bằng cú sút lửa của tôi không — SEWEY!"));
            out.add(heroLine(6, speedLeft, "Ồn ào thật đấy... Nhưng tốc độ thôi chưa đủ đâu. Hãy đỡ lấy đường kiếm Mother's Rosario của tôi!"));
            return out;
        }
        if ((p1 == 5 && p2 == 1) || (p1 == 1 && p2 == 5)) {
            boolean speedLeft = p1 == 5;
            out.add(heroLine(5, !speedLeft, "OH MY GOD! CRISTIANO RONALDO!! Thần tượng ơi cho em đá giao hữu 1v1 một ván để đời nào! SIUUU!"));
            out.add(heroLine(1, speedLeft, "Haha, tinh thần của cậu bùng cháy thật đấy Speed! Nào, đừng nương tay — cho tôi xem cú sút mạnh nhất của cậu!"));
            return out;
        }
        if (p1 == 5 || p2 == 5) {
            boolean speedRight = p2 == 5;
            int other = speedRight ? p1 : p2;
            out.add(heroLine(5, speedRight, "LET'S GO!! Kèo 1v1 bật lửa tối đa, đừng chớp mắt không là ăn ngay quả bóng lửa vào mặt đấy!"));
            out.add(heroLine(other, !speedRight, switch (other) {
                case 2 -> "Thanh niên này gào to hơn cả kênh chat nhà anh luôn! Bình tĩnh lại làm hũ khô gà rồi đánh nào!";
                case 3 -> "Khí thế của cậu sôi nổi thật đấy! Tớ cũng bắt đầu nóng người rồi đây!";
                case 4 -> "Tên nhóc ồn ào này... Ta sẽ cho ngươi im lặng chỉ sau một chiêu Galick Gun!";
                default -> "Nhịp di chuyển quá hỗn loạn — mình phải căn chuẩn thời điểm Perfect Parry mới khắc chế được!";
            }));
            return out;
        }
        if (p1 == 6 || p2 == 6) {
            boolean asunaRight = p2 == 6;
            int other = asunaRight ? p1 : p2;
            out.add(heroLine(6, asunaRight, "Ta là Asuna — Tia Chớp của Huyết Kỵ Sĩ Đoàn. Hãy cẩn thận, thanh kiếm này sẽ không dừng lại đâu!"));
            out.add(heroLine(other, !asunaRight, switch (other) {
                case 1 -> "Tốc độ tia chớp đối đầu tốc độ sân cỏ — đây chắc chắn là trận đấu mãn nhãn nhất!";
                case 2 -> "Chị Asuna bên SAO sang giao lưu à? Đâm kiếm nhẹ tay thôi em còn phải về livestream nữa!";
                case 3 -> "Kiếm pháp nhanh tuyệt vời! Hãy đấu một trận thật sảng khoái nhé Asuna!";
                case 4 -> "Một thanh kiếm mảnh khảnh định chạm tới Hoàng tử Saiyan sao? Thử xem!";
                default -> "Kiếm sĩ đối đầu kiếm sĩ! Để xem thanh Lambent Light hay Kiếm Thời Gian nhanh hơn!";
            }));
            return out;
        }
        if ((p1 == 3 && p2 == 4) || (p1 == 4 && p2 == 3)) {
            boolean gokuLeft = p1 == 3;
            out.add(heroLine(4, gokuLeft, "Kakarot! Hôm nay không có ai cản trở nữa — ta sẽ chứng minh Hoàng tử Saiyan mới là kẻ mạnh nhất!"));
            out.add(heroLine(3, !gokuLeft, "Haha, nghe hấp dẫn đấy Vegeta! Hãy bung hết sức mạnh Super Saiyan đi nào!"));
            return out;
        }
        if (p1 == 3 || p2 == 3) {
            boolean gokuRight = p2 == 3;
            int other = gokuRight ? p1 : p2;
            out.add(heroLine(3, gokuRight, "Khí của cậu thú vị thật đấy! Giao đấu một trận hết mình nào — Kamehameha!"));
            out.add(heroLine(other, !gokuRight, switch (other) {
                case 1 -> "Đấu với chiến binh mạnh nhất vũ trụ ư? Tôi thích những thử thách không tưởng như thế này!";
                case 2 -> "Ôi Goku ơi đánh nhẹ tay thôi không bay nóc phòng stream của anh bây giờ!";
                default -> "Đối thủ tầm cỡ vũ trụ sao... Thanh kiếm thời gian này sẽ không lùi bước!";
            }));
            return out;
        }
        if (p1 == 4 || p2 == 4) {
            boolean vegRight = p2 == 4;
            int other = vegRight ? p1 : p2;
            out.add(heroLine(4, vegRight, "Hừ, để xem chiến binh Trái Đất như ngươi chịu nổi bao nhiêu giây trước Final Flash của ta!"));
            out.add(heroLine(other, !vegRight, switch (other) {
                case 1 -> "Cứ tự tin đi Hoàng tử, tốc độ của tôi sẽ khiến ngươi không kịp ngắm bắn đâu!";
                case 2 -> "Hoàng tử gì mà cọc thế, làm miếng khô gà hạ hỏa rồi mình vào kèo 1v1 nhẹ nhàng nào!";
                default -> "Kiêu ngạo là điểm yếu lớn nhất. Hãy xem dòng thời gian bẻ cong đòn đánh của ngươi!";
            }));
            return out;
        }
        if ((p1 == 0 && p2 == 1) || (p1 == 1 && p2 == 0)) {
            boolean pskLeft = p1 == 0;
            out.add(heroLine(0, !pskLeft, "Tốc độ chạy của anh ấn tượng thật đấy Ronaldo, nhưng liệu có né nổi kiếm khí thời gian không?"));
            out.add(heroLine(1, pskLeft, "Đừng chớp mắt nhé Kiên! Chỉ cần một nhịp sơ hở là bóng đã găm thẳng vào lưới rồi!"));
        } else if ((p1 == 0 && p2 == 2) || (p1 == 2 && p2 == 0)) {
            boolean pskLeft = p1 == 0;
            out.add(heroLine(2, pskLeft, "Kiên ơi nay làm kèo giao hữu nhẹ 1v1 nhé, anh chấp em chạy trước nửa sân luôn!"));
            out.add(heroLine(0, !pskLeft, "Anh Độ coi chừng bị em Perfect Parry ngược hũ khô gà đấy nhé. Lên nào!"));
        } else {
            boolean ronLeft = p1 == 1;
            out.add(heroLine(2, ronLeft, "Chào anh Bảy! Hôm nay bộ tộc yêu cầu kèo 1v1 giữa Vua Phá Lưới và Tộc Trưởng!"));
            out.add(heroLine(1, !ronLeft, "Thử thách quá hấp dẫn! Nhưng trên sân đấu này, tôi không bao giờ nhường bất kỳ ai. SIUUU!"));
        }
        return out;
    }
}
