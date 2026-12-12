package com.example.astrodict.data;

import com.example.astrodict.data.db.DatabaseProvider;
import com.example.astrodict.data.db.entity.FavoriteEntity;

import android.content.Context;

import java.util.LinkedHashSet;
import java.util.Set;

// Lưu id các thiên thể yêu thích trong bảng favorite (Room/SQLite) ngay trên máy.
// Chỉ lưu id (CelestialObject.getId()); khi cần hiển thị thì tải lại qua CelestialRepository rồi lọc theo id.
// Mọi hàm chạy trên luồng nền và trả kết quả qua callback trên main thread.
public final class FavoriteStore {

    private FavoriteStore() {
    }

    // Tập id đã thích, mới thích gần nhất đứng đầu.
    public static void getAll(Context context, KetQuaCallback<Set<String>> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> new LinkedHashSet<>(db.favoriteDao().layTatCaId()), callback);
    }

    public static void isFavorite(Context context, String id, KetQuaCallback<Boolean> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> db.favoriteDao().daThich(id), callback);
    }

    // Đang thích thì bỏ, chưa thích thì thêm. Callback nhận trạng thái mới.
    public static void toggle(Context context, String id, KetQuaCallback<Boolean> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> {
            if (db.favoriteDao().daThich(id)) {
                db.favoriteDao().xoa(id);
                return false;
            }
            db.favoriteDao().them(new FavoriteEntity(id, System.currentTimeMillis()));
            return true;
        }, callback);
    }

    public static void count(Context context, KetQuaCallback<Integer> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> db.favoriteDao().dem(), callback);
    }
}
