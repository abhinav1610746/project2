package com.medicare.hospital.services;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.medicare.hospital.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive native Canvas chart view supporting BAR, LINE, and DONUT charts.
 * Features smooth entrance animation, touch selection tooltips, and light/dark mode support.
 */
public class HospitalChartView extends View {
    public enum ChartType { BAR, LINE, DONUT }

    private ChartType type = ChartType.BAR;
    private List<String> labels = new ArrayList<>();
    private List<Float> values = new ArrayList<>();
    private List<Integer> colors = new ArrayList<>();
    private String valuePrefix = "";
    private String valueSuffix = "";
    private float animProgress = 1f;
    private int selectedIndex = -1;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF chartRect = new RectF();

    private static final int[] DEFAULT_COLORS = {
            0xFF2563EB, 0xFF14B8A6, 0xFF4F46E5, 0xFF16A34A,
            0xFFF59E0B, 0xFF0284C7, 0xFFE11D48, 0xFF7C3AED
    };

    public HospitalChartView(Context context) { super(context); init(); }
    public HospitalChartView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }
    public HospitalChartView(Context context, @Nullable AttributeSet attrs, int defStyle) { super(context, attrs, defStyle); init(); }

    private void init() {
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        gridPaint.setStrokeWidth(dp(1));
    }

    public void setData(ChartType type, List<String> labels, List<Float> values,
                        @Nullable List<Integer> customColors, String prefix, String suffix) {
        this.type = type;
        this.labels = labels == null ? new ArrayList<>() : new ArrayList<>(labels);
        this.values = values == null ? new ArrayList<>() : new ArrayList<>(values);
        this.colors = customColors == null ? new ArrayList<>() : new ArrayList<>(customColors);
        this.valuePrefix = prefix == null ? "" : prefix;
        this.valueSuffix = suffix == null ? "" : suffix;
        this.selectedIndex = -1;

        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(650);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            animProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.isEmpty()) return;

        int textPrimary = ContextCompat.getColor(getContext(), R.color.text_primary);
        int textMuted = ContextCompat.getColor(getContext(), R.color.text_muted);
        int gridColor = ContextCompat.getColor(getContext(), R.color.divider);
        int surfaceColor = ContextCompat.getColor(getContext(), R.color.surface);
        gridPaint.setColor(gridColor);

        if (type == ChartType.DONUT) {
            drawDonut(canvas, textPrimary, textMuted, surfaceColor);
        } else if (type == ChartType.LINE) {
            drawLine(canvas, textPrimary, textMuted);
        } else {
            drawBars(canvas, textPrimary, textMuted);
        }
    }

    private void drawBars(Canvas canvas, int textPrimary, int textMuted) {
        float left = dp(12), right = getWidth() - dp(12);
        float top = dp(26), bottom = getHeight() - dp(30);
        float max = 1f;
        for (float v : values) max = Math.max(max, v);

        // Horizontal grid lines
        for (int i = 0; i <= 3; i++) {
            float y = top + (bottom - top) * (i / 3f);
            canvas.drawLine(left, y, right, y, gridPaint);
        }

        int n = values.size();
        float slotW = (right - left) / n;
        float barW = Math.min(dp(28), slotW * 0.56f);

        for (int i = 0; i < n; i++) {
            float v = values.get(i);
            float h = ((v / max) * (bottom - top)) * animProgress;
            float cx = left + slotW * i + slotW / 2f;
            float barLeft = cx - barW / 2f;
            float barTop = bottom - h;

            int color = getColorAt(i);
            paint.setShader(null);
            paint.setColor(selectedIndex == -1 || selectedIndex == i ? color : (color & 0x55FFFFFF));
            canvas.drawRoundRect(new RectF(barLeft, barTop, barLeft + barW, bottom), dp(6), dp(6), paint);

            // X label
            textPaint.setColor(selectedIndex == i ? textPrimary : textMuted);
            textPaint.setTextSize(sp(10));
            textPaint.setTextAlign(Paint.Align.CENTER);
            String label = i < labels.size() ? shortLabel(labels.get(i)) : "";
            canvas.drawText(label, cx, getHeight() - dp(8), textPaint);

            // Value tooltip above selected or top
            if (selectedIndex == i || n <= 6) {
                textPaint.setColor(textPrimary);
                textPaint.setTextSize(sp(selectedIndex == i ? 11 : 9.5f));
                textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
                canvas.drawText(formatVal(v), cx, Math.max(dp(14), barTop - dp(6)), textPaint);
                textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
            }
        }
    }

    private void drawLine(Canvas canvas, int textPrimary, int textMuted) {
        float left = dp(16), right = getWidth() - dp(16);
        float top = dp(28), bottom = getHeight() - dp(30);
        float max = 1f;
        for (float v : values) max = Math.max(max, v);

        for (int i = 0; i <= 3; i++) {
            float y = top + (bottom - top) * (i / 3f);
            canvas.drawLine(left, y, right, y, gridPaint);
        }

        int n = values.size();
        float step = n > 1 ? (right - left) / (n - 1) : 0;
        Path linePath = new Path();
        Path fillPath = new Path();
        int primary = getColorAt(0);

        for (int i = 0; i < n; i++) {
            float x = left + step * i;
            float y = bottom - ((values.get(i) / max) * (bottom - top)) * animProgress;
            if (i == 0) {
                linePath.moveTo(x, y);
                fillPath.moveTo(x, bottom);
                fillPath.lineTo(x, y);
            } else {
                linePath.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
            if (i == n - 1) {
                fillPath.lineTo(x, bottom);
                fillPath.close();
            }
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, top, 0, bottom,
                (primary & 0x00FFFFFF) | 0x44000000, (primary & 0x00FFFFFF), Shader.TileMode.CLAMP));
        canvas.drawPath(fillPath, paint);
        paint.setShader(null);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.6f));
        paint.setColor(primary);
        canvas.drawPath(linePath, paint);
        paint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < n; i++) {
            float x = left + step * i;
            float y = bottom - ((values.get(i) / max) * (bottom - top)) * animProgress;
            paint.setColor(primary);
            canvas.drawCircle(x, y, dp(selectedIndex == i ? 6 : 4), paint);
            paint.setColor(0xFFFFFFFF);
            canvas.drawCircle(x, y, dp(selectedIndex == i ? 3 : 2), paint);

            textPaint.setColor(selectedIndex == i ? textPrimary : textMuted);
            textPaint.setTextSize(sp(10));
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(i < labels.size() ? shortLabel(labels.get(i)) : "", x, getHeight() - dp(8), textPaint);

            if (selectedIndex == i || n <= 6) {
                textPaint.setColor(textPrimary);
                textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
                canvas.drawText(formatVal(values.get(i)), x, Math.max(dp(14), y - dp(10)), textPaint);
                textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
            }
        }
    }

    private void drawDonut(Canvas canvas, int textPrimary, int textMuted, int surfaceColor) {
        float total = 0f;
        for (float v : values) total += v;
        if (total <= 0) total = 1f;

        float size = Math.min(getWidth() * 0.46f, getHeight() - dp(18));
        float cx = size / 2f + dp(10);
        float cy = getHeight() / 2f;
        float radius = size / 2f - dp(8);
        chartRect.set(cx - radius, cy - radius, cx + radius, cy + radius);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(22));
        paint.setStrokeCap(Paint.Cap.BUTT);

        float startAngle = -90f;
        for (int i = 0; i < values.size(); i++) {
            float sweep = (values.get(i) / total) * 360f * animProgress;
            paint.setColor(getColorAt(i));
            canvas.drawArc(chartRect, startAngle, Math.max(1f, sweep - 1.5f), false, paint);
            startAngle += sweep;
        }
        paint.setStyle(Paint.Style.FILL);

        // Center total
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(textPrimary);
        textPaint.setTextSize(sp(18));
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        canvas.drawText(String.valueOf(Math.round(total)), cx, cy + dp(4), textPaint);
        textPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        textPaint.setColor(textMuted);
        textPaint.setTextSize(sp(10));
        canvas.drawText("Total", cx, cy + dp(18), textPaint);

        // Right legend
        float lx = size + dp(32);
        float ly = Math.max(dp(24), cy - (values.size() * dp(22)) / 2f);
        textPaint.setTextAlign(Paint.Align.LEFT);
        for (int i = 0; i < values.size(); i++) {
            paint.setColor(getColorAt(i));
            canvas.drawCircle(lx, ly - dp(4), dp(5), paint);
            textPaint.setColor(textPrimary);
            textPaint.setTextSize(sp(11.5f));
            String lbl = i < labels.size() ? labels.get(i) : "";
            canvas.drawText(lbl + ": " + formatVal(values.get(i)), lx + dp(12), ly, textPaint);
            ly += dp(22);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN && !values.isEmpty() && type != ChartType.DONUT) {
            float left = dp(12), right = getWidth() - dp(12);
            int idx = (int) (((event.getX() - left) / (right - left)) * values.size());
            if (idx >= 0 && idx < values.size()) {
                selectedIndex = (selectedIndex == idx) ? -1 : idx;
                invalidate();
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    private int getColorAt(int i) {
        if (i < colors.size()) return colors.get(i);
        return DEFAULT_COLORS[i % DEFAULT_COLORS.length];
    }

    private String formatVal(float v) {
        if (v >= 1000 && valuePrefix.contains("₹")) {
            return valuePrefix + String.format(java.util.Locale.US, "%.1fk", v / 1000f);
        }
        return valuePrefix + (v == (int) v ? String.valueOf((int) v) : String.format(java.util.Locale.US, "%.1f", v)) + valueSuffix;
    }

    private String shortLabel(String s) {
        return s.length() <= 6 ? s : s.substring(0, 5) + "…";
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }
    private float sp(float v) { return v * getResources().getDisplayMetrics().scaledDensity; }
}
