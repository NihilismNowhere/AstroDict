package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.adapter.JournalAdapter;
import com.example.astrodict.data.JournalStore;
import com.example.astrodict.model.JournalEntry;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

// Trang của tab "Nhật ký": danh sách ghi chép quan sát + nút viết ghi chép mới.
public class JournalFragment extends Fragment {

    private final List<JournalEntry> dsGhiChep = new ArrayList<>();
    private JournalAdapter adapter;
    private ListView lvNhatKy;
    private View layoutTrong;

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

        adapter = new JournalAdapter(requireContext(), dsGhiChep);
        lvNhatKy.setAdapter(adapter);

        // Bấm vào một ghi chép để đọc đầy đủ nội dung.
        lvNhatKy.setOnItemClickListener((parent, v, position, id) -> {
            JournalEntry ghiChep = dsGhiChep.get(position);
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(ghiChep.getTieuDe())
                    .setMessage(ghiChep.getNoiDung())
                    .setPositiveButton("Đóng", null)
                    .show();
        });

        view.findViewById(R.id.fabThemNhatKy).setOnClickListener(v -> moHopThoaiViet());
        taiDanhSach();
    }

    private void taiDanhSach() {
        JournalStore.getAll(requireContext(), ds -> {
            // Người dùng có thể đã chuyển tab trước khi database trả lời.
            if (!isAdded() || getView() == null) {
                return;
            }
            dsGhiChep.clear();
            dsGhiChep.addAll(ds);
            adapter.notifyDataSetChanged();
            boolean coDuLieu = !dsGhiChep.isEmpty();
            lvNhatKy.setVisibility(coDuLieu ? View.VISIBLE : View.GONE);
            layoutTrong.setVisibility(coDuLieu ? View.GONE : View.VISIBLE);
        });
    }

    private void moHopThoaiViet() {
        View noiDungHopThoai = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_journal_entry, null, false);
        TextInputEditText edtTieuDe = noiDungHopThoai.findViewById(R.id.edtTieuDe);
        TextInputEditText edtNoiDung = noiDungHopThoai.findViewById(R.id.edtNoiDung);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Ghi chép mới")
                .setView(noiDungHopThoai)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String tieuDe = edtTieuDe.getText() == null ? "" : edtTieuDe.getText().toString().trim();
                    String noiDung = edtNoiDung.getText() == null ? "" : edtNoiDung.getText().toString().trim();
                    if (TextUtils.isEmpty(tieuDe) && TextUtils.isEmpty(noiDung)) {
                        Toast.makeText(requireContext(), "Ghi chép đang trống nên chưa lưu", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (TextUtils.isEmpty(tieuDe)) {
                        tieuDe = "Quan sát không tên";
                    }
                    JournalStore.add(requireContext(), tieuDe, noiDung, idMoi -> {
                        if (isAdded() && getView() != null) {
                            taiDanhSach();
                        }
                    });
                })
                .show();
    }
}
