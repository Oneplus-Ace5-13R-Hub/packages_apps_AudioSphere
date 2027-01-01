/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
@file:OptIn(ExperimentalMaterial3Api::class)

package org.lineageos.audiosphere.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import org.lineageos.audiosphere.R

/** Height / width aspect ratio of the AudioSphere HQ banner artwork (1600 x 495). */
private const val BANNER_ASPECT = 495f / 1600f

/** 20 units on a 640-wide banner. */
private const val CORNER = 20f / 640f

private val CARD_EDGE = Color.White.copy(alpha = 0.06f)
private val BACK_SCRIM = Color.Black.copy(alpha = 0.3f)
private val BACK_EDGE = Color.White.copy(alpha = 0.1f)

private val BACK_SIZE = 40.dp
private val BACK_ICON = 24.dp
private val BACK_START = 6.dp
private val BACK_TOP = 10.dp

@Composable
fun AudioSphereScaffold(
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        AudioSphereBackground(modifier = Modifier.matchParentSize())
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            content = content,
        )
    }
}

/**
 * Banner artwork that scrolls together with the screen content, so it never
 * occludes cards (such as the AudioSphere mode grid) while scrolling.
 */
@Composable
fun AudioSphereBanner(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f / BANNER_ASPECT),
    ) {
        val shape = RoundedCornerShape(maxWidth * CORNER)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .border(1.dp, CARD_EDGE, shape),
        ) {
            Image(
                painter = painterResource(R.drawable.audiosphere_banner),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
            // The back arrow is part of the banner artwork; keep a transparent
            // touch target over it so the screen remains navigable.
            Surface(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 4.dp)
                    .size(42.dp),
                shape = CircleShape,
                color = Color.Transparent,
                contentColor = Color.White,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {}
            }
        }
    }
}
