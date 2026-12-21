package schafkopf.android

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.StringReader
import java.io.StringWriter
import schafkopf.ai.SimpleBot
import schafkopf.ai.policy.PolicyGenome
import schafkopf.analysis.GameRecord
import schafkopf.analysis.LearningJournalCodec
import schafkopf.analysis.LearningJournalEntry
import schafkopf.analysis.PostGameAnalyzer
import schafkopf.config.SchafkopfConfig
import schafkopf.model.BettelContract
import schafkopf.model.Card as GameCard
import schafkopf.model.Deck
import schafkopf.model.GameType
import schafkopf.model.GeierContract
import schafkopf.model.KreuzbockContract
import schafkopf.model.Player
import schafkopf.model.Rank
import schafkopf.model.RamschContract
import schafkopf.model.RufspielContract
import schafkopf.model.SoloContract
import schafkopf.model.Suit
import schafkopf.model.WenzContract
import schafkopf.rules.RuleEngine
import schafkopf.state.GameSession
import java.util.Random
import java.util.Properties
import java.util.UUID
import kotlin.math.abs

private val Gold = Color(0xFFE2B54A)
private val OpponentBlue = Color(0xE05A55C9)
private val HumanRed = Color(0xE0B3261E)
private const val REVIEW_SAMPLES = 60

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val genome = runCatching {
            assets.open("policy-genome.properties").use { PolicyGenome.load(it) }
        }.getOrElse { PolicyGenome.baseline() }
        val store = ScoreStore(getSharedPreferences("schafkopf", MODE_PRIVATE))
        setContent {
            MaterialTheme {
                GameScreen(genome, store, ::share)
            }
        }
    }

    private fun share(text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(send, "Partie teilen"))
    }
}

internal data class PendingDealState(
    val stage: String,
    val vorhandSeat: Int,
    val deckCards: List<GameCard>,
    val hands: List<List<GameCard>>?
)

private fun encodeCards(cards: List<GameCard>): String =
    cards.joinToString(",") { "${it.suit().name}:${it.rank().name}" }

private fun decodeCards(encoded: String): List<GameCard> = if (encoded.isBlank()) {
    emptyList()
} else {
    encoded.split(",").map { code ->
        val parts = code.split(":")
        GameCard(Suit.valueOf(parts[0]), schafkopf.model.Rank.valueOf(parts[1]))
    }
}

internal class ScoreStore(private val prefs: SharedPreferences) {
    private companion object {
        const val LEARNING_JOURNAL_IDS = "learningJournal.ids"
        const val LEARNING_JOURNAL_ENTRY_PREFIX = "learningJournal.entry."
        const val MAX_LEARNING_JOURNAL_ENTRIES = 20
    }

    fun scores(): List<Int> = (0..3).map { prefs.getInt("score$it", 0) }

    /** Adds the points once per game; scores and the settled marker are written in one commit. */
    fun settle(gameId: Long, points: List<Int>) {
        if (prefs.getLong("settledGame", 0L) == gameId) return
        val editor = prefs.edit()
        points.forEachIndexed { seat, value -> editor.putInt("score$seat", prefs.getInt("score$seat", 0) + value) }
        editor.putInt("games", prefs.getInt("games", 0) + 1).putLong("settledGame", gameId)
            .putInt("pendingStockDoubles", 0).remove("pendingDeal").commit()
    }

    fun pendingStockDoubles(): Int = prefs.getInt("pendingStockDoubles", 0).coerceIn(0, 5)

    fun savePendingStockDoubles(doubles: Int) {
        require(doubles in 0..5)
        prefs.edit().putInt("pendingStockDoubles", doubles).commit()
    }

    // commit() instead of apply(): the app may be killed right after any move.
    fun saveSession(gameId: Long, state: String) {
        prefs.edit().putLong("gameId", gameId).putString("session", state).remove("pendingDeal").commit()
    }

    fun savedSession(): Pair<Long, String>? {
        val state = prefs.getString("session", null) ?: return null
        return prefs.getLong("gameId", 0L) to state
    }

    fun clearSession() {
        prefs.edit().remove("session").remove("gameId").commit()
    }

    fun savePendingDeal(vorhandSeat: Int, stage: String, deck: Deck, hands: List<List<GameCard>>?) {
        val state = Properties().apply {
            setProperty("version", "1")
            setProperty("stage", stage)
            setProperty("vorhand", vorhandSeat.toString())
            setProperty("deck", encodeCards(deck.cards()))
            hands?.forEachIndexed { index, hand -> setProperty("hand$index", encodeCards(hand)) }
        }
        val writer = StringWriter()
        state.store(writer, null)
        prefs.edit().putString("pendingDeal", writer.toString()).commit()
    }

    fun pendingDeal(): PendingDealState? {
        val saved = prefs.getString("pendingDeal", null) ?: return null
        return runCatching {
            val state = Properties().apply { load(StringReader(saved)) }
            require(state.getProperty("version") == "1")
            val stage = state.getProperty("stage")
            require(stage == "CUT" || stage == "KLOPFEN")
            val hands = if (stage == "KLOPFEN") (0..3).map { index ->
                decodeCards(state.getProperty("hand$index", ""))
            } else null
            val vorhandSeat = state.getProperty("vorhand").toInt()
            val deckCards = decodeCards(state.getProperty("deck", ""))
            require(vorhandSeat in 0..3)
            Deck(deckCards)
            require(hands == null || hands.size == 4 && hands.all { it.size == 8 }
                    && hands.flatten().distinct().size == 32)
            PendingDealState(stage, vorhandSeat, deckCards, hands)
        }.getOrElse {
            clearPendingDeal()
            null
        }
    }

    fun clearPendingDeal() {
        prefs.edit().remove("pendingDeal").commit()
    }

    fun reset() {
        val editor = prefs.edit()
        (0..3).forEach { editor.remove("score$it") }
        editor.remove("games").commit()
    }

    fun learningEntries(): List<LearningJournalEntry> =
        prefs.getStringSet(LEARNING_JOURNAL_IDS, emptySet()).orEmpty()
            .mapNotNull { id ->
                prefs.getString(LEARNING_JOURNAL_ENTRY_PREFIX + id, null)
                    ?.let { encoded -> runCatching { LearningJournalCodec.decode(encoded) }.getOrNull() }
            }
            .sortedByDescending(LearningJournalEntry::createdAtMillis)

    fun saveLearningEntry(entry: LearningJournalEntry) {
        val existingIds = prefs.getStringSet(LEARNING_JOURNAL_IDS, emptySet()).orEmpty().toSet()
        val existingEntries = existingIds.mapNotNull { id ->
            prefs.getString(LEARNING_JOURNAL_ENTRY_PREFIX + id, null)
                ?.let { encoded -> runCatching { LearningJournalCodec.decode(encoded) }.getOrNull() }
        }
        val retainedEntries = (existingEntries.filterNot { it.id() == entry.id() } + entry)
            .sortedByDescending(LearningJournalEntry::createdAtMillis)
            .take(MAX_LEARNING_JOURNAL_ENTRIES)
        val retainedIds = retainedEntries.map(LearningJournalEntry::id).toSet()
        val editor = prefs.edit()
        (existingIds - retainedIds).forEach { editor.remove(LEARNING_JOURNAL_ENTRY_PREFIX + it) }
        retainedEntries.forEach { saved ->
            editor.putString(LEARNING_JOURNAL_ENTRY_PREFIX + saved.id(), LearningJournalCodec.encode(saved))
        }
        check(editor.putStringSet(LEARNING_JOURNAL_IDS, retainedIds).commit()) {
            "Could not save the learning journal"
        }
    }
}

private class RestoredGame(
    val gameId: Long,
    val session: GameSession?,
    val pendingDeal: PendingDealState?,
    val failed: Boolean
)

private fun restoreSavedGame(store: ScoreStore, genome: PolicyGenome): RestoredGame {
    val savedSession = store.savedSession() ?: return RestoredGame(0L, null, store.pendingDeal(), false)
    return try {
        RestoredGame(savedSession.first, GameSession.restore(savedSession.second, genome), null, false)
    } catch (invalid: RuntimeException) {
        store.clearSession()
        RestoredGame(0L, null, store.pendingDeal(), true)
    }
}

@Composable
private fun GameScreen(genome: PolicyGenome, store: ScoreStore, share: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val restored = remember { restoreSavedGame(store, genome) }
    val restoredSnapshot = remember { restored.session?.snapshot(Suit.EICHEL) }
    var gameId by remember { mutableLongStateOf(restored.gameId) }
    var pendingDeck by remember {
        mutableStateOf(restored.pendingDeal?.let { Deck(it.deckCards) } ?: shuffledDeck())
    }
    var pendingHands by remember { mutableStateOf(restored.pendingDeal?.hands) }
    var awaitingCut by remember { mutableStateOf(restored.pendingDeal?.stage == "CUT") }
    var awaitingKlopfen by remember { mutableStateOf(restored.pendingDeal?.stage == "KLOPFEN") }
    var vorhandSeat by remember {
        mutableIntStateOf(restored.session?.vorhandSeat() ?: restored.pendingDeal?.vorhandSeat ?: 0)
    }
    var session by remember { mutableStateOf(restored.session) }
    var snapshot by remember { mutableStateOf(restoredSnapshot) }
    var soloSuit by remember { mutableStateOf(Suit.EICHEL) }
    var displayedPlays by remember {
        mutableIntStateOf(restoredSnapshot?.let { it.completedTricks().size * 4 + it.tableCards().size } ?: 0)
    }
    var clearedTricks by remember { mutableIntStateOf(restoredSnapshot?.completedTricks()?.size ?: 0) }
    var collectingTrick by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<GameCard?>(null) }
    var showLastTrick by remember { mutableStateOf(false) }
    var bettingCountdownTenths by remember { mutableIntStateOf(20) }
    var scores by remember { mutableStateOf(store.scores()) }
    var outcome by remember { mutableStateOf<GameSession.Outcome?>(null) }
    var finishedRecord by remember { mutableStateOf<GameRecord?>(null) }
    var finishedBidNotes by remember { mutableStateOf<List<String>>(emptyList()) }
    var reviewBidNotes by remember { mutableStateOf<List<String>>(emptyList()) }
    var settled by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var visibleBidMessage by remember { mutableStateOf<GameSession.BidMessage?>(null) }
    var bidConversationActive by remember {
        mutableStateOf(restoredSnapshot?.bidMessages()?.isNotEmpty() == true)
    }
    var bidMessageIndex by remember { mutableIntStateOf(0) }
    var importOpen by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf<String?>(null) }
    var notice by remember {
        mutableStateOf(if (restored.failed) "Die gespeicherte Partie konnte nicht geladen werden." else null)
    }
    var reviews by remember { mutableStateOf<List<PostGameAnalyzer.GameReview>>(emptyList()) }
    var bidReview by remember { mutableStateOf<PostGameAnalyzer.BidReview?>(null) }
    var reviewRecord by remember { mutableStateOf<GameRecord?>(null) }
    var learningEntries by remember { mutableStateOf(store.learningEntries()) }
    var learningJournalOpen by remember { mutableStateOf(false) }
    var counterfactual by remember { mutableStateOf<PostGameAnalyzer.CounterfactualLine?>(null) }

    fun persist(next: GameSession.Snapshot?) {
        snapshot = next
        session?.let { store.saveSession(gameId, it.saveState()) }
    }

    fun runSessionAction(label: String, action: (GameSession) -> GameSession.Snapshot) {
        val activeSession = session ?: return
        if (busy != null) return
        busy = label
        scope.launch {
            val result = withContext(Dispatchers.Default) {
                runCatching { action(activeSession) }
            }
            busy = null
            result.onSuccess(::persist).onFailure {
                notice = "Bietentscheidung fehlgeschlagen: ${it.message}"
            }
        }
    }

    fun deal(cutCards: Int?) {
        cutCards?.let { pendingDeck.cut(it) }
        pendingHands = pendingDeck.deal4x8()
        awaitingCut = false
        awaitingKlopfen = true
        store.savePendingDeal(vorhandSeat, "KLOPFEN", pendingDeck, pendingHands)
    }

    fun finishDeal(humanKlopfen: Boolean) {
        val hands = pendingHands ?: return
        pendingHands = null
        awaitingKlopfen = false
        val nextGameId = System.currentTimeMillis()
        val nextVorhandSeat = vorhandSeat
        val stockDoubles = store.pendingStockDoubles()
        busy = "Ansage wird vorbereitet …"
        scope.launch {
            val result = withContext(Dispatchers.Default) {
                runCatching { GameSession(hands, genome, nextVorhandSeat, humanKlopfen, stockDoubles) }
            }
            busy = null
            result.onSuccess { created ->
                gameId = nextGameId
                session = created
                persist(created.snapshot(soloSuit))
            }.onFailure { error ->
                pendingHands = hands
                awaitingKlopfen = true
                notice = "Ansage konnte nicht vorbereitet werden: ${error.message}"
            }
        }
    }

    fun startDeal(advanceVorhand: Boolean) {
        store.clearSession()
        store.clearPendingDeal()
        if (advanceVorhand) vorhandSeat = (vorhandSeat + 1) % 4
        pendingDeck = shuffledDeck()
        pendingHands = null
        awaitingKlopfen = false
        session = null
        snapshot = null
        displayedPlays = 0
        clearedTricks = 0
        selected = null
        showLastTrick = false
        visibleBidMessage = null
        bidConversationActive = false
        bidMessageIndex = 0
        outcome = null
        finishedRecord = null
        finishedBidNotes = emptyList()
        settled = false
        if (GameSession.cutterSeat(vorhandSeat) == 3) {
            awaitingCut = true
            store.savePendingDeal(vorhandSeat, "CUT", pendingDeck, null)
        } else {
            pendingDeck.cut(Random().nextInt(1, 32))
            deal(null)
        }
    }

    fun newDeal() = startDeal(advanceVorhand = true)

    fun chooseNoGamePolicy(policy: SchafkopfConfig.NoGamePolicy) {
        val result = session?.selectNoGamePolicy(policy) ?: return
        if (result == GameSession.NoGameSelectionResult.NOT_IMPLEMENTED) {
            notice = "Gibts noch ned!"
            return
        }
        store.savePendingStockDoubles(session?.stockDoubles() ?: 0)
        newDeal()
        if (result == GameSession.NoGameSelectionResult.STOCK_MAXED) {
            notice = "Max. Stock erreicht!"
        }
    }

    fun runReview(record: GameRecord, bidNotes: List<String> = emptyList()) {
        busy = "Nachkarteln läuft …"
        scope.launch {
            val result = withContext(Dispatchers.Default) {
                runCatching {
                    val rules = RuleEngine()
                    val analyzer = PostGameAnalyzer(rules, SimpleBot(rules, true, genome), REVIEW_SAMPLES)
                    val seed = System.nanoTime()
                    analyzer.reviewBid(record, seed) to analyzer.reviewAll(record, seed)
                }
            }
            busy = null
            result.onSuccess { (bid, seatReviews) ->
                bidReview = bid
                reviewBidNotes = bidNotes
                reviews = seatReviews
                reviewRecord = record
                val proposals = PostGameAnalyzer.learningProposals(seatReviews, record)
                if (proposals.isNotEmpty()) {
                    val journalProposals = proposals.map { proposal ->
                        LearningJournalEntry.Proposal(
                            proposal.seat(), proposal.playerName(), proposal.playIndex(),
                            proposal.trickNumber(), proposal.played(), proposal.suggested(),
                            proposal.playedWinRate(), proposal.suggestedWinRate(),
                            proposal.playedMeanEyes(), proposal.suggestedMeanEyes(), proposal.samples())
                    }
                    val entry = LearningJournalEntry(
                        UUID.nameUUIDFromBytes(record.toText().toByteArray(Charsets.UTF_8)).toString(),
                        System.currentTimeMillis(), record.toText(), journalProposals);
                    runCatching { store.saveLearningEntry(entry) }
                        .onSuccess { learningEntries = store.learningEntries() }
                        .onFailure { notice = "Vorschläge konnten nicht gespeichert werden: ${it.message}" }
                }
            }.onFailure { notice = "Nachkarteln nicht möglich: ${it.message}" }
        }
    }

    fun runCounterfactual(record: GameRecord, playIndex: Int, alternative: GameCard) {
        busy = "Gegenfaktische Partie wird ausgespielt …"
        scope.launch {
            val result = withContext(Dispatchers.Default) {
                runCatching {
                    val rules = RuleEngine()
                    PostGameAnalyzer(rules, SimpleBot(rules, true, genome), REVIEW_SAMPLES)
                        .simulateAlternative(record, playIndex, alternative)
                }
            }
            busy = null
            result.onSuccess { counterfactual = it }
                .onFailure { notice = "Gegenfaktische Partie nicht möglich: ${it.message}" }
        }
    }

    val current = snapshot
    val names = current?.seats()?.map { it.name() } ?: listOf("Sepp", "Hans", "Franz", "Du")
    val completedTricks = current?.completedTricks().orEmpty()
    val allPlays = completedTricks.flatMap { it.cards() } + current?.tableCards().orEmpty()
    val shownPlays = allPlays.take(displayedPlays)
    val visibleTrick = shownPlays.drop(clearedTricks * 4)
    val trickFull = visibleTrick.size == 4
    val caughtUp = displayedPlays == allPlays.size && !trickFull
    val stage = current?.stage()
    val bidding = stage == GameSession.Stage.BIDDING
    val canPlay = stage == GameSession.Stage.TRICK_PLAY && current.yourTurn() && caughtUp
    val legal = if (canPlay) current?.legalCards().orEmpty() else emptyList()
    val hand = if (awaitingKlopfen) {
        pendingHands?.getOrNull(3)?.take(4).orEmpty()
    } else {
        current?.let(::sortHandForSnapshot).orEmpty()
    }
    val eyes = names.map { name ->
        completedTricks.take(clearedTricks).filter { it.winnerName() == name }.sumOf { it.points() }
    }
    val cardsLeft = names.map { name ->
        when {
            awaitingKlopfen -> 4
            current == null -> 8
            else -> 8 - shownPlays.count { it.playerName() == name }
        }
    }
    val callerSeat = current?.contractCallerSeat() ?: -1
    val bidMessagesPending = bidConversationActive || bidMessageIndex < current?.bidMessages().orEmpty().size

    LaunchedEffect(current?.stage(), current?.bidMessages()?.size) {
        val messages = current?.bidMessages().orEmpty()
        if (bidMessageIndex < messages.size) {
            bidConversationActive = true
            while (bidMessageIndex < messages.size) {
                visibleBidMessage = messages[bidMessageIndex]
                bidMessageIndex += 1
                delay(700)
            }
            visibleBidMessage = null
            bidConversationActive = false
        }
    }

    LaunchedEffect(session, allPlays.size, bidConversationActive, bidMessageIndex) {
        while (bidConversationActive || bidMessageIndex < current?.bidMessages().orEmpty().size) delay(40)
        while (true) {
            if (displayedPlays - clearedTricks * 4 >= 4) {
                delay(1_000)
                collectingTrick = true
                delay(450)
                clearedTricks += 1
                collectingTrick = false
                continue
            }
            if (displayedPlays >= allPlays.size) {
                break
            }
            val next = allPlays[displayedPlays]
            delay(if (next.playerName() == names[3]) 0 else 650)
            displayedPlays += 1
        }
    }

    LaunchedEffect(stage, clearedTricks, bidConversationActive, bidMessageIndex) {
        val finishedSession = session
        val biddingShown = !bidConversationActive && bidMessageIndex >= current?.bidMessages().orEmpty().size
        val playFinished = clearedTricks == 8 || current?.contractType() == GameType.SIE
        if (stage == GameSession.Stage.FINISHED && playFinished && biddingShown && !settled && finishedSession != null) {
            val result = finishedSession.outcome()
            store.settle(gameId, result.seatPoints())
            scores = store.scores()
            finishedRecord = runCatching { GameRecord.from(finishedSession.finishedGame()) }.getOrNull()
            finishedBidNotes = finishedSession.bidReports()
            outcome = result
            settled = true
        }
    }

    fun playCard(card: GameCard) {
        if (!canPlay || card !in legal) return
        selected = null
        showLastTrick = false
        val chosenSuit = soloSuit
        runSessionAction("Bots überlegen …") { activeSession ->
            activeSession.playHumanCard(card, chosenSuit)
        }
    }

    fun continueBettingWindow() = persist(session?.continueAfterBettingWindow(soloSuit))

    fun callKontra() {
        val activeSession = session ?: return
        if (activeSession.callKontra(activeSession.humanSeat())) {
            persist(activeSession.snapshot(soloSuit))
        }
    }

    fun callRetour() {
        val activeSession = session ?: return
        if (activeSession.callRetour(activeSession.humanSeat())) {
            persist(activeSession.snapshot(soloSuit))
        }
    }

    LaunchedEffect(session, current?.tableCards()?.size, current?.bettingWindowOpen(),
        current?.humanCanCallKontra(), current?.humanCanCallRetour()) {
        val window = current ?: return@LaunchedEffect
        if (!window.bettingWindowOpen()) return@LaunchedEffect
        if (!window.humanCanCallKontra() && !window.humanCanCallRetour()) {
            continueBettingWindow()
            return@LaunchedEffect
        }
        bettingCountdownTenths = 20
        repeat(20) {
            delay(100)
            bettingCountdownTenths = (bettingCountdownTenths - 1).coerceAtLeast(0)
        }
        continueBettingWindow()
    }

    LaunchedEffect(Unit) {
        if (restored.session == null && restored.pendingDeal == null) startDeal(advanceVorhand = false)
    }

    val status = when {
        awaitingKlopfen -> "Vier Karten · Klopfen?"
        awaitingCut -> "Neues Spiel – Rückhand hebt ab"
        bidMessagesPending -> "Ansagerunde"
        current?.stage() == GameSession.Stage.FINISHED -> "Spiel beendet"
        bidding -> "Ansagen"
        current == null -> ""
        current.contractType() == GameType.RAMSCH -> "Keiner spielt – Ramsch"
        else -> {
            val who = if (callerSeat >= 0) names[callerSeat] else "?"
            val verb = if (callerSeat == 3) "spielst" else "spielt"
            "$who $verb ${contractPhrase(current)}"
        }
    }
    val stakeMultiplier = session?.stakeMultiplier() ?: 1
    val statusLabel = if (stakeMultiplier > 1) "$status · Tarif ×$stakeMultiplier" else status
    val stakeLine = current?.stake()?.let { stake ->
        listOfNotNull(
            "${stake.klopferCount()} Klopfer",
            "Stock ×${stake.stockFactor()}",
            if (stake.kontra()) "Kontra" else null,
            if (stake.retour()) "Retour" else null,
            "Gesamt ×${stake.totalMultiplier()}"
        ).joinToString(" · ")
    }

    Box(Modifier.fillMaxSize()) {
        WoodTable(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                Modifier.fillMaxWidth().background(Color(0xD92A2622)).padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    TextButton(onClick = { menuOpen = true }) {
                        Text("⋮", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Neues Spiel") }, onClick = { menuOpen = false; newDeal() })
                        DropdownMenuItem(text = { Text("Partie eingeben & nachkarteln") },
                            onClick = { menuOpen = false; importOpen = true })
                        finishedRecord?.let { record ->
                            DropdownMenuItem(text = { Text("Letzte Partie nachkarteln") },
                                onClick = { menuOpen = false; runReview(record, finishedBidNotes) })
                            DropdownMenuItem(text = { Text("Letzte Partie teilen") },
                                onClick = { menuOpen = false; share(record.toText()) })
                        }
                        DropdownMenuItem(
                            text = { Text("Lernjournal (${learningEntries.size})") },
                            onClick = { menuOpen = false; learningJournalOpen = true }
                        )
                        DropdownMenuItem(text = { Text("Punktestand zurücksetzen") }, onClick = {
                            menuOpen = false
                            store.reset()
                            scores = store.scores()
                        })
                    }
                }
                Column(Modifier.weight(1f).padding(end = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(statusLabel, color = Color(0xFFF3EBD8), fontSize = 19.sp, fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center)
                    stakeLine?.let { Text(it, color = Color(0xFFCBBFA6), fontSize = 10.sp, textAlign = TextAlign.Center) }
                }
            }

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        selected = null
                        if (canPlay && completedTricks.isNotEmpty() && clearedTricks > 0) {
                            showLastTrick = !showLastTrick
                        }
                    }
            ) {
                OpponentSeat(names[1], scores[1], cardsLeft[1], eyes[1], visibleBidMessage?.takeIf { it.seat() == 1 }?.text(),
                    active = isActive(current, 1, caughtUp), caller = callerSeat == 1 && !bidding && !bidMessagesPending,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
                OpponentSeat(names[0], scores[0], cardsLeft[0], eyes[0], visibleBidMessage?.takeIf { it.seat() == 0 }?.text(),
                    active = isActive(current, 0, caughtUp), caller = callerSeat == 0 && !bidding && !bidMessagesPending,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp, bottom = 60.dp))
                OpponentSeat(names[2], scores[2], cardsLeft[2], eyes[2], visibleBidMessage?.takeIf { it.seat() == 2 }?.text(),
                    active = isActive(current, 2, caughtUp), caller = callerSeat == 2 && !bidding && !bidMessagesPending,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp, bottom = 60.dp))

                if (showLastTrick && clearedTricks > 0) {
                    val last = completedTricks[clearedTricks - 1]
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Caption("Letzter Stich · ${last.winnerName()} · ${last.points()} Augen")
                        TrickArea(last.cards().map { names.indexOf(it.playerName()) to it.card() })
                    }
                } else {
                    TrickArea(
                        visibleTrick.map { names.indexOf(it.playerName()) to it.card() },
                        Modifier.align(Alignment.Center),
                        if (collectingTrick) {
                            completedTricks.getOrNull(clearedTricks)?.winnerName()?.let(names::indexOf)
                        } else null
                    )
                    if (trickFull) {
                        val done = completedTricks.getOrNull(clearedTricks)
                        if (done != null) {
                            Caption("Stich an ${done.winnerName()} · ${done.points()} Augen",
                                Modifier.align(Alignment.Center).offset(y = 150.dp))
                        }
                    }
                }

                Row(
                    Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NamePill("${names[3]}: ${formatEuro(scores[3])}", HumanRed,
                        highlight = canPlay || (bidding && !awaitingCut))
                    visibleBidMessage?.takeIf { it.seat() == 3 }?.let { SpeechBubble(it.text()) }
                    if (eyes[3] > 0) TrickPile(eyes[3])
                    if (callerSeat == 3 && !bidding && !bidMessagesPending) CallerBadge()
                }
                if (canPlay) {
                    Caption(if (selected == null) "Du bist dran" else "Nochmal tippen oder nach oben wischen",
                        Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 8.dp))
                }
            }

            HandRow(hand, legal, canPlay, selected,
                onTap = { card -> if (selected == card) playCard(card) else selected = card },
                onSwipe = ::playCard)
        }

        if (bidding && !current.awaitingNoGameChoice() && !bidConversationActive
            && ((current.biddingPhase() == GameSession.BiddingPhase.INTENT && current.humanCallPending())
                || (current.biddingPhase() == GameSession.BiddingPhase.CONTRACT && current.humanContractPending()))) {
            BiddingPanel(
                snapshot = current,
                names = names,
                soloSuit = soloSuit,
                onIntent = { call ->
                    runSessionAction("Ansagerunde läuft …") { activeSession ->
                        activeSession.submitHumanIntent(call, soloSuit)
                    }
                },
                onSuit = { suit -> soloSuit = suit; snapshot = session?.snapshot(suit) },
                onAnnounce = { id, suit ->
                    runSessionAction("Vertrag wird geprüft …") { activeSession ->
                        activeSession.announce(id, suit)
                    }
                },
                onUnavailableOption = { notice = "Gibts noch ned!" },
                onPass = {
                    val chosenSuit = soloSuit
                    runSessionAction("Ansagerunde läuft …") { activeSession ->
                        activeSession.pass(chosenSuit)
                    }
                },
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 18.dp)
            )
        }

            if (current?.awaitingNoGameChoice() == true && !bidConversationActive) {
                NoGamePolicyDialog(onChoose = ::chooseNoGamePolicy)
            }

            current?.takeIf {
                it.bettingWindowOpen() && (it.humanCanCallKontra() || it.humanCanCallRetour())
            }?.let { window ->
                val isRetour = window.humanCanCallRetour()
                val action = if (isRetour) ::callRetour else ::callKontra
                val callName = if (isRetour) "Re" else "Kontra"
                val remaining = "${bettingCountdownTenths / 10},${bettingCountdownTenths % 10} s"
                AlertDialog(
                    onDismissRequest = { },
                    title = { Text("$callName geben?") },
                    text = { Text("Noch $remaining") },
                    confirmButton = {
                        TextButton(onClick = action) { Text(callName) }
                    },
                    containerColor = Color(0xFFF4EEDF)
                )
            }

        busy?.let { BusyOverlay(it) }
    }

    if (awaitingCut) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Rückhand hebt ab?") },
            text = { DeckCutGraphic(onCut = { deal(it) }) },
            confirmButton = { },
            dismissButton = {
                TextButton(onClick = { deal(null) }) { Text("Ohne Abheben") }
            },
            containerColor = Color(0xFFF4EEDF)
        )
    }

    if (awaitingKlopfen) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Nach den ersten vier Karten") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Möchtest du den Tarif verdoppeln?")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        hand.forEach { card ->
                            key(card) { PlayingCard(card, Modifier.size(56.dp, 75.dp)) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { finishDeal(true) }) { Text("Klopfen") }
            },
            dismissButton = {
                TextButton(onClick = { finishDeal(false) }) { Text("Weiter") }
            },
            containerColor = Color(0xFFF4EEDF)
        )
    }

    outcome?.let { result ->
        ResultDialog(result, scores,
            canReview = finishedRecord != null,
            onReview = { finishedRecord?.let { runReview(it, finishedBidNotes) } },
            onNext = { newDeal() })
    }

    if (importOpen) {
        ImportGameDialog(onDismiss = { importOpen = false }, onAnalyze = { record ->
            importOpen = false
            runReview(record)
        })
    }

    if (reviews.isNotEmpty()) {
        ReviewScreen(
            reviews = reviews,
            bidReview = bidReview,
            bidNotes = reviewBidNotes,
            proposalCount = reviewRecord?.let { PostGameAnalyzer.learningProposals(reviews, it).size } ?: 0,
            onClose = { reviews = emptyList() },
            onShare = {
                val recordText = reviewRecord?.toText().orEmpty()
                val bidReport = bidReview?.let { PostGameAnalyzer.report(it) }.orEmpty()
                val botNotes = if (reviewBidNotes.isEmpty()) "" else
                    "SO HABEN DIE BOTS VOR DER ANSAGE GERECHNET\n" + reviewBidNotes.joinToString("\n") + "\n"
                val reports = reviews.joinToString("\n") { PostGameAnalyzer.report(it) }
                share("$recordText\n$bidReport\n$botNotes\n$reports")
            },
            onTryAlternative = { decision, card ->
                reviewRecord?.let { runCounterfactual(it, decision.playIndex(), card) }
            }
        )
    }

    if (learningJournalOpen) {
        LearningJournalDialog(
            entries = learningEntries,
            onClose = { learningJournalOpen = false },
            onReplay = { entry, proposal ->
                learningJournalOpen = false
                runCounterfactual(entry.gameRecord(), proposal.playIndex(), proposal.suggested())
            }
        )
    }

    counterfactual?.let { line ->
        CounterfactualDialog(line, onClose = { counterfactual = null })
    }

    notice?.let { text ->
        AlertDialog(
            onDismissRequest = { notice = null },
            text = { Text(text) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("OK") } }
        )
    }
}

private fun isActive(snapshot: GameSession.Snapshot?, seat: Int, caughtUp: Boolean): Boolean =
    caughtUp && snapshot?.stage() == GameSession.Stage.TRICK_PLAY && snapshot.seats()[seat].toMove()

private fun contractPhrase(snapshot: GameSession.Snapshot): String {
    val suit = snapshot.contractSuit()?.let(::suitLabel).orEmpty()
    val tout = if (snapshot.tout()) " Tout" else ""
    return when (snapshot.contractType()) {
        GameType.RUFSPIEL -> "auf die $suit-Sau"
        GameType.FARBSOLO -> "$suit-Solo$tout"
        GameType.WENZ -> "Wenz$tout"
        GameType.FARBWENZ -> "$suit-Wenz"
        else -> snapshot.contractName().orEmpty()
    }
}

private fun formatEuro(cents: Int): String {
    val absoluteCents = abs(cents.toLong())
    val sign = if (cents < 0) "−" else ""
    return "$sign${absoluteCents / 100},${(absoluteCents % 100).toString().padStart(2, '0')} €"
}

@Composable
private fun OpponentSeat(
    name: String, score: Int, cards: Int, eyes: Int, call: String?, active: Boolean, caller: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        NamePill("$name: ${formatEuro(score)}", OpponentBlue, highlight = active)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FannedBacks(cards)
            if (eyes > 0) TrickPile(eyes)
        }
        if (caller) CallerBadge()
        call?.let { SpeechBubble(it) }
    }
}

@Composable
private fun SpeechBubble(text: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF8F0DE), shadowElevation = 3.dp) {
        Text(
            text,
            color = Color(0xFF2A2118),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun FannedBacks(count: Int) {
    val step = 8.dp
    Box(Modifier.width(36.dp + step * (maxOf(count, 1) - 1)).height(58.dp)) {
        repeat(count) { index -> CardBack(Modifier.offset(x = step * index).size(36.dp, 58.dp)) }
    }
}

@Composable
private fun TrickPile(eyes: Int) {
    Box(contentAlignment = Alignment.Center) {
        CardBack(Modifier.size(28.dp, 44.dp))
        Box(Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xE6FFFFFF)).padding(horizontal = 3.dp)) {
            Text("$eyes", color = Color(0xFF2A2118), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CallerBadge() {
    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Gold).padding(horizontal = 6.dp, vertical = 1.dp)) {
        Text("Spieler", color = Color(0xFF2A2118), fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NamePill(text: String, color: Color, highlight: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier
            .clip(shape)
            .background(color)
            .border(2.dp, if (highlight) Gold else Color.Transparent, shape)
            .padding(horizontal = 9.dp, vertical = 2.dp)
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, fontFamily = FontFamily.Serif)
    }
}

@Composable
private fun Caption(text: String, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xB3000000)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, color = Color(0xFFF3EBD8), fontSize = 13.sp)
    }
}

@Composable
private fun TrickArea(
    cards: List<Pair<Int, GameCard>>,
    modifier: Modifier = Modifier,
    collectingForSeat: Int? = null
) {
    Box(modifier.size(230.dp, 270.dp), contentAlignment = Alignment.Center) {
        cards.forEach { (seat, card) ->
            val (dx, dy, angle) = when (seat) {
                0 -> Triple((-60).dp, (-6).dp, -9f)
                1 -> Triple(0.dp, (-62).dp, 4f)
                2 -> Triple(60.dp, (-4).dp, 8f)
                else -> Triple(4.dp, 60.dp, -3f)
            }
            val source = when (seat) {
                0 -> (-142).dp to 0.dp
                1 -> 0.dp to (-165).dp
                2 -> 142.dp to 0.dp
                else -> 0.dp to 165.dp
            }
            val destination = when (collectingForSeat) {
                0 -> (-145).dp to 82.dp
                1 -> 0.dp to (-160).dp
                2 -> 145.dp to 82.dp
                3 -> 0.dp to 165.dp
                else -> dx to dy
            }
            var entered by remember(card) { mutableStateOf(false) }
            LaunchedEffect(card) { entered = true }
            val animatedX by animateDpAsState(
                if (entered) destination.first else source.first,
                animationSpec = tween(360), label = "trick-card-x"
            )
            val animatedY by animateDpAsState(
                if (entered) destination.second else source.second,
                animationSpec = tween(360), label = "trick-card-y"
            )
            val scale = if (collectingForSeat != null) 0.62f else 1f
            key(card) {
                PlayingCard(card, Modifier.offset(animatedX, animatedY).rotate(angle).graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.size(72.dp, 96.dp))
            }
        }
    }
}

@Composable
private fun HandRow(
    hand: List<GameCard>, legal: List<GameCard>, canPlay: Boolean, selected: GameCard?,
    onTap: (GameCard) -> Unit, onSwipe: (GameCard) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(172.dp).padding(horizontal = 6.dp)) {
        val cardWidth = 80.dp
        val cardHeight = 107.dp
        if (hand.isEmpty()) return@BoxWithConstraints
        val step = if (hand.size == 1) 0.dp else minOf(cardWidth * 0.98f, (maxWidth - cardWidth) / (hand.size - 1))
        val start = (maxWidth - cardWidth - step * (hand.size - 1)) / 2
        hand.forEachIndexed { index, card ->
            key(card) {
                val isLegal = card in legal
                val lift by animateDpAsState(if (card == selected) (-28).dp else 0.dp, label = "lift")
                PlayingCard(
                    card,
                    Modifier
                        .offset(start + step * index, 32.dp + lift)
                        .size(cardWidth, cardHeight)
                        .pointerInput(card, canPlay, isLegal) {
                            detectTapGestures { if (canPlay && isLegal) onTap(card) }
                        }
                        .pointerInput(card, canPlay, isLegal) {
                            var dragged = 0f
                            detectVerticalDragGestures(
                                onDragStart = { dragged = 0f },
                                onDragEnd = { if (dragged < -60f && canPlay && isLegal) onSwipe(card) }
                            ) { change, amount ->
                                dragged += amount
                                change.consume()
                            }
                        },
                    dimmed = canPlay && !isLegal
                )
            }
        }
    }
}

private enum class BidMenuPage {
    INTENT,
    CONTRACTS,
    SAUSPIEL_SUIT,
    FARBWENZ_SUIT,
    FARBWENZ_TOUT_SUIT,
    SOLO_SUIT,
    SOLO_TOUT_SUIT
}

@Composable
private fun BiddingPanel(
    snapshot: GameSession.Snapshot,
    names: List<String>,
    soloSuit: Suit,
    onIntent: (String) -> Unit,
    onSuit: (Suit) -> Unit,
    onAnnounce: (String, Suit) -> Unit,
    onUnavailableOption: () -> Unit,
    onPass: () -> Unit,
    modifier: Modifier = Modifier
) {
    var page by remember(snapshot.biddingPhase(), snapshot.contractName(), snapshot.humanContractPending()) {
        mutableStateOf(if (snapshot.biddingPhase() == GameSession.BiddingPhase.INTENT)
            BidMenuPage.INTENT else BidMenuPage.CONTRACTS)
    }
    val options = snapshot.bidOptions()
    val sauspielOptions = options.filter { it.id().startsWith("SAUSPIEL_") }
    val unavailableOptions = options.filter { !it.implemented() }
    val farbwenzEnabled = options.any { it.id().startsWith("FARBWENZ_") && it.enabled()
            && !it.id().startsWith("FARBWENZ_TOUT_") }
    val farbwenzToutEnabled = options.any { it.id().startsWith("FARBWENZ_TOUT_") && it.enabled() }
    val wenzEnabled = options.any { it.id() == "WENZ" && it.enabled() }
    val wenzToutEnabled = options.any { it.id() == "WENZ_TOUT" && it.enabled() }
    val soloEnabled = options.any { it.id() == "SOLO_${soloSuit.name}" && it.enabled() }
    val soloToutEnabled = options.any { it.id() == "SOLO_TOUT_${soloSuit.name}" && it.enabled() }
    val title = when (page) {
        BidMenuPage.INTENT -> ""
        BidMenuPage.CONTRACTS -> if (snapshot.contractName() == null) "Was willst du spielen?"
            else "Was überbietest du?"
        BidMenuPage.SAUSPIEL_SUIT -> "Welche Sau rufst du?"
        BidMenuPage.FARBWENZ_SUIT -> "Welchen Farbwenz?"
        BidMenuPage.FARBWENZ_TOUT_SUIT -> "Welche Solo-Farbe als Tout?"
        BidMenuPage.SOLO_SUIT -> "Welche Solo-Farbe?"
        BidMenuPage.SOLO_TOUT_SUIT -> "Welche Solo-Farbe als Tout?"
    }

    Surface(
        modifier.widthIn(max = 210.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xEB231B14),
        shadowElevation = 8.dp
    ) {
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp).heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (page != BidMenuPage.INTENT) {
                Text(title, color = Color(0xFFF3EBD8), fontSize = 19.sp,
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            snapshot.contractName()?.takeIf { page == BidMenuPage.CONTRACTS }?.let {
                Text("Stehendes Spiel: $it", color = Gold, fontSize = 11.sp,
                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                (0..3).chunked(2).forEachIndexed { rowIndex, seats ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        seats.forEachIndexed { columnIndex, seat ->
                            val position = rowIndex * 2 + columnIndex + 1
                            val call = snapshot.seatCalls().getOrNull(seat) ?: "–"
                            Text("$position. ${names[seat]}: $call", Modifier.weight(1f),
                                color = if (seat == 3) Gold else Color(0xFFCBBFA6),
                                fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            when (page) {
                BidMenuPage.INTENT -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (snapshot.humanCanSayDad()) {
                            BidActionButton("Dad", true, Modifier.weight(1f)) { onIntent("Dad") }
                        }
                        if (snapshot.humanCanSayAuch()) {
                            BidActionButton("Auch", true, Modifier.weight(1f)) { onIntent("Auch") }
                        }
                        BidActionButton("Weiter", true, Modifier.weight(1f), highlighted = true, onClick = onPass)
                    }
                }
                BidMenuPage.CONTRACTS -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BidActionButton("Farbwenz", farbwenzEnabled, Modifier.weight(1f)) {
                            page = BidMenuPage.FARBWENZ_SUIT
                        }
                        BidActionButton("Farb-Tout", farbwenzToutEnabled, Modifier.weight(1f)) {
                            page = BidMenuPage.FARBWENZ_TOUT_SUIT
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BidActionButton("Wenz", wenzEnabled, Modifier.weight(1f)) { onAnnounce("WENZ", soloSuit) }
                        BidActionButton("Wenz-Tout", wenzToutEnabled, Modifier.weight(1f)) { onAnnounce("WENZ_TOUT", soloSuit) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BidActionButton("Solo", soloEnabled, Modifier.weight(1f)) {
                            page = BidMenuPage.SOLO_SUIT
                        }
                        BidActionButton("Tout", soloToutEnabled, Modifier.weight(1f)) {
                            page = BidMenuPage.SOLO_TOUT_SUIT
                        }
                    }
                    BidActionButton("Sauspiel", sauspielOptions.any { it.enabled() }, Modifier.fillMaxWidth()) {
                        page = BidMenuPage.SAUSPIEL_SUIT
                    }
                    unavailableOptions.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { option ->
                                BidActionButton(option.label(), true, Modifier.weight(1f),
                                    onClick = onUnavailableOption)
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    BidActionButton("weg!", true, Modifier.fillMaxWidth(), onClick = onPass)
                }
                else -> {
                    val choices = if (page == BidMenuPage.SAUSPIEL_SUIT) {
                        sauspielOptions.mapNotNull { option ->
                            val suitName = option.id().removePrefix("SAUSPIEL_")
                            runCatching { Suit.valueOf(suitName) }.getOrNull()?.let { it to option }
                        }
                    } else {
                        Suit.values().map { suit ->
                            val optionId = when (page) {
                                BidMenuPage.FARBWENZ_SUIT -> "FARBWENZ_${suit.name}"
                                BidMenuPage.FARBWENZ_TOUT_SUIT -> "FARBWENZ_TOUT_${suit.name}"
                                BidMenuPage.SOLO_SUIT -> "SOLO_${suit.name}"
                                else -> ""
                            }
                            suit to options.firstOrNull { it.id() == optionId }
                        }
                    }
                    choices.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (suit, option) ->
                                SuitChoiceCard(
                                    suit = suit,
                                    label = if (page == BidMenuPage.SAUSPIEL_SUIT) "Sauspiel · ${suitLabel(suit)}"
                                        else suitLabel(suit),
                                    enabled = option?.enabled() == true && option.implemented(),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (option?.implemented() == true) onAnnounce(option.id(), suit)
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    BidActionButton("Zurück", true, Modifier.fillMaxWidth()) {
                        page = BidMenuPage.CONTRACTS
                    }
                }
            }
        }
    }
}

@Composable
private fun BidActionButton(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (highlighted) Gold else Color(0xFFF1E7CF),
            contentColor = Color(0xFF2A2118),
            disabledContainerColor = Color(0xFF4A4038),
            disabledContentColor = Color(0xFF8E8372)
        ),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(label, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SuitChoiceCard(
    suit: Suit,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF3B3027))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        PlayingCard(GameCard(suit, Rank.SAU), Modifier.size(54.dp, 82.dp), dimmed = !enabled)
        Text(label, color = if (enabled) Color.White else Color(0xFF8E8372),
            fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun NoGamePolicyDialog(onChoose: (SchafkopfConfig.NoGamePolicy) -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Keiner spielt") },
        text = {
            Column {
                SchafkopfConfig.NoGamePolicy.values().forEach { policy ->
                    TextButton(onClick = { onChoose(policy) }) {
                        Text(when (policy) {
                            SchafkopfConfig.NoGamePolicy.STOCK -> "Stock"
                            SchafkopfConfig.NoGamePolicy.ZAMMWERFEN -> "Zusammenwerfen / neu geben"
                            SchafkopfConfig.NoGamePolicy.RAMSCH -> "Ramsch"
                            SchafkopfConfig.NoGamePolicy.KREUZBOCK -> "Kreuzbock"
                            SchafkopfConfig.NoGamePolicy.MUSS_SPIEL -> "Muss-Spiel"
                        })
                    }
                }
            }
        },
        confirmButton = { },
        containerColor = Color(0xFFF4EEDF)
    )
}

@Composable
private fun ResultDialog(
    result: GameSession.Outcome, scores: List<Int>,
    canReview: Boolean, onReview: () -> Unit, onNext: () -> Unit
) {
    val background = if (result.humanWon()) Color(0xFF2E6B3A) else Color(0xFF8E2A24)
    Dialog(onDismissRequest = { }) {
        Surface(shape = RoundedCornerShape(18.dp), color = background, shadowElevation = 10.dp) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (result.humanWon()) "Gewonnen!" else "Verloren", color = Color.White, fontSize = 28.sp,
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                Text(result.contractName(), color = Color(0xFFF3EBD8))
                Text("Deine Partei: ${result.humanPartyEyes()} Augen", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(result.description(), color = Color(0xFFE8DCC4), fontSize = 12.sp)
                Column(Modifier.padding(vertical = 6.dp)) {
                    result.seatOutcomes().forEachIndexed { seat, playerResult ->
                        val points = result.seatPoints()[seat]
                        Row(Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text(playerResult.name(), color = Color.White)
                                Text("${playerResult.eyes()} Augen · ${if (playerResult.won()) "Gewonnen" else "Verloren"}",
                                    color = Color(0xFFE8DCC4), fontSize = 12.sp)
                            }
                            Text(if (points > 0) "+${formatEuro(points)}" else formatEuro(points),
                                color = Color.White, fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(78.dp), textAlign = TextAlign.End)
                            Text(formatEuro(scores[seat]), color = Color(0xFFE8DCC4), modifier = Modifier.width(70.dp),
                                textAlign = TextAlign.End)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (canReview) {
                        Button(onClick = onReview, modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF), contentColor = Color.White)
                        ) { Text("Nachkarteln") }
                    }
                    Button(onClick = onNext, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF2A2118))
                    ) { Text("Neues Spiel") }
                }
            }
        }
    }
}

@Composable
private fun DeckCutGraphic(onCut: (Int) -> Unit) {
    var cutCards by remember { mutableIntStateOf(16) }
    var cutting by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tippe auf die Stelle, an der abgehoben wird.")
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .semantics { contentDescription = "Gemischter Kartenstapel. Tippe auf die Schnittstelle." }
                .pointerInput(cutting) {
                    detectTapGestures { offset ->
                        if (!cutting) {
                            val selectedCut = ((offset.y / size.height) * 31f).toInt().coerceIn(0, 30) + 1
                            cutCards = selectedCut
                            cutting = true
                            coroutineScope.launch {
                                progress.animateTo(1f, animationSpec = tween(700))
                                onCut(selectedCut)
                            }
                        }
                    }
                }
        ) {
            val spacing = size.height / 38f
            val cardHeight = spacing * 6f
            val cardWidth = size.width * 0.78f
            val left = (size.width - cardWidth) / 2f
            for (index in 31 downTo 0) {
                val destinationIndex = if (index < cutCards) 32 - cutCards + index else index - cutCards
                val startY = spacing + index * spacing
                val endY = spacing + destinationIndex * spacing
                val top = startY + (endY - startY) * progress.value
                drawRoundRect(Color(0xFF2B6CB8), Offset(left, top), Size(cardWidth, cardHeight),
                    androidx.compose.ui.geometry.CornerRadius(8f, 8f))
                drawRoundRect(Color.White, Offset(left + 3f, top + 2f), Size(cardWidth - 6f, cardHeight - 4f),
                    androidx.compose.ui.geometry.CornerRadius(6f, 6f))
            }
            if (!cutting) {
                val cutLineY = spacing + cutCards * spacing
                drawLine(Gold, Offset(left - 8f, cutLineY), Offset(left + cardWidth + 8f, cutLineY), strokeWidth = 5f)
            }
        }
        Text(if (cutting) "$cutCards Karten wandern unter den Rest …" else "Schnittstelle: $cutCards Karten")
    }
}

private fun sortHandForSnapshot(snapshot: GameSession.Snapshot): List<GameCard> {
    val player = Player("sort", "Sort")
    val contract = when (snapshot.contractType()) {
        GameType.RUFSPIEL -> RufspielContract(player, snapshot.contractSuit() ?: Suit.EICHEL)
        GameType.FARBSOLO -> SoloContract(player, snapshot.contractSuit() ?: Suit.EICHEL, snapshot.tout())
        GameType.WENZ -> if (snapshot.contractSuit() == null) {
            WenzContract(player, snapshot.tout())
        } else {
            WenzContract(player, snapshot.contractSuit())
        }
        GameType.FARBWENZ -> WenzContract(player, snapshot.contractSuit(), snapshot.tout())
        GameType.GEIER -> GeierContract(player)
        GameType.BETTEL -> BettelContract(player)
        GameType.RAMSCH -> RamschContract()
        GameType.KREUZBOCK -> KreuzbockContract()
        GameType.SIE -> RufspielContract(player, Suit.EICHEL)
        null -> RufspielContract(player, Suit.EICHEL)
    }
    val contractClosed = snapshot.stage() != GameSession.Stage.BIDDING && snapshot.contractType() != null
    return HandDisplayOrder.sortForStage(snapshot.hand(), contract, contractClosed)
}

internal fun suitLabel(suit: Suit): String = when (suit) {
    Suit.SCHELLEN -> "Schelln"
    else -> suit.displayName()
}

private fun shuffledDeck(): Deck = Deck().apply { shuffle(Random()) }
