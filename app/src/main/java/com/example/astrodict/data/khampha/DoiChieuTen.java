package com.example.astrodict.data.khampha;

import com.example.astrodict.model.CelestialObject;

import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Đối chiếu tên astrometry.net trả về ("M 31", "Betelgeuse") với thiên thể trong từ điển.
 * So sánh sau khi chuẩn hóa: bỏ dấu, viết thường, bỏ khoảng trắng và ký hiệu → "m31", "betelgeuse".
 * Không dùng thư viện Android nên chạy được trong unit test thường.
 */
public final class DoiChieuTen {

    private DoiChieuTen() {
    }

    /** "M 31" → "m31", "Thiên Lang (Sirius)" → "thienlangsirius". */
    public static String chuanHoa(String ten) {
        if (ten == null) {
            return "";
        }
        return Normalizer.normalize(ten, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    /**
     * Tạo bảng tra: mỗi tên của thiên thể (tên chính, từng phần của tên khác tách bởi "·",
     * phần trong ngoặc) đã chuẩn hóa → thiên thể.
     */
    public static Map<String, CelestialObject> taoBangTra(List<CelestialObject> tuDien) {
        Map<String, CelestialObject> bang = new HashMap<>();
        for (CelestialObject doiTuong : tuDien) {
            themTen(bang, doiTuong.getTen(), doiTuong);
            themTen(bang, doiTuong.getTenKhac(), doiTuong);
        }
        return bang;
    }

    @Nullable
    public static CelestialObject timTrongTuDien(Map<String, CelestialObject> bang, List<String> tenTrongAnh) {
        for (String ten : tenTrongAnh) {
            CelestialObject doiTuong = bang.get(chuanHoa(ten));
            if (doiTuong != null) {
                return doiTuong;
            }
        }
        return null;
    }

    private static void themTen(Map<String, CelestialObject> bang, @Nullable String ten, CelestialObject doiTuong) {
        if (ten == null) {
            return;
        }
        // "Thiên Lang (Sirius)" → "Thiên Lang", "Sirius"; "Andromeda Galaxy · M31" → "Andromeda Galaxy", "M31".
        for (String phan : ten.split("[·()]")) {
            String khoa = chuanHoa(phan);
            if (khoa.length() >= 2 && !bang.containsKey(khoa)) {
                bang.put(khoa, doiTuong);
            }
        }
        String caTen = chuanHoa(ten);
        if (!caTen.isEmpty() && !bang.containsKey(caTen)) {
            bang.put(caTen, doiTuong);
        }
    }
}
