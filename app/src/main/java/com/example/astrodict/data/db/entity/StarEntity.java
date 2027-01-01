package com.example.astrodict.data.db.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Bảng star: một ngôi sao. Sao thuộc một hệ thì có system_id; sao "đại diện" cho hệ (hiện trong
 * danh sách "Sao và hệ sao") có la_sao_chinh = 1, các sao thành viên khác có la_sao_chinh = 0.
 */
@Entity(tableName = "star",
        foreignKeys = {
                @ForeignKey(entity = StarSystemEntity.class, parentColumns = "id",
                        childColumns = "system_id", onDelete = ForeignKey.SET_NULL),
                @ForeignKey(entity = ConstellationEntity.class, parentColumns = "id",
                        childColumns = "constellation_id", onDelete = ForeignKey.SET_NULL)
        },
        indices = {@Index("system_id"), @Index("constellation_id"), @Index("la_sao_chinh")})
public class StarEntity extends ThienTheEntity {
    @ColumnInfo(name = "system_id")
    public String systemId;

    @ColumnInfo(name = "constellation_id")
    public String constellationId;

    @ColumnInfo(name = "la_sao_chinh")
    public boolean laSaoChinh;

    /** Tên của sao trong hệ, ví dụ "Sirius A", "Proxima Centauri". Dùng cho thông số "Thành phần". */
    @ColumnInfo(name = "ten_thanh_phan")
    public String tenThanhPhan;

    @ColumnInfo(name = "loai_quang_pho")
    public String loaiQuangPho;

    @ColumnInfo(name = "cap_sao_bieu_kien")
    public Double capSaoBieuKien;

    @ColumnInfo(name = "nhiet_do_k")
    public Integer nhietDoK;

    @ColumnInfo(name = "mau_sac")
    public String mauSac;

    /** Khoảng cách tới Trái Đất (năm ánh sáng). Biết chính xác thì min = max. */
    @ColumnInfo(name = "khoang_cach_min_nas")
    public Double khoangCachMinNamAnhSang;

    @ColumnInfo(name = "khoang_cach_max_nas")
    public Double khoangCachMaxNamAnhSang;

    /** Tọa độ trên bầu trời: xích kinh (0–360 độ) và xích vĩ (−90 đến 90 độ). Có thể null. */
    @ColumnInfo(name = "ra_do")
    public Double raDo;

    @ColumnInfo(name = "dec_do")
    public Double decDo;

    /** Thông số khác dạng "Nhãn: giá trị", mỗi dòng một thông số. Có thể null. */
    @ColumnInfo(name = "thong_tin_them")
    public String thongTinThem;
}
