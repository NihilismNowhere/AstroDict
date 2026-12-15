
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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// Trang của tab "Yêu thích": các thiên thể người dùng đã lưu.
public class FavoriteFragment extends Fragment {

    private final ArrayList<CelestialObject> dsYeuThich = new ArrayList<>();
    private CelestialAdapter adapter;
    private ListView lvYeuThich;
    private View layoutTrong;
    private TextView tvSoYeuThich;
    private TextView tvTieuDeTrong;

    // Ngăn thao tác bỏ yêu thích liên tiếp khi đang xử lý.
    private boolean dangXuLy = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorite, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        lvYeuThich = view.findViewById(R.id.lvYeuThich);
        layoutTrong = view.findViewById(R.id.layoutTrongYeuThich);
        tvSoYeuThich = view.findViewById(R.id.tvSoYeuThich);
        tvTieuDeTrong = view.findViewById(R.id.tvTieuDeTrong);

        adapter = new CelestialAdapter(requireContext(), dsYeuThich, true);
        lvYeuThich.setAdapter(adapter);

        // Nhấn một lần để mở trang chi tiết thiên thể.
        lvYeuThich.setOnItemClickListener((parent, v, position, id) -> {
<<<<<<< HEAD
            if (dangXuLy) {
=======
            if (dangXuLy || position < 0 || position >= dsYeuThich.size()) {
>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
                return;
            }

            CelestialObject doiTuong = adapter.getItem(position);

            if (doiTuong != null) {
                startActivity(CelestialDetailActivity.createIntent(
                        requireContext(), doiTuong));
            }
        });

        // Nhấn giữ để bỏ yêu thích trực tiếp trong danh sách.
        lvYeuThich.setOnItemLongClickListener((parent, v, position, id) -> {
<<<<<<< HEAD
            if (dangXuLy) {
=======
            if (dangXuLy || position < 0 || position >= dsYeuThich.size()) {
>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
                return true;
            }

            CelestialObject doiTuong = adapter.getItem(position);

            if (doiTuong != null) {
                hienThiHopThoaiXacNhan(doiTuong);
            }

            return true;
        });
    }

    // Hiển thị hộp thoại xác nhận bỏ yêu thích.
    private void hienThiHopThoaiXacNhan(CelestialObject doiTuong) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Bỏ yêu thích")
                .setMessage("Bạn có muốn bỏ "
                        + doiTuong.getTen()
                        + " khỏi danh sách yêu thích không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Bỏ yêu thích", (dialog, which) -> {
                    boYeuThich(doiTuong);
                })
                .show();
    }

    // Bỏ yêu thích thông qua FavoriteStore và callback.
    private void boYeuThich(CelestialObject doiTuong) {
        if (dangXuLy) {
            return;
        }

        dangXuLy = true;

        FavoriteStore.isFavorite(requireContext(), doiTuong.getId(), daThich -> {
            if (!isAdded() || getView() == null) {
                dangXuLy = false;
                return;
            }

            if (!Boolean.TRUE.equals(daThich)) {
                dangXuLy = false;
                taiDanhSach();
                return;
            }

            FavoriteStore.toggle(requireContext(), doiTuong.getId(), trangThaiMoi -> {
                dangXuLy = false;

                if (!isAdded() || getView() == null) {
                    return;
                }

                if (Boolean.FALSE.equals(trangThaiMoi)) {
                    Toast.makeText(
                            requireContext(),
                            "Đã bỏ yêu thích " + doiTuong.getTen(),
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            requireContext(),
                            "Chưa thể bỏ yêu thích",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                // Tải lại danh sách và cập nhật giao diện.
                taiDanhSach();
            });
        });
    }

    // Gọi mỗi lần trang hiện lại.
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

            if (idYeuThich == null) {
                dsYeuThich.clear();
                adapter.notifyDataSetChanged();
                hienThi(false);
                tvTieuDeTrong.setText("Không tải được dữ liệu");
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

    // Tải các thiên thể và lọc theo ID yêu thích.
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

                dsYeuThich.clear();
                adapter.notifyDataSetChanged();
                hienThi(false);
                tvTieuDeTrong.setText("Không tải được dữ liệu");
            }
        });
    }

    // Cập nhật danh sách, số lượng và trạng thái rỗng.
    private void hienThi(boolean coDuLieu) {
        lvYeuThich.setVisibility(
                coDuLieu ? View.VISIBLE : View.GONE);

        layoutTrong.setVisibility(
                coDuLieu ? View.GONE : View.VISIBLE);

        tvTieuDeTrong.setText("Chưa có thiên thể yêu thích");

        tvSoYeuThich.setText(coDuLieu
                ? dsYeuThich.size()
                + " thiên thể đã lưu\nNhấn giữ để bỏ yêu thích"
                : "Những thiên thể bạn đã lưu");
    }
}
