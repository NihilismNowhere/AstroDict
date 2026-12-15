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

<<<<<<< HEAD
        // Bấm vào một ghi chép để đọc đầy đủ nội dung.
        lvNhatKy.setOnItemClickListener((parent, v, position, id) -> {
            JournalEntry ghiChep = dsGhiChep.get(position);
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(ghiChep.getTieuDe())
                    .setMessage(ghiChep.getNoiDung())
                    .setPositiveButton("Đóng", null)
                    .show();
=======
        // Bấm vào một ghi chép để xem hoặc chỉnh sửa.
        lvNhatKy.setOnItemClickListener((parent, v, position, id) -> {
            if (position < 0 || position >= dsGhiChep.size()) {
                return;
            }
            JournalEntry ghiChep = dsGhiChep.get(position);
            if (ghiChep != null) {
                moHopThoaiSua(ghiChep);
            }
        });

        // Nhấn giữ vào một ghi chép để xác nhận xóa.
        lvNhatKy.setOnItemLongClickListener((parent, v, position, id) -> {
            if (position < 0 || position >= dsGhiChep.size()) {
                return true;
            }
            JournalEntry ghiChep = dsGhiChep.get(position);
            if (ghiChep != null) {
                xacNhanXoa(ghiChep);
            }
            return true;
>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
        });

        view.findViewById(R.id.fabThemNhatKy).setOnClickListener(v -> moHopThoaiViet());
        taiDanhSach();
    }

<<<<<<< HEAD
=======
    @Override
    public void onResume() {
        super.onResume();
        taiDanhSach();
    }

>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
    private void taiDanhSach() {
        JournalStore.getAll(requireContext(), ds -> {
            // Người dùng có thể đã chuyển tab trước khi database trả lời.
            if (!isAdded() || getView() == null) {
                return;
            }
            dsGhiChep.clear();
<<<<<<< HEAD
            dsGhiChep.addAll(ds);
=======
            if (ds != null && !ds.isEmpty()) {
                dsGhiChep.addAll(ds);
            }
>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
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
<<<<<<< HEAD
                    String tieuDe = edtTieuDe.getText() == null ? "" : edtTieuDe.getText().toString().trim();
                    String noiDung = edtNoiDung.getText() == null ? "" : edtNoiDung.getText().toString().trim();
=======
                    String tieuDe = edtTieuDe != null && edtTieuDe.getText() != null
                            ? edtTieuDe.getText().toString().trim() : "";
                    String noiDung = edtNoiDung != null && edtNoiDung.getText() != null
                            ? edtNoiDung.getText().toString().trim() : "";
>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
                    if (TextUtils.isEmpty(tieuDe) && TextUtils.isEmpty(noiDung)) {
                        Toast.makeText(requireContext(), "Ghi chép đang trống nên chưa lưu", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (TextUtils.isEmpty(tieuDe)) {
                        tieuDe = "Quan sát không tên";
                    }
                    JournalStore.add(requireContext(), tieuDe, noiDung, idMoi -> {
                        if (isAdded() && getView() != null) {
<<<<<<< HEAD
=======
                            Toast.makeText(requireContext(), "Đã lưu ghi chép", Toast.LENGTH_SHORT).show();
                            taiDanhSach();
                        }
                    });
                })
                .show();
    }

    private void moHopThoaiSua(JournalEntry ghiChep) {
        View noiDungHopThoai = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_journal_entry, null, false);
        TextInputEditText edtTieuDe = noiDungHopThoai.findViewById(R.id.edtTieuDe);
        TextInputEditText edtNoiDung = noiDungHopThoai.findViewById(R.id.edtNoiDung);

        if (edtTieuDe != null) {
            edtTieuDe.setText(ghiChep.getTieuDe());
        }
        if (edtNoiDung != null) {
            edtNoiDung.setText(ghiChep.getNoiDung());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Sửa ghi chép")
                .setView(noiDungHopThoai)
                .setNegativeButton("Hủy", null)
                .setNeutralButton("Xóa", (dialog, which) -> xacNhanXoa(ghiChep))
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String tieuDe = edtTieuDe != null && edtTieuDe.getText() != null
                            ? edtTieuDe.getText().toString().trim() : "";
                    String noiDung = edtNoiDung != null && edtNoiDung.getText() != null
                            ? edtNoiDung.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(tieuDe) && TextUtils.isEmpty(noiDung)) {
                        Toast.makeText(requireContext(), "Ghi chép đang trống nên chưa lưu", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (TextUtils.isEmpty(tieuDe)) {
                        tieuDe = "Quan sát không tên";
                    }

                    JournalEntry ghiChepCapNhat = new JournalEntry(
                            ghiChep.getId(),
                            tieuDe,
                            noiDung,
                            ghiChep.getThoiGian(),
                            ghiChep.getObjectId()
                    );

                    JournalStore.update(requireContext(), ghiChepCapNhat, unused -> {
                        if (isAdded() && getView() != null) {
                            Toast.makeText(requireContext(), "Đã cập nhật ghi chép", Toast.LENGTH_SHORT).show();
                            taiDanhSach();
                        }
                    });
                })
                .show();
    }

    private void xacNhanXoa(JournalEntry ghiChep) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa ghi chép")
                .setMessage("Bạn có chắc chắn muốn xóa ghi chép \"" + ghiChep.getTieuDe() + "\" không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    JournalStore.delete(requireContext(), ghiChep.getId(), unused -> {
                        if (isAdded() && getView() != null) {
                            Toast.makeText(requireContext(), "Đã xóa ghi chép", Toast.LENGTH_SHORT).show();
>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
                            taiDanhSach();
                        }
                    });
                })
                .show();
    }
}
