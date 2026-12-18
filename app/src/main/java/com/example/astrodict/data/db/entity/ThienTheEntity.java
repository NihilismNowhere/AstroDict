package com.example.astrodict.data.db.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.PrimaryKey;

/**
 * Các cột chung của mọi bảng thiên thể (constellation, star, deep_sky_object, solar_body).
 * Không phải một bảng: Room chép các cột này vào từng bảng con kế thừa lớp này.
 */
public abstract class ThienTheEntity {
    /** Mã duy nhất trong TOÀN BỘ các bảng thiên thể, ví dụ "sao_hoa". Tab Yêu thích lưu mã này. */
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "id")
    public String id = "";

    @NonNull
    @ColumnInfo(name = "ten")
    public String ten = "";

    @ColumnInfo(name = "ten_khac")
    public String tenKhac;

    @ColumnInfo(name = "phan_loai")
    public String phanLoai;

    @ColumnInfo(name = "mo_ta")
    public String moTa;

    /** Tên ảnh trong res/drawable (không có đuôi), có thể null. */
    @ColumnInfo(name = "ten_anh")
    public String tenAnh;

    /** Thứ tự hiển thị trong danh sách (số nhỏ đứng trước). */
    @ColumnInfo(name = "thu_tu")
    public int thuTu;
}
