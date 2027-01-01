package com.example.astrodict.ui;

import com.example.astrodict.R;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

/**
 * Thang nhiệt độ bề mặt sao: dải màu đỏ (mát) → xanh (nóng), chấm tròn đánh dấu ngôi sao này
 * và vạch nhỏ đánh dấu Mặt Trời (~5.772 K) để so sánh. Trục chia theo logarit vì nhiệt độ sao
 * trải từ ~2.000 K tới ~40.000 K.
 */
public class ThangNhietDoView extends View {
    private static final float NHIET_DO_MIN = 2000f;
    private static final float NHIET_DO_MAX = 40000f;
    private static final float NHIET_DO_MAT_TROI = 5772f;
    // Mốc màu theo lớp quang phổ M, K, G, F, A, B, O.
    private static final float[] MOC_NHIET_DO = {2400, 4400, 5600, 6800, 8500, 15000, 35000};
    private static final int[] MAU_MOC = {R.color.sao_m, R.color.sao_k, R.color.sao_g, R.color.sao_f,
            R.color.sao_a, R.color.sao_b, R.color.sao_o};

    private final Paint butDai = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint butCham = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint butChu = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF hinhDai = new RectF();
    private float nhietDo = -1;
    private int mauSao = 0xFFFFD873;

    public ThangNhietDoView(Context context) {
        this(context, null);
    }

    public ThangNhietDoView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        butChu.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        butChu.setTextSize(sp(11));
    }

    /** @param nhietDoK nhiệt độ bề mặt (K); mauSao màu chấm đánh dấu. */
    public void datNhietDo(float nhietDoK, int mauSao) {
        this.nhietDo = nhietDoK;
        this.mauSao = mauSao;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Dải màu + vạch (dp) + hai dòng chữ (sp), để chữ phóng to vẫn không đè lên nhau.
        int cao = Math.round(yChuHaiDau() + sp(4));
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(cao, MeasureSpec.EXACTLY));
    }

    // Vị trí (đường chân chữ) của hai dòng chữ: "Mặt Trời", rồi "Mát · đỏ" và "Nóng · xanh".
    private float yChuMatTroi() {
        return dp(30) + sp(11);
    }

    private float yChuHaiDau() {
        return yChuMatTroi() + sp(15);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float le = dp(10);
        float trai = getPaddingLeft() + le;
        float phai = getWidth() - getPaddingRight() - le;
        float giuaDai = dp(16);
        float caoDai = dp(10);

        int[] mau = new int[MAU_MOC.length];
        float[] viTri = new float[MAU_MOC.length];
        for (int i = 0; i < mau.length; i++) {
            mau[i] = ContextCompat.getColor(getContext(), MAU_MOC[i]);
            viTri[i] = tiLe(MOC_NHIET_DO[i]);
        }
        butDai.setShader(new LinearGradient(trai, 0, phai, 0, mau, viTri, Shader.TileMode.CLAMP));
        hinhDai.set(trai, giuaDai - caoDai / 2, phai, giuaDai + caoDai / 2);
        canvas.drawRoundRect(hinhDai, caoDai / 2, caoDai / 2, butDai);

        // Vạch Mặt Trời để so sánh.
        float xMatTroi = trai + (phai - trai) * tiLe(NHIET_DO_MAT_TROI);
        butCham.setStyle(Paint.Style.FILL);
        butCham.setColor(0xCCE9ECF5);
        canvas.drawRect(xMatTroi - dp(1), giuaDai + caoDai / 2 + dp(2), xMatTroi + dp(1),
                giuaDai + caoDai / 2 + dp(8), butCham);
        String chuMatTroi = "Mặt Trời";
        butChu.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(chuMatTroi, xMatTroi, yChuMatTroi(), butChu);

        // Hai đầu thang.
        butChu.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("Mát · đỏ", trai - le, yChuHaiDau(), butChu);
        butChu.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Nóng · xanh", phai + le, yChuHaiDau(), butChu);

        // Chấm đánh dấu ngôi sao này.
        if (nhietDo > 0) {
            float x = trai + (phai - trai) * tiLe(nhietDo);
            butCham.setColor(0x40000000);
            canvas.drawCircle(x, giuaDai + dp(1), dp(10), butCham);
            butCham.setColor(mauSao);
            canvas.drawCircle(x, giuaDai, dp(8), butCham);
            butCham.setStyle(Paint.Style.STROKE);
            butCham.setStrokeWidth(dp(2.5f));
            butCham.setColor(0xFFFFFFFF);
            canvas.drawCircle(x, giuaDai, dp(8), butCham);
            butCham.setStyle(Paint.Style.FILL);
        }
    }

    // Vị trí 0…1 trên thang logarit.
    private static float tiLe(float nhietDoK) {
        float t = Math.max(NHIET_DO_MIN, Math.min(NHIET_DO_MAX, nhietDoK));
        return (float) (Math.log(t / NHIET_DO_MIN) / Math.log(NHIET_DO_MAX / NHIET_DO_MIN));
    }

    private float dp(float giaTri) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, giaTri, getResources().getDisplayMetrics());
    }

    private float sp(float giaTri) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, giaTri, getResources().getDisplayMetrics());
    }
}
