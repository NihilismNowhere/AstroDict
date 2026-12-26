package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.data.FavoriteStore;
import com.example.astrodict.data.JournalStore;
import com.example.astrodict.data.UserSession;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

// Trang của tab "Tài khoản": hồ sơ, thống kê Yêu thích / Nhật ký, Đăng nhập, Đăng ký, Đăng xuất và cài đặt.
public class AccountFragment extends Fragment {

    private TextView tvSoYeuThich;
    private TextView tvSoNhatKy;
    private TextView tvTenNguoiDung;
    private TextView tvTrangThaiTaiKhoan;
    private TextView tvChuCaiAvatar;
    private LinearLayout layoutChuaDangNhap;
    private MaterialButton btnDangNhap;
    private MaterialButton btnDangKy;
    private MaterialButton btnDangXuat;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvSoYeuThich = view.findViewById(R.id.tvSoYeuThichTK);
        tvSoNhatKy = view.findViewById(R.id.tvSoNhatKyTK);
        tvTenNguoiDung = view.findViewById(R.id.tvTenNguoiDung);
        tvTrangThaiTaiKhoan = view.findViewById(R.id.tvTrangThaiTaiKhoan);
        tvChuCaiAvatar = view.findViewById(R.id.tvChuCaiAvatar);
        layoutChuaDangNhap = view.findViewById(R.id.layoutChuaDangNhap);
        btnDangNhap = view.findViewById(R.id.btnDangNhap);
        btnDangKy = view.findViewById(R.id.btnDangKy);
        btnDangXuat = view.findViewById(R.id.btnDangXuat);

        btnDangNhap.setOnClickListener(v -> hienThiDialogDangNhapDangKy(false));
        btnDangKy.setOnClickListener(v -> hienThiDialogDangNhapDangKy(true));
        btnDangXuat.setOnClickListener(v -> xuLyDangXuat());

        view.findViewById(R.id.mucXoaNhatKy).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Xóa toàn bộ nhật ký?")
                        .setMessage("Các ghi chép đã lưu trên máy sẽ bị xóa và không khôi phục được.")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Xóa", (dialog, which) ->
                                JournalStore.clear(requireContext(), ketQua -> capNhatThongKe()))
                        .show());

        view.findViewById(R.id.mucGioiThieu).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("AstroDict")
                        .setMessage("Từ điển thiên văn nhỏ: tra cứu hành tinh, lưu thiên thể yêu thích "
                                + "và ghi nhật ký quan sát bầu trời.\n\nPhiên bản 1.0")
                        .setPositiveButton("Đóng", null)
                        .show());
    }

    @Override
    public void onResume() {
        super.onResume();
        capNhatThongKe();
        hienThiThongTinTaiKhoan();
    }

    private void hienThiThongTinTaiKhoan() {
        if (!isAdded() || getView() == null) {
            return;
        }
        boolean daDangNhap = UserSession.isLoggedIn(requireContext());
        if (daDangNhap) {
            String email = UserSession.getEmail(requireContext());
            String ten = UserSession.getName(requireContext());
            tvTenNguoiDung.setText(ten);
            tvTrangThaiTaiKhoan.setText(getString(R.string.logged_in_status, email));
            layoutChuaDangNhap.setVisibility(View.GONE);
            btnDangXuat.setVisibility(View.VISIBLE);
            if (!ten.isEmpty()) {
                tvChuCaiAvatar.setText(ten.substring(0, 1).toUpperCase());
            } else if (!email.isEmpty()) {
                tvChuCaiAvatar.setText(email.substring(0, 1).toUpperCase());
            }
        } else {
            tvTenNguoiDung.setText("Nhà thiên văn nhỏ");
            tvTrangThaiTaiKhoan.setText(R.string.not_logged_in_status);
            layoutChuaDangNhap.setVisibility(View.VISIBLE);
            btnDangXuat.setVisibility(View.GONE);
            tvChuCaiAvatar.setText("A");
        }
    }

    private void xuLyDangXuat() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tài khoản Gmail")
                .setMessage("Email: " + UserSession.getEmail(requireContext()) + "\n\nBạn có muốn đăng xuất không? Dữ liệu yêu thích và nhật ký của bạn sẽ được giữ lại an toàn trên thiết bị và không bị mất.")
                .setNegativeButton("Đóng", null)
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    UserSession.logout(requireContext());
                    hienThiThongTinTaiKhoan();
                    Toast.makeText(requireContext(), "Đã đăng xuất. Dữ liệu được bảo toàn.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void hienThiDialogDangNhapDangKy(boolean isRegister) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_login, null);
        TextInputEditText etEmail = dialogView.findViewById(R.id.etEmail);
        TextInputEditText etName = dialogView.findViewById(R.id.etName);

        String title = isRegister ? "Đăng ký tài khoản Gmail mới" : "Đăng nhập bằng Gmail";
        String positiveButtonText = isRegister ? "Đăng ký" : "Đăng nhập";
        String successMessage = isRegister 
                ? "Đăng ký thành công! Các mục yêu thích và nhật ký trước đó đã được lưu vào tài khoản." 
                : "Đăng nhập thành công! Dữ liệu của bạn đã được liên kết với tài khoản.";

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton(positiveButtonText, (dialog, which) -> {
                    String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
                    String name = etName.getText() != null ? etName.getText().toString().trim() : "";

                    if (!email.contains("@")) {
                        Toast.makeText(requireContext(), "Vui lòng nhập địa chỉ Gmail hợp lệ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    UserSession.saveLogin(requireContext(), email, name);
                    hienThiThongTinTaiKhoan();
                    Toast.makeText(requireContext(), successMessage, Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void capNhatThongKe() {
        if (!isAdded() || getView() == null) {
            return;
        }
        FavoriteStore.count(requireContext(), soLuong -> {
            if (isAdded() && getView() != null) {
                tvSoYeuThich.setText(String.valueOf(soLuong));
            }
        });
        JournalStore.count(requireContext(), soLuong -> {
            if (isAdded() && getView() != null) {
                tvSoNhatKy.setText(String.valueOf(soLuong));
            }
        });
    }
}
