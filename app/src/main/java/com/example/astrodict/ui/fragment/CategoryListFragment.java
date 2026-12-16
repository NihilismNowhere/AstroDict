
package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.adapter.CelestialAdapter;
import com.example.astrodict.data.CelestialRepository;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.ui.CelestialDetailActivity;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

// Hiển thị danh sách thiên thể thuộc một danh mục.
public class CategoryListFragment extends Fragment {

    private static final String ARG_DANH_MUC = "danhMuc";

    private final ArrayList<CelestialObject> dsDoiTuong =
            new ArrayList<>();

    private CelestialAdapter adapter;

    // Tạo Fragment và truyền danh mục được chọn.
    public static CategoryListFragment newInstance(Category danhMuc) {

        CategoryListFragment fragment = new CategoryListFragment();

        Bundle args = new Bundle();
        args.putString(ARG_DANH_MUC, danhMuc.name());

        fragment.setArguments(args);

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_category_list,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Đọc danh mục được truyền từ Fragment trước đó.
        Category danhMuc = docDanhMuc();

        // Ánh xạ và xử lý nút quay lại.
        ImageView btnBack = view.findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v ->
                requireActivity()
                        .getOnBackPressedDispatcher()
                        .onBackPressed()
        );

        // Hiển thị tên danh mục.
        TextView tvTieuDe =
                view.findViewById(R.id.tvTieuDeDanhMuc);

        tvTieuDe.setText(danhMuc.getTenHienThi());

        // Ánh xạ ListView.
        ListView lvDoiTuong =
                view.findViewById(R.id.lvDoiTuong);

        // Khởi tạo Adapter để hiển thị danh sách.
        adapter = new CelestialAdapter(
                requireContext(),
                dsDoiTuong,
                false
        );

        lvDoiTuong.setAdapter(adapter);

        // Xử lý khi người dùng nhấn vào một thiên thể.
        lvDoiTuong.setOnItemClickListener(
                (parent, v, position, id) -> {

                    CelestialObject doiTuong =
                            adapter.getItem(position);

                    if (doiTuong != null) {

                        startActivity(
                                CelestialDetailActivity.createIntent(
                                        requireContext(),
                                        doiTuong
                                )
                        );
                    }
                }
        );

        // Tải dữ liệu thiên thể theo danh mục.
        CelestialRepository.taiTheoDanhMuc(
                danhMuc,
                new CelestialRepository.Callback() {

                    @Override
                    public void onLoaded(
                            List<CelestialObject> ketQua) {

                        Activity activity = getActivity();

                        // Kiểm tra Fragment còn gắn với Activity không.
                        if (activity == null) {
                            return;
                        }

                        // Cập nhật giao diện trên luồng chính.
                        activity.runOnUiThread(() -> {

                            if (!isAdded() || getView() == null) {
                                return;
                            }

                            // Xóa dữ liệu cũ.
                            dsDoiTuong.clear();

                            // Thêm dữ liệu mới nếu kết quả không null.
                            if (ketQua != null) {
                                dsDoiTuong.addAll(ketQua);
                            }

                            // Cập nhật lại ListView.
                            adapter.notifyDataSetChanged();

                            // Thông báo nếu danh sách trống.
                            if (dsDoiTuong.isEmpty()) {

                                Toast.makeText(
                                        requireContext(),
                                        "Chưa có dữ liệu cho mục này",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        });
                    }

                    @Override
                    public void onError(Exception exception) {

                        Activity activity = getActivity();

                        if (activity == null) {
                            return;
                        }

                        activity.runOnUiThread(() -> {

                            if (!isAdded()) {
                                return;
                            }

                            Toast.makeText(
                                    requireContext(),
                                    "Không tải được dữ liệu",
                                    Toast.LENGTH_LONG
                            ).show();
                        });
                    }
                }
        );
    }

    // Đọc tên danh mục từ Bundle.
    private Category docDanhMuc() {

        Bundle args = getArguments();

        if (args != null) {

            String tenDanhMuc =
                    args.getString(ARG_DANH_MUC);

            if (tenDanhMuc != null) {

                try {
                    return Category.valueOf(tenDanhMuc);

                } catch (IllegalArgumentException e) {
                    // Trả về danh mục mặc định nếu dữ liệu không hợp lệ.
                }
            }
        }

        return Category.HE_MAT_TROI;
    }
}
