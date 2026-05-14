package com.nammamela.ui.home

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.nammamela.R
import com.nammamela.data.model.CastMember
import com.nammamela.data.model.DramaPlay
import com.nammamela.ui.components.VideoPlayerView
import com.nammamela.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onArtistClick: (String) -> Unit
) {
    val tonightPlay by viewModel.tonightPlay.collectAsState()
    val castList by viewModel.castList.collectAsState()
    val context = LocalContext.current
    
    var showManagerDialog by remember { mutableStateOf(false) }
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Scaffold(
        containerColor = Slate50
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { -it / 2 }
            ) {
                HeaderSection(
                    play = tonightPlay,
                    onManagerUpdateClick = { showManagerDialog = true },
                    onShareClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "🎭 Join us for '${tonightPlay.title}' tonight! 🌟 Booking live on Namma-Mela app.")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Play"))
                    }
                )
            }
            
            AnimatedVisibility(
                visible = isVisible && castList.isNotEmpty(),
                enter = fadeIn(tween(500, delayMillis = 300)) + slideInVertically(tween(500, delayMillis = 300)) { it / 2 }
            ) {
                CastSection(castList, onArtistClick)
            }
        }
    }

    if (showManagerDialog) {
        ManagerUpdateDialog(
            currentPlay = tonightPlay,
            onDismiss = { showManagerDialog = false },
            onUpdate = { newTitle, newDuration ->
                viewModel.updatePlayDetails(newTitle, newDuration)
                showManagerDialog = false
            },
            onResetSeats = {
                viewModel.resetSeats()
                showManagerDialog = false
            }
        )
    }
}

@Composable
fun HeaderSection(
    play: DramaPlay, 
    onManagerUpdateClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.greeting_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                fontWeight = FontWeight.Bold
            )
            
            Row {
                IconButton(onClick = onShareClick) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = PrimaryBlue)
                }
                IconButton(onClick = onManagerUpdateClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Play Details",
                        tint = PrimaryBlue
                    )
                }
            }
        }
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (play.trailerUrl != null) {
                VideoPlayerView(videoUrl = play.trailerUrl)
            } else {
                AsyncImage(
                    model = play.posterUrl,
                    contentDescription = "Poster for ${play.title}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = play.title,
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryBlue,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${play.durationMinutes} minutes • Tonight at 10 PM",
                style = MaterialTheme.typography.bodyLarge,
                color = Slate500
            )
        }
    }
}

@Composable
fun CastSection(castList: List<CastMember>, onArtistClick: (String) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.tonights_stars),
            style = MaterialTheme.typography.titleLarge,
            color = Slate900,
            fontWeight = FontWeight.Bold
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(castList) { castMember ->
                CastMemberItem(castMember, onClick = { onArtistClick(castMember.id) })
            }
        }
    }
}

@Composable
fun CastMemberItem(castMember: CastMember, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .width(100.dp)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = castMember.imageUrl,
            contentDescription = "Photo of ${castMember.name}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Slate200)
        )
        
        Text(
            text = castMember.name,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate900,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        
        Text(
            text = castMember.role.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelLarge,
            color = PrimaryBlue
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerUpdateDialog(
    currentPlay: DramaPlay,
    onDismiss: () -> Unit,
    onUpdate: (String, Int) -> Unit,
    onResetSeats: () -> Unit
) {
    var title by remember { mutableStateOf(currentPlay.title) }
    var duration by remember { mutableStateOf(currentPlay.durationMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        titleContentColor = Slate900,
        textContentColor = Slate800,
        title = { Text("Manager Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Play Title", color = Slate500) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Slate200,
                        focusedTextColor = Slate900,
                        unfocusedTextColor = Slate900,
                        cursorColor = PrimaryBlue
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (mins)", color = Slate500) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Slate200,
                        focusedTextColor = Slate900,
                        unfocusedTextColor = Slate900,
                        cursorColor = PrimaryBlue
                    ),
                    singleLine = true
                )
                
                Button(
                    onClick = onResetSeats,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Reset All Seats", color = Color.White)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val durationInt = duration.toIntOrNull() ?: currentPlay.durationMinutes
                    onUpdate(title, durationInt)
                }
            ) {
                Text("Save Changes", color = PrimaryBlue, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate500)
            }
        }
    )
}
