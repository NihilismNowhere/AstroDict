package com.example.astrodict.data.db;

import com.example.astrodict.data.KetQuaCallback;
import com.example.astrodict.data.db.dao.ThienVanDao;
import com.example.astrodict.data.db.entity.FavoriteEntity;
import com.example.astrodict.data.db.entity.JournalEntryEntity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.room.Room;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cửa duy nhất để dùng database. Room không cho truy vấn trên main thread, nên mọi việc
 * đọc/ghi chạy lần lượt trên MỘT luồng nền, rồi kết quả được gửi về main thread qua callback.
 *
 * Trước công việc đầu tiên, lớp này:
 * 1. Nạp dữ liệu mẫu (SeedData) nếu database còn trống hoặc SeedData.PHIEN_BAN đã tăng.
 * 2. Chuyển Yêu thích / Nhật ký cũ lưu trong SharedPreferences sang database (chỉ một lần).
 * Vì chỉ có một luồng nền, màn hình đầu tiên không bao giờ đọc phải database đang trống.
 */
public final class DatabaseProvider {
    private static final String TAG = "DatabaseProvider";

    private static final String PREFS = "astrodict_prefs";
    private static final String KEY_PHIEN_BAN_DU_LIEU = "seed_version";
    // Các khóa của bản cũ (trước khi có Room).
    private static final String KEY_CU_YEU_THICH = "favorite_ids";
    private static final String KEY_CU_YEU_THICH_TEN_HANH_TINH = "favorites";
    private static final String KEY_CU_NHAT_KY = "journal";

    private static final ExecutorService LUONG_NEN = Executors.newSingleThreadExecutor();
    private static final Handler LUONG_CHINH = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    // Hai biến dưới chỉ được dùng trên LUONG_NEN nên không cần đồng bộ.
    private static AppDatabase database;
    private static boolean daChuanBi;

    private DatabaseProvider() {
    }

    /** Một công việc chạy trên luồng nền, được phép gọi DAO. */
    public interface CongViec<T> {
        T lam(AppDatabase db);
    }

    /** Gọi một lần lúc mở app (AstroDictApp); gọi thêm nhiều lần cũng không sao. */
    public static void khoiTao(Context context) {
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
    }

    /** Chạy congViec trên luồng nền; callback (có thể null) nhận kết quả trên main thread. */
    public static <T> void chay(CongViec<T> congViec, @Nullable KetQuaCallback<T> callback) {
        if (appContext == null) {
            throw new IllegalStateException("Chưa gọi DatabaseProvider.khoiTao(context)");
        }
        LUONG_NEN.execute(() -> {
            try {
                AppDatabase db = layDatabase();
                chuanBiDuLieu(db);
                T ketQua = congViec.lam(db);
                if (callback != null) {
                    LUONG_CHINH.post(() -> callback.onResult(ketQua));
                }
            } catch (Exception exception) {
                Log.e(TAG, "Lỗi khi làm việc với database", exception);
                if (callback != null) {
                    LUONG_CHINH.post(() -> callback.onError(exception));
                }
            }
        });
    }

    private static AppDatabase layDatabase() {
        if (database == null) {
            database = Room.databaseBuilder(appContext, AppDatabase.class, AppDatabase.TEN_FILE)
                    // Đang phát triển: đổi version thì xóa database cũ và tạo lại thay vì viết Migration.
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return database;
    }

    private static void chuanBiDuLieu(AppDatabase db) {
        if (daChuanBi) {
            return;
        }
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        ThienVanDao dao = db.thienVanDao();
        if (prefs.getInt(KEY_PHIEN_BAN_DU_LIEU, 0) != SeedData.PHIEN_BAN || dao.demThienTheHeMatTroi() == 0) {
            napDuLieuMau(db);
            prefs.edit().putInt(KEY_PHIEN_BAN_DU_LIEU, SeedData.PHIEN_BAN).commit();
        }
        chuyenDuLieuCu(db, prefs);
        daChuanBi = true;
    }

    // Xóa và nạp lại các bảng thiên văn. Không đụng tới favorite và journal_entry.
    private static void napDuLieuMau(AppDatabase db) {
        ThienVanDao dao = db.thienVanDao();
        db.runInTransaction(() -> {
            dao.xoaThienTheHeMatTroi();
            dao.xoaSao();
            dao.xoaThienTheSau();
            dao.xoaHeSao();
            dao.xoaChomSao();
            // Bảng cha trước, bảng con sau để khóa ngoại hợp lệ.
            dao.themChomSao(SeedData.chomSao());
            dao.themHeSao(SeedData.heSao());
            dao.themSao(SeedData.sao());
            dao.themThienTheSau(SeedData.thienTheSau());
            dao.themThienTheHeMatTroi(SeedData.thienTheHeMatTroi());
        });
        Log.i(TAG, "Đã nạp dữ liệu mẫu phiên bản " + SeedData.PHIEN_BAN);
    }

    // Bản cũ lưu Yêu thích (tập id) và Nhật ký (chuỗi JSON) trong SharedPreferences.
    private static void chuyenDuLieuCu(AppDatabase db, SharedPreferences prefs) {
        if (!prefs.contains(KEY_CU_YEU_THICH) && !prefs.contains(KEY_CU_NHAT_KY)
                && !prefs.contains(KEY_CU_YEU_THICH_TEN_HANH_TINH)) {
            return;
        }
        Set<String> idYeuThich = prefs.getStringSet(KEY_CU_YEU_THICH, null);
        List<JournalEntryEntity> nhatKy = docNhatKyCu(prefs.getString(KEY_CU_NHAT_KY, null));
        long bayGio = System.currentTimeMillis();
        db.runInTransaction(() -> {
            if (idYeuThich != null) {
                for (String id : idYeuThich) {
                    db.favoriteDao().them(new FavoriteEntity(id, bayGio));
                }
            }
            if (!nhatKy.isEmpty()) {
                db.journalDao().themNhieu(nhatKy);
            }
        });
        prefs.edit()
                .remove(KEY_CU_YEU_THICH)
                .remove(KEY_CU_YEU_THICH_TEN_HANH_TINH) // Danh sách tên hành tinh rất cũ: bỏ.
                .remove(KEY_CU_NHAT_KY)
                .commit();
        Log.i(TAG, "Đã chuyển dữ liệu cũ: " + (idYeuThich == null ? 0 : idYeuThich.size())
                + " yêu thích, " + nhatKy.size() + " ghi chép");
    }

    private static List<JournalEntryEntity> docNhatKyCu(@Nullable String json) {
        List<JournalEntryEntity> ds = new ArrayList<>();
        if (json == null) {
            return ds;
        }
        try {
            JSONArray mang = new JSONArray(json);
            for (int i = 0; i < mang.length(); i++) {
                JSONObject o = mang.getJSONObject(i);
                JournalEntryEntity ghiChep = new JournalEntryEntity();
                ghiChep.tieuDe = o.optString("tieuDe");
                ghiChep.noiDung = o.optString("noiDung");
                ghiChep.thoiGian = o.optLong("thoiGian");
                ds.add(ghiChep);
            }
        } catch (JSONException e) {
            Log.w(TAG, "Nhật ký cũ bị lỗi, bỏ qua", e);
        }
        return ds;
    }
}
