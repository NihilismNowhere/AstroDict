package com.example.astrodict.ui;

import com.example.astrodict.R;
import com.example.astrodict.model.Category;
import com.example.astrodict.model.CelestialObject;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Chọn ảnh cho một thiên thể, theo thứ tự ưu tiên:
 * 1. Chòm sao: ảnh trong assets/constellations/&lt;maIAU viết thường&gt;.png, ví dụ "Ori" → ori.png,
 *    "UMa" → uma.png (xem assets/constellations/README.txt).
 * 2. Ảnh res/drawable có tên = tenAnh, hoặc = id ("sao_thuy"), hoặc = tên tiếng Anh viết thường
 *    ("mercury", "sun"...). Ví dụ tenAnh "mars" → R.drawable.mars.
 * 3. Icon theo loại (BieuTuongThienThe): sao theo quang phổ, hệ sao theo số sao,
 *    sao chổi / tinh vân / cụm sao / thiên hà / tiểu hành tinh theo phân loại.
 * 4. Icon mặc định của danh mục: ic_planet, ic_sao_giong_mat_troi, ic_thien_ha_xoan_oc, ic_constellation.
 * Không tải ảnh từ mạng.
 */
public final class ImageHelper {

    private ImageHelper() {
    }

    public static void hienThiAnh(ImageView imageView, CelestialObject doiTuong) {
        Context context = imageView.getContext();
        // ListView dùng lại dòng cũ: xóa màu tô của lần hiển thị trước (icon loại sao có tô màu).
        imageView.setImageTintList(null);

        if (doiTuong.getDanhMuc() == Category.CHOM_SAO && !TextUtils.isEmpty(doiTuong.getMaIAU())) {
            String duongDan = "constellations/" + doiTuong.getMaIAU().toLowerCase(Locale.ROOT) + ".png";
            try (InputStream in = context.getAssets().open(duongDan)) {
                Bitmap anh = BitmapFactory.decodeStream(in);
                if (anh != null) {
                    imageView.setImageBitmap(anh);
                    return;
                }
            } catch (IOException ignored) {
                // Chưa có ảnh cho chòm này: dùng các lựa chọn bên dưới.
            }
        }

        // Ảnh riêng trong res/drawable: thử tenAnh, rồi id ("sao_thuy"), rồi tên tiếng Anh ("mercury").
        // Nhờ vậy chỉ cần chép ảnh hành tinh vào drawable với một trong các tên đó, không phải sửa database.
        for (String ten : tenAnhCoThe(doiTuong)) {
            int anhId = context.getResources().getIdentifier(ten, "drawable", context.getPackageName());
            if (anhId != 0) {
                imageView.setImageResource(anhId);
                return;
            }
        }

        if (BieuTuongThienThe.hienThiIcon(imageView, doiTuong)) {
            return;
        }

        imageView.setImageResource(anhMacDinh(doiTuong.getDanhMuc()));
    }

    // Các tên file ảnh có thể dùng cho thiên thể, theo thứ tự ưu tiên.
    private static List<String> tenAnhCoThe(CelestialObject doiTuong) {
        List<String> ds = new ArrayList<>();
        if (!TextUtils.isEmpty(doiTuong.getTenAnh())) {
            ds.add(doiTuong.getTenAnh());
        }
        // Chỉ thử theo id / tên tiếng Anh cho Hệ Mặt Trời và sao, nơi ảnh thật đẹp hơn icon.
        if (doiTuong.getDanhMuc() == Category.HE_MAT_TROI || doiTuong.getDanhMuc() == Category.SAO) {
            if (!TextUtils.isEmpty(doiTuong.getId())) {
                ds.add(doiTuong.getId());
            }
            if (!TextUtils.isEmpty(doiTuong.getTenKhac())) {
                // "Sun · Sol" → "sun"; "Mercury" → "mercury"
                String tenAnh = doiTuong.getTenKhac().split("·")[0].trim()
                        .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
                if (!tenAnh.isEmpty() && !Character.isDigit(tenAnh.charAt(0))) {
                    ds.add(tenAnh);
                }
            }
        }
        return ds;
    }

    public static int anhMacDinh(Category danhMuc) {
        if (danhMuc == null) {
            return R.drawable.ic_sao_giong_mat_troi;
        }
        switch (danhMuc) {
            case HE_MAT_TROI:
                return R.drawable.ic_planet;
            case THIEN_THE_KHAC:
                return R.drawable.ic_thien_ha_xoan_oc;
            case CHOM_SAO:
                return R.drawable.ic_constellation;
            case SAO:
            default:
                return R.drawable.ic_sao_giong_mat_troi;
        }
    }
}
