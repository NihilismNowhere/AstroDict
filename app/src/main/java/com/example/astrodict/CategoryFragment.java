package com.example.astrodict;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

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
    private final List<SearchResult> tatCaDoiTuong = new ArrayList<>();
    // Kết quả đang hiển thị theo từ khóa.
    private final List<SearchResult> ketQuaHienThi = new ArrayList<>();

    private SearchResultAdapter adapterKetQua;
    private View layoutDanhMuc;
    private ListView lvKetQua;
    private TextView tvKhongTimThay;
    private boolean dangTaiDuLieu = true;
    private String tuKhoaHienTai = "";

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

        adapterKetQua = new SearchResultAdapter(requireContext(), ketQuaHienThi);
        lvKetQua.setAdapter(adapterKetQua);
        lvKetQua.setOnItemClickListener((parent, v, position, id) ->
                startActivity(ketQuaHienThi.get(position).getManHinhChiTiet()));

        SearchView svTimKiem = view.findViewById(R.id.svTimKiem);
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

        // Bấm "Hệ Mặt Trời" thì mở danh sách hành tinh.
        // addToBackStack giúp nút quay lại (và nút Back của điện thoại) trở về màn này.
        view.findViewById(R.id.cardHeMatTroi).setOnClickListener(v ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new PlanetListFragment())
                        .addToBackStack(null)
                        .commit());

        // Ba mục còn lại chưa có nội dung.
        view.findViewById(R.id.cardSaoVaHeSao).setOnClickListener(v -> baoDangPhatTrien("Sao và hệ sao"));
        view.findViewById(R.id.cardThienTheKhac).setOnClickListener(v -> baoDangPhatTrien("Thiên thể khác"));
        view.findViewById(R.id.cardChomSao).setOnClickListener(v -> baoDangPhatTrien("Chòm sao"));

        taiDuLieuTimKiem();
    }

    // Gom dữ liệu của cả 4 mục vào tatCaDoiTuong.
    // Hiện mới có "Hệ Mặt Trời". Khi có dữ liệu Sao và hệ sao, Thiên thể khác, Chòm sao,
    // chỉ cần tải thêm ở đây và tạo SearchResult cho từng đối tượng.
    private void taiDuLieuTimKiem() {
        dangTaiDuLieu = true;
        PlanetRepository.taiDanhSachHanhTinh(new PlanetRepository.Callback() {
            @Override
            public void onLoaded(List<Planet> dsHanhTinh) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                // Fragment này được giữ lại khi mở "Hệ Mặt Trời" rồi quay về, nên hàm có thể chạy
                // nhiều lần. Xóa dữ liệu cũ trước để kết quả tìm kiếm không bị lặp.
                tatCaDoiTuong.clear();
                for (Planet planet : dsHanhTinh) {
                    String moTa = "Hệ Mặt Trời";
                    if (!TextUtils.isEmpty(planet.getClassification())) {
                        moTa += " · " + planet.getClassification();
                    }
                    tatCaDoiTuong.add(new SearchResult(planet.getVietnameseName(), moTa,
                            PlanetDetailActivity.createIntent(requireContext(), planet)));
                }
                dangTaiDuLieu = false;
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

    private void capNhatKetQua() {
        String tuKhoa = boDau(tuKhoaHienTai.trim());

        // Ô tìm kiếm trống: quay về 4 mục.
        if (tuKhoa.isEmpty()) {
            layoutDanhMuc.setVisibility(View.VISIBLE);
            lvKetQua.setVisibility(View.GONE);
            tvKhongTimThay.setVisibility(View.GONE);
            return;
        }

        ketQuaHienThi.clear();
        for (SearchResult doiTuong : tatCaDoiTuong) {
            if (boDau(doiTuong.getTen()).contains(tuKhoa)) {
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

    private void baoDangPhatTrien(String tenMuc) {
        Toast.makeText(requireContext(), tenMuc + " đang được phát triển", Toast.LENGTH_SHORT).show();
    }
}
