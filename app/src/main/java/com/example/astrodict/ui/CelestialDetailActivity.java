package com.example.astrodict.ui;

import com.example.astrodict.R;
import com.example.astrodict.data.FavoriteStore;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.model.SaoThanhPhan;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Trang chi tiết dùng chung cho mọi thiên thể. Chỉ hiển thị dữ liệu có trong CelestialObject:
 * hero (icon theo loại + quầng sáng), lưới ô thông số có icon, và với sao thêm thang nhiệt độ,
 * thẻ hệ sao kèm sơ đồ quỹ đạo, với chòm sao thêm câu chuyện chòm sao.
 */
public class CelestialDetailActivity extends AppCompatActivity {
    private static final String EXTRA_DOI_TUONG = "doiTuong";

    // Giá trị dài hơn mức này thì ô chiếm cả hàng thay vì nửa hàng.
    private static final int DO_DAI_O_NUA_HANG = 22;
    // Nhãn đã được thẻ "Hệ sao" / "Nhiệt độ và màu sắc" thể hiện nên không lặp lại trong lưới.
    private static final Set<String> NHAN_THE_HE_SAO = new HashSet<>(Arrays.asList("Số sao trong hệ", "Thành phần"));
    private static final Set<String> NHAN_THE_NHIET_DO = new HashSet<>(Arrays.asList("Nhiệt độ bề mặt", "Màu sắc"));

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

        findViewById(R.id.btnQuayLai).setOnClickListener(v -> finish());
        ganNutYeuThich(doiTuong.getId());

        hienThiHero(doiTuong);
        boolean coTheNhietDo = doiTuong.getDanhMuc() == Category.SAO && hienThiNhietDo(doiTuong);
        boolean coTheHeSao = doiTuong.getDanhMuc() == Category.SAO && hienThiHeSao(doiTuong);
        hienThiThongSo(doiTuong, coTheHeSao, coTheNhietDo);

        TextView tvMoTa = findViewById(R.id.tvMoTaChiTiet);
        if (TextUtils.isEmpty(doiTuong.getMoTa())) {
            findViewById(R.id.tvNhanMoTa).setVisibility(View.GONE);
            findViewById(R.id.theMoTa).setVisibility(View.GONE);
        } else {
            tvMoTa.setText(doiTuong.getMoTa());
        }
        hienThiCauChuyen(doiTuong);
        findViewById(R.id.btnGuiEmail).setOnClickListener(v -> guiEmail(doiTuong));
    }

    // ===================== [Chòm sao] Câu chuyện =====================

    private void hienThiCauChuyen(CelestialObject doiTuong) {
        if (TextUtils.isEmpty(doiTuong.getCauChuyen())) {
            return; // Khối này mặc định đang ẩn trong layout.
        }
        findViewById(R.id.khoiCauChuyen).setVisibility(View.VISIBLE);
        datChuHoacAn(findViewById(R.id.tvTieuDeCauChuyen), doiTuong.getCauChuyenTieuDe());
        ((TextView) findViewById(R.id.tvCauChuyen)).setText(doiTuong.getCauChuyen());
        String nguon = doiTuong.getCauChuyenNguon();
        datChuHoacAn(findViewById(R.id.tvNguonCauChuyen), TextUtils.isEmpty(nguon) ? null : "Nguồn: " + nguon);
    }

    // ===================== Gửi email =====================

    // Mở ứng dụng email với nội dung viết sẵn. Người dùng tự nhập người nhận và tự bấm gửi.
    private void guiEmail(CelestialObject doiTuong) {
        StringBuilder noiDung = new StringBuilder(doiTuong.getTen()).append("\n\n");
        if (!TextUtils.isEmpty(doiTuong.getMoTa())) {
            noiDung.append(doiTuong.getMoTa()).append("\n\n");
        }
        for (Map.Entry<String, String> dong : doiTuong.getThongSo().entrySet()) {
            noiDung.append("- ").append(dong.getKey()).append(": ").append(dong.getValue()).append("\n");
        }
        noiDung.append("\nGửi từ ứng dụng AstroDict");

        // "mailto:" để chỉ ứng dụng email mở được, không hiện các app nhắn tin.
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "AstroDict: " + doiTuong.getTen());
        intent.putExtra(Intent.EXTRA_TEXT, noiDung.toString());
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Máy chưa có ứng dụng email", Toast.LENGTH_SHORT).show();
        }
    }

    // ===================== Hero =====================

    private void hienThiHero(CelestialObject doiTuong) {
        ImageView img = findViewById(R.id.imgChiTiet);
        ImageHelper.hienThiAnh(img, doiTuong);

        int mauNhan = BieuTuongThienThe.mauNhan(this, doiTuong.getDanhMuc());
        // Sao: quầng sáng theo màu quang phổ của sao chính; loại khác: màu nhấn của danh mục.
        int mauQuang = doiTuong.getDanhMuc() == Category.SAO
                ? BieuTuongThienThe.mauQuangPho(this, doiTuong.getThongSo(BieuTuongThienThe.NHAN_QUANG_PHO))
                : mauNhan;
        GradientDrawable quang = new GradientDrawable();
        quang.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        quang.setGradientRadius(dp(95)); // Nửa chiều cao vùng hero, để quầng sáng không bị cắt cạnh.
        quang.setColors(new int[]{(mauQuang & 0x00FFFFFF) | 0x47000000, mauQuang & 0x00FFFFFF});
        findViewById(R.id.vQuangSang).setBackground(quang);

        TextView tvDanhMuc = findViewById(R.id.tvDanhMucChiTiet);
        tvDanhMuc.setText(doiTuong.getDanhMuc() == null ? "" : doiTuong.getDanhMuc().getTenHienThi());
        tvDanhMuc.setTextColor(mauNhan);

        ((TextView) findViewById(R.id.tvTenChiTiet)).setText(doiTuong.getTen());
        datChuHoacAn(findViewById(R.id.tvTenKhacChiTiet), doiTuong.getTenKhac());

        TextView chip = findViewById(R.id.tvLoaiChiTiet);
        String loai = doiTuong.getPhanLoai();
        if (TextUtils.isEmpty(loai)) {
            BieuTuongThienThe.LoaiSao loaiSao =
                    BieuTuongThienThe.loaiSao(doiTuong.getThongSo(BieuTuongThienThe.NHAN_QUANG_PHO));
            loai = loaiSao != null ? loaiSao.ten : null;
        }
        datChuHoacAn(chip, loai);
        chip.setTextColor(mauNhan);
        chip.setBackgroundTintList(ColorStateList.valueOf(BieuTuongThienThe.mauNhanNhat(this, doiTuong.getDanhMuc())));
        datIconLoai(chip, doiTuong);
    }

    // Icon loại nhỏ bên trái nhãn loại (hành tinh, deep-sky, sao chổi...). Hành tinh có ảnh thật vẫn
    // hiện icon loại ở đây, nên icon "đất đá / khí khổng lồ / băng khổng lồ" cũng được dùng.
    private void datIconLoai(TextView chip, CelestialObject doiTuong) {
        BieuTuongThienThe.LoaiKhac loaiKhac = BieuTuongThienThe.loaiKhac(doiTuong);
        Drawable icon = loaiKhac == null ? null : ContextCompat.getDrawable(this, loaiKhac.icon);
        if (icon != null) {
            int kichThuoc = Math.round(dp(18));
            icon.setBounds(0, 0, kichThuoc, kichThuoc);
            chip.setCompoundDrawablePadding(Math.round(dp(6)));
        }
        chip.setCompoundDrawablesRelative(icon, null, null, null);
    }

    // ===================== Lưới thông số =====================

    private void hienThiThongSo(CelestialObject doiTuong, boolean anNhanHeSao, boolean anNhanNhietDo) {
        LinearLayout luoi = findViewById(R.id.luoiThongSo);
        List<Map.Entry<String, String>> oNgan = new ArrayList<>();
        List<Map.Entry<String, String>> oDai = new ArrayList<>();
        if (doiTuong.getThongSo() != null) {
            for (Map.Entry<String, String> dong : doiTuong.getThongSo().entrySet()) {
                if (anNhanHeSao && NHAN_THE_HE_SAO.contains(dong.getKey())
                        || anNhanNhietDo && NHAN_THE_NHIET_DO.contains(dong.getKey())) {
                    continue;
                }
                String giaTri = dong.getValue() == null ? "—" : dong.getValue();
                boolean dai = giaTri.length() > DO_DAI_O_NUA_HANG || "Ghi chú".equals(dong.getKey());
                (dai ? oDai : oNgan).add(dong);
            }
        }
        if (oNgan.isEmpty() && oDai.isEmpty()) {
            findViewById(R.id.tvNhanThongSo).setVisibility(View.GONE);
            return;
        }

        int mauNhan = BieuTuongThienThe.mauNhan(this, doiTuong.getDanhMuc());
        int mauNen = BieuTuongThienThe.mauNhanNhat(this, doiTuong.getDanhMuc());
        LayoutInflater inflater = LayoutInflater.from(this);
        // Ô ngắn: 2 ô một hàng. Ô dài: một ô một hàng, đặt sau.
        for (int i = 0; i < oNgan.size(); i += 2) {
            LinearLayout hang = taoHang(luoi);
            hang.addView(taoO(inflater, hang, oNgan.get(i), mauNhan, mauNen));
            // Ô cuối bị lẻ thì hàng chỉ có một ô, ô đó tự rộng hết hàng.
            if (i + 1 < oNgan.size()) {
                View khoangCach = new View(this);
                // Mọi view trong hàng phải cao MATCH_PARENT: chỉ cần một view cao cố định (ví dụ 1px)
                // là hàng WRAP_CONTENT lấy chiều cao đó và các ô thông số bị ép mất.
                hang.addView(khoangCach, new LinearLayout.LayoutParams(
                        Math.round(dp(10)), ViewGroup.LayoutParams.MATCH_PARENT));
                hang.addView(taoO(inflater, hang, oNgan.get(i + 1), mauNhan, mauNen));
            }
        }
        for (Map.Entry<String, String> dong : oDai) {
            LinearLayout hang = taoHang(luoi);
            hang.addView(taoO(inflater, hang, dong, mauNhan, mauNen));
        }
    }

    private LinearLayout taoHang(LinearLayout luoi) {
        LinearLayout hang = new LinearLayout(this);
        hang.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Math.round(dp(10));
        luoi.addView(hang, lp);
        return hang;
    }

    private View taoO(LayoutInflater inflater, ViewGroup cha, Map.Entry<String, String> dong, int mauNhan, int mauNen) {
        View o = inflater.inflate(R.layout.item_thong_so, cha, false);
        String giaTri = dong.getValue() == null ? "—" : dong.getValue();
        ImageView icon = o.findViewById(R.id.imgIconThongSo);
        icon.setImageResource(ThongSoUi.icon(dong.getKey()));
        icon.setImageTintList(ColorStateList.valueOf(mauNhan));
        icon.setBackgroundTintList(ColorStateList.valueOf(mauNen));
        ((TextView) o.findViewById(R.id.tvNhanThongSo)).setText(dong.getKey());
        ((TextView) o.findViewById(R.id.tvGiaTriThongSo)).setText(giaTri);
        datChuHoacAn(o.findViewById(R.id.tvGoiYThongSo), ThongSoUi.goiY(dong.getKey(), giaTri));
        // Ô cao bằng nhau trong một hàng.
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        o.setLayoutParams(lp);
        return o;
    }

    // ===================== [Sao] Nhiệt độ =====================

    private boolean hienThiNhietDo(CelestialObject doiTuong) {
        String chuNhietDo = doiTuong.getThongSo("Nhiệt độ bề mặt");
        float nhietDo = docSo(chuNhietDo);
        if (nhietDo <= 0) {
            return false;
        }
        String quangPho = doiTuong.getThongSo(BieuTuongThienThe.NHAN_QUANG_PHO);
        int mau = BieuTuongThienThe.mauQuangPho(this, quangPho);
        findViewById(R.id.khoiNhietDo).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.tvNhietDo)).setText(chuNhietDo);
        ((ThangNhietDoView) findViewById(R.id.thangNhietDo)).datNhietDo(nhietDo, mau);

        StringBuilder moTa = new StringBuilder();
        String mauSac = doiTuong.getThongSo("Màu sắc");
        if (!TextUtils.isEmpty(mauSac)) {
            moTa.append("Màu ").append(mauSac.toLowerCase(Locale.ROOT)).append(" · ");
        }
        if ("mat_troi".equals(doiTuong.getId())) {
            moTa.append("mốc để so sánh với các sao khác"); // Không viết "nóng ngang Mặt Trời" cho chính Mặt Trời.
        } else if (Math.abs(nhietDo - 5772) < 150) {
            moTa.append("nóng ngang Mặt Trời");
        } else {
            moTa.append(nhietDo > 5772 ? "nóng hơn Mặt Trời" : "mát hơn Mặt Trời");
        }
        ((TextView) findViewById(R.id.tvMauSac)).setText(moTa);
        return true;
    }

    // "~3.600 K" → 3600. Trả về -1 nếu không đọc được.
    private static float docSo(String chu) {
        if (TextUtils.isEmpty(chu)) {
            return -1;
        }
        String chiSo = chu.replaceAll("[^0-9]", "");
        if (chiSo.isEmpty()) {
            return -1;
        }
        try {
            return Float.parseFloat(chiSo);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ===================== [Sao] Hệ sao =====================

    private boolean hienThiHeSao(CelestialObject doiTuong) {
        List<SaoThanhPhan> dsSao = doiTuong.getThanhPhanHe();
        // 0 = chưa có dữ liệu về hệ sao: không hiện thẻ, vì không thể khẳng định đây là sao đơn.
        if (dsSao == null || dsSao.isEmpty() || doiTuong.getSoSaoTrongHe() == 0) {
            return false;
        }
        int soSao = Math.max(doiTuong.getSoSaoTrongHe(), dsSao.size());
        findViewById(R.id.khoiHeSao).setVisibility(View.VISIBLE);

        int[] mauCham = BieuTuongThienThe.mauHeSao(this, doiTuong);
        ImageView imgHeSao = findViewById(R.id.imgHeSao);
        imgHeSao.setImageDrawable(new HeSaoDrawable(this, mauCham));

        TextView tvTieuDe = findViewById(R.id.tvTieuDeHeSao);
        TextView tvMoTa = findViewById(R.id.tvMoTaHeSao);
        if (soSao <= 1) {
            tvTieuDe.setText("Sao đơn");
            tvMoTa.setText("Không có sao đồng hành đã biết");
        } else {
            tvTieuDe.setText("Hệ " + soSao + " sao");
            int thieu = soSao - dsSao.size();
            tvMoTa.setText(thieu > 0
                    ? "Các sao quay quanh nhau nhờ lực hấp dẫn. Chấm xám: " + thieu + " sao chưa có dữ liệu"
                    : "Các sao quay quanh nhau nhờ lực hấp dẫn");
        }

        // Danh sách từng sao.
        LinearLayout ds = findViewById(R.id.dsThanhPhan);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < dsSao.size(); i++) {
            SaoThanhPhan sao = dsSao.get(i);
            // Đánh số 1, 2, 3... trùng với số trong từng chấm trên sơ đồ quỹ đạo.
            String soThuTu = soSao > 1 ? (i + 1) + ". " : "";
            View dong = inflater.inflate(R.layout.item_thanh_phan_sao, ds, false);
            BieuTuongThienThe.hienThiLoaiSao(dong.findViewById(R.id.imgLoaiSao), sao.getLoaiQuangPho());
            ((TextView) dong.findViewById(R.id.tvTenThanhPhan)).setText(soThuTu + sao.getTen());
            ((TextView) dong.findViewById(R.id.tvLoaiThanhPhan)).setText(moTaSao(sao));
            dong.findViewById(R.id.tvVaiTroThanhPhan).setVisibility(
                    sao.isLaSaoChinh() && dsSao.size() > 1 ? View.VISIBLE : View.GONE);
            ds.addView(dong);
        }

        // Sơ đồ quỹ đạo: chỉ khi có từ 2 sao.
        SoDoQuyDaoView soDo = findViewById(R.id.soDoQuyDao);
        View chuThich = findViewById(R.id.tvChuThichSoDo);
        if (soSao > 1) {
            soDo.datHeSao(mauCham);
        } else {
            soDo.setVisibility(View.GONE);
            chuThich.setVisibility(View.GONE);
        }
        return true;
    }

    // "Sao lùn trắng · DA2" — ưu tiên phân loại trong database, nếu không có thì suy từ quang phổ.
    private static String moTaSao(SaoThanhPhan sao) {
        String loai = sao.getPhanLoai();
        BieuTuongThienThe.LoaiSao loaiSao = BieuTuongThienThe.loaiSao(sao.getLoaiQuangPho());
        if (TextUtils.isEmpty(loai) || loai.startsWith("Hệ")) { // "Hệ ba sao" là phân loại của cả hệ
            loai = loaiSao != null ? loaiSao.ten : "Ngôi sao";
        }
        return TextUtils.isEmpty(sao.getLoaiQuangPho()) ? loai : loai + " · " + sao.getLoaiQuangPho();
    }

    // ===================== Yêu thích =====================

    // Lưu id thiên thể vào database, tab "Yêu thích" sẽ đọc lại danh sách này.
    // Database trả lời trên luồng nền, nên khóa nút cho tới khi biết trạng thái hiện tại.
    private void ganNutYeuThich(String id) {
        ImageButton btnYeuThich = findViewById(R.id.btnYeuThich);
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
    }

    private void capNhatNutYeuThich(ImageButton nut, boolean daThich) {
        nut.setImageResource(daThich ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);
        nut.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                daThich ? R.color.star_gold : R.color.text_primary)));
        nut.setContentDescription(daThich ? "Bỏ khỏi Yêu thích" : "Thêm vào Yêu thích");
    }

    // ===================== Hàm phụ =====================

    private static void datChuHoacAn(TextView tv, String chu) {
        if (TextUtils.isEmpty(chu)) {
            tv.setVisibility(View.GONE);
        } else {
            tv.setText(chu);
            tv.setVisibility(View.VISIBLE);
        }
    }

    private float dp(float giaTri) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, giaTri, getResources().getDisplayMetrics());
    }
}
