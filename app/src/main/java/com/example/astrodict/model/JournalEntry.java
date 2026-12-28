package com.example.astrodict.model;

import androidx.annotation.Nullable;

// Một ghi chép trong tab Nhật ký.
public class JournalEntry {
    private final long id;         // Khóa trong bảng journal_entry, dùng khi sửa / xóa.
    private final String tieuDe;
    private final String noiDung;
    private final long thoiGian;   // Thời điểm tạo, tính bằng mili giây (System.currentTimeMillis()).
    @Nullable
    private final String objectId; // Id thiên thể mà ghi chép nói tới (để dành cho sau này).

    public JournalEntry(long id, String tieuDe, String noiDung, long thoiGian, @Nullable String objectId) {
        this.id = id;
        this.tieuDe = tieuDe;
        this.noiDung = noiDung;
        this.thoiGian = thoiGian;
        this.objectId = objectId;
    }

    public String chiTiet;
    public boolean yeuThich;

    public long getId() {
        return id;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public long getThoiGian() {
        return thoiGian;
    }

    @Nullable
    public String getObjectId() {
        return objectId;
    }
}
