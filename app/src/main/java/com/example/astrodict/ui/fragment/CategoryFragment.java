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

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Màn hình chính của tab "Danh mục": thanh tìm kiếm chung + 4 mục.
public class CategoryFragment extends Fragment {

    // Toàn bộ đối tượng có thể tìm, gộp từ cả 4 mục.
    private final List<CelestialObject> tatCaDoiTuong = new ArrayList<>();
    // Kết quả đang hiển thị theo từ khóa.
    private final List<CelestialObject> ketQuaHienThi = new ArrayList<>();

    private CelestialAdapter adapterKetQua;
    private View layoutDanhMuc;
    private ListView lvKetQua;
    private TextView tvKhongTimThay;
    private boolean dangTaiDuLieu = true;
    // static: chuyển sang tab khác rồi quay lại vẫn còn từ khóa đang tìm.
    private static String tuKhoaHienTai = "";
    // Nút Back của điện thoại khi đang tìm kiếm: xóa từ khóa để về 4 mục, thay vì thoát app.
    private OnBackPressedCallback nutBackKhiTimKiem;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        layoutDanhMuc = view.findViewById(R.id.layoutDanhMuc);
        lvKetQua = view.findViewById(R.id.lvKetQuaTimKiem);
        tvKhongTimThay = view.findViewById(R.id.tvKhongTimThay);

        // Dòng phụ của kết quả: "<Danh mục> · <phân loại>".
        adapterKetQua = new CelestialAdapter(requireContext(), ketQuaHienThi, true);
        lvKetQua.setAdapter(adapterKetQua);
        lvKetQua.setOnItemClickListener((parent, v, position, id) ->
                startActivity(CelestialDetailActivity.createIntent(requireContext(), ketQuaHienThi.get(position))));

        SearchView svTimKiem = view.findViewById(R.id.svTimKiem);
        nutBackKhiTimKiem = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                svTimKiem.setQuery("", false); // Gọi tiếp onQueryTextChange("") ở dưới.
                svTimKiem.clearFocus();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), nutBackKhiTimKiem);

        svTimKiem.setQuery(tuKhoaHienTai, false);
        svTimKiem.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                svTimKiem.clearFocus(); // Ẩn bàn phím.
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                tuKhoaHienTai = newText;
                capNhatKetQua();
                return true;
            }
        });

        // Mỗi thẻ mở danh sách của danh mục tương ứng.
        // addToBackStack giúp nút quay lại (và nút Back của điện thoại) trở về màn này.
        ganMoDanhMuc(view, R.id.cardHeMatTroi, Category.HE_MAT_TROI);
        ganMoDanhMuc(view, R.id.cardSaoVaHeSao, Category.SAO);
        ganMoDanhMuc(view, R.id.cardThienTheKhac, Category.THIEN_THE_KHAC);
        ganMoDanhMuc(view, R.id.cardChomSao, Category.CHOM_SAO);

        taiDuLieuTimKiem();
    }

    private void ganMoDanhMuc(View view, int idThe, Category danhMuc) {
        view.findViewById(idThe).setOnClickListener(v ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, CategoryListFragment.newInstance(danhMuc))
                        .addToBackStack(null)
                        .commit());
    }

    // Gom dữ liệu của cả 4 mục vào tatCaDoiTuong (CelestialRepository lo việc lấy từ đâu).
    private void taiDuLieuTimKiem() {
        dangTaiDuLieu = true;
        CelestialRepository.taiTatCa(new CelestialRepository.Callback() {
            @Override
            public void onLoaded(List<CelestialObject> ketQua) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                // Fragment này được giữ lại khi mở một danh mục rồi quay về, nên hàm có thể chạy
                // nhiều lần. Xóa dữ liệu cũ trước để kết quả tìm kiếm không bị lặp.
                tatCaDoiTuong.clear();
                tatCaDoiTuong.addAll(ketQua);
                dangTaiDuLieu = false;
                capNhatSoLuong();
                capNhatKetQua();
            }

            @Override
            public void onError(Exception exception) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                dangTaiDuLieu = false;
                capNhatKetQua();
            }
        });
    }

    // Dòng nhỏ "10 thiên thể" dưới tên mỗi danh mục, đếm từ dữ liệu vừa tải.
    private void capNhatSoLuong() {
        View view = getView();
        if (view == null) {
            return;
        }
        int[] dem = new int[Category.values().length];
        for (CelestialObject doiTuong : tatCaDoiTuong) {
            if (doiTuong.getDanhMuc() != null) {
                dem[doiTuong.getDanhMuc().ordinal()]++;
            }
        }
        datSoLuong(view, R.id.tvSoHeMatTroi, dem[Category.HE_MAT_TROI.ordinal()]);
        datSoLuong(view, R.id.tvSoSao, dem[Category.SAO.ordinal()]);
        datSoLuong(view, R.id.tvSoThienTheKhac, dem[Category.THIEN_THE_KHAC.ordinal()]);
        datSoLuong(view, R.id.tvSoChomSao, dem[Category.CHOM_SAO.ordinal()]);
    }

    private static void datSoLuong(View view, int idChu, int soLuong) {
        TextView tv = view.findViewById(idChu);
        tv.setText(soLuong > 0 ? soLuong + " thiên thể" : "Chưa có dữ liệu");
    }

    private void capNhatKetQua() {
        String tuKhoa = boDau(tuKhoaHienTai.trim());

        nutBackKhiTimKiem.setEnabled(!tuKhoaHienTai.isEmpty());

        // Ô tìm kiếm trống: quay về 4 mục.
        if (tuKhoa.isEmpty()) {
            layoutDanhMuc.setVisibility(View.VISIBLE);
            lvKetQua.setVisibility(View.GONE);
            tvKhongTimThay.setVisibility(View.GONE);
            return;
        }

        ketQuaHienThi.clear();
        for (CelestialObject doiTuong : tatCaDoiTuong) {
            // Tìm theo cả tên tiếng Việt và tên khác (tiếng Anh / mã Messier), ví dụ "sirius", "m31".
            String tenKhac = doiTuong.getTenKhac() == null ? "" : doiTuong.getTenKhac();
            if (boDau(doiTuong.getTen()).contains(tuKhoa) || boDau(tenKhac).contains(tuKhoa)) {
                ketQuaHienThi.add(doiTuong);
            }
        }
        adapterKetQua.notifyDataSetChanged();

        layoutDanhMuc.setVisibility(View.GONE);
        boolean coKetQua = !ketQuaHienThi.isEmpty();
        lvKetQua.setVisibility(coKetQua ? View.VISIBLE : View.GONE);
        tvKhongTimThay.setVisibility(coKetQua ? View.GONE : View.VISIBLE);
        if (!coKetQua) {
            tvKhongTimThay.setText(dangTaiDuLieu
                    ? "Đang tải dữ liệu..."
                    : "Không tìm thấy kết quả cho \"" + tuKhoaHienTai.trim() + "\"");
        }
    }

    // Bỏ dấu tiếng Việt và viết thường, để gõ "sao hoa" vẫn tìm được "Sao Hỏa".
    private static String boDau(String chuoi) {
        String khongDau = Normalizer.normalize(chuoi, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D');
        return khongDau.toLowerCase(Locale.ROOT);
    }
}
