/*
 * SPDX-FileCopyrightText: 2021-2025 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device

import android.content.Intent
import android.os.Bundle
import androidx.preference.ListPreference
import androidx.preference.Preference
import com.android.settingslib.widget.SettingsBasePreferenceFragment

class ButtonSettingsFragment : SettingsBasePreferenceFragment() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.button_panel, rootKey)

        val ctx = requireContext()
        val momentsAvailable =
            ctx.packageManager
                .queryIntentActivities(Intent(KeyHandler.MOMENTS_ACTION), 0)
                .isNotEmpty()
        mapOf(
                KeyHandler.POSITION_TOP to KeyHandler.ALERT_SLIDER_TOP_KEY,
                KeyHandler.POSITION_MIDDLE to KeyHandler.ALERT_SLIDER_MIDDLE_KEY,
                KeyHandler.POSITION_BOTTOM to KeyHandler.ALERT_SLIDER_BOTTOM_KEY,
            )
            .forEach { (position, key) ->
                if (!KeyHandler.isPositionSupported(ctx, position)) {
                    findPreference<Preference>(key)?.let { pref ->
                        pref.parent?.removePreference(pref)
                    }
                } else if (momentsAvailable) {
                    findPreference<ListPreference>(key)?.let { pref ->
                        pref.entries += getString(R.string.alert_slider_mode_fairphone_moments)
                        pref.entryValues += KeyHandler.FAIRPHONE_MOMENTS.toString()
                    }
                }
            }
    }
}
