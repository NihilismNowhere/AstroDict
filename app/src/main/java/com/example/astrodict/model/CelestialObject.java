package com.example.astrodict.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Một thiên thể bất kỳ trong từ điển: hành tinh, sao, thiên hà, tinh vân, sao chổi, chòm sao...
 * Mọi màn hình (danh sách, chi tiết, tìm kiếm, yêu thích) chỉ làm việc với lớp này,
 * nên khi đổi cấu trúc database chỉ cần sửa phần chuyển đổi trong data/CelestialMapper.
 * Implements Serializable để gửi nguyên đối tượng sang CelestialDetailActivity qua Intent.
 */
public class CelestialObject implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Mã định danh duy nhất, viết thường, không dấu, nối bằng dấu gạch dưới. Ví dụ "sirius",
     * "sao_hoa", "chom_orion". Tab Yêu thích lưu mã này, nên đừng đổi mã của dữ liệu đã có.
     */
    private String id;

    /** Tên tiếng Việt hiển thị chính. Ví dụ "Thiên Lang (Sirius)". */
    private String ten;

    /** Tên tiếng Anh / tên khoa học / mã danh mục. Ví dụ "Sirius · Alpha Canis Majoris". Có thể null. */
    private String tenKhac;

    /** Thuộc danh mục nào trong 4 danh mục của tab "Danh mục". */
    private Category danhMuc;

    /** Phân loại ngắn, hiện dưới tên. Ví dụ "Hệ sao đôi", "Thiên hà xoắn ốc". */
    private String phanLoai;

    /** Đoạn mô tả 1-3 câu, hiện trong thẻ đầu tiên của trang chi tiết. */
    private String moTa;

    /**
     * Các thông số "nhãn → giá trị", hiện theo đúng thứ tự thêm vào trên trang chi tiết.
     * Ví dụ "Khoảng cách" → "~8,6 năm ánh sáng". Mỗi loại thiên thể có thể dùng nhãn khác nhau.
     */
    private LinkedHashMap<String, String> thongSo = new LinkedHashMap<>();

    /**
     * Tên ảnh trong res/drawable (không có đuôi), ví dụ "mars" cho mars.png.
     * Để null nếu chưa có ảnh: ImageHelper sẽ dùng icon mặc định của danh mục.
     */
    private String tenAnh;

    /**
     * Chỉ dùng cho chòm sao: viết tắt IAU gồm 3 chữ cái, ví dụ "Ori", "UMa".
     * ImageHelper tìm ảnh assets/constellations/&lt;maIAU viết thường&gt;.png, ví dụ ori.png.
     * Các danh mục khác để null.
     */
    private String maIAU;

    /**
     * Chỉ dùng cho danh mục Sao: số sao trong hệ (1 = sao đơn). 0 nghĩa là không rõ.
     * Lấy từ star_system.so_thanh_phan; có thể lớn hơn số sao có trong thanhPhanHe
     * khi database chưa có dòng cho mọi sao của hệ (ví dụ Polaris).
     */
    private int soSaoTrongHe;

    /** Chỉ dùng cho danh mục Sao: các sao của hệ có trong database, sao chính đứng đầu. */
    private ArrayList<SaoThanhPhan> thanhPhanHe = new ArrayList<>();

    /** Chỉ dùng cho chòm sao: câu chuyện chòm sao (tiêu đề, nội dung, nguồn). Có thể null. */
    private String cauChuyenTieuDe;
    private String cauChuyen;
    private String cauChuyenNguon;

    // Constructor rỗng: giữ lại cho các thư viện cần tạo đối tượng rồi gán từng trường.
    public CelestialObject() {
    }

    public CelestialObject(String id, String ten, String tenKhac, Category danhMuc,
                           String phanLoai, String moTa, String tenAnh, String maIAU) {
        this.id = id;
        this.ten = ten;
        this.tenKhac = tenKhac;
        this.danhMuc = danhMuc;
        this.phanLoai = phanLoai;
        this.moTa = moTa;
        this.tenAnh = tenAnh;
        this.maIAU = maIAU;
    }

    /** Thêm một dòng thông số; trả về chính đối tượng để viết nối tiếp .themThongSo(...).themThongSo(...). */
    public CelestialObject themThongSo(String nhan, String giaTri) {
        thongSo.put(nhan, giaTri);
        return this;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getTenKhac() {
        return tenKhac;
    }

    public void setTenKhac(String tenKhac) {
        this.tenKhac = tenKhac;
    }

    public Category getDanhMuc() {
        return danhMuc;
    }

    public void setDanhMuc(Category danhMuc) {
        this.danhMuc = danhMuc;
    }

    public String getPhanLoai() {
        return phanLoai;
    }

    public void setPhanLoai(String phanLoai) {
        this.phanLoai = phanLoai;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public LinkedHashMap<String, String> getThongSo() {
        return thongSo;
    }

    public void setThongSo(LinkedHashMap<String, String> thongSo) {
        this.thongSo = thongSo;
    }

    public String getTenAnh() {
        return tenAnh;
    }

    public void setTenAnh(String tenAnh) {
        this.tenAnh = tenAnh;
    }

    /** Giá trị của một thông số, ví dụ getThongSo("Loại quang phổ") → "G2V"; null nếu không có. */
    public String getThongSo(String nhan) {
        return thongSo == null ? null : thongSo.get(nhan);
    }

    public int getSoSaoTrongHe() {
        return soSaoTrongHe;
    }

    public void setSoSaoTrongHe(int soSaoTrongHe) {
        this.soSaoTrongHe = soSaoTrongHe;
    }

    public List<SaoThanhPhan> getThanhPhanHe() {
        return thanhPhanHe;
    }

    public void setThanhPhanHe(List<SaoThanhPhan> thanhPhanHe) {
        this.thanhPhanHe = new ArrayList<>(thanhPhanHe);
    }

    public String getCauChuyenTieuDe() {
        return cauChuyenTieuDe;
    }

    public String getCauChuyen() {
        return cauChuyen;
    }

    public String getCauChuyenNguon() {
        return cauChuyenNguon;
    }

    public void setCauChuyen(String tieuDe, String noiDung, String nguon) {
        this.cauChuyenTieuDe = tieuDe;
        this.cauChuyen = noiDung;
        this.cauChuyenNguon = nguon;
    }

    public String getMaIAU() {
        return maIAU;
    }

    public void setMaIAU(String maIAU) {
        this.maIAU = maIAU;
    }
}
