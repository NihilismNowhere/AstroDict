package com.example.astrodict.data.khampha;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Gọi API của nova.astrometry.net (tài liệu: https://astrometry.net/doc/net/api.html).
 * Quy trình: đăng nhập bằng API key → tải ảnh lên → chờ submission có job → chờ job giải xong
 * → lấy danh sách thiên thể trong ảnh (annotations).
 *
 * Mọi hàm ở đây đều CHẶN (blocking) và gọi mạng, nên chỉ được gọi trên luồng nền.
 */
public class AstrometryClient {

    private static final String API = "https://nova.astrometry.net/api/";
    private static final int TIMEOUT_MS = 30_000;

    /** Lỗi do máy chủ trả về status "error" (ví dụ API key sai). */
    public static class LoiApi extends Exception {
        public LoiApi(String thongDiep) {
            super(thongDiep);
        }
    }

    /** Tâm ảnh trên bầu trời sau khi giải được. */
    public static class ToaDo {
        public final double ra;      // Xích kinh, độ
        public final double dec;     // Xích vĩ, độ
        public final double banKinh; // Bán kính vùng ảnh, độ

        ToaDo(double ra, double dec, double banKinh) {
            this.ra = ra;
            this.dec = dec;
            this.banKinh = banKinh;
        }
    }

    /** Trạng thái của job: "solving", "success", "failure" (hoặc null nếu chưa có). */
    public static final String JOB_THANH_CONG = "success";
    public static final String JOB_THAT_BAI = "failure";

    /** Đăng nhập, trả về session key dùng cho các lần gọi sau. */
    public String dangNhap(String apiKey) throws IOException, JSONException, LoiApi {
        JSONObject yeuCau = new JSONObject().put("apikey", apiKey);
        JSONObject ketQua = postForm("login", yeuCau);
        kiemTraLoi(ketQua);
        return ketQua.getString("session");
    }

    /** Tải ảnh (JPEG) lên, trả về submission id. Ảnh để chế độ riêng tư, không cho dùng thương mại. */
    public long taiAnhLen(String session, byte[] anhJpeg) throws IOException, JSONException, LoiApi {
        JSONObject yeuCau = new JSONObject()
                .put("session", session)
                .put("publicly_visible", "n")
                .put("allow_commercial_use", "n")
                .put("allow_modifications", "n");

        String ranhGioi = "----AstroDict" + UUID.randomUUID();
        HttpURLConnection ketNoi = moKetNoi("upload");
        ketNoi.setDoOutput(true);
        ketNoi.setRequestMethod("POST");
        ketNoi.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + ranhGioi);

        try (OutputStream out = ketNoi.getOutputStream()) {
            String phanJson = "--" + ranhGioi + "\r\n"
                    + "Content-Type: text/plain\r\n"
                    + "Content-Disposition: form-data; name=\"request-json\"\r\n\r\n"
                    + yeuCau + "\r\n";
            String dauFile = "--" + ranhGioi + "\r\n"
                    + "Content-Type: application/octet-stream\r\n"
                    + "Content-Disposition: form-data; name=\"file\"; filename=\"anh.jpg\"\r\n\r\n";
            out.write(phanJson.getBytes(StandardCharsets.UTF_8));
            out.write(dauFile.getBytes(StandardCharsets.UTF_8));
            out.write(anhJpeg);
            out.write(("\r\n--" + ranhGioi + "--\r\n").getBytes(StandardCharsets.UTF_8));
        }

        JSONObject ketQua = docJson(ketNoi);
        kiemTraLoi(ketQua);
        return ketQua.getLong("subid");
    }

    /** Trả về job id đầu tiên của submission, hoặc -1 nếu máy chủ chưa xếp ảnh vào hàng giải. */
    public long layJobId(long subId) throws IOException, JSONException {
        JSONObject ketQua = get("submissions/" + subId);
        JSONArray jobs = ketQua.optJSONArray("jobs");
        if (jobs == null) {
            return -1;
        }
        for (int i = 0; i < jobs.length(); i++) {
            if (!jobs.isNull(i)) {
                return jobs.getLong(i);
            }
        }
        return -1;
    }

    public String layTrangThaiJob(long jobId) throws IOException, JSONException {
        return get("jobs/" + jobId).optString("status", null);
    }

    public ToaDo layToaDo(long jobId) throws IOException, JSONException {
        JSONObject c = get("jobs/" + jobId + "/calibration/");
        return new ToaDo(c.getDouble("ra"), c.getDouble("dec"), c.optDouble("radius", 0));
    }

    /** Danh sách thiên thể máy chủ đánh dấu được trong ảnh. */
    public List<ThienTheTrongAnh> layThienTheTrongAnh(long jobId) throws IOException, JSONException {
        JSONObject ketQua = get("jobs/" + jobId + "/annotations/");
        JSONArray ds = ketQua.optJSONArray("annotations");
        List<ThienTheTrongAnh> thienThe = new ArrayList<>();
        if (ds == null) {
            return thienThe;
        }
        for (int i = 0; i < ds.length(); i++) {
            JSONObject a = ds.getJSONObject(i);
            JSONArray tenJson = a.optJSONArray("names");
            List<String> ten = new ArrayList<>();
            if (tenJson != null) {
                for (int j = 0; j < tenJson.length(); j++) {
                    String t = tenJson.optString(j, "").trim();
                    if (!t.isEmpty()) {
                        ten.add(t);
                    }
                }
            }
            if (!ten.isEmpty()) {
                thienThe.add(new ThienTheTrongAnh(a.optString("type", ""), ten));
            }
        }
        return thienThe;
    }

    // ---------------------------------------------------------------------

    private JSONObject postForm(String duongDan, JSONObject yeuCau) throws IOException, JSONException {
        HttpURLConnection ketNoi = moKetNoi(duongDan);
        ketNoi.setDoOutput(true);
        ketNoi.setRequestMethod("POST");
        ketNoi.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        String body = "request-json=" + URLEncoder.encode(yeuCau.toString(), "UTF-8");
        try (OutputStream out = ketNoi.getOutputStream()) {
            out.write(body.getBytes(StandardCharsets.UTF_8));
        }
        return docJson(ketNoi);
    }

    private JSONObject get(String duongDan) throws IOException, JSONException {
        return docJson(moKetNoi(duongDan));
    }

    private HttpURLConnection moKetNoi(String duongDan) throws IOException {
        HttpURLConnection ketNoi = (HttpURLConnection) new URL(API + duongDan).openConnection();
        ketNoi.setConnectTimeout(TIMEOUT_MS);
        ketNoi.setReadTimeout(TIMEOUT_MS);
        ketNoi.setRequestProperty("Accept", "application/json");
        return ketNoi;
    }

    private JSONObject docJson(HttpURLConnection ketNoi) throws IOException, JSONException {
        try {
            int ma = ketNoi.getResponseCode();
            InputStream in = ma >= 400 ? ketNoi.getErrorStream() : ketNoi.getInputStream();
            if (in == null) {
                throw new IOException("Máy chủ trả về mã " + ma);
            }
            String noiDung;
            try (InputStream luong = in) {
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] dem = new byte[8192];
                int n;
                while ((n = luong.read(dem)) != -1) {
                    bo.write(dem, 0, n);
                }
                noiDung = bo.toString("UTF-8");
            }
            if (ma >= 400) {
                throw new IOException("Máy chủ trả về mã " + ma);
            }
            return new JSONObject(noiDung);
        } finally {
            ketNoi.disconnect();
        }
    }

    private static void kiemTraLoi(JSONObject ketQua) throws LoiApi {
        if ("error".equals(ketQua.optString("status"))) {
            throw new LoiApi(ketQua.optString("errormessage", "Lỗi không rõ từ máy chủ"));
        }
    }
}
