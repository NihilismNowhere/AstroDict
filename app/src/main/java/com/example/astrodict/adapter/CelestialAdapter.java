package com.example.astrodict.adapter;

import com.example.astrodict.R;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.ui.ImageHelper;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

// Một dòng thiên thể (layout item_celestial): ảnh, tên, dòng phụ.
// Dùng cho danh sách theo danh mục, kết quả tìm kiếm và tab Yêu thích.
public class CelestialAdapter extends ArrayAdapter<CelestialObject> {
    // true: dòng phụ ghi cả danh mục ("Sao và hệ sao · Hệ sao đôi"), dùng khi danh sách trộn nhiều danh mục.
    private final boolean hienDanhMuc;

    public CelestialAdapter(@NonNull Context context, @NonNull List<CelestialObject> ds, boolean hienDanhMuc) {
        super(context, R.layout.item_celestial, ds);
        this.hienDanhMuc = hienDanhMuc;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // ListView có thể đưa lại một dòng cũ khi người dùng cuộn.
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_celestial, parent, false);
        }

        ImageView imgDoiTuong = convertView.findViewById(R.id.imgDoiTuong);
        TextView tvTen = convertView.findViewById(R.id.tvTenDoiTuong);
        TextView tvPhanLoai = convertView.findViewById(R.id.tvPhanLoai);

        CelestialObject doiTuong = getItem(position);
        tvTen.setText(doiTuong.getTen());
        tvPhanLoai.setText(dongPhu(doiTuong));
        ImageHelper.hienThiAnh(imgDoiTuong, doiTuong);

        return convertView;
    }

    private String dongPhu(CelestialObject doiTuong) {
        String phanLoai = doiTuong.getPhanLoai() == null ? "" : doiTuong.getPhanLoai();
        if (!hienDanhMuc || doiTuong.getDanhMuc() == null) {
            return phanLoai;
        }
        String danhMuc = doiTuong.getDanhMuc().getTenHienThi();
        return TextUtils.isEmpty(phanLoai) ? danhMuc : danhMuc + " · " + phanLoai;
    }
}
