package org.schabi.newpipe.extras.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.schabi.newpipe.R;

/**
 * Hosts another fragment that may be replaced dynamically at runtime.
 */
public class ExtrasHostFragment extends ExtrasBackStackFragment {
    private Fragment fragment;

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater,
                             @Nullable final ViewGroup container,
                             @Nullable final Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        final View view = inflater.inflate(R.layout.extras_host_fragment, container, false);
        if (fragment != null) {
            replaceFragment(fragment, false);
        }
        return view;
    }

    @Nullable
    public Fragment getHostedFragment() {
        return getChildFragmentManager().findFragmentById(R.id.hosted_fragment);
    }

    public void replaceFragment(final Fragment newFragment, final boolean addToBackStack) {
        if (addToBackStack) {
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.hosted_fragment, newFragment)
                    .addToBackStack(null)
                    .commit();
        } else {
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.hosted_fragment, newFragment)
                    .commit();
        }
    }

    public static ExtrasHostFragment newInstance(final Fragment fragment) {
        final ExtrasHostFragment hostFragment = new ExtrasHostFragment();
        hostFragment.fragment = fragment;
        return hostFragment;
    }
}
