package com.kkscore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.exp
import kotlin.math.pow

private val Bg = Color(0xFF08110E)
private val Panel = Color(0xFF14231D)
private val Green = Color(0xFF35D49A)
private val Muted = Color(0xFF9FB5AA)

data class Fixture(
    val league: String, val home: String, val away: String,
    val homeAvg: Double, val awayAvg: Double,
    val homeCorner: Double, val awayCorner: Double
)

private val demoFixtures = listOf(
    Fixture("Premier League", "Arsenal", "Manchester United", 1.9, 1.2, 6.1, 4.2),
    Fixture("La Liga", "Barcelona", "Real Sociedad", 2.1, 1.0, 6.4, 3.8),
    Fixture("Serie A", "Inter", "Atalanta", 1.8, 1.3, 5.7, 4.6),
    Fixture("Bundesliga", "Bayern Munich", "Werder Bremen", 2.4, 0.9, 7.0, 3.5),
    Fixture("Liga Indonesia", "Persib", "Persija", 1.5, 1.1, 5.0, 4.0)
)

data class Prediction(val homeWin: Double, val draw: Double, val awayWin: Double,
                      val score: String, val expectedCorners: Double, val over25: Double, val btts: Double)

private fun poisson(lambda: Double, k: Int): Double =
    exp(-lambda) * lambda.pow(k) / (1..k).fold(1.0) { acc, n -> acc * n }

private fun predict(f: Fixture): Prediction {
    val h = f.homeAvg.coerceIn(0.1, 4.0)
    val a = f.awayAvg.coerceIn(0.1, 4.0)
    var hw = 0.0; var dr = 0.0; var aw = 0.0
    var best = -1.0; var score = "1-1"
    var over25 = 0.0; var btts = 0.0
    for (i in 0..6) for (j in 0..6) {
        val p = poisson(h, i) * poisson(a, j)
        if (i > j) hw += p else if (i == j) dr += p else aw += p
        if (i + j >= 3) over25 += p
        if (i > 0 && j > 0) btts += p
        if (p > best) { best = p; score = "$i-$j" }
    }
    return Prediction(hw, dr, aw, score, f.homeCorner + f.awayCorner,
        over25, btts)
}

private fun pct(x: Double) = "${(x * 100).toInt()}%"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FootballApp() }
    }
}

@Composable
fun FootballApp() {
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Green,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Jadwal") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.Analytics, null) }, label = { Text("Analisis") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Pengaturan") })
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(18.dp))
                Text("KK SCORE", color = Green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("FOOTBALL FOOTBALL PREDICTOR", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text("Analisis pertandingan berbasis statistik", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(18.dp))
                when (tab) {
                    0 -> FixtureScreen()
                    1 -> AnalysisScreen()
                    else -> SettingsScreen()
                }
            }
        }
    }
}

@Composable
fun FixtureScreen() {
    Text("PERTANDINGAN DEMO", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("Jadwal otomatis akan terhubung ke penyedia data pada tahap berikutnya.",
        color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(demoFixtures) { f ->
            val p = predict(f)
            Card(colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(f.league.uppercase(), color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("${f.home}  vs  ${f.away}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Prediksi skor", color = Muted, fontSize = 11.sp)
                            Text(p.score, color = Green, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total corner estimasi", color = Muted, fontSize = 11.sp)
                            Text("%.1f".format(p.expectedCorners), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("1X2  1: ${pct(p.homeWin)}   X: ${pct(p.draw)}   2: ${pct(p.awayWin)}",
                        color = Color.White, fontSize = 12.sp)
                    Text("Over 2.5: ${pct(p.over25)}   •   BTTS: ${pct(p.btts)}",
                        color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AnalysisScreen() {
    Text("MESIN ANALISIS", color = Green, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    Text("Versi awal menggunakan distribusi Poisson untuk estimasi gol dari angka demo.",
        color = Muted)
    Spacer(Modifier.height(8.dp))
    Text("Tahap integrasi berikutnya akan mengganti angka demo dengan data historis, performa kandang/tandang, statistik corner, dan susunan pemain bila tersedia.",
        color = Color.White)
    Spacer(Modifier.height(14.dp))
    Text("Penting: probabilitas adalah estimasi model, bukan kepastian hasil.", color = Muted, fontSize = 12.sp)
}

@Composable
fun SettingsScreen() {
    Text("PENGATURAN", color = Green, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    listOf("Premier League", "La Liga", "Serie A", "Bundesliga", "Ligue 1",
        "Liga Indonesia", "Liga Champions", "Liga Europa", "Liga lainnya").forEach {
        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(it, Modifier.weight(1f), color = Color.White)
            Text("Aktif", color = Green, fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(10.dp))
    Text("Sumber data API belum dihubungkan. Jangan masukkan API key ke aplikasi Android; gunakan backend aman.",
        color = Muted, fontSize = 12.sp)
}
