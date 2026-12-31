package com.moriartystudio.moriarty.feature.settings.presentation

import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.moriartystudio.moriarty.core.designsystem.ConfirmSheet
import com.moriartystudio.moriarty.app.AppContainer
import com.moriartystudio.moriarty.feature.auth.rememberGoogleSignIn
import kotlinx.coroutines.launch
import com.moriartystudio.moriarty.core.designsystem.MoriartyLogo
import com.moriartystudio.moriarty.core.designsystem.GlassIconButton
import com.moriartystudio.moriarty.core.designsystem.MoriartyPage
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.moriartystudio.moriarty.core.designsystem.IconCircle
import com.moriartystudio.moriarty.core.designsystem.TopBar
import com.moriartystudio.moriarty.ui.theme.*
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit, onSignedOut: () -> Unit) {
    val state by viewModel.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val google = rememberGoogleSignIn { viewModel.refresh() }
    viewModel.collectSideEffect {
        when (it) {
            SettingsSideEffect.GoBack -> onBack()
            SettingsSideEffect.SignOut -> scope.launch { AppContainer.googleSignIn.signOut(context); onSignedOut() }
            SettingsSideEffect.DeleteFailed -> Toast.makeText(context, "Couldn't delete the account. Check your connection, or sign in again.", Toast.LENGTH_LONG).show()
        }
    }
    if (state.confirmDelete) {
        ConfirmSheet(
            title = "Delete account?",
            message = "This permanently deletes your account and all progress, on this phone and in your backup.",
            confirmLabel = "Delete account",
            dismissLabel = "Cancel",
            onConfirm = viewModel::deleteAccount,
            onDismiss = viewModel::dismissDelete,
            destructive = true,
        )
    }
    MoriartyPage(title = "Settings", leading = { GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, viewModel::back, "Back") }) {
        Column(Modifier.padding(horizontal = 22.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            SettingsGroup("Accessibility") { SettingToggle("Larger puzzle text", "Make puzzle text bigger and easier to read.", state.largerText, viewModel::largerText); SettingToggle("High contrast", "Increase contrast for clearer visuals.", state.highContrast, viewModel::contrast); SettingToggle("Reduce motion", "Minimise animations and motion effects.", state.reduceMotion, viewModel::motion); SettingToggle("Describe visual puzzles", "Play audio descriptions for visual puzzles.", state.audioDescriptions, viewModel::descriptions); SettingToggle("Colour-independent clues", "Show shapes or patterns beyond colour alone.", state.colourIndependent, viewModel::colourClues) }
            SettingsGroup("Sound") { SettingToggle("Sound effects", "Play sounds for interactions and feedback.", state.soundEnabled, viewModel::sound); SettingToggle("Haptic feedback", "Vibrate for key interactions.", state.hapticsEnabled, viewModel::haptics) }
            SettingsGroup("Gameplay") { SettingToggle("Confirm before using a hint", "Show a confirmation before spending a hint.", state.confirmHint, viewModel::confirmHint); SettingToggle("Show timer while solving", "Display how long you’ve been solving a puzzle.", state.timerVisible, viewModel::timer) }
            SettingsGroup("Account") {
                if (state.signedIn) SettingLink("Delete account", if (state.busy) "Deleting…" else "Permanently delete your account and progress.", viewModel::askDelete)
                else SettingLink("Continue with Google", "Sign in to save your progress across devices.", google.start)
            }
            if (state.signedIn) TextButton(onClick = viewModel::signOut, modifier = Modifier.fillMaxWidth()) { Text("Sign out", color = ErrorCoral, style = MaterialTheme.typography.titleMedium) }
            Column(Modifier.align(Alignment.CenterHorizontally), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MoriartyLogo(markSize = 64.dp)
                Text("Version ${com.moriartystudio.moriarty.core.designsystem.rememberAppVersion()}", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            }
        }
    }
}

@Composable private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { Text(title, style = MaterialTheme.typography.titleMedium, color = InkMuted); Column(Modifier.fillMaxWidth().background(Paper, RoundedCornerShape(22.dp)).padding(horizontal = 16.dp), content = content) } }
@Composable private fun SettingToggle(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) { Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleMedium); Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted) }; Switch(checked, onChecked, colors = SwitchDefaults.colors(checkedTrackColor = Indigo, checkedThumbColor = Color.White)) } }
@Composable private fun SettingLink(title: String, subtitle: String, onClick: () -> Unit) { Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleMedium); Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = InkMuted) }; Icon(Icons.Outlined.ChevronRight, null, tint = InkMuted) } }
