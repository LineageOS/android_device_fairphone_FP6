#!/vendor/bin/sh
#
# SPDX-FileCopyrightText: The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

case "$(/vendor/bin/getprop ro.boot.cu_ref)" in
    ?????????US*) echo "qca6750/bdwlan_fcc.elf" ;;
    *) echo "$FIRMWARE" ;;
esac
