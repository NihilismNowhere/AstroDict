package com.example.astrodict.data.db.dao;

import com.example.astrodict.data.db.entity.ConstellationEntity;
import com.example.astrodict.data.db.entity.DeepSkyObjectEntity;
import com.example.astrodict.data.db.entity.SolarBodyEntity;
import com.example.astrodict.data.db.entity.StarEntity;
import com.example.astrodict.data.db.entity.StarSystemEntity;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/** Truy vấn dữ liệu thiên văn (chỉ đọc khi app chạy; ghi chỉ dùng lúc nạp dữ liệu mẫu). */
@Dao
public interface ThienVanDao {

    // ----- Đọc cho 4 danh mục -----

    /**
     * Hệ Mặt Trời: gần Mặt Trời trước, xa sau; chưa có khoảng cách thì xếp cuối.
     * Vệ tinh cũng hiện: khoảng cách của nó bằng hành tinh mẹ và thu_tu lớn hơn nên đứng ngay sau hành tinh đó.
     */
    @Query("SELECT * FROM solar_body "
            + "ORDER BY khoang_cach_au IS NULL, khoang_cach_au, thu_tu")
    List<SolarBodyEntity> layThienTheHeMatTroi();

    /** Sao và hệ sao: chỉ các sao đại diện (la_sao_chinh = 1). */
    @Query("SELECT * FROM star WHERE la_sao_chinh = 1 ORDER BY thu_tu")
    List<StarEntity> layCacSaoChinh();

    @Query("SELECT * FROM deep_sky_object ORDER BY thu_tu")
    List<DeepSkyObjectEntity> layThienTheSau();

    @Query("SELECT * FROM constellation ORDER BY thu_tu")
    List<ConstellationEntity> layChomSao();

    // ----- Đọc phụ cho trang chi tiết -----

    /** Mọi sao cùng một hệ, sao chính đứng đầu. */
    @Query("SELECT * FROM star WHERE system_id = :heSaoId ORDER BY la_sao_chinh DESC, thu_tu")
    List<StarEntity> layThanhPhanHeSao(String heSaoId);

    @Query("SELECT * FROM star_system WHERE id = :id")
    StarSystemEntity layHeSao(String id);

    /** Các sao chính của một chòm sao, sao sáng (cấp sao nhỏ) đứng trước. */
    @Query("SELECT * FROM star WHERE constellation_id = :chomSaoId AND la_sao_chinh = 1 "
            + "ORDER BY cap_sao_bieu_kien IS NULL, cap_sao_bieu_kien")
    List<StarEntity> laySaoCuaChomSao(String chomSaoId);

    @Query("SELECT COUNT(*) FROM deep_sky_object WHERE constellation_id = :chomSaoId")
    int demThienTheSauCuaChomSao(String chomSaoId);

    @Query("SELECT COUNT(*) FROM solar_body")
    int demThienTheHeMatTroi();

    // ----- Nạp dữ liệu mẫu -----

    @Insert
    void themChomSao(List<ConstellationEntity> ds);

    @Insert
    void themHeSao(List<StarSystemEntity> ds);

    @Insert
    void themSao(List<StarEntity> ds);

    @Insert
    void themThienTheSau(List<DeepSkyObjectEntity> ds);

    @Insert
    void themThienTheHeMatTroi(List<SolarBodyEntity> ds);

    @Query("DELETE FROM solar_body")
    void xoaThienTheHeMatTroi();

    @Query("DELETE FROM star")
    void xoaSao();

    @Query("DELETE FROM deep_sky_object")
    void xoaThienTheSau();

    @Query("DELETE FROM star_system")
    void xoaHeSao();

    @Query("DELETE FROM constellation")
    void xoaChomSao();
}
