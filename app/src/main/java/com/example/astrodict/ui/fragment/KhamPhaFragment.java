package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.data.khampha.ThienTheTrongAnh;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.ui.CelestialDetailActivity;
import com.example.astrodict.ui.khampha.KhamPhaViewModel;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

// Trang của tab "Khám phá": người dùng chọn ảnh bầu trời, app gửi lên astrometry.net
// và hiện danh sách thiên thể có trong ảnh. Toàn bộ xử lý nằm trong KhamPhaViewModel.
public class KhamPhaFragment extends Fragment {

    private KhamPhaViewModel viewModel;

    private ImageView imgAnhChon;
    private View layoutChuaCoAnh;
    private MaterialButton btnChonAnh;
    private MaterialButton btnNhanDien;
    private LinearProgressIndicator thanhTienTrinh;
    private TextView tvTrangThai;
    private LinearLayout layoutKetQua;
    private TextView tvMeo;

    // Bộ chọn ảnh của hệ thống (Photo Picker): không cần xin quyền đọc bộ nhớ.
    private final ActivityResultLauncher<PickVisualMediaRequest> chonAnh =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    viewModel.chonAnh(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_kham_pha, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Lấy theo Activity để tiến trình không mất khi chuyển tab.
        viewModel = new ViewModelProvider(requireActivity()).get(KhamPhaViewModel.class);

        imgAnhChon = view.findViewById(R.id.imgAnhChon);
        layoutChuaCoAnh = view.findViewById(R.id.layoutChuaCoAnh);
        btnChonAnh = view.findViewById(R.id.btnChonAnh);
        btnNhanDien = view.findViewById(R.id.btnNhanDien);
        thanhTienTrinh = view.findViewById(R.id.thanhTienTrinh);
        tvTrangThai = view.findViewById(R.id.tvTrangThai);
        layoutKetQua = view.findViewById(R.id.layoutKetQua);
        tvMeo = view.findViewById(R.id.tvMeo);

        btnChonAnh.setOnClickListener(v -> chonAnh.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));

        viewModel.getAnhXemTruoc().observe(getViewLifecycleOwner(), this::hienAnh);
        viewModel.getTrangThai().observe(getViewLifecycleOwner(), this::hienTrangThai);
    }

    private void hienAnh(@Nullable Bitmap anh) {
        imgAnhChon.setImageBitmap(anh);
        imgAnhChon.setVisibility(anh == null ? View.GONE : View.VISIBLE);
        layoutChuaCoAnh.setVisibility(anh == null ? View.VISIBLE : View.GONE);
    }

    private void hienTrangThai(KhamPhaViewModel.TrangThai trangThai) {
        boolean dangChay = trangThai.dangChay();
        boolean coAnh = viewModel.getAnhXemTruoc().getValue() != null;

        tvTrangThai.setText(trangThai.thongDiep);
        tvTrangThai.setTextColor(requireContext().getColor(
                trangThai.buoc == KhamPhaViewModel.Buoc.THAT_BAI ? R.color.star_gold : R.color.text_primary));
        thanhTienTrinh.setVisibility(dangChay ? View.VISIBLE : View.GONE);
        btnChonAnh.setEnabled(!dangChay);

        // Nút bên phải: "Nhận diện" khi rảnh, "Hủy" khi đang gửi/chờ máy chủ.
        boolean coTheHuy = dangChay && trangThai.buoc != KhamPhaViewModel.Buoc.DANG_DOC_ANH;
        if (coTheHuy) {
            btnNhanDien.setText("Hủy");
            btnNhanDien.setEnabled(true);
            btnNhanDien.setOnClickListener(v -> viewModel.huy());
        } else {
            btnNhanDien.setText(trangThai.buoc == KhamPhaViewModel.Buoc.THANH_CONG ? "Nhận diện lại" : "Nhận diện");
            btnNhanDien.setEnabled(coAnh && !dangChay);
            btnNhanDien.setOnClickListener(v -> viewModel.nhanDien());
        }

        layoutKetQua.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (ThienTheTrongAnh thienThe : trangThai.ketQua) {
            layoutKetQua.addView(taoDong(inflater, thienThe));
        }
        tvMeo.setVisibility(trangThai.buoc == KhamPhaViewModel.Buoc.THANH_CONG ? View.GONE : View.VISIBLE);
    }

    private View taoDong(LayoutInflater inflater, ThienTheTrongAnh thienThe) {
        View dong = inflater.inflate(R.layout.item_thien_the_trong_anh, layoutKetQua, false);
        ((TextView) dong.findViewById(R.id.tvTenTrongAnh)).setText(thienThe.getTenHienThi());
        ((TextView) dong.findViewById(R.id.tvLoaiTrongAnh)).setText(thienThe.getLoaiTiengViet());

        CelestialObject trongTuDien = thienThe.getTrongTuDien();
        if (trongTuDien != null) {
            TextView tvTrongTuDien = dong.findViewById(R.id.tvTrongTuDien);
            tvTrongTuDien.setText("Xem trong từ điển: " + trongTuDien.getTen() + " ›");
            tvTrongTuDien.setVisibility(View.VISIBLE);
            dong.setOnClickListener(v ->
                    startActivity(CelestialDetailActivity.createIntent(requireContext(), trongTuDien)));
        }
        return dong;
    }
}
