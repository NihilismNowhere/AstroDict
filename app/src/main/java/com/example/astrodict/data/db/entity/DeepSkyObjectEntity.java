package com.example.astrodict.data.db.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/** Bảng deep_sky_object: thiên hà, tinh vân, cụm sao (danh mục "Thiên thể khác"). */
@Entity(tableName = "deep_sky_object",
        foreignKeys = @ForeignKey(entity = ConstellationEntity.class, parentColumns = "id",
                childColumns = "constellation_id", onDelete = ForeignKey.SET_NULL),
        indices = @Index("constellation_id"))
public class DeepSkyObjectEntity extends ThienTheEntity {
    @ColumnInfo(name = "constellation_id")
    public String constellationId;

    @ColumnInfo(name = "ma_messier")
    public String maMessier;

    /** Mã trong danh lục NGC hoặc IC, ví dụ "NGC 224". */
    @ColumnInfo(name = "ma_ngc_ic")
    public String maNgcIc;

    @ColumnInfo(name = "cap_sao_bieu_kien")
    public Double capSaoBieuKien;

    @ColumnInfo(name = "khoang_cach_nam_as")
    public Double khoangCachNamAnhSang;

    @ColumnInfo(name = "nhin_mat_thuong")
    public Boolean nhinMatThuong;

    /** Tọa độ trên bầu trời: xích kinh (0–360 độ) và xích vĩ (−90 đến 90 độ). Có thể null. */
    @ColumnInfo(name = "ra_do")
    public Double raDo;

    @ColumnInfo(name = "dec_do")
    public Double decDo;

    /** Thông số khác dạng "Nhãn: giá trị", mỗi dòng một thông số. Có thể null. */
    @ColumnInfo(name = "thong_tin_them")
    public String thongTinThem;
}
