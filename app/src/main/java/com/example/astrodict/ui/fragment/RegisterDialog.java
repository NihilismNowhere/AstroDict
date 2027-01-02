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

public class RegisterDialog {

    // khiXong chạy sau khi đăng ký thành công, để trang Tài khoản cập nhật.
    public static void hienThi(Context context, Runnable khiXong) {

        // Lấy giao diện đăng ký từ file XML
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_register, null);

        // Ánh xạ các ô nhập dữ liệu
        TextInputEditText etName =
                dialogView.findViewById(R.id.etRegisterName);

        TextInputEditText etEmail =
                dialogView.findViewById(R.id.etRegisterEmail);

        TextInputEditText etPassword =
                dialogView.findViewById(R.id.etRegisterPassword);

        TextInputEditText etConfirmPassword =
                dialogView.findViewById(R.id.etConfirmPassword);

        // Tạo hộp thoại đăng ký
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle("Đăng ký")
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng ký", null)
                .create();

        dialog.show();

        // Xử lý khi người dùng nhấn nút Đăng ký
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String ten = layDuLieu(etName).trim();
                    String email = layDuLieu(etEmail).trim();
                    String matKhau = layDuLieu(etPassword);
                    String nhapLaiMatKhau = layDuLieu(etConfirmPassword);

                    // Kiểm tra họ và tên
                    if (ten.isEmpty()) {
                        etName.setError("Vui lòng nhập họ và tên");
                        etName.requestFocus();
                        return;
                    }

                    // Kiểm tra email
                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        etEmail.setError("Email không hợp lệ");
                        etEmail.requestFocus();
                        return;
                    }

                    // Kiểm tra độ dài mật khẩu
                    if (matKhau.length() < 6) {
                        etPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
                        etPassword.requestFocus();
                        return;
                    }

                    // Kiểm tra xác nhận mật khẩu
                    if (!matKhau.equals(nhapLaiMatKhau)) {
                        etConfirmPassword.setError("Mật khẩu không khớp");
                        etConfirmPassword.requestFocus();
                        return;
                    }

                    // Gửi lên Firebase
                    HopThoai.khoa(dialog, true);
                    TaiKhoan.dangKy(ten, email, matKhau, (thanhCong, thongBao) -> {
                        if (!HopThoai.conHien(dialog, context)) {
                            return;
                        }
                        HopThoai.khoa(dialog, false);
                        Toast.makeText(context, thongBao, Toast.LENGTH_LONG).show();
                        if (thanhCong) {
                            dialog.dismiss();
                            khiXong.run();
                        }
                    });
                });
    }

    // Hàm lấy dữ liệu từ ô nhập
    private static String layDuLieu(TextInputEditText editText) {
        return editText.getText() != null
                ? editText.getText().toString()
                : "";
    }
}