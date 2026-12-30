package com.ptmy.remote.control;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Number-flow style volume HUD: glass pill with animated level number and a
 * segmented cyan→emerald level bar. Shown briefly when volume keys are pressed.
 */
public class VolumeHudView extends View {

    private static final int MAX_LEVEL = 15;
    private static final int SEGMENTS = 12;

    private int level = 7;
    private String label = "VOL";
    private float digitScale = 1f;
    private ValueAnimator digitAnim;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public VolumeHudView(Context context) {
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        setAlpha(0f);
        setVisibility(INVISIBLE);
    }

    public void setLabel(String text) {
        if (text != null) label = text;
    }

    public void showLevel(int newLevel) {
        level = Math.max(0, Math.min(MAX_LEVEL, newLevel));
        setVisibility(VISIBLE);
        animate().cancel();
        setScaleX(0.94f);
        setScaleY(0.94f);
        animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(160).start();
        if (digitAnim != null) digitAnim.cancel();
        digitAnim = ValueAnimator.ofFloat(1.28f, 1f);
        digitAnim.setDuration(240);
        digitAnim.setInterpolator(new DecelerateInterpolator());
        digitAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                digitScale = (float) a.getAnimatedValue();
                invalidate();
            }
        });
        digitAnim.start();
        invalidate();
    }

    public void hideHud() {
        animate().cancel();
        animate().alpha(0f).scaleX(0.95f).scaleY(0.95f).setDuration(200)
                .withEndAction(new Runnable() {
                    public void run() { setVisibility(INVISIBLE); }
                }).start();
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w == 0 || h == 0) return;
        float r = h / 2f;
        rect.set(0, 0, w, h);

        // Glass pill background
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 0, w, h,
                Color.argb(42, 255, 255, 255), Color.argb(18, 255, 255, 255), Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, r, r, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1f));
        paint.setColor(Color.argb(46, 255, 255, 255));
        canvas.drawRoundRect(rect, r, r, paint);

        // Label
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setColor(Color.argb(160, 154, 168, 189));
        lp.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        lp.setTextSize(dp(9.5f));
        lp.setLetterSpacing(0.12f);
        canvas.drawText(label.toUpperCase(), dp(16), dp(22), lp);

        // Animated level number
        Paint np = new Paint(Paint.ANTI_ALIAS_FLAG);
        np.setColor(Color.WHITE);
        np.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        np.setTextSize(dp(24f));
        np.setTextAlign(Paint.Align.LEFT);
        canvas.save();
        canvas.scale(digitScale, digitScale, dp(20), dp(42));
        canvas.drawText(String.valueOf(level), dp(16), dp(44), np);
        canvas.restore();

        // Segmented level bar
        float barLeft = dp(60);
        float barRight = w - dp(16);
        float gap = dp(2.5f);
        float segW = (barRight - barLeft - gap * (SEGMENTS - 1)) / SEGMENTS;
        float barH = dp(8);
        float top = h / 2f - barH / 2f;
        int filled = Math.round((level / (float) MAX_LEVEL) * SEGMENTS);
        for (int i = 0; i < SEGMENTS; i++) {
            float x = barLeft + i * (segW + gap);
            Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
            if (i < filled) {
                bp.setShader(new LinearGradient(barLeft, 0, barRight, 0,
                        Color.parseColor("#22D3EE"), Color.parseColor("#10B981"), Shader.TileMode.CLAMP));
            } else {
                bp.setColor(Color.argb(36, 255, 255, 255));
            }
            canvas.drawRoundRect(new RectF(x, top, x + segW, top + barH), dp(2), dp(2), bp);
        }
    }
}
