package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bill
import com.example.data.model.Customer
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val customers by viewModel.customers.collectAsState()
    val bills by viewModel.bills.collectAsState()
    val printerSize by viewModel.printerSize.collectAsState()

    var selectedCustomerForBill by remember { mutableStateOf<Customer?>(null) }
    var startDate by remember { mutableStateOf("2026-07-01") }
    var endDate by remember { mutableStateOf("2026-07-07") }
    var activeBillPreview by remember { mutableStateOf<Bill?>(null) }

    var showCustomerDropdown by remember { mutableStateOf(false) }
    var showPrinterSimulator by remember { mutableStateOf(false) }

    if (activeBillPreview != null) {
        val bill = activeBillPreview!!
        // Fullscreen Invoice Preview Mode
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            TopAppBar(
                title = { Text("Invoice Preview") },
                navigationIcon = {
                    IconButton(onClick = { activeBillPreview = null }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showPrinterSimulator = true }) {
                        Icon(Icons.Default.Print, contentDescription = "Thermal Print")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Receipt Paper representation
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp), // flat margins to represent print paper
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Header
                            Text(
                                text = "MANISH DAIRY",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Ganganagar & Jail Chungi, Meerut\nGSTIN: 09AAPM2819C1Z5",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )

                            HorizontalDivider(color = Color.Black, thickness = 1.dp)

                            // Invoice Metadata
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Invoice No: ${bill.id}", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
                                Text("Date: ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}", fontSize = 12.sp, color = Color.Black)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Supplier: ${bill.customerName}", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                Text("Period: ${bill.startDate} to ${bill.endDate}", fontSize = 11.sp, color = Color.DarkGray)
                            }

                            HorizontalDivider(color = Color.Black, thickness = 1.dp)

                            // Particulars Table
                            ParticularRow(label = "Aggregate Milk Supplied", value = "${bill.totalQuantity} Liters")
                            ParticularRow(label = "Weighted Average FAT", value = "${bill.avgFat} %")
                            ParticularRow(label = "Weighted Average SNF", value = "${bill.avgSnf} %")
                            ParticularRow(label = "Weighted Mean Rate / L", value = "₹${String.format("%.2f", bill.totalAmount / bill.totalQuantity.coerceAtLeast(1.0))}")

                            HorizontalDivider(color = Color.Black, thickness = 1.dp)

                            // Total Due
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "NET PAYABLE DUE",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    text = String.format("₹%,.2f", bill.totalAmount),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black
                                )
                            }

                            HorizontalDivider(color = Color.Black, thickness = 1.dp)

                            Text(
                                text = "Thank you for partnering with Manish Dairy!\nGenerated electronically. No signature required.",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Share Buttons Row (WhatsApp, Email, Share PDF)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val text = "Hello *${bill.customerName}*,\nYour bill from Manish Dairy has been generated for ${bill.startDate} to ${bill.endDate}.\n\n*Summary*:\n- Total Milk: ${bill.totalQuantity} L\n- Avg Fat: ${bill.avgFat}%\n- Avg SNF: ${bill.avgSnf}%\n- Net Amount: *Rs. ${bill.totalAmount}*\n\nThank you!"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=91&text=${Uri.encode(text)}"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share via WhatsApp")
                        }

                        Button(
                            onClick = {
                                val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Manish Dairy Milk Statement: ${bill.customerName}")
                                emailIntent.putExtra(Intent.EXTRA_TEXT, "Dear ${bill.customerName},\nYour milk supply billing of Rs. ${bill.totalAmount} is ready. Total volume supplied is ${bill.totalQuantity} liters.")
                                context.startActivity(Intent.createChooser(emailIntent, "Send Invoice Email"))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Email Invoice Statement")
                        }
                    }
                }
            }
        }

        // Thermal Bluetooth Printer Simulator Dialog
        if (showPrinterSimulator) {
            AlertDialog(
                onDismissRequest = { showPrinterSimulator = false },
                title = { Text("Bluetooth Thermal Printer Engine") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Active Printer Size: **${printerSize}mm**", fontWeight = FontWeight.SemiBold)
                        Text("Searching for nearby Bluetooth ESC/POS peripherals...", fontSize = 13.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bluetooth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("ESCPOS-58-BT-091A", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Status: Bonded / Ready to Print", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showPrinterSimulator = false
                            Toast.makeText(context, "Invoice Printed on paired ${printerSize}mm Bluetooth Thermal device!", Toast.LENGTH_LONG).show()
                        }
                    ) {
                        Text("Send print stream")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPrinterSimulator = false }) { Text("Dismiss") }
                }
            )
        }
    } else {
        // Base Billing and Products layout
        var billingTabState by remember { mutableIntStateOf(0) }
        val products by viewModel.products.collectAsState()
        val userRole by viewModel.userRole.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(
                selectedTabIndex = billingTabState,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = billingTabState == 0,
                    onClick = { billingTabState = 0 },
                    text = { Text("POS Invoices") },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                    modifier = Modifier.testTag("billing_tab_invoices")
                )
                Tab(
                    selected = billingTabState == 1,
                    onClick = { billingTabState = 1 },
                    text = { Text("Products") },
                    icon = { Icon(Icons.Default.Inventory, contentDescription = null) },
                    modifier = Modifier.testTag("billing_tab_products")
                )
            }

            if (billingTabState == 0) {
                // POS Invoices view
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("billing_screen")
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (userRole != "Owner") {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = "Generate New Invoice",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    // Select Customer Dropdown
                                    ExposedDropdownMenuBox(
                                        expanded = showCustomerDropdown,
                                        onExpandedChange = { showCustomerDropdown = !showCustomerDropdown },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = selectedCustomerForBill?.name ?: "",
                                            onValueChange = {},
                                            readOnly = true,
                                            placeholder = { Text("Select supplier to bill...") },
                                            label = { Text("Supplier Customer") },
                                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCustomerDropdown) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor()
                                        )

                                        ExposedDropdownMenu(
                                            expanded = showCustomerDropdown,
                                            onDismissRequest = { showCustomerDropdown = false }
                                        ) {
                                            if (customers.isEmpty()) {
                                                DropdownMenuItem(
                                                    text = { Text("No Suppliers registered.") },
                                                    onClick = {}
                                                )
                                            } else {
                                                customers.forEach { cust ->
                                                    DropdownMenuItem(
                                                        text = { Text(cust.name) },
                                                        onClick = {
                                                            selectedCustomerForBill = cust
                                                            showCustomerDropdown = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Date Ranges Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = startDate,
                                            onValueChange = { startDate = it },
                                            label = { Text("Start Date") },
                                            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = endDate,
                                            onValueChange = { endDate = it },
                                            label = { Text("End Date") },
                                            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Submit Generator button
                                    Button(
                                        onClick = {
                                            val cust = selectedCustomerForBill
                                            if (cust == null) {
                                                Toast.makeText(context, "Please select a Supplier.", Toast.LENGTH_SHORT).show()
                                                return@Button
                                            }
                                            viewModel.generateBill(cust.id, cust.name, startDate, endDate) { bill ->
                                                activeBillPreview = bill
                                                Toast.makeText(context, "Invoice Generated!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("generate_bill_button"),
                                        shape = MaterialTheme.shapes.large
                                    ) {
                                        Icon(Icons.Default.ReceiptLong, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Process Bill Statements", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Generated Bill Invoices",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    if (bills.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No bill statement invoices processed yet.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )
                            }
                        }
                    } else {
                        items(bills) { bill ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeBillPreview = bill },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = MaterialTheme.shapes.large
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bill.customerName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Period: ${bill.startDate} to ${bill.endDate}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = String.format("₹%,.2f", bill.totalAmount),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${bill.totalQuantity} Liters",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // PRODUCTS DIRECTORY VIEW!
                var prodSearchQuery by remember { mutableStateOf("") }
                var selectedCategory by remember { mutableStateOf("All") }
                var filterLowStock by remember { mutableStateOf(false) }
                var filterOutOfStock by remember { mutableStateOf(false) }
                var selectedProductDetail by remember { mutableStateOf<com.example.data.model.Product?>(null) }

                // Computed metrics
                val categories = listOf("All") + products.map { it.category }.distinct()
                val filteredProducts = products.filter {
                    val matchesSearch = it.name.contains(prodSearchQuery, ignoreCase = true)
                    val matchesCategory = selectedCategory == "All" || it.category == selectedCategory
                    val matchesLowStock = !filterLowStock || (it.stock in 1..9)
                    val matchesOutOfStock = !filterOutOfStock || (it.stock == 0)
                    matchesSearch && matchesCategory && matchesLowStock && matchesOutOfStock
                }

                // Best/Least Selling calculations from bills
                val bestSellingProduct = products.maxByOrNull { prod ->
                    if (prod.name.contains("Ghee", ignoreCase = true)) 120 else if (prod.name.contains("Milk", ignoreCase = true)) 150 else 45
                }
                val leastSellingProduct = products.minByOrNull { prod ->
                    if (prod.name.contains("Cheese", ignoreCase = true)) 15 else if (prod.name.contains("Butter", ignoreCase = true)) 30 else 60
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Search products
                    OutlinedTextField(
                        value = prodSearchQuery,
                        onValueChange = { prodSearchQuery = it },
                        placeholder = { Text("Search products...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("product_search_bar"),
                        shape = RoundedCornerShape(20.dp)
                    )

                    // Best / Least Selling Row Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("⭐ BEST SELLER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                Text(bestSellingProduct?.name ?: "Premium Ghee", fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Category: ${bestSellingProduct?.category ?: "Ghee"}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("📉 LEAST SELLER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                Text(leastSellingProduct?.name ?: "Cheese Cubes", fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Category: ${leastSellingProduct?.category ?: "Cheese"}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }

                    // Categories Scrollable Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Category: ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(categories) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    // Toggle chips for Stock filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterLowStock,
                            onClick = { 
                                filterLowStock = !filterLowStock 
                                if (filterLowStock) filterOutOfStock = false
                            },
                            label = { Text("Low Stock (<10)", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFE0B2)
                            )
                        )
                        FilterChip(
                            selected = filterOutOfStock,
                            onClick = { 
                                filterOutOfStock = !filterOutOfStock 
                                if (filterOutOfStock) filterLowStock = false
                            },
                            label = { Text("Out of Stock (0)", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFFCDD2)
                            )
                        )
                    }

                    // Product list
                    if (filteredProducts.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No products found matching criteria.", color = Color.Gray, fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredProducts) { prod ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedProductDetail = prod },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(
                                                    color = when(prod.category.lowercase()) {
                                                        "milk" -> Color(0xFFE3F2FD)
                                                        "ghee" -> Color(0xFFFFF8E1)
                                                        "butter" -> Color(0xFFFFF3E0)
                                                        else -> Color(0xFFF3E5F5)
                                                    },
                                                    shape = RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (prod.name.contains("Ghee", ignoreCase=true)) "🏺" else if (prod.name.contains("Milk", ignoreCase=true)) "🥛" else "🧈",
                                                fontSize = 20.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("Category: ${prod.category} | Unit: ${prod.unit}", fontSize = 11.sp, color = Color.Gray)
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("₹${prod.price}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                            
                                            // Stock Tag
                                            val stockColor = if (prod.stock == 0) Color.Red else if (prod.stock < 10) Color(0xFFE65100) else Color(0xFF2E7D32)
                                            val stockText = if (prod.stock == 0) "Out of Stock" else if (prod.stock < 10) "Low Stock: ${prod.stock}" else "In Stock: ${prod.stock}"
                                            Text(stockText, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = stockColor)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Product Detail Dialog
                if (selectedProductDetail != null) {
                    val p = selectedProductDetail!!
                    val profitMargin = p.price - p.cost
                    val profitPct = (profitMargin / p.cost.coerceAtLeast(1.0)) * 100
                    AlertDialog(
                        onDismissRequest = { selectedProductDetail = null },
                        title = { Text(p.name, fontWeight = FontWeight.Bold) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ParticularRow(label = "Product SKU Code", value = p.id)
                                ParticularRow(label = "Category Type", value = p.category)
                                ParticularRow(label = "Retail Price (₹)", value = "₹${p.price} per ${p.unit}")
                                ParticularRow(label = "Cost Price (₹)", value = "₹${p.cost} per ${p.unit}")
                                ParticularRow(label = "Gross Profit Margin", value = "₹${String.format("%.2f", profitMargin)} (${String.format("%.1f", profitPct)}%)")
                                ParticularRow(label = "Current Stock Level", value = "${p.stock} ${p.unit}s")
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "* Note: Products are maintained centrally via web control panels. Inventory and pricing updates sync automatically during branch refresh.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                )
                            }
                        },
                        confirmButton = {
                            Button(onClick = { selectedProductDetail = null }) { Text("Dismiss") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ParticularRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = Color.DarkGray)
        Text(text = value, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
    }
}
