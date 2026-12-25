package com.example.astrodict.data;

import com.example.astrodict.data.db.AppDatabase;
import com.example.astrodict.data.db.DatabaseProvider;
import com.example.astrodict.data.db.dao.ThienVanDao;
import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;

import androidx.annotation.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Nơi DUY NHẤT giao diện lấy dữ liệu thiên thể. Giao diện không cần biết dữ liệu đến từ đâu.
 * Dữ liệu nằm trong SQLite (Room) ngay trên máy, nạp từ các file CSV trong assets/data ở lần mở app đầu tiên:
 * - Hệ Mặt Trời: bảng solar_body
 * - Sao và hệ sao: bảng star (chỉ sao chính), kèm star_system và constellation
 * - Thiên thể khác: bảng deep_sky_object
 * - Chòm sao: bảng constellation
 * Truy vấn chạy trên luồng nền; kết quả trả về qua Callback trên main thread.
 */
public final class CelestialRepository {

    private CelestialRepository() {
    }

    public interface Callback {
        void onLoaded(List<CelestialObject> ketQua);

        void onError(Exception exception);
    }

    /** Callback cho timTheoId: doiTuong là null nếu không tìm thấy. */
    public interface MotDoiTuongCallback {
        void onResult(@Nullable CelestialObject doiTuong);
    }

    public static void taiTheoDanhMuc(Category danhMuc, Callback callback) {
        DatabaseProvider.chay(db -> docDanhMuc(db, danhMuc), chuyenTiep(callback));
    }

    /** Gộp cả 4 danh mục theo thứ tự trong enum Category. Dùng cho tìm kiếm và Yêu thích. */
    public static void taiTatCa(Callback callback) {
        DatabaseProvider.chay(db -> {
            List<CelestialObject> tatCa = new ArrayList<>();
            for (Category danhMuc : Category.values()) {
                tatCa.addAll(docDanhMuc(db, danhMuc));
            }
            return tatCa;
        }, chuyenTiep(callback));
    }

    public static void timTheoId(String id, MotDoiTuongCallback callback) {
        taiTatCa(new Callback() {
            @Override
            public void onLoaded(List<CelestialObject> ketQua) {
                for (CelestialObject doiTuong : ketQua) {
                    if (doiTuong.getId().equals(id)) {
                        callback.onResult(doiTuong);
                        return;
                    }
                }
                callback.onResult(null);
            }

            @Override
            public void onError(Exception exception) {
                callback.onResult(null);
            }
        });
    }

    // Chạy trên luồng nền (bên trong DatabaseProvider.chay).
    private static List<CelestialObject> docDanhMuc(AppDatabase db, Category danhMuc) {
        ThienVanDao dao = db.thienVanDao();
        List<CelestialObject> ketQua = new ArrayList<>();
        switch (danhMuc) {
            case HE_MAT_TROI:
                for (SolarBodyEntity e : dao.layThienTheHeMatTroi()) {
                    ketQua.add(CelestialMapper.tuThienTheHeMatTroi(e));
                }
                break;
            case SAO: {
                Map<String, ConstellationEntity> chomSao = chomSaoTheoId(dao);
                for (StarEntity e : dao.layCacSaoChinh()) {
                    List<StarEntity> thanhPhan = e.systemId == null
                            ? Collections.emptyList() : dao.layThanhPhanHeSao(e.systemId);
                    ketQua.add(CelestialMapper.tuSao(e, layChomSao(chomSao, e.constellationId),
                            e.systemId == null ? null : dao.layHeSao(e.systemId), thanhPhan));
                }
                break;
            }
            case THIEN_THE_KHAC: {
                Map<String, ConstellationEntity> chomSao = chomSaoTheoId(dao);
                for (DeepSkyObjectEntity e : dao.layThienTheSau()) {
                    ketQua.add(CelestialMapper.tuThienTheSau(e, layChomSao(chomSao, e.constellationId)));
                }
                break;
            }
            case CHOM_SAO:
                for (ConstellationEntity e : dao.layChomSao()) {
                    ketQua.add(CelestialMapper.tuChomSao(e, dao.laySaoCuaChomSao(e.id),
                            dao.demThienTheSauCuaChomSao(e.id)));
                }
                break;
        }
        return ketQua;
    }

    private static Map<String, ConstellationEntity> chomSaoTheoId(ThienVanDao dao) {
        Map<String, ConstellationEntity> ketQua = new HashMap<>();
        for (ConstellationEntity e : dao.layChomSao()) {
            ketQua.put(e.id, e);
        }
        return ketQua;
    }

    @Nullable
    private static ConstellationEntity layChomSao(Map<String, ConstellationEntity> chomSao, @Nullable String id) {
        return id == null ? null : chomSao.get(id);
    }

    private static KetQuaCallback<List<CelestialObject>> chuyenTiep(Callback callback) {
        return new KetQuaCallback<List<CelestialObject>>() {
            @Override
            public void onResult(List<CelestialObject> ketQua) {
                callback.onLoaded(ketQua);
            }

            @Override
            public void onError(Exception exception) {
                callback.onError(exception);
            }
        };
    }

    /** "Sao Hỏa" → "sao_hoa": viết thường, bỏ dấu, thay khoảng trắng bằng "_". Dùng khi tạo id mới. */
    public static String taoId(String ten) {
        String khongDau = Normalizer.normalize(ten, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
        return khongDau.replaceAll("[^a-z0-9]+", "_");
    }
}
