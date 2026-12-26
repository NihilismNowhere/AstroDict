package com.example.astrodict.data;

import android.content.Context;
import android.content.SharedPreferences;

// Quản lý phiên đăng nhập tài khoản Gmail của người dùng.
// Dữ liệu thiên thể yêu thích và nhật ký được lưu độc lập trong cơ sở dữ liệu local (Room),
// do đó khi thoát ứng dụng hoặc đăng xuất, dữ liệu hoàn toàn không bị mất.
public final class UserSession {

    private static final String PREF_NAME = "astrodict_user_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAME = "name";

    private UserSession() {
    }

    public static boolean isLoggedIn(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public static String getEmail(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_EMAIL, "");
    }

    public static String getName(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(KEY_NAME, "Nhà thiên văn nhỏ");
    }

    public static void saveLogin(Context context, String email, String name) {
        if (name == null || name.trim().isEmpty()) {
            name = email.contains("@") ? email.substring(0, email.indexOf('@')) : "Nhà thiên văn";
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_EMAIL, email.trim())
                .putString(KEY_NAME, name.trim())
                .apply();
    }

    public static void logout(Context context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .putString(KEY_EMAIL, "")
                .putString(KEY_NAME, "Nhà thiên văn nhỏ")
                .apply();
    }
}
