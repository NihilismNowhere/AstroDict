package com.example.astrodict.model;

import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class JournalEntry {
    private final long id;
    private final String tieuDe, noiDung;
    private final long thoiGian;
    @Nullable private final String objectId;
    private final String ngayQuanSat;
    @Nullable private final String anhUri;
    private final List<String> objectIds;

    public JournalEntry(long id, String tieuDe, String noiDung, long thoiGian, @Nullable String objectId) {
        this(id, tieuDe, noiDung, thoiGian, objectId, "", null, new ArrayList<>());
    }
    public JournalEntry(long id, String tieuDe, String noiDung, long thoiGian, @Nullable String objectId, String ngayQuanSat, @Nullable String anhUri, List<String> objectIds) {
        this.id=id; this.tieuDe=tieuDe; this.noiDung=noiDung; this.thoiGian=thoiGian; this.objectId=objectId; this.ngayQuanSat=ngayQuanSat; this.anhUri=anhUri; this.objectIds=objectIds == null ? new ArrayList<>() : new ArrayList<>(objectIds);
    }
    public long getId(){return id;} public String getTieuDe(){return tieuDe;} public String getNoiDung(){return noiDung;} public long getThoiGian(){return thoiGian;} public String getObjectId(){return objectId;} public String getNgayQuanSat(){return ngayQuanSat;} public String getAnhUri(){return anhUri;} public List<String> getObjectIds(){return new ArrayList<>(objectIds);}
}
