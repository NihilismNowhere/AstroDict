package com.example.astrodict.data;

import com.example.astrodict.data.db.DatabaseProvider;
import com.example.astrodict.data.db.entity.JournalEntryEntity;
import com.example.astrodict.model.JournalEntry;

import android.content.Context;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

// Lưu nhật ký trong bảng journal_entry (Room/SQLite) ngay trên máy.
// Mọi hàm chạy trên luồng nền và trả kết quả qua callback (có thể null) trên main thread.
// Khi có đăng nhập có thể đồng bộ thêm lên Firebase theo từng tài khoản.
public final class JournalStore {

    private JournalStore() {
    }

    // Danh sách ghi chép, mới nhất ở đầu.
    public static void getAll(Context context, KetQuaCallback<List<JournalEntry>> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> {
            List<JournalEntry> ds = new ArrayList<>();
            for (JournalEntryEntity e : db.journalDao().layTatCa()) {
                ds.add(tuEntity(e));
            }
            return ds;
        }, callback);
    }

    // Callback nhận id của ghi chép vừa tạo.
    public static void add(Context context, String tieuDe, String noiDung,
                           @Nullable KetQuaCallback<Long> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> {
            JournalEntryEntity e = new JournalEntryEntity();
            e.tieuDe = tieuDe;
            e.noiDung = noiDung;
            e.thoiGian = System.currentTimeMillis();
            return db.journalDao().them(e);
        }, callback);
    }

    // Sửa tiêu đề và nội dung của một ghi chép (giữ nguyên thời gian tạo).
    public static void update(Context context, JournalEntry ghiChep, @Nullable KetQuaCallback<Void> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> {
            JournalEntryEntity e = new JournalEntryEntity();
            e.id = ghiChep.getId();
            e.tieuDe = ghiChep.getTieuDe();
            e.noiDung = ghiChep.getNoiDung();
            e.thoiGian = ghiChep.getThoiGian();
            e.objectId = ghiChep.getObjectId();
            db.journalDao().capNhat(e);
            return null;
        }, callback);
    }

    public static void delete(Context context, long id, @Nullable KetQuaCallback<Void> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> {
            db.journalDao().xoa(id);
            return null;
        }, callback);
    }

    public static void clear(Context context, @Nullable KetQuaCallback<Void> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> {
            db.journalDao().xoaTatCa();
            return null;
        }, callback);
    }

    public static void count(Context context, KetQuaCallback<Integer> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> db.journalDao().dem(), callback);
    }

    private static JournalEntry tuEntity(JournalEntryEntity e) {
        return new JournalEntry(e.id, e.tieuDe, e.noiDung, e.thoiGian, e.objectId);
    }
}
