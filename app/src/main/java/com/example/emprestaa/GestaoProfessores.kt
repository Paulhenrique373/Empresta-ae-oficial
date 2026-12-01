package com.example.emprestaa

import androidx.compose.material.icons.filled.Groups
import com.example.emprestaa.ui.theme.GestaoHero
import com.example.emprestaa.ui.theme.GestaoCartaoItem
import com.example.emprestaa.ui.theme.GestaoSelo
import com.example.emprestaa.ui.theme.EmprestaFilter
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emprestaa.data.GestaoProfessoresViewModel
import com.example.emprestaa.data.ProfessorItem
import com.example.emprestaa.data.normalizarTexto
import com.example.emprestaa.ui.theme.EmprestaCard
import com.example.emprestaa.ui.theme.EmprestaStatusBadge
import com.example.emprestaa.ui.theme.emprestaTopBarColors
import kotlinx.coroutines.delay

private val FILTROS_USUARIOS = listOf("Todos", "Professores", "Ativos", "Inativos")
private const val INTERVALO_AUTOMATICO_MS = 30_000L

private fun passaNoFiltro(item: ProfessorItem, filtro: String): Boolean = when (filtro) {
    "Professores" -> item.ehProfessor
    "Ativos" -> item.ativo
    "Inativos" -> !item.ativo
    else -> true
}

/**
 * Gestão de professores e usuários: lista com busca e filtros, edição do nome e ativar/desativar conta.
 * Não cria contas nem troca senhas (isso é feito no Supabase Authentication).
 *
 * @param usuarioId id da conta da Gestão logada; ela não pode desativar a si mesma.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestaoProfessores(
    usuarioId: String,
    onIr: (String) -> Unit,
    viewModel: GestaoProfessoresViewModel = viewModel(key = "gestao-professores-$usuarioId")
) {
    val estado by viewModel.state.collectAsState()
    val contexto = LocalContext.current
    val avisosPersistentes = remember {
        AcessibilidadeStorage.carregar(contexto.getSharedPreferences("empresta-ae-local", 0)).avisosPersistentes
    }
    val snackbar = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Carrega ao abrir/voltar ao app e repete a cada 30 s enquanto a tela está visível.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.carregar()
            while (true) {
                delay(INTERVALO_AUTOMATICO_MS)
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
    var filtro by rememberSaveable { mutableStateOf("Todos") }
    var editandoId by rememberSaveable { mutableStateOf<String?>(null) }
    var desativarId by rememberSaveable { mutableStateOf<String?>(null) }
    var criando by rememberSaveable { mutableStateOf(false) }
    val paleta = rememberPaleta()

    val editando = editandoId?.let { id -> estado.itens.firstOrNull { it.id == id } }
    if (editando != null) {
        EditarNomeDialog(
            item = editando,
            salvando = estado.salvando,
            erro = estado.erroSalvar,
            onSalvar = { nome -> viewModel.renomear(editando, nome) { editandoId = null } },
            onCancelar = { editandoId = null; viewModel.limparErroSalvar() }
        )
    }

    if (criando) {
        NovoProfessorDialog(
            salvando = estado.salvando,
            erro = estado.erroSalvar,
            onCriar = { nome, email, senha, perfil ->
                viewModel.criar(nome, email, senha, perfil) { criando = false }
            },
            onCancelar = { criando = false; viewModel.limparErroSalvar() }
        )
    }

    val desativando = desativarId?.let { id -> estado.itens.firstOrNull { it.id == id } }
    if (desativando != null) {
        AlertDialog(
            onDismissRequest = { desativarId = null },
            title = { Text("Desativar conta?") },
            text = {
                val aviso = if (desativando.emprestimosAtivos > 0)
                    "\n\n${desativando.nome} ainda tem ${desativando.emprestimosAtivos} equipamento(s) emprestado(s). A devolução precisa ser feita normalmente."
                else ""
                Text("${desativando.nome} não conseguirá mais entrar no aplicativo. Você pode ativar a conta de novo quando quiser.$aviso")
            },
            confirmButton = {
                TextButton(onClick = { viewModel.alterarAtivo(desativando, false, usuarioId); desativarId = null }) {
                    Text("Desativar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { desativarId = null }, colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())) { Text("Cancelar") }
            }
        )
    }

    val ocupado = estado.carregando || estado.atualizando
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { BarraGestao(selecionada = "professores", onIr = onIr) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.limparErroSalvar(); criando = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Novo professor") }
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Professores e usuários",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onIr("painel") }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar ao painel")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.carregar() }) {
                        if (ocupado) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp).semantics { contentDescription = "Atualizando a lista" },
                                strokeWidth = 2.dp,
                                color = LocalContentColor.current
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Atualizar a lista")
                        }
                    }
                },
                colors = emprestaTopBarColors()
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.widthIn(max = 760.dp).fillMaxHeight().align(Alignment.TopCenter)) {
                val itens = estado.itens
                when {
                    estado.carregando && itens.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator()
                            Text("Carregando usuários…", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        }
                    }
                    estado.erro != null && itens.isEmpty() -> MensagemProfessores(
                        titulo = "Não foi possível carregar os usuários",
                        texto = estado.erro ?: "Tente novamente.",
                        botao = "Tentar novamente",
                        onClick = { viewModel.carregar() }
                    )
                    itens.isEmpty() -> MensagemProfessores(
                        titulo = "Nenhum usuário encontrado",
                        texto = "Os usuários são criados no Supabase (Authentication) e aparecem aqui depois do cadastro escolar.",
                        botao = null,
                        onClick = {}
                    )
                    else -> {
                        val consulta = pesquisa.trim()
                        val lista = itens.filter { u ->
                            passaNoFiltro(u, filtro) &&
                                    (consulta.isEmpty() ||
                                            normalizarTexto("${u.nome} ${u.perfis.joinToString(" ")}").contains(normalizarTexto(consulta)))
                        }
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                GestaoHero(
                                    titulo = "Professores e usuários",
                                    valor = itens.size.toString(),
                                    legenda = if (itens.size == 1) "usuário cadastrado" else "usuários cadastrados",
                                    icone = Icons.Default.Groups,
                                    detalhe = "${itens.count { it.ativo }} ativos · ${itens.count { !it.ativo }} inativos · ${itens.sumOf { it.emprestimosAtivos }} equipamento(s) emprestado(s)"
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = pesquisa,
                                    onValueChange = { pesquisa = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Buscar por nome ou perfil") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None)
                                )
                            }
                            item {
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FILTROS_USUARIOS.forEach { f ->
                                        val total = itens.count { passaNoFiltro(it, f) }
                                        EmprestaFilter(selected = filtro == f, onClick = { filtro = f }, text = "$f ($total)")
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
                                    TextButton(onClick = { viewModel.carregar() }, colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())) { Text("Tentar novamente") }
                                }
                            }
                            if (lista.isEmpty()) item {
                                Text("Nenhum usuário encontrado com esse filtro.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            items(lista, key = { it.id }) { u ->
                                CartaoProfessor(
                                    item = u,
                                    ehVoce = u.id == usuarioId,
                                    corStatus = if (u.ativo) paleta.verde else paleta.cinza,
                                    ocupado = estado.salvando,
                                    onEditar = { viewModel.limparErroSalvar(); editandoId = u.id },
                                    onAtivar = { viewModel.alterarAtivo(u, true, usuarioId) },
                                    onDesativar = { desativarId = u.id }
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
private fun MensagemProfessores(titulo: String, texto: String, botao: String?, onClick: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
            Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            if (botao != null) Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(botao) }
        }
    }
}

@Composable
private fun CartaoProfessor(
    item: ProfessorItem,
    ehVoce: Boolean,
    corStatus: Color,
    ocupado: Boolean,
    onEditar: () -> Unit,
    onAtivar: () -> Unit,
    onDesativar: () -> Unit
) {
    GestaoCartaoItem(corStatus, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        item.nome + if (ehVoce) " (você)" else "",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (item.perfis.isEmpty()) "Sem perfil cadastrado" else item.perfis.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GestaoSelo(if (item.ativo) "Ativo" else "Inativo", corStatus)
            }
            Text(
                when (item.emprestimosAtivos) {
                    0 -> "Nenhum equipamento emprestado"
                    1 -> "1 equipamento emprestado"
                    else -> "${item.emprestimosAtivos} equipamentos emprestados"
                },
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = onEditar,
                    enabled = !ocupado,
                    colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto()),
                    modifier = Modifier.semantics { contentDescription = "Editar o nome de ${item.nome}" }
                ) { Text("Editar nome") }
                if (item.ativo) {
                    if (!ehVoce) {
                        TextButton(
                            onClick = onDesativar,
                            enabled = !ocupado,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.semantics { contentDescription = "Desativar a conta de ${item.nome}" }
                        ) { Text("Desativar") }
                    }
                } else {
                    TextButton(
                        onClick = onAtivar,
                        enabled = !ocupado,
                        colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto()),
                        modifier = Modifier.semantics { contentDescription = "Ativar a conta de ${item.nome}" }
                    ) { Text("Ativar") }
                }
            }
        }
    }
}

@Composable
private fun EditarNomeDialog(
    item: ProfessorItem,
    salvando: Boolean,
    erro: String?,
    onSalvar: (String) -> Unit,
    onCancelar: () -> Unit
) {
    var nome by rememberSaveable(item.id) { mutableStateOf(item.nome) }
    AlertDialog(
        onDismissRequest = { if (!salvando) onCancelar() },
        title = { Text("Editar nome") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome completo") },
                    singleLine = true,
                    enabled = !salvando,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
                if (erro != null) {
                    Text(
                        erro,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSalvar(nome) },
                enabled = nome.isNotBlank() && !salvando,
                colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())
            ) {
                if (salvando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !salvando, colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())) { Text("Cancelar") }
        }
    )
}