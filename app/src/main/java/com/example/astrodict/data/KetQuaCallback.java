package com.example.astrodict.data;

/**
 * Nhận kết quả của một thao tác đọc/ghi database. Luôn được gọi trên main thread,
 * nên trong onResult được phép cập nhật giao diện.
 * Nhớ kiểm tra màn hình còn mở không (isAdded() với Fragment, isFinishing() với Activity).
 */
public interface KetQuaCallback<T> {
    void onResult(T ketQua);

    /** Mặc định chỉ bỏ qua (lỗi đã được ghi log). Ghi đè nếu muốn báo cho người dùng. */
    default void onError(Exception exception) {
    }
}
