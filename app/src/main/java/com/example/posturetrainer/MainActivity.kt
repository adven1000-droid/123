package com.example.posturetrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray

data class Exercise(
    val id: String,
    val name: String,
    val category: String,
    val dose: String,
    val instructions: String,
    val caution: String = "Двигайтесь плавно. Не выполняйте через боль."
)

private val exercises = listOf(
    Exercise("thoracic", "Разгибание грудного отдела на валике", "Мобилизация", "2 × 10",
        "Лягте на спину, поместите валик под грудной отдел и поддерживайте голову руками. Мягко разгибайте грудной отдел через валик. Не компенсируйте движение прогибом поясницы."),
    Exercise("catcow", "Кошка — корова", "Мобилизация", "2 × 10",
        "Встаньте на четвереньки. Плавно округляйте и разгибайте позвоночник в комфортной амплитуде, согласуя движения с дыханием."),
    Exercise("openbook", "Повороты грудного отдела (Open Book)", "Мобилизация", "2 × 10 на сторону",
        "Лягте на бок, согните ноги и вытяните руки перед собой. Отводите верхнюю руку назад, поворачивая грудную клетку. Таз оставляйте относительно неподвижным."),
    Exercise("chest", "Растяжка грудных мышц у дверного проёма", "Растяжка", "2 × 30 секунд",
        "Поставьте предплечья на косяки и мягко перенесите корпус вперёд до ощущения умеренного растяжения. Не прогибайтесь в пояснице."),
    Exercise("hipflexor", "Растяжка сгибателей бедра", "Растяжка", "2 × 30–40 секунд на сторону",
        "Встаньте в положение выпада на одном колене. Слегка подкрутите таз назад, напрягите ягодицу задней ноги и немного перенесите таз вперёд."),
    Exercise("hamstring", "Растяжка задней поверхности бедра", "Растяжка", "2 × 30 секунд на сторону",
        "Лёжа на спине, поднимите одну ногу с помощью ремня или рук. Сохраняйте комфортное положение таза, не тяните через боль."),
    Exercise("row", "Тяга эластичной ленты к животу", "Верх спины", "3 × 12–15",
        "Закрепите ленту перед собой. Потяните локти назад, контролируя лопатки, затем медленно вернитесь. Не поднимайте плечи к ушам."),
    Exercise("ytw", "Упражнение Y–T–W", "Верх спины", "2 × 8 каждого положения",
        "Лёжа на животе или стоя в небольшом наклоне, последовательно расположите руки буквой Y, T и W. Поднимайте руки невысоко, не переразгибая поясницу."),
    Exercise("wall", "Ангел у стены (Wall Angels)", "Верх спины", "2 × 10–12",
        "Встаньте у стены и плавно скользите руками вверх и вниз в доступной амплитуде. Не пытайтесь любой ценой прижать к стене затылок или поясницу."),
    Exercise("deadbug", "Мёртвый жук (Dead Bug)", "Стабилизация", "3 × 8–10 на сторону",
        "Лёжа на спине, поднимите согнутые ноги и руки. Медленно опускайте противоположные руку и ногу, сохраняя контроль корпуса и не допуская переразгибания поясницы."),
    Exercise("birddog", "Птица-собака (Bird Dog)", "Стабилизация", "3 × 10 на сторону",
        "На четвереньках вытяните противоположные руку и ногу. Удерживайте корпус неподвижным 2–3 секунды, затем смените сторону."),
    Exercise("sideplank", "Боковая планка", "Стабилизация", "2 × 20–30 секунд на сторону",
        "Обопритесь на предплечье и поднимите таз. Начните с варианта с согнутыми коленями. Не допускайте провисания таза."),
    Exercise("bridge", "Ягодичный мост", "Ягодицы", "3 × 12–15",
        "Лёжа на спине с согнутыми коленями, напрягите ягодицы и поднимите таз. Остановитесь, когда корпус и бёдра образуют примерно прямую линию; не прогибайтесь в пояснице."),
    Exercise("hipextension", "Отведение ноги назад стоя", "Ягодицы", "2 × 12–15 на сторону",
        "Держась за опору, медленно отведите прямую ногу назад. Сохраняйте корпус неподвижным и не прогибайте поясницу.")
)

private val workoutDays = mapOf(
    "Понедельник" to listOf("thoracic","catcow","openbook","chest","hipflexor","row","ytw","wall","deadbug","birddog","sideplank","bridge"),
    "Среда" to listOf("thoracic","catcow","openbook","chest","hipflexor","hamstring","row","wall","deadbug","birddog","bridge","hipextension"),
    "Пятница" to listOf("thoracic","catcow","openbook","chest","hipflexor","row","ytw","wall","deadbug","birddog","sideplank","bridge","hipextension")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("posture_progress", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                var tab by remember { mutableStateOf(0) }
                var selectedDay by remember { mutableStateOf("Понедельник") }
                var completed by remember {
                    mutableStateOf(
                        runCatching {
                            val arr = JSONArray(prefs.getString("done", "[]"))
                            buildSet { for (i in 0 until arr.length()) add(arr.getString(i)) }
                        }.getOrDefault(emptySet())
                    )
                }
                var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
                fun toggle(key: String) {
                    completed = if (key in completed) completed - key else completed + key
                    val arr = JSONArray()
                    completed.forEach { arr.put(it) }
                    prefs.edit().putString("done", arr.toString()).apply()
                }

                Scaffold(
                    topBar = {
                        TopAppBarCompat(
                            title = "Осанка: тренировки",
                            subtitle = "План на 12 недель"
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                                icon = { Text("✓") }, label = { Text("План") })
                            NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                                icon = { Text("▤") }, label = { Text("Упражнения") })
                            NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                                icon = { Text("▥") }, label = { Text("Прогресс") })
                        }
                    }
                ) { padding ->
                    when (tab) {
                        0 -> PlanScreen(
                            modifier = Modifier.padding(padding),
                            selectedDay = selectedDay,
                            onDay = { selectedDay = it },
                            completed = completed,
                            onToggle = ::toggle,
                            onExercise = { id -> selectedExercise = exercises.firstOrNull { it.id == id } }
                        )
                        1 -> ExerciseScreen(
                            modifier = Modifier.padding(padding),
                            onExercise = { selectedExercise = it }
                        )
                        else -> ProgressScreen(
                            modifier = Modifier.padding(padding),
                            completed = completed,
                            onReset = {
                                completed = emptySet()
                                prefs.edit().remove("done").apply()
                            }
                        )
                    }
                }
                selectedExercise?.let { ex ->
                    AlertDialog(
                        onDismissRequest = { selectedExercise = null },
                        title = { Text(ex.name) },
                        text = {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                Text(ex.category, style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(8.dp))
                                Text("Дозировка: ${ex.dose}", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(ex.instructions)
                                Spacer(Modifier.height(8.dp))
                                Text(ex.caution, style = MaterialTheme.typography.bodySmall)
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { selectedExercise = null }) { Text("Закрыть") }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBarCompat(title: String, subtitle: String) {
    TopAppBar(title = {
        Column {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall)
        }
    })
}

@Composable
private fun PlanScreen(
    modifier: Modifier,
    selectedDay: String,
    onDay: (String) -> Unit,
    completed: Set<String>,
    onToggle: (String) -> Unit,
    onExercise: (String) -> Unit
) {
    val ids = workoutDays[selectedDay].orEmpty()
    val doneToday = ids.count { "$selectedDay:$it" in completed }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Тренировка недели", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Выберите день и отмечайте выполненные упражнения.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            workoutDays.keys.forEach { day ->
                FilterChip(selected = selectedDay == day, onClick = { onDay(day) }, label = { Text(day.take(3)) })
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(progress = { if (ids.isEmpty()) 0f else doneToday.toFloat() / ids.size })
        Text("Выполнено: $doneToday из ${ids.size}", style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(12.dp))
        ids.forEach { id ->
            val ex = exercises.first { it.id == id }
            val key = "$selectedDay:$id"
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = key in completed, onCheckedChange = { onToggle(key) })
                    Column(Modifier.weight(1f)) {
                        Text(ex.name, fontWeight = FontWeight.SemiBold)
                        Text("${ex.category} • ${ex.dose}", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onExercise(id) }) { Text("Как делать") }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SafetyCard()
    }
}

@Composable
private fun ExerciseScreen(modifier: Modifier, onExercise: (Exercise) -> Unit) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("Справочник упражнений", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Нажмите на упражнение, чтобы посмотреть технику и дозировку.")
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(exercises) { ex ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(ex.name, fontWeight = FontWeight.SemiBold)
                            Text("${ex.category} • ${ex.dose}", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { onExercise(ex) }) { Text("Открыть") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressScreen(modifier: Modifier, completed: Set<String>, onReset: () -> Unit) {
    val total = workoutDays.values.sumOf { it.size }
    val count = completed.size
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Ваш прогресс", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("$count", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text("отмеченных выполнений")
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { (count.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) })
                Text("Учёт отмеченных упражнений в трёхдневном шаблоне недели.")
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("План прогрессии на 12 недель", fontWeight = FontWeight.Bold)
        listOf(
            "1–2 недели: освоение техники, 1–2 подхода.",
            "3–4 недели: постепенный переход к 2 подходам.",
            "5–8 недели: 2–3 подхода при хорошей переносимости.",
            "9–12 недели: постепенное увеличение сопротивления, без потери техники."
        ).forEach { Text("• $it", Modifier.padding(vertical = 5.dp)) }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onReset) { Text("Сбросить отметки") }
        Spacer(Modifier.height(12.dp))
        SafetyCard()
    }
}

@Composable
private fun SafetyCard() {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(14.dp)) {
            Text("Важно для безопасности", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Это общий тренировочный план, а не диагностика и не лечение. При структурном кифозе, болезни Шейермана, остеопорозе, беременности, недавней травме или постоянной боли согласуйте упражнения с врачом или физиотерапевтом. Прекратите упражнение при боли, онемении, слабости или головокружении; при новых или нарастающих неврологических симптомах обратитесь за медицинской помощью."
            )
        }
    }
}
