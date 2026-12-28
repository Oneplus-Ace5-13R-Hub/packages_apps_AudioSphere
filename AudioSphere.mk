#
# Copyright (C) 2026 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#

# AudioSphere (standalone app + effect controller)
PRODUCT_PACKAGES += \
    AudioSphere

# Spatializer support required by AudioSphere
PRODUCT_VENDOR_PROPERTIES += \
    ro.audio.spatializer_enabled=true \
    ro.audio.monitorRotation=1
