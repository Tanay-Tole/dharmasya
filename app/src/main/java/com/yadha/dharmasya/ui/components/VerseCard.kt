package com.yadha.dharmasya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.ui.theme.AccentCardBg
import com.yadha.dharmasya.ui.theme.CitationBadgeBg
import com.yadha.dharmasya.ui.theme.CitationBadgeBorder
import com.yadha.dharmasya.ui.theme.MutedIvoryText
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.SubtleBorderColor
import com.yadha.dharmasya.ui.theme.WarmGold
import com.yadha.dharmasya.ui.theme.WarmIvoryText

@Composable
fun VerseCard(
    verse: Verse,
    onBookmarkToggle: (Boolean) -> Unit,
    onEditNote: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AccentCardBg),
        border = BorderStroke(1.dp, SubtleBorderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${verse.workId.replaceFirstChar { it.uppercase() }} • Ch ${verse.chapterNumber}, Verse ${verse.verseNumber}",
                    style = MaterialTheme.typography.labelMedium.copy(color = WarmGold),
                    modifier = Modifier.weight(1f)
                )

                if (verse.isBookmarked && onEditNote != null) {
                    IconButton(onClick = onEditNote) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Edit Personal Note",
                            tint = WarmGold
                        )
                    }
                }

                IconButton(onClick = { onBookmarkToggle(!verse.isBookmarked) }) {
                    Icon(
                        imageVector = if (verse.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (verse.isBookmarked) "Remove bookmark" else "Bookmark verse",
                        tint = if (verse.isBookmarked) MutedSaffron else MutedIvoryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sanskrit text
            Text(
                text = verse.sanskritText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = WarmIvoryText,
                    fontSize = 17.sp,
                    lineHeight = 26.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            if (verse.transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = verse.transliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        color = MutedIvoryText
                    )
                )
            }

            IndianDecorativeDivider()

            // English translation
            Text(
                text = verse.translationEnglish,
                style = MaterialTheme.typography.bodyLarge.copy(color = WarmIvoryText)
            )

            if (verse.translationHindi.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = verse.translationHindi,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedIvoryText)
                )
            }

            if (!verse.commentary.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Reflective Commentary: ${verse.commentary}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = WarmGold.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                )
            }

            if (!verse.personalNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CitationBadgeBg, RoundedCornerShape(8.dp))
                        .border(1.dp, CitationBadgeBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text(
                            text = "Personal Reflection Note:",
                            style = MaterialTheme.typography.labelMedium.copy(color = WarmGold)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = verse.personalNote,
                            style = MaterialTheme.typography.bodyMedium.copy(color = WarmIvoryText)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Source: ${verse.sourceAttribution}",
                fontSize = 10.sp,
                color = MutedIvoryText.copy(alpha = 0.6f)
            )
        }
    }
}
