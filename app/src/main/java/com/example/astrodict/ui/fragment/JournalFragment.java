package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.adapter.JournalAdapter;
import com.example.astrodict.data.JournalStore;
import com.example.astrodict.model.JournalEntry;

import com.example.astrodict.ui.NhatKyForm;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import org.json.JSONObject;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

// Trang của tab "Nhật ký": danh sách ghi chép quan sát + nút viết ghi chép mới.
public class JournalFragment extends Fragment {

    private final List<JournalEntry> dsGhiChep = new ArrayList<>();
    private final List<JournalEntry> tatCa = new ArrayList<>();
    private JournalAdapter adapter;
    private EditText edtTim;
    private Spinner spLoai;
    private CheckBox cbThich;
    private TextView tvThongKe, tvTrong;
    private String ngayLoc = "";
    private NhatKyForm form;
    private final ActivityResultLauncher<String[]> chonAnh =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null || form == null) return;
                requireContext().getContentResolver()
                        .takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                form.datAnh(uri);
            });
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

        // Bấm vào một ghi chép để xem hoặc chỉnh sửa.
        lvNhatKy.setOnItemClickListener((parent, v, position, id) -> {
            if (position < 0 || position >= dsGhiChep.size()) {
                return;
            }
            JournalEntry ghiChep = dsGhiChep.get(position);
            if (ghiChep != null) {
                xemChiTiet(ghiChep);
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
        });

        edtTim = view.findViewById(R.id.edtTim);
        spLoai = view.findViewById(R.id.spLoai);
        cbThich = view.findViewById(R.id.cbThich);
        tvThongKe = view.findViewById(R.id.tvThongKe);
        tvTrong = view.findViewById(R.id.tvTrong);
        spLoai.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item,
                ("Mọi loại|" + NhatKyForm.LOAI).split("\\|")));
        spLoai.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int i, long id) { loc(); }
            public void onNothingSelected(AdapterView<?> p) { }
        });
        edtTim.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { loc(); }
            public void afterTextChanged(Editable e) { }
        });
        cbThich.setOnCheckedChangeListener((b, c) -> loc());
        Button btNgay = view.findViewById(R.id.btNgay);
        btNgay.setOnClickListener(v -> NhatKyForm.chonNgay(requireContext(), s -> {
            ngayLoc = s;
            btNgay.setText(s);
            loc();
        }));
        btNgay.setOnLongClickListener(v -> {
            ngayLoc = "";
            btNgay.setText("Mọi ngày");
            loc();
            return true;
        });
        view.findViewById(R.id.fabThemNhatKy).setOnClickListener(v -> moForm(null));
        taiDanhSach();
    }

    @Override
    public void onResume() {
        super.onResume();
        taiDanhSach();
    }

    private void taiDanhSach() {
        JournalStore.getAll(requireContext(), ds -> {
            // Người dùng có thể đã chuyển tab trước khi database trả lời.
            if (!isAdded() || getView() == null) {
                return;
            }
            tatCa.clear();
            if (ds != null) tatCa.addAll(ds);
            loc();
        });
    }

    private void loc() {
        String tu = edtTim.getText().toString().trim().toLowerCase();
        String loai = spLoai.getSelectedItemPosition() == 0 ? "" : spLoai.getSelectedItem().toString();
        dsGhiChep.clear();
        int thich = 0;
        for (JournalEntry g : tatCa) {
            if (g.yeuThich) thich++;
            JSONObject o = NhatKyForm.doc(g);
            if (o.optString("thienThe").toLowerCase().contains(tu)
                    && (loai.isEmpty() || loai.equals(o.optString("loai")))
                    && (ngayLoc.isEmpty() || ngayLoc.equals(NhatKyForm.ngay(g.getThoiGian())))
                    && (!cbThich.isChecked() || g.yeuThich)) dsGhiChep.add(g);
        }
        adapter.notifyDataSetChanged();
        tvThongKe.setText("Tổng " + tatCa.size() + " lần quan sát, " + thich + " yêu thích. Đang hiện " + dsGhiChep.size() + ".");
        lvNhatKy.setVisibility(dsGhiChep.isEmpty() ? View.GONE : View.VISIBLE);
        layoutTrong.setVisibility(dsGhiChep.isEmpty() ? View.VISIBLE : View.GONE);
        tvTrong.setText(tatCa.isEmpty() ? "Chưa có ghi chép nào" : "Không có nhật ký phù hợp");
    }

    private void moForm(@Nullable JournalEntry cu) {
        form = new NhatKyForm(requireContext(), cu, () -> chonAnh.launch(new String[]{"image/*"}));
        form.hien(g -> JournalStore.save(requireContext(), g, x -> taiDanhSach()));
    }

    private void xemChiTiet(JournalEntry g) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(g.getTieuDe())
                .setView(NhatKyForm.chiTiet(requireContext(), g))
                .setPositiveButton("Sửa", (d, w) -> moForm(g))
                .setNegativeButton("Xóa", (d, w) -> xacNhanXoa(g))
                .setNeutralButton(g.yeuThich ? "Bỏ yêu thích" : "Yêu thích", (d, w) -> {
                    g.yeuThich = !g.yeuThich;
                    JournalStore.save(requireContext(), g, x -> taiDanhSach());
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
                            taiDanhSach();
                        }
                    });
                })
                .show();
    }
}
