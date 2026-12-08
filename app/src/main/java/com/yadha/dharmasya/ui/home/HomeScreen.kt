package com.yadha.dharmasya.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yadha.dharmasya.ui.components.IndianDecorativeDivider
import com.yadha.dharmasya.ui.components.VerseCard
import com.yadha.dharmasya.ui.theme.AccentCardBg
import com.yadha.dharmasya.ui.theme.MutedIvoryText
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.WarmGold
import com.yadha.dharmasya.ui.theme.WarmIvoryText

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToAsk: (String?) -> Unit,
    onNavigateToExplore: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Welcome Header
        Text(
            text = "Daily Reflection",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = WarmIvoryText
            )
        )
        Text(
            text = "Wisdom from the sacred texts to guide your thoughts today",
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedIvoryText)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = MutedSaffron
            )
        } else {
            uiState.dailyVerse?.let { verse ->
                VerseCard(
                    verse = verse,
                    onBookmarkToggle = { viewModel.toggleBookmark(verse) }
                )
            }
        }

        IndianDecorativeDivider()

        Text(
            text = "Ask Spiritual Assistant",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                color = WarmIvoryText
            )
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Suggested Prompt Chips / Cards
        val samplePrompts = listOf(
            "How do I deal with anxiety and fear about the future according to the Gita?",
            "What is the true meaning of Karma Yoga in daily work?",
            "How can I maintain mental peace when faced with conflicts?"
        )

        samplePrompts.forEach { prompt ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onNavigateToAsk(prompt) },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = AccentCardBg)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MutedSaffron
                    )
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodyMedium.copy(color = WarmIvoryText),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MutedIvoryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        QuickNavigationCard(
            title = "Explore Scripture Library",
            subtitle = "Browse Bhagavad Gita, Ramayana, and Mahabharata chapters offline",
            icon = Icons.Default.AutoStories,
            onClick = onNavigateToExplore
        )
    }
}

@Composable
fun QuickNavigationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AccentCardBg)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = WarmGold,
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = WarmIvoryText)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, color = MutedIvoryText)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MutedIvoryText
            )
        }
    }
}
