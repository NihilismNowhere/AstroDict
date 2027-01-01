package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.adapter.JournalAdapter;
import com.example.astrodict.data.JournalStore;
import com.example.astrodict.model.JournalEntry;
import com.example.astrodict.ui.JournalEditorActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

// Trang của tab "Nhật ký": danh sách ghi chép và ô tìm kiếm. Viết hoặc sửa thì mở JournalEditorActivity.
public class JournalFragment extends Fragment {
    // Mọi ghi chép trong database.
    private final List<JournalEntry> tatCa = new ArrayList<>();
    // Các ghi chép đang hiện, đã lọc theo từ khóa.
    private final List<JournalEntry> dangHien = new ArrayList<>();

    private JournalAdapter adapter;
    private ListView lvNhatKy;
    private View layoutTrong;
    private View theTim;
    private TextView tvKhongTimThay;
    private String tuKhoa = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        lvNhatKy = view.findViewById(R.id.lvNhatKy);
        layoutTrong = view.findViewById(R.id.layoutTrongNhatKy);
        theTim = view.findViewById(R.id.theTimNhatKy);
        tvKhongTimThay = view.findViewById(R.id.tvKhongTimThayNhatKy);

        adapter = new JournalAdapter(requireContext(), dangHien);
        lvNhatKy.setAdapter(adapter);
        lvNhatKy.setOnItemClickListener((parent, v, position, id) -> moTrangViet(dangHien.get(position).getId()));
        lvNhatKy.setOnItemLongClickListener((parent, v, position, id) -> {
            hoiXoa(dangHien.get(position).getId());
            return true;
        });
        view.findViewById(R.id.fabThemNhatKy).setOnClickListener(v -> moTrangViet(0));

        SearchView svTim = view.findViewById(R.id.svTimNhatKy);
        svTim.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                svTim.clearFocus(); // Ẩn bàn phím.
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                tuKhoa = newText;
                capNhatDanhSach();
                return true;
            }
        });
    }

    // Chạy cả lúc mới mở tab lẫn lúc quay về từ trang viết ghi chép.
    @Override
    public void onResume() {
        super.onResume();
        taiDanhSach();
    }

    // id = 0 là viết ghi chép mới.
    private void moTrangViet(long id) {
        startActivity(new Intent(requireContext(), JournalEditorActivity.class).putExtra("entry_id", id));
    }

    private void hoiXoa(long id) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa ghi chép?")
                .setMessage("Bạn có muốn xóa ghi chép này không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) ->
                        JournalStore.delete(requireContext(), id, ketQua -> taiDanhSach()))
                .show();
    }

    private void taiDanhSach() {
        if (!isAdded()) {
            return;
        }
        JournalStore.getAll(requireContext(), ds -> {
            // Người dùng có thể đã chuyển tab trước khi database trả lời.
            if (!isAdded() || getView() == null) {
                return;
            }
            tatCa.clear();
            if (ds != null) {
                tatCa.addAll(ds);
            }
            capNhatDanhSach();
        });
    }

    // Tìm trong tiêu đề, nội dung và ngày quan sát, không phân biệt hoa thường và dấu tiếng Việt.
    private void capNhatDanhSach() {
        String tu = CategoryFragment.boDau(tuKhoa.trim());
        dangHien.clear();
        for (JournalEntry ghiChep : tatCa) {
            if (chua(ghiChep.getTieuDe(), tu) || chua(ghiChep.getNoiDung(), tu)
                    || chua(ghiChep.getNgayQuanSat(), tu)) {
                dangHien.add(ghiChep);
            }
        }
        adapter.notifyDataSetChanged();

        boolean chuaCoGhiChep = tatCa.isEmpty();
        boolean khongTimThay = !chuaCoGhiChep && dangHien.isEmpty();
        theTim.setVisibility(chuaCoGhiChep ? View.GONE : View.VISIBLE);
        layoutTrong.setVisibility(chuaCoGhiChep ? View.VISIBLE : View.GONE);
        tvKhongTimThay.setVisibility(khongTimThay ? View.VISIBLE : View.GONE);
        lvNhatKy.setVisibility(dangHien.isEmpty() ? View.GONE : View.VISIBLE);
        if (khongTimThay) {
            tvKhongTimThay.setText("Không tìm thấy ghi chép nào cho \"" + tuKhoa.trim() + "\"");
        }
    }

    private static boolean chua(@Nullable String chu, String tu) {
        return tu.isEmpty() || (chu != null && CategoryFragment.boDau(chu).contains(tu));
    }
}
