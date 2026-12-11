package com.example.astrodict;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// Trang của tab "Yêu thích": các hành tinh người dùng đã lưu ở trang chi tiết.
public class FavoriteFragment extends Fragment {

    private final ArrayList<Planet> dsYeuThich = new ArrayList<>();
    private PlanetAdapter adapter;
    private ListView lvYeuThich;
    private View layoutTrong;
    private TextView tvSoYeuThich;
    private TextView tvTieuDeTrong;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorite, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        lvYeuThich = view.findViewById(R.id.lvYeuThich);
        layoutTrong = view.findViewById(R.id.layoutTrongYeuThich);
        tvSoYeuThich = view.findViewById(R.id.tvSoYeuThich);
        tvTieuDeTrong = view.findViewById(R.id.tvTieuDeTrong);

        adapter = new PlanetAdapter(requireContext(), R.layout.item_planet, dsYeuThich);
        lvYeuThich.setAdapter(adapter);
        lvYeuThich.setOnItemClickListener((parent, v, position, id) -> {
            Planet planet = adapter.getItem(position);
            if (planet != null) {
                startActivity(PlanetDetailActivity.createIntent(requireContext(), planet));
            }
        });
    }

    // Gọi mỗi lần trang hiện lại (kể cả khi vừa bỏ thích ở trang chi tiết rồi quay về).
    @Override
    public void onResume() {
        super.onResume();
        taiDanhSach();
    }

    private void taiDanhSach() {
        Set<String> tenYeuThich = FavoriteStore.getAll(requireContext());
        if (tenYeuThich.isEmpty()) {
            dsYeuThich.clear();
            adapter.notifyDataSetChanged();
            hienThi(false);
            return;
        }

        tvSoYeuThich.setText("Đang tải...");
        PlanetRepository.taiDanhSachHanhTinh(new PlanetRepository.Callback() {
            @Override
            public void onLoaded(List<Planet> tatCa) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                dsYeuThich.clear();
                for (Planet planet : tatCa) {
                    if (tenYeuThich.contains(planet.getVietnameseName())) {
                        dsYeuThich.add(planet);
                    }
                }
                adapter.notifyDataSetChanged();
                hienThi(!dsYeuThich.isEmpty());
            }

            @Override
            public void onError(Exception exception) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                tvTieuDeTrong.setText("Không tải được dữ liệu, kiểm tra kết nối mạng");
                hienThi(false);
            }
        });
    }

    private void hienThi(boolean coDuLieu) {
        lvYeuThich.setVisibility(coDuLieu ? View.VISIBLE : View.GONE);
        layoutTrong.setVisibility(coDuLieu ? View.GONE : View.VISIBLE);
        tvSoYeuThich.setText(coDuLieu
                ? dsYeuThich.size() + " thiên thể đã lưu"
                : "Những thiên thể bạn đã lưu");
    }
}
