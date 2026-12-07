package com.example.emprestaa

import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * ETAPA 1 do tutorial interativo: base reutilizável.
 *
 * Este arquivo define a base compartilhada pelos tutoriais do Professor e da Gestão:
 *  - [TutorialStorage]: salva "tutorial concluído" por usuário (SharedPreferences "empresta-ae-local");
 *  - [TutorialAlvos] + [tutorialAlvo]: marcam na tela os elementos que serão destacados;
 *  - [PassoTutorial] e [TutorialOverlay]: o tutorial em si (destaque animado, setas, progresso, botões).
 */
object TutorialStorage {
    const val PROFESSOR = "professor"
    const val GESTAO = "gestao"

    private fun chave(tipo: String, userId: String) = "tutorial_concluido_${tipo}_$userId"

    /** Verdadeiro se este usuário já concluiu (ou pulou) o tutorial deste tipo. */
    fun jaConcluido(prefs: SharedPreferences, tipo: String, userId: String): Boolean =
        userId.isNotBlank() && prefs.getBoolean(chave(tipo, userId), false)

    fun marcarConcluido(prefs: SharedPreferences, tipo: String, userId: String) {
        if (userId.isNotBlank()) prefs.edit().putBoolean(chave(tipo, userId), true).apply()
    }
}

/** Guarda a posição na tela dos elementos que o tutorial pode destacar. */
@Stable
class TutorialAlvos {
    internal val areas = mutableStateMapOf<String, Rect>()
    fun area(id: String): Rect? = areas[id]
}

@Composable
fun rememberTutorialAlvos(): TutorialAlvos = remember { TutorialAlvos() }

/** Marca um elemento como alvo do tutorial. Não muda aparência nem comportamento do elemento. */
fun Modifier.tutorialAlvo(alvos: TutorialAlvos, id: String): Modifier =
    this.onGloballyPositioned { coords ->
        if (coords.isAttached) {
            val area = coords.boundsInRoot()
            if (alvos.areas[id] != area) alvos.areas[id] = area
        }
    }

/**
 * Um passo do tutorial.
 * @param alvo id marcado com [tutorialAlvo]; se for nulo (ou não estiver na tela), o passo aparece sem destaque.
 * @param dica linha opcional de "onde tocar" mostrada abaixo do texto.
 */
data class PassoTutorial(
    val titulo: String,
    val texto: String,
    val icone: ImageVector,
    val alvo: String? = null,
    val dica: String? = null
)

/**
 * Tela do tutorial por cima do app: escurece tudo, destaca o alvo do passo, mostra seta animada,
 * "Passo X de N", barra de progresso e os botões Voltar / Avançar / Pular tutorial / Concluir.
 *
 * @param onPassoMudou chamado quando um passo passa a ser o atual (permite trocar de aba antes de destacar).
 * @param onEncerrar chamado ao Concluir OU ao Pular (quem chama salva a conclusão em [TutorialStorage]).
 */
@Composable
fun TutorialOverlay(
    titulo: String,
    passos: List<PassoTutorial>,
    alvos: TutorialAlvos,
    onPassoMudou: (PassoTutorial) -> Unit = {},
    onEncerrar: () -> Unit
) {
    val total = passos.size
    if (total == 0) return
    var indice by rememberSaveable { mutableIntStateOf(0) }
    var avancando by remember { mutableStateOf(true) }
    val atual = indice.coerceIn(0, total - 1)
    val passo = passos[atual]
    val ultimo = atual == total - 1

    LaunchedEffect(atual) { onPassoMudou(passos[atual]) }
    BackHandler(enabled = true) {
        if (atual > 0) { avancando = false; indice = atual - 1 } else onEncerrar()
    }

    val densidade = LocalDensity.current
    val margem = with(densidade) { 8.dp.toPx() }
    val areaAlvo = passo.alvo?.let { alvos.area(it) }
    val temAlvo = areaAlvo != null
    // Lembra o último destaque para o recorte deslizar até o próximo alvo (em vez de pular).
    val memoria = remember { object { var rect: Rect = Rect.Zero } }
    if (areaAlvo != null) memoria.rect = areaAlvo.inflate(margem)
    val rect by animateRectAsState(memoria.rect, tween(420, easing = FastOutSlowInEasing), label = "tutorial_recorte")
    val progresso by animateFloatAsState((atual + 1f) / total, tween(400, easing = FastOutSlowInEasing), label = "tutorial_progresso")

    val pulso = rememberInfiniteTransition(label = "tutorial_pulso")
    val onda by pulso.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart), label = "onda")
    val salto by pulso.animateFloat(0f, 1f, infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "salto")

    val corAnel = MaterialTheme.colorScheme.secondary
    val corSeta = MaterialTheme.colorScheme.secondary

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            // Segura os toques para o app por baixo não reagir enquanto o tutorial está aberto.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        val alturaPx = with(densidade) { maxHeight.toPx() }
        val cartaoNoTopo = temAlvo && rect.center.y > alturaPx / 2f

        Canvas(Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
            drawRect(Color.Black.copy(alpha = 0.78f))
            if (temAlvo) {
                val raio = CornerRadius(16.dp.toPx())
                drawRoundRect(Color.Black, rect.topLeft, rect.size, raio, blendMode = BlendMode.Clear)
                drawRoundRect(corAnel, rect.topLeft, rect.size, raio, style = Stroke(3.dp.toPx()))
                val expansao = onda * 14.dp.toPx()
                val fundo = rect.inflate(expansao)
                drawRoundRect(
                    corAnel.copy(alpha = (1f - onda) * 0.6f), fundo.topLeft, fundo.size,
                    CornerRadius(16.dp.toPx() + expansao), style = Stroke(2.dp.toPx())
                )
                // Seta que "bate" no elemento, apontando para ele.
                val meia = 11.dp.toPx(); val altura = 16.dp.toPx()
                val cx = rect.center.x.coerceIn(meia, size.width - meia)
                val folga = 8.dp.toPx() + salto * 10.dp.toPx()
                val seta = Path()
                if (cartaoNoTopo) {
                    val ponta = rect.top - folga
                    seta.moveTo(cx, ponta); seta.lineTo(cx - meia, ponta - altura); seta.lineTo(cx + meia, ponta - altura)
                } else {
                    val ponta = rect.bottom + folga
                    seta.moveTo(cx, ponta); seta.lineTo(cx - meia, ponta + altura); seta.lineTo(cx + meia, ponta + altura)
                }
                seta.close()
                drawPath(seta, corSeta)
            }
        }

        Box(
            Modifier
                .align(if (cartaoNoTopo) Alignment.TopCenter else Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(16.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 6.dp,
                shadowElevation = 10.dp
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            titulo,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${atual + 1} de $total",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progresso },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    AnimatedContent(
                        targetState = atual,
                        transitionSpec = {
                            val sentido = if (avancando) 1 else -1
                            (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 4 * sentido } + fadeIn(tween(260))) togetherWith
                                    (slideOutHorizontally(tween(200)) { -it / 4 * sentido } + fadeOut(tween(160)))
                        },
                        label = "tutorial_conteudo"
                    ) { i ->
                        val p = passos[i.coerceIn(0, total - 1)]
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(44.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(p.icone, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                }
                                Text(p.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            }
                            Text(p.texto, style = MaterialTheme.typography.bodyMedium)
                            p.dica?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!ultimo) TextButton(onClick = onEncerrar) { Text("Pular tutorial") }
                        Spacer(Modifier.weight(1f))
                        if (atual > 0) OutlinedButton(onClick = { avancando = false; indice = atual - 1 }) { Text("Voltar") }
                        Button(onClick = { if (ultimo) onEncerrar() else { avancando = true; indice = atual + 1 } }) {
                            Text(if (ultimo) "Concluir" else "Avançar")
                        }
                    }
                }
            }
        }
    }
}
