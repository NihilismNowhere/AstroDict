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

    // id = 0 là thêm mới, khác 0 là cập nhật.
    public static void save(Context context, JournalEntry g, KetQuaCallback<Void> callback) {
        DatabaseProvider.khoiTao(context);
        DatabaseProvider.chay(db -> {
            JournalEntryEntity e = new JournalEntryEntity();
            e.id = g.getId();
            e.tieuDe = g.getTieuDe();
            e.noiDung = g.getNoiDung();
            e.thoiGian = g.getThoiGian();
            e.objectId = g.getObjectId();
            e.chiTiet = g.chiTiet;
            e.yeuThich = g.yeuThich;
            if (e.id == 0) db.journalDao().them(e); else db.journalDao().capNhat(e);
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
        JournalEntry g = new JournalEntry(e.id, e.tieuDe, e.noiDung, e.thoiGian, e.objectId);
        g.chiTiet = e.chiTiet;
        g.yeuThich = e.yeuThich;
        return g;
    }
}
