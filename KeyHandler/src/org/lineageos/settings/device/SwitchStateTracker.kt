/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device

/**
 * Decides whether a slider event should apply its mode.
 *
 * The slider driver reports every edge on the switch GPIO as a key pulse, including edges caused
 * by the switch moving inside its current detent. Each pulse only means "re-read the node", so
 * applying the mode is limited to pulses whose read position differs from the last applied one.
 * Otherwise a nudge at the top position would reset a manually set DND back to the top mode.
 */
class SwitchStateTracker {
    private var lastPosition: Int? = null

    @Synchronized
    fun shouldApply(position: Int, firstRun: Boolean): Boolean {
        if (position < 0) {
            return false
        }

        if (!firstRun && position == lastPosition) {
            return false
        }

        lastPosition = position
        return true
    }
}
