package com.example.astrodict.data.db.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Bảng favorite: một thiên thể được yêu thích. object_id là id của thiên thể ở bất kỳ bảng nào
 * (solar_body, star, deep_sky_object, constellation), nên không đặt khóa ngoại.
 */
@Entity(tableName = "favorite")
public class FavoriteEntity {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "object_id")
    public String objectId = "";

    /** Thời điểm bấm yêu thích (mili giây). */
    @ColumnInfo(name = "them_luc")
    public long themLuc;

    public FavoriteEntity() {
    }

    @Ignore
    public FavoriteEntity(@NonNull String objectId, long themLuc) {
        this.objectId = objectId;
        this.themLuc = themLuc;
    }
}
