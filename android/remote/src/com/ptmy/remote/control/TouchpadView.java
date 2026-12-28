package com.ptmy.remote.control;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

public class TouchpadView extends View {

    public interface Listener {
        void onMove(int dx, int dy);
        void onClick();
    }

    private Listener listener;
    private String hint = "";
    private float downX, downY, lastX, lastY;
    private boolean moved;
    private float rippleX = -1, rippleY = -1;
    private long rippleStart = 0;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public TouchpadView(Context context) {
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void setHint(String text) {
        this.hint = text == null ? "" : text;
        invalidate();
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float r = dp(26);
        rect.set(dp(1), dp(1), w - dp(1), h - dp(1));

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 0, w, h,
                Color.argb(30, 255, 255, 255), Color.argb(10, 255, 255, 255), Shader.TileMode.CLAMP));
        canvas.drawRoundRect(rect, r, r, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.2f));
        paint.setColor(Color.argb(48, 255, 255, 255));
        canvas.drawRoundRect(rect, r, r, paint);

        // Touch glyph
        float cx = w / 2f;
        float cy = h / 2f - dp(18);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2f));
        paint.setColor(Color.argb(55, 255, 255, 255));
        canvas.drawCircle(cx, cy, dp(22), paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.argb(48, 94, 234, 212));
        canvas.drawCircle(cx, cy, dp(9), paint);

        if (!hint.isEmpty()) {
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setColor(Color.argb(110, 255, 255, 255));
            tp.setTextAlign(Paint.Align.CENTER);
            tp.setTextSize(dp(13));
            canvas.drawText(hint, cx, h / 2f + dp(26), tp);
        }

        // Tap ripple
        if (rippleStart > 0) {
            long elapsed = System.currentTimeMillis() - rippleStart;
            if (elapsed < 420) {
                float t = elapsed / 420f;
                float rr = dp(18) + dp(46) * t;
                Paint rp = new Paint(Paint.ANTI_ALIAS_FLAG);
                rp.setStyle(Paint.Style.STROKE);
                rp.setStrokeWidth(dp(2.2f));
                rp.setColor(Color.argb((int) (200 * (1f - t)), 34, 211, 238));
                canvas.drawCircle(rippleX, rippleY, rr, rp);
                postInvalidateOnAnimation();
            } else {
                rippleStart = 0;
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = x;
                downY = y;
                lastX = x;
                lastY = y;
                moved = false;
                return true;
            case MotionEvent.ACTION_MOVE: {
                if (!moved && (Math.abs(x - downX) > dp(6) || Math.abs(y - downY) > dp(6))) {
                    moved = true;
                }
                if (moved) {
                    float dx = x - lastX;
                    float dy = y - lastY;
                    if (Math.abs(dx) >= 1f || Math.abs(dy) >= 1f) {
                        if (listener != null) listener.onMove(Math.round(dx * 2f), Math.round(dy * 2f));
                        lastX = x;
                        lastY = y;
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
                if (!moved) {
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    rippleX = x;
                    rippleY = y;
                    rippleStart = System.currentTimeMillis();
                    invalidate();
                    if (listener != null) listener.onClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                moved = false;
                return true;
        }
        return super.onTouchEvent(event);
    }
}
