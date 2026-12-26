package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.OrderType
import com.example.data.PaymentMethod
import com.example.ui.MenuUiState
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.CreamText
import com.example.ui.theme.EsewaGreen
import com.example.ui.theme.EspressoCard
import com.example.ui.theme.EspressoElevated
import com.example.ui.theme.EspressoVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.KhaltiLight
import com.example.ui.theme.KhaltiPurple
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.StoneMuted
import com.example.ui.theme.WhatsAppGreen
import com.example.util.formatNpr
import com.example.util.sanitizeTableNumber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartOrderDrawer(
    uiState: MenuUiState,
    onDismiss: () -> Unit,
    onAddQty: (Long) -> Unit,
    onRemoveQty: (Long) -> Unit,
    onOrderTypeChange: (OrderType) -> Unit,
    onNotesChange: (String) -> Unit,
    onToggleVat: () -> Unit,
    onClearCart: () -> Unit,
    onConfirmOrder: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EspressoCard,
        contentColor = CreamText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Your Order",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CreamText
                    )
                    Text(
                        text = "${uiState.totalItemCount} item(s) • Table ${sanitizeTableNumber(uiState.settings.tableNumber)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneMuted
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.cartEntries.isNotEmpty()) {
                        IconButton(onClick = onClearCart) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Clear cart",
                                tint = NonVegRed
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close cart",
                            tint = StoneMuted
                        )
                    }
                }
            }

            if (uiState.cartEntries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = StoneMuted.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Your plate is empty",
                            style = MaterialTheme.typography.titleMedium,
                            color = CreamText
                        )
                        Text(
                            text = "Tap + on any dish to start building your order.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StoneMuted
                        )
                    }
                }
            } else {
                // Dine-in / Takeaway Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EspressoElevated)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OrderType.entries.forEach { type ->
                        val selected = uiState.orderType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(GoldBright, AmberPrimary))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable { onOrderTypeChange(type) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (type == OrderType.DINE_IN) Icons.Rounded.Restaurant else Icons.Rounded.TakeoutDining,
                                    contentDescription = null,
                                    tint = if (selected) EspressoVoid else StoneMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = type.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) EspressoVoid else CreamText
                                )
                            }
                        }
                    }
                }

                // Cart line items
                uiState.cartEntries.forEach { entry ->
                    GlassContainer(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DishImage(
                                item = entry.item,
                                contentDescription = entry.item.name,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CreamText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatNpr(entry.item.priceNpr * entry.quantity),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldBright
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EspressoVoid)
                            ) {
                                IconButton(onClick = { onRemoveQty(entry.item.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Remove one ${entry.item.name}",
                                        tint = CreamText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "${entry.quantity}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CreamText
                                )
                                IconButton(onClick = { onAddQty(entry.item.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add one ${entry.item.name}",
                                        tint = GoldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Special cooking notes
                OutlinedTextField(
                    value = uiState.specialNotes,
                    onValueChange = onNotesChange,
                    label = { Text("Special cooking notes") },
                    placeholder = { Text("Less spicy, extra sesame achar, no ice...") },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                        focusedLabelColor = GoldBright,
                        cursorColor = GoldBright,
                        focusedTextColor = CreamText,
                        unfocusedTextColor = CreamText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("special_notes_input")
                )

                // Bill preview
                GlassContainer(
                    shape = RoundedCornerShape(16.dp),
                    accentBorder = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = StoneMuted)
                            Text(
                                formatNpr(uiState.subtotalNpr),
                                style = MaterialTheme.typography.labelMedium,
                                color = CreamText
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Include 13% VAT",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StoneMuted
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    formatNpr(uiState.vatNpr),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CreamText
                                )
                                Switch(
                                    checked = uiState.includeVat,
                                    onCheckedChange = { onToggleVat() },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = EspressoVoid,
                                        checkedTrackColor = AmberPrimary
                                    )
                                )
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Grand Total", style = MaterialTheme.typography.titleMedium, color = CreamText)
                            Text(
                                formatNpr(uiState.grandTotalNpr),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldBright
                            )
                        }
                    }
                }

                Button(
                    onClick = onConfirmOrder,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPrimary,
                        contentColor = EspressoVoid
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("confirm_order_button")
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Confirm Order • ${formatNpr(uiState.grandTotalNpr)}",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderSummarySheet(
    uiState: MenuUiState,
    onDismiss: () -> Unit,
    onBackToCart: () -> Unit,
    onOpenPayment: (PaymentMethod) -> Unit,
    onCompleteNewOrder: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EspressoCard,
        contentColor = CreamText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBackToCart) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Back to cart",
                        tint = CreamText
                    )
                }
                Text(
                    text = "Order Summary",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CreamText
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close bill",
                        tint = StoneMuted
                    )
                }
            }

            // Receipt Card
            GlassContainer(
                shape = RoundedCornerShape(20.dp),
                accentBorder = true,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = uiState.settings.cafeName,
                                style = MaterialTheme.typography.titleLarge,
                                color = CreamText
                            )
                            Text(
                                text = "Order #${uiState.lastOrderCode} • ${uiState.orderType.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                        if (uiState.orderType == OrderType.DINE_IN) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AmberPrimary.copy(alpha = 0.2f))
                                    .border(1.dp, GoldBright.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "TBL ${sanitizeTableNumber(uiState.settings.tableNumber)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldBright
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    uiState.cartEntries.forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${entry.quantity}x ${entry.item.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CreamText,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatNpr(entry.item.priceNpr * entry.quantity),
                                style = MaterialTheme.typography.labelMedium,
                                color = CreamText
                            )
                        }
                    }

                    if (uiState.specialNotes.isNotBlank()) {
                        Text(
                            text = "Note: ${uiState.specialNotes.trim()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StoneMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = StoneMuted)
                        Text(formatNpr(uiState.subtotalNpr), style = MaterialTheme.typography.labelMedium, color = CreamText)
                    }
                    if (uiState.includeVat) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("VAT (13%)", style = MaterialTheme.typography.bodyMedium, color = StoneMuted)
                            Text(formatNpr(uiState.vatNpr), style = MaterialTheme.typography.labelMedium, color = CreamText)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Payable", style = MaterialTheme.typography.titleMedium, color = CreamText)
                        Text(
                            formatNpr(uiState.grandTotalNpr),
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Send Order via WhatsApp
            Button(
                onClick = {
                    val phone = uiState.settings.whatsappNumber.filter { it.isDigit() }
                    val encoded = Uri.encode(uiState.buildOrderBillText())
                    val waUri = Uri.parse("https://wa.me/$phone?text=$encoded")
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, waUri))
                    } catch (_: Exception) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, uiState.buildOrderBillText())
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Send Order"))
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppGreen,
                    contentColor = Color(0xFF062612)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("send_whatsapp_button")
            ) {
                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Send Order via WhatsApp", style = MaterialTheme.typography.labelLarge)
            }

            Text(
                text = "OR PAY DIGITALLY (DEMO CHECKOUT)",
                style = MaterialTheme.typography.labelSmall,
                color = StoneMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Khalti & eSewa Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenPayment(PaymentMethod.KHALTI) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KhaltiPurple,
                        contentColor = CreamText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pay_khalti_button")
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Khalti", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = { onOpenPayment(PaymentMethod.ESEWA) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EsewaGreen,
                        contentColor = Color(0xFF0A2405)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("pay_esewa_button")
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("eSewa", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedButton(
                onClick = {
                    onCompleteNewOrder()
                    Toast.makeText(context, "Thank you! Ready for your next order.", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Start New Order", color = GoldBright)
            }
        }
    }
}

@Composable
fun PaymentMockupDialog(
    method: PaymentMethod,
    amountNpr: Int,
    orderCode: String,
    cafeName: String,
    confirmed: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val accentColor = if (method == PaymentMethod.KHALTI) KhaltiLight else EsewaGreen
    val bgTint = if (method == PaymentMethod.KHALTI) KhaltiPurple else EsewaGreen

    Dialog(onDismissRequest = onDismiss) {
        GlassContainer(
            shape = RoundedCornerShape(24.dp),
            accentBorder = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (confirmed) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(EsewaGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Payment confirmed",
                            tint = EsewaGreen,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text(
                        text = "${method.label} Payment Sent!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CreamText
                    )
                    Text(
                        text = "Order #$orderCode • ${formatNpr(amountNpr)}\nYour demo payment receipt is ready to show at the counter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StoneMuted
                    )
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberPrimary,
                            contentColor = EspressoVoid
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Done", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgTint)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${method.label.uppercase()} PAY (UI DEMO)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (method == PaymentMethod.KHALTI) CreamText else Color(0xFF0A2405),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = formatNpr(amountNpr),
                        style = MaterialTheme.typography.displayLarge,
                        color = GoldBright
                    )
                    Text(
                        text = "$cafeName • Order #$orderCode",
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneMuted
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(EspressoVoid)
                            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "This is a payment UI preview for ${method.label}. No real money will be charged.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CreamText.copy(alpha = 0.85f)
                        )
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = bgTint,
                            contentColor = if (method == PaymentMethod.KHALTI) CreamText else Color(0xFF0A2405)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Simulate Paid Confirmation", style = MaterialTheme.typography.labelLarge)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = StoneMuted)
                    }
                }
            }
        }
    }
}
