package com.example.astrodict.ui;

import com.example.astrodict.R;
import com.example.astrodict.data.FavoriteStore;
import com.example.astrodict.model.CelestialObject;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Map;

// Trang chi tiết dùng chung cho mọi thiên thể (hành tinh, sao, thiên hà, chòm sao...).
public class CelestialDetailActivity extends AppCompatActivity {
    private static final String EXTRA_DOI_TUONG = "doiTuong";

    // Màn danh sách / tìm kiếm / yêu thích gọi hàm này để mở trang chi tiết.
    public static Intent createIntent(Context context, CelestialObject doiTuong) {
        Intent intent = new Intent(context, CelestialDetailActivity.class);
        intent.putExtra(EXTRA_DOI_TUONG, doiTuong);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_celestial_detail);

        CelestialObject doiTuong = IntentCompat.getSerializableExtra(
                getIntent(), EXTRA_DOI_TUONG, CelestialObject.class);
        if (doiTuong == null || TextUtils.isEmpty(doiTuong.getId())) {
            Toast.makeText(this, "Chưa nhận được dữ liệu thiên thể", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView imgChiTiet = findViewById(R.id.imgChiTiet);
        TextView tvTen = findViewById(R.id.tvTenChiTiet);
        TextView tvLoai = findViewById(R.id.tvLoaiChiTiet);
        TextView tvMoTa = findViewById(R.id.tvMoTaChiTiet);
        TextView tvThongSo = findViewById(R.id.tvThongSoChiTiet);
        Button btnQuayLai = findViewById(R.id.btnQuayLai);

        ImageHelper.hienThiAnh(imgChiTiet, doiTuong);
        tvTen.setText(doiTuong.getTen());
        tvLoai.setText(dongPhanLoai(doiTuong));
        tvMoTa.setText(doiTuong.getMoTa());

        CharSequence thongSo = taoThongSo(doiTuong);
        if (thongSo.length() == 0) {
            ((View) tvThongSo.getParent()).setVisibility(View.GONE); // Ẩn cả thẻ khi không có thông số.
        } else {
            tvThongSo.setText(thongSo);
        }

        // Nút Yêu thích: lưu id thiên thể vào database, tab "Yêu thích" sẽ đọc lại danh sách này.
        // Database trả lời trên luồng nền, nên khóa nút cho tới khi biết trạng thái hiện tại.
        String id = doiTuong.getId();
        MaterialButton btnYeuThich = findViewById(R.id.btnYeuThich);
        btnYeuThich.setEnabled(false);
        FavoriteStore.isFavorite(this, id, daThich -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            capNhatNutYeuThich(btnYeuThich, daThich);
            btnYeuThich.setEnabled(true);
        });
        btnYeuThich.setOnClickListener(v -> {
            btnYeuThich.setEnabled(false); // Tránh bấm liên tục khi chưa lưu xong.
            FavoriteStore.toggle(this, id, daThich -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                capNhatNutYeuThich(btnYeuThich, daThich);
                btnYeuThich.setEnabled(true);
                Toast.makeText(this, daThich ? "Đã thêm vào Yêu thích" : "Đã bỏ khỏi Yêu thích",
                        Toast.LENGTH_SHORT).show();
            });
        });

        // Đóng trang chi tiết để trở về màn đang mở bên dưới.
        btnQuayLai.setOnClickListener(v -> finish());
    }

    // "Sirius · Alpha Canis Majoris" + xuống dòng + "Sao và hệ sao · Hệ sao đôi".
    private String dongPhanLoai(CelestialObject doiTuong) {
        StringBuilder sb = new StringBuilder();
        if (!TextUtils.isEmpty(doiTuong.getTenKhac())) {
            sb.append(doiTuong.getTenKhac()).append('\n');
        }
        if (doiTuong.getDanhMuc() != null) {
            sb.append(doiTuong.getDanhMuc().getTenHienThi());
        }
        if (!TextUtils.isEmpty(doiTuong.getPhanLoai())) {
            sb.append(" · ").append(doiTuong.getPhanLoai());
        }
        return sb.toString();
    }

    // Mỗi thông số một dòng "Nhãn: giá trị", nhãn in đậm, đúng thứ tự trong LinkedHashMap.
    private CharSequence taoThongSo(CelestialObject doiTuong) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        if (doiTuong.getThongSo() == null) {
            return sb;
        }
        for (Map.Entry<String, String> dong : doiTuong.getThongSo().entrySet()) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            int batDau = sb.length();
            sb.append(dong.getKey()).append(": ");
            sb.setSpan(new StyleSpan(Typeface.BOLD), batDau, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append(dong.getValue() == null ? "—" : dong.getValue());
        }
        return sb;
    }

    private void capNhatNutYeuThich(MaterialButton nut, boolean daThich) {
        nut.setText(daThich ? "Đã yêu thích" : "Thêm vào Yêu thích");
    }
}
