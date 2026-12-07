package com.example.emprestaa

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.emprestaHeroBrush
import kotlin.math.sin
import kotlin.random.Random

/**
 * ETAPA 2 do tutorial interativo: tutorial do PROFESSOR.
 *
 * Usa o sistema da Etapa 1 (Tutorial.kt) sem duplicar nada:
 *  - [TutorialOverlay] desenha o destaque, as setas, o progresso e os botões;
 *  - [TutorialStorage] (tipo PROFESSOR) guarda a conclusão por usuário;
 *  - [tutorialAlvo] marca os elementos reais; aqui [alvoTutorial] só facilita isso nas telas.
 *
 * O tutorial NUNCA abre a câmera nem faz empréstimos/devoluções/problemas reais: ele só destaca e explica.
 */

/** Alvos do tutorial disponíveis para as telas (fica nulo quando o tutorial não está aberto). */
val LocalTutorialAlvos = compositionLocalOf<TutorialAlvos?> { null }

/** Id do alvo do passo atual. As listas usam isso para rolar até o elemento explicado. */
val LocalTutorialAlvoAtual = compositionLocalOf<String?> { null }

/** Ids dos elementos reais do app que o tutorial do professor destaca. */
object TutorialProfessorAlvos {
    const val NAV_BARRA = "prof_nav_barra"
    const val NAV_PEDIR = "prof_nav_pedir"
    const val TOPO_CONFIG = "prof_topo_config"
    const val TOPO_MAIS = "prof_topo_mais"

    const val INICIO_SAUDACAO = "prof_inicio_saudacao"
    const val INICIO_ESCANEAR = "prof_inicio_escanear"
    const val INICIO_CARDS = "prof_inicio_cards"
    const val INICIO_EMPRESTIMOS = "prof_inicio_emprestimos"
    const val INICIO_ATIVO = "prof_inicio_ativo"

    const val PEDIR_ESCANEAR = "prof_pedir_escanear"
    const val PEDIR_MANUAL = "prof_pedir_manual"
    const val PEDIR_COM_VOCE = "prof_pedir_com_voce"

    const val ATIV_TITULO = "prof_ativ_titulo"
    const val ATIV_BUSCA = "prof_ativ_busca"
    const val ATIV_FILTROS = "prof_ativ_filtros"
    const val ATIV_CARD = "prof_ativ_card"
    const val ATIV_PROBLEMAS = "prof_ativ_problemas"

    const val CFG_TEXTO = "prof_cfg_texto"
    const val CFG_CONTRASTE = "prof_cfg_contraste"
    const val CFG_TOQUE = "prof_cfg_toque"
    const val CFG_TEMA = "prof_cfg_tema"
    const val CFG_SAIR = "prof_cfg_sair"
}

/**
 * Marca um elemento da tela como alvo do tutorial (usa [tutorialAlvo] da Etapa 1).
 * Com id nulo, ou com o tutorial fechado, não faz nada: o elemento fica exatamente como era.
 * Quando o elemento sai da tela (item de lista rolado para fora), a marca antiga é apagada.
 */
@Composable
fun Modifier.alvoTutorial(id: String?): Modifier {
    val alvos = LocalTutorialAlvos.current
    return if (id == null || alvos == null) {
        this
    } else {
        DisposableEffect(alvos, id) { onDispose { alvos.areas.remove(id) } }
        this.tutorialAlvo(alvos, id)
    }
}

// ---------------------------------------------------------------------------------------------
// Rolagem das listas até o elemento explicado
// ---------------------------------------------------------------------------------------------

/** Para onde rolar uma lista: índice do item e quanto mais descer dentro dele (em dp). */
internal data class DestinoRolagem(val indice: Int, val deslocamentoDp: Int = 0)

/** Índices dos itens de cada LazyColumn do professor (conferidos no MainActivity.kt). */
internal object TutorialProfessorRolagem {
    val INICIO = mapOf(
        TutorialProfessorAlvos.INICIO_SAUDACAO to DestinoRolagem(0),
        TutorialProfessorAlvos.INICIO_ESCANEAR to DestinoRolagem(0),
        TutorialProfessorAlvos.INICIO_CARDS to DestinoRolagem(1),
        TutorialProfessorAlvos.INICIO_EMPRESTIMOS to DestinoRolagem(2),
        TutorialProfessorAlvos.INICIO_ATIVO to DestinoRolagem(3)
    )
    val PEDIR = mapOf(
        TutorialProfessorAlvos.PEDIR_ESCANEAR to DestinoRolagem(0),
        TutorialProfessorAlvos.PEDIR_MANUAL to DestinoRolagem(2),
        TutorialProfessorAlvos.PEDIR_COM_VOCE to DestinoRolagem(3)
    )
    val ATIVIDADE = mapOf(
        TutorialProfessorAlvos.ATIV_TITULO to DestinoRolagem(0),
        TutorialProfessorAlvos.ATIV_BUSCA to DestinoRolagem(0),
        TutorialProfessorAlvos.ATIV_FILTROS to DestinoRolagem(0),
        TutorialProfessorAlvos.ATIV_CARD to DestinoRolagem(3)
    )
    val CONFIGURACOES = mapOf(
        TutorialProfessorAlvos.CFG_TEXTO to DestinoRolagem(1),
        TutorialProfessorAlvos.CFG_CONTRASTE to DestinoRolagem(1, 140),
        TutorialProfessorAlvos.CFG_TOQUE to DestinoRolagem(1, 220),
        TutorialProfessorAlvos.CFG_TEMA to DestinoRolagem(2),
        TutorialProfessorAlvos.CFG_SAIR to DestinoRolagem(4)
    )
}

/** Quando o passo do tutorial muda, rola esta lista até o elemento que será destacado (se for dela). */
@Composable
internal fun RolarParaAlvoDoTutorial(estado: LazyListState, destinos: Map<String, DestinoRolagem>) {
    val alvoAtual = LocalTutorialAlvoAtual.current
    val densidade = LocalDensity.current
    LaunchedEffect(alvoAtual) {
        val destino = alvoAtual?.let { destinos[it] } ?: return@LaunchedEffect
        estado.animateScrollToItem(destino.indice, with(densidade) { destino.deslocamentoDp.dp.roundToPx() })
    }
}

// ---------------------------------------------------------------------------------------------
// Etapas A a E (explicações ligadas aos elementos reais)
// ---------------------------------------------------------------------------------------------

/** Um passo do tutorial junto com a aba do app que precisa estar aberta para ele. */
internal data class EtapaTutorialProfessor(val aba: String, val passo: PassoTutorial)

/**
 * Versão resumida: 10 passos curtos, ligados aos elementos reais.
 * @param temEmprestimoAtivo se o professor tem algum equipamento emprestado (para destacar o cartão real).
 * @param temHistorico e @param temProblemas não são mais usados nesta versão curta (mantidos para não mexer no MainActivity).
 */
@Suppress("UNUSED_PARAMETER")
internal fun etapasTutorialProfessor(
    temEmprestimoAtivo: Boolean,
    temHistorico: Boolean,
    temProblemas: Boolean
): List<EtapaTutorialProfessor> = listOf(
    // ETAPA A — Apresentação
    EtapaTutorialProfessor(
        "Início",
        PassoTutorial(
            "Bem-vindo ao Emprestaê Jovem",
            "Aqui você pede, devolve e acompanha os notebooks e tablets da escola. Veja em poucos passos como usar.",
            Icons.Default.Devices,
            dica = "Você pode tocar em Pular tutorial quando quiser."
        )
    ),
    EtapaTutorialProfessor(
        "Início",
        PassoTutorial(
            "Menu de baixo",
            "Use as abas Início, Pedir e Atividade para trocar de tela.",
            Icons.Default.Apps,
            alvo = TutorialProfessorAlvos.NAV_BARRA
        )
    ),

    // ETAPA B — Início
    EtapaTutorialProfessor(
        "Início",
        PassoTutorial(
            "Seus empréstimos",
            "Os equipamentos que estão com você aparecem aqui. Em cada um, toque em Devolver para entregar ou em Informar problema se ele estiver com defeito.",
            Icons.Default.CheckCircle,
            alvo = if (temEmprestimoAtivo) TutorialProfessorAlvos.INICIO_ATIVO else TutorialProfessorAlvos.INICIO_EMPRESTIMOS
        )
    ),

    // ETAPA C — Pedir
    EtapaTutorialProfessor(
        "Pedir",
        PassoTutorial(
            "Pedir com o QR Code",
            "Na aba Pedir, toque em Escanear equipamento e aponte a câmera para a etiqueta. Depois toque em Pedir emprestado.",
            Icons.Default.QrCode2,
            alvo = TutorialProfessorAlvos.PEDIR_ESCANEAR,
            dica = "Neste tutorial a câmera não abre."
        )
    ),
    EtapaTutorialProfessor(
        "Pedir",
        PassoTutorial(
            "Sem câmera?",
            "Digite o código da etiqueta aqui e toque em Buscar equipamento. O resto é igual ao QR Code.",
            Icons.Default.Keyboard,
            alvo = TutorialProfessorAlvos.PEDIR_MANUAL
        )
    ),

    // ETAPA D — Atividade
    EtapaTutorialProfessor(
        "Atividade",
        PassoTutorial(
            "Seu histórico",
            "Em Atividade ficam todos os seus empréstimos e os problemas que você informou. Use a busca e os filtros para achar o que precisa.",
            Icons.Default.History,
            alvo = TutorialProfessorAlvos.ATIV_FILTROS
        )
    ),

    // ETAPA E — Configurações
    EtapaTutorialProfessor(
        "Configurações",
        PassoTutorial(
            "Letras e toques",
            "Na engrenagem do topo, em Configurações, você aumenta o texto, liga o contraste alto e deixa os botões maiores.",
            Icons.Default.TextFields,
            alvo = TutorialProfessorAlvos.CFG_TEXTO
        )
    ),
    EtapaTutorialProfessor(
        "Configurações",
        PassoTutorial(
            "Tema claro ou escuro",
            "Escolha o visual que for melhor para os seus olhos.",
            Icons.Default.DarkMode,
            alvo = TutorialProfessorAlvos.CFG_TEMA
        )
    ),
    EtapaTutorialProfessor(
        "Configurações",
        PassoTutorial(
            "Ajuda e atualizar dados",
            "Nos três pontinhos ficam a Ajuda e o Suporte técnico. Se algo parecer desatualizado, toque em Ajuda e depois em Atualizar dados.",
            Icons.AutoMirrored.Filled.HelpOutline,
            alvo = TutorialProfessorAlvos.TOPO_MAIS
        )
    ),
    EtapaTutorialProfessor(
        "Configurações",
        PassoTutorial(
            "Sair da conta",
            "Quando terminar em um aparelho que não é seu, toque aqui para sair.",
            Icons.AutoMirrored.Filled.Logout,
            alvo = TutorialProfessorAlvos.CFG_SAIR
        )
    )
)

// ---------------------------------------------------------------------------------------------
// Controle do tutorial (usa o TutorialOverlay da Etapa 1) + ETAPA F — Conclusão
// ---------------------------------------------------------------------------------------------

/**
 * Mostra o tutorial do professor por cima do app.
 *
 * @param onIrParaAba pedido para abrir a aba do passo atual ("Início", "Pedir", "Atividade" ou "Configurações").
 * @param onAlvoAtual id do elemento destacado agora (as listas usam para rolar até ele).
 * @param onFinalizar chamado ao Pular ou ao tocar em "Começar a usar": quem chama salva a conclusão em
 *        [TutorialStorage], fecha o tutorial e volta para o Início.
 */
@Composable
fun TutorialProfessorHost(
    alvos: TutorialAlvos,
    temEmprestimoAtivo: Boolean,
    temHistorico: Boolean,
    temProblemas: Boolean,
    onIrParaAba: (String) -> Unit,
    onAlvoAtual: (String?) -> Unit,
    onFinalizar: () -> Unit
) {
    val etapas = remember(temEmprestimoAtivo, temHistorico, temProblemas) {
        etapasTutorialProfessor(temEmprestimoAtivo, temHistorico, temProblemas)
    }
    val passos = remember(etapas) { etapas.map { it.passo } }
    var passoAtual by remember { mutableStateOf<PassoTutorial?>(null) }
    var mostrarConclusao by rememberSaveable { mutableStateOf(false) }

    // Se os dados chegarem no meio de um passo (ex.: o cartão de empréstimo passa a existir), atualiza o alvo.
    LaunchedEffect(etapas) {
        val titulo = passoAtual?.titulo ?: return@LaunchedEffect
        onAlvoAtual(etapas.firstOrNull { it.passo.titulo == titulo }?.passo?.alvo)
    }

    TutorialOverlay(
        titulo = "Tutorial do professor",
        passos = passos,
        alvos = alvos,
        onPassoMudou = { passo ->
            passoAtual = passo
            onAlvoAtual(passo.alvo)
            etapas.firstOrNull { it.passo.titulo == passo.titulo }?.let { onIrParaAba(it.aba) }
        },
        onEncerrar = {
            // O TutorialOverlay usa o mesmo callback para Concluir e para Pular.
            // No último passo é "Concluir": mostra a tela final. Em qualquer outro, é "Pular".
            if (passoAtual?.titulo == passos.last().titulo) mostrarConclusao = true else onFinalizar()
        }
    )

    if (mostrarConclusao) {
        TutorialProfessorConclusao(
            onVoltar = { mostrarConclusao = false },
            onComecar = onFinalizar
        )
    }
}

/** ETAPA F: mensagem de conclusão com animação de finalização e o botão "Começar a usar". */
@Composable
private fun TutorialProfessorConclusao(onVoltar: () -> Unit, onComecar: () -> Unit) {
    BackHandler(enabled = true) { onVoltar() }
    val cores = listOf(
        MaterialTheme.colorScheme.secondary,
        Color.White,
        BrandYellow,
        MaterialTheme.colorScheme.primaryContainer
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(emprestaHeroBrush())
            // Segura os toques para o tutorial e o app por baixo não reagirem.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        ConfeteDeFinalizacao(Modifier.fillMaxSize(), cores)
        Column(
            Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(28.dp)
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SeloDeConclusao()
            Text(
                "Tudo pronto!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = EmprestaOnHero,
                textAlign = TextAlign.Center
            )
            Text(
                "Agora você já sabe pedir, devolver e acompanhar seus equipamentos. Se tiver dúvidas, a opção Ajuda fica nos três pontinhos de Configurações.",
                style = MaterialTheme.typography.bodyLarge,
                color = EmprestaOnHero,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onComecar,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) { Text("Começar a usar", fontWeight = FontWeight.Bold) }
            TextButton(onClick = onVoltar) { Text("Voltar ao tutorial", color = EmprestaOnHero) }
        }
    }
}

/** Círculo que cresce com um "balanço", ganha uma onda pulsante e desenha o visto aos poucos. */
@Composable
private fun SeloDeConclusao() {
    val escala = remember { Animatable(0f) }
    val traco = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        escala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        traco.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
    }
    val pulso = rememberInfiniteTransition(label = "selo_pulso")
    val onda by pulso.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "selo_onda"
    )
    val corFundo = MaterialTheme.colorScheme.secondary
    val corVisto = MaterialTheme.colorScheme.onSecondary
    Canvas(Modifier.size(140.dp)) {
        val c = center
        val r = size.minDimension / 2f * 0.62f * escala.value
        drawCircle(corFundo.copy(alpha = (1f - onda) * 0.35f * escala.value), radius = r * (1f + onda * 0.55f), center = c)
        drawCircle(corFundo, radius = r, center = c)
        val a = Offset(c.x - r * 0.42f, c.y + r * 0.02f)
        val b = Offset(c.x - r * 0.10f, c.y + r * 0.34f)
        val d = Offset(c.x + r * 0.46f, c.y - r * 0.30f)
        val p = traco.value
        val largura = r * 0.16f
        drawLine(corVisto, a, lerp(a, b, (p / 0.4f).coerceIn(0f, 1f)), strokeWidth = largura, cap = StrokeCap.Round)
        if (p > 0.4f) {
            drawLine(corVisto, b, lerp(b, d, ((p - 0.4f) / 0.6f).coerceIn(0f, 1f)), strokeWidth = largura, cap = StrokeCap.Round)
        }
    }
}

private class PecaDeConfete(
    val x: Float,
    val velocidade: Float,
    val fase: Float,
    val tamanho: Float,
    val giro: Float,
    val cor: Int
)

/** Confete caindo ao fundo da tela final. Não recebe toques. */
@Composable
private fun ConfeteDeFinalizacao(modifier: Modifier, cores: List<Color>) {
    val pecas = remember {
        val sorteio = Random(7)
        List(36) {
            PecaDeConfete(
                x = sorteio.nextFloat(),
                velocidade = 0.6f + sorteio.nextFloat() * 0.8f,
                fase = sorteio.nextFloat(),
                tamanho = 6f + sorteio.nextFloat() * 8f,
                giro = sorteio.nextFloat() * 360f,
                cor = sorteio.nextInt(4)
            )
        }
    }
    val transicao = rememberInfiniteTransition(label = "confete")
    val t by transicao.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart),
        label = "confete_t"
    )
    Canvas(modifier) {
        pecas.forEach { peca ->
            val progresso = (t * peca.velocidade + peca.fase) % 1f
            val px = peca.x * size.width + sin(progresso * 12.566f + peca.fase * 6.283f) * 14.dp.toPx()
            val py = progresso * (size.height + 40.dp.toPx()) - 20.dp.toPx()
            val lado = peca.tamanho.dp.toPx()
            val cor = cores[peca.cor % cores.size].copy(alpha = 0.85f)
            rotate(degrees = peca.giro + t * 360f * peca.velocidade, pivot = Offset(px, py)) {
                drawRect(cor, topLeft = Offset(px - lado / 2f, py - lado / 2f), size = Size(lado, lado * 0.55f))
            }
        }
    }
}