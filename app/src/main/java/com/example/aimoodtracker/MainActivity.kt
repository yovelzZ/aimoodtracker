package com.example.aimoodtracker // SESUAIKAN DENGAN NAMA PROJECTMU

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {
                MoodAiApp(this)
            }
        }
    }
}

@Composable
fun MoodAiApp(context: Context) {
    val sharedPref = context.getSharedPreferences("ai_mood_data", Context.MODE_PRIVATE)
    var textInput by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<Map<String, String>>() }

    // Load Data
    LaunchedEffect(Unit) {
        val savedData = sharedPref.getString("history", "[]") ?: "[]"
        val jsonArray = JSONArray(savedData)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            history.add(mapOf(
                "input" to obj.getString("input"),
                "mood" to obj.getString("mood"),
                "advice" to obj.getString("advice")
            ))
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("AI Mood & Mentor", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = textInput,
            onValueChange = { textInput = it },
            label = { Text("Ceritakan harimu atau masalahmu...") },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Contoh: Aku lelah tugas menumpuk") }
        )

        Button(
            onClick = {
                if (textInput.isBlank()) return@Button

                // --- LOGIKA AI RECOMMENDATION (RULE-BASED) ---
                val inputLower = textInput.lowercase()
                val (mood, advice) = when {
                    inputLower.contains("lelah") || inputLower.contains("capek") ->
                        "Kelelahan" to "Istirahatlah 15 menit, jangan lupa minum air putih."
                    inputLower.contains("sedih") || inputLower.contains("galau") ->
                        "Sedih" to "Dengarkan lagu favoritmu atau hubungi teman dekat."
                    inputLower.contains("tugas") || inputLower.contains("kuliah") ->
                        "Stress Tugas" to "Cicil 25 menit lalu istirahat (Teknik Pomodoro)."
                    inputLower.contains("senang") || inputLower.contains("bahagia") || inputLower.contains("berhasil") ->
                        "Bahagia" to "Rayakan keberhasilanmu hari ini dengan makanan enak!"
                    else ->
                        "Netral" to "Tetap konsisten, hari yang tenang adalah hari yang baik."
                }

                val newData = mapOf("input" to textInput, "mood" to mood, "advice" to advice)
                history.add(0, newData)

                // Simpan ke JSON
                val jsonArray = JSONArray()
                history.forEach {
                    val obj = JSONObject()
                    obj.put("input", it["input"])
                    obj.put("mood", it["mood"])
                    obj.put("advice", it["advice"])
                    jsonArray.put(obj)
                }
                sharedPref.edit().putString("history", jsonArray.toString()).apply()

                textInput = ""
            },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        ) {
            Text("Minta Saran AI")
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Riwayat Konsultasi", style = MaterialTheme.typography.titleMedium)

        LazyColumn {
            items(history) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when(item["mood"]) {
                            "Bahagia" -> Color(0xFFE8F5E9)
                            "Sedih", "Kelelahan" -> Color(0xFFFFEBEE)
                            else -> Color(0xFFF5F5F5)
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Kamu: \"${item["input"]}\"", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Analisis AI: ${item["mood"]}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text("Saran AI: ${item["advice"]}", color = Color(0xFF1B5E20))
                    }
                }
            }
        }
    }
}