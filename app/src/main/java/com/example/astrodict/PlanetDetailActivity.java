package com.example.astrodict;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PlanetDetailActivity extends AppCompatActivity {

    // Màn danh sách gọi hàm này để gửi dữ liệu của dòng vừa được bấm.
    public static Intent createIntent(Context context, Planet planet) {
        Intent intent = new Intent(context, PlanetDetailActivity.class);
        intent.putExtra("tenHanhTinh", planet.getVietnameseName());
        intent.putExtra("phanLoai", planet.getClassification());
        intent.putExtra("moTa", planet.getDescription());
        intent.putExtra("mauSac", planet.getColor());
        intent.putExtra("khoangCachAU", planet.getAverageDistanceFromSunAU());
        intent.putExtra("duongKinhKm", planet.getMeanDiameterKm());
        intent.putExtra("chuKyQuyDao", planet.getOrbitalPeriod());
        intent.putExtra("chuKyTuQuay", planet.getRotationPeriod());
        intent.putExtra("soVeTinh", planet.getKnownMoonCount());
        intent.putExtra("ngayCapNhatVeTinh", planet.getMoonCountCheckedOn());

        List<String> moons = planet.getNotableMoons();
        if (moons != null && !moons.isEmpty()) {
            intent.putExtra("veTinhTieuBieu", TextUtils.join(", ", moons));
        }
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_planet_detail);

        Intent data = getIntent();
        if (TextUtils.isEmpty(data.getStringExtra("tenHanhTinh"))) {
            Toast.makeText(this, "Chưa nhận được dữ liệu hành tinh", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvTen = findViewById(R.id.tvTenChiTiet);
        TextView tvLoai = findViewById(R.id.tvLoaiChiTiet);
        TextView tvMoTa = findViewById(R.id.tvMoTaChiTiet);
        TextView tvThongSo = findViewById(R.id.tvThongSoChiTiet);
        TextView tvVeTinh = findViewById(R.id.tvVeTinhChiTiet);
        Button btnQuayLai = findViewById(R.id.btnQuayLai);

        tvTen.setText(data.getStringExtra("tenHanhTinh"));
        tvLoai.setText(data.getStringExtra("phanLoai"));
        tvMoTa.setText(data.getStringExtra("moTa"));

        NumberFormat number = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        String thongSo = "Màu sắc: " + data.getStringExtra("mauSac")
                + "\nĐường kính trung bình: " + number.format(data.getIntExtra("duongKinhKm", 0)) + " km"
                + "\nKhoảng cách trung bình tới Mặt Trời: "
                + number.format(data.getDoubleExtra("khoangCachAU", 0)) + " AU"
                + "\nChu kỳ quỹ đạo: " + data.getStringExtra("chuKyQuyDao")
                + "\nChu kỳ tự quay: " + data.getStringExtra("chuKyTuQuay");
        tvThongSo.setText(thongSo);

        String veTinh = "Số vệ tinh đã biết: " + data.getIntExtra("soVeTinh", 0);
        if (data.hasExtra("veTinhTieuBieu")) {
            veTinh += "\nVệ tinh tiêu biểu: " + data.getStringExtra("veTinhTieuBieu");
        }
        veTinh += "\nNgày cập nhật số vệ tinh: " + data.getStringExtra("ngayCapNhatVeTinh");
        tvVeTinh.setText(veTinh);

        // Nút Yêu thích: lưu tên hành tinh trên máy, tab "Yêu thích" sẽ đọc lại danh sách này.
        String tenHanhTinh = data.getStringExtra("tenHanhTinh");
        MaterialButton btnYeuThich = findViewById(R.id.btnYeuThich);
        capNhatNutYeuThich(btnYeuThich, FavoriteStore.isFavorite(this, tenHanhTinh));
        btnYeuThich.setOnClickListener(v -> {
            boolean daThich = FavoriteStore.toggle(this, tenHanhTinh);
            capNhatNutYeuThich(btnYeuThich, daThich);
            Toast.makeText(this, daThich ? "Đã thêm vào Yêu thích" : "Đã bỏ khỏi Yêu thích",
                    Toast.LENGTH_SHORT).show();
        });

        // Đóng trang chi tiết để trở về danh sách đang mở bên dưới.
        btnQuayLai.setOnClickListener(v -> finish());
    }

    private void capNhatNutYeuThich(MaterialButton nut, boolean daThich) {
        nut.setText(daThich ? "Đã yêu thích" : "Thêm vào Yêu thích");
    }
}
