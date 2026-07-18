package com.momirvig.manaprint

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private data class CreatureCard(val name: String, val typeLine: String, val imageUrl: String, val scryfallUrl: String)

private val APIKEY = "MOMIRSMACHINE" //Change this if you're modifying this. It'll reduce API Overusage errors
private val MachineBlue = Color(0xFF55C8E7)
private val MachineGreen = Color(0xFF98D86D)
private val IslandCircuit = Color(0xFF071D28)
private val ForestCircuit = Color(0xFF163A34)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = MachineGreen,
                secondary = MachineBlue,
                surface = Color(0xFF10313A),
                onSurface = Color(0xFFE4F7EA),
                onPrimary = IslandCircuit
            )) { ManaPrintScreen() }
        }
    }
}

@Composable
private fun ManaPrintScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var manaValue by rememberSaveable { mutableIntStateOf(1) }
    var printerName by rememberSaveable { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Choose a mana value, then print a creature.") }
    var loading by remember { mutableStateOf(false) }
    var showPrinterPicker by remember { mutableStateOf(false) }
    var printers by remember { mutableStateOf<List<String>>(emptyList()) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            printers = pairedIvyPrinters(context)
            showPrinterPicker = true
        } else status = "Nearby devices permission is needed to view paired printers."
    }

    if (showPrinterPicker) {
        AlertDialog(
            onDismissRequest = { showPrinterPicker = false },
            title = { Text("Choose paired printer") },
            text = {
                if (printers.isEmpty()) Text("No printer is paired. Pair it in Android Bluetooth settings, then try again.")
                else Column { printers.forEach { name -> Text(name, Modifier
                    .fillMaxWidth()
                    .clickable {
                        printerName = name; showPrinterPicker = false; status =
                        "$name selected and ready for a direct connection."
                    }
                    .padding(vertical = 14.dp)) } }
            },
            confirmButton = { TextButton(onClick = { showPrinterPicker = false }) { Text("Close") } }
        )
    }

    Scaffold(containerColor = Color.Transparent) { padding ->
        Box(Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(IslandCircuit, ForestCircuit, IslandCircuit)))) {
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xD9133D44)), shape = RoundedCornerShape(24.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.momir_portrait), "Momir", Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(16.dp)))
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("Momir's Machine", style = MaterialTheme.typography.headlineSmall, color = MachineGreen, fontWeight = FontWeight.Bold)
                        Text("Play Momir Basic, in paper", style = MaterialTheme.typography.labelSmall, color = MachineBlue, fontWeight = FontWeight.Bold)
                        Text("\uD83D\uDD8C UDON", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            AssistChip(onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                else { printers = pairedIvyPrinters(context); showPrinterPicker = true }
            }, label = { Text(printerName ?: "Connect Printer}") }, colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF164E53), labelColor = Color.White))

            Card(colors = CardDefaults.cardColors(containerColor = Color(0xC8184545)), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("MANA VALUE:", style = MaterialTheme.typography.labelLarge, color = MachineBlue, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledIconButton(onClick = { manaValue = (manaValue - 1).coerceAtLeast(1) }, enabled = manaValue > 1 && !loading, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF266F70))) { Text("−", style = MaterialTheme.typography.headlineMedium) }
                        Text("$manaValue", modifier = Modifier.padding(horizontal = 34.dp), style = MaterialTheme.typography.displayLarge, color = MachineGreen, fontWeight = FontWeight.Bold)
                        FilledIconButton(onClick = { manaValue = (manaValue + 1).coerceAtMost(16) }, enabled = manaValue < 16 && !loading, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF266F70))) { Text("+", style = MaterialTheme.typography.headlineMedium) }
                    }
                }
            }
            Button(
                onClick = {
                    val selected = printerName
                    if (selected == null) { status = "Pair a printer first."; return@Button }
                    loading = true; status = "Finding a random creature…"
                    scope.launch {
                        runCatching {
                            val creature = fetchRandomCreature(manaValue)
                            status = "Dealt ${creature.name}. Downloading its image…"
                            val device = BluetoothAdapter.getDefaultAdapter().bondedDevices.firstOrNull { (it.name ?: it.address) == selected } ?: error("Selected printer is no longer paired")
                            val bitmap = withContext(Dispatchers.IO) { downloadBitmap(creature.imageUrl) }
                            withContext(Dispatchers.IO) { Ivy2Printer(device).print(bitmap) { status = it } }
                        }.onFailure { status = "Couldn’t print: ${it.message ?: "network or printer error"}" }
                        loading = false
                    }
                }, modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp), enabled = !loading, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = MachineGreen, contentColor = IslandCircuit)
            ) { if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = IslandCircuit) else Text("ACTIVATE THE MACHINE!", fontWeight = FontWeight.Bold) }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xA8163F46)), shape = RoundedCornerShape(14.dp)) {
                Text(status, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD3F7E4))
            }
        }
        }
    }
}

@SuppressLint("MissingPermission")
private fun pairedIvyPrinters(context: Context): List<String> {
    val adapter = BluetoothAdapter.getDefaultAdapter() ?: return emptyList()
    return adapter.bondedDevices.map { it.name ?: it.address }
        //Remove the Below line to Allow test connecting other printers. I am not responisble for what happens
        .filter { it.contains("ivy", true) || it.contains("canon", true) || it.contains("zoemini", true) }
        .sorted()
}

private suspend fun fetchRandomCreature(manaValue: Int): CreatureCard = withContext(Dispatchers.IO) {
    val query = URLEncoder.encode(
        //Change the below line to change the Scryfall query. Do you want to momir for Instants instead? Try ir out!
        "t:creature mv=$manaValue -is:funny game:paper prefer:default prefer:newest prefer:notuniversesbeyond",
        "UTF-8"
    )
    val connection = (URL("https://api.scryfall.com/cards/random?q=$query").openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000; readTimeout = 15_000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", APIKEY)
    }
    try {
        if (connection.responseCode !in 200..299) error("Scryfall returned HTTP ${connection.responseCode}")
        val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val images = json.optJSONObject("image_uris") ?: json.optJSONArray("card_faces")?.optJSONObject(0)?.optJSONObject("image_uris") ?: error("No printable card image returned")
        CreatureCard(json.getString("name"), json.getString("type_line"), images.getString("large"), json.getString("scryfall_uri"))
    } finally { connection.disconnect() }
}

private fun downloadBitmap(imageUrl: String): Bitmap {
    val connection = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
        connectTimeout = 20_000; readTimeout = 30_000
        setRequestProperty("Accept", "image/avif,image/webp,image/*,*/*;q=0.8")
        setRequestProperty("User-Agent", APIKEY)
    }
    try {
        if (connection.responseCode !in 200..299) error("Card image server returned HTTP ${connection.responseCode}")
        return BitmapFactory.decodeStream(connection.inputStream)?.copy(Bitmap.Config.ARGB_8888, false)
            ?: error("Card image data could not be decoded")
    } finally { connection.disconnect() }
}
