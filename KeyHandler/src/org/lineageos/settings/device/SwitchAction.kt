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

/** What to do with the home app when Moments is disabled. */
sealed interface HomeAction {
    /** Give the home role back to [packageName]. */
    data class Restore(val packageName: String) : HomeAction

    /** Clear the home role, so the system default launcher applies. */
    data object Clear : HomeAction

    /** Leave the home role as it is. */
    data object Leave : HomeAction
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

    /**
     * Returns the home app to remember before Moments takes the home role, or null when Moments
     * already holds it (so disabling Moments later leaves it there). An empty string stands for
     * "no home app was set".
     */
    fun homeToSave(currentHome: String?, momentsPackage: String): String? =
        if (currentHome == momentsPackage) null else currentHome.orEmpty()

    /**
     * Returns what to do with the home role when Moments is disabled. [savedHome] is the value
     * from [homeToSave], or null if nothing was saved. If the home app was changed while Moments
     * was enabled, it is left alone.
     */
    fun homeOnDisable(
        savedHome: String?,
        currentHome: String?,
        momentsPackage: String,
        savedHomeInstalled: Boolean,
    ): HomeAction =
        when {
            savedHome == null || currentHome != momentsPackage -> HomeAction.Leave
            savedHome.isNotEmpty() && savedHomeInstalled -> HomeAction.Restore(savedHome)
            else -> HomeAction.Clear
        }
}
