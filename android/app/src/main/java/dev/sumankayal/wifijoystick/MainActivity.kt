package dev.sumankayal.wifijoystick

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState

private enum class Screen(val label: String) {
    CONTROLLER("Controller"),
    MAPPING("Mapping"),
    PROFILES("Profiles"),
    CONNECT("Connect")
}

private data class Control(val id: String, val label: String)

private data class GameProfile(
    val name: String,
    val mappings: Map<String, String>
)

private val controls = listOf(
    Control("dpad_up", "D-pad Up"),
    Control("dpad_down", "D-pad Down"),
    Control("dpad_left", "D-pad Left"),
    Control("dpad_right", "D-pad Right"),
    Control("a", "A"),
    Control("b", "B"),
    Control("start", "Start"),
    Control("select", "Select"),
    Control("l", "L"),
    Control("r", "R")
)

private val defaultMappings = mapOf(
    "dpad_up" to "W",
    "dpad_down" to "S",
    "dpad_left" to "A",
    "dpad_right" to "D",
    "a" to "J",
    "b" to "K",
    "start" to "Enter",
    "select" to "Shift",
    "l" to "Q",
    "r" to "E"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WiFiJoystickApp()
            }
        }
    }
}

@Composable
private fun WiFiJoystickApp() {
    var screen by remember { mutableStateOf(Screen.CONTROLLER) }
    var activeProfile by remember { mutableStateOf(0) }
    var selectedControl by remember { mutableStateOf("dpad_up") }
    var newProfileName by remember { mutableStateOf("") }
    var simulatedConnected by remember { mutableStateOf(false) }
    val profiles = remember {
        mutableStateListOf(
            GameProfile("Default", defaultMappings),
            GameProfile("GBA Layout", defaultMappings)
        )
    }

    val profile = profiles.getOrElse(activeProfile) { profiles.first() }
    val selected = controls.first { it.id == selectedControl }

    fun updateMapping(controlId: String, key: String) {
        profiles[activeProfile] = profile.copy(
            mappings = profile.mappings + (controlId to key)
        )
    }

    Scaffold(
        topBar = {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("WiFi Joystick", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Wireless keyboard-mapped gamepad",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { item ->
                    NavigationBarItem(
                        selected = screen == item,
                        onClick = { screen = item },
                        icon = {},
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())
        ) {
            when (screen) {
                Screen.CONTROLLER -> ControllerScreen(profile) { screen = Screen.MAPPING }
                Screen.MAPPING -> MappingScreen(
                    profile = profile,
                    selectedControl = selected,
                    onSelectControl = { selectedControl = it },
                    onMappingChanged = { updateMapping(selectedControl, it) }
                )
                Screen.PROFILES -> ProfilesScreen(
                    profiles = profiles,
                    activeProfile = activeProfile,
                    newProfileName = newProfileName,
                    onNameChanged = { newProfileName = it },
                    onSelect = { activeProfile = it },
                    onCreate = {
                        val name = newProfileName.trim()
                        if (name.isNotEmpty() && profiles.none { it.name.equals(name, true) }) {
                            profiles.add(GameProfile(name, defaultMappings))
                            activeProfile = profiles.lastIndex
                            newProfileName = ""
                        }
                    }
                )
                Screen.CONNECT -> ConnectScreen(
                    connected = simulatedConnected,
                    onConnectionToggle = { simulatedConnected = !simulatedConnected }
                )
            }
        }
    }
}

@Composable
private fun ControllerScreen(profile: GameProfile, onOpenMapping: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Controller", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(profile.name, Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
        Text(
            "Touch a control to press it. Open Mapping separately to change its key.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101827))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("LEFT SIDE", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    Text("RIGHT SIDE", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    DPad(profile)
                    FaceButtons(profile)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    GameControl("L", profile.mappings["l"].orEmpty())
                    GameControl("R", profile.mappings["r"].orEmpty())
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GameControl("SELECT", profile.mappings["select"].orEmpty())
                    GameControl("START", profile.mappings["start"].orEmpty())
                }
            }
        }
        OutlinedButton(onClick = onOpenMapping, modifier = Modifier.fillMaxWidth()) {
            Text("Edit button mappings")
        }
    }
}

@Composable
private fun DPad(profile: GameProfile) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GameControl("↑", profile.mappings["dpad_up"].orEmpty(), compact = true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameControl("←", profile.mappings["dpad_left"].orEmpty(), compact = true)
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(48.dp).background(Color(0xFF263449), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Text("✣", color = Color.LightGray) }
            Spacer(Modifier.width(8.dp))
            GameControl("→", profile.mappings["dpad_right"].orEmpty(), compact = true)
        }
        GameControl("↓", profile.mappings["dpad_down"].orEmpty(), compact = true)
    }
}

@Composable
private fun FaceButtons(profile: GameProfile) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GameControl("B", profile.mappings["b"].orEmpty(), round = true)
        GameControl("A", profile.mappings["a"].orEmpty(), round = true)
    }
}

@Composable
private fun GameControl(
    label: String,
    mapping: String,
    compact: Boolean = false,
    round: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = if (round) CircleShape else RoundedCornerShape(12.dp)
    val controlSize = if (round) 64.dp else if (compact) 48.dp else 58.dp

    Surface(
        onClick = {},
        interactionSource = interactionSource,
        modifier = Modifier.size(controlSize),
        shape = shape,
        color = if (pressed) Color(0xFF64748B) else Color(0xFF263449),
        contentColor = Color.White,
        shadowElevation = if (pressed) 0.dp else 3.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(mapping, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
            }
        }
    }
}

@Composable
private fun MappingScreen(
    profile: GameProfile,
    selectedControl: Control,
    onSelectControl: (String) -> Unit,
    onMappingChanged: (String) -> Unit
) {
    var keyText by remember(selectedControl.id, profile.name) {
        mutableStateOf(profile.mappings[selectedControl.id].orEmpty())
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Button mapping", style = MaterialTheme.typography.titleLarge)
        Text(
            "Select a controller control and assign the keyboard key expected by your game.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text("Controller control", style = MaterialTheme.typography.labelLarge)
        controls.forEach { control ->
            OutlinedButton(
                onClick = {
                    onSelectControl(control.id)
                    keyText = profile.mappings[control.id].orEmpty()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "${control.label}   •   ${profile.mappings[control.id] ?: "Unassigned"}" +
                        if (control.id == selectedControl.id) "   ✓" else ""
                )
            }
        }
        Text("Selected: ${selectedControl.label}", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = keyText,
            onValueChange = {
                keyText = it.take(24)
                onMappingChanged(it.trim())
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Keyboard key") },
            placeholder = { Text("e.g. W, Space, Enter") },
            singleLine = true
        )
        Text(
            "This starter uses manual key-name entry. Physical keyboard capture and key validation come later.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfilesScreen(
    profiles: List<GameProfile>,
    activeProfile: Int,
    newProfileName: String,
    onNameChanged: (String) -> Unit,
    onSelect: (Int) -> Unit,
    onCreate: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Game profiles", style = MaterialTheme.typography.titleLarge)
        Text(
            "Keep separate keyboard layouts for different games.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        profiles.forEachIndexed { index, profile ->
            OutlinedButton(onClick = { onSelect(index) }, modifier = Modifier.fillMaxWidth()) {
                Text(profile.name + if (index == activeProfile) "   •   Active" else "")
            }
        }
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = newProfileName,
            onValueChange = onNameChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("New profile name") },
            singleLine = true
        )
        Button(
            onClick = onCreate,
            enabled = newProfileName.isNotBlank() && profiles.none {
                it.name.equals(newProfileName.trim(), true)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Create profile") }
        Text(
            "Prototype limitation: profiles are held in memory and reset when the app process is cleared.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ConnectScreen(connected: Boolean, onConnectionToggle: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Connect to your PC", style = MaterialTheme.typography.titleLarge)
        Text(
            "Use your phone hotspot or another trusted Wi-Fi network. Internet access is not required.",
            style = MaterialTheme.typography.bodyMedium
        )
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SetupStep("1", "Start your phone hotspot")
                SetupStep("2", "Connect your PC to that hotspot")
                SetupStep("3", "Run the WiFi Joystick receiver on the PC")
                SetupStep("4", "Pair using the receiver's QR code or local address")
            }
        }
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Receiver status", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (connected) "Connected (simulated)" else "Not connected",
                    color = if (connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Connection is simulated. This prototype does not open a network connection.",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(onClick = onConnectionToggle, modifier = Modifier.fillMaxWidth()) {
                    Text(if (connected) "Disconnect demo" else "Simulate connection")
                }
            }
        }
    }
}

@Composable
private fun SetupStep(number: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(number, Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium)
    }
}
