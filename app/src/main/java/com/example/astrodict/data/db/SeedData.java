package com.example.astrodict.data.db;

import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.data.db.entity.StarSystemEntity;
import com.example.astrodict.data.db.entity.ThienTheEntity;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Đổi các file CSV trong app/src/main/assets/data thành các dòng (entity) để nạp vào SQLite.
 * Mỗi bảng thiên văn có một file cùng tên, ví dụ bảng star ↔ star.csv, và tên cột trong file
 * giống hệt tên cột trong bảng.
 *
 * Muốn sửa dữ liệu: sửa file CSV rồi TĂNG PHIEN_BAN. Lần mở app sau, các bảng thiên văn được xóa
 * và nạp lại (Yêu thích và Nhật ký giữ nguyên). Không đổi id của dữ liệu đã có, vì tab Yêu thích
 * lưu theo id. id phải duy nhất trên TẤT CẢ các bảng thiên thể.
 */
public final class SeedData {
    public static final int PHIEN_BAN = 4;

    /** Thư mục trong assets chứa các file CSV. */
    public static final String THU_MUC = "data/";
    public static final String FILE_CHOM_SAO = "constellation.csv";
    public static final String FILE_HE_SAO = "star_system.csv";
    public static final String FILE_SAO = "star.csv";
    public static final String FILE_THIEN_THE_SAU = "deep_sky_object.csv";
    public static final String FILE_HE_MAT_TROI = "solar_body.csv";

    private SeedData() {
    }

    public static List<ConstellationEntity> chomSao(InputStream file) throws IOException {
        List<ConstellationEntity> ds = new ArrayList<>();
        for (Map<String, String> dong : CsvReader.doc(file)) {
            ConstellationEntity e = new ConstellationEntity();
            docCotChung(e, dong);
            e.maIAU = chu(dong, "ma_iau");
            e.saoSangNhat = chu(dong, "sao_sang_nhat");
            e.saoSangNhatId = chu(dong, "sao_sang_nhat_id");
            e.muaQuanSat = chu(dong, "mua_quan_sat");
            e.doCaoHaNoi = soNguyen(dong, "do_cao_ha_noi");
            e.dienTich = soThuc(dong, "dien_tich");
            e.raDo = soThuc(dong, "ra_do");
            e.decDo = soThuc(dong, "dec_do");
            e.nguonGoc = chu(dong, "nguon_goc");
            e.cauChuyenTieuDe = chu(dong, "cau_chuyen_tieu_de");
            e.cauChuyen = chu(dong, "cau_chuyen");
            e.cauChuyenNguon = chu(dong, "cau_chuyen_nguon");
            ds.add(e);
        }
        return ds;
    }

    public static List<StarSystemEntity> heSao(InputStream file) throws IOException {
        List<StarSystemEntity> ds = new ArrayList<>();
        for (Map<String, String> dong : CsvReader.doc(file)) {
            StarSystemEntity e = new StarSystemEntity();
            e.id = chu(dong, "id");
            e.ten = chu(dong, "ten");
            e.soThanhPhan = soNguyen(dong, "so_thanh_phan");
            e.khoangCachNamAnhSang = soThuc(dong, "khoang_cach_nam_as");
            ds.add(e);
        }
        return ds;
    }

    public static List<StarEntity> sao(InputStream file) throws IOException {
        List<StarEntity> ds = new ArrayList<>();
        for (Map<String, String> dong : CsvReader.doc(file)) {
            StarEntity e = new StarEntity();
            docCotChung(e, dong);
            e.systemId = chu(dong, "system_id");
            e.constellationId = chu(dong, "constellation_id");
            e.laSaoChinh = "1".equals(chu(dong, "la_sao_chinh"));
            e.tenThanhPhan = chu(dong, "ten_thanh_phan");
            e.loaiQuangPho = chu(dong, "loai_quang_pho");
            e.capSaoBieuKien = soThuc(dong, "cap_sao_bieu_kien");
            e.nhietDoK = soNguyen(dong, "nhiet_do_k");
            e.mauSac = chu(dong, "mau_sac");
            e.khoangCachMinNamAnhSang = soThuc(dong, "khoang_cach_min_nas");
            e.khoangCachMaxNamAnhSang = soThuc(dong, "khoang_cach_max_nas");
            e.raDo = soThuc(dong, "ra_do");
            e.decDo = soThuc(dong, "dec_do");
            e.thongTinThem = chu(dong, "thong_tin_them");
            ds.add(e);
        }
        return ds;
    }

    public static List<DeepSkyObjectEntity> thienTheSau(InputStream file) throws IOException {
        List<DeepSkyObjectEntity> ds = new ArrayList<>();
        for (Map<String, String> dong : CsvReader.doc(file)) {
            DeepSkyObjectEntity e = new DeepSkyObjectEntity();
            docCotChung(e, dong);
            e.constellationId = chu(dong, "constellation_id");
            e.maMessier = chu(dong, "ma_messier");
            e.maNgcIc = chu(dong, "ma_ngc_ic");
            e.capSaoBieuKien = soThuc(dong, "cap_sao_bieu_kien");
            e.khoangCachNamAnhSang = soThuc(dong, "khoang_cach_nam_as");
            String nhinMatThuong = chu(dong, "nhin_mat_thuong"); // "1", "0" hoặc để trống
            e.nhinMatThuong = nhinMatThuong == null ? null : "1".equals(nhinMatThuong);
            e.raDo = soThuc(dong, "ra_do");
            e.decDo = soThuc(dong, "dec_do");
            e.thongTinThem = chu(dong, "thong_tin_them");
            ds.add(e);
        }
        return ds;
    }

    public static List<SolarBodyEntity> thienTheHeMatTroi(InputStream file) throws IOException {
        List<SolarBodyEntity> ds = new ArrayList<>();
        for (Map<String, String> dong : CsvReader.doc(file)) {
            SolarBodyEntity e = new SolarBodyEntity();
            docCotChung(e, dong);
            e.parentId = chu(dong, "parent_id");
            e.loai = chu(dong, "loai");
            e.mauSac = chu(dong, "mau_sac");
            e.duongKinhKm = soThuc(dong, "duong_kinh_km");
            e.khoangCachAU = soThuc(dong, "khoang_cach_au");
            e.chuKyQuyDao = chu(dong, "chu_ky_quy_dao");
            e.chuKyTuQuay = chu(dong, "chu_ky_tu_quay");
            e.soVeTinh = soNguyen(dong, "so_ve_tinh");
            e.veTinhTieuBieu = chu(dong, "ve_tinh_tieu_bieu");
            e.ngayCapNhat = chu(dong, "ngay_cap_nhat");
            e.thongTinThem = chu(dong, "thong_tin_them");
            ds.add(e);
        }
        return ds;
    }

    // ===================== Hàm phụ =====================

    // Các cột mà bảng thiên thể nào cũng có (xem ThienTheEntity).
    private static void docCotChung(ThienTheEntity e, Map<String, String> dong) {
        e.id = chu(dong, "id");
        e.ten = chu(dong, "ten");
        e.tenKhac = chu(dong, "ten_khac");
        e.phanLoai = chu(dong, "phan_loai");
        e.moTa = chu(dong, "mo_ta");
        e.tenAnh = chu(dong, "ten_anh");
        e.thuTu = soNguyen(dong, "thu_tu");
    }

    // Ô để trống nghĩa là chưa có dữ liệu → null, app sẽ hiện "(chưa rõ)".
    private static String chu(Map<String, String> dong, String cot) {
        String giaTri = dong.get(cot);
        return giaTri == null || giaTri.isEmpty() ? null : giaTri;
    }

    private static Double soThuc(Map<String, String> dong, String cot) {
        String giaTri = chu(dong, cot);
        return giaTri == null ? null : Double.valueOf(giaTri);
    }

    private static Integer soNguyen(Map<String, String> dong, String cot) {
        String giaTri = chu(dong, cot);
        return giaTri == null ? null : Integer.valueOf(giaTri);
    }
}
