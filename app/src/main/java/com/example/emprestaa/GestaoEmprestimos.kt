package com.example.emprestaa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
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
import com.example.emprestaa.data.EmprestimoGestao
import com.example.emprestaa.data.FiltroEmprestimo
import com.example.emprestaa.data.GestaoEmprestimosViewModel
import com.example.emprestaa.data.ResumoEmprestimos
import com.example.emprestaa.data.filtrarEmprestimos
import com.example.emprestaa.data.historicoDevolucoes
import com.example.emprestaa.ui.theme.AvailableGreen
import com.example.emprestaa.ui.theme.BrandNavy
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.EmprestaAnimatedDialog
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaCard
import com.example.emprestaa.ui.theme.EmprestaFilter
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.EmprestaSectionHeader
import com.example.emprestaa.ui.theme.EmprestaTextField
import com.example.emprestaa.ui.theme.GestaoCartaoItem
import com.example.emprestaa.ui.theme.GestaoGradeIndicadores
import com.example.emprestaa.ui.theme.GestaoSelo
import com.example.emprestaa.ui.theme.LocalAltoContraste
import com.example.emprestaa.ui.theme.TomGestao
import com.example.emprestaa.ui.theme.emprestaHeroBrush
import com.example.emprestaa.ui.theme.emprestaTopBarColors
import kotlinx.coroutines.delay

/** Atualização automática enquanto a tela está aberta (mesma regra aprovada para o painel: 30 segundos). */
private const val INTERVALO_EMPRESTIMOS_MS = 30_000L

private const val NAO_INFORMADO = "Não informado"

private fun corSituacaoEmprestimo(item: EmprestimoGestao, paleta: Paleta): Color = when {
    item.ativo -> paleta.azul
    item.devolvido -> paleta.verde
    else -> paleta.cinza
}

private data class NumeroResumo(val rotulo: String, val valor: Int)

/**
 * Empréstimos e devoluções de todos os professores. A Gestão consulta e pode devolver, em nome do professor,
 * um empréstimo ativo. O acesso é validado no servidor (usuario_e_gestao) e os dados continuam protegidos pela RLS.
 *
 * @param usuarioId id do usuário logado; separa o estado da tela entre contas diferentes no mesmo aparelho.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestaoEmprestimos(
    usuarioId: String,
    onIr: (String) -> Unit,
    viewModel: GestaoEmprestimosViewModel = viewModel(key = "gestao-emprestimos-$usuarioId")
) {
    val estado by viewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val contexto = LocalContext.current
    val avisosPersistentes = remember {
        AcessibilidadeStorage.carregar(contexto.getSharedPreferences("empresta-ae-local", 0)).avisosPersistentes
    }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.aviso) {
        estado.aviso?.let {
            snackbar.showSnackbar(
                message = it,
                withDismissAction = avisosPersistentes,
                duration = if (avisosPersistentes) SnackbarDuration.Indefinite else SnackbarDuration.Short
            )
            viewModel.consumirAviso()
        }
    }

    // Carrega ao abrir/voltar ao app e repete a cada 30 s somente enquanto a tela está visível.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.carregar()
            while (true) {
                delay(INTERVALO_EMPRESTIMOS_MS)
                viewModel.carregar(silencioso = true)
            }
        }
    }

    var pesquisa by rememberSaveable { mutableStateOf("") }
    var filtroNome by rememberSaveable { mutableStateOf(FiltroEmprestimo.TODOS.name) }
    var mostrarHistorico by rememberSaveable { mutableStateOf(false) }
    var detalheId by rememberSaveable { mutableStateOf<Long?>(null) }
    var confirmarDevolucaoId by rememberSaveable { mutableStateOf<Long?>(null) }
    var novoEmprestimo by rememberSaveable { mutableStateOf(false) }
    val paleta = rememberPaleta()
    val filtro = FiltroEmprestimo.entries.firstOrNull { it.name == filtroNome } ?: FiltroEmprestimo.TODOS

    val detalhe = detalheId?.let { id -> estado.itens.firstOrNull { it.id == id } }
    if (detalhe != null) {
        DetalheEmprestimoDialog(
            item = detalhe,
            cor = corSituacaoEmprestimo(detalhe, paleta),
            salvando = estado.salvando,
            onDevolver = { confirmarDevolucaoId = detalhe.id },
            onFechar = { detalheId = null }
        )
    }

    if (novoEmprestimo) {
        NovoEmprestimoDialog(
            professores = estado.professoresAtivos,
            equipamentos = estado.equipamentosLivres,
            salvando = estado.salvando,
            onConfirmar = { professor, equipamento ->
                viewModel.emprestarPara(professor, equipamento) { novoEmprestimo = false }
            },
            onFechar = { novoEmprestimo = false }
        )
    }

    val paraDevolver = confirmarDevolucaoId?.let { id -> estado.itens.firstOrNull { it.id == id } }
    if (paraDevolver != null) {
        AlertDialog(
            onDismissRequest = { if (!estado.salvando) confirmarDevolucaoId = null },
            title = { Text("Devolver equipamento?") },
            text = {
                Text(
                    "Registrar a devolução de ${paraDevolver.equipamento ?: "este equipamento"} " +
                            "(etiqueta ${paraDevolver.etiqueta ?: NAO_INFORMADO}) em nome de " +
                            "${paraDevolver.professor ?: "professor não identificado"}? " +
                            "Use quando o professor não puder devolver. O equipamento volta a ficar disponível."
                )
            },
            confirmButton = {
                Button(
                    enabled = !estado.salvando,
                    onClick = {
                        viewModel.devolver(paraDevolver) {
                            confirmarDevolucaoId = null
                            detalheId = null
                        }
                    }
                ) { Text(if (estado.salvando) "Registrando…" else "Devolver") }
            },
            dismissButton = {
                TextButton(
                    enabled = !estado.salvando,
                    onClick = { confirmarDevolucaoId = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())
                ) { Text("Cancelar") }
            }
        )
    }

    val ocupado = estado.carregando || estado.atualizando
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { BarraGestao(selecionada = "emprestimos", onIr = onIr) },
        floatingActionButton = {
            if (estado.resumo != null && !estado.acessoNegado) {
                ExtendedFloatingActionButton(
                    onClick = { novoEmprestimo = true },
                    containerColor = BrandYellow,
                    contentColor = BrandNavy,
                    shape = RoundedCornerShape(16.dp),
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Novo empréstimo", fontWeight = FontWeight.Bold) }
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Empréstimos e devoluções",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.carregar() }) {
                        if (ocupado) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp).semantics { contentDescription = "Atualizando os empréstimos" },
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Atualizar os empréstimos")
                        }
                    }
                },
                colors = emprestaTopBarColors()
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.widthIn(max = 760.dp).fillMaxHeight().align(Alignment.TopCenter)) {
                val resumo = estado.resumo
                when {
                    estado.acessoNegado -> MensagemEmprestimos(
                        titulo = "Acesso restrito à Gestão",
                        texto = "Esta conta não tem permissão de Gestão para consultar os empréstimos.",
                        botao = null,
                        onClick = {}
                    )
                    estado.carregando && resumo == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator()
                            Text("Carregando empréstimos…", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        }
                    }
                    estado.erro != null && resumo == null -> MensagemEmprestimos(
                        titulo = "Não foi possível carregar os empréstimos",
                        texto = estado.erro ?: "Tente novamente.",
                        botao = "Tentar novamente",
                        onClick = { viewModel.carregar() }
                    )
                    resumo != null -> {
                        val base = remember(estado.itens, mostrarHistorico) {
                            if (mostrarHistorico) historicoDevolucoes(estado.itens) else estado.itens
                        }
                        val lista = remember(base, pesquisa, filtro, mostrarHistorico) {
                            filtrarEmprestimos(base, pesquisa, if (mostrarHistorico) FiltroEmprestimo.TODOS else filtro)
                        }
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item { IndicadoresEmprestimos(resumo, onNovoEmprestimo = { novoEmprestimo = true }) }
                            item {
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    EmprestaFilter(
                                        selected = !mostrarHistorico,
                                        onClick = { mostrarHistorico = false },
                                        text = "Todos os empréstimos"
                                    )
                                    EmprestaFilter(
                                        selected = mostrarHistorico,
                                        onClick = { mostrarHistorico = true },
                                        text = "Histórico de devoluções (${resumo.devolvidos})"
                                    )
                                }
                            }
                            item {
                                EmprestaTextField(
                                    value = pesquisa,
                                    onValueChange = { pesquisa = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = "Buscar por professor, etiqueta ou equipamento",
                                    leadingIcon = Icons.Default.Search,
                                    singleLine = true
                                )
                            }
                            if (!mostrarHistorico) item {
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FiltroEmprestimo.entries.forEach { f ->
                                        val quantidade = when (f) {
                                            FiltroEmprestimo.TODOS -> resumo.total
                                            FiltroEmprestimo.ATIVOS -> resumo.ativos
                                            FiltroEmprestimo.DEVOLVIDOS -> resumo.devolvidos
                                        }
                                        EmprestaFilter(
                                            selected = filtro == f,
                                            onClick = { filtroNome = f.name },
                                            text = "${f.rotulo} ($quantidade)"
                                        )
                                    }
                                }
                            }
                            if (estado.erro != null) item {
                                Row(
                                    Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "Não foi possível atualizar. ${estado.erro}",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    TextButton(onClick = { viewModel.carregar() }, colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())) {
                                        Text("Tentar novamente")
                                    }
                                }
                            }
                            if (estado.professoresIndisponiveis) item {
                                Text(
                                    "Os nomes dos professores não puderam ser lidos nesta atualização.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            if (estado.equipamentosIndisponiveis) item {
                                Text(
                                    "Os dados dos equipamentos não puderam ser lidos nesta atualização.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            if (estado.atualizadoEm != null) item {
                                Text(
                                    "Atualizado às ${estado.atualizadoEm} · atualiza sozinho a cada 30 segundos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (lista.isEmpty()) item {
                                val vazioGeral = estado.itens.isEmpty()
                                Text(
                                    when {
                                        vazioGeral -> "Nenhum empréstimo registrado ainda."
                                        mostrarHistorico && resumo.devolvidos == 0 -> "Nenhuma devolução registrada ainda."
                                        else -> "Nenhum empréstimo encontrado com essa pesquisa ou filtro."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                                )
                            }
                            items(lista, key = { it.id }) { emp ->
                                CartaoEmprestimo(
                                    item = emp,
                                    cor = corSituacaoEmprestimo(emp, paleta),
                                    historico = mostrarHistorico,
                                    onAbrir = { detalheId = emp.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MensagemEmprestimos(titulo: String, texto: String, botao: String?, onClick: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
            Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            if (botao != null) Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(botao) }
        }
    }
}

@Composable
private fun IndicadoresEmprestimos(resumo: ResumoEmprestimos, onNovoEmprestimo: () -> Unit) {
    val alto = LocalAltoContraste.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Hero no padrão da tela Início dos professores
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(emprestaHeroBrush())) {
            if (!alto) Canvas(Modifier.matchParentSize()) {
                drawCircle(color = Color.White.copy(alpha = .07f), radius = size.minDimension * .8f, center = Offset(size.width, 0f))
                drawCircle(color = Color.White.copy(alpha = .04f), radius = size.minDimension * .45f, center = Offset(0f, size.height))
            }
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = EmprestaOnHero.copy(alpha = if (alto) .22f else .14f),
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .18f))
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = BrandYellow, modifier = Modifier.padding(10.dp).size(22.dp))
                    }
                    Surface(
                        color = EmprestaOnHero.copy(alpha = if (alto) .22f else .12f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .16f))
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(7.dp).background(BrandYellow, CircleShape))
                            Text(
                                "${resumo.ativos} ativos agora",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = EmprestaOnHero
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        resumo.ativos.toString(),
                        color = EmprestaOnHero,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        if (resumo.ativos == 1) "empréstimo ativo" else "empréstimos ativos",
                        color = EmprestaOnHero.copy(alpha = .90f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                Text(
                    "${resumo.professoresComEmprestimo} professor(es) com equipamento · ${resumo.equipamentosEmprestados} equipamento(s) emprestado(s)",
                    color = EmprestaOnHero.copy(alpha = if (alto) 1f else .86f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = onNovoEmprestimo,
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = BrandNavy)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar novo empréstimo", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
        EmprestaSectionHeader("Resumo geral")
        GestaoGradeIndicadores(
            listOf(
                Triple("Total de empréstimos", resumo.total, Icons.Default.History to TomGestao.AZUL),
                Triple("Empréstimos devolvidos", resumo.devolvidos, Icons.Default.CheckCircle to TomGestao.VERDE)
            )
        )
    }
}

@Composable
private fun CartaoNumero(numero: NumeroResumo, modifier: Modifier) {
    EmprestaCard(modifier.semantics(mergeDescendants = true) { contentDescription = "${numero.rotulo}: ${numero.valor}" }) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(numero.valor.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(numero.rotulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CartaoEmprestimo(item: EmprestimoGestao, cor: Color, historico: Boolean, onAbrir: () -> Unit) {
    val professor = item.professor ?: "Professor não identificado"
    val equipamento = item.equipamento ?: "Equipamento não identificado"
    val devolucao = item.devolucaoTexto ?: if (item.ativo) "Ainda não devolvido" else NAO_INFORMADO
    GestaoCartaoItem(
        cor,
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClickLabel = "Ver detalhes do empréstimo", role = Role.Button, onClick = onAbrir)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = cor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = cor, modifier = Modifier.size(22.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(professor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Empréstimo #${item.id}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                GestaoSelo(item.situacao, cor)
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(iconeDoEquipamento(item.tipo), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(19.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(equipamento, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Etiqueta ${item.etiqueta ?: NAO_INFORMADO} · ${item.tipo ?: "Tipo não informado"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Retirada: ${item.retiradaTexto ?: NAO_INFORMADO}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (historico || item.devolucaoTexto != null || item.ativo) {
                        Text("Devolução: $devolucao", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LinhaDetalhe(rotulo: String, valor: String) {
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun DetalheEmprestimoDialog(
    item: EmprestimoGestao,
    cor: Color,
    salvando: Boolean,
    onDevolver: () -> Unit,
    onFechar: () -> Unit
) {
    val paleta = rememberPaleta()
    EmprestaAnimatedDialog(onDismissRequest = onFechar) { fechar ->
        // Cabeçalho com identidade visual Empresta Aê (sem verticalScroll aninhado)
        Box(
            Modifier
                .fillMaxWidth()
                .background(emprestaHeroBrush())
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = BrandYellow.copy(alpha = 0.18f),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, BrandYellow.copy(alpha = 0.5f)),
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = null,
                            tint = BrandYellow,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    "Empréstimo nº ${item.id}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmprestaOnHero,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = if (item.ativo) BrandYellow else AvailableGreen,
                    shape = CircleShape
                ) {
                    Text(
                        item.situacao,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (item.ativo) BrandNavy else Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(if (item.ativo) BrandYellow else paleta.verde))

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Professor responsável
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(21.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Professor responsável", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.professor ?: NAO_INFORMADO, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Equipamento
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(4.dp).fillMaxHeight().background(cor))
                    Row(
                        Modifier.weight(1f).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(iconeDoEquipamento(item.tipo), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.equipamento ?: NAO_INFORMADO, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Etiqueta ${item.etiqueta ?: NAO_INFORMADO} · ${item.tipo ?: NAO_INFORMADO}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Datas
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinhaDetalhe("Data da retirada", item.retiradaTexto ?: NAO_INFORMADO)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                    LinhaDetalhe(
                        "Data da devolução",
                        item.devolucaoTexto ?: if (item.ativo) "Ainda não devolvido" else NAO_INFORMADO
                    )
                }
            }

            if (item.ativo) {
                Button(
                    onClick = onDevolver,
                    enabled = !salvando,
                    shape = EmprestaButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = BrandNavy),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) {
                    Text("Devolver pelo professor", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { fechar() },
                    shape = EmprestaButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Fechar", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = { fechar() },
                    shape = EmprestaButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                ) {
                    Text("Fechar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}