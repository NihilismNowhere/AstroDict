package com.example.astrodict.ui;

import com.example.astrodict.R;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import java.util.Locale;

/**
 * Icon và dòng gợi ý cho từng ô thông số, chọn theo nhãn mà CelestialMapper tạo ra
 * ("Khoảng cách", "Cấp sao biểu kiến"...). Nhãn lạ (từ cột thong_tin_them) dùng icon "thông tin".
 */
final class ThongSoUi {

    private ThongSoUi() {
    }

    @DrawableRes
    static int icon(String nhan) {
        String n = nhan.toLowerCase(Locale.ROOT);
        if (n.startsWith("ngày") || n.startsWith("lần") || n.contains("quan sát tốt")) {
            return R.drawable.ic_tt_lich;
        }
        if (n.startsWith("thời gian")) {
            return R.drawable.ic_tt_dong_ho;
        }
        if (n.contains("khoảng cách")) {
            return R.drawable.ic_tt_khoang_cach;
        }
        if (n.contains("xích kinh") || n.contains("xích vĩ") || n.contains("độ cao")) {
            return R.drawable.ic_tt_vi_tri;
        }
        if (n.contains("cấp sao") || n.contains("độ sáng")) {
            return R.drawable.ic_tt_do_sang;
        }
        if (n.contains("nhiệt độ")) {
            return R.drawable.ic_tt_nhiet_do;
        }
        if (n.contains("quang phổ")) {
            return R.drawable.ic_tt_quang_pho;
        }
        if (n.contains("chòm sao")) {
            return R.drawable.ic_tt_chom_sao;
        }
        if (n.contains("màu")) {
            return R.drawable.ic_tt_mau_sac;
        }
        if (n.contains("messier") || n.contains("ngc") || n.contains("viết tắt")) {
            return R.drawable.ic_tt_ma;
        }
        if (n.contains("mắt thường") || n.contains("quan sát")) {
            return R.drawable.ic_tt_mat;
        }
        if (n.contains("đường kính") || n.contains("diện tích")) {
            return R.drawable.ic_tt_duong_kinh;
        }
        if (n.contains("quỹ đạo")) {
            return R.drawable.ic_tt_quy_dao;
        }
        if (n.contains("tự quay")) {
            return R.drawable.ic_tt_tu_quay;
        }
        if (n.contains("vệ tinh")) {
            return R.drawable.ic_tt_ve_tinh;
        }
        if (n.contains("số sao") || n.contains("thành phần")) {
            return R.drawable.ic_tt_he_sao;
        }
        if (n.contains("sao sáng nhất") || n.contains("sao tiêu biểu") || n.contains("sao chính")) {
            return R.drawable.ic_tt_sao;
        }
        return R.drawable.ic_tt_thong_tin;
    }

    /** Một câu ngắn giúp hiểu con số; null nếu không cần. */
    @Nullable
    static String goiY(String nhan, String giaTri) {
        String n = nhan.toLowerCase(Locale.ROOT);
        String v = giaTri == null ? "" : giaTri.toLowerCase(Locale.ROOT);
        if (v.isEmpty() || v.equals("(chưa rõ)")) {
            return null; // Chưa có số liệu thì không có gì để giải thích.
        }
        if (n.contains("cấp sao")) {
            return "Số càng nhỏ, sao trông càng sáng";
        }
        if (v.contains("năm ánh sáng")) {
            return "1 năm ánh sáng ≈ 9.460 tỉ km";
        }
        if (v.endsWith(" au")) {
            return "1 AU = khoảng cách Trái Đất – Mặt Trời";
        }
        if (n.contains("mắt thường")) {
            return "Có".equals(giaTri) ? "Thấy được khi trời tối, xa ánh đèn" : "Cần ống nhòm hoặc kính thiên văn";
        }
        if (n.contains("messier")) {
            return "Số hiệu trong danh lục Messier";
        }
        if (n.contains("ngc")) {
            return "Số hiệu trong danh lục thiên thể sâu NGC / IC";
        }
        if (n.contains("xích kinh")) {
            return "Giống kinh độ, nhưng ở trên bầu trời";
        }
        if (n.contains("xích vĩ")) {
            return "Giống vĩ độ, nhưng ở trên bầu trời";
        }
        if (n.contains("độ cao")) {
            return "0° là chân trời, 90° là ngay trên đỉnh đầu";
        }
        if (n.contains("diện tích")) {
            return "Mặt Trăng tròn rộng khoảng 0,2 độ vuông";
        }
        if (n.contains("viết tắt")) {
            return "Ký hiệu 3 chữ của Hiệp hội Thiên văn Quốc tế";
        }
        return null;
    }
}
