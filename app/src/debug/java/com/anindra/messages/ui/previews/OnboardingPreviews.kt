package com.anindra.messages.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.anindra.messages.data.OnboardingState
import com.anindra.messages.ui.DeveloperCreditPill
import com.anindra.messages.ui.OnboardingSetupScreen

@PreviewLightDark
@Preview(name = "Onboarding setup (pending)", showBackground = true, widthDp = 380, heightDp = 780)
@Composable
private fun OnboardingSetupPendingPreview() {
    Stage {
        OnboardingSetupScreen(
            snapshot = OnboardingState.SetupSnapshot(
                isDefaultSms = false,
                hasSmsPermissions = false,
                hasContactsPermission = true,
                hasNotificationsPermission = false
            ),
            onRequestDefaultSms = {},
            onRequestSmsPermissions = {},
            onRequestContactsPermission = {},
            onRequestNotificationsPermission = {},
            onFinish = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Onboarding setup (ready)", showBackground = true, widthDp = 380, heightDp = 780)
@Composable
private fun OnboardingSetupReadyPreview() {
    Stage {
        OnboardingSetupScreen(
            snapshot = OnboardingState.SetupSnapshot(
                isDefaultSms = true,
                hasSmsPermissions = true,
                hasContactsPermission = true,
                hasNotificationsPermission = true
            ),
            onRequestDefaultSms = {},
            onRequestSmsPermissions = {},
            onRequestContactsPermission = {},
            onRequestNotificationsPermission = {},
            onFinish = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Developer credit pill", showBackground = true, widthDp = 360)
@Composable
private fun DeveloperCreditPillPreview() {
    Stage {
        DeveloperCreditPill()
    }
}
