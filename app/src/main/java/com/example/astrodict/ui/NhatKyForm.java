package com.example.astrodict.ui;

import com.example.astrodict.model.JournalEntry;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import org.json.JSONObject;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Consumer;

// Form thêm/sửa và trang chi tiết của một nhật ký quan sát.
public class NhatKyForm {
    public static final String LOAI = "Hành tinh|Ngôi sao|Tinh vân|Thiên hà|Cụm sao|Mặt Trăng|Khác";

    // {khóa, nhãn, kiểu}. Kiểu: h = tiêu đề nhóm, t = chữ, n = số, d = ngày, g = giờ, còn lại = danh sách chọn.
    private static final String[][] TRUONG = {
            {"batDau", "Giờ bắt đầu", "g"}, {"ketThuc", "Giờ kết thúc", "g"}, {"diaDiem", "Địa điểm", "t"}, {"nguoi", "Người quan sát", "t"},
            {"", "Thiên thể", "h"}, {"thienThe", "Tên thiên thể", "t"}, {"loai", "Loại thiên thể", LOAI},
            {"chomSao", "Chòm sao", "t"}, {"ra", "Xích kinh (RA)", "t"}, {"dec", "Xích vĩ (Dec)", "t"}, {"dacDiem", "Đặc điểm quan sát", "t"},
            {"", "Điều kiện quan sát", "h"}, {"thoiTiet", "Thời tiết", "Quang đãng|Ít mây|Nhiều mây|Mưa|Sương mù"},
            {"", "Thiết bị", "h"}, {"loaiTB", "Loại thiết bị", "Mắt thường|Ống nhòm|Kính thiên văn|Máy ảnh"},
            {"tenTB", "Tên thiết bị", "t"}, {"duongKinh", "Đường kính vật kính (mm)", "n"},
            {"", "Kết quả", "h"}, {"ghiChu", "Ghi chú chi tiết", "t"},
            {"sao", "Đánh giá", "1/5 sao|2/5 sao|3/5 sao|4/5 sao|5/5 sao"}};

    private final Context c;
    private final JournalEntry cu;
    private final LinearLayout khung;
    private final Map<String, View> o = new HashMap<>();
    private final ImageView anh;
    private String uriAnh;

    public NhatKyForm(Context c, JournalEntry cu, Runnable chonAnh) {
        this.c = c;
        this.cu = cu;
        khung = cot(c);
        JSONObject d = cu == null ? new JSONObject() : doc(cu);
        for (String[] t : TRUONG) {
            TextView nhan = chu(c, t[1]);
            khung.addView(nhan);
            if (t[2].equals("h")) {
                nhan.setTextSize(18);
                nhan.setPadding(0, 32, 0, 8);
                continue;
            }
            String v = d.optString(t[0]);
            View w;
            if (t[2].contains("|")) {
                List<String> ds = new ArrayList<>(Arrays.asList(("Chưa chọn|" + t[2]).split("\\|")));
                Spinner s = new Spinner(c);
                s.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item, ds));
                s.setSelection(Math.max(0, ds.indexOf(v)));
                w = s;
            } else {
                EditText e = new EditText(c);
                e.setText(v);
                if (t[2].equals("n")) e.setInputType(2 | 4096 | 8192); // số, cho phép âm và thập phân
                if (t[2].equals("d") || t[2].equals("g")) {
                    e.setFocusable(false);
                    if (t[2].equals("d")) e.setOnClickListener(x -> chonNgay(c, e::setText));
                    else e.setOnClickListener(x -> new TimePickerDialog(c, (p, h, m) ->
                            e.setText(String.format(Locale.US, "%02d:%02d", h, m)), 20, 0, true).show());
                }
                w = e;
            }
            o.put(t[0], w);
            khung.addView(w);
        }
        Button nut = new Button(c);
        nut.setText("Chọn ảnh thiên thể");
        nut.setOnClickListener(x -> chonAnh.run());
        khung.addView(nut);
        anh = new ImageView(c);
        anh.setAdjustViewBounds(true);
        khung.addView(anh);
        String a = d.optString("anh");
        if (!a.isEmpty()) datAnh(Uri.parse(a));
    }

    public void datAnh(Uri uri) {
        uriAnh = uri.toString();
        hienAnh(c, anh, uri);
    }

    public void hien(Consumer<JournalEntry> luu) {
        AlertDialog hop = new MaterialAlertDialogBuilder(c)
                .setTitle(cu == null ? "Thêm nhật ký" : "Sửa nhật ký")
                .setView(cuon(c, khung)).setCancelable(false)
                .setNegativeButton("Hủy", null).setPositiveButton("Lưu", null).create();
        hop.show();
        // Gắn sau show() để hộp thoại không tự đóng khi còn thiếu thông tin.
        hop.getButton(-1).setOnClickListener(x -> {
            JSONObject d = cu == null ? new JSONObject() : doc(cu); // giữ dữ liệu của trường đã ẩn
            try {
                for (Map.Entry<String, View> m : o.entrySet()) {
                    View w = m.getValue();
                    String v = w instanceof Spinner
                            ? (((Spinner) w).getSelectedItemPosition() == 0 ? "" : ((Spinner) w).getSelectedItem().toString())
                            : ((EditText) w).getText().toString().trim();
                    d.put(m.getKey(), v);
                }
                if (uriAnh != null) d.put("anh", uriAnh);
                // Thông tin cơ bản và tên thiên thể là bắt buộc.
                for (String k : new String[]{"batDau", "ketThuc", "diaDiem", "nguoi", "thienThe"}) {
                    if (d.optString(k).isEmpty()) {
                        Toast.makeText(c, "Hãy điền giờ, địa điểm, người quan sát và tên thiên thể", Toast.LENGTH_LONG).show();
                        return;
                    }
                }
                // Không còn ô tên và ngày: tự đặt tên, ngày là ngày tạo nhật ký.
                d.put("ngay", ngay(cu == null ? System.currentTimeMillis() : cu.getThoiGian()));
                String ten = cu != null && !cu.getTieuDe().startsWith("Quan sát ")
                        ? cu.getTieuDe() : "Quan sát " + d.optString("thienThe");
                long luc = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
                        .parse(d.optString("ngay") + " " + d.optString("batDau")).getTime();
                JournalEntry g = new JournalEntry(cu == null ? 0 : cu.getId(), ten,
                        d.optString("ghiChu"), luc, cu == null ? null : cu.getObjectId());
                g.chiTiet = d.toString();
                g.yeuThich = cu != null && cu.yeuThich;
                luu.accept(g);
                hop.dismiss();
            } catch (Exception e) {
                Toast.makeText(c, "Không lưu được, hãy kiểm tra ngày giờ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Nhật ký cũ chưa có chi_tiet: lấy lại tiêu đề, nội dung và ngày.
    public static JSONObject doc(JournalEntry g) {
        try {
            if (g.chiTiet != null) return new JSONObject(g.chiTiet);
            return new JSONObject().put("ten", g.getTieuDe()).put("ghiChu", g.getNoiDung()).put("ngay", ngay(g.getThoiGian()));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    public static View chiTiet(Context c, JournalEntry g) {
        LinearLayout khung = cot(c);
        JSONObject d = doc(g);
        StringBuilder s = new StringBuilder(String.format(Locale.US, "Mã nhật ký: NK-%04d\n", g.getId()));
        String nhom = "";
        for (String[] t : TRUONG) {
            if (t[2].equals("h")) nhom = "\n" + t[1] + "\n";
            else if (!d.optString(t[0]).isEmpty()) {
                s.append(nhom).append(t[1]).append(": ").append(d.optString(t[0])).append('\n');
                nhom = "";
            }
        }
        khung.addView(chu(c, s.toString()));
        if (!d.optString("anh").isEmpty()) {
            ImageView a = new ImageView(c);
            a.setAdjustViewBounds(true);
            hienAnh(c, a, Uri.parse(d.optString("anh")));
            khung.addView(a);
        }
        return cuon(c, khung);
    }

    public static void chonNgay(Context c, Consumer<String> xong) {
        Calendar n = Calendar.getInstance();
        new DatePickerDialog(c, (p, y, m, d) -> xong.accept(String.format(Locale.US, "%02d/%02d/%04d", d, m + 1, y)),
                n.get(Calendar.YEAR), n.get(Calendar.MONTH), n.get(Calendar.DAY_OF_MONTH)).show();
    }

    public static String ngay(long ms) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date(ms));
    }

    private static void hienAnh(Context c, ImageView v, Uri uri) {
        try (InputStream in = c.getContentResolver().openInputStream(uri)) {
            BitmapFactory.Options op = new BitmapFactory.Options();
            op.inSampleSize = 4; // thu nhỏ để đỡ tốn bộ nhớ
            v.setImageBitmap(BitmapFactory.decodeStream(in, null, op));
        } catch (Exception e) {
            Toast.makeText(c, "Không mở được ảnh", Toast.LENGTH_SHORT).show();
        }
    }

    private static LinearLayout cot(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (24 * c.getResources().getDisplayMetrics().density);
        l.setPadding(p, 0, p, p);
        return l;
    }

    private static TextView chu(Context c, String s) {
        TextView t = new TextView(c);
        t.setText(s);
        return t;
    }

    private static ScrollView cuon(Context c, View v) {
        ScrollView s = new ScrollView(c);
        s.addView(v);
        return s;
    }
}
