package com.medicare.hospital.services;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.medicare.hospital.R;

/**
 * Lightweight skeleton shimmer loading placeholder with no external dependency.
 */
public class ShimmerLayout extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private LinearGradient gradient;
    private float translateX = 0f;
    private ValueAnimator animator;

    public ShimmerLayout(Context context) { super(context); }
    public ShimmerLayout(Context context, @Nullable AttributeSet attrs) { super(context, attrs); }
    public ShimmerLayout(Context context, @Nullable AttributeSet attrs, int defStyle) { super(context, attrs, defStyle); }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0) {
            int base = ContextCompat.getColor(getContext(), R.color.shimmer_base);
            int highlight = ContextCompat.getColor(getContext(), R.color.shimmer_highlight);
            gradient = new LinearGradient(0, 0, w * 0.6f, 0,
                    new int[]{base, highlight, base},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            paint.setShader(gradient);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnim();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    private void startAnim() {
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(-1f, 2f);
        animator.setDuration(1100);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            translateX = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (gradient == null) return;
        matrix.setTranslate(translateX * getWidth(), 0);
        gradient.setLocalMatrix(matrix);
        float r = 12f * getResources().getDisplayMetrics().density;
        canvas.drawRoundRect(new RectF(0, 0, getWidth(), getHeight()), r, r, paint);
    }
}
