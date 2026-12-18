package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.adapter.CelestialAdapter;
import com.example.astrodict.data.CelestialRepository;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.ui.CelestialDetailActivity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

// Danh sách thiên thể của MỘT danh mục (Hệ Mặt Trời, Sao và hệ sao, Thiên thể khác, Chòm sao).
// Mở từ CategoryFragment bằng CategoryListFragment.newInstance(Category.X).
public class CategoryListFragment extends Fragment {
    private static final String ARG_DANH_MUC = "danhMuc";

    private final ArrayList<CelestialObject> dsDoiTuong = new ArrayList<>();
    private CelestialAdapter adapter;

    public static CategoryListFragment newInstance(Category danhMuc) {
        CategoryListFragment fragment = new CategoryListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_DANH_MUC, danhMuc.name()); // Lưu tên enum, đọc lại bằng Category.valueOf.
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Category danhMuc = docDanhMuc();

        // Nút quay lại góc trên bên trái: làm giống nút Back của điện thoại (trở về Danh mục).
        view.findViewById(R.id.btnQuayLaiDanhMuc).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        TextView tvTieuDe = view.findViewById(R.id.tvTieuDeDanhMuc);
        tvTieuDe.setText(danhMuc.getTenHienThi());

        ListView lvDoiTuong = view.findViewById(R.id.lvDoiTuong);
        adapter = new CelestialAdapter(requireContext(), dsDoiTuong, false);
        lvDoiTuong.setAdapter(adapter);
        lvDoiTuong.setOnItemClickListener((parent, v, position, id) -> {
            CelestialObject doiTuong = adapter.getItem(position);
            if (doiTuong != null) {
                startActivity(CelestialDetailActivity.createIntent(requireContext(), doiTuong));
            }
        });

        CelestialRepository.taiTheoDanhMuc(danhMuc, new CelestialRepository.Callback() {
            @Override
            public void onLoaded(List<CelestialObject> ketQua) {
                // Người dùng có thể đã rời màn hình trước khi dữ liệu về.
                if (!isAdded() || getView() == null) {
                    return;
                }
                dsDoiTuong.clear();
                dsDoiTuong.addAll(ketQua);
                adapter.notifyDataSetChanged();
                if (dsDoiTuong.isEmpty()) {
                    Toast.makeText(requireContext(), "Chưa có dữ liệu cho mục này", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(Exception exception) {
                if (!isAdded()) {
                    return;
                }
                Toast.makeText(requireContext(), "Không tải được dữ liệu", Toast.LENGTH_LONG).show();
            }
        });
    }

    private Category docDanhMuc() {
        Bundle args = getArguments();
        if (args != null && args.getString(ARG_DANH_MUC) != null) {
            return Category.valueOf(args.getString(ARG_DANH_MUC));
        }
        return Category.HE_MAT_TROI;
    }
}
