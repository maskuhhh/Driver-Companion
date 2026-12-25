package id.drivercompanion.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.text.NumberFormat
import java.util.Locale

private val bg = Color(0xFF101827)
private val panel = Color(0xFF1B293B)
private val orange = Color(0xFFFF8A35)
private val green = Color(0xFF55D69E)

class MainActivity : ComponentActivity() {
    private lateinit var db: Db
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val locationGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (locationGranted) {
            // Android 13+ notification permission is requested for a clearer tracking status;
            // location foreground service still displays its system notification.
            ContextCompat.startForegroundService(this, Intent(this, TrackingService::class.java))
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = Db(this)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary=orange, background=bg, surface=panel)) { AppScreen(db, ::startTracking, ::stopTracking) } }
    }
    private fun startTracking() {
        val perms = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        val fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val missing = perms.filter { ContextCompat.checkSelfPermission(this,it) != PackageManager.PERMISSION_GRANTED }
        if (!fineGranted && !coarseGranted) {
            permissionLauncher.launch(missing.toTypedArray())
            return
        }
        // If only notification permission is missing, start anyway; Android will still
        // show the foreground-service notice in the system's active-app/task surfaces.
        ContextCompat.startForegroundService(this, Intent(this, TrackingService::class.java))
    }
    private fun stopTracking() { stopService(Intent(this, TrackingService::class.java)) }
}

@Composable
private fun AppScreen(db: Db, start: () -> Unit, stop: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var refresh by remember { mutableIntStateOf(0) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var expense by remember { mutableStateOf("") }
    var expenseNote by remember { mutableStateOf("") }
    val money = NumberFormat.getCurrencyInstance(Locale("id","ID"))
    val income = remember(refresh) { db.total("orders") }
    val costs = remember(refresh) { db.total("expenses") }
    val orders = remember(refresh) { db.count("orders") }
    val points = remember(refresh) { db.tripPoints() }
    Column(Modifier.fillMaxSize().background(bg).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
            Column { Text("DRIVER COMPANION", color=orange, fontSize=12.sp, fontWeight=FontWeight.Bold); Text("Asisten Driver", color=Color.White, fontSize=24.sp, fontWeight=FontWeight.Bold) }
            Icon(Icons.Default.Settings, null, tint=Color.LightGray)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            MetricCard("Pendapatan", money.format(income), Modifier.weight(1f), green)
            MetricCard("Bersih", money.format(income-costs), Modifier.weight(1f), orange)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            MetricCard("Order", orders.toString(), Modifier.weight(1f), Color.White)
            MetricCard("Titik GPS", points.toString(), Modifier.weight(1f), Color.White)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(6.dp)) {
            listOf("Ringkasan","Order","Biaya","Perjalanan").forEachIndexed { i, label ->
                FilterChip(selected=tab==i, onClick={tab=i}, label={Text(label, fontSize=11.sp)})
            }
        }
        Spacer(Modifier.height(12.dp))
        when(tab) {
            0 -> {
                Text("Aktivitas GPS", color=Color.White, fontWeight=FontWeight.Bold)
                Text("Tracking merekam lokasi perangkat dan menyimpan titik GPS secara lokal.", color=Color.LightGray, fontSize=12.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Button(onClick=start, modifier=Modifier.weight(1f)) { Icon(Icons.Default.PlayArrow,null); Text("Mulai") }
                    OutlinedButton(onClick=stop, modifier=Modifier.weight(1f)) { Icon(Icons.Default.Stop,null); Text("Berhenti") }
                }
                Spacer(Modifier.height(12.dp))
                Text("Catatan", color=Color.White, fontWeight=FontWeight.Bold)
                Text("Data disimpan di perangkat. V1.0 belum mengambil data order otomatis dari Shopee.", color=Color.LightGray, fontSize=12.sp)
            }
            1 -> {
                Text("Tambah order", color=Color.White, fontWeight=FontWeight.Bold)
                OutlinedTextField(amount,{amount=it},label={Text("Nilai order (Rp)")}, keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number), modifier=Modifier.fillMaxWidth())
                OutlinedTextField(note,{note=it},label={Text("Catatan / area (opsional)")}, modifier=Modifier.fillMaxWidth())
                Button(onClick={ val v=amount.toDoubleOrNull(); if(v!=null && v>0){db.add("orders",v,note);amount="";note="";refresh++} }, modifier=Modifier.fillMaxWidth()) { Text("Simpan order") }
                Spacer(Modifier.height(8.dp)); Text("Riwayat order", color=Color.White, fontWeight=FontWeight.Bold)
                LazyColumn { items(db.latest("orders")) { Text(it,color=Color.LightGray,modifier=Modifier.padding(vertical=6.dp)) } }
            }
            2 -> {
                Text("Tambah pengeluaran", color=Color.White, fontWeight=FontWeight.Bold)
                OutlinedTextField(expense,{expense=it},label={Text("Nominal (Rp)")}, keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number), modifier=Modifier.fillMaxWidth())
                OutlinedTextField(expenseNote,{expenseNote=it},label={Text("Kategori / catatan, mis. bensin")}, modifier=Modifier.fillMaxWidth())
                Button(onClick={val v=expense.toDoubleOrNull(); if(v!=null && v>0){db.add("expenses",v,expenseNote,expenseNote);expense="";expenseNote="";refresh++}}, modifier=Modifier.fillMaxWidth()) { Text("Simpan pengeluaran") }
                Spacer(Modifier.height(12.dp)); Text("Total biaya: ${money.format(costs)}",color=orange,fontWeight=FontWeight.Bold)
                LazyColumn { items(db.latest("expenses")) { Text(it,color=Color.LightGray,modifier=Modifier.padding(vertical=6.dp)) } }
            }
            else -> {
                Text("Riwayat perjalanan", color=Color.White, fontWeight=FontWeight.Bold)
                Text("Titik GPS tersimpan: $points", color=green, fontSize=20.sp, fontWeight=FontWeight.Bold)
                Text("Tracking perlu izin lokasi presisi dan notifikasi. Untuk melihat rute pada peta dan menghitung jarak per sesi akan disempurnakan pada iterasi berikutnya.", color=Color.LightGray, fontSize=13.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("V1.0 • Offline • Data tersimpan di perangkat", color=Color.Gray, fontSize=10.sp, modifier=Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier, tint: Color) {
    Card(modifier, colors=CardDefaults.cardColors(containerColor=panel), shape=RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp)) { Text(title,color=Color.LightGray,fontSize=12.sp); Spacer(Modifier.height(5.dp)); Text(value,color=tint,fontSize=18.sp,fontWeight=FontWeight.Bold) }
    }
}
