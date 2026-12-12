package com.example.astrodict.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

// Lưu id các thiên thể yêu thích ngay trên máy (SharedPreferences).
// Chỉ lưu id (CelestialObject.getId()); khi cần hiển thị thì tải lại qua CelestialRepository rồi lọc theo id.
public class FavoriteStore {
    private static final String PREFS = "astrodict_prefs";
    private static final String KEY_FAVORITES = "favorite_ids"; // Khóa mới: danh sách tên hành tinh cũ ("favorites") bị bỏ qua.

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // Trả về bản sao: không được sửa trực tiếp Set mà SharedPreferences trả về.
    public static Set<String> getAll(Context context) {
        return new HashSet<>(prefs(context).getStringSet(KEY_FAVORITES, new HashSet<>()));
    }

    public static boolean isFavorite(Context context, String id) {
        return getAll(context).contains(id);
    }

    // Đang thích thì bỏ, chưa thích thì thêm. Trả về trạng thái mới.
    public static boolean toggle(Context context, String id) {
        Set<String> ds = getAll(context);
        boolean daThich;
        if (ds.contains(id)) {
            ds.remove(id);
            daThich = false;
        } else {
            ds.add(id);
            daThich = true;
        }
        prefs(context).edit().putStringSet(KEY_FAVORITES, ds).apply();
        return daThich;
    }

    public static int count(Context context) {
        return getAll(context).size();
    }
}
