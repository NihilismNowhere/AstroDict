package com.example.astrodict;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.astrodict.data.db.SeedData;
import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.data.db.entity.StarSystemEntity;

import org.junit.Before;
import org.junit.Test;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Kiểm tra các file CSV trong app/src/main/assets/data trước khi app nạp vào SQLite:
 * id không trùng, khóa ngoại trỏ tới dòng có thật, không thiếu mô tả.
 * Sửa file CSV xong nên chạy lại: gradlew test
 */
public class SeedDataTest {
    private List<ConstellationEntity> chomSao;
    private List<StarSystemEntity> heSao;
    private List<StarEntity> sao;
    private List<DeepSkyObjectEntity> thienTheSau;
    private List<SolarBodyEntity> thienTheHeMatTroi;

    // Trong máy ảo Java của bài test không có assets, nên mở thẳng file trong thư mục dự án.
    private static InputStream moFile(String ten) throws IOException {
        return new FileInputStream("src/main/assets/" + SeedData.THU_MUC + ten);
    }

    @Before
    public void docFile() throws IOException {
        chomSao = SeedData.chomSao(moFile(SeedData.FILE_CHOM_SAO));
        heSao = SeedData.heSao(moFile(SeedData.FILE_HE_SAO));
        sao = SeedData.sao(moFile(SeedData.FILE_SAO));
        thienTheSau = SeedData.thienTheSau(moFile(SeedData.FILE_THIEN_THE_SAU));
        thienTheHeMatTroi = SeedData.thienTheHeMatTroi(moFile(SeedData.FILE_HE_MAT_TROI));
    }

    @Test
    public void duSoLuong() {
        assertEquals(88, chomSao.size());
        assertEquals(13, heSao.size());
        assertEquals(648, sao.size());
        assertEquals(159, thienTheSau.size());
        assertEquals(21, thienTheHeMatTroi.size());
    }

    @Test
    public void idThienTheKhongTrungGiuaCacBang() {
        Set<String> ids = new HashSet<>();
        for (ConstellationEntity e : chomSao) assertTrue("Trùng id " + e.id, ids.add(e.id));
        for (StarEntity e : sao) assertTrue("Trùng id " + e.id, ids.add(e.id));
        for (DeepSkyObjectEntity e : thienTheSau) assertTrue("Trùng id " + e.id, ids.add(e.id));
        for (SolarBodyEntity e : thienTheHeMatTroi) assertTrue("Trùng id " + e.id, ids.add(e.id));
    }

    @Test
    public void khoaNgoaiTroToiDongCoThat() {
        Set<String> idChomSao = new HashSet<>();
        Set<String> maIAU = new HashSet<>();
        for (ConstellationEntity e : chomSao) {
            idChomSao.add(e.id);
            assertTrue("Trùng mã IAU " + e.maIAU, maIAU.add(e.maIAU));
        }
        Set<String> idHeSao = new HashSet<>();
        for (StarSystemEntity e : heSao) idHeSao.add(e.id);
        Set<String> idSao = new HashSet<>();
        for (StarEntity e : sao) idSao.add(e.id);
        Set<String> idHeMatTroi = new HashSet<>();
        for (SolarBodyEntity e : thienTheHeMatTroi) idHeMatTroi.add(e.id);

        for (StarEntity e : sao) {
            kiemTraKhoaNgoai(e.id, e.constellationId, idChomSao);
            kiemTraKhoaNgoai(e.id, e.systemId, idHeSao);
        }
        for (DeepSkyObjectEntity e : thienTheSau) {
            kiemTraKhoaNgoai(e.id, e.constellationId, idChomSao);
        }
        for (SolarBodyEntity e : thienTheHeMatTroi) {
            kiemTraKhoaNgoai(e.id, e.parentId, idHeMatTroi);
        }
        for (ConstellationEntity e : chomSao) {
            kiemTraKhoaNgoai(e.id, e.saoSangNhatId, idSao);
        }
    }

    // Khóa ngoại được phép trống; nếu có thì phải trỏ tới một id có thật.
    private static void kiemTraKhoaNgoai(String id, String khoaNgoai, Set<String> idCoThat) {
        if (khoaNgoai != null) {
            assertTrue(id + " → " + khoaNgoai, idCoThat.contains(khoaNgoai));
        }
    }

    @Test
    public void thienTheNaoCungCoTenPhanLoaiVaMoTa() {
        for (ConstellationEntity e : chomSao) kiemTraChu(e.id, e.ten, e.phanLoai, e.moTa);
        for (StarEntity e : sao) kiemTraChu(e.id, e.ten, e.phanLoai, e.moTa);
        for (DeepSkyObjectEntity e : thienTheSau) kiemTraChu(e.id, e.ten, e.phanLoai, e.moTa);
        for (SolarBodyEntity e : thienTheHeMatTroi) kiemTraChu(e.id, e.ten, e.phanLoai, e.moTa);
    }

    @Test
    public void chomSaoNaoCungCoCauChuyenVaMuaQuanSat() {
        for (ConstellationEntity e : chomSao) {
            kiemTraChu(e.id, e.cauChuyenTieuDe, e.cauChuyen, e.cauChuyenNguon,
                    e.muaQuanSat, e.nguonGoc, e.saoSangNhat);
            assertNotNull(e.id, e.dienTich);
        }
    }

    private static void kiemTraChu(String id, String... cacChu) {
        for (String chu : cacChu) {
            assertNotNull("Thiếu chữ ở " + id, chu);
            assertFalse("Thiếu chữ ở " + id, chu.trim().isEmpty());
        }
    }

    @Test
    public void duCacThienTheChinhTrongHeMatTroi() {
        Set<String> ids = new HashSet<>();
        for (SolarBodyEntity e : thienTheHeMatTroi) ids.add(e.id);
        for (String id : new String[]{"sao_thuy", "sao_kim", "trai_dat", "sao_hoa", "sao_moc", "sao_tho",
                "sao_thien_vuong", "sao_hai_vuong", "sao_diem_vuong", "sao_choi_halley"}) {
            assertTrue("Thiếu " + id, ids.contains(id));
        }
    }
}
