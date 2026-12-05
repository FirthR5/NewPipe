package org.schabi.newpipe.fragments.detail;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.schabi.newpipe.databinding.FragmentVideoDetailBinding;
import org.schabi.newpipe.extras.bus.ExtrasBus;
import org.schabi.newpipe.extras.bus.events.ExtrasEvents;
import org.schabi.newpipe.extras.fragments.ExtrasBackStackFragment;
import org.schabi.newpipe.extras.fragments.ExtrasHostFragment;
import org.schabi.newpipe.extras.views.ExtrasInterceptTouchRelativeLayout;
import org.schabi.newpipe.extractor.comments.CommentsInfoItem;
import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.fragments.BaseStateFragment;
import org.schabi.newpipe.fragments.list.comments.CommentRepliesFragment;
import org.schabi.newpipe.player.ui.VideoPlayerUi;
import org.schabi.newpipe.util.DeviceUtils;

import static org.schabi.newpipe.ktx.ViewUtils.animateRotation;

/**
 * Handles the advanced comment and player scrolling behaviour for {@link VideoDetailFragment}.
 */
public abstract class ExtrasVideoDetailFragment extends BaseStateFragment<StreamInfo>
        implements ExtrasEvents.EventShowCommentRepliesFragment.Handler,
        ExtrasEvents.EventBackPressedInCommentRepliesFragment.Handler,
        ExtrasEvents.PrefEventScrollOnlyBelowPlayer.Handler {

    private FragmentVideoDetailBinding binding;
    private int lastHeight = -1;
    private View.OnLayoutChangeListener onLayoutChangeListener;

    protected void extrasSetBinding(final FragmentVideoDetailBinding newBinding) {
        this.binding = newBinding;
    }

    private void hideTitleAndSecondaryControls() {
        if (binding.detailContentRootHiding.getVisibility() == View.GONE) {
            binding.detailVideoTitleView.setMaxLines(10);
            animateRotation(binding.detailToggleSecondaryControlsView,
                    VideoPlayerUi.DEFAULT_CONTROLS_DURATION, 180);
            binding.detailContentRootHiding.setVisibility(View.VISIBLE);
        } else {
            binding.detailVideoTitleView.setMaxLines(1);
            animateRotation(binding.detailToggleSecondaryControlsView,
                    VideoPlayerUi.DEFAULT_CONTROLS_DURATION, 0);
            binding.detailContentRootHiding.setVisibility(View.GONE);
        }
        updateTabLayoutVisibility();
        addGlobalLayoutListener();
    }

    protected void addGlobalLayoutListener() {
        final View rootLayout = binding.detailContentRootLayout;
        rootLayout.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        rootLayout.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        ExtrasBus.Helpers.postEventViewPagersContentHeightChanged(
                                recalcPossibleViewPagersContentHeight());
                    }
                });
    }

    private int recalcPossibleViewPagersContentHeight() {
        int height = 800;
        try {
            height = binding.detailMainContent.getHeight()
                    - binding.playerPlaceholder.getHeight()
                    - binding.detailContentRootLayout.getHeight()
                    - binding.tabLayout.getHeight();
        } catch (final Exception e) {
            Log.e(TAG, e.getMessage());
        }
        return height;
    }

    @Override
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void handlePrefEventScrollOnlyBelowPlayer(
            final ExtrasEvents.PrefEventScrollOnlyBelowPlayer event) {
        if (binding == null) {
            return;
        }

        if (!DeviceUtils.isLandscape(requireContext()) && event.doScrollInViewPager) {
            binding.detailContentRootLayout.setOnInterceptTouchEventListener(
                    new ExtrasInterceptTouchRelativeLayout
                            .NoOuterScrollingWhileInlineCommentsEnabledListener());
            binding.detailToggleSecondaryControlsView.setOnClickListener(
                    v -> hideTitleAndSecondaryControls());
            binding.viewPager.addOnLayoutChangeListener(createLayoutListener());
        } else {
            binding.detailContentRootLayout.setOnInterceptTouchEventListener(null);
            binding.detailToggleSecondaryControlsView.setOnClickListener(null);
            binding.detailToggleSecondaryControlsView.setClickable(false);

            if (onLayoutChangeListener != null) {
                binding.viewPager.removeOnLayoutChangeListener(onLayoutChangeListener);
            }
        }
    }

    private View.OnLayoutChangeListener createLayoutListener() {
        if (onLayoutChangeListener != null) {
            return onLayoutChangeListener;
        }

        onLayoutChangeListener = (v, left, top, right, bottom,
                                  oldLeft, oldTop, oldRight, oldBottom) -> {
            final int actualHeight = recalcPossibleViewPagersContentHeight();
            if (lastHeight != actualHeight) {
                lastHeight = actualHeight;
                ExtrasBus.Helpers.postEventViewPagersContentHeightChanged(actualHeight);
            }
        };

        return onLayoutChangeListener;
    }

    public abstract void updateTabLayoutVisibility();

    protected boolean extrasOnBackPressed() {
        if (ExtrasBus.Helpers.isPrefCommentRepliesSameWindowEnabled()) {
            return ExtrasBackStackFragment.handleBackPressed(getChildFragmentManager());
        }
        return false;
    }

    @Override
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void handleEventBackPressedInCommentRepliesFragment(
            final ExtrasEvents.EventBackPressedInCommentRepliesFragment event) {
        ExtrasBackStackFragment.handleBackPressed(getChildFragmentManager());
    }

    @Override
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void handleEventShowCommentRepliesFragment(
            final ExtrasEvents.EventShowCommentRepliesFragment event) {
        if (binding == null) {
            return;
        }

        final ExtrasHostFragment hostFragment = getCommentsHostFragment();
        if (hostFragment != null) {
            hostFragment.replaceFragment(new CommentRepliesFragment(event.item), true);
        }
    }

    /**
     * Returns the host fragment currently displaying the comments, so that same-window replies can
     * be opened in the correct place (the video tabs or the tablet sidebar).
     *
     * @return the host fragment showing the comments, or {@code null} if comments are not shown
     */
    @Nullable
    protected ExtrasHostFragment getCommentsHostFragment() {
        if (binding == null) {
            return null;
        }

        final PagerAdapter pagerAdapter = binding.viewPager.getAdapter();
        if (!(pagerAdapter instanceof TabAdapter)) {
            return null;
        }

        final Fragment currentFragment = ((TabAdapter) pagerAdapter)
                .getItem(binding.viewPager.getCurrentItem());
        return currentFragment instanceof ExtrasHostFragment
                ? (ExtrasHostFragment) currentFragment : null;
    }

    public void replaceCommentsFragmentInViewPager(@NonNull final CommentsInfoItem comment,
                                                    final PagerAdapter pagerAdapter,
                                                    final ViewPager viewPager) {
        final TabAdapter customPagerAdapter = (TabAdapter) pagerAdapter;
        final ExtrasHostFragment hostFragment = (ExtrasHostFragment) customPagerAdapter
                .getItem(viewPager.getCurrentItem());
        hostFragment.replaceFragment(new CommentRepliesFragment(comment), true);
    }

    @Override
    public void onViewCreated(@NonNull final View rootView,
                              final Bundle savedInstanceState) {
        super.onViewCreated(rootView, savedInstanceState);
        ExtrasBus.getBus().register(this);
    }

    @Override
    public void onDestroyView() {
        ExtrasBus.getBus().unregister(this);
        binding = null;
        super.onDestroyView();
    }
}
