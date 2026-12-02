package com.example.emprestaa

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.EmprestaSystemBars
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

private val SplashNavyBackground = Color(0xFF07182B)

private val OutfitBlackFamily = FontFamily(
    Font(R.font.outfit_black, FontWeight.Black)
)

private val SplashWords = listOf(
    "Pegue" to Color.White,
    "Use" to Color.White,
    "Devolva" to BrandYellow
)

/**
 * Splash animada exibida somente após a saída da logo do notebook.
 * Entrada: digita "Pegue", forma a palavra, depois "Use", depois "Devolva" letra por letra, sem cursor.
 * Saída: apaga ao reverso letra por letra ("Devolva" -> "Use" -> "Pegue") com cursor apagando e som de tecla.
 */
@Composable
fun SplashIntroScreen(
    logoSplashConcluida: Boolean,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    var typedCounts by remember { mutableStateOf(listOf(0, 0, 0)) }
    // -1 indica sem cursor (entrada); 0..2 indica em qual linha o cursor de apagar está ativo (saída).
    var cursorLineIndex by remember { mutableIntStateOf(-1) }
    var cursorVisible by remember { mutableStateOf(false) }

    val blockAlpha = remember { Animatable(0f) }
    val blockScale = remember { Animatable(0.94f) }
    val blockTranslationY = remember { Animatable(14f) }

    val soundHolder = remember { KeySoundPlayer(context.applicationContext) }
    DisposableEffect(Unit) {
        onDispose { soundHolder.release() }
    }

    LaunchedEffect(logoSplashConcluida) {
        if (!logoSplashConcluida) return@LaunchedEffect

        // Aguarda os samples de teclado carregarem antes de digitar e aquece o mixer de áudio.
        soundHolder.awaitLoaded(timeoutMs = 800L)
        soundHolder.warmUp()

        // Animação de entrada centralizada do bloco.
        coroutineScope {
            launch { blockAlpha.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) }
            launch { blockScale.animateTo(1.8f, tween(260, easing = FastOutSlowInEasing)) }
            launch { blockTranslationY.animateTo(0f, tween(260, easing = FastOutSlowInEasing)) }
        }

        delay(80L)

        // Entrada sem cursor: forma uma palavra completa antes de começar a seguinte,
        // sincronizando cada letra no exato frame em que aparece com o som da tecla.
        val counts = intArrayOf(0, 0, 0)
        val typeIntervalNanos = 88_000_000L
        SplashWords.forEachIndexed { wordIndex, (word, _) ->
            var targetNanos = 0L
            for (charIndex in 1..word.length) {
                val frameNanos = if (charIndex == 1) {
                    withFrameNanos { it }
                } else {
                    awaitTargetFrame(targetNanos)
                }
                val ch = word[charIndex - 1]
                counts[wordIndex] = charIndex
                typedCounts = counts.toList()
                soundHolder.playLetter(ch)
                val anchorNanos = if (charIndex == 1) frameNanos else maxOf(targetNanos, frameNanos)
                targetNanos = anchorNanos + typeIntervalNanos
            }
            if (wordIndex < SplashWords.lastIndex) {
                delay(340L)
            }
        }

        // Pausa com a frase completa antes de iniciar a saída reversa.
        delay(600L)

        // Saída digitando ao reverso com cursor apagando ("Devolva" -> "Use" -> "Pegue"),
        // sincronizando cada letra removida no exato frame com o som de backspace.
        cursorLineIndex = SplashWords.lastIndex
        cursorVisible = true
        delay(180L)

        val eraseIntervalNanos = 68_000_000L
        for (wordIndex in SplashWords.lastIndex downTo 0) {
            cursorLineIndex = wordIndex
            if (wordIndex < SplashWords.lastIndex) {
                // Breve pausa ao subir o cursor para a palavra anterior antes de começar a apagá-la.
                delay(170L)
            }
            var targetNanos = 0L
            var firstEraseInWord = true
            while (counts[wordIndex] > 0) {
                val frameNanos = if (firstEraseInWord) {
                    withFrameNanos { it }
                } else {
                    awaitTargetFrame(targetNanos)
                }
                counts[wordIndex] -= 1
                typedCounts = counts.toList()
                soundHolder.playBackspace()
                val anchorNanos = if (firstEraseInWord) frameNanos else maxOf(targetNanos, frameNanos)
                firstEraseInWord = false
                targetNanos = anchorNanos + eraseIntervalNanos
            }
        }

        // Mantém o cursor visível por um instante na linha vazia final e encerra suavemente.
        delay(150L)
        cursorVisible = false
        cursorLineIndex = -1

        blockAlpha.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
        onFinished()
    }

    EmprestaSystemBars(iconesClarosNaStatusBar = true, iconesClarosNaNavegacao = true)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashNavyBackground)
            .systemBarsPadding()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        // Garante que "Devolva" + cursor caibam em uma única linha mesmo em telas estreitas ou fonte ampliada.
        val baseSp = (maxWidth.value * 0.14f).coerceIn(38f, 56f)
        val safeFontScale = density.fontScale.coerceAtLeast(1f)
        val adjustedFontSize = (baseSp / safeFontScale.coerceAtMost(1.35f)).sp
        val wordStyle = TextStyle(
            fontFamily = OutfitBlackFamily,
            fontWeight = FontWeight.Black,
            fontSize = adjustedFontSize,
            lineHeight = adjustedFontSize * 1.02f,
            letterSpacing = (-1.2).sp,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )

        val cursorWidth = 4.dp
        val cursorSpacing = 4.dp
        val cursorHeight: Dp = with(density) { (adjustedFontSize * 0.82f).toDp() }
        val translationPx = with(density) { blockTranslationY.value.dp.toPx() }

        // Bloco centralizado na tela; internamente as 3 palavras ficam alinhadas à esquerda entre si.
        Box(
            modifier = Modifier
                .graphicsLayer {
                    alpha = blockAlpha.value
                    scaleX = blockScale.value
                    scaleY = blockScale.value
                    translationY = translationPx
                }
                .semantics(mergeDescendants = true) {
                    contentDescription = "Pegue, Use, Devolva"
                }
        ) {
            // Referência invisível reserva a largura de "Devolva" + cursor para não deslocar ao digitar/apagar.
            Column(
                modifier = Modifier
                    .alpha(0f)
                    .clearAndSetSemantics { },
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SplashWords.forEachIndexed { index, (word, color) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = word,
                            style = wordStyle,
                            color = color,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (index == SplashWords.lastIndex) {
                            Spacer(Modifier.width(cursorSpacing + cursorWidth))
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SplashWords.forEachIndexed { index, (word, color) ->
                    val visibleText = word.take(typedCounts[index])
                    val showCursorOnLine = cursorVisible && cursorLineIndex == index
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = visibleText,
                            style = wordStyle,
                            color = color,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (showCursorOnLine) {
                            if (visibleText.isNotEmpty()) {
                                Spacer(Modifier.width(cursorSpacing))
                            }
                            Box(
                                modifier = Modifier
                                    .width(cursorWidth)
                                    .height(cursorHeight)
                                    .background(color, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun awaitTargetFrame(targetNanos: Long): Long {
    while (true) {
        val nowNanos = withFrameNanos { it }
        val remainingMs = (targetNanos - nowNanos) / 1_000_000L
        if (remainingMs <= 6L) {
            return nowNanos
        }
        if (remainingMs > 20L) {
            delay(remainingMs - 14L)
        }
    }
}

private class KeySoundPlayer(context: Context) {
    private val keyResources = mapOf(
        'p' to R.raw.key_p,
        'e' to R.raw.key_e,
        'g' to R.raw.key_g,
        'u' to R.raw.key_u,
        's' to R.raw.key_s,
        'd' to R.raw.key_d,
        'v' to R.raw.key_v,
        'o' to R.raw.key_o,
        'l' to R.raw.key_l,
        'a' to R.raw.key_a,
        '\b' to R.raw.key_backspace
    )

    private val loadedDeferred = CompletableDeferred<Boolean>()
    private val sampleByKey = ConcurrentHashMap<Char, Int>()
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()
    private val pendingLoads = AtomicInteger(keyResources.size)

    private val soundPool: SoundPool? = runCatching {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(16)
            .setAudioAttributes(attrs)
            .build()
            .apply {
                setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSampleIds.add(sampleId)
                    }
                    if (pendingLoads.decrementAndGet() <= 0) {
                        loadedDeferred.complete(true)
                    }
                }
                keyResources.forEach { (keyChar, resId) ->
                    sampleByKey[keyChar] = load(context, resId, 1)
                }
            }
    }.getOrNull()

    suspend fun awaitLoaded(timeoutMs: Long) {
        if (soundPool == null || loadedDeferred.isCompleted) return
        withTimeoutOrNull(timeoutMs) {
            loadedDeferred.await()
        }
    }

    fun warmUp() {
        val pool = soundPool ?: return
        val firstLoaded = loadedSampleIds.firstOrNull() ?: return
        runCatching {
            pool.play(firstLoaded, 0f, 0f, 0, 0, 1.0f)
        }
    }

    fun playLetter(ch: Char) {
        val velocity = 0.95f + Random.nextFloat() * 0.05f
        playSample(ch.lowercaseChar(), volume = velocity, baseRate = 0.98f, rateJitter = 0.04f)
    }

    fun playBackspace() {
        val velocity = 0.93f + Random.nextFloat() * 0.07f
        playSample('\b', volume = velocity, baseRate = 0.97f, rateJitter = 0.05f)
    }

    private fun playSample(keyChar: Char, volume: Float, baseRate: Float, rateJitter: Float) {
        val pool = soundPool ?: return
        val sampleId = sampleByKey[keyChar] ?: return
        if (sampleId !in loadedSampleIds) return
        val pitchRate = baseRate + Random.nextFloat() * rateJitter
        runCatching {
            pool.play(sampleId, volume, volume, 1, 0, pitchRate)
        }
    }

    fun release() {
        runCatching { soundPool?.release() }
    }
}
