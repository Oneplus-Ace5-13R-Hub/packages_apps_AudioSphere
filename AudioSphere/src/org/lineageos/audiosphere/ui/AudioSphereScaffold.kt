/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
@file:OptIn(ExperimentalMaterial3Api::class)

package org.lineageos.audiosphere.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import org.lineageos.audiosphere.R

/** Height / width aspect ratio of the AudioSphere banner artwork (1600 x 639). */
private const val BANNER_ASPECT = 639f / 1600f

/** 22 units on a 358-wide banner. */
private const val CORNER = 22f / 358f

private val CARD_EDGE = Color.White.copy(alpha = 0.06f)
private val BACK_SCRIM = Color.Black.copy(alpha = 0.3f)
private val BACK_EDGE = Color.White.copy(alpha = 0.1f)

private val BACK_SIZE = 40.dp
private val BACK_ICON = 24.dp
private val BACK_START = 6.dp
private val BACK_TOP = 10.dp

@Composable
fun AudioSphereScaffold(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val artWidth = (maxWidth - 32.dp).coerceAtLeast(1.dp)
        val artHeight = artWidth * BANNER_ASPECT
        val shape = RoundedCornerShape(artWidth * CORNER)
        val statusPx = WindowInsets.statusBars.getTop(density).toFloat()
        val statusDp = with(density) { statusPx.toDp() }

        AudioSphereBackground(modifier = Modifier.matchParentSize())

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing.only(
                WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
            ),
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(artHeight + statusDp)
                        .clipToBounds(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(artHeight)
                            .padding(horizontal = 16.dp)
                            .align(Alignment.TopCenter)
                            .offset(y = statusDp)
                            .clip(shape),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.audiosphere_banner),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.TopCenter)
                                .border(1.dp, CARD_EDGE, shape),
                            contentScale = ContentScale.Fit,
                        )
                        Surface(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = BACK_START, top = BACK_TOP)
                                .size(BACK_SIZE),
                            shape = CircleShape,
                            color = BACK_SCRIM,
                            contentColor = Color.White,
                            border = BorderStroke(1.dp, BACK_EDGE),
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Back",
                                    modifier = Modifier.size(BACK_ICON),
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(statusDp)
                            .align(Alignment.TopCenter)
                            .background(Color.Transparent),
                    )
                }
            },
            content = content,
        )
    }
}
