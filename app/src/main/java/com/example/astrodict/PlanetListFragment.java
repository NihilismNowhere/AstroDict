package com.example.astrodict;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

// Màn "Hệ Mặt Trời" (danh sách hành tinh), chuyển từ MainActivity của PlanetForProject.
// Được mở từ CategoryFragment khi bấm mục "Hệ Mặt Trời".
public class PlanetListFragment extends Fragment {

    private final ArrayList<Planet> dsHanhTinh = new ArrayList<>();
    private PlanetAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_planet_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Nút quay lại góc trên bên trái: làm giống nút Back của điện thoại (trở về Danh mục).
        view.findViewById(R.id.btnQuayLaiDanhMuc).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        ListView lvHanhTinh = view.findViewById(R.id.lvHanhTinh);
        adapter = new PlanetAdapter(requireContext(), R.layout.item_planet, dsHanhTinh);
        lvHanhTinh.setAdapter(adapter);

        lvHanhTinh.setOnItemClickListener((parent, v, position, id) -> {
            Planet planet = adapter.getItem(position);
            if (planet != null) {
                startActivity(PlanetDetailActivity.createIntent(requireContext(), planet));
            }
        });

        PlanetRepository.taiDanhSachHanhTinh(new PlanetRepository.Callback() {
            @Override
            public void onLoaded(List<Planet> ketQua) {
                // Người dùng có thể đã rời màn hình trước khi dữ liệu về.
                if (!isAdded() || getView() == null) {
                    return;
                }
                dsHanhTinh.clear();
                dsHanhTinh.addAll(ketQua);
                adapter.notifyDataSetChanged();
                if (dsHanhTinh.isEmpty()) {
                    Toast.makeText(requireContext(), "Chưa tìm thấy dữ liệu hành tinh", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(Exception exception) {
                if (!isAdded()) {
                    return;
                }
                Toast.makeText(requireContext(), "Không tải được danh sách hành tinh", Toast.LENGTH_LONG).show();
            }
        });
    }
}
