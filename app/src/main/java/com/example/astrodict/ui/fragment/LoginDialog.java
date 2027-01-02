package com.example.astrodict.ui.fragment;

import android.content.Context;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.astrodict.R;
import com.example.astrodict.data.TaiKhoan;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginDialog {

    // khiXong chạy sau khi đăng nhập thành công, để trang Tài khoản cập nhật.
    public static void hienThi(Context context, Runnable khiXong) {

        // Lấy giao diện đăng nhập từ file XML
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_login, null);

        TextInputLayout oEmail = dialogView.findViewById(R.id.tilLoginEmail);
        TextInputLayout oMatKhau = dialogView.findViewById(R.id.tilLoginPassword);
        TextInputEditText etEmail = dialogView.findViewById(R.id.etLoginEmail);
        TextInputEditText etPassword = dialogView.findViewById(R.id.etLoginPassword);

        // Tạo hộp thoại đăng nhập
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle("Đăng nhập")
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng nhập", null)
                .create();

        dialog.show();

        dialogView.findViewById(R.id.tvQuenMatKhau)
                .setOnClickListener(v -> ForgotPasswordDialog.hienThi(context));

        // Xử lý khi người dùng nhấn nút Đăng nhập
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String email = String.valueOf(etEmail.getText()).trim();
                    String matKhau = String.valueOf(etPassword.getText());
                    oEmail.setError(null);
                    oMatKhau.setError(null);

                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        oEmail.setError("Email không hợp lệ");
                        return;
                    }

                    if (matKhau.isEmpty()) {
                        oMatKhau.setError("Vui lòng nhập mật khẩu");
                        return;
                    }

                    HopThoai.khoa(dialog, true);
                    TaiKhoan.dangNhap(email, matKhau, (thanhCong, thongBao) -> {
                        if (!HopThoai.conHien(dialog, context)) {
                            return;
                        }
                        HopThoai.khoa(dialog, false);
                        if (!thanhCong) {
                            oMatKhau.setError(thongBao);
                            return;
                        }
                        dialog.dismiss();
                        Toast.makeText(context, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                        khiXong.run();
                    });
                });
    }
}
