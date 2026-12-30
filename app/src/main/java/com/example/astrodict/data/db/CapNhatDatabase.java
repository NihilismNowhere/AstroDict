package com.example.astrodict.data.db;

import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * Các bước nâng cấp cấu trúc database trên máy đã cài app từ trước.
 * Mỗi Migration chỉ THÊM cột/bảng nên Yêu thích và Nhật ký được giữ nguyên.
 * Tên cột và kiểu dữ liệu ở đây phải khớp với các lớp Entity, nếu không Room sẽ báo lỗi khi mở app.
 */
final class CapNhatDatabase {

    private CapNhatDatabase() {
    }

    static final Migration TU_1_LEN_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            // Chòm sao: câu chuyện, vị trí, diện tích...
            db.execSQL("ALTER TABLE constellation ADD COLUMN sao_sang_nhat_id TEXT");
            db.execSQL("ALTER TABLE constellation ADD COLUMN do_cao_ha_noi INTEGER");
            db.execSQL("ALTER TABLE constellation ADD COLUMN dien_tich REAL");
            db.execSQL("ALTER TABLE constellation ADD COLUMN ra_do REAL");
            db.execSQL("ALTER TABLE constellation ADD COLUMN dec_do REAL");
            db.execSQL("ALTER TABLE constellation ADD COLUMN nguon_goc TEXT");
            db.execSQL("ALTER TABLE constellation ADD COLUMN cau_chuyen_tieu_de TEXT");
            db.execSQL("ALTER TABLE constellation ADD COLUMN cau_chuyen TEXT");
            db.execSQL("ALTER TABLE constellation ADD COLUMN cau_chuyen_nguon TEXT");

            // Sao: tọa độ.
            db.execSQL("ALTER TABLE star ADD COLUMN ra_do REAL");
            db.execSQL("ALTER TABLE star ADD COLUMN dec_do REAL");

            // Thiên thể sâu: mã NGC/IC, cấp sao, tọa độ.
            db.execSQL("ALTER TABLE deep_sky_object ADD COLUMN ma_ngc_ic TEXT");
            db.execSQL("ALTER TABLE deep_sky_object ADD COLUMN cap_sao_bieu_kien REAL");
            db.execSQL("ALTER TABLE deep_sky_object ADD COLUMN ra_do REAL");
            db.execSQL("ALTER TABLE deep_sky_object ADD COLUMN dec_do REAL");

            // Bảng nối ghi chép với nhiều thiên thể (để dành cho Nhật ký sau này).
            db.execSQL("CREATE TABLE IF NOT EXISTS journal_object ("
                    + "entry_id INTEGER NOT NULL, "
                    + "object_id TEXT NOT NULL, "
                    + "PRIMARY KEY(entry_id, object_id), "
                    + "FOREIGN KEY(entry_id) REFERENCES journal_entry(id) "
                    + "ON UPDATE NO ACTION ON DELETE CASCADE)");
        }
    };

    static final Migration TU_2_LEN_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            // Không ghi NOT NULL: JournalEntryEntity.ngayQuanSat cho phép null, hai bên phải khớp nhau.
            db.execSQL("ALTER TABLE journal_entry ADD COLUMN ngay_quan_sat TEXT DEFAULT ''");
            db.execSQL("ALTER TABLE journal_entry ADD COLUMN anh_uri TEXT");
            db.execSQL("UPDATE journal_entry SET ngay_quan_sat = COALESCE(strftime('%d/%m/%Y', thoi_gian / 1000, 'unixepoch', 'localtime'), '') WHERE ngay_quan_sat = ''");
            // Tạo lại bảng nối để bảo đảm khóa ngoại xóa dây chuyền đúng như Entity.
            db.execSQL("CREATE TABLE IF NOT EXISTS journal_object_new (entry_id INTEGER NOT NULL, object_id TEXT NOT NULL, PRIMARY KEY(entry_id, object_id), FOREIGN KEY(entry_id) REFERENCES journal_entry(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("INSERT OR IGNORE INTO journal_object_new(entry_id, object_id) SELECT entry_id, object_id FROM journal_object");
            db.execSQL("DROP TABLE journal_object");
            db.execSQL("ALTER TABLE journal_object_new RENAME TO journal_object");
        }
    };

    /**
     * Từng có hai bản app cùng ghi version 3 nhưng bảng journal_entry khác cột:
     * - Bản 28/12 có chi_tiet, yeu_thich và chưa có ngay_quan_sat, anh_uri.
     * - Bản 29/12 đã đúng như Entity hiện nay, không phải làm gì thêm.
     */
    static final Migration TU_3_LEN_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            if (coCot(db, "journal_entry", "ngay_quan_sat")) {
                return;
            }
            // Giữ nguyên bản gốc (có cột chi_tiet) trong một bảng riêng để không mất dữ liệu.
            db.execSQL("CREATE TABLE journal_entry_ban_28_12 AS SELECT * FROM journal_entry");

            db.execSQL("CREATE TABLE journal_entry_new ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "tieu_de TEXT, noi_dung TEXT, thoi_gian INTEGER NOT NULL, object_id TEXT, "
                    + "ngay_quan_sat TEXT DEFAULT '', anh_uri TEXT)");
            db.execSQL("INSERT INTO journal_entry_new(id, tieu_de, noi_dung, thoi_gian, object_id, ngay_quan_sat) "
                    + "SELECT id, tieu_de, noi_dung, thoi_gian, object_id, "
                    + "COALESCE(strftime('%d/%m/%Y', thoi_gian / 1000, 'unixepoch', 'localtime'), '') "
                    + "FROM journal_entry");
            db.execSQL("DROP TABLE journal_entry");
            db.execSQL("ALTER TABLE journal_entry_new RENAME TO journal_entry");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entry_object_id ON journal_entry (object_id)");
        }
    };

    private static boolean coCot(SupportSQLiteDatabase db, String bang, String tenCot) {
        try (Cursor cursor = db.query("PRAGMA table_info(" + bang + ")")) {
            int viTriTen = cursor.getColumnIndexOrThrow("name");
            while (cursor.moveToNext()) {
                if (tenCot.equals(cursor.getString(viTriTen))) {
                    return true;
                }
            }
        }
        return false;
    }
}
