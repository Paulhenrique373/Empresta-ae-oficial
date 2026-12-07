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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emprestaa.data.CategoriaOcorrencia
import com.example.emprestaa.data.FiltroOcorrencia
import com.example.emprestaa.data.GestaoOcorrenciasViewModel
import com.example.emprestaa.data.OcorrenciaGestao
import com.example.emprestaa.data.ResumoOcorrencias
import com.example.emprestaa.data.SITUACOES_OCORRENCIA
import com.example.emprestaa.data.filtrarOcorrencias
import com.example.emprestaa.data.normalizarTexto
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
import com.example.emprestaa.ui.theme.PendingOrange
import com.example.emprestaa.ui.theme.TomGestao
import com.example.emprestaa.ui.theme.emprestaHeroBrush
import com.example.emprestaa.ui.theme.emprestaTopBarColors
import kotlinx.coroutines.delay

/** Atualização automática enquanto a tela está aberta (mesma regra das outras telas da Gestão: 30 segundos). */
private const val INTERVALO_OCORRENCIAS_MS = 30_000L

private const val SEM_INFORMACAO = "Não informado"

private fun corCategoria(categoria: CategoriaOcorrencia, paleta: Paleta): Color = when (categoria) {
    CategoriaOcorrencia.PENDENTE -> paleta.laranja
    CategoriaOcorrencia.EM_ANALISE -> paleta.azul
    CategoriaOcorrencia.RESOLVIDA -> paleta.verde
}

private data class IndicadorOcorrencia(val rotulo: String, val valor: Int)

/**
 * Ocorrências e defeitos registrados pelos professores, para a Gestão acompanhar e atualizar a situação.
 * O acesso é validado no servidor (usuario_e_gestao) e os dados continuam protegidos pela RLS.
 *
 * @param usuarioId id do usuário logado; separa o estado da tela entre contas diferentes no mesmo aparelho.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestaoOcorrencias(
    usuarioId: String,
    onIr: (String) -> Unit,
    viewModel: GestaoOcorrenciasViewModel = viewModel(key = "gestao-ocorrencias-$usuarioId")
) {
    val estado by viewModel.state.collectAsState()
    val contexto = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val avisosPersistentes = remember {
        AcessibilidadeStorage.carregar(contexto.getSharedPreferences("empresta-ae-local", 0)).avisosPersistentes
    }
    val snackbar = remember { SnackbarHostState() }

    // Carrega ao abrir/voltar ao app e repete a cada 30 s somente enquanto a tela está visível.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.carregar()
            while (true) {
                delay(INTERVALO_OCORRENCIAS_MS)
                viewModel.carregar(silencioso = true)
            }
        }
    }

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

    var pesquisa by rememberSaveable { mutableStateOf("") }
    var filtroNome by rememberSaveable { mutableStateOf(FiltroOcorrencia.TODAS.name) }
    var detalheId by rememberSaveable { mutableStateOf<Long?>(null) }
    var situacaoEscolhida by rememberSaveable { mutableStateOf<String?>(null) }
    val paleta = rememberPaleta()
    val filtro = FiltroOcorrencia.entries.firstOrNull { it.name == filtroNome } ?: FiltroOcorrencia.TODAS

    val detalhe = detalheId?.let { id -> estado.itens.firstOrNull { it.id == id } }
    if (detalhe != null) {
        DetalheOcorrenciaDialog(
            item = detalhe,
            cor = corCategoria(detalhe.categoria, paleta),
            salvando = estado.salvando,
            erro = estado.erroStatus,
            onEscolher = { nova -> situacaoEscolhida = nova },
            onFechar = {
                if (!estado.salvando) {
                    viewModel.limparErroStatus()
                    situacaoEscolhida = null
                    detalheId = null
                }
            }
        )
        val nova = situacaoEscolhida
        if (nova != null) {
            EmprestaAnimatedDialog(onDismissRequest = { situacaoEscolhida = null }) { fecharConfirmacao ->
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
                                Icon(Icons.Default.Warning, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(26.dp))
                            }
                        }
                        Text(
                            "Alterar situação?",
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
                        "A ocorrência nº ${detalhe.id} passará de “${detalhe.situacao}” para “$nova”.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { fecharConfirmacao() },
                            shape = EmprestaButtonShape,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Cancelar", fontWeight = FontWeight.SemiBold) }
                        Button(
                            onClick = {
                                situacaoEscolhida = null
                                viewModel.alterarSituacao(detalhe.id, nova)
                            },
                            shape = EmprestaButtonShape,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = BrandNavy),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text("Confirmar", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    val ocupado = estado.carregando || estado.atualizando
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { BarraGestao(selecionada = "ocorrencias", onIr = onIr) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ocorrências e defeitos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.carregar() }, enabled = !estado.salvando) {
                        if (ocupado) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp).semantics { contentDescription = "Atualizando as ocorrências" },
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Atualizar as ocorrências")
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
                    estado.acessoNegado -> MensagemOcorrencias(
                        titulo = "Acesso restrito à Gestão",
                        texto = "Esta conta não tem permissão de Gestão para consultar as ocorrências.",
                        botao = null,
                        onClick = {}
                    )
                    estado.carregando && resumo == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator()
                            Text("Carregando ocorrências…", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        }
                    }
                    estado.erro != null && resumo == null -> MensagemOcorrencias(
                        titulo = "Não foi possível carregar as ocorrências",
                        texto = estado.erro ?: "Tente novamente.",
                        botao = "Tentar novamente",
                        onClick = { viewModel.carregar() }
                    )
                    resumo != null -> {
                        val lista = remember(estado.itens, pesquisa, filtro) {
                            filtrarOcorrencias(estado.itens, pesquisa, filtro)
                        }
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Text(
                                    "Problemas registrados pelos professores nos equipamentos da escola. Toque em uma ocorrência para ver os detalhes e atualizar a situação.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            item { IndicadoresOcorrencias(resumo) }
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        "Pendentes = Registrado · Em análise = Em manutenção · Resolvidas = Consertado",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                            item {
                                EmprestaTextField(
                                    value = pesquisa,
                                    onValueChange = { pesquisa = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = "Buscar por equipamento, etiqueta, professor ou defeito",
                                    leadingIcon = Icons.Default.Search,
                                    singleLine = true
                                )
                            }
                            item {
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FiltroOcorrencia.entries.forEach { f ->
                                        val quantidade = when (f) {
                                            FiltroOcorrencia.TODAS -> resumo.total
                                            FiltroOcorrencia.PENDENTES -> resumo.pendentes
                                            FiltroOcorrencia.EM_ANALISE -> resumo.emAnalise
                                            FiltroOcorrencia.RESOLVIDAS -> resumo.resolvidas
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
                                Text(
                                    if (estado.itens.isEmpty()) "Nenhuma ocorrência registrada ainda."
                                    else "Nenhuma ocorrência encontrada com essa pesquisa ou filtro.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                                )
                            }
                            items(lista, key = { it.id }) { ocorrencia ->
                                CartaoOcorrencia(
                                    item = ocorrencia,
                                    cor = corCategoria(ocorrencia.categoria, paleta),
                                    onAbrir = {
                                        viewModel.limparErroStatus()
                                        detalheId = ocorrencia.id
                                    }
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
private fun MensagemOcorrencias(titulo: String, texto: String, botao: String?, onClick: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
            Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            if (botao != null) Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(botao) }
        }
    }
}

@Composable
private fun IndicadoresOcorrencias(resumo: ResumoOcorrencias) {
    val emAberto = resumo.pendentes + resumo.emAnalise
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
                        Icon(Icons.Default.Warning, contentDescription = null, tint = BrandYellow, modifier = Modifier.padding(10.dp).size(22.dp))
                    }
                    Surface(
                        color = EmprestaOnHero.copy(alpha = if (alto) .22f else .12f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .16f))
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .background(if (emAberto > 0) BrandYellow else Color(0xFF4ADE80), CircleShape)
                            )
                            Text(
                                if (emAberto == 0) "Tudo em dia" else "$emAberto em aberto",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = EmprestaOnHero
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        emAberto.toString(),
                        color = EmprestaOnHero,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        if (emAberto == 1) "precisa de atenção" else "precisam de atenção",
                        color = EmprestaOnHero.copy(alpha = .90f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                Text(
                    "${resumo.equipamentosComProblema} equipamento(s) com problema · ${resumo.resolvidas} resolvida(s)",
                    color = EmprestaOnHero.copy(alpha = if (alto) 1f else .86f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        EmprestaSectionHeader("Resumo geral")
        GestaoGradeIndicadores(
            listOf(
                Triple("Total de ocorrências", resumo.total, Icons.Default.History to TomGestao.AZUL),
                Triple("Pendentes", resumo.pendentes, Icons.Default.Warning to TomGestao.VERMELHO),
                Triple("Em análise", resumo.emAnalise, Icons.Default.Build to TomGestao.LARANJA),
                Triple("Resolvidas", resumo.resolvidas, Icons.Default.CheckCircle to TomGestao.VERDE)
            )
        )
    }
}

@Composable
private fun CartaoIndicador(numero: IndicadorOcorrencia, modifier: Modifier) {
    EmprestaCard(modifier.semantics(mergeDescendants = true) { contentDescription = "${numero.rotulo}: ${numero.valor}" }) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(numero.valor.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(numero.rotulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun CartaoOcorrencia(item: OcorrenciaGestao, cor: Color, onAbrir: () -> Unit) {
    val equipamento = item.equipamento ?: "Equipamento não identificado"
    val professor = item.professor ?: "Professor não identificado"
    val iconeCategoria = when (item.categoria) {
        CategoriaOcorrencia.PENDENTE -> Icons.Default.Warning
        CategoriaOcorrencia.EM_ANALISE -> Icons.Default.Build
        CategoriaOcorrencia.RESOLVIDA -> Icons.Default.CheckCircle
    }
    GestaoCartaoItem(
        cor,
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClickLabel = "Ver detalhes da ocorrência", role = Role.Button, onClick = onAbrir)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = cor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(iconeCategoria, contentDescription = null, tint = cor, modifier = Modifier.size(21.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Ocorrência nº ${item.id}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.tipoDefeito ?: "Tipo de defeito não informado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                GestaoSelo(item.situacao, cor)
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(iconeDoEquipamento(item.tipoEquipamento), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(19.dp))
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(equipamento, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Etiqueta ${item.etiqueta ?: SEM_INFORMACAO} · ${item.tipoEquipamento ?: "Tipo não informado"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    Text(
                        item.descricao ?: "Sem descrição informada.",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Professor: $professor", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Registrada em: ${item.dataTexto ?: SEM_INFORMACAO}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun LinhaDetalheOcorrencia(rotulo: String, valor: String) {
    Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun DetalheOcorrenciaDialog(
    item: OcorrenciaGestao,
    cor: Color,
    salvando: Boolean,
    erro: String?,
    onEscolher: (String) -> Unit,
    onFechar: () -> Unit
) {
    val iconeCategoria = when (item.categoria) {
        CategoriaOcorrencia.PENDENTE -> Icons.Default.Warning
        CategoriaOcorrencia.EM_ANALISE -> Icons.Default.Build
        CategoriaOcorrencia.RESOLVIDA -> Icons.Default.CheckCircle
    }
    EmprestaAnimatedDialog(onDismissRequest = onFechar, dismissivel = !salvando) { fechar ->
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
                        Icon(iconeCategoria, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(28.dp))
                    }
                }
                Text(
                    "Ocorrência nº ${item.id}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmprestaOnHero,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = when (item.categoria) {
                        CategoriaOcorrencia.RESOLVIDA -> AvailableGreen
                        CategoriaOcorrencia.EM_ANALISE -> BrandYellow
                        CategoriaOcorrencia.PENDENTE -> PendingOrange
                    },
                    shape = CircleShape
                ) {
                    Text(
                        item.situacao,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (item.categoria == CategoriaOcorrencia.EM_ANALISE) BrandNavy else Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(cor))

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                                Icon(iconeDoEquipamento(item.tipoEquipamento), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.equipamento ?: SEM_INFORMACAO, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Etiqueta ${item.etiqueta ?: SEM_INFORMACAO} · ${item.tipoEquipamento ?: SEM_INFORMACAO}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Professor responsável
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(11.dp), modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Professor responsável", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.professor ?: SEM_INFORMACAO, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Detalhes do defeito
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinhaDetalheOcorrencia("Tipo do defeito", item.tipoDefeito ?: SEM_INFORMACAO)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    LinhaDetalheOcorrencia("Descrição", item.descricao ?: SEM_INFORMACAO)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    LinhaDetalheOcorrencia("Data do registro", item.dataTexto ?: SEM_INFORMACAO)
                }
            }

            Text(
                "Alterar situação da ocorrência",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp).semantics { heading() }
            )
            SITUACOES_OCORRENCIA
                .filter { normalizarTexto(it) != normalizarTexto(item.situacao) }
                .forEach { situacao ->
                    OutlinedButton(
                        onClick = { onEscolher(situacao) },
                        enabled = !salvando,
                        shape = EmprestaButtonShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Marcar como $situacao", fontWeight = FontWeight.SemiBold) }
                }
            if (salvando) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text("Salvando…", style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (erro != null) {
                Text(
                    erro,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            Text(
                "Esta tela altera somente a situação da ocorrência.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = { fechar() },
                enabled = !salvando,
                shape = EmprestaButtonShape,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) {
                Text("Fechar", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}