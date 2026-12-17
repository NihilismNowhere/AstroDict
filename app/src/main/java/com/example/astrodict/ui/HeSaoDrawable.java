package com.example.astrodict.ui;

import com.example.astrodict.R;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

/**
 * Icon hệ sao vẽ bằng code: cùng bố cục với 7 file res/drawable/ic_he_sao_1 … ic_he_sao_7,
 * nhưng mỗi chấm được tô đúng màu quang phổ của ngôi sao đó (file XML chỉ có màu mẫu).
 */
public class HeSaoDrawable extends Drawable {
    /** Bố cục trên lưới 48×48: {x, y, bán kính} cho hệ 1…7 sao (giống ic_he_sao_N.xml). */
    private static final float[][][] BO_CUC = {
            {{24, 24, 9}},
            {{18, 27, 7}, {33, 19, 5}},
            {{24, 17, 6}, {15, 31, 5}, {33, 31, 4.5f}},
            {{17, 17, 5.5f}, {32, 16, 4.5f}, {16, 32, 4.5f}, {32, 31, 4}},
            {{24, 24, 5.5f}, {24, 10, 3.6f}, {37, 20, 3.4f}, {32, 36, 3.4f}, {14, 35, 3.4f}},
            {{24, 24, 5}, {24, 10, 3.2f}, {36, 17, 3.2f}, {36, 31, 3}, {24, 38, 3}, {12, 24, 3.2f}},
            {{24, 24, 5}, {24, 10, 3}, {36, 17, 3}, {36, 31, 3}, {24, 38, 3}, {12, 31, 3}, {12, 17, 3}},
    };

    private final int[] mauSao;
    private final int kichThuoc;
    private final Paint butTo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint butVien = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF hinhElip = new RectF();

    /** @param mauSao màu từng sao, sao chính trước; độ dài 1…7 (7 = "7 sao trở lên", vẽ thêm dấu +). */
    public HeSaoDrawable(Context context, int[] mauSao) {
        this.mauSao = mauSao.length == 0 ? new int[]{ContextCompat.getColor(context, R.color.sao_g)} : mauSao;
        kichThuoc = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48,
                context.getResources().getDisplayMetrics()));
        butVien.setStyle(Paint.Style.STROKE);
        butVien.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        int soSao = Math.min(7, mauSao.length);
        float tiLe = Math.min(getBounds().width(), getBounds().height()) / 48f;
        canvas.save();
        canvas.translate(getBounds().left + (getBounds().width() - 48 * tiLe) / 2f,
                getBounds().top + (getBounds().height() - 48 * tiLe) / 2f);
        canvas.scale(tiLe, tiLe);

        // Quỹ đạo mờ phía sau (từ 2 sao trở lên).
        if (soSao >= 2) {
            butVien.setColor(0x598E9BFF); // chàm, 35%
            butVien.setStrokeWidth(1f);
            float banKinhDoc = soSao == 2 ? 13 : 17;
            hinhElip.set(5, 24 - banKinhDoc, 43, 24 + banKinhDoc);
            canvas.drawOval(hinhElip, butVien);
        }

        float[][] boCuc = BO_CUC[soSao - 1];
        for (int i = 0; i < soSao; i++) {
            veSao(canvas, boCuc[i][0], boCuc[i][1], boCuc[i][2], mauSao[i]);
        }

        if (soSao == 7) { // dấu "+": 7 sao trở lên
            butVien.setColor(0xFFE9ECF5);
            butVien.setStrokeWidth(1.6f);
            canvas.drawLine(41, 39, 46, 39, butVien);
            canvas.drawLine(43.5f, 36.5f, 43.5f, 41.5f, butVien);
        }
        canvas.restore();
    }

    // Một ngôi sao: 2 lớp quầng mờ, lõi, đốm sáng nhỏ (giống hàm glow_star khi sinh file XML).
    private void veSao(Canvas canvas, float x, float y, float r, int mau) {
        butTo.setColor(mau);
        butTo.setAlpha(26);
        canvas.drawCircle(x, y, r * 2f, butTo);
        butTo.setAlpha(56);
        canvas.drawCircle(x, y, r * 1.45f, butTo);
        butTo.setAlpha(255);
        canvas.drawCircle(x, y, r, butTo);
        butTo.setColor(0x8CFFFFFF);
        canvas.drawCircle(x - r * 0.3f, y - r * 0.3f, r * 0.38f, butTo);
    }

    @Override
    public int getIntrinsicWidth() {
        return kichThuoc;
    }

    @Override
    public int getIntrinsicHeight() {
        return kichThuoc;
    }

    @Override
    public void setAlpha(int alpha) {
        butTo.setAlpha(alpha);
        butVien.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        butTo.setColorFilter(colorFilter);
        butVien.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
