package com.example.ecostayretreat.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ecostayretreat.R;

/**
 * CinematicInput: A custom compound view for text input.
 * Features a floating serif label and an animated underline that expands from center on focus.
 */
public class CinematicInput extends LinearLayout {

    private TextView labelView;
    private EditText inputView;
    private Paint underlinePaint;
    private float underlineProgress = 0f; // 0 to 1
    private boolean isFocused = false;

    public CinematicInput(Context context) {
        super(context);
        init(context, null);
    }

    public CinematicInput(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public CinematicInput(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        setOrientation(VERTICAL);
        setWillNotDraw(false); // Enable onDraw for underline
        
        // Label
        labelView = new TextView(context);
        labelView.setTextAppearance(androidx.appcompat.R.style.TextAppearance_AppCompat_Caption);
        labelView.setTextColor(ContextCompat.getColor(context, R.color.text_secondary_sans));
        labelView.setLetterSpacing(0.05f);
        addView(labelView);

        // Input
        inputView = new EditText(context);
        inputView.setBackground(null); // Remove default line
        inputView.setTextColor(ContextCompat.getColor(context, R.color.text_primary_serif));
        inputView.setTextSize(16f);
        inputView.setPadding(0, 20, 0, 20); // Add some vertical breathing room
        inputView.setHintTextColor(ContextCompat.getColor(context, R.color.text_hint_muted));
        
        // Handle attrs
        if (attrs != null) {
            String hint = "";
            String text = "";
            // Ideally use stylable, but keeping simple for now to avoid extensive attrs.xml setup if possible
            // But usually we need custom attributes. For now, let's assume programmatic or standard usage.
            // We can parse standard android:text/hint if we hook into them
            int[] systemAttrs = {android.R.attr.text, android.R.attr.hint, android.R.attr.inputType};
            TypedArray ta = context.obtainStyledAttributes(attrs, systemAttrs);
            text = ta.getString(0);
            hint = ta.getString(1);
            int inputType = ta.getInt(2, android.text.InputType.TYPE_CLASS_TEXT);
            ta.recycle();

            if (hint != null) labelView.setText(hint);
            if (text != null) inputView.setText(text);
            inputView.setInputType(inputType);
        }

        addView(inputView);

        // Underline Paint
        underlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        underlinePaint.setColor(ContextCompat.getColor(context, R.color.input_active_underline));
        underlinePaint.setStrokeWidth(4f);

        // Focus Listener
        inputView.setOnFocusChangeListener((v, hasFocus) -> {
            isFocused = hasFocus;
            animateUnderline(hasFocus);
        });
    }

    private void animateUnderline(boolean show) {
        ValueAnimator animator = ValueAnimator.ofFloat(underlineProgress, show ? 1f : 0f);
        animator.setDuration(300);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            underlineProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Draw static bottom line (faint)
        int width = getWidth();
        int height = getHeight();
        
        // Draw Animated Center-Out Underline
        if (underlineProgress > 0) {
            float center = width / 2f;
            float currentHalfWidth = (width / 2f) * underlineProgress;
            canvas.drawLine(center - currentHalfWidth, height, center + currentHalfWidth, height, underlinePaint);
        }
    }
    
    public EditText getEditText() {
        return inputView;
    }
    
    public String getText() {
        return inputView.getText().toString();
    }
    
    public void setText(String text) {
        inputView.setText(text);
    }
}
