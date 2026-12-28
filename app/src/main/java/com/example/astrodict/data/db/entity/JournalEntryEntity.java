package com.example.astrodict.data.db.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Bảng journal_entry: một ghi chép trong tab Nhật ký. */
@Entity(tableName = "journal_entry", indices = @Index("object_id"))
public class JournalEntryEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "tieu_de")
    public String tieuDe;

    @ColumnInfo(name = "noi_dung")
    public String noiDung;

    /** Thời điểm tạo (mili giây, System.currentTimeMillis()). */
    @ColumnInfo(name = "thoi_gian")
    public long thoiGian;

    /** Id thiên thể mà ghi chép nói tới (để dành cho sau này), có thể null. */
    @ColumnInfo(name = "object_id")
    public String objectId;

    @ColumnInfo(name = "chi_tiet")
    public String chiTiet; // JSON các trường của form

    @ColumnInfo(name = "yeu_thich")
    public boolean yeuThich;
}
