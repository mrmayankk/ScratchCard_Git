package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class ScratchUiState {
    Covered,
    Revealed,
    Terms
}

@Composable
fun ScratchCardScreen() {
    var uiState by remember { mutableStateOf(ScratchUiState.Covered) }
    var showCard by remember { mutableStateOf(true) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF101522)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showCard) {
                // Dimmed background to mimic modal over existing screen
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                )

                when (uiState) {
                    ScratchUiState.Covered -> CoveredScratchCard(
                        onScratched = { uiState = ScratchUiState.Revealed },
                        onClose = { showCard = false }
                    )

                    ScratchUiState.Revealed -> RevealedOfferCard(
                        onShowTerms = { uiState = ScratchUiState.Terms },
                        onClose = { showCard = false }
                    )

                    ScratchUiState.Terms -> TermsAndConditionsSheet(
                        onClose = { uiState = ScratchUiState.Revealed }
                    )
                }
            }
        }
    }
}

@Composable
private fun CoveredScratchCard(
    onScratched: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp),
        contentAlignment = Alignment.Center
    ) {
        // Purple pill behind the card (like in the reference)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(56.dp)
                .background(
                    color = Color(0xFF5C2CE0),
                    shape = RoundedCornerShape(50)
                )
        )

        // Content shown BEFORE scratching
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Congratulations! You’ve unlocked a reward", // change this line to any text you like
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            ScratchCard(
                modifier = Modifier.size(230.dp),
                onScratchComplete = onScratched
            )
        }

        // Close button at the top
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-22).dp)
                .size(40.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = CircleShape
                )
                 .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "X",
                color = Color.White,
                fontSize = 18.sp
            )
        }
    }
}

/**
 * A very lightweight "scratch" implementation:
 * we draw a solid overlay and erase small circles along the drag path.
 * Once the user drags enough, we call [onScratchComplete].
 */
@Composable
private fun ScratchCard(
    modifier: Modifier = Modifier,
    overlayColor: Color = Color(0xFF2979FF),
    onScratchComplete: () -> Unit
) {
    var scratchPoints by remember { mutableStateOf(listOf<Offset>()) }
    var scratchCompleted by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(32.dp)) // limit touch/paint to card bounds
            .background(color = Color(0xFF0D47A1), shape = RoundedCornerShape(32.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Revealed content (ticket icon + percentage text)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        color = Color(0xFF1C2A3C),
                        shape = RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "%",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Scratch to reveal your offer",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        Canvas(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (!scratchCompleted) {
                                scratchPoints = scratchPoints + offset
                            }
                        },
                        onDrag = { change, _ ->
                            if (!scratchCompleted) {
                                scratchPoints = scratchPoints + change.position
                                // Simple heuristic: if user has dragged enough points, complete
                                if (scratchPoints.size > 180) {
                                    scratchCompleted = true
                                    onScratchComplete()
                                }
                            }
                        }
                    )
                }
        ) {
            drawIntoCanvas { canvas ->
                val paint = Paint().apply {
                    color = overlayColor
                }

                // Draw full overlay
                canvas.drawRoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    radiusX = 32.dp.toPx(),
                    radiusY = 32.dp.toPx(),
                    paint = paint
                )

                // Erase circles along the drag path
                val clearPaint = Paint().apply {
                    blendMode = BlendMode.Clear
                }

                scratchPoints.forEach { point ->
                    canvas.drawCircle(
                        center = point,
                        radius = 26.dp.toPx(),
                        paint = clearPaint
                    )
                }
            }
        }
    }
}

@Composable
private fun RevealedOfferCard(
    onShowTerms: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f),
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF141720)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Close button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.75f),
                            shape = CircleShape
                        )
                         .clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✕",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(
                            color = Color(0xFF20263A),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$10\nCashback",
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Offer from AppStorys",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cashback on mobile and recharge",
                    color = Color(0xFFB0B6C5),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { /* handle claim action here */ },
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1A73E8)
                    )
                ) {
                    Text(
                        text = "Claim offer now",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Terms & Conditions*",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onShowTerms() }
                )
            }
        }
    }
}

@Composable
private fun TermsAndConditionsSheet(
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp)
                .padding(horizontal = 0.dp),
            color = Color(0xFF0C101A),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 4.dp)
                        .background(
                            color = Color(0xFF3A3F55),
                            shape = RoundedCornerShape(50)
                        )
                        .align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Eligibility:",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                TermsLine(
                    text = "Only valid users who meet the campaign criteria are eligible to participate in the Scratch card program."
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Non‑Transferable & One‑Time Use:",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                TermsLine(
                    text = "Each scratch code/reward is unique, valid for a single use, and cannot be sold, transferred or redeemed for cash unless explicitly stated."
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1A73E8)
                    )
                ) {
                    Text(text = "Got it")
                }
            }
        }
    }
}

@Composable
private fun TermsLine(text: String, leadingPadding: Dp = 0.dp) {
    Text(
        text = text,
        color = Color(0xFFB0B6C5),
        fontSize = 12.sp,
        modifier = Modifier.padding(start = leadingPadding)
    )
}

@Preview(showBackground = true)
@Composable
fun ScratchCardScreenPreview() {
    ScratchCardScreen()
}
