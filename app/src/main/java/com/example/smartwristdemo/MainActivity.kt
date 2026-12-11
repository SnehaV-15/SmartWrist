package com.example.smartwristdemo

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartwristdemo.ui.theme.*

class MainActivity : ComponentActivity() {

    private val viewModel: BluetoothViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartWristDemoTheme {
                val userProfile by viewModel.userProfile.collectAsState()
                var isEditingProfile by remember { mutableStateOf(false) }

                val profile = userProfile
                if (profile == null || isEditingProfile) {
                    LoginScreen(
                        initialProfile = profile,
                        onProfileSaved = { newProfile ->
                            viewModel.saveProfile(newProfile)
                            isEditingProfile = false
                        },
                        onCancel = { if (profile != null) isEditingProfile = false }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            TopAppBar(
                                title = { Text("SmartWrist", fontWeight = FontWeight.ExtraBold) },
                                actions = {
                                    IconButton(onClick = { isEditingProfile = true }) {
                                        Icon(Icons.Outlined.Person, contentDescription = "Edit Profile")
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background,
                                    titleContentColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                        }
                    ) { innerPadding ->
                        RootScreen(
                            viewModel = viewModel,
                            userProfile = profile,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RootScreen(viewModel: BluetoothViewModel, userProfile: UserProfile, modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Wearable vitals & risk screening",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = AccentMint,
            divider = {}
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Vitals") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Risk Screener") }
            )
        }

        when (selectedTab) {
            0 -> VitalsScreen(viewModel, modifier = Modifier.padding(24.dp))
            1 -> RiskScreenerScreen(viewModel, userProfile, modifier = Modifier.padding(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    initialProfile: UserProfile?,
    onProfileSaved: (UserProfile) -> Unit,
    onCancel: () -> Unit
) {
    var age by remember { mutableStateOf(initialProfile?.age?.toString() ?: "") }
    var isMale by remember { mutableStateOf(initialProfile?.isMale ?: true) }
    var heightCm by remember { mutableStateOf(initialProfile?.heightCm?.toString() ?: "") }
    var weightKg by remember { mutableStateOf(initialProfile?.weightKg?.toString() ?: "") }
    var familyHistory by remember { mutableStateOf(initialProfile?.familyHistory ?: false) }
    var hadGestational by remember { mutableStateOf(initialProfile?.hadGestationalDiabetes ?: false) }
    var highBp by remember { mutableStateOf(initialProfile?.highBloodPressure ?: false) }
    var active by remember { mutableStateOf(initialProfile?.physicallyActive ?: true) }

    val isFormValid = age.isNotBlank() && heightCm.isNotBlank() && weightKg.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .statusBarsPadding()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (initialProfile != null) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
            }
            Text(
                if (initialProfile == null) "Create Profile" else "Edit Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
        }
        Text(
            "Help us provide accurate health risk screening.",
            fontSize = 14.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceElevatedDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it.filter { c -> c.isDigit() } },
                    label = { Text("Age") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(16.dp))

                Text("Sex", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
                Row {
                    FilterChip(
                        selected = isMale,
                        onClick = { isMale = true },
                        label = { Text("Male") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        selected = !isMale,
                        onClick = { isMale = false },
                        label = { Text("Female") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(16.dp))

                Row {
                    OutlinedTextField(
                        value = heightCm,
                        onValueChange = { heightCm = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Height (cm)") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = weightKg,
                        onValueChange = { weightKg = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))

                SwitchRow("Family history of diabetes", familyHistory) { familyHistory = it }
                if (!isMale) {
                    SwitchRow("Previous gestational diabetes", hadGestational) { hadGestational = it }
                }
                SwitchRow("High blood pressure", highBp) { highBp = it }
                SwitchRow("Physically active", active) { active = it }
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                onProfileSaved(
                    UserProfile(
                        age = age.toIntOrNull() ?: 0,
                        isMale = isMale,
                        heightCm = heightCm.toDoubleOrNull() ?: 0.0,
                        weightKg = weightKg.toDoubleOrNull() ?: 0.0,
                        familyHistory = familyHistory,
                        hadGestationalDiabetes = if (isMale) false else hadGestational,
                        highBloodPressure = highBp,
                        physicallyActive = active
                    )
                )
            },
            enabled = isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentMint, contentColor = Color(0xFF04140F))
        ) {
            Text(if (initialProfile == null) "Start Using SmartWrist" else "Update Profile", fontWeight = FontWeight.Bold)
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun VitalsScreen(viewModel: BluetoothViewModel, modifier: Modifier = Modifier) {
    val connectionState by viewModel.connectionState.collectAsState()
    val latestReading by viewModel.latestReading.collectAsState()
    val pairedDevices by viewModel.pairedDevices.collectAsState()
    var permissionsGranted by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results.values.all { it }
        if (permissionsGranted) viewModel.refreshPairedDevices()
    }

    LaunchedEffect(Unit) {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
        } else {
            arrayOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN)
        }
        permissionLauncher.launch(permissions)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StatusPill(connectionState)
        Spacer(Modifier.height(24.dp))

        when (connectionState) {
            is ConnectionState.Connected -> {
                VitalsCard(latestReading)
                Spacer(Modifier.height(20.dp))
                OutlinedButton(
                    onClick = { viewModel.disconnect() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Disconnect")
                }
            }
            is ConnectionState.Connecting -> {
                Spacer(Modifier.height(40.dp))
                CircularProgressIndicator(color = AccentMint)
                Spacer(Modifier.height(12.dp))
                Text("Connecting to device…", color = TextSecondary)
            }
            else -> {
                if (!permissionsGranted) {
                    EmptyStateCard(
                        icon = Icons.Filled.BluetoothDisabled,
                        title = "Bluetooth permission needed",
                        message = "Grant Bluetooth permission to see paired devices."
                    )
                } else if (pairedDevices.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Filled.BluetoothDisabled,
                        title = "No paired devices",
                        message = "Pair your wrist device in Android Bluetooth settings first."
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.refreshPairedDevices() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentMint, contentColor = Color(0xFF04140F))
                    ) {
                        Text("Refresh")
                    }
                } else {
                    Text(
                        "SELECT YOUR DEVICE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextTertiary,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    DeviceList(pairedDevices) { device -> viewModel.connect(device) }
                }
                if (connectionState is ConnectionState.Error) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        (connectionState as ConnectionState.Error).message,
                        color = StatusDanger,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(state: ConnectionState) {
    val (label, color) = when (state) {
        is ConnectionState.Connected -> "Connected" to StatusGood
        is ConnectionState.Connecting -> "Connecting" to StatusWarning
        is ConnectionState.Error -> "Error" to StatusDanger
        ConnectionState.Disconnected -> "Disconnected" to StatusNeutral
    }
    val animatedColor by animateColorAsState(color, label = "statusColor")

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(animatedColor.copy(alpha = 0.15f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(animatedColor)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, color = animatedColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@SuppressLint("MissingPermission")
@Composable
fun DeviceList(devices: List<BluetoothDevice>, onSelect: (BluetoothDevice) -> Unit) {
    LazyColumn(modifier = Modifier.heightIn(max = 400.dp).fillMaxWidth()) {
        items(devices) { device ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                onClick = { onSelect(device) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceElevatedDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AccentMint.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Bluetooth, contentDescription = null, tint = AccentMint)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            device.name ?: "Unnamed device",
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                        Text(device.address, fontSize = 12.sp, color = TextTertiary)
                    }
                }
            }
        }
    }
}

@Composable
fun VitalsCard(reading: VitalsReading) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevatedDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (reading.bpm == null && reading.temperatureC == null) {
                CircularProgressIndicator(color = AccentMint, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(12.dp))
                Text("Waiting for first reading…", color = TextSecondary)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = StatusDanger,
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        reading.bpm?.toString() ?: "--",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("bpm", fontSize = 16.sp, color = TextSecondary, modifier = Modifier.padding(top = 14.dp))
                }

                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Thermostat, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    val tempText = reading.temperatureC?.let { "%.1f°C".format(it) } ?: "--°C"
                    Text(tempText, color = TextSecondary, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevatedDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(TextTertiary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            Text(message, color = TextSecondary, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiskScreenerScreen(
    viewModel: BluetoothViewModel,
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    val averagedReading by viewModel.averagedReading.collectAsState()

    var age by remember { mutableStateOf(userProfile.age.toString()) }
    var isMale by remember { mutableStateOf(userProfile.isMale) }
    var hadGestational by remember { mutableStateOf(userProfile.hadGestationalDiabetes) }
    var familyHistory by remember { mutableStateOf(userProfile.familyHistory) }
    var highBp by remember { mutableStateOf(userProfile.highBloodPressure) }
    var active by remember { mutableStateOf(userProfile.physicallyActive) }
    var heightCm by remember { mutableStateOf(userProfile.heightCm.toString()) }
    var weightKg by remember { mutableStateOf(userProfile.weightKg.toString()) }
    var result by remember { mutableStateOf<RiskResult?>(null) }

    val isCalculateEnabled = age.isNotBlank() && heightCm.isNotBlank() && weightKg.isNotBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "This tool uses the ADA Type 2 Diabetes Risk Test, enhanced with live vitals data.",
            fontSize = 12.sp,
            color = TextSecondary
        )

        if (averagedReading.bpm != null || averagedReading.temperatureC != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AccentMint.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = AccentMint, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Live 30s Average: ${averagedReading.bpm ?: "--"} BPM, ${averagedReading.temperatureC?.let { "%.1f°C".format(it) } ?: "--°C"}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = AccentMint
                    )
                }
            }
        } else {
            Spacer(Modifier.height(20.dp))
        }

        OutlinedTextField(
            value = age,
            onValueChange = { age = it.filter { c -> c.isDigit() } },
            label = { Text("Age") },
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        Text("Sex", fontSize = 13.sp, color = TextSecondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Male") })
            Spacer(Modifier.width(8.dp))
            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Female") })
        }
        Spacer(Modifier.height(12.dp))

        if (!isMale) {
            SwitchRow("Previous gestational diabetes", hadGestational) { hadGestational = it }
            Spacer(Modifier.height(8.dp))
        }

        SwitchRow("Family history of diabetes", familyHistory) { familyHistory = it }
        Spacer(Modifier.height(8.dp))
        SwitchRow("High blood pressure", highBp) { highBp = it }
        Spacer(Modifier.height(8.dp))
        SwitchRow("Physically active", active) { active = it }
        Spacer(Modifier.height(16.dp))

        Row {
            OutlinedTextField(
                value = heightCm,
                onValueChange = { heightCm = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Height (cm)") },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            OutlinedTextField(
                value = weightKg,
                onValueChange = { weightKg = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Weight (kg)") },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                val answers = RiskAnswers(
                    age = age.toIntOrNull() ?: 0,
                    isMale = isMale,
                    hadGestationalDiabetes = hadGestational,
                    familyHistory = familyHistory,
                    highBloodPressure = highBp,
                    physicallyActive = active,
                    heightCm = heightCm.toDoubleOrNull() ?: 170.0,
                    weightKg = weightKg.toDoubleOrNull() ?: 70.0
                )
                result = DiabetesRiskCalculator.calculate(
                    answers,
                    averagedReading.bpm,
                    averagedReading.temperatureC
                )
            },
            enabled = isCalculateEnabled,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentMint, contentColor = Color(0xFF04140F))
        ) {
            Text("Calculate Risk")
        }

        result?.let {
            Spacer(Modifier.height(24.dp))
            RiskResultCard(it)
        }
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, fontSize = 14.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = AccentMint)
        )
    }
}

@Composable
fun RiskResultCard(result: RiskResult) {
    val color = if (result.isElevated) StatusWarning else StatusGood
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevatedDark)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (result.isElevated) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = color
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Score: ${result.score}/11",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(result.message, color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)

            if (result.vitalsFlagRaised) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(StatusDanger.copy(alpha = 0.15f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Elevated vitals (BPM/Temp) contributed +1 to this score.",
                        color = StatusDanger,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
