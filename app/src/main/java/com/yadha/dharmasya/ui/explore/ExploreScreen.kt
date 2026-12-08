package com.yadha.dharmasya.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yadha.dharmasya.domain.model.ScriptureWork
import com.yadha.dharmasya.ui.components.VerseCard
import com.yadha.dharmasya.ui.theme.AccentCardBg
import com.yadha.dharmasya.ui.theme.CharcoalBackground
import com.yadha.dharmasya.ui.theme.MutedIvoryText
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.SubtleBorderColor
import com.yadha.dharmasya.ui.theme.WarmGold
import com.yadha.dharmasya.ui.theme.WarmIvoryText

@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val works = ScriptureWork.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.search(it) },
            placeholder = { Text("Search local scriptures (Sanskrit / English / Hindi)...", color = MutedIvoryText) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = WarmGold
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AccentCardBg,
                unfocusedContainerColor = AccentCardBg,
                focusedBorderColor = MutedSaffron,
                unfocusedBorderColor = SubtleBorderColor,
                focusedTextColor = WarmIvoryText,
                unfocusedTextColor = WarmIvoryText
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        val selectedWorkIndex = works.indexOf(uiState.selectedWork).coerceAtLeast(0)

        // Scripture Work Selector Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedWorkIndex,
            containerColor = CharcoalBackground,
            contentColor = WarmGold,
            edgePadding = 0.dp,
            indicator = { tabPositions ->
                if (selectedWorkIndex in tabPositions.indices) {
                    SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedWorkIndex]),
                        color = MutedSaffron
                    )
                }
            }
        ) {
            works.forEach { work ->
                val selected = work == uiState.selectedWork
                Tab(
                    selected = selected,
                    onClick = { viewModel.selectWork(work) },
                    text = {
                        Text(
                            text = "${work.titleEnglish} (${work.titleDevanagari})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) WarmIvoryText else MutedIvoryText,
                                fontSize = 14.sp
                            )
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MutedSaffron)
            }
        } else if (uiState.chapters.isEmpty() && uiState.searchQuery.isBlank()) {
            // No installed dataset for selected work empty state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    colors = CardDefaults.cardColors(containerColor = AccentCardBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Dataset Pack Required",
                            style = MaterialTheme.typography.titleLarge.copy(color = WarmGold)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Verified Bhagavad Gita content is installed. The ${uiState.selectedWork.titleEnglish} knowledge pack can be ingested via the dataset import pipeline.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedIvoryText)
                        )
                    }
                }
            }
        } else {
            // Chapters Selector Bar if no search query active
            if (uiState.searchQuery.isBlank() && uiState.chapters.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.chapters) { chapter ->
                        val isSelected = chapter.chapterNumber == uiState.selectedChapterNumber
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MutedSaffron else AccentCardBg)
                                .clickable { viewModel.selectChapter(chapter.chapterNumber) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Ch ${chapter.chapterNumber}: ${chapter.titleSanskrit}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isSelected) WarmIvoryText else MutedIvoryText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Verse List
            if (uiState.verses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.searchQuery.isNotBlank()) "No local verses matched '${uiState.searchQuery}'." else "No verses found in selected chapter.",
                        style = MaterialTheme.typography.bodyLarge.copy(color = MutedIvoryText)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.verses) { verse ->
                        VerseCard(
                            verse = verse,
                            onBookmarkToggle = { viewModel.toggleBookmark(verse) }
                        )
                    }
                }
            }
        }
    }
}
