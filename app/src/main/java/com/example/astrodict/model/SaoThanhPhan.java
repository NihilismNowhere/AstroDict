package com.example.astrodict.model;

import java.io.Serializable;

/**
 * Một ngôi sao trong hệ sao, dùng cho thẻ "Hệ sao" và sơ đồ quỹ đạo trên trang chi tiết.
 * Lấy từ bảng star (các dòng cùng system_id).
 */
public class SaoThanhPhan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String ten;
    /** Ví dụ "G2V", "DA2", "M5.5Ve". Có thể null. */
    private final String loaiQuangPho;
    /** Ví dụ "Sao lùn trắng". Có thể null. */
    private final String phanLoai;
    private final boolean laSaoChinh;

    public SaoThanhPhan(String ten, String loaiQuangPho, String phanLoai, boolean laSaoChinh) {
        this.ten = ten;
        this.loaiQuangPho = loaiQuangPho;
        this.phanLoai = phanLoai;
        this.laSaoChinh = laSaoChinh;
    }

    public String getTen() {
        return ten;
    }

    public String getLoaiQuangPho() {
        return loaiQuangPho;
    }

    public String getPhanLoai() {
        return phanLoai;
    }

    public boolean isLaSaoChinh() {
        return laSaoChinh;
    }
}
