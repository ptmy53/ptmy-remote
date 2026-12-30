package com.ptmy.remote.control;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

public class DPadView extends View {

    public interface Listener {
        void onKey(String key);
    }

    private Listener listener;
    private float cx, cy, radius;
    private String pressed = null;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public DPadView(Context context) {
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cx = w / 2f;
        cy = h / 2f;
        radius = Math.min(w, h) / 2f;
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;
        float r = radius - dp(2);

        // Base glass disc
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 0, w, h,
                Color.argb(34, 255, 255, 255), Color.argb(12, 255, 255, 255), Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1.2f));
        paint.setColor(Color.argb(50, 255, 255, 255));
        canvas.drawCircle(cx, cy, r, paint);

        // Inner hairline ring (premium bezel accent)
        paint.setStrokeWidth(dp(1.4f));
        paint.setColor(Color.argb(36, 125, 211, 252));
        canvas.drawCircle(cx, cy, r * 0.90f, paint);

        // Inner glow ring
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(radius * 0.07f);
        paint.setColor(Color.argb(28, 34, 211, 238));
        canvas.drawCircle(cx, cy, radius * 0.58f, paint);

        // Direction arrows
        float arrowR = radius * 0.66f;
        float s = radius * 0.105f;
        String[] dirs = {"up", "right", "down", "left"};
        for (int i = 0; i < 4; i++) {
            canvas.save();
            canvas.rotate(i * 90f, cx, cy);
            if (dirs[i].equals(pressed)) {
                Paint hp = new Paint(Paint.ANTI_ALIAS_FLAG);
                hp.setStyle(Paint.Style.FILL);
                hp.setColor(Color.argb(52, 94, 234, 212));
                canvas.drawCircle(cx, cy - arrowR, radius * 0.20f, hp);
            }
            Paint ap = new Paint(Paint.ANTI_ALIAS_FLAG);
            ap.setStyle(Paint.Style.STROKE);
            ap.setStrokeCap(Paint.Cap.ROUND);
            ap.setStrokeJoin(Paint.Join.ROUND);
            ap.setStrokeWidth(radius * 0.078f);
            ap.setColor(Color.WHITE);
            Path path = new Path();
            path.moveTo(cx - s, cy - arrowR + s * 0.62f);
            path.lineTo(cx, cy - arrowR - s * 0.62f);
            path.lineTo(cx + s, cy - arrowR + s * 0.62f);
            canvas.drawPath(path, ap);
            canvas.restore();
        }

        // Center OK button
        float okR = radius * 0.36f;
        boolean okPressed = "ok".equals(pressed);
        Paint ok = new Paint(Paint.ANTI_ALIAS_FLAG);
        ok.setStyle(Paint.Style.FILL);
        ok.setColor(Color.argb(90, 3, 18, 36));
        canvas.drawCircle(cx, cy + dp(3), okR, ok);
        float drawR = okPressed ? okR * 0.93f : okR;
        ok.setShader(new LinearGradient(cx - drawR, cy - drawR, cx + drawR, cy + drawR,
                Color.parseColor("#67E8F9"), Color.parseColor("#10B981"), Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, drawR, ok);
        ok.setShader(null);
        ok.setStyle(Paint.Style.STROKE);
        ok.setStrokeWidth(dp(1.5f));
        ok.setColor(Color.argb(115, 255, 255, 255));
        canvas.drawCircle(cx, cy, drawR, ok);

        Paint gl = new Paint(Paint.ANTI_ALIAS_FLAG);
        gl.setStyle(Paint.Style.FILL);
        gl.setColor(Color.argb(46, 255, 255, 255));
        canvas.drawOval(new RectF(cx - drawR * 0.55f, cy - drawR * 0.78f, cx + drawR * 0.55f, cy - drawR * 0.18f), gl);

        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(Color.WHITE);
        tp.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTextSize(okR * 0.64f);
        Paint.FontMetrics fm = tp.getFontMetrics();
        canvas.drawText("OK", cx, cy - (fm.ascent + fm.descent) / 2f, tp);

        // Soft outer halo around the OK button
        ok.setShader(null);
        ok.setStyle(Paint.Style.STROKE);
        ok.setStrokeWidth(dp(2f));
        ok.setColor(Color.argb(42, 103, 232, 249));
        canvas.drawCircle(cx, cy, okR + dp(11), ok);
    }

    private String hit(float x, float y) {
        float dx = x - cx;
        float dy = y - cy;
        double d = Math.sqrt(dx * dx + dy * dy);
        if (d > radius * 1.04f) return null;
        if (d <= radius * 0.40f) return "ok";
        if (dy < 0 && Math.abs(dy) >= Math.abs(dx)) return "up";
        if (dy >= 0 && Math.abs(dy) >= Math.abs(dx)) return "down";
        return dx < 0 ? "left" : "right";
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pressed = hit(event.getX(), event.getY());
                if (pressed != null) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE: {
                String now = hit(event.getX(), event.getY());
                if (now == null ? pressed != null : !now.equals(pressed)) {
                    pressed = now;
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                String up = hit(event.getX(), event.getY());
                String key = pressed;
                pressed = null;
                invalidate();
                if (key != null && key.equals(up) && listener != null) {
                    listener.onKey(key);
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                pressed = null;
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }
}
