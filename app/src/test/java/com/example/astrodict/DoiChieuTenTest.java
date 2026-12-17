package com.example.astrodict;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import com.example.astrodict.data.khampha.DoiChieuTen;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Kiểm tra cách khớp tên astrometry.net trả về với thiên thể trong từ điển. Chạy: gradlew test. */
public class DoiChieuTenTest {

    private final CelestialObject andromeda = new CelestialObject("andromeda", "Thiên hà Andromeda",
            "Andromeda Galaxy · M31", Category.THIEN_THE_KHAC, null, null, null, null);
    private final CelestialObject sirius = new CelestialObject("sirius", "Thiên Lang (Sirius)",
            "Sirius · Alpha Canis Majoris", Category.SAO, null, null, null, null);
    private final Map<String, CelestialObject> bang =
            DoiChieuTen.taoBangTra(Arrays.asList(andromeda, sirius));

    @Test
    public void chuanHoaBoDauVaKhoangTrang() {
        assertEquals("m31", DoiChieuTen.chuanHoa("M 31"));
        assertEquals("thienlangsirius", DoiChieuTen.chuanHoa("Thiên Lang (Sirius)"));
        assertEquals("", DoiChieuTen.chuanHoa(null));
    }

    @Test
    public void khopMaMessierCoKhoangTrang() {
        assertSame(andromeda, DoiChieuTen.timTrongTuDien(bang, Arrays.asList("NGC 224", "M 31")));
    }

    @Test
    public void khopTenRiengTrongNgoac() {
        assertSame(sirius, DoiChieuTen.timTrongTuDien(bang, Collections.singletonList("Sirius")));
    }

    @Test
    public void khongKhopThiTraVeNull() {
        List<String> ten = Arrays.asList("NGC 1976", "M 42");
        assertNull(DoiChieuTen.timTrongTuDien(bang, ten));
        // "M 3" không được khớp nhầm với "M31".
        assertNull(DoiChieuTen.timTrongTuDien(bang, Collections.singletonList("M 3")));
    }
}
