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
    public static final int PHIEN_BAN = 1;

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
        return ds;
    }

    // ===================== star_system =====================

    public static List<StarSystemEntity> heSao() {
        List<StarSystemEntity> ds = new ArrayList<>();
        ds.add(heSao("he_sirius", "Hệ Sirius", 2, 8.6));
        ds.add(heSao("he_alpha_centauri", "Hệ Alpha Centauri", 3, 4.37));
        ds.add(heSao("he_polaris", "Hệ Polaris", 3, 430.0));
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
