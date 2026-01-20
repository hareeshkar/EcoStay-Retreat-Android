package com.example.ecostayretreat.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.example.ecostayretreat.R;

/**
 * EcoButton: A premium button with "magnetic" touch feedback and custom drawing.
 * Replaces standard Material buttons with a more organic, editorial feel.
 */
public class EcoButton extends AppCompatButton {

    private Paint backgroundPaint;
    private float touchScale = 1.0f;
    private static final float PRESSED_SCALE = 0.95f;

    public EcoButton(@NonNull Context context) {
        super(context);
        init();
    }

    public EcoButton(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EcoButton(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Remove default background to draw our own
        setBackground(null);
        
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setColor(ContextCompat.getColor(getContext(), R.color.button_primary_fill));
        backgroundPaint.setStyle(Paint.Style.FILL);

        // Default text settings
        setTextColor(ContextCompat.getColor(getContext(), R.color.nature_silk));
        setAllCaps(true);
        setLetterSpacing(0.1f);
        setTypeface(android.graphics.Typeface.SERIF);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Apply scale transformation for "click" effect
        float pivotX = getWidth() / 2f;
        float pivotY = getHeight() / 2f;
        
        canvas.save();
        canvas.scale(touchScale, touchScale, pivotX, pivotY);

        // Draw custom geometric background (slightly asymmetric if desired, but keeping simple distinct rect for now)
        // Using 0dp corner radius as per 'Brutalist' dimen, or could reference dimen
        canvas.drawRect(0, 0, getWidth(), getHeight(), backgroundPaint);

        super.onDraw(canvas);
        canvas.restore();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                animateScale(PRESSED_SCALE);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                animateScale(1.0f);
                break;
        }
        return super.onTouchEvent(event);
    }

    private void animateScale(float targetScale) {
        animate().scaleX(targetScale).scaleY(targetScale)
                .setDuration(150)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setUpdateListener(animation -> {
                    touchScale = (float) animation.getAnimatedValue(); // Actually View property handles drawing, but for custom onDraw usage:
                    touchScale = getScaleX(); // Sync with view property
                    invalidate();
                })
                .start();
    }
}
