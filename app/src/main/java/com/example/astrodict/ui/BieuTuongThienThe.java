package com.example.astrodict.ui;

import com.example.astrodict.R;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.model.SaoThanhPhan;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.text.TextUtils;
import android.widget.ImageView;

import androidx.annotation.ColorInt;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;
import java.util.Locale;

/**
 * Chọn icon cho thiên thể chỉ từ dữ liệu app đang có:
 * - Sao đơn: 6 icon loại sao, chọn theo "Loại quang phổ" (hình theo cấp độ sáng, màu theo lớp O…M).
 * - Hệ sao (từ 2 sao): 7 icon theo số sao, mỗi chấm tô theo quang phổ của sao đó (HeSaoDrawable).
 * - Thiên thể khác: 5 icon (sao chổi, tinh vân, cụm sao, thiên hà, tiểu hành tinh), chọn theo phân loại.
 */
public final class BieuTuongThienThe {

    /** 6 loại sao. Hình icon theo cấp độ sáng (V, III, I, D), màu theo lớp quang phổ. */
    public enum LoaiSao {
        LUN_DO("Sao lùn đỏ", R.drawable.ic_sao_lun_do),
        GIONG_MAT_TROI("Sao giống Mặt Trời", R.drawable.ic_sao_giong_mat_troi),
        NONG("Sao nóng xanh trắng", R.drawable.ic_sao_nong),
        KHONG_LO("Sao khổng lồ", R.drawable.ic_sao_khong_lo),
        SIEU_KHONG_LO("Sao siêu khổng lồ", R.drawable.ic_sao_sieu_khong_lo),
        LUN_TRANG("Sao lùn trắng", R.drawable.ic_sao_lun_trang);

        public final String ten;
        @DrawableRes
        public final int icon;

        LoaiSao(String ten, int icon) {
            this.ten = ten;
            this.icon = icon;
        }
    }

    /**
     * Các loại thiên thể không phải sao: sao chổi, tiểu hành tinh, 5 loại trong Hệ Mặt Trời
     * và 18 loại deep-sky (theo cột ma_loai của deep_sky_object.csv).
     */
    public enum LoaiKhac {
        SAO_CHOI("Sao chổi", R.drawable.ic_sao_choi),
        TIEU_HANH_TINH("Tiểu hành tinh", R.drawable.ic_tieu_hanh_tinh),
        // Hệ Mặt Trời
        HANH_TINH_DA("Hành tinh đất đá", R.drawable.ic_hanh_tinh_da),
        HANH_TINH_KHI("Hành tinh khí khổng lồ", R.drawable.ic_hanh_tinh_khi),
        HANH_TINH_BANG("Hành tinh băng khổng lồ", R.drawable.ic_hanh_tinh_bang),
        HANH_TINH_LUN("Hành tinh lùn", R.drawable.ic_hanh_tinh_lun),
        VE_TINH("Vệ tinh", R.drawable.ic_ve_tinh),
        // Thiên hà
        THIEN_HA_XOAN_OC("Thiên hà xoắn ốc", R.drawable.ic_thien_ha_xoan_oc),
        THIEN_HA_XOAN_OC_THANH("Thiên hà xoắn ốc có thanh ngang", R.drawable.ic_thien_ha_xoan_oc_thanh),
        THIEN_HA_ELIP("Thiên hà elip", R.drawable.ic_thien_ha_elip),
        THIEN_HA_ELIP_LUN("Thiên hà elip lùn", R.drawable.ic_thien_ha_elip_lun),
        THIEN_HA_THAU_KINH("Thiên hà hình thấu kính", R.drawable.ic_thien_ha_thau_kinh),
        THIEN_HA_VO_DINH_HINH("Thiên hà vô định hình", R.drawable.ic_thien_ha_vo_dinh_hinh),
        THIEN_HA_BUNG_PHAT("Thiên hà bùng phát sao", R.drawable.ic_thien_ha_bung_phat),
        THIEN_HA_TUONG_TAC("Cặp thiên hà đang va chạm", R.drawable.ic_thien_ha_tuong_tac),
        // Cụm sao
        CUM_SAO_MO("Cụm sao mở", R.drawable.ic_cum_sao_mo),
        CUM_SAO_CAU("Cụm sao cầu", R.drawable.ic_cum_sao_cau),
        // Tinh vân
        TINH_VAN_PHAT_XA("Tinh vân phát xạ", R.drawable.ic_tinh_van_phat_xa),
        TINH_VAN_PHAN_XA("Tinh vân phản xạ", R.drawable.ic_tinh_van_phan_xa),
        TINH_VAN_TOI("Tinh vân tối", R.drawable.ic_tinh_van_toi),
        TINH_VAN_HANH_TINH("Tinh vân hành tinh", R.drawable.ic_tinh_van_hanh_tinh),
        TAN_DU_SIEU_TAN_TINH("Tàn dư siêu tân tinh", R.drawable.ic_tinh_van_tan_du),
        // Trường hợp đặc biệt trong danh lục Messier
        DAM_MAY_SAO("Đám mây sao", R.drawable.ic_dam_may_sao),
        NHOM_SAO("Nhóm sao tình cờ", R.drawable.ic_nhom_sao),
        SAO_DOI_QUANG_HOC("Sao đôi quang học", R.drawable.ic_sao_doi_quang_hoc);

        public final String ten;
        @DrawableRes
        public final int icon;

        LoaiKhac(String ten, int icon) {
            this.ten = ten;
            this.icon = icon;
        }
    }

    public static final String NHAN_QUANG_PHO = "Loại quang phổ";

    private BieuTuongThienThe() {
    }

    // ===================== Sao =====================

    /** Lớp quang phổ: chữ cái đầu O, B, A, F, G, K, M hoặc D (sao lùn trắng). 0 nếu không đọc được. */
    public static char lopQuangPho(@Nullable String quangPho) {
        if (TextUtils.isEmpty(quangPho)) {
            return 0;
        }
        char c = Character.toUpperCase(quangPho.trim().charAt(0));
        return "OBAFGKMD".indexOf(c) >= 0 ? c : 0;
    }

    /**
     * Đọc loại sao từ ký hiệu quang phổ. Ví dụ:
     * "G2V" → giống Mặt Trời, "M5.5Ve" → lùn đỏ, "A1V" → nóng, "F7Ib" và "M1–M2 Ia–ab" → siêu khổng lồ,
     * "K0III" → khổng lồ, "DA2" → lùn trắng. Trả về null nếu không đọc được.
     */
    @Nullable
    public static LoaiSao loaiSao(@Nullable String quangPho) {
        char lop = lopQuangPho(quangPho);
        if (lop == 0) {
            return null;
        }
        if (lop == 'D') {
            return LoaiSao.LUN_TRANG;
        }
        // Bỏ phần "chữ lớp + số" (G2, M5.5, M1–M2...) để còn lại cấp độ sáng: "V", "Ib", "Ia–ab", "III"...
        String capDoSang = quangPho.replaceAll("[OBAFGKM][0-9]*(\\.[0-9]+)?", "")
                .toUpperCase(Locale.ROOT)
                .replace("IV", ""); // IV (gần dãy chính) xếp chung với dãy chính.
        if (capDoSang.contains("II")) {
            return LoaiSao.KHONG_LO; // III (khổng lồ) và II (khổng lồ sáng)
        }
        if (capDoSang.contains("I") && !capDoSang.contains("V")) {
            return LoaiSao.SIEU_KHONG_LO; // I, Ia, Ib, Iab
        }
        // Dãy chính (V), gần dãy chính (IV) hoặc không ghi cấp độ sáng: chọn theo lớp.
        switch (lop) {
            case 'M':
                return LoaiSao.LUN_DO;
            case 'O':
            case 'B':
            case 'A':
                return LoaiSao.NONG;
            default:
                return LoaiSao.GIONG_MAT_TROI;
        }
    }

    /** Màu tiêu biểu của lớp quang phổ (đỏ cho M … xanh cho O). */
    @ColorInt
    public static int mauQuangPho(Context context, @Nullable String quangPho) {
        int mau;
        switch (lopQuangPho(quangPho)) {
            case 'O':
                mau = R.color.sao_o;
                break;
            case 'B':
                mau = R.color.sao_b;
                break;
            case 'A':
                mau = R.color.sao_a;
                break;
            case 'F':
                mau = R.color.sao_f;
                break;
            case 'K':
                mau = R.color.sao_k;
                break;
            case 'M':
                mau = R.color.sao_m;
                break;
            case 'D':
                mau = R.color.sao_d;
                break;
            case 'G':
            default:
                mau = R.color.sao_g;
                break;
        }
        return ContextCompat.getColor(context, mau);
    }

    /** Số sao để chọn icon hệ sao: ít nhất 1, nhiều nhất 7 (7 nghĩa là "7 sao trở lên"). */
    public static int soSaoIcon(CelestialObject doiTuong) {
        int soSao = Math.max(doiTuong.getSoSaoTrongHe(), doiTuong.getThanhPhanHe().size());
        return Math.max(1, Math.min(7, soSao));
    }

    @DrawableRes
    public static int iconHeSao(int soSao) {
        switch (Math.max(1, Math.min(7, soSao))) {
            case 1:
                return R.drawable.ic_he_sao_1;
            case 2:
                return R.drawable.ic_he_sao_2;
            case 3:
                return R.drawable.ic_he_sao_3;
            case 4:
                return R.drawable.ic_he_sao_4;
            case 5:
                return R.drawable.ic_he_sao_5;
            case 6:
                return R.drawable.ic_he_sao_6;
            default:
                return R.drawable.ic_he_sao_7;
        }
    }

    /**
     * Màu từng chấm trong icon hệ sao, theo thứ tự sao chính trước.
     * Sao chưa có dòng trong database (ví dụ 2 sao đồng hành của Polaris) dùng màu xám = "chưa có dữ liệu".
     */
    public static int[] mauHeSao(Context context, CelestialObject doiTuong) {
        int soCham = soSaoIcon(doiTuong);
        List<SaoThanhPhan> ds = doiTuong.getThanhPhanHe();
        int[] mau = new int[soCham];
        for (int i = 0; i < soCham; i++) {
            mau[i] = i < ds.size()
                    ? mauQuangPho(context, ds.get(i).getLoaiQuangPho())
                    : ContextCompat.getColor(context, R.color.text_secondary);
        }
        return mau;
    }

    /** Hiện icon loại sao, tô theo màu quang phổ (giữ được phần sáng tối của icon nhờ chế độ MULTIPLY). */
    public static void hienThiLoaiSao(ImageView imageView, @Nullable String quangPho) {
        LoaiSao loai = loaiSao(quangPho);
        imageView.setImageResource(loai != null ? loai.icon : R.drawable.ic_sao_giong_mat_troi);
        imageView.setImageTintMode(PorterDuff.Mode.MULTIPLY);
        imageView.setImageTintList(ColorStateList.valueOf(mauQuangPho(imageView.getContext(), quangPho)));
    }

    // ===================== Thiên thể khác =====================

    /**
     * Đọc loại từ chữ trong phân loại và tên, ví dụ "Thiên hà xoắn ốc có thanh ngang" → THIEN_HA_XOAN_OC_THANH,
     * "Tinh vân tối" → TINH_VAN_TOI. Thứ tự kiểm tra quan trọng: cụm từ dài/cụ thể đứng trước cụm từ chung
     * ("elip lùn" trước "elip", "tinh vân hành tinh" trước "tinh vân").
     */
    @Nullable
    public static LoaiKhac loaiKhac(CelestialObject doiTuong) {
        if (doiTuong.getDanhMuc() == Category.SAO || doiTuong.getDanhMuc() == Category.CHOM_SAO) {
            return null;
        }
        String chu = ((doiTuong.getPhanLoai() == null ? "" : doiTuong.getPhanLoai()) + " "
                + (doiTuong.getTen() == null ? "" : doiTuong.getTen())).toLowerCase(Locale.ROOT);
        if (chu.contains("sao chổi")) {
            return LoaiKhac.SAO_CHOI;
        }
        if (chu.contains("tiểu hành tinh")) {
            return LoaiKhac.TIEU_HANH_TINH;
        }
        if (doiTuong.getDanhMuc() == Category.THIEN_THE_KHAC) {
            // Chỉ xem phân loại: "Tinh vân Xoắn Ốc" là tên riêng, không phải thiên hà xoắn ốc.
            return loaiThienTheSau(doiTuong.getPhanLoai() == null
                    ? chu : doiTuong.getPhanLoai().toLowerCase(Locale.ROOT));
        }
        // Hệ Mặt Trời: chỉ dùng khi không có ảnh thật (ImageHelper thử ảnh trước), ví dụ Sao Diêm Vương.
        if (chu.contains("hành tinh lùn")) {
            return LoaiKhac.HANH_TINH_LUN;
        }
        if (chu.contains("vệ tinh")) {
            return LoaiKhac.VE_TINH;
        }
        if (chu.contains("băng khổng lồ")) {
            return LoaiKhac.HANH_TINH_BANG;
        }
        if (chu.contains("khí khổng lồ")) {
            return LoaiKhac.HANH_TINH_KHI;
        }
        if (chu.contains("đất đá")) {
            return LoaiKhac.HANH_TINH_DA;
        }
        return null;
    }

    // Thiên thể sâu (danh mục "Thiên thể khác"). Không khớp loại nào thì dùng icon thiên hà xoắn ốc.
    private static LoaiKhac loaiThienTheSau(String chu) {
        if (chu.contains("va chạm") || chu.contains("tương tác")) {
            return LoaiKhac.THIEN_HA_TUONG_TAC;
        }
        if (chu.contains("bùng phát")) {
            return LoaiKhac.THIEN_HA_BUNG_PHAT;
        }
        if (chu.contains("có thanh")) {
            return LoaiKhac.THIEN_HA_XOAN_OC_THANH;
        }
        if (chu.contains("xoắn ốc")) {
            return LoaiKhac.THIEN_HA_XOAN_OC;
        }
        if (chu.contains("elip lùn")) {
            return LoaiKhac.THIEN_HA_ELIP_LUN;
        }
        if (chu.contains("elip")) {
            return LoaiKhac.THIEN_HA_ELIP;
        }
        if (chu.contains("thấu kính")) {
            return LoaiKhac.THIEN_HA_THAU_KINH;
        }
        if (chu.contains("vô định hình")) {
            return LoaiKhac.THIEN_HA_VO_DINH_HINH;
        }
        if (chu.contains("cụm sao cầu")) {
            return LoaiKhac.CUM_SAO_CAU;
        }
        if (chu.contains("cụm sao")) {
            return LoaiKhac.CUM_SAO_MO;
        }
        if (chu.contains("tinh vân hành tinh")) {
            return LoaiKhac.TINH_VAN_HANH_TINH;
        }
        if (chu.contains("phản xạ")) {
            return LoaiKhac.TINH_VAN_PHAN_XA;
        }
        if (chu.contains("tinh vân tối")) {
            return LoaiKhac.TINH_VAN_TOI;
        }
        if (chu.contains("tàn dư")) {
            return LoaiKhac.TAN_DU_SIEU_TAN_TINH;
        }
        if (chu.contains("tinh vân")) {
            return LoaiKhac.TINH_VAN_PHAT_XA;
        }
        if (chu.contains("đám mây sao")) {
            return LoaiKhac.DAM_MAY_SAO;
        }
        if (chu.contains("nhóm sao")) {
            return LoaiKhac.NHOM_SAO;
        }
        if (chu.contains("sao đôi")) {
            return LoaiKhac.SAO_DOI_QUANG_HOC;
        }
        return LoaiKhac.THIEN_HA_XOAN_OC;
    }

    // ===================== Dùng chung =====================

    /**
     * Đặt icon theo loại cho imageView. Trả về false nếu thiên thể không thuộc loại nào ở trên
     * (chòm sao, thiên thể Hệ Mặt Trời chưa rõ loại): khi đó ImageHelper dùng ảnh riêng hoặc icon mặc định của danh mục.
     */
    public static boolean hienThiIcon(ImageView imageView, CelestialObject doiTuong) {
        if (doiTuong.getDanhMuc() == Category.SAO) {
            if (soSaoIcon(doiTuong) > 1) {
                imageView.setImageTintList(null);
                imageView.setImageDrawable(new HeSaoDrawable(imageView.getContext(),
                        mauHeSao(imageView.getContext(), doiTuong)));
            } else {
                hienThiLoaiSao(imageView, doiTuong.getThongSo(NHAN_QUANG_PHO));
            }
            return true;
        }
        LoaiKhac loai = loaiKhac(doiTuong);
        if (loai != null) {
            imageView.setImageTintList(null);
            imageView.setImageResource(loai.icon);
            return true;
        }
        return false;
    }

    /** Màu nhấn của từng danh mục: dùng cho chip, ô icon thông số, quầng sáng. */
    @ColorInt
    public static int mauNhan(Context context, @Nullable Category danhMuc) {
        int mau;
        if (danhMuc == null) {
            mau = R.color.star_gold;
        } else {
            switch (danhMuc) {
                case HE_MAT_TROI:
                    mau = R.color.accent_teal;
                    break;
                case THIEN_THE_KHAC:
                    mau = R.color.accent_rose;
                    break;
                case CHOM_SAO:
                    mau = R.color.star_blue;
                    break;
                case SAO:
                default:
                    mau = R.color.star_gold;
                    break;
            }
        }
        return ContextCompat.getColor(context, mau);
    }

    /** Cùng màu nhấn nhưng chỉ còn 14% độ đậm, dùng làm nền. */
    @ColorInt
    public static int mauNhanNhat(Context context, @Nullable Category danhMuc) {
        return (mauNhan(context, danhMuc) & 0x00FFFFFF) | 0x24000000;
    }
}
