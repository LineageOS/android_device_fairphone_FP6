/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device

/** Switch states understood by Fairphone Moments' switch hook. */
enum class MomentsSignal {
    ENABLED,
    DISABLED,
}

object SwitchAction {
    /**
     * Returns the signal to send to Fairphone Moments when a slider action is applied, or null.
     *
     * Entering the Moments action enables it, except at boot when it is already enabled, so a
     * reboot doesn't relaunch Moments. Applying any other action while Moments is enabled
     * disables it first.
     */
    fun momentsSignal(
        enteringMoments: Boolean,
        momentsActive: Boolean,
        firstRun: Boolean,
    ): MomentsSignal? =
        when {
            enteringMoments -> if (firstRun && momentsActive) null else MomentsSignal.ENABLED
            momentsActive -> MomentsSignal.DISABLED
            else -> null
        }
}
