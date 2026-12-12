package com.example.astrodict.data;

import com.example.astrodict.model.JournalEntry;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

// Lưu nhật ký trên máy dưới dạng một chuỗi JSON trong SharedPreferences.
// Đủ dùng cho bản cơ bản; khi có đăng nhập có thể chuyển sang Firebase.
public class JournalStore {
    private static final String TAG = "JournalStore";
    private static final String PREFS = "astrodict_prefs";
    private static final String KEY_JOURNAL = "journal";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // Danh sách ghi chép, mới nhất ở đầu.
    public static List<JournalEntry> getAll(Context context) {
        List<JournalEntry> ds = new ArrayList<>();
        try {
            JSONArray mang = new JSONArray(prefs(context).getString(KEY_JOURNAL, "[]"));
            for (int i = mang.length() - 1; i >= 0; i--) {
                JSONObject o = mang.getJSONObject(i);
                ds.add(new JournalEntry(o.optString("tieuDe"), o.optString("noiDung"),
                        o.optLong("thoiGian")));
            }
        } catch (JSONException e) {
            Log.w(TAG, "Dữ liệu nhật ký bị lỗi, bỏ qua", e);
        }
        return ds;
    }

    public static void add(Context context, String tieuDe, String noiDung) {
        try {
            JSONArray mang = new JSONArray(prefs(context).getString(KEY_JOURNAL, "[]"));
            JSONObject o = new JSONObject();
            o.put("tieuDe", tieuDe);
            o.put("noiDung", noiDung);
            o.put("thoiGian", System.currentTimeMillis());
            mang.put(o);
            prefs(context).edit().putString(KEY_JOURNAL, mang.toString()).apply();
        } catch (JSONException e) {
            Log.e(TAG, "Không lưu được ghi chép", e);
        }
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY_JOURNAL).apply();
    }

    public static int count(Context context) {
        return getAll(context).size();
    }
}
