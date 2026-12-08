package com.yadha.dharmasya.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yadha.dharmasya.domain.model.AppLanguage
import com.yadha.dharmasya.ui.components.IndianDecorativeDivider
import com.yadha.dharmasya.ui.theme.AccentCardBg
import com.yadha.dharmasya.ui.theme.MutedIvoryText
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.SubtleBorderColor
import com.yadha.dharmasya.ui.theme.WarmGold
import com.yadha.dharmasya.ui.theme.WarmIvoryText

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    val preferences by viewModel.preferences.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Settings & Configuration",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                color = WarmIvoryText
            )
        )
        Text(
            text = "Configure app preferences, language, AI, and privacy",
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedIvoryText)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Language Section
        Text(
            text = "Preferred Language",
            style = MaterialTheme.typography.titleMedium.copy(color = WarmGold)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AccentCardBg)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                AppLanguage.entries.forEach { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setLanguage(language) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = preferences.selectedLanguage == language,
                            onClick = { viewModel.setLanguage(language) },
                            colors = RadioButtonDefaults.colors(selectedColor = MutedSaffron)
                        )
                        Text(
                            text = "${language.displayName} (${language.nativeName})",
                            style = MaterialTheme.typography.bodyLarge.copy(color = WarmIvoryText)
                        )
                    }
                }
            }
        }

        IndianDecorativeDivider()

        // AI Provider Info
        Text(
            text = "AI Infrastructure Status",
            style = MaterialTheme.typography.titleMedium.copy(color = WarmGold)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AccentCardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Active Provider: Firebase AI Logic (Gemini 1.5 Flash)",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = WarmIvoryText)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "No private API key is stored on device. Authentication and requests use secure Firebase client SDK configuration.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, color = MutedIvoryText)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Privacy & Local Options
        Text(
            text = "Privacy & Local Data",
            style = MaterialTheme.typography.titleMedium.copy(color = WarmGold)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AccentCardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Force Offline Mode",
                            style = MaterialTheme.typography.bodyLarge.copy(color = WarmIvoryText)
                        )
                        Text(
                            text = "Disable cloud AI requests and rely strictly on local scriptures",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, color = MutedIvoryText)
                        )
                    }
                    Switch(
                        checked = preferences.isOfflineModeOnly,
                        onCheckedChange = { viewModel.setOfflineOnly(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = MutedSaffron)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Voice Features",
                            style = MaterialTheme.typography.bodyLarge.copy(color = WarmIvoryText)
                        )
                        Text(
                            text = "Enable speech input and spoken answers",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, color = MutedIvoryText)
                        )
                    }
                    Switch(
                        checked = preferences.isVoiceEnabled,
                        onCheckedChange = { viewModel.setVoiceEnabled(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = MutedSaffron)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { viewModel.clearLocalHistory() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSaffron),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear Local Conversation History")
                }
            }
        }
    }
}
