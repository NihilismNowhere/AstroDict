package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.data.FavoriteStore;
import com.example.astrodict.data.JournalStore;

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

// Trang của tab "Tài khoản": hồ sơ, thống kê Yêu thích / Nhật ký và vài mục cài đặt.
// Đăng nhập hiện mới là giao diện; khi làm thật có thể dùng Firebase Authentication.
public class AccountFragment extends Fragment {

    private TextView tvSoYeuThich;
    private TextView tvSoNhatKy;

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

        view.findViewById(R.id.btnDangNhap).setOnClickListener(v ->
                baoDangPhatTrien("Đăng nhập"));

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

    private void baoDangPhatTrien(String tenMuc) {
        Toast.makeText(requireContext(), tenMuc + " đang được phát triển", Toast.LENGTH_SHORT).show();
    }
}
