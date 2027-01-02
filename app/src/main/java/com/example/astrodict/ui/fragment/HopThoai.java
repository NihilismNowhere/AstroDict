package com.example.astrodict.ui.fragment;

import android.app.Activity;
import android.content.Context;

import androidx.appcompat.app.AlertDialog;

// Hai việc mà cả ba form (đăng ký, đăng nhập, quên mật khẩu) đều cần khi chờ Firebase.
final class HopThoai {

    private HopThoai() {
    }

    // Khóa form trong lúc chờ, để không gửi hai lần và không đóng form giữa chừng.
    static void khoa(AlertDialog dialog, boolean dangCho) {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(!dangCho);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!dangCho);
        dialog.setCancelable(!dangCho);
    }

    // Firebase trả lời sau vài giây, lúc đó màn hình có thể đã bị hủy.
    static boolean conHien(AlertDialog dialog, Context context) {
        boolean daHuy = context instanceof Activity && ((Activity) context).isDestroyed();
        return !daHuy && dialog.isShowing();
    }
}
