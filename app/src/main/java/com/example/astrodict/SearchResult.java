package com.example.astrodict;

import android.content.Intent;

// Một dòng kết quả trong thanh tìm kiếm của Danh mục.
// Mỗi mục (Hệ Mặt Trời, Sao và hệ sao, Thiên thể khác, Chòm sao) tự tạo SearchResult cho
// dữ liệu của mình, nên khi thêm dữ liệu mới không cần sửa giao diện tìm kiếm.
public class SearchResult {
    private final String ten;      // Tên hiển thị, ví dụ "Sao Hỏa".
    private final String moTaNgan; // Dòng phụ, ví dụ "Hệ Mặt Trời · Hành tinh đất đá".
    private final Intent manHinhChiTiet; // Màn hình mở ra khi bấm vào kết quả.

    public SearchResult(String ten, String moTaNgan, Intent manHinhChiTiet) {
        this.ten = ten;
        this.moTaNgan = moTaNgan;
        this.manHinhChiTiet = manHinhChiTiet;
    }

    public String getTen() {
        return ten;
    }

    public String getMoTaNgan() {
        return moTaNgan;
    }

    public Intent getManHinhChiTiet() {
        return manHinhChiTiet;
    }
}
