package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.data.FavoriteStore;
import com.example.astrodict.data.JournalStore;
import com.example.astrodict.data.TaiKhoan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Trang của tab "Tài khoản": hồ sơ, thống kê Yêu thích / Nhật ký và vài mục cài đặt.
// Đăng ký, đăng nhập đi qua TaiKhoan. Yêu thích và Nhật ký hiện vẫn lưu trên máy.
public class AccountFragment extends Fragment {

    private TextView tvSoYeuThich;
    private TextView tvSoNhatKy;
    private TextView tvTen;
    private TextView tvTrangThai;
    private TextView tvChuCai;
    private View khuChuaDangNhap;
    private View btnDangXuat;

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

        tvTen = view.findViewById(R.id.tvTenNguoiDung);
        tvTrangThai = view.findViewById(R.id.tvTrangThaiTaiKhoan);
        tvChuCai = view.findViewById(R.id.tvChuCaiAvatar);
        khuChuaDangNhap = view.findViewById(R.id.layoutChuaDangNhap);
        btnDangXuat = view.findViewById(R.id.btnDangXuat);

        view.findViewById(R.id.btnDangNhap).setOnClickListener(v ->
                LoginDialog.hienThi(requireContext(), this::capNhatTaiKhoan));
        view.findViewById(R.id.btnDangKy).setOnClickListener(v ->
                RegisterDialog.hienThi(requireContext(), this::capNhatTaiKhoan));
        btnDangXuat.setOnClickListener(v -> hoiDangXuat());

        view.findViewById(R.id.mucXoaNhatKy).setOnClickListener(v -> JournalStore.count(requireContext(), soLuong -> {
            if (!isAdded()) return;
            if (soLuong == null || soLuong == 0) {
                Toast.makeText(requireContext(), "Chưa có ghi chép nào", Toast.LENGTH_SHORT).show();
                return;
            }
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Xóa toàn bộ nhật ký?")
                    .setMessage("Các ghi chép đã lưu trên máy sẽ bị xóa và không khôi phục được.")
                    .setNegativeButton("Hủy", null)
                    .setPositiveButton("Xóa", (dialog, which) -> JournalStore.clear(requireContext(), ketQua -> {
                        if (isAdded()) {
                            capNhatThongKe();
                            Toast.makeText(requireContext(), "Đã xóa toàn bộ nhật ký", Toast.LENGTH_SHORT).show();
                        }
                    })).show();
        }));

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
        capNhatTaiKhoan();
    }

    // Chạy khi mở trang và sau khi đăng ký, đăng nhập xong.
    private void capNhatTaiKhoan() {
        hienThiTaiKhoan();
        TaiKhoan.buHoSoNeuThieu(this::hienThiTaiKhoan);
    }

    // Đổi giao diện theo việc Firebase đang có người đăng nhập hay không.
    private void hienThiTaiKhoan() {
        if (!isAdded() || getView() == null) {
            return;
        }
        FirebaseUser nguoiDung = FirebaseAuth.getInstance().getCurrentUser();
        if (nguoiDung == null) {
            khuChuaDangNhap.setVisibility(View.VISIBLE);
            btnDangXuat.setVisibility(View.GONE);
            tvTen.setText("Nhà thiên văn nhỏ");
            tvTrangThai.setText("Chưa đăng nhập · Dữ liệu lưu trên máy");
            tvChuCai.setText("A");
            return;
        }
        String email = nguoiDung.getEmail() == null ? "" : nguoiDung.getEmail();
        String ten = nguoiDung.getDisplayName();
        if (ten == null || ten.isEmpty()) {
            ten = email;
        }
        khuChuaDangNhap.setVisibility(View.GONE);
        btnDangXuat.setVisibility(View.VISIBLE);
        tvTen.setText(ten);
        tvTrangThai.setText("Đã đăng nhập: " + email);
        tvChuCai.setText(ten.isEmpty() ? "A" : ten.substring(0, 1).toUpperCase());
    }

    private void hoiDangXuat() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Đăng xuất?")
                .setMessage("Bạn có thể đăng nhập lại bất cứ lúc nào.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    hienThiTaiKhoan();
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
