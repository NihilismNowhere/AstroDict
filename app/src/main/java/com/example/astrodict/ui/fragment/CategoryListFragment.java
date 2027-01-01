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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

// Danh sách thiên thể của MỘT danh mục (Hệ Mặt Trời, Sao và hệ sao, Thiên thể khác, Chòm sao).
// Mở từ CategoryFragment bằng CategoryListFragment.newInstance(Category.X).
public class CategoryListFragment extends Fragment {
    private static final String ARG_DANH_MUC = "danhMuc";
    private static final String KEY_LOC = "loc";

    private static final String TAT_CA = "Tất cả";

    // Toàn bộ thiên thể của danh mục, và phần đang hiện sau khi lọc.
    private final List<CelestialObject> tatCaDoiTuong = new ArrayList<>();
    private final ArrayList<CelestialObject> dsDoiTuong = new ArrayList<>();
    private CelestialAdapter adapter;
    private Spinner spLoc;
    // Lựa chọn trong hộp lọc, giữ lại khi xoay màn hình (setSelection chạy lại sau khi có dữ liệu).
    private String locHienTai = TAT_CA;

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

        spLoc = view.findViewById(R.id.spLoc);
        if (savedInstanceState != null) {
            locHienTai = savedInstanceState.getString(KEY_LOC, TAT_CA);
        }

        CelestialRepository.taiTheoDanhMuc(danhMuc, new CelestialRepository.Callback() {
            @Override
            public void onLoaded(List<CelestialObject> ketQua) {
                // Người dùng có thể đã rời màn hình trước khi dữ liệu về.
                if (!isAdded() || getView() == null) {
                    return;
                }
                tatCaDoiTuong.clear();
                tatCaDoiTuong.addAll(ketQua);
                taoHopLoc();
                locDanhSach();
                if (tatCaDoiTuong.isEmpty()) {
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

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_LOC, locHienTai);
    }

    // Điền các lựa chọn vào hộp lọc: "Tất cả" + các nhóm có trong dữ liệu, xếp theo ABC.
    private void taoHopLoc() {
        Collator thuTuTiengViet = Collator.getInstance(new Locale("vi", "VN"));
        TreeSet<String> cacNhom = new TreeSet<>(thuTuTiengViet); // TreeSet: tự bỏ trùng và tự sắp xếp.
        for (CelestialObject doiTuong : tatCaDoiTuong) {
            cacNhom.add(nhomCua(doiTuong));
        }
        List<String> luaChon = new ArrayList<>();
        luaChon.add(TAT_CA);
        luaChon.addAll(cacNhom);

        ArrayAdapter<String> adapterLoc = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, luaChon);
        adapterLoc.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLoc.setAdapter(adapterLoc);
        spLoc.setSelection(Math.max(0, luaChon.indexOf(locHienTai)));
        spLoc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                locHienTai = luaChon.get(position);
                locDanhSach();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    // Chỉ giữ lại các thiên thể thuộc nhóm đang chọn.
    private void locDanhSach() {
        dsDoiTuong.clear();
        for (CelestialObject doiTuong : tatCaDoiTuong) {
            if (TAT_CA.equals(locHienTai) || locHienTai.equals(nhomCua(doiTuong))) {
                dsDoiTuong.add(doiTuong);
            }
        }
        adapter.notifyDataSetChanged();
    }

    // Sao thì lọc theo chòm sao, các danh mục khác lọc theo phân loại.
    private static String nhomCua(CelestialObject doiTuong) {
        String nhom = doiTuong.getDanhMuc() == Category.SAO
                ? doiTuong.getThongSo("Chòm sao") : doiTuong.getPhanLoai();
        return nhom == null ? "Khác" : nhom;
    }

    private Category docDanhMuc() {
        Bundle args = getArguments();
        if (args != null && args.getString(ARG_DANH_MUC) != null) {
            return Category.valueOf(args.getString(ARG_DANH_MUC));
        }
        return Category.HE_MAT_TROI;
    }
}
