#
# Copyright (C) 2026 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#

# Sphere Audio (standalone app + effect controller)
PRODUCT_PACKAGES += \
    SphereAudio

# Spatializer support required by Sphere Audio
PRODUCT_VENDOR_PROPERTIES += \
    ro.audio.spatializer_enabled=true \
    ro.audio.monitorRotation=1
