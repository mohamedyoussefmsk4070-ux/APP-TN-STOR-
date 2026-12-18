package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppEntity
import com.example.data.AppInstallState
import com.example.ui.theme.GetButtonFillDark
import com.example.ui.theme.GetButtonFillLight

@Composable
fun GetActionButton(
    app: AppEntity,
    installState: AppInstallState,
    downloadProgress: Float?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filledPrimary: Boolean = false,
    showInAppPurchasesHint: Boolean = false
) {
    val isDark = isSystemInDarkTheme()
    val pillBg = when {
        filledPrimary && installState != AppInstallState.DOWNLOADING -> MaterialTheme.colorScheme.primary
        installState == AppInstallState.DOWNLOADING -> Color.Transparent
        isDark -> GetButtonFillDark
        else -> GetButtonFillLight
    }
    val pillTextColor = when {
        filledPrimary -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("action_button_${app.id}")
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = installState,
                label = "get_button_state"
            ) { state ->
                when (state) {
                    AppInstallState.DOWNLOADING -> {
                        val animatedProgress by animateFloatAsState(
                            targetValue = (downloadProgress ?: 0.05f).coerceIn(0f, 1f),
                            animationSpec = tween(durationMillis = 80),
                            label = "download_ring"
                        )
                        Box(
                            modifier = Modifier.size(34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.size(30.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                strokeWidth = 2.75.dp
                            )
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }

                    AppInstallState.INSTALLED -> {
                        ActionPillLabel(
                            text = "OPEN",
                            backgroundColor = pillBg,
                            contentColor = pillTextColor
                        )
                    }

                    AppInstallState.UPDATE_AVAILABLE -> {
                        ActionPillLabel(
                            text = "UPDATE",
                            backgroundColor = pillBg,
                            contentColor = pillTextColor
                        )
                    }

                    AppInstallState.NOT_INSTALLED -> {
                        ActionPillLabel(
                            text = app.priceText,
                            backgroundColor = pillBg,
                            contentColor = pillTextColor
                        )
                    }
                }
            }
        }

        if (showInAppPurchasesHint && app.hasInAppPurchases && installState == AppInstallState.NOT_INSTALLED) {
            Text(
                text = "In-App Purchases",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}

@Composable
private fun ActionPillLabel(
    text: String,
    backgroundColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 74.dp, minHeight = 32.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = contentColor
        )
    }
}
