package com.example.astrodict.data.db;

import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.data.db.entity.StarSystemEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu MẪU nạp vào SQLite ở lần mở app đầu tiên (DatabaseProvider gọi các hàm ở đây).
 * Số liệu là giá trị gần đúng phổ biến; 9 thiên thể Hệ Mặt Trời lấy từ dữ liệu Firebase cũ.
 *
 * Sửa dữ liệu mẫu xong thì TĂNG PHIEN_BAN: lần mở app sau, các bảng thiên văn được xóa và nạp lại
 * (Yêu thích và Nhật ký giữ nguyên). Không đổi id của dữ liệu đã có, vì tab Yêu thích lưu theo id.
 * id phải duy nhất trên TẤT CẢ các bảng thiên thể.
 */
public final class SeedData {
    public static final int PHIEN_BAN = 3;

    private SeedData() {
    }

    // ===================== constellation =====================

    public static List<ConstellationEntity> chomSao() {
        List<ConstellationEntity> ds = new ArrayList<>();
        ds.add(chomSao("chom_orion", "Lạp Hộ (Thợ Săn)", "Orion", "Chòm sao xích đạo",
                "Chòm sao dễ nhận ra nhất bầu trời mùa đông, với ba sao thẳng hàng tạo thành "
                        + "\"thắt lưng\" của người thợ săn.",
                "Ori", "Rigel (thường sáng hơn Betelgeuse)", "Buổi tối mùa đông, tháng 12–3", 1));
        ds.add(chomSao("chom_ursa_major", "Đại Hùng (Gấu Lớn)", "Ursa Major", "Chòm sao bầu trời phía Bắc",
                "Chòm sao lớn ở bầu trời phía Bắc, chứa nhóm bảy sao Bắc Đẩu (cái gáo) "
                        + "thường dùng để tìm Sao Bắc Cực.",
                "UMa", "Alioth", "Buổi tối mùa xuân, tháng 3–6, phía Bắc", 2));
        ds.add(chomSao("chom_cassiopeia", "Tiên Hậu", "Cassiopeia", "Chòm sao bầu trời phía Bắc",
                "Chòm sao có năm sao sáng xếp thành hình chữ W (hoặc M), nằm đối diện "
                        + "Bắc Đẩu qua Sao Bắc Cực.",
                "Cas", "Schedar", "Buổi tối mùa thu, tháng 9–12, thấp ở phía Bắc", 3));
        ds.add(chomSao("chom_scorpius", "Thiên Yết (Bọ Cạp)", "Scorpius", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo có hình con bọ cạp với đuôi cong, nổi bật nhờ sao "
                        + "siêu khổng lồ đỏ Antares ở vị trí \"trái tim\".",
                "Sco", "Antares", "Buổi tối mùa hè, tháng 6–8, phía Nam", 4));
        ds.add(chomSao("chom_crux", "Nam Thập Tự", "Crux", "Chòm sao bầu trời phía Nam",
                "Chòm sao nhỏ nhất trong 88 chòm sao, có bốn sao sáng xếp hình chữ thập, "
                        + "thường dùng để tìm hướng Nam.",
                "Cru", "Acrux", "Buổi tối tháng 4–6, thấp ở chân trời phía Nam", 5));
        // Các chòm dưới đây cần có vì sao và thiên thể sâu trỏ tới (khóa ngoại constellation_id).
        ds.add(chomSao("chom_canis_major", "Đại Khuyển", "Canis Major", "Chòm sao bầu trời phía Nam",
                "Chòm sao hình con chó lớn đi theo người thợ săn Orion, nổi bật nhờ Sirius, "
                        + "ngôi sao sáng nhất bầu trời đêm.",
                "CMa", "Sirius", "Buổi tối tháng 1–3, phía Nam", 6));
        ds.add(chomSao("chom_ursa_minor", "Tiểu Hùng (Gấu Nhỏ)", "Ursa Minor", "Chòm sao bầu trời phía Bắc",
                "Chòm sao nhỏ ở bầu trời phía Bắc có hình chiếc gáo nhỏ, với Sao Bắc Cực "
                        + "nằm ở đầu cán gáo.",
                "UMi", "Polaris (Sao Bắc Cực)", "Quanh năm, thấp ở chân trời phía Bắc", 7));
        ds.add(chomSao("chom_centaurus", "Bán Nhân Mã", "Centaurus", "Chòm sao bầu trời phía Nam",
                "Chòm sao lớn ở bầu trời phía Nam có hình nhân mã (nửa người nửa ngựa), "
                        + "chứa hệ sao Alpha Centauri gần Mặt Trời nhất.",
                "Cen", "Alpha Centauri", "Buổi tối tháng 4–6, thấp ở chân trời phía Nam", 8));
        ds.add(chomSao("chom_andromeda", "Tiên Nữ", "Andromeda", "Chòm sao bầu trời phía Bắc",
                "Chòm sao mang tên nàng công chúa Andromeda trong thần thoại Hy Lạp, "
                        + "nổi tiếng vì chứa thiên hà Andromeda (M31).",
                "And", "Alpheratz", "Buổi tối mùa thu, tháng 9–12", 9));
        ds.add(chomSao("chom_taurus", "Kim Ngưu (Con Bò)", "Taurus", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo hình con bò, có sao đỏ Aldebaran, cụm sao Tua Rua (M45) "
                        + "và tinh vân Con Cua (M1).",
                "Tau", "Aldebaran", "Buổi tối tháng 11–3", 10));
        // --- Bổ sung ở phiên bản 2 ---
        ds.add(chomSao("chom_lyra", "Thiên Cầm", "Lyra", "Chòm sao bầu trời phía Bắc",
                "Chòm sao nhỏ hình cây đàn lia, có sao Vega (Chức Nữ) rất sáng. Vega cùng Altair và Deneb tạo thành Tam giác Mùa hè.",
                "Lyr", "Vega", "Buổi tối tháng 7–9", 11));
        ds.add(chomSao("chom_aquila", "Thiên Ưng (Đại Bàng)", "Aquila", "Chòm sao xích đạo",
                "Chòm sao hình đại bàng nằm vắt ngang dải Ngân Hà, có sao Altair, tức Ngưu Lang trong truyện dân gian.",
                "Aql", "Altair", "Buổi tối tháng 7–10", 12));
        ds.add(chomSao("chom_cygnus", "Thiên Nga", "Cygnus", "Chòm sao bầu trời phía Bắc",
                "Chòm sao hình con thiên nga bay dọc dải Ngân Hà. Các sao sáng nhất xếp thành Chữ Thập Phương Bắc.",
                "Cyg", "Deneb", "Buổi tối tháng 8–10, phía Bắc", 13));
        ds.add(chomSao("chom_bootes", "Mục Phu (Người Chăn Bò)", "Boötes", "Chòm sao bầu trời phía Bắc",
                "Chòm sao có hình giống chiếc diều. Kéo dài đường cong của cán gáo Bắc Đẩu sẽ gặp sao Arcturus của chòm này.",
                "Boo", "Arcturus", "Buổi tối tháng 4–7", 14));
        ds.add(chomSao("chom_carina", "Thuyền Để (Sống Thuyền)", "Carina", "Chòm sao bầu trời phía Nam",
                "Chòm sao từng là một phần của chòm Con Thuyền Argo cổ đại, có Canopus, ngôi sao sáng thứ hai bầu trời đêm.",
                "Car", "Canopus", "Buổi tối tháng 1–3, thấp ở phía Nam", 15));
        ds.add(chomSao("chom_virgo", "Xử Nữ (Trinh Nữ)", "Virgo", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo lớn nhất, có sao Spica và cụm thiên hà Xử Nữ với hơn một nghìn thiên hà.",
                "Vir", "Spica", "Buổi tối tháng 4–6", 16));
        ds.add(chomSao("chom_canis_minor", "Tiểu Khuyển", "Canis Minor", "Chòm sao xích đạo",
                "Chòm sao nhỏ hình con chó thứ hai của thợ săn Orion. Mắt thường chủ yếu thấy hai sao là Procyon và Gomeisa.",
                "CMi", "Procyon", "Buổi tối tháng 1–4", 17));
        ds.add(chomSao("chom_gemini", "Song Tử", "Gemini", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo mang tên cặp song sinh Castor và Pollux, cũng là tên hai sao sáng nhất của chòm.",
                "Gem", "Pollux", "Buổi tối tháng 1–4", 18));
        ds.add(chomSao("chom_auriga", "Ngự Phu (Người Đánh Xe)", "Auriga", "Chòm sao bầu trời phía Bắc",
                "Chòm sao có các sao sáng xếp thành hình ngũ giác, nổi bật nhờ sao Capella màu vàng.",
                "Aur", "Capella", "Buổi tối tháng 12–3, phía Bắc", 19));
        ds.add(chomSao("chom_leo", "Sư Tử", "Leo", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo hình sư tử nằm. Phần đầu và bờm tạo thành hình dấu hỏi ngược, với Regulus ở chân dấu hỏi.",
                "Leo", "Regulus", "Buổi tối tháng 3–5", 20));
        ds.add(chomSao("chom_piscis_austrinus", "Nam Ngư (Cá Phương Nam)", "Piscis Austrinus", "Chòm sao bầu trời phía Nam",
                "Chòm sao mờ, chỉ có Fomalhaut là sao sáng nên ngôi sao này trông khá lẻ loi trên bầu trời mùa thu.",
                "PsA", "Fomalhaut", "Buổi tối tháng 9–11, phía Nam", 21));
        ds.add(chomSao("chom_ophiuchus", "Xà Phu (Người Giữ Rắn)", "Ophiuchus", "Chòm sao xích đạo",
                "Chòm sao lớn hình người giữ con rắn. Mặt Trời có đi qua chòm này nhưng nó không thuộc 12 cung hoàng đạo truyền thống.",
                "Oph", "Rasalhague", "Buổi tối tháng 6–8", 22));
        ds.add(chomSao("chom_aquarius", "Bảo Bình (Người Mang Nước)", "Aquarius", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo rộng nhưng khá mờ, nằm giữa Ma Kết và Song Ngư.",
                "Aqr", "Sadalsuud", "Buổi tối tháng 9–11", 23));
        ds.add(chomSao("chom_sagittarius", "Nhân Mã (Cung Thủ)", "Sagittarius", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo có nhóm sao hình ấm trà. Tâm của dải Ngân Hà nằm theo hướng chòm sao này.",
                "Sgr", "Kaus Australis", "Buổi tối tháng 7–9, phía Nam", 24));
        ds.add(chomSao("chom_hercules", "Vũ Tiên", "Hercules", "Chòm sao bầu trời phía Bắc",
                "Chòm sao lớn thứ năm bầu trời, mang tên người anh hùng Hercules. Bốn sao ở giữa xếp thành hình thang.",
                "Her", "Kornephoros", "Buổi tối tháng 6–8", 25));
        ds.add(chomSao("chom_canes_venatici", "Lạp Khuyển (Chó Săn)", "Canes Venatici", "Chòm sao bầu trời phía Bắc",
                "Chòm sao nhỏ nằm dưới cán gáo Bắc Đẩu, có thiên hà Xoáy Nước (M51).",
                "CVn", "Cor Caroli", "Buổi tối tháng 4–6, phía Bắc", 26));
        ds.add(chomSao("chom_triangulum", "Tam Giác", "Triangulum", "Chòm sao bầu trời phía Bắc",
                "Chòm sao nhỏ gồm ba sao xếp thành tam giác hẹp, có thiên hà Tam Giác (M33).",
                "Tri", "Beta Trianguli", "Buổi tối tháng 11–1", 27));
        ds.add(chomSao("chom_cancer", "Cự Giải (Con Cua)", "Cancer", "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo mờ nhất, nằm giữa Song Tử và Sư Tử. Ở giữa chòm là cụm sao Tổ Ong (M44).",
                "Cnc", "Tarf (Beta Cancri)", "Buổi tối tháng 2–4", 28));
        ds.add(chomSao("chom_vulpecula", "Hồ Ly (Con Cáo)", "Vulpecula", "Chòm sao bầu trời phía Bắc",
                "Chòm sao mờ nằm giữa Tam giác Mùa hè, có tinh vân Quả Tạ (M27).",
                "Vul", "Anser", "Buổi tối tháng 7–10", 29));
        return ds;
    }

    // ===================== star_system =====================

    public static List<StarSystemEntity> heSao() {
        List<StarSystemEntity> ds = new ArrayList<>();
        ds.add(heSao("he_sirius", "Hệ Sirius", 2, 8.6));
        ds.add(heSao("he_alpha_centauri", "Hệ Alpha Centauri", 3, 4.37));
        ds.add(heSao("he_polaris", "Hệ Polaris", 3, 430.0));
        // --- Bổ sung ở phiên bản 2 ---
        ds.add(heSao("he_rigel", "Hệ Rigel", 4, 860.0));
        ds.add(heSao("he_antares", "Hệ Antares", 2, 550.0));
        ds.add(heSao("he_spica", "Hệ Spica", 2, 250.0));
        ds.add(heSao("he_procyon", "Hệ Procyon", 2, 11.46));
        ds.add(heSao("he_castor", "Hệ Castor", 6, 51.0));
        ds.add(heSao("he_capella", "Hệ Capella", 4, 42.9));
        ds.add(heSao("he_regulus", "Hệ Regulus", 4, 79.0));
        ds.add(heSao("he_fomalhaut", "Hệ Fomalhaut", 3, 25.1));
        // --- Bổ sung ở phiên bản 3: để có đủ icon hệ 5 sao và hệ 7 sao trở lên ---
        ds.add(heSao("he_epsilon_lyrae", "Hệ Epsilon Lyrae", 5, 162.0));
        ds.add(heSao("he_nu_scorpii", "Hệ Nu Scorpii", 7, 470.0));
        return ds;
    }

    // ===================== star =====================

    public static List<StarEntity> sao() {
        List<StarEntity> ds = new ArrayList<>();
        // --- Sao chính: hiện trong danh sách "Sao và hệ sao" ---
        ds.add(sao("mat_troi", "Mặt Trời", "Sun · Sol", "Sao lùn vàng (G2V)",
                "Ngôi sao ở trung tâm Hệ Mặt Trời, chiếm khoảng 99,8% khối lượng của cả hệ. "
                        + "Ánh sáng Mặt Trời mất khoảng 8 phút 20 giây để tới Trái Đất.",
                null, null, true, null, "G2V", -26.74, 5772, null, null, null,
                "Đường kính: ~1,39 triệu km\n"
                        + "Khoảng cách tới Trái Đất: 1 AU (~150 triệu km)\n"
                        + "Thời gian ánh sáng tới Trái Đất: ~8 phút 20 giây", 1));
        ds.add(sao("sirius", "Thiên Lang (Sirius)", "Sirius · Alpha Canis Majoris", "Hệ sao đôi",
                "Ngôi sao sáng nhất trên bầu trời đêm. Sirius là hệ sao đôi gồm sao chính Sirius A "
                        + "và sao lùn trắng Sirius B quay quanh nhau.",
                "he_sirius", "chom_canis_major", true, "Sirius A", "A1V", -1.46, 9940,
                "Trắng xanh lam", 8.6, 8.6, null, 2));
        ds.add(sao("betelgeuse", "Betelgeuse", "Betelgeuse · Alpha Orionis", "Sao siêu khổng lồ đỏ",
                "Ngôi sao màu đỏ cam ở vai chòm Orion, một trong những sao lớn nhất có thể thấy bằng "
                        + "mắt thường. Độ sáng của nó thay đổi theo thời gian.",
                null, "chom_orion", true, null, "M1–M2 Ia–ab", 0.5, 3600, "Đỏ cam", 500.0, 650.0,
                "Độ sáng: Thay đổi theo thời gian (sao biến quang)\n"
                        + "Ghi chú: Khoảng cách còn nhiều sai số", 3));
        ds.add(sao("polaris", "Sao Bắc Cực (Polaris)", "Polaris · Alpha Ursae Minoris", "Hệ nhiều sao",
                "Ngôi sao nằm rất gần cực Bắc thiên cầu nên gần như đứng yên trên bầu trời, "
                        + "từ lâu được dùng để xác định hướng Bắc. Polaris thực chất là một hệ nhiều sao.",
                "he_polaris", "chom_ursa_minor", true, "Polaris Aa", "F7Ib", 1.98, 6000,
                "Vàng trắng", 430.0, 430.0,
                "Sao chính: Polaris Aa, sao siêu khổng lồ vàng-trắng (F7)\n"
                        + "Quan sát ở Việt Nam: Thấp trên chân trời phía Bắc", 4));
        ds.add(sao("alpha_centauri", "Alpha Centauri", "Alpha Centauri · Rigil Kentaurus", "Hệ ba sao",
                "Hệ sao gần Mặt Trời nhất, gồm Alpha Centauri A, B và sao lùn đỏ Proxima Centauri. "
                        + "Proxima Centauri là ngôi sao đơn lẻ gần chúng ta nhất.",
                "he_alpha_centauri", "chom_centaurus", true, "Alpha Centauri A", "G2V", -0.27, 5790,
                "Vàng", 4.37, 4.37,
                "Ghi chú: Cấp sao biểu kiến là độ sáng gộp của A và B khi nhìn bằng mắt thường", 5));
        // --- Sao thành viên của hệ: không hiện trong danh sách, dùng cho thông số "Thành phần" ---
        ds.add(sao("sirius_b", "Sirius B", "Sirius B · Alpha Canis Majoris B", "Sao lùn trắng",
                "Sao lùn trắng quay quanh Sirius A với chu kỳ khoảng 50 năm. Nó chỉ to cỡ Trái Đất "
                        + "nhưng khối lượng gần bằng Mặt Trời.",
                "he_sirius", "chom_canis_major", false, "Sirius B", "DA2", 8.44, 25000,
                null, 8.6, 8.6, null, 6));
        ds.add(sao("alpha_centauri_b", "Alpha Centauri B", "Alpha Centauri B · Toliman", "Sao dãy chính loại K",
                "Sao thứ hai của hệ Alpha Centauri, nhỏ và mát hơn Mặt Trời một chút, "
                        + "quay quanh Alpha Centauri A với chu kỳ khoảng 80 năm.",
                "he_alpha_centauri", "chom_centaurus", false, "Alpha Centauri B", "K1V", 1.33, 5260,
                null, 4.37, 4.37, null, 7));
        ds.add(sao("proxima_centauri", "Proxima Centauri", "Proxima Centauri · Alpha Centauri C", "Sao lùn đỏ",
                "Ngôi sao gần Mặt Trời nhất nhưng quá mờ để nhìn bằng mắt thường. "
                        + "Proxima có ít nhất một hành tinh nằm trong vùng có thể có nước lỏng.",
                "he_alpha_centauri", "chom_centaurus", false, "Proxima Centauri", "M5.5Ve", 11.13, 3042,
                null, 4.24, 4.24, null, 8));
        // --- Bổ sung ở phiên bản 2 (5 dòng cuối là sao thành viên, không hiện trong danh sách) ---
        ds.add(sao("vega", "Chức Nữ (Vega)", "Vega · Alpha Lyrae", "Sao dãy chính loại A",
                "Ngôi sao sáng nhất chòm Thiên Cầm và là một đỉnh của Tam giác Mùa hè. Vega từng được dùng làm mốc để đo độ sáng của các sao khác.",
                null, "chom_lyra", true, null, "A0V", 0.03, 9600,
                "Trắng xanh lam", 25.0, 25.0, null, 9));
        ds.add(sao("altair", "Ngưu Lang (Altair)", "Altair · Alpha Aquilae", "Sao dãy chính loại A",
                "Ngôi sao sáng nhất chòm Thiên Ưng, quay rất nhanh nên bị dẹt ở hai cực. Altair là một đỉnh của Tam giác Mùa hè.",
                null, "chom_aquila", true, null, "A7V", 0.76, 7700,
                "Trắng", 16.7, 16.7, "Thời gian tự quay một vòng: Khoảng 9 giờ", 10));
        ds.add(sao("deneb", "Thiên Tân (Deneb)", "Deneb · Alpha Cygni", "Sao siêu khổng lồ trắng xanh",
                "Ngôi sao ở đuôi chòm Thiên Nga. Deneb ở rất xa nhưng vẫn sáng rõ vì công suất phát sáng cực lớn.",
                null, "chom_cygnus", true, null, "A2Ia", 1.25, 8500,
                "Trắng xanh lam", 1400.0, 2600.0, "Ghi chú: Khoảng cách còn nhiều sai số", 11));
        ds.add(sao("arcturus", "Đại Giác (Arcturus)", "Arcturus · Alpha Boötis", "Sao khổng lồ cam",
                "Ngôi sao sáng nhất nửa bầu trời phía Bắc, một sao khổng lồ đã dùng hết hydro trong lõi.",
                null, "chom_bootes", true, null, "K1.5III", -0.05, 4290,
                "Cam", 36.7, 36.7, null, 12));
        ds.add(sao("rigel", "Rigel", "Rigel · Beta Orionis", "Hệ nhiều sao",
                "Ngôi sao xanh trắng ở chân chòm Orion. Sao chính là siêu khổng lồ, có các sao đồng hành mờ hơn nhiều.",
                "he_rigel", "chom_orion", true, "Rigel A", "B8Ia", 0.13, 12100,
                "Trắng xanh lam", 860.0, 860.0, null, 13));
        ds.add(sao("aldebaran", "Aldebaran", "Aldebaran · Alpha Tauri", "Sao khổng lồ cam",
                "Ngôi sao màu cam đánh dấu mắt của chòm Kim Ngưu. Nó nằm cùng hướng với cụm sao Hyades nhưng gần chúng ta hơn nhiều.",
                null, "chom_taurus", true, null, "K5III", 0.86, 3900,
                "Cam", 65.0, 65.0, null, 14));
        ds.add(sao("antares", "Antares", "Antares · Alpha Scorpii", "Hệ sao đôi",
                "Sao siêu khổng lồ đỏ ở vị trí trái tim chòm Thiên Yết. Tên Antares nghĩa là \"đối thủ của Sao Hỏa\" vì có màu đỏ tương tự.",
                "he_antares", "chom_scorpius", true, "Antares A", "M1.5Iab–Ib", 1.06, 3660,
                "Đỏ cam", 550.0, 550.0, "Độ sáng: Thay đổi nhẹ theo thời gian (sao biến quang)", 15));
        ds.add(sao("spica", "Spica", "Spica · Alpha Virginis", "Hệ sao đôi",
                "Hệ gồm hai sao nóng ở rất gần nhau, quay quanh nhau chỉ trong khoảng 4 ngày.",
                "he_spica", "chom_virgo", true, "Spica A", "B1III–IV", 0.97, 25300,
                "Xanh lam", 250.0, 250.0, null, 16));
        ds.add(sao("procyon", "Procyon", "Procyon · Alpha Canis Minoris", "Hệ sao đôi",
                "Một trong những sao sáng gần chúng ta nhất, gồm sao chính vàng trắng và một sao lùn trắng rất mờ.",
                "he_procyon", "chom_canis_minor", true, "Procyon A", "F5IV–V", 0.34, 6530,
                "Vàng trắng", 11.46, 11.46, null, 17));
        ds.add(sao("pollux", "Pollux", "Pollux · Beta Geminorum", "Sao khổng lồ cam",
                "Ngôi sao sáng nhất chòm Song Tử và là một trong những sao khổng lồ gần Mặt Trời nhất. Có một hành tinh quay quanh nó.",
                null, "chom_gemini", true, null, "K0III", 1.14, 4600,
                "Cam", 33.8, 33.8, null, 18));
        ds.add(sao("castor", "Castor", "Castor · Alpha Geminorum", "Hệ sáu sao",
                "Bằng mắt thường chỉ thấy một chấm sáng, nhưng Castor thực ra là hệ sáu sao gồm ba cặp sao đôi.",
                "he_castor", "chom_gemini", true, "Castor Aa", "A1V", 1.58, 10300,
                "Trắng", 51.0, 51.0, "Ghi chú: Cấp sao biểu kiến là độ sáng gộp của cả hệ khi nhìn bằng mắt thường", 19));
        ds.add(sao("capella", "Capella", "Capella · Alpha Aurigae", "Hệ bốn sao",
                "Ngôi sao vàng sáng nhất chòm Ngự Phu. Hệ gồm một cặp sao khổng lồ vàng và một cặp sao lùn đỏ ở xa hơn.",
                "he_capella", "chom_auriga", true, "Capella Aa", "K0III", 0.08, 4970,
                "Vàng", 42.9, 42.9, "Ghi chú: Cấp sao biểu kiến là độ sáng gộp của hai sao khổng lồ", 20));
        ds.add(sao("regulus", "Regulus", "Regulus · Alpha Leonis", "Hệ bốn sao",
                "Ngôi sao sáng nhất chòm Sư Tử. Sao chính quay nhanh đến mức phình ra ở xích đạo.",
                "he_regulus", "chom_leo", true, "Regulus A", "B8IVn", 1.4, 11700,
                "Trắng xanh lam", 79.0, 79.0, "Ghi chú: Nhiệt độ khác nhau giữa cực và xích đạo do sao quay nhanh", 21));
        ds.add(sao("fomalhaut", "Bắc Lạc Sư Môn (Fomalhaut)", "Fomalhaut · Alpha Piscis Austrini", "Hệ ba sao",
                "Ngôi sao trẻ có đĩa bụi rộng bao quanh, đã được kính Hubble và James Webb chụp ảnh.",
                "he_fomalhaut", "chom_piscis_austrinus", true, "Fomalhaut A", "A3V", 1.16, 8600,
                "Trắng", 25.1, 25.1, null, 22));
        ds.add(sao("canopus", "Lão Nhân (Canopus)", "Canopus · Alpha Carinae", "Sao khổng lồ sáng",
                "Ngôi sao sáng thứ hai bầu trời đêm sau Sirius. Các tàu vũ trụ thường dùng Canopus để định hướng.",
                null, "chom_carina", true, null, "A9II", -0.74, 7400,
                "Vàng trắng", 310.0, 310.0, null, 23));
        ds.add(sao("sao_barnard", "Sao Barnard", "Barnard's Star", "Sao lùn đỏ",
                "Ngôi sao đơn gần Mặt Trời nhất và là sao di chuyển nhanh nhất trên bầu trời khi nhìn từ Trái Đất. Quá mờ để thấy bằng mắt thường.",
                null, "chom_ophiuchus", true, null, "M4V", 9.5, 3200,
                "Đỏ", 5.96, 5.96, null, 24));
        ds.add(sao("trappist_1", "TRAPPIST-1", "TRAPPIST-1 · 2MASS J23062928-0502285", "Sao lùn đỏ",
                "Sao lùn đỏ rất nhỏ và mát, có bảy hành tinh đá cỡ Trái Đất. Vài hành tinh trong số đó nằm ở vùng có thể có nước lỏng.",
                null, "chom_aquarius", true, null, "M8V", 18.8, 2570,
                "Đỏ", 40.7, 40.7, "Số hành tinh đã biết: 7", 25));
        ds.add(sao("antares_b", "Antares B", "Antares B · Alpha Scorpii B", "Sao dãy chính loại B",
                "Sao đồng hành nóng của Antares, bị ánh sáng của sao chính lấn át nên khó quan sát.",
                "he_antares", "chom_scorpius", false, "Antares B", "B2.5V", 5.5, 18500,
                null, 550.0, 550.0, null, 26));
        ds.add(sao("spica_b", "Spica B", "Spica B · Alpha Virginis B", "Sao dãy chính loại B",
                "Sao nhỏ hơn trong cặp Spica, ở rất gần sao chính.",
                "he_spica", "chom_virgo", false, "Spica B", "B2V", null, 20900,
                null, 250.0, 250.0, null, 27));
        ds.add(sao("procyon_b", "Procyon B", "Procyon B · Alpha Canis Minoris B", "Sao lùn trắng",
                "Sao lùn trắng quay quanh Procyon A với chu kỳ khoảng 41 năm.",
                "he_procyon", "chom_canis_minor", false, "Procyon B", "DQZ", 10.7, 7740,
                null, 11.46, 11.46, null, 28));
        ds.add(sao("capella_ab", "Capella Ab", "Capella Ab · Alpha Aurigae Ab", "Sao khổng lồ vàng",
                "Sao khổng lồ thứ hai của hệ Capella, quay quanh Capella Aa với chu kỳ khoảng 104 ngày.",
                "he_capella", "chom_auriga", false, "Capella Ab", "G1III", null, 5730,
                null, 42.9, 42.9, null, 29));
        ds.add(sao("fomalhaut_b_sao", "Fomalhaut B", "Fomalhaut B · TW Piscis Austrini", "Sao dãy chính loại K",
                "Sao thứ hai của hệ Fomalhaut, nằm cách sao chính gần 1 năm ánh sáng.",
                "he_fomalhaut", "chom_piscis_austrinus", false, "Fomalhaut B", "K4Ve", 6.48, 4600,
                null, 24.8, 24.8, null, 30));
        // --- Bổ sung ở phiên bản 3: sao lùn trắng đơn, hệ 5 sao, hệ 7 sao ---
        ds.add(sao("van_maanen", "Sao Van Maanen", "Van Maanen's Star · Van Maanen 2", "Sao lùn trắng",
                "Sao lùn trắng đơn lẻ gần Mặt Trời nhất, nằm trong chòm Song Ngư. Nó quá mờ để nhìn bằng mắt "
                        + "thường dù chỉ cách chúng ta khoảng 14 năm ánh sáng.",
                null, null, true, null, "DZ7", 12.38, 6000, "Trắng ngà", 14.1, 14.1,
                "Chòm sao: Song Ngư (Pisces)", 31));
        ds.add(sao("epsilon_lyrae", "Sao Đôi Kép (Epsilon Lyrae)", "Epsilon Lyrae · Double Double", "Hệ năm sao",
                "Nhìn bằng mắt thường là một chấm mờ cạnh sao Chức Nữ. Qua ống nhòm tách thành hai sao ε¹ và ε², "
                        + "qua kính thiên văn mỗi sao lại tách đôi, nên được gọi là \"sao đôi kép\".",
                "he_epsilon_lyrae", "chom_lyra", true, "ε¹ Lyrae A", "A4V", 4.7, 8200, "Trắng", 162.0, 162.0,
                "Ghi chú: Cấp sao là độ sáng gộp của cặp ε¹. Sao thứ năm rất mờ, chưa có trong dữ liệu", 32));
        ds.add(sao("nu_scorpii", "Jabbah (Nu Scorpii)", "Nu Scorpii · Jabbah", "Hệ bảy sao",
                "Hệ sao trong chòm Bọ Cạp, gồm ít nhất bảy ngôi sao. Qua kính thiên văn nhỏ có thể tách "
                        + "thành hai cặp sao sáng.",
                "he_nu_scorpii", "chom_scorpius", true, "ν Scorpii Aa", "B2IV", 4.0, 22000, "Trắng xanh",
                470.0, 470.0,
                "Ghi chú: Chỉ sao chính có trong dữ liệu, 6 sao còn lại hiện màu xám", 33));
        ds.add(sao("epsilon_lyrae_b", "ε¹ Lyrae B", "Epsilon¹ Lyrae B", "Sao dãy chính loại F",
                "Sao đồng hành của ε¹ Lyrae A.",
                "he_epsilon_lyrae", "chom_lyra", false, "ε¹ Lyrae B", "F1V", 6.0, 7000,
                null, 162.0, 162.0, null, 34));
        ds.add(sao("epsilon_lyrae_c", "ε² Lyrae C", "Epsilon² Lyrae C", "Sao dãy chính loại A",
                "Sao sáng hơn trong cặp ε².",
                "he_epsilon_lyrae", "chom_lyra", false, "ε² Lyrae C", "A8Vn", 5.1, 7600,
                null, 162.0, 162.0, null, 35));
        ds.add(sao("epsilon_lyrae_d", "ε² Lyrae D", "Epsilon² Lyrae D", "Sao dãy chính loại F",
                "Sao mờ hơn trong cặp ε².",
                "he_epsilon_lyrae", "chom_lyra", false, "ε² Lyrae D", "F0Vn", 5.4, 7200,
                null, 162.0, 162.0, null, 36));
        return ds;
    }

    // ===================== deep_sky_object =====================

    public static List<DeepSkyObjectEntity> thienTheSau() {
        List<DeepSkyObjectEntity> ds = new ArrayList<>();
        ds.add(thienTheSau("andromeda", "Thiên hà Andromeda", "Andromeda Galaxy · M31", "Thiên hà xoắn ốc",
                "Thiên hà xoắn ốc lớn gần Ngân Hà nhất. Trong đêm tối, không ô nhiễm ánh sáng, "
                        + "có thể thấy nó bằng mắt thường như một vệt mờ.",
                "chom_andromeda", "M31", 2_500_000.0, true, null, 1));
        ds.add(thienTheSau("tinh_van_orion", "Tinh vân Orion", "Orion Nebula · M42", "Tinh vân phát xạ",
                "Vùng hình thành sao gần Trái Đất, nằm ở \"thanh kiếm\" của chòm Orion. "
                        + "Có thể nhìn thấy bằng mắt thường như một đốm mờ.",
                "chom_orion", "M42", 1344.0, true, null, 2));
        ds.add(thienTheSau("pleiades", "Cụm sao Tua Rua", "Pleiades · M45", "Cụm sao mở",
                "Cụm sao mở gồm các sao trẻ, nóng màu xanh lam. Bằng mắt thường thường thấy được "
                        + "khoảng 6–7 ngôi sao.",
                "chom_taurus", "M45", 444.0, true, null, 3));
        ds.add(thienTheSau("tinh_van_con_cua", "Tinh vân Con Cua", "Crab Nebula · M1", "Tàn dư siêu tân tinh",
                "Đám mây khí đang giãn nở, là tàn dư của vụ nổ siêu tân tinh được các nhà thiên văn "
                        + "Trung Hoa ghi lại năm 1054. Ở trung tâm có một sao xung quay khoảng 30 vòng mỗi giây.",
                "chom_taurus", "M1", 6500.0, false, "Năm siêu tân tinh được ghi nhận: 1054", 4));
        // --- Bổ sung ở phiên bản 2 ---
        ds.add(thienTheSau("cum_sao_vu_tien", "Cụm sao cầu Vũ Tiên", "Hercules Globular Cluster · M13", "Cụm sao cầu",
                "Cụm sao cầu sáng nhất bầu trời phía Bắc, chứa vài trăm nghìn ngôi sao già. Năm 1974, đài Arecibo đã gửi một thông điệp vô tuyến về phía cụm này.",
                "chom_hercules", "M13", 25000.0, null, "Ghi chú: Trời rất tối mới thấy lờ mờ bằng mắt thường", 5));
        ds.add(thienTheSau("thien_ha_xoay_nuoc", "Thiên hà Xoáy Nước", "Whirlpool Galaxy · M51", "Thiên hà xoắn ốc",
                "Thiên hà xoắn ốc nhìn chính diện, các nhánh xoắn rất rõ. Nó đang tương tác với một thiên hà nhỏ hơn ở bên cạnh (NGC 5195).",
                "chom_canes_venatici", "M51", 31000000.0, false, null, 6));
        ds.add(thienTheSau("tinh_van_chiec_nhan", "Tinh vân Chiếc Nhẫn", "Ring Nebula · M57", "Tinh vân hành tinh",
                "Lớp khí do một ngôi sao giống Mặt Trời thổi ra vào cuối đời, trông như chiếc nhẫn qua kính thiên văn.",
                "chom_lyra", "M57", 2570.0, false, null, 7));
        ds.add(thienTheSau("tinh_van_qua_ta", "Tinh vân Quả Tạ", "Dumbbell Nebula · M27", "Tinh vân hành tinh",
                "Tinh vân hành tinh đầu tiên được phát hiện (Charles Messier, năm 1764), đủ sáng để thấy bằng ống nhòm.",
                "chom_vulpecula", "M27", 1360.0, false, null, 8));
        ds.add(thienTheSau("thien_ha_sombrero", "Thiên hà Mũ Vành Rộng", "Sombrero Galaxy · M104", "Thiên hà xoắn ốc nhìn nghiêng",
                "Thiên hà có dải bụi tối vắt ngang và phần trung tâm rất sáng, trông giống chiếc mũ sombrero.",
                "chom_virgo", "M104", 31000000.0, false, null, 9));
        ds.add(thienTheSau("thien_ha_m87", "Thiên hà M87", "Messier 87 · Virgo A", "Thiên hà elip",
                "Thiên hà elip khổng lồ ở cụm thiên hà Xử Nữ. Lỗ đen ở tâm M87 là lỗ đen đầu tiên được chụp ảnh, công bố năm 2019.",
                "chom_virgo", "M87", 53500000.0, false, null, 10));
        ds.add(thienTheSau("thien_ha_tam_giac", "Thiên hà Tam Giác", "Triangulum Galaxy · M33", "Thiên hà xoắn ốc",
                "Thiên hà lớn thứ ba trong Nhóm Địa phương, sau Andromeda và Ngân Hà.",
                "chom_triangulum", "M33", 2730000.0, null, "Ghi chú: Trời rất tối mới thấy lờ mờ bằng mắt thường", 11));
        ds.add(thienTheSau("tinh_van_dam_pha", "Tinh vân Đầm Phá", "Lagoon Nebula · M8", "Tinh vân phát xạ",
                "Đám mây khí lớn đang hình thành sao trong chòm Nhân Mã, thấy rõ qua ống nhòm.",
                "chom_sagittarius", "M8", 4100.0, true, null, 12));
        ds.add(thienTheSau("tinh_van_omega", "Tinh vân Omega", "Omega Nebula · Swan Nebula · M17", "Tinh vân phát xạ",
                "Vùng hình thành sao sáng trong chòm Nhân Mã, còn được gọi là tinh vân Thiên Nga vì hình dáng của nó.",
                "chom_sagittarius", "M17", 5500.0, false, null, 13));
        ds.add(thienTheSau("cum_sao_to_ong", "Cụm sao Tổ Ong", "Beehive Cluster · Praesepe · M44", "Cụm sao mở",
                "Cụm sao mở gần Trái Đất, chứa khoảng một nghìn ngôi sao. Người xưa đã nhìn thấy nó như một vệt mờ.",
                "chom_cancer", "M44", 610.0, true, null, 14));
        ds.add(thienTheSau("thien_ha_bode", "Thiên hà Bode", "Bode's Galaxy · M81", "Thiên hà xoắn ốc",
                "Thiên hà xoắn ốc sáng trong chòm Đại Hùng, ở gần thiên hà Điếu Xì Gà (M82).",
                "chom_ursa_major", "M81", 12000000.0, false, null, 15));
        ds.add(thienTheSau("thien_ha_xi_ga", "Thiên hà Điếu Xì Gà", "Cigar Galaxy · M82", "Thiên hà bùng phát sao",
                "Thiên hà nhìn nghiêng có tốc độ sinh sao rất cao do tương tác với thiên hà M81.",
                "chom_ursa_major", "M82", 12000000.0, false, null, 16));
        ds.add(thienTheSau("cum_sao_ptolemy", "Cụm sao Ptolemy", "Ptolemy Cluster · M7", "Cụm sao mở",
                "Cụm sao sáng gần đuôi chòm Thiên Yết, được Ptolemy ghi lại từ thế kỷ 2.",
                "chom_scorpius", "M7", 980.0, true, null, 17));
        ds.add(thienTheSau("cum_sao_m4", "Cụm sao cầu M4", "Messier 4 · NGC 6121", "Cụm sao cầu",
                "Một trong những cụm sao cầu gần Trái Đất nhất, nằm ngay cạnh sao Antares nên dễ tìm.",
                "chom_scorpius", "M4", 6000.0, false, null, 18));
        ds.add(thienTheSau("omega_centauri", "Omega Centauri", "Omega Centauri · NGC 5139", "Cụm sao cầu",
                "Cụm sao cầu lớn nhất của Ngân Hà, chứa khoảng 10 triệu ngôi sao. Có thể nó là phần lõi còn lại của một thiên hà nhỏ.",
                "chom_centaurus", null, 17000.0, true, null, 19));
        // --- Bổ sung ở phiên bản 3: mỗi loại deep-sky (ma_loai) có ít nhất một thiên thể ---
        ds.add(thienTheSau("thien_ha_m83", "Thiên hà Chong Chóng Phương Nam", "Southern Pinwheel Galaxy · M83",
                "Thiên hà xoắn ốc có thanh ngang",
                "Thiên hà có các nhánh xoắn mọc ra từ một thanh sao chạy qua tâm. Đây là một trong những thiên hà "
                        + "xoắn ốc có thanh gần và sáng nhất.",
                null, "M83", 15_000_000.0, false, "Chòm sao: Trường Xà (Hydra)\nCấp sao biểu kiến: 7,5", 20));
        ds.add(thienTheSau("thien_ha_m32", "Thiên hà M32", "Messier 32 · NGC 221", "Thiên hà elip lùn",
                "Thiên hà elip nhỏ quay quanh thiên hà Andromeda. Qua kính thiên văn nó hiện như một chấm mờ "
                        + "sát rìa Andromeda.",
                "chom_andromeda", "M32", 2_490_000.0, false, "Cấp sao biểu kiến: 8,1", 21));
        ds.add(thienTheSau("thien_ha_m84", "Thiên hà M84", "Messier 84 · NGC 4374", "Thiên hà hình thấu kính",
                "Thiên hà có đĩa nhưng không có nhánh xoắn rõ, nằm trong đám thiên hà Xử Nữ.",
                "chom_virgo", "M84", 60_000_000.0, false, "Cấp sao biểu kiến: 10,1", 22));
        ds.add(thienTheSau("dam_may_magellan_lon", "Đám mây Magellan Lớn", "Large Magellanic Cloud · LMC",
                "Thiên hà vô định hình",
                "Thiên hà vệ tinh của Ngân Hà, không có hình dạng cân đối. Ở bán cầu Nam có thể thấy nó bằng mắt "
                        + "thường như một mảng mây sáng.",
                null, null, 160_000.0, true,
                "Chòm sao: Kiếm Ngư (Dorado)\nCấp sao biểu kiến: 0,9\nQuan sát ở Việt Nam: Không thấy được, chỉ thấy ở bán cầu Nam", 23));
        ds.add(thienTheSau("thien_ha_antennae", "Thiên hà Râu (Antennae)", "Antennae Galaxies · NGC 4038/4039",
                "Cặp thiên hà đang va chạm",
                "Hai thiên hà đang va chạm, lực hấp dẫn kéo ra hai dải sao dài trông như râu côn trùng.",
                null, null, 45_000_000.0, false, "Chòm sao: Ô Nha (Corvus)\nCấp sao biểu kiến: 10,3", 24));
        ds.add(thienTheSau("tinh_van_m78", "Tinh vân M78", "Messier 78 · NGC 2068", "Tinh vân phản xạ",
                "Đám bụi phản chiếu ánh sáng của các sao trẻ gần đó, nên có màu xanh nhạt. Nằm trong chòm Lạp Hộ.",
                "chom_orion", "M78", 1_350.0, false, "Cấp sao biểu kiến: 8,3", 25));
        ds.add(thienTheSau("tinh_van_dau_ngua", "Tinh vân Đầu Ngựa", "Horsehead Nebula · Barnard 33", "Tinh vân tối",
                "Đám bụi dày che ánh sáng của tinh vân phát xạ phía sau, tạo thành hình đầu ngựa màu đen.",
                "chom_orion", null, 1_375.0, false, null, 26));
        ds.add(thienTheSau("dam_may_sao_nhan_ma", "Đám mây sao Nhân Mã", "Small Sagittarius Star Cloud · M24",
                "Đám mây sao",
                "Một vùng dày sao của Ngân Hà, nhìn qua khe hở giữa các đám bụi. Không phải cụm sao thật.",
                "chom_sagittarius", "M24", 10_000.0, true, "Cấp sao biểu kiến: 4,6", 27));
        ds.add(thienTheSau("nhom_sao_m73", "Nhóm sao M73", "Messier 73 · NGC 6994", "Nhóm sao tình cờ (asterism)",
                "Bốn ngôi sao trông như nằm gần nhau, nhưng thực ra ở các khoảng cách rất khác nhau và không "
                        + "liên quan tới nhau.",
                "chom_aquarius", "M73", null, false,
                "Cấp sao biểu kiến: 9\nGhi chú: Không có khoảng cách chung vì các sao không cùng một cụm", 28));
        ds.add(thienTheSau("sao_doi_m40", "Winnecke 4 (M40)", "Messier 40 · Winnecke 4", "Sao đôi quang học",
                "Hai ngôi sao chỉ tình cờ nằm cùng hướng nhìn từ Trái Đất, không quay quanh nhau.",
                "chom_ursa_major", "M40", null, false,
                "Cấp sao biểu kiến: 9,6 và 10,1\nGhi chú: Hai sao ở hai khoảng cách khác nhau", 29));
        return ds;
    }

    // ===================== solar_body =====================

    public static List<SolarBodyEntity> thienTheHeMatTroi() {
        List<SolarBodyEntity> ds = new ArrayList<>();
        ds.add(thienTheHeMatTroi("sao_thuy", "Sao Thủy", "Mercury", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh đất đá",
                "Sao Thủy là hành tinh gần Mặt Trời nhất và nhỏ nhất trong tám hành tinh. Bề mặt có nhiều hố va chạm, nhiệt độ ngày và đêm chênh lệch rất lớn.",
                null, "Xám", 4879.0, 0.39,
                "Khoảng 88 ngày Trái Đất", "Khoảng 58,6 ngày Trái Đất",
                0, null, "2026-11-18", null, 1));
        ds.add(thienTheHeMatTroi("sao_kim", "Sao Kim", "Venus", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh đất đá",
                "Sao Kim là hành tinh nóng nhất Hệ Mặt Trời do khí quyển dày giữ nhiệt. Khi nhìn từ Trái Đất, nó thường được gọi là sao Mai hoặc sao Hôm.",
                null, "Trắng ngà, vàng nhạt", 12104.0, 0.72,
                "Khoảng 225 ngày Trái Đất", "Khoảng 243 ngày Trái Đất, quay ngược chiều so với Trái Đất",
                0, null, "2026-11-18", null, 2));
        ds.add(thienTheHeMatTroi("trai_dat", "Trái Đất", "Earth", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh đất đá",
                "Trái Đất là ngôi nhà của chúng ta, có đại dương nước lỏng và khí quyển phù hợp với sự sống. Đây là nơi duy nhất hiện được xác nhận có sự sống.",
                null, "Xanh lam, trắng, xanh lục và nâu", 12742.0, 1.0,
                "Khoảng 365 ngày Trái Đất", "Khoảng 23 giờ 56 phút",
                1, "Mặt Trăng", "2026-11-18", null, 3));
        ds.add(thienTheHeMatTroi("sao_hoa", "Sao Hỏa", "Mars", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh đất đá",
                "Sao Hỏa được gọi là hành tinh đỏ vì bề mặt chứa các khoáng vật oxit sắt. Nó có núi lửa khổng lồ và dấu vết của nước từng chảy trong quá khứ.",
                "mars", "Đỏ cam", 6779.0, 1.52,
                "Khoảng 687 ngày Trái Đất", "Khoảng 24 giờ 37 phút",
                2, "Phobos, Deimos", "2026-11-18", null, 4));
        ds.add(thienTheHeMatTroi("sao_moc", "Sao Mộc", "Jupiter", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh khí khổng lồ",
                "Sao Mộc là hành tinh lớn nhất Hệ Mặt Trời, nổi bật với các dải mây và cơn bão khổng lồ mang tên Vết Đỏ Lớn.",
                null, "Trắng kem, nâu và cam", 139822.0, 5.2,
                "Khoảng 11,9 năm Trái Đất", "Khoảng 9 giờ 55 phút",
                115, "Io, Europa, Ganymede, Callisto", "2026-11-18", null, 5));
        ds.add(thienTheHeMatTroi("sao_tho", "Sao Thổ", "Saturn", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh khí khổng lồ",
                "Sao Thổ nổi tiếng với hệ vành đai rộng và sáng, chủ yếu gồm các hạt băng. Đây là hành tinh lớn thứ hai trong Hệ Mặt Trời.",
                null, "Vàng nhạt", 116464.0, 9.57,
                "Khoảng 29,4 năm Trái Đất", "Khoảng 10 giờ 39 phút",
                293, "Titan, Enceladus, Mimas, Iapetus", "2026-11-18", null, 6));
        ds.add(thienTheHeMatTroi("sao_thien_vuong", "Sao Thiên Vương", "Uranus", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh băng khổng lồ",
                "Sao Thiên Vương có màu xanh lam lục nhạt và trục quay nghiêng rất lớn, khiến nó gần như lăn trên quỹ đạo quanh Mặt Trời.",
                null, "Xanh lam lục nhạt", 50724.0, 19.16,
                "Khoảng 84 năm Trái Đất", "Khoảng 17 giờ 14 phút, quay ngược chiều so với Trái Đất",
                29, "Titania, Oberon, Ariel, Umbriel, Miranda", "2026-11-18", null, 7));
        ds.add(thienTheHeMatTroi("sao_hai_vuong", "Sao Hải Vương", "Neptune", SolarBodyEntity.LOAI_HANH_TINH,
                "Hành tinh băng khổng lồ",
                "Sao Hải Vương là hành tinh xa Mặt Trời nhất trong tám hành tinh. Khí quyển của nó có những cơn bão lớn và các luồng gió cực mạnh.",
                null, "Xanh lam lục nhạt, hơi xanh hơn Sao Thiên Vương", 49244.0, 30.18,
                "Khoảng 165 năm Trái Đất", "Khoảng 16 giờ 7 phút",
                16, "Triton, Nereid, Proteus", "2026-11-18", null, 8));
        ds.add(thienTheHeMatTroi("sao_diem_vuong", "Sao Diêm Vương", "Pluto", SolarBodyEntity.LOAI_HANH_TINH_LUN,
                "Hành tinh lùn",
                "Sao Diêm Vương là một hành tinh lùn có bề mặt đá và băng. Từng được xem là hành tinh thứ chín, nó được phân loại lại thành hành tinh lùn năm 2006.",
                null, "Nâu đỏ, trắng ngà và xám", 2377.0, 39.48,
                "Khoảng 248 năm Trái Đất", "Khoảng 6,4 ngày Trái Đất",
                5, "Charon, Nix, Hydra", "2026-11-18", null, 9));
        // Sao chổi: chưa có khoảng cách trung bình nên xếp cuối danh sách Hệ Mặt Trời.
        ds.add(thienTheHeMatTroi("sao_choi_halley", "Sao chổi Halley", "1P/Halley", SolarBodyEntity.LOAI_SAO_CHOI,
                "Sao chổi chu kỳ ngắn",
                "Sao chổi nổi tiếng nhất, quay lại gần Mặt Trời khoảng 76 năm một lần và có thể "
                        + "thấy bằng mắt thường.",
                null, null, null, null,
                "~76 năm", null,
                null, null, null,
                "Lần xuất hiện gần nhất: 1986\nLần xuất hiện tới: 2061", 10));
        // --- Bổ sung ở phiên bản 2 ---
        ds.add(thienTheHeMatTroi("ceres", "Ceres", "Ceres · 1 Ceres", SolarBodyEntity.LOAI_HANH_TINH_LUN,
                "Hành tinh lùn",
                "Thiên thể lớn nhất vành đai tiểu hành tinh và là hành tinh lùn gần Mặt Trời nhất. Tàu Dawn đã bay quanh Ceres từ năm 2015 đến 2018.",
                null, "Xám", 939.0, 2.77,
                "Khoảng 4,6 năm Trái Đất", "Khoảng 9 giờ 4 phút",
                0, null, null, null, 11));
        ds.add(thienTheHeMatTroi("eris", "Eris", "Eris · 136199 Eris", SolarBodyEntity.LOAI_HANH_TINH_LUN,
                "Hành tinh lùn",
                "Hành tinh lùn nặng nhất đã biết, kích thước gần bằng Sao Diêm Vương. Việc phát hiện ra Eris là một lý do khiến Sao Diêm Vương được phân loại lại năm 2006.",
                null, "Trắng xám", 2326.0, 67.9,
                "Khoảng 559 năm Trái Đất", "Khoảng 15,8 ngày Trái Đất",
                1, "Dysnomia", null, null, 12));
        ds.add(thienTheHeMatTroi("haumea", "Haumea", "Haumea · 136108 Haumea", SolarBodyEntity.LOAI_HANH_TINH_LUN,
                "Hành tinh lùn",
                "Hành tinh lùn có hình quả trứng dài vì quay rất nhanh. Haumea có hai vệ tinh và một vành đai.",
                null, "Trắng xám", 1540.0, 43.1,
                "Khoảng 283 năm Trái Đất", "Khoảng 3,9 giờ",
                2, "Hiʻiaka, Namaka", null, null, 13));
        ds.add(thienTheHeMatTroi("makemake", "Makemake", "Makemake · 136472 Makemake", SolarBodyEntity.LOAI_HANH_TINH_LUN,
                "Hành tinh lùn",
                "Hành tinh lùn sáng ở vành đai Kuiper, bề mặt phủ băng methane và có màu nâu đỏ.",
                null, "Nâu đỏ", 1430.0, 45.5,
                "Khoảng 306 năm Trái Đất", "Khoảng 22,8 giờ (chưa chắc chắn)",
                1, null, null, null, 14));
        ds.add(thienTheHeMatTroi("vesta", "Vesta", "Vesta · 4 Vesta", SolarBodyEntity.LOAI_TIEU_HANH_TINH,
                "Tiểu hành tinh",
                "Tiểu hành tinh sáng nhất nhìn từ Trái Đất, đôi khi thấy được bằng mắt thường. Tàu Dawn đã bay quanh Vesta năm 2011–2012.",
                null, "Xám", 525.0, 2.36,
                "Khoảng 3,6 năm Trái Đất", "Khoảng 5,3 giờ",
                null, null, null, null, 15));
        ds.add(thienTheHeMatTroi("pallas", "Pallas", "Pallas · 2 Pallas", SolarBodyEntity.LOAI_TIEU_HANH_TINH,
                "Tiểu hành tinh",
                "Tiểu hành tinh thứ hai được phát hiện (năm 1802), có quỹ đạo nghiêng nhiều so với các hành tinh.",
                null, "Xám", 511.0, 2.77,
                "Khoảng 4,6 năm Trái Đất", "Khoảng 7,8 giờ",
                null, null, null, null, 16));
        ds.add(thienTheHeMatTroi("bennu", "Bennu", "Bennu · 101955 Bennu", SolarBodyEntity.LOAI_TIEU_HANH_TINH,
                "Tiểu hành tinh gần Trái Đất",
                "Tiểu hành tinh nhỏ có quỹ đạo gần Trái Đất. Tàu OSIRIS-REx đã lấy mẫu đất đá của Bennu và đưa về Trái Đất năm 2023.",
                null, "Xám đen", 0.49, 1.13,
                "Khoảng 437 ngày Trái Đất", "Khoảng 4,3 giờ",
                null, null, null, null, 17));
        ds.add(thienTheHeMatTroi("sao_choi_encke", "Sao chổi Encke", "2P/Encke", SolarBodyEntity.LOAI_SAO_CHOI,
                "Sao chổi chu kỳ ngắn",
                "Sao chổi có chu kỳ thuộc loại ngắn nhất đã biết. Bụi của nó tạo ra mưa sao băng Taurid vào tháng 10–11.",
                null, null, null, null,
                "~3,3 năm", null,
                null, null, null, null, 18));
        ds.add(thienTheHeMatTroi("sao_choi_hale_bopp", "Sao chổi Hale-Bopp", "C/1995 O1 (Hale-Bopp)", SolarBodyEntity.LOAI_SAO_CHOI,
                "Sao chổi chu kỳ dài",
                "Một trong những sao chổi sáng nhất thế kỷ 20, thấy được bằng mắt thường trong khoảng 18 tháng.",
                null, null, null, null,
                "Khoảng 2.500 năm", null,
                null, null, null, "Lần xuất hiện gần nhất: 1997", 19));
        // --- Bổ sung ở phiên bản 3: vệ tinh (có parent_id). Khoảng cách tới Mặt Trời lấy theo hành tinh mẹ
        // nên trong danh sách vệ tinh đứng ngay sau hành tinh của nó. ---
        SolarBodyEntity matTrang = thienTheHeMatTroi("mat_trang", "Mặt Trăng", "Moon · Luna", SolarBodyEntity.LOAI_VE_TINH,
                "Vệ tinh tự nhiên của Trái Đất",
                "Vệ tinh duy nhất của Trái Đất và là thiên thể sáng nhất trên bầu trời đêm. Mặt Trăng luôn quay "
                        + "một mặt về phía Trái Đất.",
                null, "Xám", 3474.8, 1.0,
                "Khoảng 27,3 ngày quanh Trái Đất", "Khoảng 27,3 ngày (bằng chu kỳ quỹ đạo)",
                null, null, null, "Khoảng cách tới Trái Đất: Khoảng 384.400 km", 20);
        matTrang.parentId = "trai_dat";
        ds.add(matTrang);
        SolarBodyEntity titan = thienTheHeMatTroi("titan", "Titan", "Titan · Saturn VI", SolarBodyEntity.LOAI_VE_TINH,
                "Vệ tinh lớn nhất của Sao Thổ",
                "Vệ tinh duy nhất trong Hệ Mặt Trời có bầu khí quyển dày. Trên bề mặt có hồ và sông chứa methane lỏng.",
                null, "Vàng cam", 5149.5, 9.57,
                "Khoảng 15,9 ngày quanh Sao Thổ", "Khoảng 15,9 ngày (bằng chu kỳ quỹ đạo)",
                null, null, null, null, 21);
        titan.parentId = "sao_tho";
        ds.add(titan);
        return ds;
    }

    // ===================== Hàm tạo từng dòng =====================

    private static ConstellationEntity chomSao(String id, String ten, String tenKhac, String phanLoai,
                                               String moTa, String maIAU, String saoSangNhat,
                                               String muaQuanSat, int thuTu) {
        ConstellationEntity e = new ConstellationEntity();
        e.id = id;
        e.ten = ten;
        e.tenKhac = tenKhac;
        e.phanLoai = phanLoai;
        e.moTa = moTa;
        e.maIAU = maIAU;
        e.saoSangNhat = saoSangNhat;
        e.muaQuanSat = muaQuanSat;
        e.thuTu = thuTu;
        return e;
    }

    private static StarSystemEntity heSao(String id, String ten, int soThanhPhan, Double khoangCach) {
        StarSystemEntity e = new StarSystemEntity();
        e.id = id;
        e.ten = ten;
        e.soThanhPhan = soThanhPhan;
        e.khoangCachNamAnhSang = khoangCach;
        return e;
    }

    private static StarEntity sao(String id, String ten, String tenKhac, String phanLoai, String moTa,
                                  String systemId, String constellationId, boolean laSaoChinh,
                                  String tenThanhPhan, String loaiQuangPho, Double capSaoBieuKien,
                                  Integer nhietDoK, String mauSac, Double khoangCachMin,
                                  Double khoangCachMax, String thongTinThem, int thuTu) {
        StarEntity e = new StarEntity();
        e.id = id;
        e.ten = ten;
        e.tenKhac = tenKhac;
        e.phanLoai = phanLoai;
        e.moTa = moTa;
        e.systemId = systemId;
        e.constellationId = constellationId;
        e.laSaoChinh = laSaoChinh;
        e.tenThanhPhan = tenThanhPhan;
        e.loaiQuangPho = loaiQuangPho;
        e.capSaoBieuKien = capSaoBieuKien;
        e.nhietDoK = nhietDoK;
        e.mauSac = mauSac;
        e.khoangCachMinNamAnhSang = khoangCachMin;
        e.khoangCachMaxNamAnhSang = khoangCachMax;
        e.thongTinThem = thongTinThem;
        e.thuTu = thuTu;
        return e;
    }

    private static DeepSkyObjectEntity thienTheSau(String id, String ten, String tenKhac, String phanLoai,
                                                   String moTa, String constellationId, String maMessier,
                                                   Double khoangCach, Boolean nhinMatThuong,
                                                   String thongTinThem, int thuTu) {
        DeepSkyObjectEntity e = new DeepSkyObjectEntity();
        e.id = id;
        e.ten = ten;
        e.tenKhac = tenKhac;
        e.phanLoai = phanLoai;
        e.moTa = moTa;
        e.constellationId = constellationId;
        e.maMessier = maMessier;
        e.khoangCachNamAnhSang = khoangCach;
        e.nhinMatThuong = nhinMatThuong;
        e.thongTinThem = thongTinThem;
        e.thuTu = thuTu;
        return e;
    }

    private static SolarBodyEntity thienTheHeMatTroi(String id, String ten, String tenKhac, String loai,
                                                     String phanLoai, String moTa, String tenAnh,
                                                     String mauSac, Double duongKinhKm, Double khoangCachAU,
                                                     String chuKyQuyDao, String chuKyTuQuay,
                                                     Integer soVeTinh, String veTinhTieuBieu,
                                                     String ngayCapNhat, String thongTinThem, int thuTu) {
        SolarBodyEntity e = new SolarBodyEntity();
        e.id = id;
        e.ten = ten;
        e.tenKhac = tenKhac;
        e.loai = loai;
        e.phanLoai = phanLoai;
        e.moTa = moTa;
        e.tenAnh = tenAnh;
        e.mauSac = mauSac;
        e.duongKinhKm = duongKinhKm;
        e.khoangCachAU = khoangCachAU;
        e.chuKyQuyDao = chuKyQuyDao;
        e.chuKyTuQuay = chuKyTuQuay;
        e.soVeTinh = soVeTinh;
        e.veTinhTieuBieu = veTinhTieuBieu;
        e.ngayCapNhat = ngayCapNhat;
        e.thongTinThem = thongTinThem;
        e.thuTu = thuTu;
        return e;
    }
}
