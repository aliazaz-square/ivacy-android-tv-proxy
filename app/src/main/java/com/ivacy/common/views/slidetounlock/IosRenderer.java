package com.ivacy.common.views.slidetounlock;

import android.view.View;

import com.ivacy.common.views.slidetounlock.renderers.TranslateRenderer;


public class IosRenderer extends TranslateRenderer {

    private SlideLayout mSlideLayout;

    public IosRenderer(SlideLayout slideLayout) {
        mSlideLayout = slideLayout;
    }

    @Override
    public int onSlideReset(ISlidingData slidingData, View child) {
        mSlideLayout.setAlpha(1);
        return super.onSlideReset(slidingData, child);
    }

    @Override
    public int onSlideDone(ISlidingData slidingData, View child) {
        int duration = super.onSlideDone(slidingData, child);
        mSlideLayout.animate()
                .alpha(1)
                .setDuration(duration)
                .start();
        return duration;
    }
}
