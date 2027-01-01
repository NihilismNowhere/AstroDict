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

    /** Tên sao sáng nhất để hiện lên màn hình, ví dụ "Rigel". */
    @ColumnInfo(name = "sao_sang_nhat")
    public String saoSangNhat;

    /** Id của sao sáng nhất trong bảng star, ví dụ "rigel". Null nếu sao đó chưa có trong app. */
    @ColumnInfo(name = "sao_sang_nhat_id")
    public String saoSangNhatId;

    /** Thời điểm quan sát tốt ở Việt Nam, ví dụ "Buổi tối mùa đông, tháng 12–3". */
    @ColumnInfo(name = "mua_quan_sat")
    public String muaQuanSat;

    /** Độ cao lớn nhất của tâm chòm sao khi nhìn từ Hà Nội (độ). Số âm: luôn nằm dưới chân trời. */
    @ColumnInfo(name = "do_cao_ha_noi")
    public Integer doCaoHaNoi;

    /** Diện tích trên bầu trời (độ vuông). */
    @ColumnInfo(name = "dien_tich")
    public Double dienTich;

    /** Tọa độ tâm chòm sao: xích kinh (0–360 độ) và xích vĩ (−90 đến 90 độ). */
    @ColumnInfo(name = "ra_do")
    public Double raDo;

    @ColumnInfo(name = "dec_do")
    public Double decDo;

    /** Ai đặt ra chòm sao và khi nào, ví dụ "Cổ đại (Ptolemy)". */
    @ColumnInfo(name = "nguon_goc")
    public String nguonGoc;

    /** Câu chuyện chòm sao: tiêu đề, nội dung và nguồn tham khảo. */
    @ColumnInfo(name = "cau_chuyen_tieu_de")
    public String cauChuyenTieuDe;

    @ColumnInfo(name = "cau_chuyen")
    public String cauChuyen;

    @ColumnInfo(name = "cau_chuyen_nguon")
    public String cauChuyenNguon;
}
