package com.example.astrodict;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

// Lưu tên các hành tinh yêu thích ngay trên máy (SharedPreferences).
// Chỉ lưu tên; khi cần hiển thị thì tải lại dữ liệu từ Firebase rồi lọc theo tên.
public class FavoriteStore {
    private static final String PREFS = "astrodict_prefs";
    private static final String KEY_FAVORITES = "favorites";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // Trả về bản sao: không được sửa trực tiếp Set mà SharedPreferences trả về.
    public static Set<String> getAll(Context context) {
        return new HashSet<>(prefs(context).getStringSet(KEY_FAVORITES, new HashSet<>()));
    }

    public static boolean isFavorite(Context context, String tenHanhTinh) {
        return getAll(context).contains(tenHanhTinh);
    }

    // Đang thích thì bỏ, chưa thích thì thêm. Trả về trạng thái mới.
    public static boolean toggle(Context context, String tenHanhTinh) {
        Set<String> ds = getAll(context);
        boolean daThich;
        if (ds.contains(tenHanhTinh)) {
            ds.remove(tenHanhTinh);
            daThich = false;
        } else {
            ds.add(tenHanhTinh);
            daThich = true;
        }
        prefs(context).edit().putStringSet(KEY_FAVORITES, ds).apply();
        return daThich;
    }

    public static int count(Context context) {
        return getAll(context).size();
    }
}
