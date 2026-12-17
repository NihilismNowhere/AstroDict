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
 * Mỗi cột có giá trị trở thành một dòng "Nhãn: giá trị" trong thongSo; cột null thì bỏ qua.
 * Đổi cấu trúc bảng thì chỉ cần sửa ở đây, giao diện không phải sửa.
 */
final class CelestialMapper {

    private CelestialMapper() {
    }

    static CelestialObject tuThienTheHeMatTroi(SolarBodyEntity e) {
        CelestialObject doiTuong = new CelestialObject(e.id, e.ten, e.tenKhac, Category.HE_MAT_TROI,
                e.phanLoai, e.moTa, e.tenAnh, null);
        them(doiTuong, "Màu sắc", e.mauSac);
        if (e.duongKinhKm != null) {
            doiTuong.themThongSo("Đường kính trung bình", so(e.duongKinhKm) + " km");
        }
        if (e.khoangCachAU != null) {
            doiTuong.themThongSo("Khoảng cách trung bình tới Mặt Trời", so(e.khoangCachAU) + " AU");
        }
        them(doiTuong, "Chu kỳ quỹ đạo", e.chuKyQuyDao);
        them(doiTuong, "Chu kỳ tự quay", e.chuKyTuQuay);
        if (e.soVeTinh != null) {
            doiTuong.themThongSo("Số vệ tinh đã biết", String.valueOf(e.soVeTinh));
        }
        them(doiTuong, "Vệ tinh tiêu biểu", e.veTinhTieuBieu);
        them(doiTuong, "Ngày cập nhật số vệ tinh", e.ngayCapNhat);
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
        them(doiTuong, "Loại quang phổ", e.loaiQuangPho);
        them(doiTuong, "Chòm sao", tenChomSao(chomSao));
        them(doiTuong, "Khoảng cách", khoangCach(e.khoangCachMinNamAnhSang, e.khoangCachMaxNamAnhSang));
        if (e.capSaoBieuKien != null) {
            // Dùng dấu trừ "−" cho dễ đọc thay vì gạch nối "-".
            doiTuong.themThongSo("Cấp sao biểu kiến", so(e.capSaoBieuKien).replace('-', '−'));
        }
        if (e.nhietDoK != null) {
            doiTuong.themThongSo("Nhiệt độ bề mặt", "~" + so(e.nhietDoK) + " K");
        }
        them(doiTuong, "Màu sắc", e.mauSac);
        if (heSao != null && heSao.soThanhPhan > 1) {
            doiTuong.themThongSo("Số sao trong hệ", String.valueOf(heSao.soThanhPhan));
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
        doiTuong.setSoSaoTrongHe(heSao != null ? Math.max(1, heSao.soThanhPhan) : 1);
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
        them(doiTuong, "Chòm sao", tenChomSao(chomSao));
        them(doiTuong, "Khoảng cách", khoangCach(e.khoangCachNamAnhSang, e.khoangCachNamAnhSang));
        if (e.nhinMatThuong != null) {
            doiTuong.themThongSo("Nhìn bằng mắt thường", e.nhinMatThuong ? "Có" : "Không");
        }
        themThongTinThem(doiTuong, e.thongTinThem);
        return doiTuong;
    }

    static CelestialObject tuChomSao(ConstellationEntity e) {
        CelestialObject doiTuong = new CelestialObject(e.id, e.ten, e.tenKhac, Category.CHOM_SAO,
                e.phanLoai, e.moTa, e.tenAnh, e.maIAU);
        them(doiTuong, "Viết tắt IAU", e.maIAU);
        them(doiTuong, "Sao sáng nhất", e.saoSangNhat);
        them(doiTuong, "Quan sát tốt ở Việt Nam", e.muaQuanSat);
        return doiTuong;
    }

    // ----- Hàm phụ -----

    private static void them(CelestialObject doiTuong, String nhan, @Nullable String giaTri) {
        if (!TextUtils.isEmpty(giaTri)) {
            doiTuong.themThongSo(nhan, giaTri);
        }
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

    // "Lạp Hộ (Thợ Săn)" + "Orion" → "Lạp Hộ (Orion)".
    @Nullable
    private static String tenChomSao(@Nullable ConstellationEntity chomSao) {
        if (chomSao == null) {
            return null;
        }
        String tenNgan = chomSao.ten;
        int ngoac = tenNgan.indexOf(" (");
        if (ngoac > 0) {
            tenNgan = tenNgan.substring(0, ngoac);
        }
        return TextUtils.isEmpty(chomSao.tenKhac) ? tenNgan : tenNgan + " (" + chomSao.tenKhac + ")";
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
