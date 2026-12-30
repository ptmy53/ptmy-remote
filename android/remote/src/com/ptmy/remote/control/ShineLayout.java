package com.ptmy.remote.control;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;

/**
 * LinearLayout with a Magic-UI style "shiny button" sweep: a soft diagonal light
 * band travels across the rounded surface.
 */
public class ShineLayout extends LinearLayout {

    private boolean shineEnabled = false;
    private float phase = -0.5f;
    private ValueAnimator animator;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF rect = new RectF();

    public ShineLayout(Context context) {
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setShineEnabled(boolean enabled) {
        shineEnabled = enabled;
        if (enabled) startShine();
    }

    private void startShine() {
        if (animator != null) return;
        animator = ValueAnimator.ofFloat(-0.6f, 1.6f);
        animator.setDuration(3200);
        animator.setStartDelay(700);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(ValueAnimator a) {
                phase = (float) a.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (!shineEnabled || getWidth() == 0 || getHeight() == 0) return;
        float w = getWidth();
        float h = getHeight();
        float radius = dp(24);
        rect.set(0, 0, w, h);
        clip.reset();
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        float band = w * 0.34f;
        float cx = phase * w;
        paint.setShader(new LinearGradient(cx - band, 0, cx + band, h,
                new int[]{0x00FFFFFF, 0x30FFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        canvas.restore();
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }
}
