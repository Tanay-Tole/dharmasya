package com.yadha.dharmasya.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.yadha.dharmasya.domain.model.Verse
import com.yadha.dharmasya.ui.components.VerseCard
import com.yadha.dharmasya.ui.theme.AccentCardBg
import com.yadha.dharmasya.ui.theme.MutedIvoryText
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.SubtleBorderColor
import com.yadha.dharmasya.ui.theme.WarmIvoryText

@Composable
fun SavedScreen(
    viewModel: SavedViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var editingNoteVerse by remember { mutableStateOf<Verse?>(null) }
    var noteInputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Saved Verses & Notes",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                color = WarmIvoryText
            )
        )
        Text(
            text = "Your bookmarked verses with personal reflection notes",
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedIvoryText)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MutedSaffron)
            }
        } else if (uiState.bookmarkedVerses.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No bookmarked verses yet.\nTap the bookmark icon on any verse while reading or searching to save it here.",
                    style = MaterialTheme.typography.bodyLarge.copy(color = MutedIvoryText)
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.bookmarkedVerses) { verse ->
                    VerseCard(
                        verse = verse,
                        onBookmarkToggle = { viewModel.removeBookmark(verse) },
                        onEditNote = {
                            editingNoteVerse = verse
                            noteInputText = verse.personalNote ?: ""
                        }
                    )
                }
            }
        }

        // Note Dialog
        editingNoteVerse?.let { verse ->
            AlertDialog(
                onDismissRequest = { editingNoteVerse = null },
                containerColor = AccentCardBg,
                title = { Text("Personal Reflection Note", color = WarmIvoryText) },
                text = {
                    Column {
                        Text(
                            text = "${verse.workId.uppercase()} Ch:${verse.chapterNumber} V:${verse.verseNumber}",
                            style = MaterialTheme.typography.labelMedium.copy(color = MutedSaffron)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteInputText,
                            onValueChange = { noteInputText = it },
                            placeholder = { Text("Write your thoughts or reflections...", color = MutedIvoryText) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = WarmIvoryText,
                                unfocusedTextColor = WarmIvoryText,
                                focusedBorderColor = MutedSaffron,
                                unfocusedBorderColor = SubtleBorderColor
                            ),
                            maxLines = 4
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.saveNote(verse, noteInputText)
                            editingNoteVerse = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MutedSaffron)
                    ) {
                        Text("Save Note")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingNoteVerse = null }) {
                        Text("Cancel", color = MutedIvoryText)
                    }
                }
            )
        }
    }
}
