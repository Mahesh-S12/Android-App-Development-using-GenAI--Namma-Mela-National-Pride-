package com.nammamela.ui.seat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nammamela.data.model.Seat
import com.nammamela.di.DatabaseProvider
import com.nammamela.ui.components.BookingAnimation
import com.nammamela.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SeatMapScreen() {
    val context = LocalContext.current
    val database = DatabaseProvider.getDatabase(context)
    val factory = SeatViewModelFactory(database.seatDao())
    val viewModel: SeatViewModel = viewModel(factory = factory)

    val seats by viewModel.seats.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    
    var selectedSeats by remember { mutableStateOf(setOf<Seat>()) }
    var showBookingAnimation by remember { mutableStateOf(false) }
    var showPaymentQr by remember { mutableStateOf(false) }

    LaunchedEffect(seats.isEmpty()) {
        if (seats.isEmpty()) {
            delay(300) 
            viewModel.initializeSeatsIfEmpty()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Slate50
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Select Your Seats",
                style = MaterialTheme.typography.headlineMedium,
                color = Slate900,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Screen / Stage indicator (More "Theatrical")
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(12.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Slate300, Slate100)
                            ),
                            shape = RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp)
                        )
                )
                Text(
                    text = "THEATER STAGE",
                    color = Slate400,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                    letterSpacing = 6.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Seat Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(seats) { seat ->
                    SeatItem(
                        seat = seat,
                        isSelected = selectedSeats.any { it.id == seat.id },
                        onClick = {
                            if (!seat.isReserved) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (selectedSeats.any { it.id == seat.id }) {
                                    selectedSeats = selectedSeats.filter { it.id != seat.id }.toSet()
                                } else {
                                    selectedSeats = selectedSeats + seat
                                }
                            }
                        }
                    )
                }
            }
            
            // Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem("VIP", ColorVIP)
                LegendItem("Gold", ColorGold)
                LegendItem("General", ColorGeneral)
                LegendItem("Booked", Slate200)
            }

            // Checkout Summary for Multiple Seats
            AnimatedVisibility(
                visible = selectedSeats.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Blue50)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${selectedSeats.size} Seats Selected",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Slate900,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = selectedSeats.joinToString(", ") { "${it.row}${it.number}" },
                                    fontSize = 13.sp,
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = "₹${selectedSeats.sumOf { it.price }}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = PrimaryBlue
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { showPaymentQr = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, PrimaryBlue)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Scanner", color = PrimaryBlue)
                            }
                            
                            Button(
                                onClick = {
                                    showBookingAnimation = true
                                    coroutineScope.launch {
                                        // 1. Initiate UPI intent
                                        com.nammamela.util.UpiManager.initiatePayment(
                                            context = context,
                                            amount = selectedSeats.sumOf { it.price },
                                            transactionId = "TXN${System.currentTimeMillis()}",
                                            note = "Namma Mela - ${selectedSeats.size} Seats"
                                        )
                                        
                                        delay(2500) // Simulate processing
                                        
                                        // 2. Mark all as reserved and generate tickets
                                        val repository = DatabaseProvider.getRepository(context)
                                        selectedSeats.forEach { seat ->
                                            viewModel.reserveSeat(seat.id)
                                            repository.generateTicket(seat)
                                        }
                                        
                                        showBookingAnimation = false
                                        snackbarHostState.showSnackbar("Successfully Booked ${selectedSeats.size} Seats!")
                                        selectedSeats = emptySet()
                                    }
                                },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Pay Now", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (showBookingAnimation) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BookingAnimation(isPlaying = true)
            }
        }

        if (showPaymentQr) {
            PaymentQrDialog(
                totalAmount = selectedSeats.sumOf { it.price },
                onDismiss = { showPaymentQr = false }
            )
        }
    }
}

@Composable
fun SeatItem(seat: Seat, isSelected: Boolean, onClick: () -> Unit) {
    val categoryColor = when (seat.category) {
        "VIP" -> ColorVIP
        "Gold" -> ColorGold
        else -> ColorGeneral
    }

    val backgroundColor = when {
        isSelected -> PrimaryBlue
        seat.isReserved -> Slate200
        else -> categoryColor.copy(alpha = 0.08f)
    }
    
    val contentColor = when {
        isSelected -> PureWhite
        seat.isReserved -> Slate400
        else -> categoryColor
    }

    val borderStroke = when {
        isSelected -> BorderStroke(2.dp, PrimaryBlueDark)
        seat.isReserved -> null
        else -> BorderStroke(1.5.dp, categoryColor.copy(alpha = 0.4f))
    }

    // Modern Seat UI with deeper rounded corners and better typography
    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(enabled = !seat.isReserved, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = borderStroke,
        elevation = CardDefaults.cardElevation(defaultElevation = if (seat.isReserved || isSelected) 0.dp else 4.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = "${seat.row}${seat.number}",
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color, RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = Slate600, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PaymentQrDialog(totalAmount: Double, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Scan to Pay", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Simulated QR Code for payment
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Slate50)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Using TicketScreen's QR logic conceptually here
                    Text(
                        text = "UPI Payment QR\n₹$totalAmount",
                        textAlign = TextAlign.Center,
                        color = Slate500,
                        fontWeight = FontWeight.Bold
                    )
                    // In a real app, I'd use the QR generator here too
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Payable Amount: ₹$totalAmount",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Scan this from another phone using GPay, PhonePe or any UPI app.",
                    textAlign = TextAlign.Center,
                    color = Slate400,
                    fontSize = 12.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("I've Paid")
                }
            }
        }
    }
}
