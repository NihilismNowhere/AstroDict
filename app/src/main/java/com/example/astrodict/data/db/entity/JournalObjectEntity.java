package com.example.astrodict.data.db.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;

/**
 * Bảng journal_object: nối một ghi chép với NHIỀU thiên thể đã quan sát được.
 * Một dòng = "ghi chép entry_id có thấy thiên thể object_id".
 * Bảng được tạo sẵn cho tính năng sau này; tab Nhật ký hiện chưa đọc/ghi bảng này.
 */
@Entity(tableName = "journal_object",
        primaryKeys = {"entry_id", "object_id"},
        foreignKeys = @ForeignKey(entity = JournalEntryEntity.class, parentColumns = "id",
                childColumns = "entry_id", onDelete = ForeignKey.CASCADE))
public class JournalObjectEntity {
    @ColumnInfo(name = "entry_id")
    public long entryId;

    /** Id thiên thể (của bảng nào cũng được), ví dụ "sirius" hoặc "chom_orion". */
    @NonNull
    @ColumnInfo(name = "object_id")
    public String objectId = "";
}
