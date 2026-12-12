package com.example.astrodict.data;

import com.example.astrodict.model.Planet;

import android.text.TextUtils;
import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseException;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Đọc danh sách hành tinh từ Firebase. Dùng chung cho màn "Hệ Mặt Trời" và thanh tìm kiếm.
public class PlanetRepository {
    private static final String TAG = "PlanetFirebase";
    private static final String DATABASE_URL =
            "https://oursolarsystem-6349a-default-rtdb.asia-southeast1.firebasedatabase.app/";

    public interface Callback {
        // Đọc thành công: danh sách đã sắp xếp theo khoảng cách tới Mặt Trời.
        void onLoaded(List<Planet> dsHanhTinh);

        // Đọc thất bại (mất mạng, sai quyền đọc database...).
        void onError(Exception exception);
    }

    public static void taiDanhSachHanhTinh(Callback callback) {
        // Các bản ghi Mercury, Earth, Mars... nằm ngay dưới gốc database.
        FirebaseDatabase.getInstance(DATABASE_URL).getReference().get().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.e(TAG, "Lỗi đọc danh sách hành tinh", task.getException());
                callback.onError(task.getException());
                return;
            }

            List<Planet> dsHanhTinh = new ArrayList<>();
            for (DataSnapshot banGhi : task.getResult().getChildren()) {
                try {
                    Planet planet = banGhi.getValue(Planet.class);
                    if (planet != null && !TextUtils.isEmpty(planet.getVietnameseName())) {
                        dsHanhTinh.add(planet);
                    }
                } catch (DatabaseException exception) {
                    Log.w(TAG, "Bản ghi không khớp với Planet: " + banGhi.getKey(), exception);
                }
            }

            Collections.sort(dsHanhTinh, (a, b) -> Double.compare(
                    a.getAverageDistanceFromSunAU(), b.getAverageDistanceFromSunAU()));
            callback.onLoaded(dsHanhTinh);
        });
    }
}
