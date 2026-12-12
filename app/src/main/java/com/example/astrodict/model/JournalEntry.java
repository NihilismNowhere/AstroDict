package com.example.astrodict.model;

// Một ghi chép trong tab Nhật ký.
public class JournalEntry {
    private final String tieuDe;
    private final String noiDung;
    private final long thoiGian; // Thời điểm tạo, tính bằng mili giây (System.currentTimeMillis()).

    public JournalEntry(String tieuDe, String noiDung, long thoiGian) {
        this.tieuDe = tieuDe;
        this.noiDung = noiDung;
        this.thoiGian = thoiGian;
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
}
