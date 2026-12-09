package com.user1.minesclicker

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.pow
import kotlin.random.Random

const val LEVELS_PER_WORLD = 12

val WORLD_NAMES = listOf("Двор", "Шахта", "Завод", "Космос", "АД")
val WORLD_EMOJI = listOf("🏘", "⛏", "🏭", "🚀", "🔥")

data class Save(
    val coins: Long = 0,
    val dengi: Int = 1,
    val energy: Double = 100.0,
    val up: Map<String, Int> = emptyMap(),
    val stars: Map<String, Int> = emptyMap(),
    val activeMods: Set<String> = emptySet(),
    val prestige: Int = 0,
    val adFreeUntil: Long = 0,
    val totalLevels: Int = 0,
    val totalClicks: Long = 0,
    val achievements: Set<String> = emptySet(),
    val lastSeen: Long = 0
)

data class UpgInfo(
    val id: String,
    val name: String,
    val emoji: String,
    val desc: String,
    val base: Long,
    val growth: Double,
    val max: Int
)

val UPGRADES = listOf(
    UpgInfo("pick", "Кирка", "⛏", "+0.5 монеты за клик", 50, 1.55, 25),
    UpgInfo("energy", "Рюкзак", "🎒", "+10 к максимуму энергии", 80, 1.50, 10),
    UpgInfo("regen", "Кофе", "☕", "+0.4 энергии в секунду", 120, 1.60, 10),
    UpgInfo("auto", "Шахтёр-автомат", "🤖", "+1 монета в секунду", 300, 1.70, 25),
    UpgInfo("reward", "Смета", "📋", "+10% награды за уровень", 500, 1.80, 15),
    UpgInfo("shield", "Каска", "⛑", "+1 щит от мины", 1500, 2.40, 5),
    UpgInfo("detector", "Детектор", "📡", "+1 открытая клетка на старте", 800, 2.20, 5),
    UpgInfo("discount", "Купоны", "🏷", "-3% к цене апгрейдов", 2000, 2.20, 10),
    UpgInfo("slot", "Слот мода", "➕", "+1 активный мод", 5000, 3.00, 5),
    UpgInfo("idle", "Ночная смена", "🌙", "+10% офлайн-дохода", 1200, 2.00, 10)
)

data class Preset(val name: String, val emoji: String, val size: Int, val mines: Int)

val PRESETS = listOf(
    Preset("Двор", "🏘", 9, 10),
    Preset("Любитель", "⛏", 12, 25),
    Preset("Профи", "🏭", 16, 40),
    Preset("Хардкор", "🚀", 16, 70),
    Preset("АД", "🔥", 20, 120)
)

data class Mod(
    val id: String,
    val name: String,
    val emoji: String,
    val desc: String,
    val bonus: Int,
    val unlockAt: Int,
    val key: String = ""
)

val MODS = listOf(
    Mod("noflags", "Без флажков", "🚫", "+25%, но флажки запрещены", 25, 0, "noflags"),
    Mod("lying", "Врущие цифры", "🤥", "+60%, каждое третье число врёт на ±1", 60, 10, "lying"),
    Mod("blind", "Слепой сапёр", "🕶", "+50%, цифры видны только 6 секунд", 50, 16, "blind"),
    Mod("timer", "Секундомер", "⏱", "+40%, 60 секунд на уровень", 40, 22, "timer"),
    Mod("risk", "Всё или ничего", "💀", "+100% за уровень, щиты не спасают", 100, 30, "risk"),
    Mod("moving", "Живые мины", "🧨", "+70%, каждые 12 сек добавляется мина", 70, 36, "moving"),
    Mod("tiny", "3×3 АД", "🔥", "+80%, поле 3×3 и 5 мин", 80, 44, "tiny"),
    Mod("teleport", "Телепорт", "✨", "+30%, сам открывает клетки", 30, 18, "teleport"),
    Mod("panic", "Кнопка ПАНИКА", "🚨", "+35%, открывает 3 случайные клетки", 35, 26, "panic"),
    Mod("tax", "Кот-налог", "🐱", "+20%, кот забирает 10% монет", 20, 8, "tax"),
    Mod("dense", "Минный дождь", "☔", "+45%, мин в 1.5 раза больше", 45, 34, "dense"),
    Mod("nohints", "Без подсказок", "🙈", "+15%, подсказки отключены", 15, 14, "nohints"),
    Mod("shake", "Трясучка", "🫨", "+10%, поле трясётся", 10, 6, "shake"),
    Mod("cats", "Мины-котики", "😺", "+5%, мины мяукают", 5, 2, "cats"),
    Mod("bigboard", "Крупная клетка", "🔍", "+25%, поле на 2 больше", 25, 40, "bigboard"),
    Mod("timer40", "Спидран", "🏃", "+55%, 40 секунд на уровень", 55, 56, "timer40"),
    Mod("noshield", "Без страховки", "🪂", "+50%, щиты отключены", 50, 50, "noshield"),
    Mod("hard", "ХАРДКОР", "☠️", "+150%, без флажков, 60 сек, щиты off", 150, 90, "hard"),
    Mod("lucky", "Талисман", "🍀", "+10% монет", 10, 4),
    Mod("night", "Ночная смена", "🌙", "+15% монет", 15, 12),
    Mod("overtime", "Овертайм", "⏰", "+25% монет", 25, 20),
    Mod("helmet", "Каска деда", "⛑", "+10% монет", 10, 24),
    Mod("gloves", "Дырявые перчатки", "🧤", "+30% монет", 30, 28),
    Mod("rusty", "Ржавая кирка", "⛏", "+25% монет", 25, 32),
    Mod("rat", "Хитрая крыса", "🐀", "+35% монет", 35, 38),
    Mod("neighbor", "Соседский вайб", "📻", "+10% монет", 10, 42),
    Mod("sale", "Распродажа мин", "🏷", "+15% монет", 15, 46),
    Mod("dad", "Батя одобряет", "👨", "+20% монет", 20, 48),
    Mod("grandpa", "Режим деда", "👴", "+30% монет", 30, 52),
    Mod("stream", "Стрим на 3 зрителя", "📹", "+20% монет", 20, 54),
    Mod("caster", "Комментатор-пессимист", "🎙", "+25% монет", 25, 58),
    Mod("shaman", "Шаман", "🧙", "+40% монет", 40, 60),
    Mod("crypto", "Крипто-мины", "🪙", "+50% монет", 50, 62),
    Mod("taxman", "Налоговая", "🧾", "+30% монет", 30, 64),
    Mod("turbo", "Турбо-лопата", "🚀", "+60% монет", 60, 66),
    Mod("catassist", "Кот-ассистент", "🐈", "+15% монет", 15, 68),
    Mod("friday", "Пятница", "🍺", "+35% монет", 35, 72),
    Mod("moon", "Луна в Козероге", "🌕", "+25% монет", 25, 76),
    Mod("philosoph", "Мина-философ", "🤔", "+45% монет", 45, 80),
    Mod("skydive", "Без парашюта", "🎈", "+70% монет", 70, 86),
    Mod("billiard", "Бильярдный кий", "🎱", "+40%, шар раскидывает мины", 40, 20, "billiard"),
    Mod("pacman", "Пакман", "🟡", "+45%, съедает мину раз в 7 сек", 45, 32, "pacman"),
    Mod("tetris", "Тетрис", "🟦", "+35%, открывает ряд", 35, 38, "tetris"),
    Mod("worm", "Червячок", "🪱", "+50%, взрыв открывает 3×3", 50, 46, "worm"),
    Mod("bird", "Птица", "🐦", "+30%, открывает столбец", 30, 28, "bird"),
    Mod("mario", "Гриб", "🍄", "+25%, открывает 2 клетки", 25, 24, "mario")
)

val MODS_BY_ID: Map<String, Mod> = MODS.associateBy { it.id }

val CHAOS_KEYS = listOf("billiard", "pacman", "tetris", "worm", "bird", "mario")

class Board(val size: Int, var mineCount: Int, private val seed: Long) {
    val total = size * size
    val mine = BooleanArray(total)
    val adj = IntArray(total)
    val open = BooleanArray(total)
    val flag = BooleanArray(total)

    var started = false
    var lost = false
    var won = false
    var revealedCount = 0
    var flagsUsed = 0
    private var rnd = Random(seed)

    fun neighbors(i: Int): List<Int> {
        val x = i % size
        val y = i / size
        val res = ArrayList<Int>(8)
        for (dy in -1..1) {
            for (dx in -1..1) {
                if (dx == 0 && dy == 0) continue
                val nx = x + dx
                val ny = y + dy
                if (nx in 0 until size && ny in 0 until size) res.add(ny * size + nx)
            }
        }
        return res
    }

    fun start(first: Int) {
        val safeZone = HashSet<Int>()
        safeZone.add(first)
        val around = neighbors(first)
        if (total - (around.size + 1) >= mineCount) safeZone.addAll(around)
        val candidates = (0 until total).filter { it !in safeZone }
        val picked = candidates.shuffled(rnd).take(mineCount.coerceAtMost(candidates.size))
        picked.forEach { mine[it] = true }
        mineCount = picked.size
        recalc()
        started = true
        reveal(first)
    }

    fun recalc() {
        for (i in 0 until total) adj[i] = neighbors(i).count { mine[it] }
    }

    fun reveal(start: Int) {
        val stack = ArrayDeque<Int>()
        stack.addLast(start)
        while (stack.isNotEmpty()) {
            val i = stack.removeLast()
            if (open[i] || flag[i] || mine[i]) continue
            open[i] = true
            revealedCount += 1
            if (adj[i] == 0) {
                neighbors(i).forEach { n ->
                    if (!open[n] && !mine[n] && !flag[n]) stack.addLast(n)
                }
            }
        }
    }

    fun addMine() {
        val free = (0 until total).filter { !mine[it] && !open[it] }
        if (free.isEmpty()) return
        val i = free.random(rnd)
        mine[i] = true
        mineCount += 1
        recalc()
    }

    fun revealRandomSafe(): Boolean {
        val free = (0 until total).filter { !mine[it] && !open[it] && !flag[it] }
        if (free.isEmpty()) return false
        reveal(free.random(rnd))
        return true
    }

    fun minedIndices(): List<Int> = (0 until total).filter { mine[it] }

    fun removeMine() {
        val mines = (0 until total).filter { mine[it] }
        if (mines.isEmpty()) return
        val i = mines.random(rnd)
        mine[i] = false
        mineCount -= 1
        recalc()
    }

    fun moveMine() {
        val mines = (0 until total).filter { mine[it] }
        val free = (0 until total).filter { !mine[it] && !open[it] }
        if (mines.isEmpty() || free.isEmpty()) return
        val from = mines.random(rnd)
        val to = free.random(rnd)
        mine[from] = false
        mine[to] = true
        recalc()
    }

    fun revealRow(y: Int) {
        for (x in 0 until size) {
            val i = y * size + x
            if (!mine[i] && !flag[i]) reveal(i)
        }
    }

    fun revealCol(x: Int) {
        for (y in 0 until size) {
            val i = y * size + x
            if (!mine[i] && !flag[i]) reveal(i)
        }
    }

    fun revealAround(center: Int, radius: Int) {
        val cx = center % size
        val cy = center / size
        for (dy in -radius..radius) {
            for (dx in -radius..radius) {
                val nx = cx + dx
                val ny = cy + dy
                if (nx in 0 until size && ny in 0 until size) {
                    val i = ny * size + nx
                    if (!mine[i] && !flag[i]) reveal(i)
                }
            }
        }
    }

    fun shownAdj(i: Int, lying: Boolean): Int {
        if (!lying) return adj[i]
        val h = (i * 7919 + 104729) % 7
        return when (h) {
            0 -> adj[i] + 1
            1 -> adj[i] - 1
            else -> adj[i]
        }.coerceIn(0, 8)
    }
}

class GameStore(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("mines_clicker", Context.MODE_PRIVATE)

    var s by mutableStateOf(Save())
        private set

    var board by mutableStateOf<Board?>(null)
        private set
    var curW by mutableStateOf(0)
        private set
    var curL by mutableStateOf(0)
        private set

    var flagMode by mutableStateOf(false)
    var mistakes by mutableStateOf(0)
    var startedAt by mutableStateOf(0L)
    var finished by mutableStateOf(false)
    var resultWin by mutableStateOf(false)
    var resultCoins by mutableStateOf(0L)
    var resultStars by mutableStateOf(0)
    var resultDengi by mutableStateOf(0)
    var resultNewBest by mutableStateOf(false)
    var shieldLeft by mutableStateOf(0)
    var freePlay by mutableStateOf(false)
        private set
    var freePreset by mutableStateOf(0)
        private set
    var lastEvent by mutableStateOf("")
        private set
    var lastEventAt by mutableStateOf(0L)
        private set

    private var passiveAcc = 0.0
    private var lastTickAt = System.currentTimeMillis()
    private var lastSaveAt = 0L
    private var lastMineAt = 0L
    private var lastTeleAt = 0L
    private var lastChaosAt = 0L
    private var adCounter = 0
    private val chaosRnd = Random(System.nanoTime())

    init {
        s = load()
        val now = System.currentTimeMillis()
        if (s.lastSeen > 0) {
            val offlineSec = ((now - s.lastSeen) / 1000.0).coerceIn(0.0, 4 * 3600.0)
            if (offlineSec > 10) {
                val gain = passive() * offlineSec * (1.0 + 0.1 * upLevel("idle"))
                if (gain >= 1.0) s = s.copy(coins = s.coins + gain.toLong())
            }
        }
        lastTickAt = now
    }

    // ---------- производные ----------

    fun upLevel(id: String): Int = s.up[id] ?: 0

    fun upCost(id: String): Long {
        val u = UPGRADES.first { it.id == id }
        val raw = u.base * u.growth.pow(upLevel(id))
        val disc = 1.0 - 0.03 * upLevel("discount")
        return max(1L, (raw * disc).toLong())
    }

    fun clickPower(): Double = 1.0 + 0.5 * upLevel("pick")

    fun energyMax(): Double = 100.0 + 10.0 * upLevel("energy")

    fun energyRegen(): Double = 1.0 + 0.4 * upLevel("regen")

    fun passive(): Double {
        val base = upLevel("auto") * 1.0
        return base * (1.0 + 0.15 * s.prestige)
    }

    fun modSlots(): Int = 1 + upLevel("slot")

    fun has(key: String): Boolean = s.activeMods.any { MODS_BY_ID[it]?.key == key }

    fun totalStars(): Int = s.stars.values.sum()

    fun modBonus(): Double =
        1.0 + s.activeMods.sumOf { (MODS_BY_ID[it]?.bonus ?: 0).toDouble() } / 100.0

    fun levelReward(w: Int, l: Int): Long {
        val base = 60.0 * 1.55.pow((w * 4 + l).toDouble())
        val up = 1.0 + 0.1 * upLevel("reward")
        val prest = 1.0 + 0.15 * s.prestige
        return (base * modBonus() * up * prest).toLong()
    }

    fun starsOf(w: Int, l: Int): Int = s.stars["$w-$l"] ?: 0

    fun isUnlocked(w: Int, l: Int): Boolean {
        if (l == 0) {
            if (w == 0) return true
            return starsOf(w - 1, LEVELS_PER_WORLD - 1) > 0
        }
        return starsOf(w, l - 1) > 0
    }

    fun levelSize(w: Int, l: Int): Int = 6 + w * 2 + (l / 4)

    fun levelMines(w: Int, l: Int): Int {
        val size = levelSize(w, l)
        val dens = 0.12 + 0.02 * w + 0.004 * l
        return max(3, (size * size * dens).toInt())
    }

    fun adFree(): Boolean = System.currentTimeMillis() < s.adFreeUntil

    fun adFreeDaysLeft(): Int {
        val ms = s.adFreeUntil - System.currentTimeMillis()
        if (ms <= 0) return 0
        return Math.ceil(ms / 86_400_000.0).toInt()
    }

    fun canPrestige(): Boolean = s.stars.size >= 8

    // ---------- действия ----------

    fun click(): Long {
        if (s.energy < 5.0) return 0
        val gain = Math.round(clickPower())
        s = s.copy(
            coins = s.coins + gain,
            energy = s.energy - 5.0,
            totalClicks = s.totalClicks + 1
        )
        checkAchievements()
        return gain
    }

    fun buyUpgrade(id: String): Boolean {
        val u = UPGRADES.first { it.id == id }
        val lvl = upLevel(id)
        if (lvl >= u.max) return false
        val cost = upCost(id)
        if (s.coins < cost) return false
        s = s.copy(coins = s.coins - cost, up = s.up + (id to (lvl + 1)))
        persist()
        return true
    }

    fun toggleMod(id: String): Boolean {
        val active = s.activeMods.contains(id)
        if (!active && s.activeMods.size >= modSlots()) return false
        s = s.copy(
            activeMods = if (active) s.activeMods - id else s.activeMods + id
        )
        persist()
        return true
    }

    fun buyAdBlock(): Boolean {
        if (s.dengi < 1) return false
        val now = System.currentTimeMillis()
        val start = max(now, s.adFreeUntil)
        s = s.copy(
            dengi = s.dengi - 1,
            adFreeUntil = start + 7L * 86_400_000L
        )
        persist()
        return true
    }

    fun addCoins(n: Long) {
        s = s.copy(coins = s.coins + n)
        persist()
    }

    fun prestigeNow(): Boolean {
        if (!canPrestige()) return false
        s = s.copy(
            prestige = s.prestige + 1,
            coins = 0,
            energy = 100.0,
            up = emptyMap(),
            stars = emptyMap(),
            activeMods = emptySet(),
            totalLevels = 0,
            dengi = s.dengi + 2
        )
        persist()
        return true
    }

    fun startLevel(w: Int, l: Int): Boolean {
        if (!isUnlocked(w, l)) return false
        freePlay = false
        var size = levelSize(w, l)
        var mines = levelMines(w, l)
        if (has("tiny")) {
            size = 3
            mines = 5
        } else {
            if (has("bigboard")) size += 2
            if (has("dense")) mines = (mines * 1.5).toInt()
            mines = mines.coerceAtMost(size * size - 1)
        }
        val b = Board(size, mines, System.currentTimeMillis())
        board = b
        curW = w
        curL = l
        mistakes = 0
        finished = false
        resultWin = false
        resultCoins = 0
        resultStars = 0
        resultDengi = 0
        resultNewBest = false
        flagMode = false
        startedAt = System.currentTimeMillis()
        lastMineAt = startedAt
        lastTeleAt = startedAt
        lastChaosAt = startedAt
        shieldLeft = if (has("noshield") || has("hard") || has("risk")) 0 else upLevel("shield")
        b.started = true
        // первый ход безопасный: открываем центральную клетку
        val center = (size / 2) * size + (size / 2)
        b.start(center)
        val det = upLevel("detector")
        repeat(det) { b.revealRandomSafe() }
        checkWin()
        return true
    }

    fun startFree(index: Int): Boolean {
        val p = PRESETS[index.coerceIn(0, PRESETS.lastIndex)]
        freePlay = true
        freePreset = index.coerceIn(0, PRESETS.lastIndex)
        val b = Board(p.size, p.mines, System.currentTimeMillis())
        board = b
        curW = 0
        curL = 0
        mistakes = 0
        finished = false
        resultWin = false
        resultCoins = 0
        resultStars = 0
        resultDengi = 0
        resultNewBest = false
        flagMode = false
        startedAt = System.currentTimeMillis()
        lastMineAt = startedAt
        lastTeleAt = startedAt
        lastChaosAt = startedAt
        shieldLeft = if (has("noshield") || has("hard") || has("risk")) 0 else upLevel("shield")
        val center = (p.size / 2) * p.size + (p.size / 2)
        b.start(center)
        repeat(upLevel("detector")) { b.revealRandomSafe() }
        checkWin()
        return true
    }

    fun retry(): Boolean = if (freePlay) startFree(freePreset) else startLevel(curW, curL)

    fun freeReward(): Long {
        val p = PRESETS[freePreset.coerceIn(0, PRESETS.lastIndex)]
        val base = 30.0 * p.size + 40.0 * p.mines
        return (base * modBonus() * (1.0 + 0.1 * upLevel("reward")) * (1.0 + 0.15 * s.prestige)).toLong()
    }

    fun tap(i: Int) {
        val b = board ?: return
        if (finished || b.lost || b.won) return
        if (flagMode) {
            toggleFlag(i)
            return
        }
        if (b.flag[i] || b.open[i]) return
        if (!b.started) b.start(i) else if (b.mine[i]) {
            hitMine(i)
            return
        } else b.reveal(i)
        checkWin()
    }

    private fun toggleFlag(i: Int) {
        val b = board ?: return
        if (has("noflags") || has("hard")) return
        if (b.open[i]) return
        val on = !b.flag[i]
        b.flag[i] = on
        b.flagsUsed += if (on) 1 else -1
    }

    private fun hitMine(i: Int) {
        val b = board ?: return
        if (shieldLeft > 0) {
            shieldLeft -= 1
            b.flag[i] = true
            b.flagsUsed += 1
            return
        }
        b.lost = true
        mistakes += 1
        finish(false)
    }

    private fun checkWin() {
        val b = board ?: return
        if (b.revealedCount >= b.total - b.mineCount) {
            b.won = true
            finish(true)
        }
    }

    fun hintCost(): Long = 25L * (curW + 1)

    fun hint(): Boolean {
        if (has("nohints")) return false
        val cost = hintCost()
        if (s.coins < cost) return false
        val b = board ?: return false
        if (!b.revealRandomSafe()) return false
        s = s.copy(coins = s.coins - cost)
        checkWin()
        return true
    }

    fun panic(): Boolean {
        val b = board ?: return false
        if (!b.started || finished) return false
        var any = false
        repeat(3) {
            val free = (0 until b.total).filter { !b.open[it] && !b.flag[it] }
            if (free.isEmpty()) return@repeat
            val i = free.random()
            any = true
            if (b.mine[i]) {
                b.flag[i] = true
                b.flagsUsed += 1
            } else b.reveal(i)
        }
        checkWin()
        return any
    }

    fun abort() {
        board = null
        finished = true
    }

    fun elapsedMs(now: Long): Long = if (startedAt == 0L) 0 else (now - startedAt).coerceAtLeast(0)

    fun timeLimitMs(): Long = when {
        has("hard") -> 60_000
        has("timer40") -> 40_000
        has("timer") -> 60_000
        else -> 0
    }

    fun tick(now: Long) {
        val dt = ((now - lastTickAt).coerceIn(0L, 2000L)) / 1000.0
        lastTickAt = now
        if (dt > 0) {
            val en = (s.energy + energyRegen() * dt).coerceAtMost(energyMax())
            passiveAcc += passive() * dt * (1.0 + 0.1 * upLevel("idle"))
            var coins = s.coins
            if (passiveAcc >= 1.0) {
                val add = passiveAcc.toLong()
                passiveAcc -= add
                coins += add
            }
            if (en != s.energy || coins != s.coins) {
                s = s.copy(energy = en, coins = coins)
            }
        }
        val b = board
        if (b != null && !finished && b.started) {
            if (has("moving") && now - lastMineAt > 12_000) {
                lastMineAt = now
                b.addMine()
            }
            if (has("teleport") && now - lastTeleAt > 12_000) {
                lastTeleAt = now
                b.revealRandomSafe()
                checkWin()
            }
            if (now - lastChaosAt > 7000) {
                val chaos = CHAOS_KEYS.filter { has(it) }
                if (chaos.isNotEmpty()) {
                    lastChaosAt = now
                    val key = chaos[chaosRnd.nextInt(chaos.size)]
                    val msg = when (key) {
                        "billiard" -> {
                            b.moveMine()
                            "🎱 Шар раскидал мины"
                        }
                        "pacman" -> {
                            b.removeMine()
                            "🟡 Пакман съел мину"
                        }
                        "tetris" -> {
                            b.revealRow(chaosRnd.nextInt(b.size))
                            "🟦 Тетрис открыл ряд"
                        }
                        "worm" -> {
                            b.revealAround(chaosRnd.nextInt(b.total), 1)
                            "🪱 Взрыв открыл 3×3"
                        }
                        "bird" -> {
                            b.revealCol(chaosRnd.nextInt(b.size))
                            "🐦 Птица открыла столбец"
                        }
                        else -> {
                            repeat(2) { b.revealRandomSafe() }
                            "🍄 Гриб открыл клетки"
                        }
                    }
                    lastEvent = msg
                    lastEventAt = now
                    checkWin()
                }
            }
            val limit = timeLimitMs()
            if (limit > 0 && now - startedAt > limit) finish(false)
        }
        if (now - lastSaveAt > 5000) {
            lastSaveAt = now
            persist()
        }
    }

    private fun finish(won: Boolean) {
        if (finished) return
        finished = true
        resultWin = won
        if (won) {
            if (freePlay) {
                val gain = freeReward()
                s = s.copy(coins = s.coins + gain)
                resultCoins = gain
                resultStars = 0
                resultNewBest = false
                resultDengi = 0
            } else {
                val key = "$curW-$curL"
            val st = when {
                mistakes == 0 -> 3
                mistakes == 1 -> 2
                else -> 1
            }
            val prev = s.stars[key] ?: 0
            val best = max(prev, st)
            var gain = levelReward(curW, curL)
            if (has("risk")) gain *= 2
            if (has("tax")) gain = (gain * 0.9).toLong()
            val bossFirst = curL == LEVELS_PER_WORLD - 1 && prev == 0
            s = s.copy(
                coins = s.coins + gain,
                stars = s.stars + (key to best),
                totalLevels = s.totalLevels + 1,
                dengi = s.dengi + (if (bossFirst) 1 else 0)
            )
            resultCoins = gain
            resultStars = st
            resultNewBest = best > prev
            resultDengi = if (bossFirst) 1 else 0
            }
            checkAchievements()
        }
        persist()
    }

    fun shouldShowAd(): Boolean {
        if (adFree()) return false
        adCounter += 1
        return adCounter % 4 == 0
    }

    private fun checkAchievements() {
        val now = HashSet<String>()
        if (s.totalLevels >= 1) now.add("first")
        if (s.totalLevels >= 10) now.add("ten")
        if (s.totalLevels >= 30) now.add("thirty")
        if (s.totalLevels >= 50) now.add("fifty")
        if (s.totalClicks >= 100) now.add("click100")
        if (s.totalClicks >= 1000) now.add("click1000")
        if (s.prestige >= 1) now.add("prestige1")
        if (starsOf(2, 0) > 0) now.add("world3")
        val fresh = now - s.achievements
        if (fresh.isNotEmpty()) {
            s = s.copy(
                achievements = s.achievements + fresh,
                dengi = s.dengi + fresh.size
            )
        }
    }

    fun persist() {
        s = s.copy(lastSeen = System.currentTimeMillis())
        prefs.edit().putString("save", encode(s)).apply()
    }

    private fun load(): Save {
        val raw = prefs.getString("save", null) ?: return Save()
        return decode(raw)
    }
}

private fun encode(s: Save): String {
    val o = JSONObject()
    o.put("coins", s.coins)
    o.put("dengi", s.dengi)
    o.put("energy", s.energy)
    o.put("prestige", s.prestige)
    o.put("adFreeUntil", s.adFreeUntil)
    o.put("totalLevels", s.totalLevels)
    o.put("totalClicks", s.totalClicks)
    o.put("lastSeen", s.lastSeen)

    val up = JSONObject()
    s.up.forEach { (k, v) -> up.put(k, v) }
    o.put("up", up)

    val stars = JSONObject()
    s.stars.forEach { (k, v) -> stars.put(k, v) }
    o.put("stars", stars)

    o.put("mods", JSONArray(s.activeMods.toList()))
    o.put("ach", JSONArray(s.achievements.toList()))
    return o.toString()
}

private fun decode(raw: String): Save {
    return try {
        val o = JSONObject(raw)
        val up = HashMap<String, Int>()
        o.optJSONObject("up")?.let { j ->
            val it = j.keys()
            while (it.hasNext()) {
                val k = it.next()
                up[k] = j.optInt(k)
            }
        }
        val stars = HashMap<String, Int>()
        o.optJSONObject("stars")?.let { j ->
            val it = j.keys()
            while (it.hasNext()) {
                val k = it.next()
                stars[k] = j.optInt(k)
            }
        }
        val mods = HashSet<String>()
        o.optJSONArray("mods")?.let { a ->
            for (i in 0 until a.length()) mods.add(a.optString(i))
        }
        val ach = HashSet<String>()
        o.optJSONArray("ach")?.let { a ->
            for (i in 0 until a.length()) ach.add(a.optString(i))
        }
        Save(
            coins = o.optLong("coins", 0),
            dengi = o.optInt("dengi", 1),
            energy = o.optDouble("energy", 100.0),
            up = up,
            stars = stars,
            activeMods = mods,
            prestige = o.optInt("prestige", 0),
            adFreeUntil = o.optLong("adFreeUntil", 0),
            totalLevels = o.optInt("totalLevels", 0),
            totalClicks = o.optLong("totalClicks", 0),
            achievements = ach,
            lastSeen = o.optLong("lastSeen", 0)
        )
    } catch (t: Throwable) {
        Save()
    }
}
