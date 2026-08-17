package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CartItem
import com.example.data.model.Order
import com.example.ui.theme.*
import com.example.ui.viewmodel.FashionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: FashionViewModel,
    onNavigateToHome: () -> Unit,
    onTrackOrder: (String) -> Unit
) {
    val step by viewModel.checkoutStep.collectAsState()
    val confirmedOrder by viewModel.confirmedOrder.collectAsState()
    val activeCartItems by viewModel.activeCart.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()

    // Form states
    val email by viewModel.checkoutEmail.collectAsState()
    val phone by viewModel.checkoutPhone.collectAsState()
    val firstName by viewModel.checkoutFirstName.collectAsState()
    val lastName by viewModel.checkoutLastName.collectAsState()
    val address by viewModel.checkoutAddress.collectAsState()
    val city by viewModel.checkoutCity.collectAsState()
    val postcode by viewModel.checkoutPostcode.collectAsState()
    val country by viewModel.checkoutCountry.collectAsState()

    val deliveryMethod by viewModel.checkoutDeliveryMethod.collectAsState()
    val paymentMethod by viewModel.checkoutPaymentMethod.collectAsState()

    val cardHolder by viewModel.cardHolderName.collectAsState()
    val cardNumber by viewModel.cardNumber.collectAsState()
    val cardExpiry by viewModel.cardExpiry.collectAsState()
    val cardCvc by viewModel.cardCvc.collectAsState()

    val shippingCost = if (deliveryMethod == "EXPRESS") 15.0 else 0.0
    val total = subtotal + shippingCost

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (step == 6) "ORDER CONFIRMED" else "SECURE CHECKOUT - STEP $step OF 5",
                        style = MaterialTheme.typography.titleLarge,
                        color = LuxuryNavy,
                        letterSpacing = 1.sp
                    )
                },
                navigationIcon = {
                    if (step > 1 && step < 6) {
                        IconButton(onClick = { viewModel.regressCheckoutStep() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = LuxuryNavy)
                        }
                    } else if (step == 1) {
                        IconButton(onClick = onNavigateToHome) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel", tint = LuxuryNavy)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // STEP PROGRESS STEPS (Only visible during active checkout)
            if (step < 6) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LuxurySand.copy(alpha = 0.5f))
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Contact", "Address", "Delivery", "Payment", "Review").forEachIndexed { idx, title ->
                        val stepNum = idx + 1
                        val isActive = stepNum == step
                        val isCompleted = stepNum < step
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (isActive) LuxuryNavy else if (isCompleted) LuxuryGold else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .border(1.dp, LuxuryNavy, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = LuxuryWhite, modifier = Modifier.size(12.dp))
                                } else {
                                    Text(
                                        text = stepNum.toString(),
                                        color = if (isActive) LuxuryWhite else LuxuryNavy,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = title,
                                fontSize = 10.sp,
                                color = if (isActive) LuxuryNavy else LuxuryGrey,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // SCROLLABLE STEP FORM FIELDS
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                when (step) {
                    1 -> {
                        // STEP 1: CONTACT INFO
                        Text("CONTACT DETAILS", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                        Text("We will use this to send order summaries and digital invoices.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey, modifier = Modifier.padding(bottom = 20.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { viewModel.checkoutEmail.value = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_email_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { viewModel.checkoutPhone.value = it },
                            label = { Text("Telephone Number") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                        )

                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { if (email.isNotBlank() && phone.isNotBlank()) viewModel.advanceCheckoutStep() },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("step1_next")
                        ) {
                            Text("CONTINUE TO DELIVERY ADDRESS", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    2 -> {
                        // STEP 2: DELIVERY ADDRESS
                        Text("DELIVERY ADDRESS", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                        Text("Please specify your shipping destination.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey, modifier = Modifier.padding(bottom = 20.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            OutlinedTextField(
                                value = firstName,
                                onValueChange = { viewModel.checkoutFirstName.value = it },
                                label = { Text("First Name") },
                                modifier = Modifier.weight(1f).testTag("checkout_firstname_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                            )
                            OutlinedTextField(
                                value = lastName,
                                onValueChange = { viewModel.checkoutLastName.value = it },
                                label = { Text("Last Name") },
                                modifier = Modifier.weight(1f).testTag("checkout_lastname_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = address,
                            onValueChange = { viewModel.checkoutAddress.value = it },
                            label = { Text("Address Line") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_address_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { viewModel.checkoutCity.value = it },
                                label = { Text("City") },
                                modifier = Modifier.weight(1.2f).testTag("checkout_city_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                            )
                            OutlinedTextField(
                                value = postcode,
                                onValueChange = { viewModel.checkoutPostcode.value = it },
                                label = { Text("Postcode") },
                                modifier = Modifier.weight(0.8f).testTag("checkout_postcode_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = country,
                            onValueChange = { viewModel.checkoutCountry.value = it },
                            label = { Text("Country") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                        )

                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { if (firstName.isNotBlank() && lastName.isNotBlank() && address.isNotBlank() && city.isNotBlank() && postcode.isNotBlank()) viewModel.advanceCheckoutStep() },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("step2_next")
                        ) {
                            Text("CONTINUE TO DELIVERY METHOD", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    3 -> {
                        // STEP 3: DELIVERY METHOD
                        Text("DELIVERY METHODS", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                        Text("Select your preferred courier service speed.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey, modifier = Modifier.padding(bottom = 20.dp))

                        // Method 1: Standard
                        Card(
                            shape = RoundedCornerShape(0.dp),
                            border = BorderStroke(if (deliveryMethod == "STANDARD") 2.dp else 1.dp, if (deliveryMethod == "STANDARD") LuxuryNavy else LuxurySand),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.checkoutDeliveryMethod.value = "STANDARD" }
                                .padding(vertical = 8.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = deliveryMethod == "STANDARD",
                                    onClick = { viewModel.checkoutDeliveryMethod.value = "STANDARD" },
                                    colors = RadioButtonDefaults.colors(selectedColor = LuxuryNavy)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("STANDARD DELIVERY", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                    Text("Est. Delivery: 3 to 5 business days", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                    Text("Tracking available online.", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                }
                                Text("FREE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                            }
                        }

                        // Method 2: Express
                        Card(
                            shape = RoundedCornerShape(0.dp),
                            border = BorderStroke(if (deliveryMethod == "EXPRESS") 2.dp else 1.dp, if (deliveryMethod == "EXPRESS") LuxuryNavy else LuxurySand),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.checkoutDeliveryMethod.value = "EXPRESS" }
                                .padding(vertical = 8.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = deliveryMethod == "EXPRESS",
                                    onClick = { viewModel.checkoutDeliveryMethod.value = "EXPRESS" },
                                    colors = RadioButtonDefaults.colors(selectedColor = LuxuryNavy)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("EXPRESS DELIVERY", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                    Text("Est. Delivery: 1 to 2 business days", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                    Text("SMS tracking & priority dispatch.", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                }
                                Text("£15", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { viewModel.advanceCheckoutStep() },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("step3_next")
                        ) {
                            Text("CONTINUE TO PAYMENT", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    4 -> {
                        // STEP 4: SECURE PAYMENT (Tokenized credit card design)
                        Text("SECURE PAYMENT", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                        Text("All transaction credentials are encrypted & tokenized.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey, modifier = Modifier.padding(bottom = 20.dp))

                        // Pay Method Toggles
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val gateOptions = listOf("CREDIT_CARD" to "Credit Card", "APPLE_PAY" to "Apple Pay", "PAYPAL" to "PayPal")
                            gateOptions.forEach { (key, titleStr) ->
                                val isSelected = paymentMethod == key
                                OutlinedButton(
                                    onClick = { viewModel.checkoutPaymentMethod.value = key },
                                    shape = RoundedCornerShape(0.dp),
                                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) LuxuryNavy else LuxurySand),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) LuxurySand.copy(alpha = 0.3f) else Color.Transparent,
                                        contentColor = LuxuryNavy
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(titleStr, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        if (paymentMethod == "CREDIT_CARD") {
                            // Credit Card specs (Strict compliance with credentials guidelines: mock card tokenizing, do not save plaintext logs!)
                            OutlinedTextField(
                                value = cardHolder,
                                onValueChange = { viewModel.cardHolderName.value = it },
                                label = { Text("Cardholder Full Name") },
                                modifier = Modifier.fillMaxWidth().testTag("checkout_cardholder_input"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { viewModel.cardNumber.value = it },
                                label = { Text("Card Number") },
                                modifier = Modifier.fillMaxWidth().testTag("checkout_cardnumber_input"),
                                placeholder = { Text("•••• •••• •••• ••••") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                OutlinedTextField(
                                    value = cardExpiry,
                                    onValueChange = { viewModel.cardExpiry.value = it },
                                    label = { Text("Expiry (MM/YY)") },
                                    modifier = Modifier.weight(1f).testTag("checkout_cardexpiry_input"),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                                )
                                OutlinedTextField(
                                    value = cardCvc,
                                    onValueChange = { viewModel.cardCvc.value = it },
                                    label = { Text("Security Code (CVC)") },
                                    modifier = Modifier.weight(1f).testTag("checkout_cardcvc_input"),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryNavy)
                                )
                            }
                        } else {
                            // Apple Pay / PayPal Mock Info
                            Card(
                                shape = RoundedCornerShape(0.dp),
                                colors = CardDefaults.cardColors(containerColor = LuxurySand.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, contentDescription = "Tokenized Lock", tint = LuxuryGold)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Your $paymentMethod token will be securely linked during order review.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LuxuryNavy
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = {
                                if (paymentMethod != "CREDIT_CARD" || (cardHolder.isNotBlank() && cardNumber.isNotBlank() && cardExpiry.isNotBlank() && cardCvc.isNotBlank())) {
                                    viewModel.advanceCheckoutStep()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("step4_next")
                        ) {
                            Text("CONTINUE TO REVIEW", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    5 -> {
                        // STEP 5: ORDER REVIEW
                        Text("ORDER SUMMARY", style = MaterialTheme.typography.titleLarge, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                        Text("Please perform a final verification of your delivery.", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey, modifier = Modifier.padding(bottom = 20.dp))

                        // Shipment Location preview
                        Card(
                            shape = RoundedCornerShape(0.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, LuxurySand),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = LuxuryGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SHIPPING TO:", style = MaterialTheme.typography.labelMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("$firstName $lastName", style = MaterialTheme.typography.bodyMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                                Text("$address, $city, $postcode", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                Text("Contact: $email | $phone", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                            }
                        }

                        // Courier preview
                        Card(
                            shape = RoundedCornerShape(0.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, LuxurySand),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = LuxuryGold)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${deliveryMethod} COURIER", style = MaterialTheme.typography.labelMedium, color = LuxuryNavy, fontWeight = FontWeight.Bold)
                                    Text(if (deliveryMethod == "EXPRESS") "Est: 1-2 Business Days" else "Est: 3-5 Business Days", style = MaterialTheme.typography.bodySmall, color = LuxuryGrey)
                                }
                                Text(if (deliveryMethod == "EXPRESS") "£15" else "FREE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                            }
                        }

                        // Product list summary
                        Text("BAG CONTENTS", style = MaterialTheme.typography.labelLarge, color = LuxuryNavy, modifier = Modifier.padding(bottom = 8.dp))
                        Column {
                            activeCartItems.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.quantity}x ${item.productName} (${item.selectedSize})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LuxuryNavy,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "£${(item.price * item.quantity).toInt()}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryNavy
                                    )
                                }
                                Divider(color = LuxurySand.copy(alpha = 0.5f))
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Pricing block
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bag Subtotal", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                            Text("£${subtotal.toInt()}", style = MaterialTheme.typography.bodyLarge, color = LuxuryNavy)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Shipping Courier", style = MaterialTheme.typography.bodyMedium, color = LuxuryGrey)
                            Text(if (shippingCost > 0.0) "£${shippingCost.toInt()}" else "FREE", style = MaterialTheme.typography.bodyLarge, color = LuxuryNavy)
                        }
                        Divider(color = LuxurySand)
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("GRAND TOTAL", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                            Text("£${total.toInt()}", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.finalizeOrder() },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("place_order_button")
                        ) {
                            Text("PLACE ORDER & PAY SECURELY", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    6 -> {
                        // STEP 6: ORDER CONFIRMATION SCREEN
                        if (confirmedOrder != null) {
                            val order = confirmedOrder!!
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(LuxurySand, shape = RoundedCornerShape(32.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Confirmed", tint = LuxuryNavy, modifier = Modifier.size(32.dp))
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "ORDER CONFIRMED",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = LuxuryNavy,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Thank you for shopping with Ralph Lauren. Your request has been securely authenticated and scheduled.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LuxuryGrey,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Invoice Card
                                Card(
                                    shape = RoundedCornerShape(0.dp),
                                    border = BorderStroke(1.dp, LuxurySand),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("ORDER NUMBER:", style = MaterialTheme.typography.labelMedium, color = LuxuryGrey)
                                            Text(order.orderNumber, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = LuxuryNavy)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("DATE:", style = MaterialTheme.typography.labelMedium, color = LuxuryGrey)
                                            Text(order.orderDate, style = MaterialTheme.typography.bodyMedium, color = LuxuryNavy)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("TRACKING NO:", style = MaterialTheme.typography.labelMedium, color = LuxuryGrey)
                                            Text(order.trackingNumber, style = MaterialTheme.typography.bodyMedium, color = LuxuryGold)
                                        }
                                        Divider(color = LuxurySand, modifier = Modifier.padding(vertical = 8.dp))
                                        Text("DELIVERING TO:", style = MaterialTheme.typography.labelMedium, color = LuxuryGrey)
                                        Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall, color = LuxuryNavy)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("ESTIMATED ARRIVAL:", style = MaterialTheme.typography.labelMedium, color = LuxuryGrey)
                                        Text(order.estimatedDelivery, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = LuxuryGreen)
                                    }
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                Button(
                                    onClick = { onTrackOrder(order.orderNumber) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavy),
                                    shape = RoundedCornerShape(0.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("track_confirmed_order_button")
                                ) {
                                    Text("TRACK ACTIVE SHIPMENT", style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = {
                                        viewModel.checkoutStep.value = 1
                                        onNavigateToHome()
                                    },
                                    border = BorderStroke(1.dp, LuxuryNavy),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LuxuryNavy),
                                    shape = RoundedCornerShape(0.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text("BACK TO HOME", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
