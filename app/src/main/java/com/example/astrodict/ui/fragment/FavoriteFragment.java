package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.adapter.CelestialAdapter;
import com.example.astrodict.data.CelestialRepository;
import com.example.astrodict.data.FavoriteStore;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.ui.CelestialDetailActivity;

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

// Trang của tab "Yêu thích": các thiên thể (cả 4 danh mục) người dùng đã lưu ở trang chi tiết.
public class FavoriteFragment extends Fragment {

    private final ArrayList<CelestialObject> dsYeuThich = new ArrayList<>();
    private CelestialAdapter adapter;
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

        adapter = new CelestialAdapter(requireContext(), dsYeuThich, true);
        lvYeuThich.setAdapter(adapter);
        lvYeuThich.setOnItemClickListener((parent, v, position, id) -> {
            CelestialObject doiTuong = adapter.getItem(position);
            if (doiTuong != null) {
                startActivity(CelestialDetailActivity.createIntent(requireContext(), doiTuong));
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
        FavoriteStore.getAll(requireContext(), idYeuThich -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            if (idYeuThich.isEmpty()) {
                dsYeuThich.clear();
                adapter.notifyDataSetChanged();
                hienThi(false);
                return;
            }
            taiThienThe(idYeuThich);
        });
    }

    // Tải mọi thiên thể rồi giữ lại những cái có id nằm trong danh sách yêu thích.
    private void taiThienThe(Set<String> idYeuThich) {
        tvSoYeuThich.setText("Đang tải...");
        CelestialRepository.taiTatCa(new CelestialRepository.Callback() {
            @Override
            public void onLoaded(List<CelestialObject> tatCa) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                dsYeuThich.clear();
                for (CelestialObject doiTuong : tatCa) {
                    if (idYeuThich.contains(doiTuong.getId())) {
                        dsYeuThich.add(doiTuong);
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
                tvTieuDeTrong.setText("Không tải được dữ liệu");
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
