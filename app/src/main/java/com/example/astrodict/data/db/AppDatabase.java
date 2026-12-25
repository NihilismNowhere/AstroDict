package com.example.astrodict.data.db;

import com.example.astrodict.data.db.dao.FavoriteDao;
import com.example.astrodict.data.db.dao.JournalDao;
import com.example.astrodict.data.db.dao.ThienVanDao;
import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.FavoriteEntity;
import com.example.astrodict.data.db.entity.JournalEntryEntity;
import com.example.astrodict.data.db.entity.JournalObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.data.db.entity.StarSystemEntity;

import androidx.room.Database;
import androidx.room.RoomDatabase;

/**
 * Cơ sở dữ liệu SQLite của app (file "astrodict.db"), quản lý bằng Room.
 * Đổi cấu trúc bảng thì tăng version VÀ viết thêm một Migration trong CapNhatDatabase,
 * nhờ vậy Yêu thích và Nhật ký trên máy người dùng không bị mất.
 * Không mở database trực tiếp: luôn đi qua DatabaseProvider.chay(...).
 */
@Database(entities = {
        ConstellationEntity.class,
        StarSystemEntity.class,
        StarEntity.class,
        DeepSkyObjectEntity.class,
        SolarBodyEntity.class,
        FavoriteEntity.class,
        JournalEntryEntity.class,
        JournalObjectEntity.class
}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public static final String TEN_FILE = "astrodict.db";

    public abstract ThienVanDao thienVanDao();

    public abstract FavoriteDao favoriteDao();

    public abstract JournalDao journalDao();
}
