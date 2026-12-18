package com.example.astrodict.model;

/**
 * Bốn danh mục của tab "Danh mục". Mỗi CelestialObject thuộc đúng một danh mục.
 * Muốn thêm danh mục mới: thêm một giá trị ở đây, thêm thẻ trong fragment_category.xml,
 * thêm icon mặc định trong ImageHelper và thêm nguồn dữ liệu trong CelestialRepository.
 */
public enum Category {
    HE_MAT_TROI("Hệ Mặt Trời"),
    SAO("Sao và hệ sao"),
    THIEN_THE_KHAC("Thiên thể khác"),
    CHOM_SAO("Chòm sao");

    private final String tenHienThi;

    Category(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    /** Tên tiếng Việt hiển thị trên giao diện, ví dụ "Sao và hệ sao". */
    public String getTenHienThi() {
        return tenHienThi;
    }
}
