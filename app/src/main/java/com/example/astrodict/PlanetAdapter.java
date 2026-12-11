package com.example.astrodict;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.astrodict.Planet;
import com.example.astrodict.R;

import java.util.ArrayList;

public class PlanetAdapter extends ArrayAdapter<Planet> {
    private final int rowLayout;

    public PlanetAdapter(@NonNull Context context, int resource,@NonNull ArrayList<Planet> dsHanhTinh) {
        super(context, resource, dsHanhTinh);
        rowLayout = resource; // Layout XML của một dòng trong danh sách.
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // ListView có thể đưa lại một dòng cũ khi người dùng cuộn.
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(getContext());
            convertView = inflater.inflate(rowLayout, parent, false);
        }

        // Tìm hai TextView bên trong dòng đang hiển thị.
        TextView tvTenHanhTinh = convertView.findViewById(R.id.tvTenHanhTinh);
        TextView tvPhanLoai = convertView.findViewById(R.id.tvPhanLoai);

        // Dòng mới và dòng tái sử dụng đều cần dữ liệu của vị trí hiện tại.
        Planet planet = getItem(position);
        tvTenHanhTinh.setText(planet.getVietnameseName());
        tvPhanLoai.setText(planet.getClassification());

        return convertView;
    }
}

