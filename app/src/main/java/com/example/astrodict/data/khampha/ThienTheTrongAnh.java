package com.example.astrodict.data.khampha;

import com.example.astrodict.model.CelestialObject;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Một thiên thể astrometry.net tìm thấy trong ảnh, kèm thiên thể tương ứng trong từ điển (nếu có). */
public class ThienTheTrongAnh {

    /**
     * Loại do máy chủ trả về (đã viết thường). Theo plot/plotann.py của astrometry.net:
     * "bright", "ngc", "ic", "hd", "hip", "tycho2", "abell", "uzc".
     */
    private final String loai;
    /** Các tên của cùng một thiên thể, ví dụ ["NGC 224", "M 31"]. */
    private final List<String> ten;
    /** Thiên thể khớp trong từ điển AstroDict, null nếu từ điển chưa có. */
    @Nullable
    private CelestialObject trongTuDien;

    public ThienTheTrongAnh(String loai, List<String> ten) {
        this.loai = loai == null ? "" : loai.toLowerCase(Locale.ROOT);
        this.ten = Collections.unmodifiableList(ten);
    }

    public String getLoai() {
        return loai;
    }

    public List<String> getTen() {
        return ten;
    }

    /** "M 31 · NGC 224": ghép các tên bằng dấu chấm giữa. */
    public String getTenHienThi() {
        return String.join(" · ", ten);
    }

    /** Sao chỉ có số hiệu danh mục (HD, Hipparcos, Tycho-2): rất nhiều và không có tên riêng, nên chỉ đếm. */
    public boolean laSaoChiCoSoHieu() {
        return "hd".equals(loai) || "hip".equals(loai) || "tycho2".equals(loai);
    }

    public String getLoaiTiengViet() {
        switch (loai) {
            case "bright":
                return "Sao sáng có tên";
            case "ngc":
                return "Thiên thể sâu (danh mục NGC)";
            case "ic":
                return "Thiên thể sâu (danh mục IC)";
            case "abell":
                return "Cụm thiên hà (danh mục Abell)";
            case "uzc":
                return "Thiên hà (danh mục UZC)";
            default:
                return "Thiên thể";
        }
    }

    @Nullable
    public CelestialObject getTrongTuDien() {
        return trongTuDien;
    }

    public void setTrongTuDien(@Nullable CelestialObject trongTuDien) {
        this.trongTuDien = trongTuDien;
    }
}
