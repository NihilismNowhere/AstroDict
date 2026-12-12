package com.example.astrodict.data.db.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Bảng star_system: một hệ nhiều sao (Sirius, Alpha Centauri...). Các sao thành viên trỏ tới qua star.system_id. */
@Entity(tableName = "star_system")
public class StarSystemEntity {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "id")
    public String id = "";

    @NonNull
    @ColumnInfo(name = "ten")
    public String ten = "";

    /** Tổng số sao trong hệ (kể cả các sao chưa có dòng trong bảng star). */
    @ColumnInfo(name = "so_thanh_phan")
    public int soThanhPhan;

    @ColumnInfo(name = "khoang_cach_nam_as")
    public Double khoangCachNamAnhSang;
}
