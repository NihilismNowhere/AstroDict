package com.example.astrodict.adapter;

import com.example.astrodict.R;
import com.example.astrodict.model.JournalEntry;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Hiển thị danh sách ghi chép, mỗi dòng dùng layout item_journal.
public class JournalAdapter extends ArrayAdapter<JournalEntry> {
    private final SimpleDateFormat dinhDang = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public JournalAdapter(@NonNull Context context, @NonNull List<JournalEntry> ds) {
        super(context, R.layout.item_journal, ds);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_journal, parent, false);
        }
        JournalEntry ghiChep = getItem(position);
<<<<<<< HEAD
        ((TextView) convertView.findViewById(R.id.tvTieuDeNhatKy)).setText(ghiChep.getTieuDe());
        ((TextView) convertView.findViewById(R.id.tvThoiGianNhatKy))
                .setText(dinhDang.format(new Date(ghiChep.getThoiGian())));
        ((TextView) convertView.findViewById(R.id.tvNoiDungNhatKy)).setText(ghiChep.getNoiDung());
=======
        if (ghiChep != null) {
            TextView tvTieuDe = convertView.findViewById(R.id.tvTieuDeNhatKy);
            TextView tvThoiGian = convertView.findViewById(R.id.tvThoiGianNhatKy);
            TextView tvNoiDung = convertView.findViewById(R.id.tvNoiDungNhatKy);

            if (tvTieuDe != null) {
                tvTieuDe.setText(ghiChep.getTieuDe() != null ? ghiChep.getTieuDe() : "");
            }
            if (tvThoiGian != null) {
                tvThoiGian.setText(dinhDang.format(new Date(ghiChep.getThoiGian())));
            }
            if (tvNoiDung != null) {
                tvNoiDung.setText(ghiChep.getNoiDung() != null ? ghiChep.getNoiDung() : "");
            }
        }
>>>>>>> c3e5280 (Cap nhat chuc nang ung dung)
        return convertView;
    }
}
