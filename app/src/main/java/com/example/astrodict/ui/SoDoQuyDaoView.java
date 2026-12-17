package com.example.astrodict.ui;

import com.example.astrodict.R;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * Sơ đồ quỹ đạo nhỏ ở cuối thẻ "Hệ sao": sao chính ở giữa, các sao còn lại trên các vòng quỹ đạo
 * lồng nhau. Chỉ là sơ đồ minh họa thứ tự, không theo tỉ lệ khoảng cách hay kích thước.
 */
public class SoDoQuyDaoView extends View {
    private final Paint butQuyDao = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint butSao = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint butChu = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF hinhElip = new RectF();
    private final List<String> tenSao = new ArrayList<>();
    private int[] mauSao = new int[0];

    // Góc đặt từng sao đồng hành trên quỹ đạo của nó (độ), rải đều cho dễ đọc nhãn.
    private static final float[] GOC = {-25, 200, 55, 145, -70, 250};

    public SoDoQuyDaoView(Context context) {
        this(context, null);
    }

    public SoDoQuyDaoView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        butQuyDao.setStyle(Paint.Style.STROKE);
        butQuyDao.setStrokeWidth(dp(1));
        butQuyDao.setColor(0x738E9BFF);
        butQuyDao.setPathEffect(new DashPathEffect(new float[]{dp(4), dp(4)}, 0));
        butChu.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        butChu.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11,
                getResources().getDisplayMetrics()));
        butChu.setTextAlign(Paint.Align.CENTER);
    }

    /** @param ten tên từng sao (sao chính trước); mau màu tương ứng. Hai mảng cùng độ dài. */
    public void datHeSao(List<String> ten, int[] mau) {
        tenSao.clear();
        tenSao.addAll(ten);
        mauSao = mau.clone();
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(Math.round(dp(190)), MeasureSpec.EXACTLY));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int soSao = Math.min(mauSao.length, 7);
        if (soSao == 0) {
            return;
        }
        float cx = getWidth() / 2f;
        float cy = dp(88);
        float rxMax = Math.min(getWidth() / 2f - dp(36), dp(150));
        int soQuyDao = soSao - 1;

        // Quỹ đạo: elip lồng nhau, dẹt để trông như nhìn nghiêng.
        for (int i = 1; i <= soQuyDao; i++) {
            float rx = rxMax * i / soQuyDao;
            float ry = rx * 0.42f;
            hinhElip.set(cx - rx, cy - ry, cx + rx, cy + ry);
            canvas.drawOval(hinhElip, butQuyDao);
        }

        // Sao chính ở giữa.
        veSao(canvas, cx, cy, dp(11), mauSao[0], ten(0), true);

        // Các sao đồng hành, mỗi sao trên một vòng.
        for (int i = 1; i < soSao; i++) {
            float rx = rxMax * i / soQuyDao;
            float ry = rx * 0.42f;
            double goc = Math.toRadians(GOC[(i - 1) % GOC.length]);
            float x = cx + (float) (rx * Math.cos(goc));
            float y = cy + (float) (ry * Math.sin(goc));
            veSao(canvas, x, y, dp(7), mauSao[i], ten(i), false);
        }
    }

    private String ten(int i) {
        return i < tenSao.size() ? tenSao.get(i) : "";
    }

    private void veSao(Canvas canvas, float x, float y, float r, int mau, String ten, boolean chinh) {
        butSao.setColor(mau);
        butSao.setAlpha(40);
        canvas.drawCircle(x, y, r * 2f, butSao);
        butSao.setAlpha(80);
        canvas.drawCircle(x, y, r * 1.4f, butSao);
        butSao.setAlpha(255);
        canvas.drawCircle(x, y, r, butSao);
        butChu.setFakeBoldText(chinh);
        butChu.setColor(ContextCompat.getColor(getContext(), chinh ? R.color.text_primary : R.color.text_secondary));
        canvas.drawText(ten, x, y + r * 2f + dp(10), butChu);
    }

    private float dp(float giaTri) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, giaTri, getResources().getDisplayMetrics());
    }
}
