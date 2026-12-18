package com.example.astrodict;

import com.example.astrodict.data.db.DatabaseProvider;

import android.app.Application;

// Chạy đầu tiên khi mở app: chuẩn bị database để CelestialRepository dùng được ở mọi màn hình.
public class AstroDictApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        DatabaseProvider.khoiTao(this);
    }
}
