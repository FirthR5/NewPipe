package org.schabi.newpipe.extras.fragments;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.schabi.newpipe.error.UserAction;
import org.schabi.newpipe.extras.ExtrasConstants;
import org.schabi.newpipe.extras.bus.ExtrasBus;
import org.schabi.newpipe.extras.bus.events.ExtrasEvents;
import org.schabi.newpipe.extractor.InfoItem;
import org.schabi.newpipe.extractor.ListInfo;
import org.schabi.newpipe.fragments.list.BaseListInfoFragment;
import org.schabi.newpipe.util.DeviceUtils;

public abstract class ExtrasEventBusBaseListInfoFragment<I extends InfoItem, L extends ListInfo<I>>
        extends BaseListInfoFragment<I, L>
        implements ExtrasEvents.PrefEventScrollOnlyBelowPlayer.Handler,
        ExtrasEvents.EventViewPagersContentHeight.Handler {

    private int originalRecyclerViewHeight = ExtrasConstants.LAYOUT_LENGTH_UNSET;

    protected ExtrasEventBusBaseListInfoFragment(final UserAction errorUserAction) {
        super(errorUserAction);
    }

    @Override
    public void onViewCreated(@NonNull final View rootView,
                              final Bundle savedInstanceState) {
        super.onViewCreated(rootView, savedInstanceState);
        ExtrasBus.getBus().register(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ExtrasBus.getBus().unregister(this);
    }

    @Override
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void handleEventViewPagersContentHeight(
            final ExtrasEvents.EventViewPagersContentHeight event) {
        doResizeViewPagersContent(event.height);
    }

    @Override
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void handlePrefEventScrollOnlyBelowPlayer(
            final ExtrasEvents.PrefEventScrollOnlyBelowPlayer event) {

        if (!DeviceUtils.isLandscape(requireContext()) && event.doScrollInViewPager) {
            itemsList.setNestedScrollingEnabled(false);
        } else {
            itemsList.setNestedScrollingEnabled(true);
            if (!ExtrasConstants.isDimensionUnset(originalRecyclerViewHeight)) {
                storeOriginalRecyclerViewLayoutHeightAndSetNew(originalRecyclerViewHeight);
                originalRecyclerViewHeight = ExtrasConstants.LAYOUT_LENGTH_UNSET;
            }
        }
    }

    private void storeOriginalRecyclerViewLayoutHeightAndSetNew(final int height) {
        final ViewGroup.LayoutParams params = itemsList.getLayoutParams();

        if (ExtrasConstants.isDimensionUnset(originalRecyclerViewHeight)) {
            originalRecyclerViewHeight = params.height;
        }
        if (params.height != height) {
            params.height = height;
            itemsList.setLayoutParams(params);
            itemsList.requestLayout();
        }
    }

    /**
     * Resize the ViewPager content view.
     *
     * @param height the new height of the view inside the ViewPager
     */
    protected void doResizeViewPagersContent(final int height) {
        storeOriginalRecyclerViewLayoutHeightAndSetNew(height);
    }
}
