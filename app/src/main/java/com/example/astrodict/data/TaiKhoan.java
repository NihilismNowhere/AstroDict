package com.example.astrodict.data;

import android.util.Log;

import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

// Nơi gửi yêu cầu đăng ký, đăng nhập, quên mật khẩu lên Firebase.
// Các form chỉ lo giao diện, rồi gọi sang đây.
public final class TaiKhoan {

    private static final String TAG = "TaiKhoan";
    private static final int CHO_HO_SO_GIAY = 10;

    // UID đã biết chắc là có hồ sơ trên máy chủ, để không phải hỏi lại mỗi lần mở trang.
    private static String uidDaCoHoSo;

    public interface KetThuc {
        // thongBao là câu để hiện cho người dùng, null nếu không có gì cần báo.
        void xong(boolean thanhCong, @Nullable String thongBao);
    }

    private TaiKhoan() {
    }

    public static void dangKy(String ten, String email, String matKhau, KetThuc ketThuc) {
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, matKhau)
                .addOnFailureListener(e -> ketThuc.xong(false, dichLoi(e)))
                .addOnSuccessListener(ketQua -> {
                    // Từ đây tài khoản ĐÃ có. Lỗi ở phần hồ sơ không được coi là đăng ký hỏng,
                    // nếu không người dùng bấm lại sẽ gặp "Email này đã được đăng ký".
                    FirebaseUser nguoiDung = ketQua.getUser();
                    Task<Void> luuHoSo = ghiHoSo(nguoiDung, ten);
                    Task<Void> datTen = datTenHienThi(nguoiDung, ten);

                    // Khi mất mạng, Firestore không báo lỗi mà giữ lệnh ghi để gửi sau.
                    // Vì vậy chỉ chờ tối đa 10 giây để form không bị treo.
                    Tasks.withTimeout(Tasks.whenAll(luuHoSo, datTen), CHO_HO_SO_GIAY, TimeUnit.SECONDS)
                            .addOnSuccessListener(x -> ketThuc.xong(true, "Đăng ký thành công"))
                            .addOnFailureListener(e -> {
                                Log.w(TAG, "Tài khoản đã tạo, hồ sơ chưa lưu xong", e);
                                ketThuc.xong(true, "Đã tạo tài khoản. Hồ sơ chưa lưu xong, "
                                        + "app sẽ thử lại khi mở trang Tài khoản.");
                            });
                });
    }

    public static void dangNhap(String email, String matKhau, KetThuc ketThuc) {
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, matKhau)
                .addOnSuccessListener(ketQua -> ketThuc.xong(true, null))
                .addOnFailureListener(e -> ketThuc.xong(false, dichLoi(e)));
    }

    public static void guiEmailDatLai(String email, KetThuc ketThuc) {
        // Không khẳng định email có tồn tại, vì Firebase có thể không cho biết điều đó.
        String daGui = "Nếu email này đã đăng ký, bạn sẽ nhận được thư đặt lại mật khẩu. "
                + "Hãy xem cả mục Thư rác.";
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.setLanguageCode("vi");
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(x -> ketThuc.xong(true, daGui))
                .addOnFailureListener(e -> {
                    if (e instanceof FirebaseAuthInvalidUserException) {
                        ketThuc.xong(true, daGui);
                    } else {
                        ketThuc.xong(false, dichLoi(e));
                    }
                });
    }

    // Lưu bù nếu lần đăng ký trước chưa ghi được hồ sơ. Gọi khi mở trang Tài khoản.
    // khiDoiTen chạy khi tên hiển thị vừa được khôi phục từ hồ sơ.
    public static void buHoSoNeuThieu(Runnable khiDoiTen) {
        FirebaseUser nguoiDung = FirebaseAuth.getInstance().getCurrentUser();
        if (nguoiDung == null || nguoiDung.getUid().equals(uidDaCoHoSo)) {
            return;
        }
        hoSo(nguoiDung).get(Source.SERVER)
                .addOnSuccessListener(taiLieu -> {
                    String tenAuth = nguoiDung.getDisplayName();
                    boolean thieuTen = tenAuth == null || tenAuth.isEmpty();
                    if (!taiLieu.exists()) {
                        ghiHoSo(nguoiDung, thieuTen ? nguoiDung.getEmail() : tenAuth);
                        return;
                    }
                    String tenHoSo = taiLieu.getString("name");
                    if (thieuTen && tenHoSo != null) {
                        datTenHienThi(nguoiDung, tenHoSo)
                                .addOnSuccessListener(x -> khiDoiTen.run());
                    } else if (!taiLieu.getMetadata().hasPendingWrites()) {
                        uidDaCoHoSo = nguoiDung.getUid();
                    }
                })
                .addOnFailureListener(e -> Log.w(TAG, "Chưa kiểm tra được hồ sơ", e));
    }

    private static DocumentReference hoSo(FirebaseUser nguoiDung) {
        return FirebaseFirestore.getInstance().collection("users").document(nguoiDung.getUid());
    }

    // Rules chỉ nhận đúng ba trường này, và email phải trùng với email của tài khoản.
    private static Task<Void> ghiHoSo(FirebaseUser nguoiDung, String ten) {
        Map<String, Object> duLieu = new HashMap<>();
        duLieu.put("name", ten);
        duLieu.put("email", nguoiDung.getEmail());
        duLieu.put("createdAt", FieldValue.serverTimestamp());
        return hoSo(nguoiDung).set(duLieu)
                .addOnFailureListener(e -> Log.e(TAG, "Firestore từ chối ghi hồ sơ", e));
    }

    private static Task<Void> datTenHienThi(FirebaseUser nguoiDung, String ten) {
        return nguoiDung.updateProfile(
                new UserProfileChangeRequest.Builder().setDisplayName(ten).build());
    }

    // Đổi lỗi của Firebase thành câu tiếng Việt. Chi tiết xem ở Logcat, lọc theo "TaiKhoan".
    private static String dichLoi(Exception e) {
        Log.e(TAG, "Lỗi Firebase Auth", e);
        String ma = e instanceof FirebaseAuthException
                ? ((FirebaseAuthException) e).getErrorCode() : "";
        if (ma.equals("ERROR_OPERATION_NOT_ALLOWED")
                || String.valueOf(e.getMessage()).contains("CONFIGURATION_NOT_FOUND")) {
            return "Chưa bật đăng nhập Email/Password trên Firebase Console";
        }
        if (ma.equals("ERROR_INVALID_EMAIL")) return "Email không hợp lệ";
        if (ma.equals("ERROR_USER_DISABLED")) return "Tài khoản này đã bị khóa";
        // WeakPassword là lớp con của InvalidCredentials nên phải xét trước.
        if (e instanceof FirebaseAuthWeakPasswordException) return "Mật khẩu quá yếu, hãy chọn mật khẩu khác";
        if (e instanceof FirebaseAuthUserCollisionException) return "Email này đã được đăng ký";
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) return "Email hoặc mật khẩu không đúng";
        if (e instanceof FirebaseNetworkException) return "Không có mạng, hãy thử lại";
        if (e instanceof FirebaseTooManyRequestsException) return "Thử quá nhiều lần, hãy đợi một lát";
        return "Có lỗi xảy ra, hãy thử lại";
    }
}
