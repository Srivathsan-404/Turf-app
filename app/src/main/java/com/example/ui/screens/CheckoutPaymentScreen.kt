package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookingDraft
import com.example.model.PaymentMethod
import com.example.model.TurfStation
import com.example.ui.components.OptimizedTurfImage
import com.example.ui.formatRupees
import com.example.ui.theme.BookSlotDark
import com.example.ui.theme.BookSlotTint
import com.example.ui.theme.EmeraldFresh
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.RoyalMauve
import com.example.ui.theme.SoftLavenderBg
import com.example.ui.theme.SoftLavenderSurface
import com.example.ui.theme.SubtleBorder

@Composable
fun CheckoutPaymentScreen(
    turf: TurfStation,
    draft: BookingDraft,
    onBackClick: () -> Unit,
    onUpdateCheckout: (applyPromo: Boolean, method: PaymentMethod, upiId: String) -> Unit,
    onPayAndConfirm: () -> Unit
) {
    var applyPromo by remember(draft.applyPromo) { mutableStateOf(draft.applyPromo) }
    var selectedMethod by remember(draft.paymentMethod) { mutableStateOf(draft.paymentMethod) }
    var upiId by remember(draft.upiId) { mutableStateOf(draft.upiId) }

    val duration = draft.timeSlot.durationHours
    val subtotal = turf.pricePerHour * duration
    val discount = if (applyPromo) subtotal / 2 else 0
    val platformFee = 40
    val totalPayable = (subtotal - discount) + platformFee

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = SoftLavenderBg,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("checkout_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Back",
                            tint = BookSlotDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Bill Details & Payment",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = BookSlotDark
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BookSlotDark,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onUpdateCheckout(applyPromo, selectedMethod, upiId)
                            onPayAndConfirm()
                        }
                        .testTag("checkout_pay_confirm_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 26.dp, end = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Pay ${formatRupees(totalPayable)} & Confirm",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(LavenderAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = BookSlotDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selected Slot & Turf Summary
            item(key = "turf_summary", contentType = "summary") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OptimizedTurfImage(
                                drawableRes = turf.thumbnailRes,
                                contentDescription = turf.name,
                                targetWidth = 72.dp,
                                targetHeight = 72.dp,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = turf.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = InkDark
                                )
                                Text(
                                    text = turf.detailLocation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = SubtleBorder)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SlotSummaryPill(
                                icon = Icons.Rounded.CalendarMonth,
                                text = "${draft.dayOfWeek}, ${draft.dayOfMonth} ${draft.monthShort}",
                                modifier = Modifier.weight(1f)
                            )
                            SlotSummaryPill(
                                icon = Icons.Rounded.Schedule,
                                text = draft.timeSlot.displayLabel,
                                modifier = Modifier.weight(1f)
                            )
                            SlotSummaryPill(
                                icon = Icons.Rounded.Groups,
                                text = "${draft.peopleCount} People",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Promo Code Card
            item(key = "promo_card", contentType = "promo") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SoftLavenderSurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = RoyalMauve,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "TAMBARAM50",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = InkDark
                                )
                                Text(
                                    text = "Save 50% on slot fee",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldFresh
                                )
                            }
                        }

                        Switch(
                            checked = applyPromo,
                            onCheckedChange = {
                                applyPromo = it
                                onUpdateCheckout(it, selectedMethod, upiId)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = BookSlotDark)
                        )
                    }
                }
            }

            // Bill Details Card
            item(key = "bill_details", contentType = "bill_details") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SubtleBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Bill Details",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = BookSlotDark
                        )

                        BillLineRow(
                            label = "Turf Fee (${formatRupees(turf.pricePerHour)} × $duration hrs)",
                            value = formatRupees(subtotal)
                        )
                        if (discount > 0) {
                            BillLineRow(
                                label = "Promo Discount (TAMBARAM50)",
                                value = "-${formatRupees(discount)}",
                                valueColor = EmeraldFresh
                            )
                        }
                        BillLineRow(
                            label = "Platform & Lighting Fee",
                            value = formatRupees(platformFee)
                        )

                        HorizontalDivider(color = SubtleBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Payable",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BookSlotDark
                            )
                            Text(
                                text = formatRupees(totalPayable),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = BookSlotDark
                            )
                        }
                    }
                }
            }

            // Payment Method Selection (UPI, Card, Pay at Venue)
            item(key = "payment_methods", contentType = "payment") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Payment Method",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BookSlotDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PaymentMethod.entries.forEach { method ->
                            val isSelected = method == selectedMethod
                            val icon = when (method) {
                                PaymentMethod.UPI -> Icons.Rounded.QrCode2
                                PaymentMethod.CARD -> Icons.Rounded.CreditCard
                                PaymentMethod.PAY_AT_VENUE -> Icons.Rounded.AccountBalanceWallet
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) BookSlotTint else Color.White,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) BookSlotDark else SubtleBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        selectedMethod = method
                                        onUpdateCheckout(applyPromo, method, upiId)
                                    }
                                    .testTag("payment_method_${method.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSelected) BookSlotDark else SoftLavenderBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = method.title,
                                                    tint = if (isSelected) Color.White else BookSlotDark,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = method.title,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = BookSlotDark
                                                )
                                                Text(
                                                    text = method.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = InkMuted
                                                )
                                            }
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = BookSlotDark
                                            )
                                        }
                                    }

                                    if (isSelected && method == PaymentMethod.UPI) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        OutlinedTextField(
                                            value = upiId,
                                            onValueChange = { upiId = it },
                                            label = { Text("UPI ID") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun SlotSummaryPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SoftLavenderBg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RoyalMauve,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = BookSlotDark,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BillLineRow(
    label: String,
    value: String,
    valueColor: Color = InkDark
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSubtle
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}
