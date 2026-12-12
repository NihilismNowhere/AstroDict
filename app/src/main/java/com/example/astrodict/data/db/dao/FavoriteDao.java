package com.example.astrodict.data.db.dao;

import com.example.astrodict.data.db.entity.FavoriteEntity;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FavoriteDao {
    /** Id các thiên thể yêu thích, mới thích gần nhất đứng đầu. */
    @Query("SELECT object_id FROM favorite ORDER BY them_luc DESC")
    List<String> layTatCaId();

    @Query("SELECT EXISTS(SELECT 1 FROM favorite WHERE object_id = :objectId)")
    boolean daThich(String objectId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void them(FavoriteEntity yeuThich);

    @Query("DELETE FROM favorite WHERE object_id = :objectId")
    void xoa(String objectId);

    @Query("SELECT COUNT(*) FROM favorite")
    int dem();
}
