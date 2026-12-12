package com.example.astrodict.data;

import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.model.Planet;

import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.Nullable;

import java.text.NumberFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Nơi DUY NHẤT giao diện lấy dữ liệu thiên thể. Giao diện không cần biết dữ liệu đến từ đâu.
 * - Hệ Mặt Trời: đọc Firebase qua PlanetRepository; lỗi hoặc trống thì dùng hành tinh mẫu.
 * - Sao và hệ sao, Thiên thể khác, Chòm sao: hiện lấy từ MockCelestialData.
 * Kết quả luôn trả về qua Callback (có thể ngay lập tức với dữ liệu mẫu, hoặc sau khi Firebase trả lời).
 */
public final class CelestialRepository {
    private static final String TAG = "CelestialRepository";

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
        if (danhMuc == Category.HE_MAT_TROI) {
            taiHanhTinh(callback);
            return;
        }
        // TODO: thay MockCelestialData bằng Firebase/API thật ở đây cho Sao, Thiên thể khác, Chòm sao.
        callback.onLoaded(MockCelestialData.theoDanhMuc(danhMuc));
    }

    /** Gộp cả 4 danh mục theo thứ tự trong enum Category. Dùng cho tìm kiếm và Yêu thích. */
    public static void taiTatCa(Callback callback) {
        taiHanhTinh(new Callback() {
            @Override
            public void onLoaded(List<CelestialObject> dsHanhTinh) {
                List<CelestialObject> tatCa = new ArrayList<>(dsHanhTinh);
                for (Category danhMuc : Category.values()) {
                    if (danhMuc != Category.HE_MAT_TROI) {
                        // TODO: thay MockCelestialData bằng Firebase/API thật ở đây.
                        tatCa.addAll(MockCelestialData.theoDanhMuc(danhMuc));
                    }
                }
                callback.onLoaded(tatCa);
            }

            @Override
            public void onError(Exception exception) {
                // taiHanhTinh luôn dự phòng bằng dữ liệu mẫu nên không đi vào đây.
                callback.onError(exception);
            }
        });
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

    // Hệ Mặt Trời: ưu tiên Firebase, dự phòng bằng hành tinh mẫu để app luôn có dữ liệu chạy thử.
    private static void taiHanhTinh(Callback callback) {
        PlanetRepository.taiDanhSachHanhTinh(new PlanetRepository.Callback() {
            @Override
            public void onLoaded(List<Planet> dsHanhTinh) {
                if (dsHanhTinh.isEmpty()) {
                    Log.w(TAG, "Firebase chưa có hành tinh, dùng dữ liệu mẫu");
                    callback.onLoaded(MockCelestialData.theoDanhMuc(Category.HE_MAT_TROI));
                    return;
                }
                List<CelestialObject> ketQua = new ArrayList<>();
                for (Planet planet : dsHanhTinh) {
                    ketQua.add(tuPlanet(planet));
                }
                callback.onLoaded(ketQua);
            }

            @Override
            public void onError(Exception exception) {
                Log.w(TAG, "Không đọc được Firebase, dùng dữ liệu mẫu", exception);
                callback.onLoaded(MockCelestialData.theoDanhMuc(Category.HE_MAT_TROI));
            }
        });
    }

    // Chuyển một bản ghi Planet (Firebase) thành CelestialObject, thông số giống trang chi tiết cũ.
    private static CelestialObject tuPlanet(Planet planet) {
        String id = taoId(planet.getVietnameseName());
        CelestialObject doiTuong = new CelestialObject(id, planet.getVietnameseName(), null,
                Category.HE_MAT_TROI, planet.getClassification(), planet.getDescription(), null, null);

        // Firebase chưa có tên tiếng Anh và tên ảnh: lấy từ hành tinh mẫu cùng id nếu có.
        for (CelestialObject mau : MockCelestialData.theoDanhMuc(Category.HE_MAT_TROI)) {
            if (mau.getId().equals(id)) {
                doiTuong.setTenKhac(mau.getTenKhac());
                doiTuong.setTenAnh(mau.getTenAnh());
            }
        }

        NumberFormat so = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        if (!TextUtils.isEmpty(planet.getColor())) {
            doiTuong.themThongSo("Màu sắc", planet.getColor());
        }
        doiTuong.themThongSo("Đường kính trung bình", so.format(planet.getMeanDiameterKm()) + " km")
                .themThongSo("Khoảng cách trung bình tới Mặt Trời",
                        so.format(planet.getAverageDistanceFromSunAU()) + " AU")
                .themThongSo("Chu kỳ quỹ đạo", planet.getOrbitalPeriod())
                .themThongSo("Chu kỳ tự quay", planet.getRotationPeriod())
                .themThongSo("Số vệ tinh đã biết", String.valueOf(planet.getKnownMoonCount()));
        List<String> veTinh = planet.getNotableMoons();
        if (veTinh != null && !veTinh.isEmpty()) {
            doiTuong.themThongSo("Vệ tinh tiêu biểu", TextUtils.join(", ", veTinh));
        }
        if (!TextUtils.isEmpty(planet.getMoonCountCheckedOn())) {
            doiTuong.themThongSo("Ngày cập nhật số vệ tinh", planet.getMoonCountCheckedOn());
        }
        return doiTuong;
    }

    /** "Sao Hỏa" → "sao_hoa": viết thường, bỏ dấu, thay khoảng trắng bằng "_". */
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
