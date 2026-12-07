package com.example.emprestaa

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emprestaa.data.FatiaGrafico
import com.example.emprestaa.data.GestaoUiState
import com.example.emprestaa.data.GestaoViewModel
import com.example.emprestaa.data.ResumoGestao
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.layout.heightIn
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.EmprestaAnimatedDialog
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaCard
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.emprestaHeroBrush
import com.example.emprestaa.ui.theme.emprestaNavItemColors
import com.example.emprestaa.ui.theme.emprestaTopBarColors
import kotlinx.coroutines.delay

/** Atualização automática enquanto o painel está aberto (decisão aprovada: 30 segundos). */
private const val INTERVALO_AUTOMATICO_MS = 30_000L

// Cores fixas do cartão de destaque (sempre azul institucional, nos temas claro e escuro).
private val HeroAzulEscuro = Color(0xFF0B2D5B)
private val HeroAzulClaro = Color(0xFF1F5AA6)
private val HeroAmarelo = Color(0xFFF4B400)

/**
 * Painel principal da Gestão Escolar. O acesso é validado no servidor (função usuario_e_gestao) antes de
 * qualquer dado ser carregado, e os dados continuam protegidos pela RLS do Supabase.
 *
 * @param usuarioId id do usuário logado; separa o estado do painel entre contas diferentes no mesmo aparelho.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestaoDashboard(
    nome: String,
    usuarioId: String,
    onSair: () -> Unit,
    onIr: (String) -> Unit,
    modoVisual: String = "Claro",
    onModoVisual: (String) -> Unit = {},
    onReabrirTutorial: () -> Unit,
    viewModel: GestaoViewModel = viewModel(key = "gestao-$usuarioId")
) {
    val estado by viewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    // Carrega ao abrir/voltar ao app e repete a cada 30 s somente enquanto o painel está visível.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.carregar()
            while (true) {
                delay(INTERVALO_AUTOMATICO_MS)
                viewModel.carregar(silencioso = true)
            }
        }
    }

    var menuAberto by remember { mutableStateOf(false) }
    var confirmarSaida by rememberSaveable { mutableStateOf(false) }
    val ocupado = estado.carregando || estado.atualizando

    if (confirmarSaida) {
        EmprestaAnimatedDialog(onDismissRequest = { confirmarSaida = false }) { fechar ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(emprestaHeroBrush())
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = BrandYellow.copy(alpha = 0.2f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, BrandYellow.copy(alpha = 0.5f)),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(26.dp))
                        }
                    }
                    Text(
                        "Sair da conta?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmprestaOnHero,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(3.dp).background(BrandYellow))
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    "Tem certeza de que deseja sair da sua conta?",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { fechar() },
                        shape = EmprestaButtonShape,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Cancelar", fontWeight = FontWeight.SemiBold) }
                    Button(
                        onClick = { confirmarSaida = false; onSair() },
                        shape = EmprestaButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Sair", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    Scaffold(
        bottomBar = { BarraGestao(selecionada = "painel", onIr = onIr) },
        topBar = {
            TopAppBar(
                title = {
                    Column(Modifier.alvoTutorialGestao(TutorialGestaoAlvos.PAINEL)) {
                        Text(
                            "Painel da Gestão",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            if (nome.isBlank()) "Olá!" else "Olá, ${nome.substringBefore(' ')}!",
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalContentColor.current.copy(alpha = .82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.carregar() }, enabled = !estado.acessoNegado) {
                        if (ocupado) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp).semantics { contentDescription = "Atualizando informações" },
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Atualizar informações")
                        }
                    }
                    Box {
                        IconButton(onClick = { menuAberto = true }, modifier = Modifier.alvoTutorialGestao(TutorialGestaoAlvos.PROFESSORES)) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Mais opções")
                        }
                        DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                            DropdownMenuItem(
                                text = { Text("Manual do Usuário") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                                onClick = { menuAberto = false; onReabrirTutorial() }
                            )
                            DropdownMenuItem(
                                text = { Text("Professores e usuários") },
                                leadingIcon = { Icon(Icons.Default.Group, contentDescription = null) },
                                onClick = { menuAberto = false; onIr("professores") }
                            )
                            DropdownMenuItem(
                                text = { Text("Histórico e auditoria") },
                                leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                                onClick = { menuAberto = false; onIr("auditoria") }
                            )
                            DropdownMenuItem(
                                text = { Text("Tema claro") },
                                leadingIcon = { Icon(Icons.Default.LightMode, contentDescription = null) },
                                trailingIcon = { if (modoVisual != "Escuro") Icon(Icons.Default.Check, contentDescription = "Selecionado") },
                                onClick = { menuAberto = false; onModoVisual("Claro") }
                            )
                            DropdownMenuItem(
                                text = { Text("Tema escuro") },
                                leadingIcon = { Icon(Icons.Default.DarkMode, contentDescription = null) },
                                trailingIcon = { if (modoVisual == "Escuro") Icon(Icons.Default.Check, contentDescription = "Selecionado") },
                                onClick = { menuAberto = false; onModoVisual("Escuro") }
                            )
                            DropdownMenuItem(
                                text = { Text("Sair da conta") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                                onClick = { menuAberto = false; confirmarSaida = true }
                            )
                        }
                    }
                },
                colors = emprestaTopBarColors()
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.widthIn(max = 760.dp).fillMaxHeight().align(Alignment.TopCenter)) {
                ConteudoGestao(
                    estado = estado,
                    onTentarNovamente = { viewModel.carregar() },
                    onSair = { confirmarSaida = true },
                    onIr = onIr
                )
            }
        }
    }
}

@Composable
private fun ConteudoGestao(
    estado: GestaoUiState,
    onTentarNovamente: () -> Unit,
    onSair: () -> Unit,
    onIr: (String) -> Unit
) {
    val resumo = estado.resumo
    when {
        estado.acessoNegado -> MensagemCentral(
            icone = Icons.Default.Lock,
            titulo = "Acesso restrito",
            texto = "Esta conta não tem permissão de Gestão. Entre com uma conta da Gestão escolar.",
            botao = "Sair da conta",
            onClick = onSair
        )
        resumo == null && estado.erro == null -> EsqueletoCarregando()
        resumo == null -> MensagemCentral(
            icone = Icons.Default.CloudOff,
            titulo = "Não foi possível carregar o painel",
            texto = estado.erro ?: "Tente novamente.",
            botao = "Tentar novamente",
            onClick = onTentarNovamente
        )
        resumo.vazio -> MensagemCentral(
            icone = Icons.Default.Inbox,
            titulo = "Nenhum dado ainda",
            texto = "Ainda não há equipamentos, empréstimos ou defeitos cadastrados.",
            botao = "Atualizar",
            onClick = onTentarNovamente
        )
        else -> Painel(resumo, estado.atualizadoEm, estado.erro, onTentarNovamente, onIr)
    }
}

/** Tela de carregamento com blocos que "respiram" no lugar do painel (mais agradável que só um círculo). */
@Composable
private fun EsqueletoCarregando() {
    val transicao = rememberInfiniteTransition(label = "esqueleto")
    val alfa by transicao.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "alfa"
    )
    val cor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = alfa)
    Column(
        Modifier.fillMaxSize().padding(16.dp).semantics {
            contentDescription = "Carregando o painel"
            liveRegion = LiveRegionMode.Polite
        },
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(170.dp).background(cor, RoundedCornerShape(24.dp)))
        repeat(3) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f).height(76.dp).background(cor, RoundedCornerShape(18.dp)))
                Box(Modifier.weight(1f).height(76.dp).background(cor, RoundedCornerShape(18.dp)))
            }
        }
        Text(
            "Carregando o painel…",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun MensagemCentral(icone: ImageVector, titulo: String, texto: String, botao: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(72.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(34.dp))
            }
            Text(
                titulo,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                texto,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(botao, fontWeight = FontWeight.SemiBold) }
        }
    }
}

private data class Indicador(val rotulo: String, val valor: String, val icone: ImageVector, val cor: Color)

@Composable
private fun Painel(resumo: ResumoGestao, atualizadoEm: String?, erro: String?, onAtualizar: () -> Unit, onIr: (String) -> Unit) {
    val paleta = rememberPaleta()
    val roxo = paleta.serie[3]
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { CartaoDestaque(resumo, atualizadoEm, Modifier.alvoTutorialGestao(TutorialGestaoAlvos.VISAO_GERAL)) }

        if (erro != null) item { AvisoErro(erro, onAtualizar) }

        if (resumo.defeitosEmAberto > 0) {
            item { AlertaDefeitos(resumo.defeitosEmAberto, paleta.laranja) { onIr("ocorrencias") } }
        }

        item { TituloSecao("Equipamentos", "Situação atual do inventário") }
        item {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CartaoIndicadorCompacto(
                    Indicador("Total", resumo.totalEquipamentos.toString(), Icons.Default.Inventory2, paleta.azul),
                    Modifier.weight(1f).fillMaxHeight()
                )
                CartaoIndicadorCompacto(
                    Indicador("Notebooks", resumo.notebooks.toString(), Icons.Default.Laptop, paleta.azul),
                    Modifier.weight(1f).fillMaxHeight()
                )
                CartaoIndicadorCompacto(
                    Indicador("Tablets", resumo.tablets.toString(), Icons.Default.TabletAndroid, roxo),
                    Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
        item {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CartaoIndicadorCompacto(
                    Indicador("Disponíveis", resumo.disponiveis.toString(), Icons.Default.CheckCircle, paleta.verde),
                    Modifier.weight(1f).fillMaxHeight()
                )
                CartaoIndicadorCompacto(
                    Indicador("Emprestados", resumo.emprestados.toString(), Icons.Default.SwapHoriz, paleta.azul),
                    Modifier.weight(1f).fillMaxHeight()
                )
                CartaoIndicadorCompacto(
                    Indicador("Manutenção", resumo.manutencao.toString(), Icons.Default.Build, paleta.laranja),
                    Modifier.weight(1f).fillMaxHeight()
                )
            }
        }

        item { TituloSecao("Pessoas e empréstimos", "Quem está usando os equipamentos") }
        item {
            LinhaIndicadores(
                Indicador("Empréstimos ativos", resumo.emprestimosAtivos.toString(), Icons.Default.Schedule, paleta.azul),
                Indicador("Professores cadastrados", resumo.professores?.toString() ?: "–", Icons.Default.Group, roxo)
            )
        }

        item { TituloSecao("Defeitos", "Problemas informados pelos professores") }
        item {
            LinhaIndicadores(
                Indicador("Defeitos registrados", resumo.defeitosRegistrados.toString(), Icons.Default.BugReport, paleta.cinza),
                Indicador(
                    "Defeitos em aberto",
                    resumo.defeitosEmAberto.toString(),
                    Icons.Default.ReportProblem,
                    if (resumo.defeitosEmAberto > 0) paleta.laranja else paleta.verde
                )
            )
        }

        item { TituloSecao("Gráficos", "Visão geral em imagens") }
        item {
            CartaoGrafico("Situação dos equipamentos") {
                GraficoRosca(resumo.situacaoEquipamentos, { corSituacao(it, paleta) }, resumo.totalEquipamentos)
            }
        }
        item {
            CartaoGrafico("Equipamentos por tipo") {
                GraficoBarras(resumo.equipamentosPorTipo, paleta, "Nenhum equipamento cadastrado.")
            }
        }
        item {
            CartaoGrafico("Defeitos por situação") {
                GraficoBarras(resumo.defeitosPorSituacao, paleta, "Nenhum defeito registrado.")
            }
        }

        item { TituloSecao("Atalhos", "Outras áreas da Gestão") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Atalho(
                    rotulo = "Professores e usuários",
                    apoio = "Gerencie contas, perfis e permissões",
                    icone = Icons.Default.Group,
                    modifier = Modifier.fillMaxWidth()
                ) { onIr("professores") }
                Atalho(
                    rotulo = "Histórico e auditoria",
                    apoio = "Consulte todas as ações registradas",
                    icone = Icons.Default.History,
                    modifier = Modifier.fillMaxWidth()
                ) { onIr("auditoria") }
            }
        }

        item {
            Text(
                "Atualiza sozinho a cada 30 segundos enquanto este painel está aberto.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)
            )
        }
    }
}

/** Valor que vai de 0 a 1 quando o item aparece pela primeira vez (usado nas animações dos gráficos). */
@Composable
private fun rememberEntrada(): Float {
    var iniciar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { iniciar = true }
    val valor by animateFloatAsState(if (iniciar) 1f else 0f, tween(800), label = "entrada")
    return valor
}

/** Cartão azul de destaque no topo: quanto do parque de equipamentos está livre agora. */
@Composable
private fun CartaoDestaque(resumo: ResumoGestao, atualizadoEm: String?, modifier: Modifier = Modifier) {
    val total = resumo.totalEquipamentos
    val fracao = if (total > 0) resumo.disponiveis.toFloat() / total else 0f
    val porcentagem = Math.round(fracao * 100)
    var iniciar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { iniciar = true }
    val animada by animateFloatAsState(if (iniciar) fracao else 0f, tween(900), label = "disponiveis")
    val forma = RoundedCornerShape(24.dp)
    Box(
        modifier.fillMaxWidth().clip(forma).background(Brush.linearGradient(listOf(HeroAzulEscuro, HeroAzulClaro))).semantics(mergeDescendants = true) {}
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.07f), radius = size.minDimension * 0.6f, center = Offset(size.width * 0.96f, size.height * 0.04f))
            drawCircle(Color.White.copy(alpha = 0.05f), radius = size.minDimension * 0.4f, center = Offset(size.width * 0.05f, size.height * 1.02f))
        }
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = Color.White.copy(alpha = 0.14f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = HeroAmarelo, modifier = Modifier.padding(8.dp).size(20.dp))
                    }
                    Text("Visão geral", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.92f))
                }
                if (atualizadoEm != null) {
                    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.14f), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(7.dp).background(Color(0xFF4ADE80), CircleShape))
                            Text("Atualizado às $atualizadoEm", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$porcentagem%", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("livres agora", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.88f), modifier = Modifier.padding(bottom = 5.dp))
            }
            Text("${resumo.disponiveis} de $total equipamentos disponíveis para empréstimo", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            Canvas(Modifier.fillMaxWidth().height(10.dp)) {
                val raio = CornerRadius(5.dp.toPx())
                drawRoundRect(Color.White.copy(alpha = 0.22f), size = size, cornerRadius = raio)
                if (animada > 0f) drawRoundRect(HeroAmarelo, size = Size((size.width * animada).coerceAtLeast(10.dp.toPx()), size.height), cornerRadius = raio)
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniNumero("Emprestados", resumo.emprestados.toString(), Modifier.weight(1f))
                MiniNumero("Em manutenção", resumo.manutencao.toString(), Modifier.weight(1f))
                MiniNumero("Empréstimos ativos", resumo.emprestimosAtivos.toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniNumero(rotulo: String, valor: String, modifier: Modifier) {
    Column(
        modifier
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text(rotulo, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.86f), maxLines = 2)
    }
}

@Composable
private fun AvisoErro(erro: String, onAtualizar: () -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f), forma)
            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f), forma)
            .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 6.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "Não foi possível atualizar. $erro",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.error
        )
        TextButton(onClick = onAtualizar, colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())) {
            Text("Tentar novamente")
        }
    }
}

/** Faixa de alerta que aparece só quando existem defeitos em aberto e leva direto às Ocorrências. */
@Composable
private fun AlertaDefeitos(quantidade: Int, cor: Color, onClick: () -> Unit) {
    val forma = RoundedCornerShape(18.dp)
    val texto = if (quantidade == 1) "1 defeito em aberto" else "$quantidade defeitos em aberto"
    Row(
        Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(cor.copy(alpha = 0.14f))
            .border(1.dp, cor.copy(alpha = 0.55f), forma)
            .clickable(onClickLabel = "Abrir ocorrências", role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(42.dp).background(cor.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = cor, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(texto, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                "Toque para ver as ocorrências",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TituloSecao(texto: String, apoio: String? = null) {
    Row(
        Modifier.padding(top = 8.dp).semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.width(5.dp).height(34.dp).background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(3.dp)))
        Column {
            Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (apoio != null) {
                Text(apoio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun LinhaIndicadores(a: Indicador, b: Indicador) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CartaoIndicador(a, Modifier.weight(1f).fillMaxHeight())
        CartaoIndicador(b, Modifier.weight(1f).fillMaxHeight())
    }
}

@Composable
private fun CartaoIndicadorCompacto(indicador: Indicador, modifier: Modifier) {
    EmprestaCard(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .clearAndSetSemantics { contentDescription = "${indicador.rotulo}: ${indicador.valor}" },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(color = indicador.cor.copy(alpha = 0.14f), shape = RoundedCornerShape(11.dp)) {
                    Icon(indicador.icone, contentDescription = null, tint = indicador.cor, modifier = Modifier.padding(7.dp).size(19.dp))
                }
                Box(Modifier.size(width = 14.dp, height = 4.dp).background(indicador.cor.copy(alpha = 0.45f), CircleShape))
            }
            Text(
                indicador.valor,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                indicador.rotulo,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CartaoIndicador(indicador: Indicador, modifier: Modifier) {
    EmprestaCard(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .clearAndSetSemantics { contentDescription = "${indicador.rotulo}: ${indicador.valor}" },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(42.dp).background(indicador.cor.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(indicador.icone, contentDescription = null, tint = indicador.cor, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    indicador.valor,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    indicador.rotulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun Atalho(rotulo: String, apoio: String, icone: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    EmprestaCard(modifier, onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(rotulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(apoio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun CartaoGrafico(titulo: String, conteudo: @Composable () -> Unit) {
    EmprestaCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() }
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            conteudo()
        }
    }
}

/** Cores dos gráficos: legíveis no tema claro e no escuro. Sempre acompanhadas de texto e número. */
internal class Paleta(val verde: Color, val azul: Color, val laranja: Color, val cinza: Color, val serie: List<Color>)

/** Cor legível para botões de texto: azul-marinho no tema claro e amarelo no escuro (cor primária do tema). */
@Composable
internal fun corBotaoTexto(): Color {
    return MaterialTheme.colorScheme.primary
}

@Composable
internal fun rememberPaleta(): Paleta {
    val escuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return remember(escuro) {
        if (escuro) Paleta(
            verde = Color(0xFF4CC38A), azul = Color(0xFF7FB2F0), laranja = Color(0xFFFFC247), cinza = Color(0xFFB7C7D8),
            serie = listOf(Color(0xFF7FB2F0), Color(0xFF4CC38A), Color(0xFFFFC247), Color(0xFFD7A6F5), Color(0xFFB7C7D8))
        ) else Paleta(
            verde = Color(0xFF287653), azul = Color(0xFF2F6DB5), laranja = Color(0xFF956500), cinza = Color(0xFF60758D),
            serie = listOf(Color(0xFF2F6DB5), Color(0xFF287653), Color(0xFF956500), Color(0xFF7A4BB5), Color(0xFF60758D))
        )
    }
}

private fun corSituacao(fatia: FatiaGrafico, paleta: Paleta): Color = when (fatia.chave) {
    "disponivel" -> paleta.verde
    "em uso" -> paleta.azul
    "manutencao" -> paleta.laranja
    else -> paleta.cinza
}

@Composable
private fun GraficoRosca(fatias: List<FatiaGrafico>, cor: (FatiaGrafico) -> Color, total: Int) {
    if (total == 0) {
        Text("Nenhum equipamento cadastrado.", style = MaterialTheme.typography.bodyMedium)
        return
    }
    val progresso = rememberEntrada()
    val trilho = MaterialTheme.colorScheme.surfaceVariant
    val descricao = "Situação dos equipamentos. " + fatias.joinToString(". ") { "${it.rotulo}: ${it.valor}" }
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(Modifier.size(182.dp).clearAndSetSemantics { contentDescription = descricao }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val traco = 22.dp.toPx()
                val lado = size.minDimension - traco
                val canto = Offset((size.width - lado) / 2f, (size.height - lado) / 2f)
                drawArc(
                    color = trilho, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    topLeft = canto, size = Size(lado, lado), style = Stroke(traco)
                )
                val comValor = fatias.count { it.valor > 0 }
                val folga = if (comValor > 1) 5f else 0f
                var inicio = -90f
                fatias.forEach { fatia ->
                    if (fatia.valor > 0) {
                        val angulo = 360f * fatia.valor / total
                        val varredura = ((angulo - folga) * progresso).coerceAtLeast(0f)
                        drawArc(
                            color = cor(fatia),
                            startAngle = inicio + folga / 2f,
                            sweepAngle = varredura,
                            useCenter = false,
                            topLeft = canto,
                            size = Size(lado, lado),
                            style = Stroke(traco, cap = StrokeCap.Round)
                        )
                        inicio += angulo
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(total.toString(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
                Text("equipamentos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            fatias.forEach { fatia ->
                val porcentagem = Math.round(100f * fatia.valor / total)
                val corFatia = cor(fatia)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp).semantics(mergeDescendants = true) {},
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(Modifier.size(12.dp).background(corFatia, CircleShape))
                        Text(fatia.rotulo, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("${fatia.valor}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Surface(shape = CircleShape, color = corFatia.copy(alpha = 0.16f)) {
                            Text(
                                "$porcentagem%",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = corFatia
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GraficoBarras(fatias: List<FatiaGrafico>, paleta: Paleta, textoVazio: String) {
    if (fatias.isEmpty()) {
        Text(textoVazio, style = MaterialTheme.typography.bodyMedium)
        return
    }
    val progresso = rememberEntrada()
    val total = fatias.sumOf { it.valor }.coerceAtLeast(1)
    val maximo = fatias.maxOf { it.valor }.coerceAtLeast(1)
    val trilho = MaterialTheme.colorScheme.surfaceVariant
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        fatias.forEachIndexed { indice, fatia ->
            val cor = paleta.serie[indice % paleta.serie.size]
            val porcentagem = Math.round(100f * fatia.valor / total)
            Column(
                Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "${fatia.rotulo}: ${fatia.valor}" },
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(9.dp).background(cor, CircleShape))
                    Text(fatia.rotulo, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Surface(color = cor.copy(alpha = 0.14f), shape = CircleShape) {
                        Text(
                            "${fatia.valor} ($porcentagem%)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = cor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                Canvas(Modifier.fillMaxWidth().height(12.dp)) {
                    val raio = CornerRadius(6.dp.toPx())
                    drawRoundRect(color = trilho, size = size, cornerRadius = raio)
                    if (fatia.valor > 0) {
                        val largura = (size.width * fatia.valor / maximo * progresso).coerceAtLeast(12.dp.toPx())
                        drawRoundRect(color = cor, size = Size(largura, size.height), cornerRadius = raio)
                    }
                }
            }
        }
    }
}

/** Barra inferior da área da Gestão. Cada etapa nova acrescenta um destino aqui. */
@Composable
internal fun BarraGestao(selecionada: String, onIr: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        listOf(
            Triple("painel", "Painel", Icons.Default.Home),
            Triple("equipamentos", "Equipamentos", Icons.Default.Devices),
            Triple("emprestimos", "Empréstimos", Icons.Default.SwapHoriz),
            Triple("ocorrencias", "Ocorrências", Icons.Default.Warning),
            Triple("relatorios", "Relatórios", Icons.Default.BarChart)
        ).forEach { (destino, rotulo, icone) ->
            NavigationBarItem(
                selected = selecionada == destino,
                onClick = { if (selecionada != destino) onIr(destino) },
                modifier = Modifier.alvoTutorialGestao(
                    when (destino) {
                        "equipamentos" -> TutorialGestaoAlvos.EQUIPAMENTOS
                        "emprestimos" -> TutorialGestaoAlvos.EMPRESTIMOS
                        "relatorios" -> TutorialGestaoAlvos.RELATORIOS
                        else -> null
                    }
                ),
                icon = { Icon(icone, contentDescription = null) },
                label = { Text(rotulo, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = emprestaNavItemColors()
            )
        }
    }
}

/** As cinco abas da barra inferior da Gestão, na ordem em que aparecem. */
private val abasGestao = listOf("painel", "equipamentos", "emprestimos", "ocorrencias", "relatorios")

/**
 * Deslizar o dedo para o lado troca de aba (esquerda = próxima, direita = anterior), como no painel do professor.
 * Listas e carrosséis que já rolam na horizontal continuam funcionando, porque eles consomem o gesto antes.
 */
private fun Modifier.deslizarEntreAbas(indice: Int, total: Int, onTrocar: (Int) -> Unit): Modifier =
    pointerInput(indice, total) {
        var acumulado = 0f
        detectHorizontalDragGestures(
            onDragStart = { acumulado = 0f },
            onDragEnd = {
                val limite = size.width * 0.22f
                if (acumulado <= -limite && indice < total - 1) onTrocar(indice + 1)
                else if (acumulado >= limite && indice > 0) onTrocar(indice - 1)
                acumulado = 0f
            },
            onDragCancel = { acumulado = 0f },
            onHorizontalDrag = { _, quantidade -> acumulado += quantidade }
        )
    }

/** Raiz da área da Gestão: alterna entre o painel e as telas de gerenciamento. */
@Composable
fun GestaoApp(nome: String, usuarioId: String, onSair: () -> Unit, modoVisual: String = "Claro", onModoVisual: (String) -> Unit = {}) {
    var tela by rememberSaveable { mutableStateOf("painel") }
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("empresta-ae-local", 0) }
    val alvosTutorial = rememberTutorialAlvos()
    var tutorialAberto by rememberSaveable(usuarioId) {
        mutableStateOf(usuarioId.isNotBlank() && !TutorialStorage.jaConcluido(prefs, TutorialStorage.GESTAO, usuarioId))
    }
    // O botão Voltar do celular leva de volta ao painel.
    BackHandler(enabled = tela != "painel") { tela = "painel" }
    val indiceAba = abasGestao.indexOf(tela)
    CompositionLocalProvider(LocalTutorialGestaoAlvos provides alvosTutorial) {
        Box(
            Modifier
                .fillMaxSize()
                .then(
                    if (indiceAba >= 0) Modifier.deslizarEntreAbas(indiceAba, abasGestao.size) { tela = abasGestao[it] }
                    else Modifier
                )
        ) {
            AnimatedContent(
                targetState = tela,
                transitionSpec = {
                    val de = abasGestao.indexOf(initialState)
                    val para = abasGestao.indexOf(targetState)
                    val direcao = if (de < 0 || para < 0) 0 else if (para > de) 1 else -1
                    if (direcao == 0) {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    } else {
                        (slideInHorizontally(tween(260)) { it * direcao / 3 } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(220)) { -it * direcao / 3 } + fadeOut(tween(160)))
                    }
                },
                label = "gestao_telas"
            ) { alvo ->
                when (alvo) {
                    "equipamentos" -> GestaoEquipamentos(usuarioId = usuarioId, onIr = { tela = it })
                    "emprestimos" -> GestaoEmprestimos(usuarioId = usuarioId, onIr = { tela = it })
                    "ocorrencias" -> GestaoOcorrencias(usuarioId = usuarioId, onIr = { tela = it })
                    "relatorios" -> GestaoRelatorios(usuarioId = usuarioId, onIr = { tela = it })
                    "professores" -> GestaoProfessores(usuarioId = usuarioId, onIr = { tela = it })
                    "auditoria" -> GestaoAuditoria(usuarioId = usuarioId, onIr = { tela = it })
                    else -> GestaoDashboard(
                        nome = nome,
                        usuarioId = usuarioId,
                        onSair = onSair,
                        onIr = { tela = it },
                        modoVisual = modoVisual,
                        onModoVisual = onModoVisual,
                        onReabrirTutorial = { tela = "painel"; tutorialAberto = true }
                    )
                }
            }
        }
        if (tutorialAberto) {
            TutorialGestaoHost(
                alvos = alvosTutorial,
                onIrParaTela = { tela = it },
                onFinalizar = {
                    TutorialStorage.marcarConcluido(prefs, TutorialStorage.GESTAO, usuarioId)
                    tutorialAberto = false
                    tela = "painel"
                }
            )
        }
    }
}
