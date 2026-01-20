package com.example.ecostayretreat.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;

/**
 * ParallaxScrollView: Adds depth to the scrolling experience.
 * Children tagged with 'parallax_factor' (conceptually) could move at different speeds.
 * For now, this implementation applies a subtle parallax effect to the first child (often the header)
 * if explicit tagging isn't present, or creates a standard 'elastic' feel.
 */
public class ParallaxScrollView extends NestedScrollView {

    public ParallaxScrollView(@NonNull Context context) {
        super(context);
    }

    public ParallaxScrollView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ParallaxScrollView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onScrollChanged(int l, int t, int oldl, int oldt) {
        super.onScrollChanged(l, t, oldl, oldt);
        applyParallax();
    }

    private void applyParallax() {
        if (getChildCount() > 0) {
            ViewGroup container = (ViewGroup) getChildAt(0);
            if (container.getChildCount() > 0) {
                // Assume the first child of the container is our "Hero" element
                View heroView = container.getChildAt(0);
                
                // Move it at half speed (0.5f) to create depth
                heroView.setTranslationY(getScrollY() * 0.5f);
                
                // Could also fade it out
                float alpha = 1.0f - (getScrollY() / (float) heroView.getHeight());
                if (alpha < 0) alpha = 0;
                heroView.setAlpha(alpha);
            }
        }
    }
}
