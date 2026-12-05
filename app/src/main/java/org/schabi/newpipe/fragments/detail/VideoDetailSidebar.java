package org.schabi.newpipe.fragments.detail;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentContainerView;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.tabs.TabLayout;

import org.schabi.newpipe.R;

/**
 * Controls the comments and related tabs displayed in the tablet video detail sidebar.
 */
final class VideoDetailSidebar {
    private enum Tab {
        COMMENTS(R.string.sidebar_comments_tab_title),
        RELATED(R.string.sidebar_related_tab_title);

        @StringRes
        private final int titleRes;

        Tab(@StringRes final int titleRes) {
            this.titleRes = titleRes;
        }
    }

    @NonNull
    private final View root;
    @NonNull
    private final TabLayout tabLayout;
    @NonNull
    private final FragmentContainerView commentsContainer;
    @NonNull
    private final FragmentContainerView relatedContainer;
    @NonNull
    private final FragmentManager fragmentManager;

    private Tab selectedTab = Tab.COMMENTS;
    private boolean showComments;
    private boolean showRelated;

    VideoDetailSidebar(@NonNull final View root,
                       @NonNull final TabLayout tabLayout,
                       @NonNull final FragmentContainerView commentsContainer,
                       @NonNull final FragmentContainerView relatedContainer,
                       @NonNull final FragmentManager fragmentManager) {
        this.root = root;
        this.tabLayout = tabLayout;
        this.commentsContainer = commentsContainer;
        this.relatedContainer = relatedContainer;
        this.fragmentManager = fragmentManager;

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(final TabLayout.Tab tab) {
                final Object tag = tab.getTag();
                if (tag instanceof Tab) {
                    selectedTab = (Tab) tag;
                    updatePaneVisibility();
                }
            }

            @Override
            public void onTabUnselected(final TabLayout.Tab tab) {
                // Nothing to do
            }

            @Override
            public void onTabReselected(final TabLayout.Tab tab) {
                // Nothing to do
            }
        });
    }

    void update(final boolean commentsVisible,
                final boolean relatedVisible,
                @Nullable final Fragment commentsFragment,
                @Nullable final Fragment relatedFragment) {
        showComments = commentsVisible;
        showRelated = relatedVisible;

        if (commentsVisible && commentsFragment != null) {
            replaceFragment(commentsContainer.getId(), commentsFragment);
        }
        if (relatedVisible && relatedFragment != null) {
            replaceFragment(relatedContainer.getId(), relatedFragment);
        }

        updateTabs();
    }

    void setVisible(final boolean visible) {
        root.setVisibility(visible && hasContent() ? View.VISIBLE : View.GONE);
    }

    boolean hasContent() {
        return showComments || showRelated;
    }

    void selectComments() {
        selectedTab = Tab.COMMENTS;
        updatePaneVisibility();

        for (int i = 0; i < tabLayout.getTabCount(); i++) {
            final TabLayout.Tab tab = tabLayout.getTabAt(i);
            if (tab != null && tab.getTag() == Tab.COMMENTS) {
                tab.select();
                return;
            }
        }
    }

    @Nullable
    Fragment getCommentsFragment() {
        return fragmentManager.findFragmentById(commentsContainer.getId());
    }

    private void replaceFragment(final int containerId, @NonNull final Fragment fragment) {
        fragmentManager.beginTransaction()
                .replace(containerId, fragment)
                .commitAllowingStateLoss();
    }

    private void updateTabs() {
        final Tab previousSelection = selectedTab;
        tabLayout.removeAllTabs();

        if (showComments) {
            tabLayout.addTab(tabLayout.newTab()
                    .setText(Tab.COMMENTS.titleRes)
                    .setTag(Tab.COMMENTS));
        }
        if (showRelated) {
            tabLayout.addTab(tabLayout.newTab()
                    .setText(Tab.RELATED.titleRes)
                    .setTag(Tab.RELATED));
        }

        if (showComments && showRelated) {
            tabLayout.setVisibility(View.VISIBLE);
            final int selectedIndex = previousSelection == Tab.RELATED ? 1 : 0;
            final TabLayout.Tab tab = tabLayout.getTabAt(selectedIndex);
            if (tab != null && !tab.isSelected()) {
                tab.select();
            }
        } else {
            tabLayout.setVisibility(View.GONE);
        }

        updatePaneVisibility();
    }

    private void updatePaneVisibility() {
        commentsContainer.setVisibility(
                showComments && selectedTab == Tab.COMMENTS ? View.VISIBLE : View.GONE);
        relatedContainer.setVisibility(
                showRelated && selectedTab == Tab.RELATED ? View.VISIBLE : View.GONE);
    }
}
