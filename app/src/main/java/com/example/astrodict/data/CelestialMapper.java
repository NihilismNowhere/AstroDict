package com.example.astrodict.data;

import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.data.db.entity.StarSystemEntity;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.model.SaoThanhPhan;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Đổi một dòng trong database (entity) thành CelestialObject cho giao diện.
 * Mỗi cột trở thành một dòng "Nhãn: giá trị" trong thongSo:
 * - hàm them(...): cột null thì bỏ qua, không hiện;
 * - hàm themHoacChuaRo(...): cột null thì hiện "(chưa rõ)", dùng cho các thông số chính.
 * Đổi cấu trúc bảng thì chỉ cần sửa ở đây, giao diện không phải sửa.
 */
final class CelestialMapper {
    static final String CHUA_RO = "(chưa rõ)";
    // Số sao tiêu biểu nhiều nhất hiện trên trang chi tiết chòm sao.
    private static final int SO_SAO_TIEU_BIEU = 5;

    private CelestialMapper() {
    }

    static CelestialObject tuThienTheHeMatTroi(SolarBodyEntity e) {
        CelestialObject doiTuong = new CelestialObject(e.id, e.ten, e.tenKhac, Category.HE_MAT_TROI,
                e.phanLoai, e.moTa, e.tenAnh, null);
        them(doiTuong, "Màu sắc", e.mauSac);
        themHoacChuaRo(doiTuong, "Đường kính trung bình",
                e.duongKinhKm == null ? null : so(e.duongKinhKm) + " km");
        themHoacChuaRo(doiTuong, "Khoảng cách trung bình tới Mặt Trời",
                e.khoangCachAU == null ? null : so(e.khoangCachAU) + " AU");
        themHoacChuaRo(doiTuong, "Chu kỳ quỹ đạo", e.chuKyQuyDao);
        themHoacChuaRo(doiTuong, "Chu kỳ tự quay", e.chuKyTuQuay);
        if (e.soVeTinh != null) {
            doiTuong.themThongSo("Số vệ tinh đã biết", String.valueOf(e.soVeTinh));
        }
        them(doiTuong, "Vệ tinh tiêu biểu", e.veTinhTieuBieu);
        them(doiTuong, "Ngày cập nhật số vệ tinh", ngayThangNam(e.ngayCapNhat));
        themThongTinThem(doiTuong, e.thongTinThem);
        return doiTuong;
    }

    /**
     * @param chomSao   chòm sao chứa ngôi sao (null nếu không thuộc chòm nào, ví dụ Mặt Trời)
     * @param heSao     hệ sao mà ngôi sao thuộc về (có thể null)
     * @param thanhPhan các sao trong cùng hệ, kể cả chính nó (rỗng nếu không thuộc hệ nào)
     */
    static CelestialObject tuSao(StarEntity e, @Nullable ConstellationEntity chomSao,
                                 @Nullable StarSystemEntity heSao, List<StarEntity> thanhPhan) {
        CelestialObject doiTuong = new CelestialObject(e.id, e.ten, e.tenKhac, Category.SAO,
                e.phanLoai, e.moTa, e.tenAnh, null);
        // Mặt Trời ở ngay cạnh ta: không thuộc chòm sao nào và vị trí trên trời đổi mỗi ngày.
        boolean laMatTroi = "mat_troi".equals(e.id);

        themHoacChuaRo(doiTuong, "Loại quang phổ", e.loaiQuangPho);
        if (!laMatTroi) {
            themHoacChuaRo(doiTuong, "Chòm sao", tenChomSao(chomSao));
        }
        themHoacChuaRo(doiTuong, "Khoảng cách",
                khoangCach(e.khoangCachMinNamAnhSang, e.khoangCachMaxNamAnhSang));
        themHoacChuaRo(doiTuong, "Cấp sao biểu kiến", capSao(e.capSaoBieuKien));
        themHoacChuaRo(doiTuong, "Nhiệt độ bề mặt", e.nhietDoK == null ? null : "~" + so(e.nhietDoK) + " K");
        themHoacChuaRo(doiTuong, "Màu sắc", e.mauSac);
        if (!laMatTroi) {
            themHoacChuaRo(doiTuong, "Xích kinh", xichKinh(e.raDo));
            themHoacChuaRo(doiTuong, "Xích vĩ", xichVi(e.decDo));
            // Nhiều sao chưa có dữ liệu về hệ sao: bỏ qua dòng này thay vì hiện "(chưa rõ)" ở hàng trăm sao.
            them(doiTuong, "Số sao trong hệ", heSao == null ? null : String.valueOf(heSao.soThanhPhan));
        }
        if (thanhPhan.size() > 1) {
            List<String> ten = new ArrayList<>();
            for (StarEntity sao : thanhPhan) {
                ten.add(TextUtils.isEmpty(sao.tenThanhPhan) ? sao.ten : sao.tenThanhPhan);
            }
            doiTuong.themThongSo("Thành phần", TextUtils.join(", ", ten));
        }
        themThongTinThem(doiTuong, e.thongTinThem);

        // Dữ liệu cho thẻ "Hệ sao" trên trang chi tiết: số sao + quang phổ từng sao (sao chính trước).
        // Không có dòng nào trong bảng star_system: để 0 = chưa rõ, trừ Mặt Trời chắc chắn là sao đơn.
        int soSao = heSao != null ? heSao.soThanhPhan : (laMatTroi ? 1 : 0);
        doiTuong.setSoSaoTrongHe(soSao);
        List<SaoThanhPhan> dsSao = new ArrayList<>();
        dsSao.add(saoThanhPhan(e));
        for (StarEntity sao : thanhPhan) {
            if (!sao.id.equals(e.id)) {
                dsSao.add(saoThanhPhan(sao));
            }
        }
        doiTuong.setThanhPhanHe(dsSao);
        return doiTuong;
    }

    private static SaoThanhPhan saoThanhPhan(StarEntity sao) {
        String ten = TextUtils.isEmpty(sao.tenThanhPhan) ? sao.ten : sao.tenThanhPhan;
        return new SaoThanhPhan(ten, sao.loaiQuangPho, sao.phanLoai, sao.laSaoChinh);
    }

    static CelestialObject tuThienTheSau(DeepSkyObjectEntity e, @Nullable ConstellationEntity chomSao) {
        CelestialObject doiTuong = new CelestialObject(e.id, e.ten, e.tenKhac, Category.THIEN_THE_KHAC,
                e.phanLoai, e.moTa, e.tenAnh, null);
        them(doiTuong, "Mã Messier", e.maMessier);
        them(doiTuong, "Mã NGC / IC", e.maNgcIc);
        themHoacChuaRo(doiTuong, "Chòm sao", tenChomSao(chomSao));
        themHoacChuaRo(doiTuong, "Khoảng cách", khoangCach(e.khoangCachNamAnhSang, e.khoangCachNamAnhSang));
        themHoacChuaRo(doiTuong, "Cấp sao biểu kiến", capSao(e.capSaoBieuKien));
        themHoacChuaRo(doiTuong, "Nhìn bằng mắt thường",
                e.nhinMatThuong == null ? null : (e.nhinMatThuong ? "Có" : "Không"));
        themHoacChuaRo(doiTuong, "Xích kinh", xichKinh(e.raDo));
        themHoacChuaRo(doiTuong, "Xích vĩ", xichVi(e.decDo));
        themThongTinThem(doiTuong, e.thongTinThem);
        return doiTuong;
    }

    /**
     * @param cacSao        các sao chính của chòm có trong app, sao sáng đứng trước
     * @param soThienTheSau số thiên hà, tinh vân, cụm sao của chòm có trong app
     */
    static CelestialObject tuChomSao(ConstellationEntity e, List<StarEntity> cacSao, int soThienTheSau) {
        CelestialObject doiTuong = new CelestialObject(e.id, e.ten, e.tenKhac, Category.CHOM_SAO,
                e.phanLoai, e.moTa, e.tenAnh, e.maIAU);
        them(doiTuong, "Viết tắt IAU", e.maIAU);
        themHoacChuaRo(doiTuong, "Sao sáng nhất", e.saoSangNhat);
        themHoacChuaRo(doiTuong, "Quan sát tốt ở Việt Nam", e.muaQuanSat);
        themHoacChuaRo(doiTuong, "Độ cao lớn nhất ở Hà Nội", doCao(e.doCaoHaNoi));
        themHoacChuaRo(doiTuong, "Diện tích trên bầu trời",
                e.dienTich == null ? null : so(Math.round(e.dienTich)) + " độ vuông");
        themHoacChuaRo(doiTuong, "Xích kinh (tâm chòm)", xichKinh(e.raDo));
        themHoacChuaRo(doiTuong, "Xích vĩ (tâm chòm)", xichVi(e.decDo));
        themHoacChuaRo(doiTuong, "Nguồn gốc", e.nguonGoc);
        doiTuong.themThongSo("Số sao trong app", String.valueOf(cacSao.size()));
        doiTuong.themThongSo("Thiên hà, tinh vân, cụm sao", soThienTheSau + " trong app");
        if (!cacSao.isEmpty()) {
            List<String> ten = new ArrayList<>();
            for (int i = 0; i < cacSao.size() && i < SO_SAO_TIEU_BIEU; i++) {
                ten.add(cacSao.get(i).ten);
            }
            doiTuong.themThongSo("Sao tiêu biểu", TextUtils.join(", ", ten));
        }
        doiTuong.setCauChuyen(e.cauChuyenTieuDe, e.cauChuyen, e.cauChuyenNguon);
        return doiTuong;
    }

    // ----- Hàm phụ -----

    private static void them(CelestialObject doiTuong, String nhan, @Nullable String giaTri) {
        if (!TextUtils.isEmpty(giaTri)) {
            doiTuong.themThongSo(nhan, giaTri);
        }
    }

    private static void themHoacChuaRo(CelestialObject doiTuong, String nhan, @Nullable String giaTri) {
        doiTuong.themThongSo(nhan, TextUtils.isEmpty(giaTri) ? CHUA_RO : giaTri);
    }

    // Cột thong_tin_them: mỗi dòng "Nhãn: giá trị"; dòng không có dấu ":" thì ghi vào "Ghi chú".
    private static void themThongTinThem(CelestialObject doiTuong, @Nullable String thongTinThem) {
        if (TextUtils.isEmpty(thongTinThem)) {
            return;
        }
        for (String dong : thongTinThem.split("\n")) {
            int viTri = dong.indexOf(": ");
            if (viTri > 0) {
                doiTuong.themThongSo(dong.substring(0, viTri).trim(), dong.substring(viTri + 2).trim());
            } else if (!dong.trim().isEmpty()) {
                doiTuong.themThongSo("Ghi chú", dong.trim());
            }
        }
    }

    @Nullable
    private static String tenChomSao(@Nullable ConstellationEntity chomSao) {
        return chomSao == null ? null : chomSao.ten;
    }

    // Dùng dấu trừ "−" cho dễ đọc thay vì gạch nối "-": -1.46 → "−1,46".
    @Nullable
    private static String capSao(@Nullable Double giaTri) {
        return giaTri == null ? null : so(giaTri).replace('-', '−');
    }

    // Xích kinh lưu bằng độ (0–360), nhưng thường được đọc theo giờ: 360 độ = 24 giờ.
    // Ví dụ 88.79 độ → "5 giờ 55 phút".
    @Nullable
    private static String xichKinh(@Nullable Double do_) {
        if (do_ == null) {
            return null;
        }
        long tongPhut = Math.round(do_ / 360 * 24 * 60) % (24 * 60);
        return tongPhut / 60 + " giờ " + tongPhut % 60 + " phút";
    }

    // Ví dụ -8.2 → "−8,2° (phía Nam)".
    @Nullable
    private static String xichVi(@Nullable Double do_) {
        if (do_ == null) {
            return null;
        }
        double lamTron = Math.round(do_ * 10) / 10.0;
        return so(lamTron).replace('-', '−') + "°" + (lamTron >= 0 ? " (phía Bắc)" : " (phía Nam)");
    }

    @Nullable
    private static String doCao(@Nullable Integer do_) {
        if (do_ == null) {
            return null;
        }
        return do_ > 0 ? do_ + "° so với chân trời" : "Tâm chòm sao luôn ở dưới chân trời";
    }

    // "2026-11-18" → "18/11/2026".
    @Nullable
    private static String ngayThangNam(@Nullable String ngay) {
        if (ngay == null) {
            return null;
        }
        String[] phan = ngay.split("-");
        return phan.length == 3 ? phan[2] + "/" + phan[1] + "/" + phan[0] : ngay;
    }

    // "~8,6 năm ánh sáng" hoặc "khoảng 500–650 năm ánh sáng"; trên 1 triệu thì viết "~2,5 triệu ...".
    @Nullable
    private static String khoangCach(@Nullable Double min, @Nullable Double max) {
        if (min == null && max == null) {
            return null;
        }
        if (min == null || max == null || min.equals(max)) {
            return "~" + soNamAnhSang(min != null ? min : max) + " năm ánh sáng";
        }
        return "khoảng " + soNamAnhSang(min) + "–" + soNamAnhSang(max) + " năm ánh sáng";
    }

    private static String soNamAnhSang(double giaTri) {
        return giaTri >= 1_000_000 ? so(giaTri / 1_000_000) + " triệu" : so(giaTri);
    }

    // Định dạng số kiểu Việt Nam: 12742 → "12.742", 0.39 → "0,39".
    private static String so(Number giaTri) {
        return NumberFormat.getNumberInstance(new Locale("vi", "VN")).format(giaTri);
    }
}
