package com.anindra.messages.ui

import android.Manifest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anindra.messages.R
import com.anindra.messages.data.OnboardingState

/**
 * First-launch setup screen guiding the user to set the app as the default SMS
 * handler and grant SMS, Contacts, and Notifications permissions, with the
 * developer modification attribution badge.
 */
@Composable
internal fun OnboardingSetupScreen(
    snapshot: OnboardingState.SetupSnapshot,
    onRequestDefaultSms: () -> Unit,
    onRequestSmsPermissions: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progress,
        animationSpec = tween(durationMillis = 450),
        label = "onboarding_progress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        cs.primaryContainer.copy(alpha = 0.42f),
                        cs.background,
                        cs.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("onboarding_setup_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Compact horizontal hero header with developer attribution under app title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = cs.primary,
                        shadowElevation = 4.dp,
                        tonalElevation = 4.dp,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = stringResource(R.string.app_name),
                                tint = cs.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = cs.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.onboarding_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    DeveloperCreditPill(prominent = true)
                }

                // Setup readiness progress bar
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cs.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.onboarding_progress_label),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface
                            )
                            Text(
                                text = stringResource(
                                    R.string.onboarding_progress_count,
                                    snapshot.completedCount,
                                    snapshot.totalCount
                                ).inAppNumerals(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = cs.primary,
                            trackColor = cs.primaryContainer,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                // Setup cards packed cleanly to fit on standard phones without scrolling
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SetupStepCard(
                        icon = Icons.Rounded.MarkChatRead,
                        title = stringResource(R.string.onboarding_step_default_title),
                        subtitle = stringResource(R.string.onboarding_step_default_subtitle),
                        granted = snapshot.isDefaultSms,
                        actionLabel = stringResource(R.string.default_sms_set),
                        testTag = "onboarding_default_sms_button",
                        onAction = onRequestDefaultSms
                    )
                    SetupStepCard(
                        icon = Icons.Rounded.Sms,
                        title = stringResource(R.string.onboarding_step_sms_title),
                        subtitle = stringResource(R.string.onboarding_step_sms_subtitle),
                        granted = snapshot.hasSmsPermissions,
                        actionLabel = stringResource(R.string.onboarding_allow),
                        testTag = "onboarding_sms_perm_button",
                        onAction = onRequestSmsPermissions
                    )
                    SetupStepCard(
                        icon = Icons.Rounded.Contacts,
                        title = stringResource(R.string.onboarding_step_contacts_title),
                        subtitle = stringResource(R.string.onboarding_step_contacts_subtitle),
                        granted = snapshot.hasContactsPermission,
                        actionLabel = stringResource(R.string.onboarding_allow),
                        testTag = "onboarding_contacts_perm_button",
                        onAction = onRequestContactsPermission
                    )
                    SetupStepCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = stringResource(R.string.onboarding_step_notifications_title),
                        subtitle = stringResource(R.string.onboarding_step_notifications_subtitle),
                        granted = snapshot.hasNotificationsPermission,
                        actionLabel = stringResource(R.string.onboarding_allow),
                        testTag = "onboarding_notif_perm_button",
                        onAction = onRequestNotificationsPermission
                    )
                }
            }

            // Bottom sticky actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = {
                        if (snapshot.isDefaultSms || snapshot.allReady) onFinish()
                        else onRequestDefaultSms()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("onboarding_primary_button")
                ) {
                    Text(
                        text = stringResource(
                            if (snapshot.isDefaultSms || snapshot.allReady) R.string.onboarding_cta_start
                            else R.string.onboarding_cta_default
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (!snapshot.isDefaultSms && !snapshot.allReady) {
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_skip),
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupStepCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val containerColor by animateColorAsState(
        targetValue = if (granted) cs.primaryContainer.copy(alpha = 0.45f) else cs.surfaceContainerLow,
        animationSpec = tween(250),
        label = "setup_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (granted) cs.primary.copy(alpha = 0.45f) else cs.outlineVariant.copy(alpha = 0.45f),
        animationSpec = tween(250),
        label = "setup_card_border"
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (granted) cs.primary else cs.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (granted) cs.onPrimary else cs.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AnimatedContent(
                targetState = granted,
                label = "setup_step_status"
            ) { isDone ->
                if (isDone) {
                    Surface(
                        shape = CircleShape,
                        color = cs.primary.copy(alpha = 0.14f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.onboarding_granted),
                                tint = cs.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(R.string.onboarding_granted),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.primary,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    FilledTonalButton(
                        onClick = onAction,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag(testTag)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DeveloperCreditPill(
    modifier: Modifier = Modifier,
    prominent: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(if (prominent) 16.dp else 999.dp),
        color = cs.surfaceContainerLow,
        tonalElevation = if (prominent) 2.dp else 1.dp,
        shadowElevation = if (prominent) 1.dp else 0.dp,
        border = BorderStroke(
            width = if (prominent) 0.75.dp else 0.5.dp,
            color = cs.primary.copy(alpha = if (prominent) 0.28f else 0.22f)
        ),
        modifier = modifier.testTag("developer_credit_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            cs.primaryContainer.copy(alpha = if (prominent) 0.48f else 0.36f),
                            cs.secondaryContainer.copy(alpha = if (prominent) 0.56f else 0.44f),
                            cs.tertiaryContainer.copy(alpha = if (prominent) 0.38f else 0.0f)
                        )
                    )
                )
                .padding(
                    horizontal = if (prominent) 14.dp else 10.dp,
                    vertical = if (prominent) 7.dp else 4.dp
                )
        ) {
            Box(
                modifier = Modifier
                    .size(if (prominent) 24.dp else 18.dp)
                    .clip(CircleShape)
                    .background(cs.surface.copy(alpha = 0.92f))
                    .border(
                        width = if (prominent) 0.75.dp else 0.dp,
                        color = if (prominent) cs.primary.copy(alpha = 0.25f) else Color.Transparent,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(if (prominent) 14.dp else 11.dp)
                )
            }
            Spacer(Modifier.width(if (prominent) 8.dp else 6.dp))
            Text(
                text = stringResource(R.string.developer_credit_faisal),
                style = if (prominent) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall,
                fontWeight = if (prominent) FontWeight.SemiBold else FontWeight.Medium,
                color = cs.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}
