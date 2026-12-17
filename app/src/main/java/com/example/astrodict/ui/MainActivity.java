package com.example.astrodict.ui;

import com.example.astrodict.ui.fragment.AccountFragment;
import com.example.astrodict.ui.fragment.CategoryFragment;
import com.example.astrodict.ui.fragment.FavoriteFragment;
import com.example.astrodict.ui.fragment.JournalFragment;
import com.example.astrodict.ui.fragment.KhamPhaFragment;

import com.example.astrodict.R;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        // Mỗi tab ở thanh điều hướng dưới mở một trang (Fragment) riêng.
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_category) {
                hienThiTrang(CategoryFragment.class);
            } else if (id == R.id.nav_favorite) {
                hienThiTrang(FavoriteFragment.class);
            } else if (id == R.id.nav_explore) {
                hienThiTrang(KhamPhaFragment.class);
            } else if (id == R.id.nav_journal) {
                hienThiTrang(JournalFragment.class);
            } else if (id == R.id.nav_account) {
                hienThiTrang(AccountFragment.class);
            } else {
                return false;
            }
            return true;
        });

        // Khi đang ở màn con (ví dụ "Hệ Mặt Trời") thì ẩn thanh điều hướng,
        // quay về màn Danh mục thì hiện lại.
        getSupportFragmentManager().addOnBackStackChangedListener(() -> capNhatThanhDieuHuong(bottomNav));
        capNhatThanhDieuHuong(bottomNav);

        // Nút Back ở tab Yêu thích, Khám phá, Nhật ký, Tài khoản: quay về tab Danh mục thay vì thoát app.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                boolean dangOManCon = getSupportFragmentManager().getBackStackEntryCount() > 0;
                if (!dangOManCon && bottomNav.getSelectedItemId() != R.id.nav_category) {
                    bottomNav.setSelectedItemId(R.id.nav_category);
                    return;
                }
                // Các trường hợp khác (đang ở màn con, hoặc đang ở Danh mục) giữ cách xử lý mặc định:
                // quay lại màn trước, hoặc thoát app.
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });

        // Lần đầu mở app thì vào ngay tab "Danh mục".
        // Khi xoay màn hình, Fragment cũ được Android tự khôi phục nên không thêm lại.
        if (savedInstanceState == null) {
            hienThiTrang(CategoryFragment.class);
        }
    }

    private void capNhatThanhDieuHuong(BottomNavigationView bottomNav) {
        boolean dangOManCon = getSupportFragmentManager().getBackStackEntryCount() > 0;
        bottomNav.setVisibility(dangOManCon ? View.GONE : View.VISIBLE);
    }

    private void hienThiTrang(Class<? extends Fragment> loaiTrang) {
        // Đang ở đúng trang đó rồi thì không tạo lại.
        if (loaiTrang.isInstance(getSupportFragmentManager().findFragmentById(R.id.fragment_container))) {
            return;
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, loaiTrang, null)
                .commit();
    }
}
