package org.schabi.newpipe.settings;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.preference.Preference;

import org.schabi.newpipe.R;
import org.schabi.newpipe.settings.custom.EditColorPreference;

public class SponsorBlockCategoriesSettingsFragment extends BasePreferenceFragment {

    @Override
    public void onCreatePreferences(final Bundle savedInstanceState, final String rootKey) {
        addPreferencesFromResourceRegistry();

        final Preference resetPreference =
                requirePreference(R.string.sponsor_block_category_reset_key);
        resetPreference.setOnPreferenceClickListener(preference -> {
            new AlertDialog.Builder(preference.getContext())
                    .setMessage(R.string.sponsor_block_confirm_reset_colors)
                    .setPositiveButton(R.string.yes, (dialog, which) -> {
                        final SharedPreferences.Editor editor =
                                getPreferenceManager()
                                        .getSharedPreferences()
                                        .edit();

                        setColorPreference(editor,
                                R.string.sponsor_block_category_sponsor_color_key,
                                R.color.sponsor_segment);
                        setColorPreference(editor,
                                R.string.sponsor_block_category_intro_color_key,
                                R.color.intro_segment);
                        setColorPreference(editor,
                                R.string.sponsor_block_category_outro_color_key,
                                R.color.outro_segment);
                        setColorPreference(editor,
                                R.string.sponsor_block_category_interaction_color_key,
                                R.color.interaction_segment);
                        setColorPreference(editor,
                                R.string.sponsor_block_category_self_promo_color_key,
                                R.color.self_promo_segment);
                        setColorPreference(editor,
                                R.string.sponsor_block_category_non_music_color_key,
                                R.color.non_music_segment);

                        editor.apply();

                        Toast.makeText(preference.getContext(),
                                R.string.sponsor_block_reset_colors_toast,
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        });
    }

    private void setColorPreference(final SharedPreferences.Editor editor,
                                    @StringRes final int keyResId,
                                    @ColorRes final int colorResId) {
        final String colorString = "#" + Integer.toHexString(
                ContextCompat.getColor(requireContext(), colorResId));

        editor.putString(getString(keyResId), colorString);

        final EditColorPreference colorPreference = requirePreference(keyResId);
        colorPreference.setText(colorString);
    }
}
