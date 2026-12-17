package com.example.astrodict.ui.khampha;

import com.example.astrodict.BuildConfig;
import com.example.astrodict.data.CelestialRepository;
import com.example.astrodict.data.khampha.AstrometryClient;
import com.example.astrodict.data.khampha.DoiChieuTen;
import com.example.astrodict.data.khampha.ThienTheTrongAnh;
import com.example.astrodict.model.CelestialObject;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Giữ ảnh đã chọn và tiến trình nhận diện của tab "Khám phá".
 * Fragment lấy ViewModel này theo Activity, nên khi người dùng chuyển sang tab khác rồi quay lại
 * (hoặc xoay màn hình) thì việc nhận diện vẫn tiếp tục và kết quả không mất.
 */
public class KhamPhaViewModel extends AndroidViewModel {

    private static final String TAG = "KhamPha";
    /** Cạnh dài nhất của ảnh gửi đi. Ảnh điện thoại 12 MP thu nhỏ còn ~1 MB, đủ để giải. */
    private static final int CANH_TOI_DA = 1600;
    private static final long CHO_GIUA_CAC_LAN_HOI_MS = 5_000;
    /** Quá thời gian này mà chưa giải xong thì dừng. */
    private static final long THOI_GIAN_TOI_DA_MS = 10 * 60_000;

    public enum Buoc {
        CHUA_CHON_ANH,
        DANG_DOC_ANH,
        SAN_SANG,
        DANG_GUI,
        DANG_CHO_XEP_HANG,
        DANG_GIAI,
        THANH_CONG,
        THAT_BAI
    }

    /** Ảnh chụp toàn bộ trạng thái màn hình tại một thời điểm. */
    public static class TrangThai {
        public final Buoc buoc;
        public final String thongDiep;
        public final List<ThienTheTrongAnh> ketQua;
        public final int soSaoKhac;

        TrangThai(Buoc buoc, String thongDiep, List<ThienTheTrongAnh> ketQua, int soSaoKhac) {
            this.buoc = buoc;
            this.thongDiep = thongDiep;
            this.ketQua = ketQua;
            this.soSaoKhac = soSaoKhac;
        }

        static TrangThai cua(Buoc buoc, String thongDiep) {
            return new TrangThai(buoc, thongDiep, new ArrayList<>(), 0);
        }

        public boolean dangChay() {
            return buoc == Buoc.DANG_DOC_ANH || buoc == Buoc.DANG_GUI
                    || buoc == Buoc.DANG_CHO_XEP_HANG || buoc == Buoc.DANG_GIAI;
        }
    }

    private final ExecutorService luongNen = Executors.newSingleThreadExecutor();
    private final Handler luongChinh = new Handler(Looper.getMainLooper());
    private final AstrometryClient client = new AstrometryClient();

    private final MutableLiveData<TrangThai> trangThai = new MutableLiveData<>(
            TrangThai.cua(Buoc.CHUA_CHON_ANH, "Chọn một ảnh chụp bầu trời sao để bắt đầu."));
    private final MutableLiveData<Bitmap> anhXemTruoc = new MutableLiveData<>();

    private Future<?> viecDangChay;
    /** Tăng mỗi lần bắt đầu/hủy, để kết quả của lần chạy cũ không ghi đè lần mới. */
    private volatile int lanChay = 0;

    public KhamPhaViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<TrangThai> getTrangThai() {
        return trangThai;
    }

    public LiveData<Bitmap> getAnhXemTruoc() {
        return anhXemTruoc;
    }

    public static boolean daCoApiKey() {
        return !BuildConfig.ASTROMETRY_API_KEY.trim().isEmpty();
    }

    /** Đọc và thu nhỏ ảnh người dùng vừa chọn. */
    public void chonAnh(Uri uri) {
        int lan = batDauLanMoi();
        trangThai.setValue(TrangThai.cua(Buoc.DANG_DOC_ANH, "Đang đọc ảnh…"));
        viecDangChay = luongNen.submit(() -> {
            try {
                Bitmap anh = docAnhThuNho(uri);
                capNhat(lan, () -> {
                    anhXemTruoc.setValue(anh);
                    trangThai.setValue(TrangThai.cua(Buoc.SAN_SANG,
                            "Ảnh " + anh.getWidth() + "×" + anh.getHeight() + " đã sẵn sàng. Bấm \"Nhận diện\"."));
                });
            } catch (IOException | RuntimeException e) {
                Log.w(TAG, "Không đọc được ảnh", e);
                capNhat(lan, () -> {
                    anhXemTruoc.setValue(null);
                    trangThai.setValue(TrangThai.cua(Buoc.CHUA_CHON_ANH,
                            "Không đọc được ảnh này. Hãy chọn ảnh JPG hoặc PNG khác."));
                });
            }
        });
    }

    public void nhanDien() {
        Bitmap anh = anhXemTruoc.getValue();
        if (anh == null) {
            return;
        }
        if (!daCoApiKey()) {
            trangThai.setValue(TrangThai.cua(Buoc.THAT_BAI,
                    "Chưa cấu hình API key của astrometry.net. Thêm dòng ASTROMETRY_API_KEY=... vào "
                            + "file local.properties rồi build lại app."));
            return;
        }
        int lan = batDauLanMoi();
        trangThai.setValue(TrangThai.cua(Buoc.DANG_GUI, "Đang gửi ảnh lên astrometry.net…"));
        viecDangChay = luongNen.submit(() -> chayNhanDien(lan, anh));
    }

    public void huy() {
        int lan = batDauLanMoi();
        boolean coAnh = anhXemTruoc.getValue() != null;
        capNhat(lan, () -> trangThai.setValue(coAnh
                ? TrangThai.cua(Buoc.SAN_SANG, "Đã hủy. Bấm \"Nhận diện\" để thử lại.")
                : TrangThai.cua(Buoc.CHUA_CHON_ANH, "Chọn một ảnh chụp bầu trời sao để bắt đầu.")));
    }

    // Chạy trên luồng nền.
    private void chayNhanDien(int lan, Bitmap anh) {
        try {
            byte[] jpeg = nenJpeg(anh);
            String session = client.dangNhap(BuildConfig.ASTROMETRY_API_KEY.trim());
            if (daBiHuy(lan)) return;
            long subId = client.taiAnhLen(session, jpeg);
            Log.i(TAG, "Đã gửi ảnh, submission " + subId);

            capNhat(lan, () -> trangThai.setValue(TrangThai.cua(Buoc.DANG_CHO_XEP_HANG,
                    "Đã gửi ảnh. Đang chờ máy chủ xếp hàng xử lý…")));
            long batDau = System.currentTimeMillis();

            long jobId = -1;
            while (jobId < 0) {
                if (!cho(lan, batDau)) return;
                jobId = client.layJobId(subId);
            }

            capNhat(lan, () -> trangThai.setValue(TrangThai.cua(Buoc.DANG_GIAI,
                    "Máy chủ đang dò vị trí ảnh trên bầu trời. Thường mất 1–5 phút…")));

            String ketQuaJob = null;
            while (!AstrometryClient.JOB_THANH_CONG.equals(ketQuaJob)
                    && !AstrometryClient.JOB_THAT_BAI.equals(ketQuaJob)) {
                if (!cho(lan, batDau)) return;
                ketQuaJob = client.layTrangThaiJob(jobId);
            }

            if (AstrometryClient.JOB_THAT_BAI.equals(ketQuaJob)) {
                baoLoi(lan, "Không nhận diện được ảnh này. Ảnh cần chụp trời đêm, thấy rõ ít nhất "
                        + "khoảng 10 ngôi sao, không bị mờ nhòe, ít cây cối/nhà cửa che khuất.");
                return;
            }

            AstrometryClient.ToaDo toaDo = client.layToaDo(jobId);
            List<ThienTheTrongAnh> tatCa = client.layThienTheTrongAnh(jobId);
            List<ThienTheTrongAnh> coTen = new ArrayList<>();
            int soSaoKhac = 0;
            for (ThienTheTrongAnh t : tatCa) {
                if (t.laSaoChiCoSoHieu()) {
                    soSaoKhac++;
                } else {
                    coTen.add(t);
                }
            }
            int soKhac = soSaoKhac;
            String moTa = String.format(Locale.US,
                    "Tâm ảnh: RA %.2f°, Dec %+.2f° · bán kính %.2f°", toaDo.ra, toaDo.dec, toaDo.banKinh);
            capNhat(lan, () -> doiChieuVaHienThi(lan, coTen, soKhac, moTa));
        } catch (AstrometryClient.LoiApi e) {
            Log.w(TAG, "astrometry.net báo lỗi", e);
            String chiTiet = e.getMessage() == null ? "" : e.getMessage();
            baoLoi(lan, chiTiet.toLowerCase(Locale.ROOT).contains("apikey")
                    ? "API key không hợp lệ. Kiểm tra lại ASTROMETRY_API_KEY trong local.properties."
                    : "astrometry.net báo lỗi: " + chiTiet);
        } catch (IOException e) {
            Log.w(TAG, "Lỗi mạng", e);
            baoLoi(lan, "Không kết nối được astrometry.net. Kiểm tra Internet rồi thử lại.");
        } catch (Exception e) {
            Log.e(TAG, "Lỗi khi nhận diện", e);
            baoLoi(lan, "Có lỗi khi đọc kết quả từ máy chủ. Thử lại sau.");
        }
    }

    // Chạy trên main thread: tra từ điển để biết thiên thể nào đã có trang chi tiết.
    private void doiChieuVaHienThi(int lan, List<ThienTheTrongAnh> ketQua, int soSaoKhac, String moTa) {
        CelestialRepository.taiTatCa(new CelestialRepository.Callback() {
            @Override
            public void onLoaded(List<CelestialObject> tuDien) {
                Map<String, CelestialObject> bang = DoiChieuTen.taoBangTra(tuDien);
                for (ThienTheTrongAnh t : ketQua) {
                    t.setTrongTuDien(DoiChieuTen.timTrongTuDien(bang, t.getTen()));
                }
                hienThi();
            }

            @Override
            public void onError(Exception exception) {
                hienThi(); // Vẫn hiện kết quả, chỉ là không liên kết được với từ điển.
            }

            private void hienThi() {
                if (lan != lanChay) return;
                String thongDiep = ketQua.isEmpty() && soSaoKhac == 0
                        ? "Đã xác định được vùng trời nhưng không có thiên thể nào có tên trong ảnh.\n" + moTa
                        : "Tìm thấy " + ketQua.size() + " thiên thể có tên"
                        + (soSaoKhac > 0 ? " và " + soSaoKhac + " sao chỉ có số hiệu danh mục" : "") + ".\n" + moTa;
                trangThai.setValue(new TrangThai(Buoc.THANH_CONG, thongDiep, ketQua, soSaoKhac));
            }
        });
    }

    /** Ngủ một nhịp. Trả về false nếu đã bị hủy hoặc quá thời gian (khi đó đã báo lỗi). */
    private boolean cho(int lan, long batDau) {
        try {
            Thread.sleep(CHO_GIUA_CAC_LAN_HOI_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
        if (daBiHuy(lan)) {
            return false;
        }
        if (System.currentTimeMillis() - batDau > THOI_GIAN_TOI_DA_MS) {
            baoLoi(lan, "Máy chủ xử lý quá lâu (hơn 10 phút). Có thể astrometry.net đang quá tải, thử lại sau.");
            return false;
        }
        return true;
    }

    private boolean daBiHuy(int lan) {
        return lan != lanChay || Thread.currentThread().isInterrupted();
    }

    private void baoLoi(int lan, String thongDiep) {
        capNhat(lan, () -> trangThai.setValue(TrangThai.cua(Buoc.THAT_BAI, thongDiep)));
    }

    /** Chỉ cập nhật giao diện nếu đây vẫn là lần chạy mới nhất. */
    private void capNhat(int lan, Runnable viec) {
        luongChinh.post(() -> {
            if (lan == lanChay) {
                viec.run();
            }
        });
    }

    private int batDauLanMoi() {
        if (viecDangChay != null) {
            viecDangChay.cancel(true);
        }
        return ++lanChay;
    }

    private Bitmap docAnhThuNho(Uri uri) throws IOException {
        BitmapFactory.Options kichThuoc = new BitmapFactory.Options();
        kichThuoc.inJustDecodeBounds = true;
        try (InputStream in = getApplication().getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, kichThuoc);
        }
        if (kichThuoc.outWidth <= 0 || kichThuoc.outHeight <= 0) {
            throw new IOException("Không phải ảnh");
        }
        // Giảm theo lũy thừa của 2 cho nhẹ bộ nhớ, sau đó thu nhỏ chính xác về CANH_TOI_DA.
        int heSo = 1;
        while (Math.max(kichThuoc.outWidth, kichThuoc.outHeight) / (heSo * 2) >= CANH_TOI_DA) {
            heSo *= 2;
        }
        BitmapFactory.Options doc = new BitmapFactory.Options();
        doc.inSampleSize = heSo;
        Bitmap anh;
        try (InputStream in = getApplication().getContentResolver().openInputStream(uri)) {
            anh = BitmapFactory.decodeStream(in, null, doc);
        }
        if (anh == null) {
            throw new IOException("Không giải mã được ảnh");
        }
        int canhDai = Math.max(anh.getWidth(), anh.getHeight());
        if (canhDai > CANH_TOI_DA) {
            float tiLe = (float) CANH_TOI_DA / canhDai;
            Bitmap nho = Bitmap.createScaledBitmap(anh, Math.round(anh.getWidth() * tiLe),
                    Math.round(anh.getHeight() * tiLe), true);
            if (nho != anh) {
                anh.recycle();
            }
            anh = nho;
        }
        return anh;
    }

    private static byte[] nenJpeg(Bitmap anh) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        anh.compress(Bitmap.CompressFormat.JPEG, 92, out);
        return out.toByteArray();
    }

    @Override
    protected void onCleared() {
        lanChay++;
        luongNen.shutdownNow();
    }
}
