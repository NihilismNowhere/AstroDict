package com.example.astrodict;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.astrodict.data.db.SeedData;
import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.data.db.entity.StarSystemEntity;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

/**
 * Kiểm tra dữ liệu mẫu trước khi nạp vào SQLite: id không trùng, khóa ngoại trỏ tới dòng có thật.
 * Chạy: gradlew test. Sửa SeedData xong nên chạy lại.
 */
public class SeedDataTest {

    @Test
    public void idThienTheKhongTrungGiuaCacBang() {
        Set<String> ids = new HashSet<>();
        for (ConstellationEntity e : SeedData.chomSao()) assertTrue("Trùng id " + e.id, ids.add(e.id));
        for (StarEntity e : SeedData.sao()) assertTrue("Trùng id " + e.id, ids.add(e.id));
        for (DeepSkyObjectEntity e : SeedData.thienTheSau()) assertTrue("Trùng id " + e.id, ids.add(e.id));
        for (SolarBodyEntity e : SeedData.thienTheHeMatTroi()) assertTrue("Trùng id " + e.id, ids.add(e.id));
    }

    @Test
    public void khoaNgoaiTroToiDongCoThat() {
        Set<String> chomSao = new HashSet<>();
        Set<String> maIAU = new HashSet<>();
        for (ConstellationEntity e : SeedData.chomSao()) {
            chomSao.add(e.id);
            assertTrue("Trùng mã IAU " + e.maIAU, maIAU.add(e.maIAU));
        }
        Set<String> heSao = new HashSet<>();
        for (StarSystemEntity e : SeedData.heSao()) heSao.add(e.id);

        for (StarEntity e : SeedData.sao()) {
            if (e.constellationId != null) assertTrue(e.id + " → " + e.constellationId, chomSao.contains(e.constellationId));
            if (e.systemId != null) assertTrue(e.id + " → " + e.systemId, heSao.contains(e.systemId));
        }
        for (DeepSkyObjectEntity e : SeedData.thienTheSau()) {
            if (e.constellationId != null) assertTrue(e.id + " → " + e.constellationId, chomSao.contains(e.constellationId));
        }
        Set<String> thienTheHeMatTroi = new HashSet<>();
        for (SolarBodyEntity e : SeedData.thienTheHeMatTroi()) thienTheHeMatTroi.add(e.id);
        for (SolarBodyEntity e : SeedData.thienTheHeMatTroi()) {
            if (e.parentId != null) assertTrue(e.id + " → " + e.parentId, thienTheHeMatTroi.contains(e.parentId));
        }
    }

    @Test
    public void duCacThienTheChinh() {
        Set<String> heMatTroi = new HashSet<>();
        for (SolarBodyEntity e : SeedData.thienTheHeMatTroi()) heMatTroi.add(e.id);
        for (String id : new String[]{"sao_thuy", "sao_kim", "trai_dat", "sao_hoa", "sao_moc", "sao_tho",
                "sao_thien_vuong", "sao_hai_vuong", "sao_diem_vuong", "sao_choi_halley"}) {
            assertTrue("Thiếu " + id, heMatTroi.contains(id));
        }
        int saoChinh = 0;
        for (StarEntity e : SeedData.sao()) {
            if (e.laSaoChinh) saoChinh++;
            assertNotNull(e.ten);
        }
        assertEquals(22, saoChinh);
    }
}
