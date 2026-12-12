package com.example.astrodict.data;

import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu MẪU viết sẵn trong code, để cả nhóm chạy và thiết kế tính năng khi chưa có database.
 * Mỗi danh mục chỉ có vài đối tượng. Số liệu là giá trị gần đúng phổ biến.
 * Khi có Firebase/API thật: thay chỗ gọi MockCelestialData trong CelestialRepository,
 * không cần sửa giao diện.
 */
public final class MockCelestialData {

    private MockCelestialData() {
    }

    /** Trả về danh sách mới mỗi lần gọi, nên bên gọi được phép sửa danh sách. */
    public static List<CelestialObject> theoDanhMuc(Category danhMuc) {
        switch (danhMuc) {
            case HE_MAT_TROI:
                return hanhTinh();
            case SAO:
                return sao();
            case THIEN_THE_KHAC:
                return thienTheKhac();
            case CHOM_SAO:
                return chomSao();
            default:
                return new ArrayList<>();
        }
    }

    // Dự phòng cho "Hệ Mặt Trời" khi Firebase lỗi hoặc trống.
    // id phải trùng với id tạo từ dữ liệu Firebase (CelestialRepository.taoId) để Yêu thích khớp.
    private static List<CelestialObject> hanhTinh() {
        List<CelestialObject> ds = new ArrayList<>();
        ds.add(new CelestialObject("sao_thuy", "Sao Thủy", "Mercury", Category.HE_MAT_TROI,
                "Hành tinh đất đá",
                "Hành tinh nhỏ nhất và gần Mặt Trời nhất. Sao Thủy gần như không có khí quyển nên "
                        + "nhiệt độ chênh lệch rất lớn giữa ngày và đêm.",
                null, null)
                .themThongSo("Đường kính trung bình", "4.879 km")
                .themThongSo("Khoảng cách trung bình tới Mặt Trời", "0,39 AU")
                .themThongSo("Chu kỳ quỹ đạo", "88 ngày")
                .themThongSo("Chu kỳ tự quay", "58,6 ngày")
                .themThongSo("Số vệ tinh đã biết", "0"));
        ds.add(new CelestialObject("sao_kim", "Sao Kim", "Venus", Category.HE_MAT_TROI,
                "Hành tinh đất đá",
                "Hành tinh nóng nhất Hệ Mặt Trời do lớp khí quyển CO₂ dày gây hiệu ứng nhà kính. "
                        + "Sao Kim tự quay ngược chiều so với hầu hết các hành tinh khác.",
                null, null)
                .themThongSo("Đường kính trung bình", "12.104 km")
                .themThongSo("Khoảng cách trung bình tới Mặt Trời", "0,72 AU")
                .themThongSo("Chu kỳ quỹ đạo", "225 ngày")
                .themThongSo("Chu kỳ tự quay", "243 ngày (quay ngược)")
                .themThongSo("Số vệ tinh đã biết", "0"));
        ds.add(new CelestialObject("trai_dat", "Trái Đất", "Earth", Category.HE_MAT_TROI,
                "Hành tinh đất đá",
                "Hành tinh duy nhất được biết là có sự sống, với nước lỏng bao phủ khoảng 71% bề mặt.",
                null, null)
                .themThongSo("Đường kính trung bình", "12.742 km")
                .themThongSo("Khoảng cách trung bình tới Mặt Trời", "1 AU (~150 triệu km)")
                .themThongSo("Chu kỳ quỹ đạo", "365,25 ngày")
                .themThongSo("Chu kỳ tự quay", "23 giờ 56 phút")
                .themThongSo("Số vệ tinh đã biết", "1 (Mặt Trăng)"));
        ds.add(new CelestialObject("sao_hoa", "Sao Hỏa", "Mars", Category.HE_MAT_TROI,
                "Hành tinh đất đá",
                "Hành tinh đỏ, màu sắc đến từ oxit sắt trên bề mặt. Sao Hỏa có Olympus Mons, "
                        + "ngọn núi lửa lớn nhất từng biết trong Hệ Mặt Trời.",
                "mars", null)
                .themThongSo("Đường kính trung bình", "6.779 km")
                .themThongSo("Khoảng cách trung bình tới Mặt Trời", "1,52 AU")
                .themThongSo("Chu kỳ quỹ đạo", "687 ngày")
                .themThongSo("Chu kỳ tự quay", "24 giờ 37 phút")
                .themThongSo("Số vệ tinh đã biết", "2 (Phobos, Deimos)"));
        return ds;
    }

    private static List<CelestialObject> sao() {
        List<CelestialObject> ds = new ArrayList<>();
        ds.add(new CelestialObject("mat_troi", "Mặt Trời", "Sun · Sol", Category.SAO,
                "Sao lùn vàng (G2V)",
                "Ngôi sao ở trung tâm Hệ Mặt Trời, chiếm khoảng 99,8% khối lượng của cả hệ. "
                        + "Ánh sáng Mặt Trời mất khoảng 8 phút 20 giây để tới Trái Đất.",
                null, null)
                .themThongSo("Loại quang phổ", "G2V")
                .themThongSo("Nhiệt độ bề mặt", "~5.772 K")
                .themThongSo("Đường kính", "~1,39 triệu km")
                .themThongSo("Khoảng cách tới Trái Đất", "1 AU (~150 triệu km)")
                .themThongSo("Thời gian ánh sáng tới Trái Đất", "~8 phút 20 giây"));
        ds.add(new CelestialObject("sirius", "Thiên Lang (Sirius)", "Sirius · Alpha Canis Majoris",
                Category.SAO, "Hệ sao đôi",
                "Ngôi sao sáng nhất trên bầu trời đêm. Sirius là hệ sao đôi gồm sao chính Sirius A "
                        + "và sao lùn trắng Sirius B quay quanh nhau.",
                null, null)
                .themThongSo("Chòm sao", "Đại Khuyển (Canis Major)")
                .themThongSo("Khoảng cách", "~8,6 năm ánh sáng")
                .themThongSo("Cấp sao biểu kiến", "−1,46")
                .themThongSo("Thành phần", "Sirius A (sao dãy chính loại A) + Sirius B (sao lùn trắng)"));
        ds.add(new CelestialObject("betelgeuse", "Betelgeuse", "Betelgeuse · Alpha Orionis",
                Category.SAO, "Sao siêu khổng lồ đỏ",
                "Ngôi sao màu đỏ cam ở vai chòm Orion, một trong những sao lớn nhất có thể thấy bằng "
                        + "mắt thường. Độ sáng của nó thay đổi theo thời gian.",
                null, null)
                .themThongSo("Chòm sao", "Lạp Hộ (Orion)")
                .themThongSo("Khoảng cách", "khoảng 500–650 năm ánh sáng (còn nhiều sai số)")
                .themThongSo("Loại quang phổ", "M1–M2 Ia–ab")
                .themThongSo("Màu sắc", "Đỏ cam"));
        ds.add(new CelestialObject("polaris", "Sao Bắc Cực (Polaris)", "Polaris · Alpha Ursae Minoris",
                Category.SAO, "Hệ nhiều sao",
                "Ngôi sao nằm rất gần cực Bắc thiên cầu nên gần như đứng yên trên bầu trời, "
                        + "từ lâu được dùng để xác định hướng Bắc. Polaris thực chất là một hệ nhiều sao.",
                null, null)
                .themThongSo("Chòm sao", "Tiểu Hùng (Ursa Minor)")
                .themThongSo("Khoảng cách", "~430 năm ánh sáng")
                .themThongSo("Sao chính", "Polaris Aa, sao siêu khổng lồ vàng-trắng (F7)")
                .themThongSo("Quan sát ở Việt Nam", "Thấp trên chân trời phía Bắc"));
        ds.add(new CelestialObject("alpha_centauri", "Alpha Centauri", "Alpha Centauri · Rigil Kentaurus",
                Category.SAO, "Hệ ba sao",
                "Hệ sao gần Mặt Trời nhất, gồm Alpha Centauri A, B và sao lùn đỏ Proxima Centauri. "
                        + "Proxima Centauri là ngôi sao đơn lẻ gần chúng ta nhất.",
                null, null)
                .themThongSo("Chòm sao", "Bán Nhân Mã (Centaurus)")
                .themThongSo("Khoảng cách (A và B)", "~4,37 năm ánh sáng")
                .themThongSo("Khoảng cách (Proxima Centauri)", "~4,24 năm ánh sáng")
                .themThongSo("Thành phần", "Alpha Centauri A, Alpha Centauri B, Proxima Centauri"));
        return ds;
    }

    private static List<CelestialObject> thienTheKhac() {
        List<CelestialObject> ds = new ArrayList<>();
        ds.add(new CelestialObject("andromeda", "Thiên hà Andromeda", "Andromeda Galaxy · M31",
                Category.THIEN_THE_KHAC, "Thiên hà xoắn ốc",
                "Thiên hà xoắn ốc lớn gần Ngân Hà nhất. Trong đêm tối, không ô nhiễm ánh sáng, "
                        + "có thể thấy nó bằng mắt thường như một vệt mờ.",
                null, null)
                .themThongSo("Mã Messier", "M31")
                .themThongSo("Chòm sao", "Tiên Nữ (Andromeda)")
                .themThongSo("Khoảng cách", "~2,5 triệu năm ánh sáng"));
        ds.add(new CelestialObject("tinh_van_orion", "Tinh vân Orion", "Orion Nebula · M42",
                Category.THIEN_THE_KHAC, "Tinh vân phát xạ",
                "Vùng hình thành sao gần Trái Đất, nằm ở \"thanh kiếm\" của chòm Orion. "
                        + "Có thể nhìn thấy bằng mắt thường như một đốm mờ.",
                null, null)
                .themThongSo("Mã Messier", "M42")
                .themThongSo("Chòm sao", "Lạp Hộ (Orion)")
                .themThongSo("Khoảng cách", "~1.344 năm ánh sáng")
                .themThongSo("Nhìn bằng mắt thường", "Có"));
        ds.add(new CelestialObject("pleiades", "Cụm sao Tua Rua", "Pleiades · M45",
                Category.THIEN_THE_KHAC, "Cụm sao mở",
                "Cụm sao mở gồm các sao trẻ, nóng màu xanh lam. Bằng mắt thường thường thấy được "
                        + "khoảng 6–7 ngôi sao.",
                null, null)
                .themThongSo("Mã Messier", "M45")
                .themThongSo("Chòm sao", "Kim Ngưu (Taurus)")
                .themThongSo("Khoảng cách", "~444 năm ánh sáng"));
        ds.add(new CelestialObject("sao_choi_halley", "Sao chổi Halley", "1P/Halley",
                Category.THIEN_THE_KHAC, "Sao chổi chu kỳ ngắn",
                "Sao chổi nổi tiếng nhất, quay lại gần Mặt Trời khoảng 76 năm một lần và có thể "
                        + "thấy bằng mắt thường.",
                null, null)
                .themThongSo("Chu kỳ quỹ đạo", "~76 năm")
                .themThongSo("Lần xuất hiện gần nhất", "1986")
                .themThongSo("Lần xuất hiện tới", "2061"));
        return ds;
    }

    // Chòm sao: điền maIAU để ImageHelper tìm ảnh assets/constellations/<maIAU viết thường>.png.
    private static List<CelestialObject> chomSao() {
        List<CelestialObject> ds = new ArrayList<>();
        ds.add(new CelestialObject("chom_orion", "Lạp Hộ (Thợ Săn)", "Orion", Category.CHOM_SAO,
                "Chòm sao xích đạo",
                "Chòm sao dễ nhận ra nhất bầu trời mùa đông, với ba sao thẳng hàng tạo thành "
                        + "\"thắt lưng\" của người thợ săn.",
                null, "Ori")
                .themThongSo("Viết tắt IAU", "Ori")
                .themThongSo("Sao sáng nhất", "Rigel (thường sáng hơn Betelgeuse)")
                .themThongSo("Quan sát tốt ở Việt Nam", "Buổi tối mùa đông, tháng 12–3"));
        ds.add(new CelestialObject("chom_ursa_major", "Đại Hùng (Gấu Lớn)", "Ursa Major",
                Category.CHOM_SAO, "Chòm sao bầu trời phía Bắc",
                "Chòm sao lớn ở bầu trời phía Bắc, chứa nhóm bảy sao Bắc Đẩu (cái gáo) "
                        + "thường dùng để tìm Sao Bắc Cực.",
                null, "UMa")
                .themThongSo("Viết tắt IAU", "UMa")
                .themThongSo("Sao sáng nhất", "Alioth")
                .themThongSo("Quan sát tốt ở Việt Nam", "Buổi tối mùa xuân, tháng 3–6, phía Bắc"));
        ds.add(new CelestialObject("chom_cassiopeia", "Tiên Hậu", "Cassiopeia", Category.CHOM_SAO,
                "Chòm sao bầu trời phía Bắc",
                "Chòm sao có năm sao sáng xếp thành hình chữ W (hoặc M), nằm đối diện "
                        + "Bắc Đẩu qua Sao Bắc Cực.",
                null, "Cas")
                .themThongSo("Viết tắt IAU", "Cas")
                .themThongSo("Sao sáng nhất", "Schedar")
                .themThongSo("Quan sát tốt ở Việt Nam", "Buổi tối mùa thu, tháng 9–12, thấp ở phía Bắc"));
        ds.add(new CelestialObject("chom_scorpius", "Thiên Yết (Bọ Cạp)", "Scorpius", Category.CHOM_SAO,
                "Chòm sao hoàng đạo",
                "Chòm sao hoàng đạo có hình con bọ cạp với đuôi cong, nổi bật nhờ sao "
                        + "siêu khổng lồ đỏ Antares ở vị trí \"trái tim\".",
                null, "Sco")
                .themThongSo("Viết tắt IAU", "Sco")
                .themThongSo("Sao sáng nhất", "Antares")
                .themThongSo("Quan sát tốt ở Việt Nam", "Buổi tối mùa hè, tháng 6–8, phía Nam"));
        ds.add(new CelestialObject("chom_crux", "Nam Thập Tự", "Crux", Category.CHOM_SAO,
                "Chòm sao bầu trời phía Nam",
                "Chòm sao nhỏ nhất trong 88 chòm sao, có bốn sao sáng xếp hình chữ thập, "
                        + "thường dùng để tìm hướng Nam.",
                null, "Cru")
                .themThongSo("Viết tắt IAU", "Cru")
                .themThongSo("Sao sáng nhất", "Acrux")
                .themThongSo("Quan sát tốt ở Việt Nam", "Buổi tối tháng 4–6, thấp ở chân trời phía Nam"));
        return ds;
    }
}
