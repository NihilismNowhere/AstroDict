package com.example.astrodict.data.db.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;

/** Bảng constellation: một chòm sao. Sao và thiên thể sâu trỏ tới bảng này qua constellation_id. */
@Entity(tableName = "constellation", indices = {@Index(value = "ma_iau", unique = true)})
public class ConstellationEntity extends ThienTheEntity {
    /** Viết tắt IAU 3 chữ cái, ví dụ "Ori". ImageHelper tìm ảnh assets/constellations/ori.png. */
    @NonNull
    @ColumnInfo(name = "ma_iau")
    public String maIAU = "";

    @ColumnInfo(name = "sao_sang_nhat")
    public String saoSangNhat;

    /** Thời điểm quan sát tốt ở Việt Nam, ví dụ "Buổi tối mùa đông, tháng 12–3". */
    @ColumnInfo(name = "mua_quan_sat")
    public String muaQuanSat;
}
