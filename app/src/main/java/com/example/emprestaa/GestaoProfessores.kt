package com.example.emprestaa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emprestaa.data.GestaoProfessoresViewModel
import com.example.emprestaa.data.ProfessorItem
import com.example.emprestaa.data.normalizarTexto
import com.example.emprestaa.ui.theme.BrandNavy
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.EmprestaAnimatedDialog
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaFilter
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.GestaoCartaoItem
import com.example.emprestaa.ui.theme.GestaoSelo
import com.example.emprestaa.ui.theme.LocalAltoContraste
import com.example.emprestaa.ui.theme.emprestaHeroBrush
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
        EmprestaAnimatedDialog(onDismissRequest = { desativarId = null }) { fechar ->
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
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PersonOff, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(26.dp))
                        }
                    }
                    Text(
                        "Desativar conta?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmprestaOnHero,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(3.dp).background(MaterialTheme.colorScheme.error))
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                val aviso = if (desativando.emprestimosAtivos > 0)
                    "\n\n${desativando.nome} ainda tem ${desativando.emprestimosAtivos} equipamento(s) emprestado(s). A devolução precisa ser feita normalmente."
                else ""
                Text(
                    "${desativando.nome} não conseguirá mais entrar no aplicativo. Você pode ativar a conta de novo quando quiser.$aviso",
                    style = MaterialTheme.typography.bodyMedium,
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
                        onClick = { viewModel.alterarAtivo(desativando, false, usuarioId); desativarId = null },
                        shape = EmprestaButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Desativar", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    val ocupado = estado.carregando || estado.atualizando
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { BarraGestao(selecionada = "professores", onIr = onIr) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.limparErroSalvar(); criando = true },
                containerColor = BrandYellow,
                contentColor = BrandNavy,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Novo professor", fontWeight = FontWeight.Bold) }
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
                                val alto = LocalAltoContraste.current
                                val ativosCount = itens.count { it.ativo }
                                val inativosCount = itens.count { !it.ativo }
                                val emprestadosCount = itens.sumOf { it.emprestimosAtivos }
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
                                                Icon(Icons.Default.Groups, contentDescription = null, tint = BrandYellow, modifier = Modifier.padding(10.dp).size(22.dp))
                                            }
                                            Surface(
                                                color = EmprestaOnHero.copy(alpha = if (alto) .22f else .12f),
                                                shape = CircleShape,
                                                border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .16f))
                                            ) {
                                                Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Box(Modifier.size(7.dp).background(Color(0xFF4ADE80), CircleShape))
                                                    Text(
                                                        "$ativosCount ativos",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = EmprestaOnHero
                                                    )
                                                }
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text(
                                                itens.size.toString(),
                                                color = EmprestaOnHero,
                                                style = MaterialTheme.typography.displayMedium,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                if (itens.size == 1) "usuário cadastrado" else "usuários cadastrados",
                                                color = EmprestaOnHero.copy(alpha = .90f),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(bottom = 10.dp)
                                            )
                                        }
                                        Text(
                                            "$ativosCount ativos · $inativosCount inativos · $emprestadosCount equipamento(s) emprestado(s)",
                                            color = EmprestaOnHero.copy(alpha = if (alto) 1f else .86f),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                            item {
                                OutlinedTextField(
                                    value = pesquisa,
                                    onValueChange = { pesquisa = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = EmprestaButtonShape,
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
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = corStatus.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = corStatus, modifier = Modifier.size(22.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        item.nome + if (ehVoce) " (você)" else "",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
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
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onEditar,
                    enabled = !ocupado,
                    shape = EmprestaButtonShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 42.dp).semantics {
                        contentDescription = "Editar o nome de ${item.nome}"
                    }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Editar nome", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
                if (item.ativo) {
                    if (!ehVoce) {
                        OutlinedButton(
                            onClick = onDesativar,
                            enabled = !ocupado,
                            shape = EmprestaButtonShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).heightIn(min = 42.dp).semantics {
                                contentDescription = "Desativar a conta de ${item.nome}"
                            }
                        ) {
                            Icon(Icons.Default.PersonOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Desativar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onAtivar,
                        enabled = !ocupado,
                        shape = EmprestaButtonShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 42.dp).semantics {
                            contentDescription = "Ativar a conta de ${item.nome}"
                        }
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ativar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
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
    EmprestaAnimatedDialog(onDismissRequest = { if (!salvando) onCancelar() }, dismissivel = !salvando) { fechar ->
        Box(
            Modifier
                .fillMaxWidth()
                .background(emprestaHeroBrush())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = BrandYellow.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BrandYellow.copy(alpha = 0.45f)),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(23.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Editar nome", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmprestaOnHero)
                    Text("Atualize o nome exibido no aplicativo.", style = MaterialTheme.typography.bodySmall, color = EmprestaOnHero.copy(alpha = 0.82f))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(BrandYellow))
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                modifier = Modifier.fillMaxWidth(),
                shape = EmprestaButtonShape,
                label = { Text("Nome completo") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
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
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { fechar() },
                    enabled = !salvando,
                    shape = EmprestaButtonShape,
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                ) { Text("Cancelar", fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = { onSalvar(nome) },
                    enabled = nome.isNotBlank() && !salvando,
                    shape = EmprestaButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = BrandNavy),
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                ) {
                    if (salvando) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BrandNavy)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("Salvar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}