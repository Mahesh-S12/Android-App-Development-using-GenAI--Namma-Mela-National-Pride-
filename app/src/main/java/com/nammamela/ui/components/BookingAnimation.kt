package com.nammamela.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

@Composable
fun BookingAnimation(modifier: Modifier = Modifier, isPlaying: Boolean) {
    if (!isPlaying) return
    
    // Using a remote Lottie URL for a quick "Celebration/Applause" effect without needing raw files!
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Url("https://assets1.lottiefiles.com/packages/lf20_U10XKI.json")
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = isPlaying,
        iterations = 1 // Play once
    )
    
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier.size(200.dp)
    )
}
