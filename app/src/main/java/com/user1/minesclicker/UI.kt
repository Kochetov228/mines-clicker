package com.user1.minesclicker

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.roundToInt

val Bg = Color(0xFF0B0F14)
val Panel = Color(0xFF151C24)
val Panel2 = Color(0xFF1E2833)
val Accent = Color(0xFFB6F09C)
val Gold = Color(0xFFFFC857)
val Danger = Color(0xFFFF5A5F)
val Muted = Color(0xFF7C8A99)

private val NUM_COLORS = listOf(
    Color(0xFF60A5FA), Color(0xFF4ADE80), Color(0xFFF87171), Color(0xFFC084FC),
    Color(0xFFFB923C), Color(0xFF22D3EE), Color(0xFFF472B6), Color(0xFFE5E7EB)
)

enum class Scr { HOME, LEVELS, FREE, GAME, RESULT, SHOP, MODS, PRESTIGE }

data class FakeAd(
    val title: String,
    val emoji: String,
    val body: String,
    val cta: String,
    val color: Color
)

val FAKE_ADS = listOf(
    FakeAd("СУПЕР-ПУЗЫРИКИ 4", "🫧", "Лопай пузыри! 99% игроков не проходят 3-й уровень. А ты?", "ИГРАТЬ", Color(0xFF2563EB)),
    FakeAd("ФЕРМА ДЕДА МАКСА", "🚜", "Дед уже собрал 12 тонн картошки. А ты?", "ПОМОЧЬ ДЕДУ", Color(0xFF16A34A)),
    FakeAd("ТЫ 1 000 000-Й ИГРОК!", "🎁", "Забери приз! (приз закончился в 2019 году)", "ЗАБРАТЬ", Color(0xFFDC2626)),
    FakeAd("ОЧИСТКА 3000 PRO", "🧹", "Освободи 47 ГБ! Приложение попросит всего 12 разрешений.", "СКАЧАТЬ", Color(0xFF7C3AED)),
    FakeAd("ПОХУДЕЙ НА 20 КГ", "🥗", "Врачи в шоке. Диетологи плачут. Кот подозревает.", "ХУДЕТЬ", Color(0xFFF59E0B)),
    FakeAd("ЗАРАБОТОК НА ДИВАНЕ", "🛋", "5 000 ₽/час без вложений (нужны вложения)", "ВЛОЖИТЬ", Color(0xFF0EA5E9)),
    FakeAd("ТАПНИ КОТА", "🐈", "Он ждёт твоего тапа уже 8 лет. Ты серьёзно?", "ТАПНУТЬ", Color(0xFFDB2777)),
    FakeAd("КУРС «САПЁР ЗА 1 ДЕНЬ»", "🎓", "Только сегодня: 149 990 ₽ вместо 149 991 ₽!", "КУПИТЬ", Color(0xFF64748B))
)

class MainActivity : ComponentActivity() {
    private lateinit var game: GameStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = GameStore(applicationContext)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent,
                    background = Bg,
                    surface = Panel,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
                    Root(game)
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (::game.isInitialized) game.persist()
    }
}

fun fmt(n: Long): String = "%,d".format(n).replace(',', ' ')

fun toast(ctx: Context, msg: String) {
    Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
}

private fun pickWorld(game: GameStore): Int {
    var w = 0
    for (i in WORLD_NAMES.indices) if (game.isUnlocked(i, 0)) w = i
    return w
}

@Composable
fun Root(game: GameStore) {
    var scr by remember { mutableStateOf(Scr.HOME) }
    var world by remember { mutableIntStateOf(0) }
    var ad by remember { mutableStateOf<FakeAd?>(null) }
    var rewardAd by remember { mutableStateOf(false) }
    var bannerIdx by remember { mutableIntStateOf(0) }
    val ctx = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            game.tick(System.currentTimeMillis())
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            bannerIdx = (bannerIdx + 1) % FAKE_ADS.size
        }
    }

    BackHandler(enabled = scr != Scr.HOME) {
        if (scr == Scr.GAME) game.abort()
        scr = Scr.HOME
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .safeDrawingPadding()
    ) {
        Box(Modifier.weight(1f)) {
            when (scr) {
                Scr.HOME -> HomeScreen(
                    game = game,
                    onPlay = {
                        world = pickWorld(game)
                        scr = Scr.LEVELS
                    },
                    onShop = { scr = Scr.SHOP },
                    onMods = { scr = Scr.MODS },
                    onPrestige = { scr = Scr.PRESTIGE },
                    onFree = { scr = Scr.FREE },
                    onAdBlock = {
                        if (game.buyAdBlock()) toast(ctx, "ADD BLOCK активен 7 дней. Реклама ушла.")
                        else toast(ctx, "Нужна 1 деньга. Заработай на боссе или престиже.")
                    },
                    onRewardAd = { rewardAd = true }
                )
                Scr.LEVELS -> LevelsScreen(
                    game = game,
                    world = world,
                    onWorld = { world = it },
                    onLevel = { w, l ->
                        if (game.startLevel(w, l)) scr = Scr.GAME
                    },
                    onBack = { scr = Scr.HOME }
                )
                Scr.GAME -> GameScreen(
                    game = game,
                    onExit = {
                        val back = if (game.freePlay) Scr.FREE else Scr.LEVELS
                        game.abort()
                        scr = back
                    },
                    onEnd = { scr = Scr.RESULT }
                )
                Scr.FREE -> FreeScreen(
                    game = game,
                    onStart = { idx -> if (game.startFree(idx)) scr = Scr.GAME },
                    onBack = { scr = Scr.HOME }
                )
                Scr.RESULT -> ResultScreen(
                    game = game,
                    onClaim = {
                        scr = if (game.freePlay) Scr.FREE else Scr.LEVELS
                        if (game.shouldShowAd()) ad = FAKE_ADS.random()
                    },
                    onRetry = {
                        if (game.retry()) scr = Scr.GAME else scr = Scr.LEVELS
                    }
                )
                Scr.SHOP -> ShopScreen(game, onBack = { scr = Scr.HOME })
                Scr.MODS -> ModsScreen(game, onBack = { scr = Scr.HOME })
                Scr.PRESTIGE -> PrestigeScreen(game, onBack = { scr = Scr.HOME })
            }

            ad?.let { FakeAdOverlay(it) { ad = null } }
            if (rewardAd) RewardAdOverlay {
                rewardAd = false
                game.addCoins(300)
                toast(ctx, "+300 монет за просмотр (спасибо, что потерпел)")
            }
        }

        if (!game.adFree() && scr != Scr.GAME && scr != Scr.RESULT) {
            BannerAd(FAKE_ADS[bannerIdx]) {
                if (game.buyAdBlock()) toast(ctx, "ADD BLOCK активен 7 дней")
                else toast(ctx, "Нужна 1 деньга")
            }
        }
    }
}

// ---------- Главный экран ----------

@Composable
fun HomeScreen(
    game: GameStore,
    onPlay: () -> Unit,
    onFree: () -> Unit,
    onShop: () -> Unit,
    onMods: () -> Unit,
    onPrestige: () -> Unit,
    onAdBlock: () -> Unit,
    onRewardAd: () -> Unit
) {
    val s = game.s
    val ctx = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("⛏ МИНЫ И МИЛЛИОНЫ", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Accent)
        Text("сапёр-кликер · 40 модов · офлайн", fontSize = 11.sp, color = Muted)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatChip("💰", fmt(s.coins), Modifier.weight(1f))
            StatChip("💎", "${s.dengi}", Modifier.weight(1f))
            StatChip("🔁", "x${"%.2f".format(1 + 0.15 * s.prestige)}", Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Panel)
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("КЛИКЕР", fontSize = 11.sp, color = Muted, letterSpacing = 2.sp)
                Text(
                    "+${Math.round(game.clickPower())} монеты за тык",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val g = game.click()
                        if (g == 0L) toast(ctx, "Энергия кончилась. Подожди или прокачай кофе.")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
                ) {
                    Text("⛏ КОПАТЬ", fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (s.energy / game.energyMax()).toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Accent
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Энергия ${s.energy.toInt()}/${game.energyMax().toInt()} · +${"%.1f".format(game.energyRegen())}/с",
                    fontSize = 11.sp,
                    color = Muted,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "Автомат: +${"%.1f".format(game.passive())}/сек · офлайн: +${(10 * game.upLevel("idle"))}%",
                    fontSize = 11.sp,
                    color = Muted,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onPlay,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Danger, contentColor = Color.White)
        ) {
            Text("▶ ИГРАТЬ · УРОВНИ", fontSize = 18.sp, fontWeight = FontWeight.Black)
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onFree,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Panel2, contentColor = Color.White)
        ) {
            Text("🎯 СВОБОДНАЯ ИГРА · КЛАССИКА", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton("🛠 Апгрейды", Modifier.weight(1f), onShop)
            SmallButton("🎲 Моды (${s.activeMods.size}/${game.modSlots()})", Modifier.weight(1f), onMods)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton("🔄 Престиж", Modifier.weight(1f), onPrestige)
            SmallButton("🏆 ${s.achievements.size}/8", Modifier.weight(1f)) {
                toast(ctx, "Ачивки: ${if (s.achievements.isEmpty()) "пока пусто" else s.achievements.joinToString()}")
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Panel2)
        ) {
            Column(Modifier.padding(14.dp)) {
                if (game.adFree()) {
                    Text("✅ Реклама отключена", fontWeight = FontWeight.Bold, color = Accent)
                    Text(
                        "Осталось ${game.adFreeDaysLeft()} дн. Продлить — 1 💎",
                        fontSize = 12.sp,
                        color = Muted
                    )
                    if (s.dengi >= 1) {
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onAdBlock, colors = ButtonDefaults.buttonColors(containerColor = Panel)) {
                            Text("ПРОДЛИТЬ ADD BLOCK · 1 💎", fontSize = 12.sp)
                        }
                    }
                } else {
                    Text("ADD BLOCK", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Gold)
                    Text(
                        "Подписка без рекламы: 1 💎 за 7 дней. Пародия на подписку — но работает.",
                        fontSize = 12.sp,
                        color = Muted
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onAdBlock,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                    ) {
                        Text("КУПИТЬ ЗА 1 💎", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = onRewardAd, modifier = Modifier.fillMaxWidth()) {
                        Text("▶ Посмотреть рекламу за 300 💰", color = Accent, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Реклама в игре ненастоящая: это пародия. Приложение вообще без интернета.",
            fontSize = 10.sp,
            color = Muted.copy(alpha = 0.8f)
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun StatChip(emoji: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 16.sp)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun SmallButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Panel2, contentColor = Color.White),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
    ) {
        Text(text, fontSize = 12.sp)
    }
}

// ---------- Уровни ----------

@Composable
fun LevelsScreen(
    game: GameStore,
    world: Int,
    onWorld: (Int) -> Unit,
    onLevel: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Назад", color = Muted) }
            Spacer(Modifier.weight(1f))
            Text("УРОВНИ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text("⭐ ${game.totalStars()}", color = Gold, fontSize = 13.sp)
        }

        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WORLD_NAMES.forEachIndexed { i, name ->
                val sel = i == world
                val open = game.isUnlocked(i, 0)
                Card(
                    modifier = Modifier.clickable { if (open) onWorld(i) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            sel -> Accent
                            open -> Panel
                            else -> Panel.copy(alpha = 0.5f)
                        }
                    )
                ) {
                    Column(
                        Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            WORLD_EMOJI[i],
                            fontSize = 16.sp
                        )
                        Text(
                            name,
                            fontSize = 11.sp,
                            color = if (sel) Color.Black else if (open) Color.White else Muted,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LEVELS_PER_WORLD) { l ->
                val unlocked = game.isUnlocked(world, l)
                val stars = game.starsOf(world, l)
                val boss = l == LEVELS_PER_WORLD - 1
                Card(
                    modifier = Modifier
                        .height(86.dp)
                        .clickable(enabled = unlocked) { onLevel(world, l) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            !unlocked -> Panel.copy(alpha = 0.45f)
                            boss -> Color(0xFF3A1418)
                            else -> Panel
                        }
                    )
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (!unlocked) {
                            Text("🔒", fontSize = 18.sp)
                        } else {
                            Text(
                                if (boss) "👑 ${l + 1}" else "${l + 1}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                if (stars > 0) "★".repeat(stars) + "☆".repeat(3 - stars) else "☆☆☆",
                                fontSize = 10.sp,
                                color = Gold,
                                maxLines = 1
                            )
                            Text(
                                fmt(game.levelReward(world, l)),
                                fontSize = 9.sp,
                                color = Muted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- Свободная игра ----------

@Composable
fun FreeScreen(game: GameStore, onStart: (Int) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Назад", color = Muted) }
            Spacer(Modifier.weight(1f))
            Text("СВОБОДНАЯ ИГРА", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text("⭐ ${game.totalStars()}", color = Gold, fontSize = 12.sp)
        }
        Text(
            "Классический сапёр: выбирай размер поля и количество мин. Награда зависит от сложности.",
            fontSize = 11.sp,
            color = Muted
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PRESETS.size) { idx ->
                val p = PRESETS[idx]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Panel)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(p.emoji, fontSize = 26.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                            Text("${p.size}×${p.size} · ${p.mines} мин", fontSize = 11.sp, color = Muted)
                        }
                        Button(
                            onClick = { onStart(idx) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
                        ) {
                            Text("ИГРАТЬ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ---------- Игровое поле ----------

@Composable
fun GameScreen(game: GameStore, onExit: () -> Unit, onEnd: () -> Unit) {
    val b = game.board
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val ctx = LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            delay(200)
            now = System.currentTimeMillis()
        }
    }
    LaunchedEffect(game.finished) {
        if (game.finished) onEnd()
    }
    if (b == null) return

    val limit = game.timeLimitMs()
    val elapsed = game.elapsedMs(now)

    Column(Modifier.fillMaxSize().padding(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onExit) { Text("← Выйти", color = Muted, fontSize = 12.sp) }
            Spacer(Modifier.weight(1f))
            Text(
                if (game.freePlay) PRESETS[game.freePreset].name
                else "${WORLD_NAMES[game.curW]} · ${game.curL + 1}",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 14.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (limit > 0) "⏱ ${(limit - elapsed).coerceAtLeast(0) / 1000}с"
                else "⏱ ${elapsed / 1000}с",
                fontSize = 12.sp,
                color = if (limit > 0 && limit - elapsed < 10_000) Danger else Muted,
                fontFamily = FontFamily.Monospace
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("💣 ${b.mineCount - b.flagsUsed}", fontSize = 12.sp, color = Muted)
            Text("🔓 ${(b.total - b.mineCount - b.revealedCount).coerceAtLeast(0)}", fontSize = 12.sp, color = Muted)
            Text("🛡 ${shieldText(game)}", fontSize = 12.sp, color = Muted)
            Text("💥 ${game.mistakes}", fontSize = 12.sp, color = Muted)
            Spacer(Modifier.weight(1f))
            if (game.has("tax")) Text("🐱 -10%", fontSize = 12.sp, color = Gold)
        }

        if (game.lastEvent.isNotEmpty() && now - game.lastEventAt < 3500) {
            Spacer(Modifier.height(4.dp))
            Text(game.lastEvent, fontSize = 12.sp, color = Gold, fontFamily = FontFamily.Monospace)
        }

        Spacer(Modifier.height(8.dp))

        val shakeDx = if (game.has("shake")) (((now / 150) % 7) - 3).toFloat() * 1.5f else 0f

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .offset(x = shakeDx.dp, y = 0.dp)
            ) {
                val cell: Dp = maxWidth / b.size
                Column {
                    for (y in 0 until b.size) {
                        Row {
                            for (x in 0 until b.size) {
                                val idx = y * b.size + x
                                CellView(game, b, idx, cell, now) { game.tap(idx) }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { game.flagMode = !game.flagMode },
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (game.flagMode) Gold else Panel2,
                    contentColor = if (game.flagMode) Color.Black else Color.White
                )
            ) {
                Text(if (game.flagMode) "🚩 ФЛАГ" else "⛏ КОПАТЬ", fontSize = 12.sp)
            }
            Button(
                onClick = {
                    if (game.has("nohints")) toast(ctx, "Мод «Без подсказок» запрещает")
                    else if (!game.hint()) toast(ctx, "Не хватает монет или клеток")
                },
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Panel2, contentColor = Color.White)
            ) {
                Text(if (game.has("nohints")) "🙈 —" else "💡 ${game.hintCost()}", fontSize = 12.sp)
            }
            if (game.has("panic")) {
                Button(
                    onClick = { game.panic() },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Danger, contentColor = Color.White)
                ) {
                    Text("🚨", fontSize = 14.sp)
                }
            }
        }

        if (game.has("blind")) {
            Text(
                "🕶 Цифры гаснут через ${((6000 - (now - game.startedAt)) / 1000).coerceAtLeast(0)}с",
                fontSize = 10.sp,
                color = Muted
            )
        }
    }
}

private fun shieldText(game: GameStore): String =
    if (game.has("risk") || game.has("noshield") || game.has("hard")) "off" else "${game.shieldLeft}"

@Composable
fun CellView(game: GameStore, b: Board, i: Int, size: Dp, now: Long, onTap: () -> Unit) {
    val blindHidden = game.has("blind") && now - game.startedAt > 6000
    val bg = when {
        b.open[i] -> Color(0xFF0E151C)
        else -> Color(0xFF243040)
    }
    Box(
        modifier = Modifier
            .size(size)
            .padding(1.dp)
            .background(bg, RoundedCornerShape(4.dp))
            .clickable { onTap() },
        contentAlignment = Alignment.Center
    ) {
        val text: String
        val color: Color
        when {
            b.lost && b.mine[i] -> {
                text = if (game.has("cats")) "😾" else "💥"
                color = Danger
            }
            b.won && b.mine[i] -> {
                text = "🚩"
                color = Gold
            }
            b.flag[i] -> {
                text = "🚩"
                color = Gold
            }
            !b.open[i] -> {
                text = ""
                color = Muted
            }
            b.adj[i] == 0 -> {
                text = ""
                color = Muted
            }
            blindHidden -> {
                text = "?"
                color = Muted
            }
            else -> {
                val n = b.shownAdj(i, game.has("lying"))
                text = "$n"
                color = NUM_COLORS[(n - 1).coerceIn(0, NUM_COLORS.size - 1)]
            }
        }
        if (text.isNotEmpty()) {
            Text(
                text,
                fontSize = (size.value * 0.45f).coerceIn(8f, 22f).sp,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1
            )
        }
    }
}

// ---------- Результат ----------

@Composable
fun ResultScreen(game: GameStore, onClaim: () -> Unit, onRetry: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            if (game.resultWin) "ПОБЕДА" else "БУМ",
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            color = if (game.resultWin) Accent else Danger
        )
        if (game.resultWin) {
            if (game.freePlay) {
                Text(
                    "Свободная игра · ${PRESETS[game.freePreset].name}",
                    fontSize = 13.sp,
                    color = Accent
                )
            } else {
                Text(
                    "★".repeat(game.resultStars) + "☆".repeat(3 - game.resultStars),
                    fontSize = 30.sp,
                    color = Gold
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("+${fmt(game.resultCoins)} 💰", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Gold)
            if (game.resultNewBest) {
                Text("Новый рекорд по звёздам", fontSize = 12.sp, color = Accent)
            }
            if (game.resultDengi > 0) {
                Text("+${game.resultDengi} 💎 за босса мира", fontSize = 13.sp, color = Accent)
            }
        } else {
            Text(
                "Минус один щит или жизнь. Пробуй ещё.",
                fontSize = 13.sp,
                color = Muted,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(30.dp))
        if (game.resultWin) {
            Button(
                onClick = onClaim,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
            ) {
                Text("ЗАБРАТЬ НАГРАДУ", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Panel2, contentColor = Color.White)
        ) {
            Text("ИГРАТЬ ЕЩЁ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

// ---------- Магазин ----------

@Composable
fun ShopScreen(game: GameStore, onBack: () -> Unit) {
    val s = game.s
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Назад", color = Muted) }
            Spacer(Modifier.weight(1f))
            Text("УЛУЧШЕНИЯ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text("💰 ${fmt(s.coins)}", color = Gold, fontSize = 12.sp)
        }

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(UPGRADES.size) { idx ->
                val u = UPGRADES[idx]
                val lvl = game.upLevel(u.id)
                val maxed = lvl >= u.max
                val cost = game.upCost(u.id)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Panel)
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(u.emoji, fontSize = 26.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${u.name} · ур. $lvl/${u.max}",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Text(u.desc, fontSize = 11.sp, color = Muted)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { if (!game.buyUpgrade(u.id)) toast(ctx, "Не хватает монет") },
                            enabled = !maxed,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
                        ) {
                            Text(
                                if (maxed) "MAX" else fmt(cost),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- Моды ----------

@Composable
fun ModsScreen(game: GameStore, onBack: () -> Unit) {
    val s = game.s
    val ctx = LocalContext.current
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Назад", color = Muted) }
            Spacer(Modifier.weight(1f))
            Text("МОДЫ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text("${s.activeMods.size}/${game.modSlots()} · ⭐${game.totalStars()}", color = Gold, fontSize = 12.sp)
        }
        Text(
            "Каждый мод увеличивает награду за уровень. Чем больше безумия — тем больше денег.",
            fontSize = 11.sp,
            color = Muted
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(MODS.size) { idx ->
                val m = MODS[idx]
                val unlocked = game.totalStars() >= m.unlockAt
                val on = s.activeMods.contains(m.id)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = unlocked) {
                            if (!game.toggleMod(m.id)) {
                                toast(ctx, "Нет свободного слота (${game.modSlots()})")
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            !unlocked -> Panel.copy(alpha = 0.4f)
                            on -> Color(0xFF1F3A24)
                            else -> Panel
                        }
                    )
                ) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (on) "✅" else if (unlocked) "⬜" else "🔒", fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(m.emoji, fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                m.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (unlocked) Color.White else Muted
                            )
                            Text(
                                if (unlocked) m.desc else "Откроется за ${m.unlockAt} ⭐",
                                fontSize = 10.sp,
                                color = Muted
                            )
                        }
                        Text("+${m.bonus}%", fontSize = 12.sp, color = if (on) Accent else Muted)
                    }
                }
            }
        }
    }
}

// ---------- Престиж ----------

@Composable
fun PrestigeScreen(game: GameStore, onBack: () -> Unit) {
    val s = game.s
    val ctx = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Text("← Назад", color = Muted)
        }
        Spacer(Modifier.height(20.dp))
        Text("🔄 ПРЕСТИЖ", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Accent)
        Spacer(Modifier.height(12.dp))
        Text(
            "Сбрасывает деньги, уровни и апгрейды, но даёт +15% ко всему доходу навсегда.",
            fontSize = 13.sp,
            color = Muted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Текущий престиж", fontSize = 11.sp, color = Muted)
                Text("${s.prestige}", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("множитель x${"%.2f".format(1 + 0.15 * s.prestige)}", fontSize = 12.sp, color = Gold)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Нужно ${max(0, 8 - s.stars.size)} пройденных уровней (сейчас ${s.stars.size})",
            fontSize = 12.sp,
            color = if (game.canPrestige()) Accent else Muted
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (game.prestigeNow()) toast(ctx, "Престиж ${game.s.prestige}. +2 💎")
                else toast(ctx, "Пройди ещё уровней")
            },
            enabled = game.canPrestige(),
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
        ) {
            Text("НОВЫЙ ЗАЕЗД", fontWeight = FontWeight.Black)
        }
    }
}

// ---------- Пародийная реклама ----------

@Composable
fun BannerAd(ad: FakeAd, onRemove: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Panel2)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Реклама · ", fontSize = 8.sp, color = Muted)
        Text(ad.emoji, fontSize = 16.sp)
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(ad.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
            Text(ad.body, fontSize = 8.sp, color = Muted, maxLines = 1)
        }
        TextButton(onClick = onRemove) {
            Text("Убрать · 1💎", fontSize = 9.sp, color = Gold)
        }
    }
}

@Composable
fun FakeAdOverlay(ad: FakeAd, onClose: () -> Unit) {
    var left by remember { mutableIntStateOf(5) }
    var clicked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (left > 0) {
            delay(1000)
            left -= 1
        }
    }
    LaunchedEffect(clicked) {
        if (clicked) {
            while (progress < 99) {
                delay(120)
                progress += 3
            }
            delay(500)
            error = true
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ad.color),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Реклама · пародия", fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
                    Spacer(Modifier.weight(1f))
                    if (left > 0) {
                        Text("✕ через ${left}с", fontSize = 10.sp, color = Color.White.copy(alpha = 0.75f))
                    } else {
                        TextButton(onClick = onClose) {
                            Text("✕ ЗАКРЫТЬ", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(ad.emoji, fontSize = 60.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    ad.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    ad.body,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { clicked = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ad.color)
                ) {
                    Text(ad.cta, fontWeight = FontWeight.Black)
                }
                if (clicked) {
                    Spacer(Modifier.height(8.dp))
                    if (!error) {
                        Text("Загрузка $progress%...", fontSize = 11.sp, color = Color.White)
                    } else {
                        Text(
                            "Ошибка 0xC0FFEE. Попробуйте позже (никогда).",
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Реклама ненастоящая. Интернета у игры нет.", fontSize = 8.sp, color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun RewardAdOverlay(onDone: () -> Unit) {
    var left by remember { mutableIntStateOf(3) }
    LaunchedEffect(Unit) {
        while (left > 0) {
            delay(1000)
            left -= 1
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("▶ РЕКЛАМА", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
            Spacer(Modifier.height(12.dp))
            Text("🐈", fontSize = 70.sp)
            Text(
                "Кот рассказывает о преимуществах кошачьего корма.\nУже 3 минуты.",
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Muted
            )
            Spacer(Modifier.height(20.dp))
            if (left > 0) {
                Text("Награда через $left...", color = Muted, fontSize = 13.sp)
            } else {
                Button(
                    onClick = onDone,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
                ) {
                    Text("ЗАБРАТЬ 300 💰", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
