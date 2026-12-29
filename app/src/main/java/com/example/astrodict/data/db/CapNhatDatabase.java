package com.example.astrodict.data.db;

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
            db.execSQL("ALTER TABLE journal_entry ADD COLUMN ngay_quan_sat TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE journal_entry ADD COLUMN anh_uri TEXT");
            db.execSQL("UPDATE journal_entry SET ngay_quan_sat = COALESCE(strftime('%d/%m/%Y', thoi_gian / 1000, 'unixepoch', 'localtime'), '') WHERE ngay_quan_sat = ''");
            // Tạo lại bảng nối để bảo đảm khóa ngoại xóa dây chuyền đúng như Entity.
            db.execSQL("CREATE TABLE IF NOT EXISTS journal_object_new (entry_id INTEGER NOT NULL, object_id TEXT NOT NULL, PRIMARY KEY(entry_id, object_id), FOREIGN KEY(entry_id) REFERENCES journal_entry(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("INSERT OR IGNORE INTO journal_object_new(entry_id, object_id) SELECT entry_id, object_id FROM journal_object");
            db.execSQL("DROP TABLE journal_object");
            db.execSQL("ALTER TABLE journal_object_new RENAME TO journal_object");
        }
    };
}
