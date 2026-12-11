package com.example.astrodict;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

// Hiển thị kết quả tìm kiếm, dùng lại layout một dòng của danh sách hành tinh.
public class SearchResultAdapter extends ArrayAdapter<SearchResult> {

    public SearchResultAdapter(@NonNull Context context, @NonNull List<SearchResult> ketQua) {
        super(context, R.layout.item_planet, ketQua);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_planet, parent, false);
        }

        TextView tvTen = convertView.findViewById(R.id.tvTenHanhTinh);
        TextView tvMoTa = convertView.findViewById(R.id.tvPhanLoai);

        SearchResult ketQua = getItem(position);
        tvTen.setText(ketQua.getTen());
        tvMoTa.setText(ketQua.getMoTaNgan());
        return convertView;
    }
}
