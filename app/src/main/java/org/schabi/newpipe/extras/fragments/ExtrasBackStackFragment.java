package org.schabi.newpipe.extras.fragments;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public abstract class ExtrasBackStackFragment extends Fragment {

    public static boolean handleBackPressed(final FragmentManager fragmentManager) {
        if (fragmentManager.getFragments() != null) {
            for (final Fragment fragment : fragmentManager.getFragments()) {
                if (fragment != null && fragment.isVisible()
                        && fragment instanceof ExtrasBackStackFragment) {
                    if (((ExtrasBackStackFragment) fragment).onBackPressed()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    protected boolean onBackPressed() {
        final FragmentManager fragmentManager = getChildFragmentManager();
        if (handleBackPressed(fragmentManager)) {
            return true;
        } else if (getUserVisibleHint() && fragmentManager.getBackStackEntryCount() > 0) {
            fragmentManager.popBackStack();
            return true;
        }
        return false;
    }
}
