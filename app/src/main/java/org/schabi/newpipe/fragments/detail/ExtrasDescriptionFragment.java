package org.schabi.newpipe.fragments.detail;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.schabi.newpipe.extras.ExtrasConstants;
import org.schabi.newpipe.extras.bus.ExtrasBus;
import org.schabi.newpipe.extras.bus.events.ExtrasEvents;
import org.schabi.newpipe.util.DeviceUtils;

public abstract class ExtrasDescriptionFragment extends BaseDescriptionFragment
        implements ExtrasEvents.PrefEventScrollOnlyBelowPlayer.Handler,
        ExtrasEvents.EventViewPagersContentHeight.Handler {

    private int originalScrollViewHeight = ExtrasConstants.LAYOUT_LENGTH_UNSET;

    @Override
    public void onViewCreated(@NonNull final View rootView,
                              final Bundle savedInstanceState) {
        super.onViewCreated(rootView, savedInstanceState);
        ExtrasBus.getBus().register(this);
    }

    @Override
    public void onDestroyView() {
        ExtrasBus.getBus().unregister(this);
        super.onDestroyView();
    }

    @Override
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void handleEventViewPagersContentHeight(
            final ExtrasEvents.EventViewPagersContentHeight event) {
        storeOriginalScrollViewLayoutHeightAndSetNew(event.height);
    }

    private void storeOriginalScrollViewLayoutHeightAndSetNew(final int height) {
        final ViewGroup.LayoutParams params = binding.scrollView.getLayoutParams();

        if (ExtrasConstants.isDimensionUnset(originalScrollViewHeight)) {
            originalScrollViewHeight = params.height;
        }

        if (params.height != height) {
            params.height = height;
            binding.scrollView.setLayoutParams(params);
            binding.scrollView.requestLayout();
        }
    }

    @Override
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void handlePrefEventScrollOnlyBelowPlayer(
            final ExtrasEvents.PrefEventScrollOnlyBelowPlayer event) {
        if (!DeviceUtils.isLandscape(requireContext()) && event.doScrollInViewPager) {
            binding.scrollView.setNestedScrollingEnabled(false);
        } else {
            binding.scrollView.setNestedScrollingEnabled(true);
            if (!ExtrasConstants.isDimensionUnset(originalScrollViewHeight)) {
                storeOriginalScrollViewLayoutHeightAndSetNew(originalScrollViewHeight);
                originalScrollViewHeight = ExtrasConstants.LAYOUT_LENGTH_UNSET;
            }
        }
    }
}
