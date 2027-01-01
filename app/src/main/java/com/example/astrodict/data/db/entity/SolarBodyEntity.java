package com.example.astrodict.data.db.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Bảng solar_body: thiên thể trong Hệ Mặt Trời (hành tinh, hành tinh lùn, tiểu hành tinh, sao chổi, vệ tinh).
 * parent_id trỏ tới thiên thể mẹ (ví dụ vệ tinh → hành tinh); null nghĩa là quay quanh Mặt Trời.
 */
@Entity(tableName = "solar_body",
        foreignKeys = @ForeignKey(entity = SolarBodyEntity.class, parentColumns = "id",
                childColumns = "parent_id", onDelete = ForeignKey.SET_NULL),
        indices = {@Index("parent_id"), @Index("loai")})
public class SolarBodyEntity extends ThienTheEntity {
    public static final String LOAI_HANH_TINH = "hanh_tinh";
    public static final String LOAI_HANH_TINH_LUN = "hanh_tinh_lun";
    public static final String LOAI_VE_TINH = "ve_tinh";
    public static final String LOAI_SAO_CHOI = "sao_choi";
    public static final String LOAI_TIEU_HANH_TINH = "tieu_hanh_tinh";

    @ColumnInfo(name = "parent_id")
    public String parentId;

    /** Một trong các hằng LOAI_... ở trên. */
    @ColumnInfo(name = "loai")
    public String loai;

    @ColumnInfo(name = "mau_sac")
    public String mauSac;

    @ColumnInfo(name = "duong_kinh_km")
    public Double duongKinhKm;

    /** Khoảng cách trung bình tới Mặt Trời (AU). Null thì xếp cuối danh sách. */
    @ColumnInfo(name = "khoang_cach_au")
    public Double khoangCachAU;

    @ColumnInfo(name = "chu_ky_quy_dao")
    public String chuKyQuyDao;

    @ColumnInfo(name = "chu_ky_tu_quay")
    public String chuKyTuQuay;

    @ColumnInfo(name = "so_ve_tinh")
    public Integer soVeTinh;

    /** Các vệ tinh tiêu biểu, cách nhau bằng ", ". */
    @ColumnInfo(name = "ve_tinh_tieu_bieu")
    public String veTinhTieuBieu;

    /** Ngày cập nhật số vệ tinh, dạng yyyy-MM-dd. */
    @ColumnInfo(name = "ngay_cap_nhat")
    public String ngayCapNhat;

    /** Thông số khác dạng "Nhãn: giá trị", mỗi dòng một thông số. Có thể null. */
    @ColumnInfo(name = "thong_tin_them")
    public String thongTinThem;
}
