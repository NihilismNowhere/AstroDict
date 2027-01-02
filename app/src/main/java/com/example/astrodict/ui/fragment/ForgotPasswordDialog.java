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

public class ForgotPasswordDialog {

    public static void hienThi(Context context) {

        // Lấy giao diện quên mật khẩu từ file XML
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_forgot_password, null);

        // Ánh xạ ô nhập email
        TextInputEditText etEmail =
                dialogView.findViewById(R.id.etResetEmail);

        // Tạo hộp thoại quên mật khẩu
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle("Quên mật khẩu")
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Gửi email", null)
                .create();

        dialog.show();

        // Xử lý khi nhấn nút Gửi email
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String email = etEmail.getText() != null
                            ? etEmail.getText().toString().trim()
                            : "";

                    // Kiểm tra email bỏ trống
                    if (email.isEmpty()) {
                        etEmail.setError("Vui lòng nhập email");
                        etEmail.requestFocus();
                        return;
                    }

                    // Kiểm tra định dạng email
                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        etEmail.setError("Email không hợp lệ");
                        etEmail.requestFocus();
                        return;
                    }

                    // Nhờ Firebase gửi thư đặt lại mật khẩu
                    HopThoai.khoa(dialog, true);
                    TaiKhoan.guiEmailDatLai(email, (thanhCong, thongBao) -> {
                        if (!HopThoai.conHien(dialog, context)) {
                            return;
                        }
                        HopThoai.khoa(dialog, false);
                        Toast.makeText(context, thongBao, Toast.LENGTH_LONG).show();
                        if (thanhCong) {
                            dialog.dismiss();
                        }
                    });
                });
    }
}