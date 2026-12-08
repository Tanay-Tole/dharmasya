package com.yadha.dharmasya.ui.ask

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yadha.dharmasya.domain.model.ChatMessage
import com.yadha.dharmasya.domain.model.Citation
import com.yadha.dharmasya.domain.model.MessageRole
import com.yadha.dharmasya.ui.components.OfflineNoticeBanner
import com.yadha.dharmasya.ui.theme.AccentCardBg
import com.yadha.dharmasya.ui.theme.CitationBadgeBg
import com.yadha.dharmasya.ui.theme.CitationBadgeBorder
import com.yadha.dharmasya.ui.theme.MutedIvoryText
import com.yadha.dharmasya.ui.theme.MutedSaffron
import com.yadha.dharmasya.ui.theme.SubtleBorderColor
import com.yadha.dharmasya.ui.theme.WarmGold
import com.yadha.dharmasya.ui.theme.WarmIvoryText

@Composable
fun AskScreen(
    viewModel: AskViewModel,
    initialPrompt: String? = null,
    onNavigateToExploreVerse: ((workId: String, chapter: Int, verse: Int) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf(initialPrompt ?: "") }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            inputText = initialPrompt
        }
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Dharmasya AI Assistant",
                style = MaterialTheme.typography.titleLarge.copy(color = WarmIvoryText),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { viewModel.clearHistory() }) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear chat history",
                    tint = MutedIvoryText
                )
            }
        }

        if (uiState.isOffline || uiState.errorNotice != null) {
            OfflineNoticeBanner(
                message = uiState.errorNotice ?: "Offline Mode: AI is currently unavailable."
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
        ) {
            items(uiState.messages) { message ->
                ChatMessageItem(
                    message = message,
                    onSpeak = { viewModel.speakMessage(message.text) },
                    onCopy = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Dharmasya Answer", message.text))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    onNavigateToExploreVerse = onNavigateToExploreVerse
                )
            }

            if (uiState.isGenerating) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = MutedSaffron,
                                strokeWidth = 2.dp,
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Consulting sacred scriptures and generating response...",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedIvoryText),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { viewModel.stopGeneration() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSaffron),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorderColor)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.StopCircle,
                                    contentDescription = "Stop",
                                    tint = MutedSaffron
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Stop", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input Field Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask a spiritual question...", color = MutedIvoryText) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AccentCardBg,
                    unfocusedContainerColor = AccentCardBg,
                    focusedBorderColor = MutedSaffron,
                    unfocusedBorderColor = SubtleBorderColor,
                    focusedTextColor = WarmIvoryText,
                    unfocusedTextColor = WarmIvoryText
                ),
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { viewModel.startVoiceInput() },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (uiState.isListening) MutedSaffron else AccentCardBg)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Voice Input",
                    tint = if (uiState.isListening) WarmIvoryText else WarmGold
                )
            }

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessage(inputText)
                        inputText = ""
                    }
                },
                enabled = inputText.isNotBlank() && !uiState.isGenerating,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (inputText.isNotBlank()) MutedSaffron else SubtleBorderColor)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send Message",
                    tint = WarmIvoryText
                )
            }
        }
    }
}

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onSpeak: () -> Unit,
    onCopy: () -> Unit,
    onNavigateToExploreVerse: ((workId: String, chapter: Int, verse: Int) -> Unit)?
) {
    val isUser = message.role == MessageRole.USER
    val alignment = if (isUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) CitationBadgeBg else AccentCardBg
            ),
            border = if (isUser) androidx.compose.foundation.BorderStroke(1.dp, CitationBadgeBorder) else androidx.compose.foundation.BorderStroke(1.dp, SubtleBorderColor),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUser) "You" else "Dharmasya Assistant",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isUser) WarmGold else MutedSaffron
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (!isUser) {
                        IconButton(onClick = onCopy) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy message",
                                tint = MutedIvoryText,
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(18.dp)
                            )
                        }
                        IconButton(onClick = onSpeak) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Read aloud",
                                tint = MutedIvoryText,
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(color = WarmIvoryText, fontSize = 15.sp)
                )

                if (message.citations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Verified Grounded Citations:",
                        style = MaterialTheme.typography.labelMedium.copy(color = WarmGold)
                    )
                    message.citations.forEach { citation ->
                        CitationCardItem(
                            citation = citation,
                            onClick = {
                                onNavigateToExploreVerse?.invoke(
                                    citation.workId,
                                    citation.chapterNumber,
                                    citation.verseNumber
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CitationCardItem(
    citation: Citation,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(CitationBadgeBg)
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoStories,
                contentDescription = null,
                tint = WarmGold,
                modifier = Modifier
                    .width(16.dp)
                    .height(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${citation.workTitle} Ch ${citation.chapterNumber}, Verse ${citation.verseNumber}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = WarmIvoryText
                )
                Text(
                    text = "Source: ${citation.sourceAttribution}",
                    fontSize = 10.sp,
                    color = MutedIvoryText
                )
            }
            Text(
                text = "View in Explore ›",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MutedSaffron
            )
        }
    }
}
