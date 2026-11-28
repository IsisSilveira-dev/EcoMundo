package com.ecomundo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Leaf = Color(0xFF2E9D59)
private val PaleGreen = Color(0xFFE8F6E9)
private val Sky = Color(0xFFE5F4FF)
private val Sun = Color(0xFFFFD66B)
private val Ink = Color(0xFF244333)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("ecomundo_data", MODE_PRIVATE)
        setContent {
            var points by remember { mutableIntStateOf(prefs.getInt("points", 0)) }
            var completed by remember {
                mutableStateOf(prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet())
            }
            fun award(amount: Int, id: String? = null) {
                if (id == null || id !in completed) {
                    points += amount
                    prefs.edit().putInt("points", points).apply()
                    if (id != null) {
                        completed = completed + id
                        prefs.edit().putStringSet("completed", completed).apply()
                    }
                }
            }
            EcoMundoApp(
                points = points,
                completed = completed,
                onAward = ::award,
                onReset = {
                    points = 0
                    completed = emptySet()
                    prefs.edit().clear().apply()
                }
            )
        }
    }
}

@Composable
private fun EcoMundoApp(
    points: Int,
    completed: Set<String>,
    onAward: (Int, String?) -> Unit,
    onReset: () -> Unit
) {
    var page by remember { mutableStateOf("Início") }
    val tabs = listOf("Início", "Floresta", "Aprender", "Jogos", "Prêmios")
    val icons = listOf(Icons.Filled.Home, Icons.Filled.Park, Icons.Filled.Eco,
        Icons.Filled.Quiz, Icons.Filled.EmojiEvents)

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Leaf,
            secondary = Color(0xFF39A9C9),
            background = Color(0xFFF7FBF6),
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Color(0xFFF7FBF6),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = page == tab,
                            onClick = { page = tab },
                            icon = { Icon(icons[index], contentDescription = tab) },
                            label = { Text(tab, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                when (page) {
                    "Início" -> HomeScreen(points, completed, onAward) { page = it }
                    "Floresta" -> ForestScreen(points)
                    "Aprender" -> LearnScreen()
                    "Jogos" -> QuizScreen(onAward)
                    "Prêmios" -> AwardsScreen(points, completed, onReset)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun Header(points: Int) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Olá, guardião do planeta! 🌎", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("Vamos cuidar do nosso mundo?", color = Color(0xFF648071))
        }
        Surface(color = Sun, shape = RoundedCornerShape(18.dp)) {
            Text("⭐ $points", Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                color = Ink, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeScreen(points: Int, completed: Set<String>, onAward: (Int, String?) -> Unit, navigate: (String) -> Unit) {
    Header(points)
    Spacer(Modifier.height(18.dp))
    Surface(color = PaleGreen, shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🌱", fontSize = 54.sp)
            Text("Bem-vindo ao EcoMundo!", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
            Text("Pequenas atitudes, grandes mudanças.", color = Ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("Você já conquistou $points pontos!", fontWeight = FontWeight.Bold, color = Leaf)
        }
    }
    Spacer(Modifier.height(20.dp))
    SectionTitle("Missões de hoje", "Complete atividades e ganhe pontos")
    val missions = listOf(
        Triple("economia_agua", "💧 Feche a torneira ao escovar os dentes", 10),
        Triple("separar_lixo", "♻️ Separe os resíduos para reciclagem", 15),
        Triple("apagar_luz", "💡 Apague uma luz que não está sendo usada", 10)
    )
    missions.forEach { (id, title, score) ->
        MissionCard(title, score, id in completed) { onAward(score, id) }
    }
    Spacer(Modifier.height(16.dp))
    SectionTitle("Explore o EcoMundo", "Escolha sua próxima aventura")
    FeatureCard("🌳", "Minha floresta", "Veja sua floresta crescer", PaleGreen) { navigate("Floresta") }
    FeatureCard("♻️", "Aprender", "Descubra hábitos sustentáveis", Sky) { navigate("Aprender") }
    FeatureCard("🎮", "Jogar", "Teste seus conhecimentos", Color(0xFFFFF2D6)) { navigate("Jogos") }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
    Text(subtitle, color = Color(0xFF718579), fontSize = 13.sp)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun MissionCard(title: String, score: Int, done: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
                Text("+$score pontos", color = Leaf, fontSize = 12.sp)
            }
            Button(onClick = onClick, enabled = !done, shape = RoundedCornerShape(14.dp)) {
                Text(if (done) "Feito ✓" else "Concluir")
            }
        }
    }
}

@Composable
private fun FeatureCard(emoji: String, title: String, description: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 34.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
                Text(description, color = Ink, fontSize = 13.sp)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Ink)
        }
    }
}

@Composable
private fun ForestScreen(points: Int) {
    val trees = (points / 20).coerceAtMost(30)
    Text("Minha floresta 🌳", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
    Text("Cada 20 pontos ajudam uma nova árvore a aparecer por aqui.", color = Color(0xFF648071))
    Spacer(Modifier.height(16.dp))
    Surface(color = Color(0xFFDDF2D8), shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🌤️", fontSize = 34.sp)
            Text(if (trees == 0) "Sua floresta está esperando!" else "Sua floresta está crescendo!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(12.dp))
            val shown = trees.coerceAtLeast(1).coerceAtMost(12)
            Text(if (trees == 0) "🌱" else "🌳".repeat(shown), fontSize = 29.sp, textAlign = TextAlign.Center)
            Text("$trees árvores virtuais", color = Leaf, fontWeight = FontWeight.Bold)
            Text("$points pontos acumulados", color = Ink)
        }
    }
    Spacer(Modifier.height(18.dp))
    InfoCard("💚", "Continue praticando", "Complete missões, aprenda e responda ao quiz para ganhar pontos e expandir sua floresta.")
    InfoCard("🦋", "Um mundo mais vivo", "Na próxima versão, sua floresta poderá ganhar animais, flores e novas paisagens.")
}

@Composable
private fun LearnScreen() {
    Text("Aprender 🌍", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
    Text("Pequenas escolhas fazem uma grande diferença.", color = Color(0xFF648071))
    Spacer(Modifier.height(14.dp))
    InfoCard("♻️", "Os 5 grupos da coleta seletiva", "Azul: papel. Vermelho: plástico. Verde: vidro. Amarelo: metal. Marrom: resíduos orgânicos.")
    InfoCard("💧", "Economize água", "Tome banhos mais curtos, feche a torneira ao escovar os dentes e conserte vazamentos.")
    InfoCard("💡", "Economize energia", "Apague as luzes ao sair, aproveite a iluminação natural e desligue aparelhos que não estão em uso.")
    InfoCard("🌿", "Reduza e reutilize", "Antes de descartar algo, pense se pode consertar, doar ou usar de outra maneira.")
    InfoCard("🚲", "Escolha deslocamentos mais sustentáveis", "Quando for possível e seguro, caminhe, pedale ou use transporte coletivo.")
}

@Composable
private fun InfoCard(emoji: String, title: String, body: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 27.sp)
                Spacer(Modifier.width(10.dp))
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            Spacer(Modifier.height(7.dp))
            Text(body, color = Color(0xFF536B5D), lineHeight = 21.sp)
        }
    }
}

@Composable
private fun QuizScreen(onAward: (Int, String?) -> Unit) {
    var selected by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var questionIndex by remember { mutableIntStateOf(0) }
    val questions = listOf(
        Triple("Qual lixeira é usada para papel?", listOf("Azul", "Vermelha", "Amarela"), 0),
        Triple("Qual atitude ajuda a economizar água?", listOf("Deixar a torneira aberta", "Fechar a torneira ao escovar os dentes", "Lavar a calçada com mangueira"), 1),
        Triple("O que fazer com um objeto que ainda pode ser usado?", listOf("Jogar no lixo", "Queimar", "Reutilizar ou doar"), 2)
    )
    val q = questions[questionIndex]
    Text("Quiz ecológico 🎮", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
    Text("Responda e teste o que aprendeu!", color = Color(0xFF648071))
    Spacer(Modifier.height(18.dp))
    Surface(color = Color(0xFFFFF2D6), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text("PERGUNTA ${questionIndex + 1} DE ${questions.size}", color = Color(0xFF936A18), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(q.first, fontSize = 20.sp, color = Ink, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            q.second.forEachIndexed { index, answer ->
                val isCorrect = index == q.third
                val bg = if (checked && isCorrect) PaleGreen else Color.White
                Surface(
                    color = bg, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clickable(enabled = !checked) { selected = index }
                ) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected == index, onClick = { if (!checked) selected = index }, enabled = !checked)
                        Text(answer, color = Ink)
                    }
                }
            }
            if (checked) {
                Spacer(Modifier.height(8.dp))
                Text(if (selected == q.third) "Muito bem! Você ganhou 10 pontos! 🌟" else "Quase! A resposta correta está destacada. Vamos aprender!", color = Leaf, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    if (!checked && selected >= 0) {
                        checked = true
                        if (selected == q.third) onAward(10, "quiz_$questionIndex")
                    } else if (checked) {
                        questionIndex = (questionIndex + 1) % questions.size
                        selected = -1
                        checked = false
                    }
                },
                enabled = checked || selected >= 0,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (checked) "Próxima pergunta" else "Conferir resposta") }
        }
    }
}

@Composable
private fun AwardsScreen(points: Int, completed: Set<String>, onReset: () -> Unit) {
    Text("Minhas conquistas 🏆", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
    Text("Cada atitude conta. Continue fazendo a diferença!", color = Color(0xFF648071))
    Spacer(Modifier.height(14.dp))
    Surface(color = PaleGreen, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⭐", fontSize = 42.sp)
            Text("$points pontos", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = Leaf)
            Text("${completed.size} atividades concluídas", color = Ink)
        }
    }
    Spacer(Modifier.height(12.dp))
    val awards = listOf(
        Triple("🌱", "Primeiro passo", points >= 10),
        Triple("🌿", "Amigo da natureza", points >= 50),
        Triple("🌳", "Guardião do planeta", points >= 100),
        Triple("🏅", "Protetor dedicado", completed.size >= 5)
    )
    awards.forEach { (emoji, title, unlocked) ->
        Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(
            containerColor = if (unlocked) PaleGreen else Color.White
        )) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 30.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, color = Ink)
                    Text(if (unlocked) "Conquista desbloqueada!" else "Continue acumulando pontos", fontSize = 12.sp, color = Color(0xFF648071))
                }
                if (unlocked) Icon(Icons.Filled.CheckCircle, contentDescription = "Desbloqueada", tint = Leaf)
                else Icon(Icons.Filled.Lock, contentDescription = "Bloqueada", tint = Color.Gray)
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
        Text("Reiniciar progresso de teste")
    }
    Text("Atenção: esta opção apaga os pontos e atividades salvos neste aparelho.", fontSize = 11.sp, color = Color.Gray)
}
