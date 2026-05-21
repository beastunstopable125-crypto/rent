package com.manage.rent.ui.screens.tenants

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.manage.rent.data.model.Tenant
import com.manage.rent.ui.components.RentBottomBar
import com.manage.rent.ui.screens.dashboard.DashboardViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantListScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val tenants by viewModel.filteredTenants.collectAsState()
    val houses by viewModel.houses.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isRecordingPayment by viewModel.isRecordingPayment.collectAsState()
    val isAddingTenant by viewModel.isAddingTenant.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = Color(0xFF0F172A),
        topBar = {
            Column(modifier = Modifier.background(Color(0xFF0F172A))) {
                TopAppBar(
                    title = { Text("Property Tenants", fontWeight = FontWeight.Bold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
                
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.toggleAddTenant(true) },
                containerColor = Color(0xFF3B82F6),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.PersonAdd, null)
            }
        },
        bottomBar = {
            RentBottomBar(navController)
        }
    ) { padding ->
        if (tenants.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PeopleOutline, null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No active tenants found", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
            ) {
                items(tenants, key = { it.id }) { tenant ->
                    TenantCard(
                        tenant = tenant,
                        onRecordPayment = { viewModel.startRecordPayment(tenant.id) },
                        onRemove = { 
                            val house = houses.find { it.number == tenant.houseNumber }
                            if (house != null) {
                                viewModel.removeTenant(tenant.id, house.id)
                                Toast.makeText(context, "Tenant Removed", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }

    if (isAddingTenant) {
        AddTenantDialog(
            allHouses = houses,
            onDismiss = { viewModel.toggleAddTenant(false) },
            onConfirm = { name, phone, house, rent ->
                viewModel.addTenant(name, phone, house, rent)
            }
        )
    }

    isRecordingPayment?.let { tenantId ->
        val tenant = tenants.find { it.id == tenantId }
        tenant?.let {
            PaymentDialog(
                tenantName = it.fullName,
                houseNumber = it.houseNumber,
                onDismiss = { viewModel.cancelRecordPayment() },
                onConfirm = { amount ->
                    viewModel.submitPayment(amount, it.id, it.fullName, it.houseNumber)
                    Toast.makeText(context, "Payment Recorded!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, modifier: Modifier) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search by name or house...", color = Color.Gray, fontSize = 14.sp) },
        modifier = modifier.fillMaxWidth(),
        leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, null, tint = Color.Gray)
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color(0xFF1E293B),
            unfocusedContainerColor = Color(0xFF1E293B),
            disabledContainerColor = Color(0xFF1E293B),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}

@Composable
fun TenantCard(tenant: Tenant, onRecordPayment: () -> Unit, onRemove: () -> Unit) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "KE"))
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Profile Placeholder
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tenant.fullName.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(tenant.fullName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Unit ${tenant.houseNumber} • ${tenant.phoneNumber}", color = Color.Gray, fontSize = 12.sp)
                }
                
                StatusBadge(tenant.status)
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Rent Balance", color = Color.Gray, fontSize = 11.sp)
                    Text(currencyFormat.format(tenant.rentBalance), color = if(tenant.rentBalance > 0) Color(0xFFEF4444) else Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Paid", color = Color.Gray, fontSize = 11.sp)
                    Text(currencyFormat.format(tenant.totalPaid), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onRecordPayment,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Icon(Icons.Default.Payments, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pay", fontSize = 13.sp)
                }
                
                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.weight(0.5f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.DeleteOutline, null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when(status) {
        "PAID" -> Color(0xFF10B981)
        "PARTIAL" -> Color(0xFFF59E0B)
        "OVERDUE" -> Color(0xFFEF4444)
        else -> Color(0xFFEF4444)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(status, color = color, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun AddTenantDialog(
    allHouses: List<com.manage.rent.data.model.House>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedHouse by remember { mutableStateOf("") }
    var monthlyRent by remember { mutableStateOf("20000") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E293B),
        titleContentColor = Color.White,
        title = { Text("Add New Tenant", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // ... fields ...
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedHouse,
                        onValueChange = { },
                        label = { Text("Select Apartment Unit") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, null, tint = Color.White)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.Gray,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    // Transparent overlay to catch clicks for the dropdown
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier
                            .background(Color(0xFF1E293B))
                            .fillMaxWidth(0.7f)
                    ) {
                        allHouses.forEach { house ->
                            val status = if (house.isOccupied) "Occupied" else "Vacant"
                            DropdownMenuItem(
                                text = { 
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(house.number, color = Color.White)
                                        Text(status, color = if(house.isOccupied) Color.Red else Color.Green, fontSize = 12.sp)
                                    }
                                },
                                onClick = {
                                    if (!house.isOccupied) {
                                        selectedHouse = house.number
                                        expanded = false
                                    }
                                }
                            )
                        }
                    }
                }
                
                OutlinedTextField(
                    value = monthlyRent,
                    onValueChange = { if (it.all { char -> char.isDigit() }) monthlyRent = it },
                    label = { Text("Monthly Rent (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val rentVal = monthlyRent.toDoubleOrNull() ?: 20000.0
                    if (name.isNotBlank() && phone.isNotBlank() && selectedHouse.isNotBlank()) {
                        onConfirm(name, phone, selectedHouse, rentVal)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
            ) { Text("Create Lease") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}

@Composable
fun MpesaPaymentButton() {
    val context = LocalContext.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = { 
                Toast.makeText(context, "Redirecting to M-Pesa Paybill...", Toast.LENGTH_SHORT).show()
            },
            enabled = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF10B981),
                contentColor = Color.White
            )
        ) {
            Icon(Icons.Default.Payment, null)
            Spacer(modifier = Modifier.width(12.dp))
            Text("M-Pesa", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Paybill integration pending",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 10.sp
        )
    }
}

@Composable
fun PaymentDialog(
    tenantName: String,
    houseNumber: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E293B),
        titleContentColor = Color.White,
        title = { Text("Record Payment - Unit $houseNumber") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Receiving payment from $tenantName", fontSize = 14.sp, color = Color.Gray)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { if (it.all { char -> char.isDigit() }) amount = it },
                    label = { Text("Amount (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    prefix = { Text("KES ") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                // M-Pesa Payment Section
                Spacer(modifier = Modifier.height(24.dp))
                MpesaPaymentButton()
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onConfirm(amt)
                },
                enabled = amount.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) { 
                Text("Confirm Payment") 
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}
