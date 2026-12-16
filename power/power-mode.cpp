/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

#include <aidl/android/hardware/power/BnPower.h>
#include <android-base/file.h>
#include <android-base/logging.h>

using ::aidl::android::hardware::power::Mode;

namespace aidl::android::hardware::power::impl {

constexpr const char* kGestureWakeupNode = "/sys/bus/spi/devices/spi0.0/gesture_wakeup";

bool isDeviceSpecificModeSupported(Mode type, bool* _aidl_return) {
    switch (type) {
        case Mode::DOUBLE_TAP_TO_WAKE:
            *_aidl_return = true;
            return true;
        default:
            return false;
    }
}

bool setDeviceSpecificMode(Mode type, bool enabled) {
    switch (type) {
        case Mode::DOUBLE_TAP_TO_WAKE:
            if (!::android::base::WriteStringToFile(enabled ? "2" : "-2", kGestureWakeupNode,
                                                    true)) {
                PLOG(ERROR) << "Failed to update double tap to wake";
            }
            return true;
        default:
            return false;
    }
}

}  // namespace aidl::android::hardware::power::impl
