package com.example.astrodict.data.db.dao;

import com.example.astrodict.data.db.entity.JournalEntryEntity;
import com.example.astrodict.data.db.entity.JournalObjectEntity;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface JournalDao {
    /** Mới nhất ở đầu. */
    @Query("SELECT * FROM journal_entry ORDER BY thoi_gian DESC, id DESC")
    List<JournalEntryEntity> layTatCa();

    /** Trả về id vừa được tạo. */
    @Insert
    long them(JournalEntryEntity ghiChep);

    @Insert
    void themNhieu(List<JournalEntryEntity> ds);

    @Insert
    void themLienKet(List<JournalObjectEntity> ds);

    @Query("SELECT object_id FROM journal_object WHERE entry_id = :entryId")
    List<String> layThienThe(long entryId);

    @Query("DELETE FROM journal_object WHERE entry_id = :entryId")
    void xoaLienKet(long entryId);

    @Update
    void capNhat(JournalEntryEntity ghiChep);

    @Query("DELETE FROM journal_entry WHERE id = :id")
    void xoa(long id);

    @Query("DELETE FROM journal_entry")
    void xoaTatCa();

    @Query("SELECT COUNT(*) FROM journal_entry")
    int dem();
}
