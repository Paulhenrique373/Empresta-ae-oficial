package com.example.emprestaa

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.selection.toggleable
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.Dp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import com.example.emprestaa.ui.theme.EmprestaAêTheme
import com.example.emprestaa.ui.theme.BrandNavy
import com.example.emprestaa.ui.theme.BrandWhite
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.DarkBackground
import com.example.emprestaa.ui.theme.DarkSurface
import com.example.emprestaa.ui.theme.EmprestaAnimatedDialog
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaCard
import com.example.emprestaa.ui.theme.EmprestaCardShape
import com.example.emprestaa.ui.theme.EmprestaDialogHeader
import com.example.emprestaa.ui.theme.EmprestaEntrada
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.EmprestaSectionHeader
import com.example.emprestaa.ui.theme.EmprestaStatusPill
import com.example.emprestaa.ui.theme.EmprestaSystemBars
import com.example.emprestaa.ui.theme.EmprestaTopBarTitle
import com.example.emprestaa.ui.theme.LocalAltoContraste
import com.example.emprestaa.ui.theme.emprestaEhEscuro
import com.example.emprestaa.ui.theme.emprestaHeroBrush
import com.example.emprestaa.ui.theme.emprestaTopBarColors
import com.example.emprestaa.ui.theme.EmprestaFilter
import com.example.emprestaa.ui.theme.AvailableGreen
import com.example.emprestaa.ui.theme.PendingOrange
import com.example.emprestaa.data.AuthViewModel
import com.example.emprestaa.data.PerfilAcesso
import com.example.emprestaa.data.AuthState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emprestaa.data.EquipmentViewModel
import com.example.emprestaa.data.DefectViewModel
import com.example.emprestaa.data.DefeitoInsert
import com.example.emprestaa.data.LoanViewModel
import com.example.emprestaa.data.SupabaseProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Serializable
data class Equipamento(val id: String, val codigo: String, val nome: String, val tipo: String, val status: String = "Disponível")
@Serializable
data class Emprestimo(val id: String, val professor: String, val sala: String, val codigos: List<String>, val inicio: String, val devolucao: String? = null, val devolvidoPor: String? = null, val devolvidos: List<String> = emptyList())
@Serializable
data class Problema(val id: String, val codigo: String, val descricao: String, val data: String)
@Serializable
data class BancoLocal(val equipamentos: List<Equipamento>, val emprestimos: List<Emprestimo>, val problemas: List<Problema>)

// Empréstimo "com você agora": aberto e cujo equipamento não foi mandado para Manutenção (defeito informado).
private fun emprestimoAtivoVisivel(em: Emprestimo, equipamentos: List<Equipamento>): Boolean =
    em.devolucao == null && em.codigos.none { c -> equipamentos.any { it.codigo == c && it.status == "Manutenção" } }

private fun formatarData(iso: String): String = runCatching {
    java.time.OffsetDateTime.parse(iso).atZoneSameInstant(java.time.ZoneId.systemDefault())
        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
}.getOrElse { iso.replace('T', ' ').take(16) }

private fun agora(): String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date())

private class PaletaProfessor(val verde: Color, val azul: Color, val laranja: Color, val cinza: Color)

@Composable
private fun rememberPaletaProfessor(): PaletaProfessor {
    val escuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return remember(escuro) {
        if (escuro) PaletaProfessor(
            verde = Color(0xFF4CC38A), azul = Color(0xFF7FB2F0), laranja = Color(0xFFFFC247), cinza = Color(0xFFB7C7D8)
        ) else PaletaProfessor(
            verde = Color(0xFF1F6B47), azul = Color(0xFF285F9F), laranja = Color(0xFF8A5C00), cinza = Color(0xFF52667D)
        )
    }
}

internal fun iconeDoEquipamento(tipo: String?): ImageVector {
    val t = tipo.orEmpty()
    return when {
        t.contains("tablet", ignoreCase = true) -> Icons.Default.TabletAndroid
        t.contains("notebook", ignoreCase = true) -> Icons.Default.Laptop
        else -> Icons.Default.Devices
    }
}

/** Deixa os ícones da barra de status/navegação legíveis: escuros em fundo claro, claros em fundo escuro. */
@Composable
private fun IconesBarraSistema(forcarClaros: Boolean = false) {
    val view = LocalView.current
    val fundoEscuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val claros = forcarClaros || fundoEscuro
    SideEffect {
        val janela = (view.context as? android.app.Activity)?.window
        if (janela != null) {
            val controle = WindowCompat.getInsetsController(janela, view)
            controle.isAppearanceLightStatusBars = !claros
            controle.isAppearanceLightNavigationBars = !claros
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SupabaseProvider.init(applicationContext)

        var logoSplashConcluida by mutableStateOf(savedInstanceState != null)
        if (savedInstanceState == null) {
            val inicioSplash = SystemClock.uptimeMillis()
            splashScreen.setKeepOnScreenCondition {
                SystemClock.uptimeMillis() - inicioSplash < 450L
            }
            splashScreen.setOnExitAnimationListener { splashViewProvider ->
                splashViewProvider.iconView
                    .animate()
                    .alpha(0f)
                    .scaleX(0.92f)
                    .scaleY(0.92f)
                    .setDuration(240L)
                    .withEndAction {
                        splashViewProvider.remove()
                        logoSplashConcluida = true
                    }
                    .start()
            }
        }

        setContent {
            // Garantia extra caso algum aparelho não dispare o listener da splash nativa.
            LaunchedEffect(logoSplashConcluida) {
                if (!logoSplashConcluida) {
                    delay(1800L)
                    logoSplashConcluida = true
                }
            }
            EmprestaAppRoot(logoSplashConcluida = logoSplashConcluida)
        }
    }
}

@Composable
private fun EmprestaAppRoot(
    logoSplashConcluida: Boolean = true,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("empresta-ae-local", 0) }
    // Tema principal: claro. Quem tinha "Padrão" (acompanhar o celular) salvo passa a usar o claro.
    var modo by remember { mutableStateOf(if (prefs.getString("modo_visual", "Claro") == "Escuro") "Escuro" else "Claro") }
    var acessibilidade by remember { mutableStateOf(AcessibilidadeStorage.carregar(prefs)) }
    var nomeProfessor by remember { mutableStateOf(prefs.getString("nome_professor", "") ?: "") }
    var demonstracaoAtiva by remember { mutableStateOf(prefs.getString("supabase_user_id", null) != null) }
    // Quem tem o perfil Gestão (mesmo com outros perfis) abre o painel da Gestão. O painel confirma isso no servidor.
    var areaGestao by remember { mutableStateOf(prefs.getBoolean("perfil_gestao", false)) }
    val dark = modo == "Escuro"
    // Se o Supabase perder a sessão (ex.: token recusado), volta ao login em vez de mostrar dados vazios.
    val sessaoPerdida by authViewModel.sessaoPerdida.collectAsState()
    LaunchedEffect(sessaoPerdida, demonstracaoAtiva) {
        if (sessaoPerdida && demonstracaoAtiva) {
            prefs.edit().remove("supabase_user_id").remove("nome_professor").apply()
            nomeProfessor = ""
            demonstracaoAtiva = false
        }
    }
    // Tamanho do texto global: multiplica o tamanho de fonte do sistema (afeta todos os sp do app).
    val densidadeSistema = LocalDensity.current
    val escalaFonte = (densidadeSistema.fontScale * acessibilidade.tamanhoTexto.fator).coerceAtMost(maxOf(densidadeSistema.fontScale, 2.0f))
    val densidadeApp = remember(densidadeSistema.density, escalaFonte) { Density(densidadeSistema.density, escalaFonte) }
    val sairDaConta: () -> Unit = {
        authViewModel.logout()
        prefs.edit()
            .remove("supabase_user_id")
            .remove("nome_professor")
            .remove("perfil_gestao")
            .apply()
        nomeProfessor = ""
        areaGestao = false
        demonstracaoAtiva = false
    }
    var splashIntroConcluida by rememberSaveable { mutableStateOf(false) }
    EmprestaAêTheme(darkTheme = dark, altoContraste = acessibilidade.altoContraste) {
        CompositionLocalProvider(
            LocalDensity provides densidadeApp,
            LocalAltoContraste provides acessibilidade.altoContraste,
            LocalMinimumInteractiveComponentSize provides (if (acessibilidade.toqueAmpliado) 56.dp else 48.dp)
        ) {
            Crossfade(
                targetState = splashIntroConcluida,
                animationSpec = tween(320),
                label = "splash_transicao"
            ) { concluida ->
                if (!concluida) {
                    SplashIntroScreen(
                        logoSplashConcluida = logoSplashConcluida,
                        onFinished = { splashIntroConcluida = true }
                    )
                } else if (demonstracaoAtiva && areaGestao) {
                    IconesBarraSistema()
                    GestaoApp(
                        nome = nomeProfessor,
                        usuarioId = prefs.getString("supabase_user_id", "") ?: "",
                        onSair = sairDaConta,
                        modoVisual = modo,
                        onModoVisual = { modo = it; prefs.edit().putString("modo_visual", it).apply() }
                    )
                } else if (demonstracaoAtiva) {
                    EmprestaApp(
                        modoVisual = modo,
                        nomeProfessor = nomeProfessor,
                        onModoVisual = { modo = it; prefs.edit().putString("modo_visual", it).apply() },
                        acessibilidade = acessibilidade,
                        onAcessibilidade = { novo -> acessibilidade = novo; AcessibilidadeStorage.salvar(prefs, novo) },
                        onSair = sairDaConta
                    )
                } else {
                    TelaLogin(authViewModel, onContinuarDemonstracao = { user ->
                        val ehGestao = PerfilAcesso.GESTAO in user.perfis
                        prefs.edit()
                            .putString("supabase_user_id", user.id)
                            .putString("nome_professor", user.nome)
                            .putBoolean("perfil_gestao", ehGestao)
                            .apply()
                        nomeProfessor = user.nome; areaGestao = ehGestao; demonstracaoAtiva = true
                    })
                }
            }
        }
    }
}

@Composable
private fun TelaLogin(authViewModel: AuthViewModel, onContinuarDemonstracao: (com.example.emprestaa.data.SessaoUsuario) -> Unit) {
    var usuario by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erroUsuario by remember { mutableStateOf(false) }
    var erroSenha by remember { mutableStateOf(false) }
    var mostrarSenha by remember { mutableStateOf(false) }
    var mensagemLogin by remember { mutableStateOf<String?>(null) }
    var mostrarRecuperacao by remember { mutableStateOf(false) }
    var mostrarAvisoDemo by remember { mutableStateOf(false) }
    var documentoLegalAberto by remember { mutableStateOf<DocumentoLegal?>(null) }
    val senhaFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val contexto = LocalContext.current
    val authState by authViewModel.state.collectAsState()
    var recuperacaoEnviada by remember { mutableStateOf(false) }
    // Um só caminho para o botão "Entrar" e para o "OK" do teclado.
    fun tentarEntrar() {
        erroUsuario = usuario.isBlank(); erroSenha = senha.isBlank(); mensagemLogin = null
        if (erroUsuario || erroSenha) return
        if (!usuario.contains("@")) { mensagemLogin = "Digite o e-mail completo, com @ e domínio."; return }
        focusManager.clearFocus()
        authViewModel.login(usuario, senha)
    }
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.SignedIn -> onContinuarDemonstracao(state.user)
            is AuthState.Error -> {
                if (mostrarRecuperacao && state.message.startsWith("Se o e-mail")) recuperacaoEnviada = true
                else mensagemLogin = state.message
            }
            else -> Unit
        }
    }

    // O fundo do login segue o tema do app; os ícones da barra de status permanecem claros sobre o topo azul.
    val alto = LocalAltoContraste.current
    val escuro = emprestaEhEscuro()
    EmprestaSystemBars(iconesClarosNaStatusBar = true, iconesClarosNaNavegacao = escuro)

    val cardContainer = if (!alto && !escuro) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surface
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (alto) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
        unfocusedContainerColor = if (alto) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cabeçalho Hero institucional em azul-marinho com transição curva para o cartão de acesso.
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    .background(emprestaHeroBrush())
            ) {
                if (!alto) Canvas(Modifier.matchParentSize()) {
                    drawCircle(color = Color.White.copy(alpha = .06f), radius = size.minDimension * .62f, center = Offset(size.width * .92f, size.height * .12f))
                    drawCircle(color = Color.White.copy(alpha = .04f), radius = size.minDimension * .42f, center = Offset(size.width * .08f, size.height * .90f))
                }
                Column(
                    Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .statusBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 52.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(78.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = EmprestaOnHero.copy(alpha = if (alto) .20f else .14f),
                        border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .24f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Devices, contentDescription = "Símbolo Emprestaê Jovem", tint = EmprestaOnHero, modifier = Modifier.size(40.dp))
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Emprestaê Jovem", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = EmprestaOnHero, letterSpacing = (-0.5).sp)
                        Box(Modifier.size(width = 42.dp, height = 4.dp).background(MaterialTheme.colorScheme.secondary, CircleShape))
                        Text("Controle de equipamentos escolares", style = MaterialTheme.typography.bodyMedium, color = EmprestaOnHero.copy(alpha = if (alto) 1f else .86f), textAlign = TextAlign.Center)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        listOf(Icons.Default.QrCode2 to "QR Code", Icons.Default.Laptop to "Equipamentos", Icons.Default.CheckCircle to "Devolução").forEach { (icone, rotulo) ->
                            Surface(shape = CircleShape, color = EmprestaOnHero.copy(alpha = if (alto) .18f else .11f), border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .16f))) {
                                Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                    Text(rotulo, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = EmprestaOnHero)
                                }
                            }
                        }
                    }
                }
            }

            // Cartão elevado sobreposto ao cabeçalho hero.
            Column(
                Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = cardContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = if (alto) 0.dp else 10.dp
                ) {
                    Column(Modifier.padding(22.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(10.dp).size(22.dp))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Acesse sua conta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                                Text("Informe os dados fornecidos pela sua escola.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .7f))
                        OutlinedTextField(
                            value = usuario, onValueChange = { usuario = it; erroUsuario = false; mensagemLogin = null },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), label = { Text("E-mail") }, placeholder = { Text("nome@escola.com") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }, singleLine = true,
                            colors = fieldColors,
                            isError = erroUsuario, supportingText = { if (erroUsuario) Text("Informe seu e-mail.") },
                            keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Email, imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { senhaFocus.requestFocus() })
                        )
                        OutlinedTextField(
                            value = senha, onValueChange = { senha = it; erroSenha = false; mensagemLogin = null },
                            modifier = Modifier.fillMaxWidth().focusRequester(senhaFocus), shape = RoundedCornerShape(15.dp), label = { Text("Senha") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }, singleLine = true,
                            colors = fieldColors,
                            visualTransformation = if (mostrarSenha) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = { IconButton(onClick = { mostrarSenha = !mostrarSenha }, modifier = Modifier.size(48.dp)) { Icon(if (mostrarSenha) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = if (mostrarSenha) "Ocultar senha" else "Mostrar senha") } },
                            isError = erroSenha, supportingText = { if (erroSenha) Text("Informe sua senha.") },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = androidx.compose.ui.text.input.KeyboardType.Password),
                            keyboardActions = KeyboardActions(onDone = { tentarEntrar() })
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { mostrarRecuperacao = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                                Text("Esqueci minha senha", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        mensagemLogin?.let { mensagem ->
                            Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(14.dp)) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                    Text(mensagem, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        Button(
                            onClick = { tentarEntrar() },
                            enabled = authState !is AuthState.Loading,
                            shape = RoundedCornerShape(15.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                        ) {
                            if (authState is AuthState.Loading) {
                                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                            } else {
                                Text("Entrar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (alto) 1f else .55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            "Ainda não tem acesso? Solicite suas credenciais à administração da escola.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                LinksDocumentosLegais(onAbrir = { documentoLegalAberto = it })
                Text(
                    "Emprestaê Jovem · Controle de equipamentos escolares · Versão ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
    documentoLegalAberto?.let { doc -> DialogoDocumentoLegal(documento = doc, onFechar = { documentoLegalAberto = null }) }
    if (mostrarRecuperacao) AlertDialog(onDismissRequest = { mostrarRecuperacao = false }, title = { Text("Recuperar acesso") }, text = { Text("A recuperação de senha ainda não está configurada. Entre em contato com a administração da sua escola para receber ajuda.") }, confirmButton = { TextButton(onClick = { mostrarRecuperacao = false }) { Text("Entendi") } })
}

/** Resultado da atualização manual, mostrado só na tela de Configurações. */
private data class ResultadoAtualizacao(val sucesso: Boolean, val texto: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EmprestaApp(modoVisual: String, nomeProfessor: String, onModoVisual: (String) -> Unit, onSair: () -> Unit, acessibilidade: PreferenciasAcessibilidade, onAcessibilidade: (PreferenciasAcessibilidade) -> Unit, equipmentViewModel: EquipmentViewModel = viewModel()) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("empresta-ae-local", 0) }
    var banco by remember { mutableStateOf(BancoLocal(emptyList(), emptyList(), emptyList())) }
    val equipamentosState by equipmentViewModel.state.collectAsState()
    val userId = prefs.getString("supabase_user_id", null).orEmpty()
    val defectViewModel: DefectViewModel = viewModel(key = "defeitos-$userId")
    val defectState by defectViewModel.state.collectAsState()
    val loanViewModel: LoanViewModel = viewModel(key = "emprestimos-$userId")
    val loanState by loanViewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    // Atualiza sozinho enquanto o app está aberto: quando outro professor pega ou devolve um equipamento, a tela acompanha.
    LaunchedEffect(userId) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var primeira = true
            var tentativas = 0
            while (true) {
                val trabalhos = buildList<kotlinx.coroutines.Job> {
                    add(equipmentViewModel.carregar(silencioso = !primeira))
                    add(defectViewModel.carregar(silencioso = !primeira))
                    if (userId.isNotBlank()) add(loanViewModel.carregar(userId, silencioso = !primeira))
                }
                trabalhos.joinAll()
                // Se a carga "de verdade" falhou (ex.: internet ainda voltando ao reabrir o app), tenta de novo logo, até 3 vezes.
                val falhou = primeira && (equipmentViewModel.state.value.error != null || (userId.isNotBlank() && loanViewModel.state.value.error != null))
                if (falhou && tentativas < 3) { tentativas++; delay(2_000) }
                else { primeira = false; tentativas = 0; delay(10_000) }
            }
        }
    }
    LaunchedEffect(loanState.rows, loanState.loading, loanState.error, equipamentosState.items) {
        if (!loanState.loading && loanState.error == null && userId.isNotBlank()) {
            val mapped = loanState.rows.sortedByDescending { it.retirada }.map { row ->
                // O app identifica equipamento pela etiqueta; o banco guarda o id.
                val etiqueta = equipamentosState.items.firstOrNull { it.id == row.equipamentoId }?.etiqueta ?: row.equipamentoId.toString()
                Emprestimo(
                    row.id.toString(),
                    row.usuarioId ?: "",
                    "",
                    listOf(etiqueta),
                    formatarData(row.retirada),
                    row.devolucao?.let { formatarData(it) },
                    devolvidos = if (row.status == "Devolvido") listOf(etiqueta) else emptyList()
                )
            }
            banco = banco.copy(emprestimos = mapped)
        }
    }
    LaunchedEffect(equipamentosState) {
        val remote = equipamentosState.items
        if (!equipamentosState.loading && equipamentosState.error == null) banco = banco.copy(equipamentos = remote.map { Equipamento(it.id.toString(), it.etiqueta, "${it.marca} ${it.modelo}", it.tipo, it.status) })
    }
    LaunchedEffect(defectState.rows, equipamentosState.items) {
        if (defectState.error == null && !defectState.loading) banco = banco.copy(problemas = defectState.rows.filter { it.usuarioId == userId }.sortedByDescending { it.data }.map { d ->
            Problema(d.id.toString(), equipamentosState.items.firstOrNull { it.id == d.equipamentoId }?.etiqueta ?: d.equipamentoId.toString(), "${d.tipo}: ${d.descricao} (${d.status})", formatarData(d.data))
        })
    }

    var aba by rememberSaveable { mutableStateOf("Início") }
    // Configurações abre pela engrenagem (não é uma aba); guarda de onde veio para o botão Voltar.
    var abaAnterior by rememberSaveable { mutableStateOf("Início") }
    var menuAberto by remember { mutableStateOf(false) }
    var mostrarAjuda by remember { mutableStateOf(false) }
    var lampadaAberta by rememberSaveable { mutableStateOf(false) }
    var mostrarSuporte by remember { mutableStateOf(false) }
    var pesquisa by remember { mutableStateOf("") }
    var filtroEquipamento by remember { mutableStateOf("Todos") }
    var filtroAtividade by remember { mutableStateOf("Todos") }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var mostrarProblema by remember { mutableStateOf(false) }
    var scannerVisible by remember { mutableStateOf(false) }
    var codigoEscaneado by remember { mutableStateOf<String?>(null) }
    IconesBarraSistema(forcarClaros = scannerVisible)
    var equipamentoEtiqueta by remember { mutableStateOf<Equipamento?>(null) }
    var problemaCodigo by remember { mutableStateOf("") }
    var problemaCodigoFixo by remember { mutableStateOf(false) }
    var devolverEm by remember { mutableStateOf<Emprestimo?>(null) }
    var confirmarDevolverTodos by rememberSaveable { mutableStateOf(false) }
    var problemaDescricao by remember { mutableStateOf("") }
    // ETAPA 2: tutorial do professor. Abre sozinho enquanto este usuário ainda não concluiu (nem pulou) o tutorial.
    val alvosTutorial = rememberTutorialAlvos()
    var tutorialAberto by rememberSaveable(userId) {
        mutableStateOf(userId.isNotBlank() && !TutorialStorage.jaConcluido(prefs, TutorialStorage.PROFESSOR, userId))
    }
    var retornarConfiguracoesAposTutorial by rememberSaveable(userId) { mutableStateOf(false) }
    var tutorialAlvoAtual by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    // ETAPA 6B: com "Avisos ficam na tela" ligado, o aviso só some quando o professor toca em Fechar.
    LaunchedEffect(mensagem) {
        mensagem?.let { texto ->
            val persistente = acessibilidade.avisosPersistentes
            snackbarHostState.showSnackbar(
                message = texto,
                actionLabel = if (persistente) "Fechar" else null,
                duration = if (persistente) SnackbarDuration.Indefinite else SnackbarDuration.Short
            )
            mensagem = null
        }
    }
    LaunchedEffect(loanState.notice) { loanState.notice?.let { mensagem = it; equipmentViewModel.carregar(silencioso = true) } }
    // ETAPA 6A: atualização manual dos dados (Configurações > Atualizar dados).
    var puxando by remember { mutableStateOf(false) }
    var atualizando by remember { mutableStateOf(false) }
    var resultadoAtualizacao by remember { mutableStateOf<ResultadoAtualizacao?>(null) }
    var erroEmprestimoTratado by remember { mutableStateOf<String?>(null) }
    val escopoAtualizacao = rememberCoroutineScope()
    // O erro de empréstimo só vira snackbar fora da atualização manual (que mostra o próprio resultado).
    LaunchedEffect(loanState.error) {
        val erro = loanState.error
        if (erro == null) erroEmprestimoTratado = null
        else if (!atualizando && !puxando && erro != erroEmprestimoTratado) mensagem = erro
    }
    // O resultado não fica "velho": some ao trocar de tela.
    LaunchedEffect(aba) { if (!atualizando) resultadoAtualizacao = null }
    // Preferência desligada: o aviso de Configurações desaparece sozinho. Ligada: fica até o professor fechar.
    LaunchedEffect(resultadoAtualizacao, acessibilidade.avisosPersistentes) {
        if (resultadoAtualizacao != null && !acessibilidade.avisosPersistentes) {
            delay(6000)
            resultadoAtualizacao = null
        }
    }
    // Puxar para atualizar (deslizar a tela para baixo nas abas Início, Pedir e Atividade).
    fun atualizarPuxando() {
        if (puxando || atualizando) return
        puxando = true
        escopoAtualizacao.launch {
            val trabalhos = buildList<kotlinx.coroutines.Job> {
                add(equipmentViewModel.carregar())
                add(defectViewModel.carregar())
                if (userId.isNotBlank()) add(loanViewModel.carregar(userId))
            }
            trabalhos.joinAll()
            val falhou = userId.isBlank() ||
                    equipmentViewModel.state.value.error != null ||
                    defectViewModel.state.value.error != null ||
                    loanViewModel.state.value.error != null
            erroEmprestimoTratado = loanViewModel.state.value.error
            if (falhou) mensagem = "Não foi possível atualizar. Verifique a internet e tente de novo."
            puxando = false
        }
    }
    fun atualizarDados() {
        if (atualizando) return // evita várias atualizações ao mesmo tempo
        atualizando = true
        resultadoAtualizacao = null
        escopoAtualizacao.launch {
            val trabalhos = buildList<kotlinx.coroutines.Job> {
                add(equipmentViewModel.carregar())
                add(defectViewModel.carregar())
                if (userId.isNotBlank()) add(loanViewModel.carregar(userId))
            }
            trabalhos.joinAll()
            val semSessao = userId.isBlank()
            val falhou = semSessao ||
                    equipmentViewModel.state.value.error != null ||
                    defectViewModel.state.value.error != null ||
                    loanViewModel.state.value.error != null
            erroEmprestimoTratado = loanViewModel.state.value.error
            resultadoAtualizacao = when {
                semSessao -> ResultadoAtualizacao(false, "Não foi possível atualizar. Entre novamente na sua conta.")
                falhou -> ResultadoAtualizacao(false, "Não foi possível atualizar. Verifique a internet e tente de novo.")
                else -> ResultadoAtualizacao(true, "Dados atualizados.")
            }
            atualizando = false
        }
    }
    // Na tela de Configurações, o botão Voltar do celular volta para a aba de onde o professor veio.
    BackHandler(enabled = aba == "Configurações" && !scannerVisible) { aba = abaAnterior }
    if (mostrarAjuda) DialogoAjuda(
        atualizando = atualizando,
        resultado = resultadoAtualizacao,
        avisoPersistente = acessibilidade.avisosPersistentes,
        alturaMinima = if (acessibilidade.toqueAmpliado) 64.dp else 52.dp,
        onAtualizar = { atualizarDados() },
        onFecharAviso = { resultadoAtualizacao = null },
        onInformarProblema = { mostrarAjuda = false; problemaCodigo = ""; problemaCodigoFixo = false; problemaDescricao = ""; mostrarProblema = true },
        onFechar = { mostrarAjuda = false }
    )
    if (mostrarSuporte) AlertDialog(
        onDismissRequest = { mostrarSuporte = false },
        title = { Text("Suporte técnico") },
        text = { Text("Para ajuda técnica com o aplicativo, procure a administração da escola. Se o problema for com um equipamento, você pode registrá-lo agora.") },
        confirmButton = {
            TextButton(onClick = { mostrarSuporte = false; problemaCodigo = ""; problemaCodigoFixo = false; problemaDescricao = ""; mostrarProblema = true }) { Text("Informar problema") }
        },
        dismissButton = { TextButton(onClick = { mostrarSuporte = false }) { Text("Fechar") } }
    )
    if (scannerVisible) {
        BarcodeScannerScreen(onClose = { scannerVisible = false }, onCodeRead = { codigo ->
            equipmentViewModel.carregar(silencioso = true)
            if (userId.isNotBlank()) loanViewModel.carregar(userId, silencioso = true)
            codigoEscaneado = codigo; scannerVisible = false
        })
    } else {
        val abasPrincipais = remember { listOf("Início", "Pedir", "Atividade") }
        val pagerState = rememberPagerState(initialPage = abasPrincipais.indexOf(aba).coerceAtLeast(0)) { abasPrincipais.size }
        LaunchedEffect(aba) {
            val destino = abasPrincipais.indexOf(aba)
            if (destino >= 0 && pagerState.currentPage != destino) {
                pagerState.animateScrollToPage(destino)
            }
        }
        LaunchedEffect(pagerState.settledPage) {
            if (aba != "Configurações") {
                val novaAba = abasPrincipais[pagerState.settledPage]
                if (aba != novaAba) {
                    aba = novaAba
                    pesquisa = ""
                }
            }
        }
        // A barra superior é escura nos dois temas: ícones claros na barra de status.
        EmprestaSystemBars(iconesClarosNaStatusBar = true)
        CompositionLocalProvider(LocalTutorialAlvos provides alvosTutorial, LocalTutorialAlvoAtual provides tutorialAlvoAtual) {
            Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }, topBar = {
                TopAppBar(title = { EmprestaTopBarTitle("Emprestaê Jovem", if (nomeProfessor.isBlank()) "Professor" else nomeProfessor) }, navigationIcon = {
                    if (aba == "Configurações") IconButton(onClick = { aba = abaAnterior }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }, actions = {
                    if (aba == "Configurações") {
                        Box {
                            IconButton(onClick = { menuAberto = true }, modifier = Modifier.alvoTutorial(TutorialProfessorAlvos.TOPO_MAIS)) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Mais opções")
                            }
                            DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                                DropdownMenuItem(text = { Text("Ajuda") }, onClick = { menuAberto = false; mostrarAjuda = true })
                                DropdownMenuItem(text = { Text("Suporte técnico") }, onClick = { menuAberto = false; mostrarSuporte = true })
                            }
                        }
                    } else {
                        IconButton(onClick = { lampadaAberta = true }) {
                            Icon(Icons.Default.Lightbulb, contentDescription = "Como funciona esta tela")
                        }
                        IconButton(onClick = { abaAnterior = aba; aba = "Configurações"; pesquisa = "" }, modifier = Modifier.alvoTutorial(TutorialProfessorAlvos.TOPO_CONFIG)) {
                            Icon(Icons.Default.Settings, contentDescription = "Configurações")
                        }
                    }
                }, colors = emprestaTopBarColors())
            }, bottomBar = {
                NavigationBar(modifier = Modifier.alvoTutorial(TutorialProfessorAlvos.NAV_BARRA), containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, windowInsets = NavigationBarDefaults.windowInsets) {
                    listOf("Início" to "Início", "Pedir" to "Pedir", "Atividade" to "Atividade").forEach { (rótulo, destino) ->
                        val icon = when (destino) { "Início" -> Icons.Default.Home; "Pedir" -> Icons.Default.QrCode2; else -> Icons.AutoMirrored.Filled.Assignment }
                        NavigationBarItem(selected = aba == destino, onClick = { aba = destino; pesquisa = "" }, modifier = Modifier.alvoTutorial(if (destino == "Pedir") TutorialProfessorAlvos.NAV_PEDIR else null), icon = { Icon(icon, contentDescription = null) }, label = { Text(rótulo, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary, indicatorColor = MaterialTheme.colorScheme.primaryContainer, unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant, unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                }
            }) { padding ->
                BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
                    Column(Modifier.widthIn(max = 760.dp).fillMaxHeight().align(Alignment.TopCenter)) {
                        if (aba == "Configurações") Mais(
                            modoVisual = modoVisual,
                            onModoVisual = onModoVisual,
                            acessibilidade = acessibilidade,
                            onAcessibilidade = onAcessibilidade,
                            onSair = onSair,
                            onReabrirTutorial = {
                                retornarConfiguracoesAposTutorial = true
                                aba = "Início"
                                tutorialAlvoAtual = null
                                tutorialAberto = true
                            }
                        ) else PullToRefreshBox(isRefreshing = puxando, onRefresh = { atualizarPuxando() }, modifier = Modifier.fillMaxSize()) {
                            HorizontalPager(
                                state = pagerState,
                                beyondViewportPageCount = 1,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                when (abasPrincipais[page]) {
                                    "Início" -> Inicio(banco, nomeProfessor, onIr = { aba = it }, onEscanear = { scannerVisible = true }, onDevolver = { devolverEm = it }, onDevolverTodos = { confirmarDevolverTodos = true }, onProblema = { c -> problemaCodigo = c; problemaCodigoFixo = c.isNotBlank(); problemaDescricao = ""; mostrarProblema = true }, carregando = equipamentosState.items.isEmpty())
                                    "Pedir" -> Emprestar(onEscanear = { scannerVisible = true }, onBuscarCodigo = { codigoEscaneado = it },
                                        ativos = banco.emprestimos.filter { emprestimoAtivoVisivel(it, banco.equipamentos) }, equipamentos = banco.equipamentos,
                                        onDevolver = { devolverEm = it }, onDevolverTodos = { confirmarDevolverTodos = true }, onProblemaEquipamento = { c -> problemaCodigo = c; problemaCodigoFixo = c.isNotBlank(); problemaDescricao = ""; mostrarProblema = true })
                                    "Atividade" -> Column(Modifier.fillMaxSize()) {
                                        if (loanState.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                                        loanState.error?.let { Text("Falha ao consultar histórico: $it", color = MaterialTheme.colorScheme.error) }
                                        Historico(banco, pesquisa, { pesquisa = it }, filtroAtividade, { filtroAtividade = it }, nomeProfessor, onDevolver = { em, _ ->
                                            val id = em.id.toLongOrNull()
                                            if (id == null || userId.isBlank()) mensagem = "Empréstimo ou sessão inválidos."
                                            else loanViewModel.devolver(id, userId)
                                        })
                                    }
                                    else -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (lampadaAberta && aba != "Configurações") DialogoAjudaTela(aba = aba, onFechar = { lampadaAberta = false })

    if (mostrarProblema) DialogoProblema(
        codigo = problemaCodigo,
        codigoFixo = problemaCodigoFixo,
        onCodigo = { if (!problemaCodigoFixo) problemaCodigo = it.uppercase() },
        descricao = problemaDescricao,
        onDescricao = { problemaDescricao = it },
        equipamentos = banco.equipamentos,
        onRegistrar = { fechar ->
            val codigo = problemaCodigo.trim(); val existe = banco.equipamentos.any { it.codigo.equals(codigo, true) }
            if (!existe || problemaDescricao.isBlank()) mensagem = "Informe um equipamento cadastrado e descreva o problema."
            else {
                val equipamento = banco.equipamentos.first { it.codigo.equals(codigo, true) }
                val userId = prefs.getString("supabase_user_id", null)
                if (userId == null || equipamento.id.toLongOrNull() == null) mensagem = "A sessão ou identificação do equipamento não está disponível."
                else defectViewModel.registrar(DefeitoInsert(equipamento.id.toLong(), userId, "Outros", problemaDescricao.trim()), onError = { erro ->
                    mensagem = "Não foi possível informar o problema. $erro"
                }) {
                    fechar(); problemaCodigo = ""; problemaCodigoFixo = false; problemaDescricao = ""; mensagem = "Problema informado com sucesso."
                    // Some na hora de "Com você agora": marca o equipamento como em Manutenção localmente (o banco faz o mesmo).
                    banco = banco.copy(equipamentos = banco.equipamentos.map { if (it.id == equipamento.id) it.copy(status = "Manutenção") else it })
                    // Depois recarrega do banco, sem esperar os 10 s.
                    equipmentViewModel.carregar(silencioso = true)
                    if (userId.isNotBlank()) loanViewModel.carregar(userId, silencioso = true)
                }
            }
        },
        onFechado = { mostrarProblema = false; problemaCodigoFixo = false }
    )

    if (confirmarDevolverTodos) {
        val ativosAgora = banco.emprestimos.filter { emprestimoAtivoVisivel(it, banco.equipamentos) }
        AlertDialog(
            onDismissRequest = { confirmarDevolverTodos = false },
            title = { Text("Devolver todos?") },
            text = { Text("Confirma a devolução dos ${ativosAgora.size} equipamentos que estão com você?") },
            confirmButton = { Button(onClick = {
                val ids = ativosAgora.mapNotNull { it.id.toLongOrNull() }
                if (ids.isEmpty() || userId.isBlank()) mensagem = "Empréstimo ou sessão inválidos."
                else loanViewModel.devolverTodos(ids, userId)
                confirmarDevolverTodos = false
            }) { Text("Devolver todos") } },
            dismissButton = { TextButton(onClick = { confirmarDevolverTodos = false }) { Text("Cancelar") } }
        )
    }

    devolverEm?.let { em ->
        val eq = banco.equipamentos.firstOrNull { it.codigo == em.codigos.firstOrNull() }
        AlertDialog(
            onDismissRequest = { devolverEm = null },
            title = { Text("Confirmar devolução") },
            text = { Text("Confirma a devolução de ${eq?.nome ?: "este equipamento"}${em.codigos.firstOrNull()?.let { " ($it)" } ?: ""}?") },
            confirmButton = { Button(onClick = {
                val id = em.id.toLongOrNull()
                if (id == null || userId.isBlank()) mensagem = "Empréstimo ou sessão inválidos." else loanViewModel.devolver(id, userId)
                devolverEm = null
            }) { Text("Confirmar") } },
            dismissButton = { TextButton(onClick = { devolverEm = null }) { Text("Voltar") } }
        )
    }

    equipamentoEtiqueta?.let { equipamento ->
        EquipmentLabelDialog(
            equipment = equipamento,
            onDismiss = { equipamentoEtiqueta = null },
            onShare = { label ->
                runCatching { shareEquipmentLabel(context, equipamento, label) }
                    .onSuccess { equipamentoEtiqueta = null }
                    .onFailure { mensagem = it.localizedMessage ?: "Não foi possível compartilhar a etiqueta." }
            },
            onPrint = { label ->
                runCatching { printEquipmentLabel(context, equipamento, label) }
                    .onSuccess { equipamentoEtiqueta = null }
                    .onFailure { mensagem = it.localizedMessage ?: "Não foi possível abrir a impressão." }
            }
        )
    }

    codigoEscaneado?.let { codigo ->
        val equipamento = EquipmentCodeLookup.find(banco.equipamentos, codigo)
        val meuEmprestimo = equipamento?.let { eq -> banco.emprestimos.firstOrNull { emprestimoAtivoVisivel(it, banco.equipamentos) && eq.codigo in it.codigos } }
        DetalhesEquipamentoDialog(
            codigoLido = codigo,
            equipamento = equipamento,
            meuEmprestimo = meuEmprestimo,
            podePedir = equipamento != null && EquipmentCodeLookup.canRequest(equipamento),
            ocupado = loanState.loading,
            onFechar = { codigoEscaneado = null },
            onPedir = {
                val idEquipamento = equipamento?.id?.toLongOrNull()
                if (idEquipamento == null || userId.isBlank()) mensagem = "Entre novamente para realizar empréstimos."
                else { loanViewModel.emprestar(idEquipamento, userId); codigoEscaneado = null }
            },
            onDevolver = {
                val idEmprestimo = meuEmprestimo?.id?.toLongOrNull()
                if (idEmprestimo == null || userId.isBlank()) mensagem = "Empréstimo ou sessão inválidos."
                else { loanViewModel.devolver(idEmprestimo, userId); codigoEscaneado = null }
            },
            onProblema = {
                problemaCodigo = equipamento?.codigo.orEmpty(); problemaCodigoFixo = problemaCodigo.isNotBlank(); problemaDescricao = ""; mostrarProblema = true; codigoEscaneado = null
            },
            onHistorico = {
                pesquisa = equipamento?.codigo.orEmpty(); filtroAtividade = "Todos"; aba = "Atividade"; codigoEscaneado = null
            }
        )
    }

    // ETAPA 2: tutorial interativo do professor, por cima de tudo. Não abre a câmera nem faz empréstimos reais.
    if (tutorialAberto) {
        TutorialProfessorHost(
            alvos = alvosTutorial,
            temEmprestimoAtivo = banco.emprestimos.any { emprestimoAtivoVisivel(it, banco.equipamentos) },
            temHistorico = banco.emprestimos.isNotEmpty(),
            temProblemas = banco.problemas.isNotEmpty(),
            onIrParaAba = { destino ->
                if (destino != aba) {
                    if (destino == "Configurações" && aba != "Configurações") abaAnterior = aba
                    aba = destino
                    pesquisa = ""
                }
            },
            onAlvoAtual = { tutorialAlvoAtual = it },
            onFinalizar = {
                TutorialStorage.marcarConcluido(prefs, TutorialStorage.PROFESSOR, userId)
                tutorialAberto = false
                tutorialAlvoAtual = null
                val destinoRetorno = if (retornarConfiguracoesAposTutorial) "Configurações" else "Início"
                retornarConfiguracoesAposTutorial = false
                if (aba != destinoRetorno) aba = destinoRetorno
            }
        )
    }
}

@Composable
private fun Inicio(banco: BancoLocal, nomeProfessor: String, onIr: (String) -> Unit, onEscanear: () -> Unit, onDevolver: (Emprestimo) -> Unit, onDevolverTodos: () -> Unit, onProblema: (String) -> Unit, carregando: Boolean = false) {
    val disponiveis = banco.equipamentos.count { it.status == "Disponível" }
    val notebooks = banco.equipamentos.count { it.tipo.contains("notebook", ignoreCase = true) }
    val tablets = banco.equipamentos.count { it.tipo.contains("tablet", ignoreCase = true) }
    val paleta = rememberPaletaProfessor()
    val alto = LocalAltoContraste.current
    val estadoLista = androidx.compose.foundation.lazy.rememberLazyListState()
    RolarParaAlvoDoTutorial(estadoLista, TutorialProfessorRolagem.INICIO)
    LazyColumn(Modifier.fillMaxSize(), state = estadoLista, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(emprestaHeroBrush())) {
                if (!alto) Canvas(Modifier.matchParentSize()) {
                    drawCircle(color = Color.White.copy(alpha = .07f), radius = size.minDimension * .8f, center = Offset(size.width, 0f))
                    drawCircle(color = Color.White.copy(alpha = .04f), radius = size.minDimension * .45f, center = Offset(0f, size.height))
                }
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Surface(color = EmprestaOnHero.copy(alpha = if (alto) .22f else .14f), shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .18f))) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = EmprestaOnHero, modifier = Modifier.padding(10.dp).size(22.dp))
                        }
                        Surface(color = EmprestaOnHero.copy(alpha = if (alto) .22f else .12f), shape = CircleShape, border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .16f))) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(7.dp).background(MaterialTheme.colorScheme.secondary, CircleShape))
                                Text(if (carregando) "Carregando…" else "$disponiveis livres agora", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = EmprestaOnHero)
                            }
                        }
                    }
                    Text(if (nomeProfessor.isBlank()) "Olá, professor(a)!" else "Olá, ${nomeProfessor.substringBefore(' ')}!", color = EmprestaOnHero, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().alvoTutorial(TutorialProfessorAlvos.INICIO_SAUDACAO).semantics { heading() })
                    Text("Acompanhe os equipamentos da escola e gerencie seus empréstimos em um só lugar.", color = EmprestaOnHero.copy(alpha = if (alto) 1f else .88f), style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = onEscanear, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).alvoTutorial(TutorialProfessorAlvos.INICIO_ESCANEAR), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary)) {
                        Icon(Icons.Default.QrCode2, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Escanear e pedir equipamento", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
        item { EmprestaSectionHeader("Equipamentos da escola") }
        item { Row(Modifier.alvoTutorial(TutorialProfessorAlvos.INICIO_CARDS), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResumoCard("Notebooks", if (carregando) "–" else notebooks.toString(), MaterialTheme.colorScheme.primary, Icons.Default.Laptop, Modifier.weight(1f))
            ResumoCard("Tablets", if (carregando) "–" else tablets.toString(), MaterialTheme.colorScheme.primary, Icons.Default.TabletAndroid, Modifier.weight(1f))
            ResumoCard("Livres", if (carregando) "–" else disponiveis.toString(), paleta.verde, Icons.Default.CheckCircle, Modifier.weight(1f))
        } }
        item { Row(Modifier.alvoTutorial(TutorialProfessorAlvos.INICIO_EMPRESTIMOS), verticalAlignment = Alignment.CenterVertically) {
            EmprestaSectionHeader("Seus empréstimos", Modifier.weight(1f))
            TextButton(onClick = { onIr("Atividade") }) { Text("Ver atividade") }
        } }
        val ativos = banco.emprestimos.filter { emprestimoAtivoVisivel(it, banco.equipamentos) }
        if (ativos.isEmpty() && carregando) item { Text("Carregando seus empréstimos…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        else if (ativos.isEmpty()) item { EmptyCard("Tudo em dia", if (nomeProfessor.isBlank()) "Solicite equipamentos quando precisar." else "Você não tem equipamento emprestado no momento.", Icons.Default.Inbox) }
        if (ativos.size > 1) item { OutlinedButton(onClick = onDevolverTodos, shape = EmprestaButtonShape, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Devolver todos (${ativos.size})") } }
        items(ativos.take(4), key = { it.id }) { AtivoCard(it, banco.equipamentos, onDevolver, onProblema, idAlvo = if (it.id == ativos.first().id) TutorialProfessorAlvos.INICIO_ATIVO else null) }
        item { EmprestaSectionHeader("Acesso rápido") }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { onIr("Atividade") }, shape = EmprestaButtonShape, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) { Icon(Icons.AutoMirrored.Filled.Assignment, null); Spacer(Modifier.width(7.dp)); Text("Minhas atividades") }
        } }
    }
}

@Composable
private fun ResumoCard(titulo: String, valor: String, cor: Color, icone: ImageVector, modifier: Modifier = Modifier) {
    EmprestaCard(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp).clearAndSetSemantics { contentDescription = "$titulo: $valor" },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(color = cor.copy(alpha = .14f), shape = RoundedCornerShape(11.dp)) {
                    Icon(icone, null, tint = cor, modifier = Modifier.padding(7.dp).size(19.dp))
                }
                Box(Modifier.size(width = 14.dp, height = 4.dp).background(cor.copy(alpha = .45f), CircleShape))
            }
            Text(valor, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            Text(titulo, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

/** Registro de problema: mantém o código fixo quando aberto a partir de um equipamento. */
@Composable
private fun DialogoProblema(
    codigo: String,
    codigoFixo: Boolean,
    onCodigo: (String) -> Unit,
    descricao: String,
    onDescricao: (String) -> Unit,
    equipamentos: List<Equipamento>,
    onRegistrar: (fechar: () -> Unit) -> Unit,
    onFechado: () -> Unit
) {
    val paleta = rememberPaletaProfessor()
    val alto = LocalAltoContraste.current
    val encontrado = equipamentos.firstOrNull { it.codigo.equals(codigo.trim(), true) }
    EmprestaAnimatedDialog(onDismissRequest = onFechado) { fechar ->
        // Cabeçalho com identidade visual Emprestaê Jovem e destaque em dourado/âmbar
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
                    color = BrandYellow.copy(alpha = 0.2f),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, BrandYellow.copy(alpha = 0.55f)),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.ReportProblem,
                            contentDescription = null,
                            tint = BrandYellow,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    "Registrar problema",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmprestaOnHero,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Conte o que aconteceu para a escola resolver mais rápido.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmprestaOnHero.copy(alpha = 0.84f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(BrandYellow))

        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            EmprestaEntrada(0) {
                if (codigoFixo) {
                    // Código fixo em cartão não editável quando o problema é aberto para um equipamento específico.
                    Surface(
                        color = if (alto) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (alto) 1f else 0.28f))
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp)) {
                                Icon(iconeDoEquipamento(encontrado?.tipo), null, tint = BrandYellow, modifier = Modifier.padding(9.dp).size(22.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    encontrado?.let { "${it.nome} · ${it.tipo}" } ?: "Equipamento selecionado",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                        Text("Código ${codigo.trim()}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Icon(Icons.Default.Lock, contentDescription = "Código fixo", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                            Icon(Icons.Default.CheckCircle, contentDescription = "Equipamento identificado", tint = paleta.verde, modifier = Modifier.size(22.dp))
                        }
                    }
                } else {
                    Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            codigo,
                            onCodigo,
                            Modifier.fillMaxWidth(),
                            shape = EmprestaButtonShape,
                            label = { Text("Código do equipamento") },
                            leadingIcon = { Icon(Icons.Default.QrCode2, null) },
                            singleLine = true
                        )
                        if (encontrado != null) Surface(
                            color = paleta.verde.copy(alpha = .12f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, paleta.verde.copy(alpha = .28f))
                        ) {
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(iconeDoEquipamento(encontrado.tipo), null, tint = paleta.verde, modifier = Modifier.size(20.dp))
                                Text("${encontrado.nome} · ${encontrado.tipo}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Icon(Icons.Default.CheckCircle, contentDescription = "Equipamento encontrado", tint = paleta.verde, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
            EmprestaEntrada(1) {
                OutlinedTextField(
                    descricao,
                    onDescricao,
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    label = { Text("Descreva o problema") },
                    placeholder = { Text("Ex.: tela piscando, teclado falhando, sem carregador…") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (alto) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = if (alto) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    minLines = 3
                )
            }
            EmprestaEntrada(2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = fechar, shape = EmprestaButtonShape, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                        Text("Cancelar", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onRegistrar(fechar) },
                        shape = EmprestaButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandYellow,
                            contentColor = BrandNavy
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                    ) {
                        Text("Registrar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun Emprestar(onEscanear: () -> Unit, onBuscarCodigo: (String) -> Unit, ativos: List<Emprestimo>, equipamentos: List<Equipamento>, onDevolver: (Emprestimo) -> Unit, onDevolverTodos: () -> Unit, onProblemaEquipamento: (String) -> Unit) {
    var codigoManual by remember { mutableStateOf("") }
    val estadoLista = androidx.compose.foundation.lazy.rememberLazyListState()
    RolarParaAlvoDoTutorial(estadoLista, TutorialProfessorRolagem.PEDIR)
    LazyColumn(Modifier.fillMaxSize(), state = estadoLista, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { TituloSecao("Pedir equipamento", "Escaneie o QR Code ou o código de barras do equipamento que você vai usar.") }
        item {
            Button(
                onClick = onEscanear,
                shape = EmprestaButtonShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).alvoTutorial(TutorialProfessorAlvos.PEDIR_ESCANEAR)
            ) { Icon(Icons.Default.QrCode2, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Escanear equipamento", fontWeight = FontWeight.Bold) }
        }
        // Digitar o código fica logo abaixo do botão de escanear.
        item { EmprestaCard(Modifier.fillMaxWidth().alvoTutorial(TutorialProfessorAlvos.PEDIR_MANUAL)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Keyboard, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(9.dp).size(22.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Sem câmera ou etiqueta ilegível?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Digite o código impresso na etiqueta do equipamento.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedTextField(codigoManual, { codigoManual = it }, Modifier.fillMaxWidth(), shape = EmprestaButtonShape, label = { Text("Código do equipamento") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { if (codigoManual.isNotBlank()) onBuscarCodigo(codigoManual.trim()) }))
                FilledTonalButton(onClick = { onBuscarCodigo(codigoManual.trim()) }, enabled = codigoManual.isNotBlank(), shape = EmprestaButtonShape, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Buscar equipamento") }
            }
        } }
        item { EmprestaSectionHeader("Com você agora", Modifier.alvoTutorial(TutorialProfessorAlvos.PEDIR_COM_VOCE)) }
        if (ativos.isEmpty()) item { Text("Nenhum equipamento com você no momento.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        // Com 2 ou mais equipamentos, aparece a opção de devolver todos de uma vez.
        if (ativos.size > 1) item { OutlinedButton(onClick = onDevolverTodos, shape = EmprestaButtonShape, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Devolver todos (${ativos.size})") } }
        items(ativos, key = { it.id }) { AtivoCard(it, equipamentos, onDevolver, onProblemaEquipamento) }
    }
}

@Composable
private fun Inventario(banco: BancoLocal, pesquisa: String, onPesquisa: (String) -> Unit, filtro: String, onFiltro: (String) -> Unit, onReportar: (String) -> Unit, onEscanear: () -> Unit, onEtiqueta: (Equipamento) -> Unit) {
    val lista = banco.equipamentos.filter { eq -> "${eq.nome} ${eq.codigo} ${eq.tipo} ${eq.status}".contains(pesquisa, true) && (filtro == "Todos" || eq.status == filtro) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { TituloSecao("Equipamentos", "Consulte o que está livre para uso.") }
        item { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(pesquisa, onPesquisa, Modifier.weight(1f), leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("Buscar por nome ou código") }, singleLine = true)
            IconButton(onClick = onEscanear, modifier = Modifier.size(48.dp)) { Icon(Icons.Default.Devices, contentDescription = "Escanear equipamento", tint = MaterialTheme.colorScheme.primary) }
        } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { listOf("Todos", "Disponível", "Em uso", "Manutenção").forEach { estado ->
            val rótulo = when (estado) { "Disponível" -> "Livres"; "Manutenção" -> "Reparo"; else -> estado }
            FilterChip(selected = filtro == estado, onClick = { onFiltro(estado) }, label = { Text(rótulo, fontSize = 11.sp) }, modifier = Modifier.weight(1f))
        } } }
        item { Text("${lista.size} equipamento(s)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(lista, key = { it.id }) { eq -> Card(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(16.dp)) { Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) { Icon(Icons.Default.Devices, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(9.dp).size(22.dp)) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { Text(eq.nome, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge); Text("${eq.tipo}  •  ${eq.codigo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                StatusPill(eq.status)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onReportar(eq.codigo) }, contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)) { Icon(Icons.Default.ReportProblem, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(5.dp)); Text("Informar problema") }
                FilledTonalButton(onClick = { onEtiqueta(eq) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) { Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(5.dp)); Text("Etiqueta") }
            }
        } } }
        if (lista.isEmpty()) item { EmptyCard("Nenhum equipamento encontrado", "Altere o filtro ou tente outro nome ou código.") }
        if (banco.problemas.isNotEmpty()) {
            item { Text("Problemas relatados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
            items(banco.problemas, key = { "problem-${it.id}" }) { problem ->
                val equipment = banco.equipamentos.firstOrNull { it.codigo == problem.codigo }
                Card(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(equipment?.nome ?: "Equipamento ${problem.codigo}", fontWeight = FontWeight.SemiBold)
                                Text("${problem.codigo} · Relatado ${problem.data}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            equipment?.let { StatusPill(it.status) }
                        }
                        Text(problem.descricao, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun Historico(banco: BancoLocal, pesquisa: String, onPesquisa: (String) -> Unit, filtro: String, onFiltro: (String) -> Unit, nomeProfessor: String, onDevolver: (Emprestimo, String) -> Unit) {
    val paleta = rememberPaletaProfessor()
    val lista = banco.emprestimos.filter { em ->
        val nomesItens = em.codigos.mapNotNull { codigo -> banco.equipamentos.firstOrNull { it.codigo == codigo }?.nome }.joinToString(" ")
        "${em.codigos.joinToString()} $nomesItens".contains(pesquisa, true) && when (filtro) { "Em aberto" -> emprestimoAtivoVisivel(em, banco.equipamentos); "Concluídos" -> em.devolucao != null; else -> true }
    }
    var limiteVisivel by rememberSaveable(pesquisa, filtro) { mutableIntStateOf(10) }
    val listaVisivel = lista.take(limiteVisivel)
    val restantes = (lista.size - listaVisivel.size).coerceAtLeast(0)
    val estadoLista = androidx.compose.foundation.lazy.rememberLazyListState()
    RolarParaAlvoDoTutorial(estadoLista, TutorialProfessorRolagem.ATIVIDADE)
    // Tutorial: o cabeçalho "Problemas informados" fica depois dos cartões, então o índice depende da lista.
    val alvoTutorialAtual = LocalTutorialAlvoAtual.current
    LaunchedEffect(alvoTutorialAtual) {
        if (alvoTutorialAtual == TutorialProfessorAlvos.ATIV_PROBLEMAS && banco.problemas.isNotEmpty()) {
            val indiceCabecalho = 3 + (if (lista.isEmpty()) 1 else listaVisivel.size) + (if (restantes > 0) 1 else 0)
            estadoLista.animateScrollToItem(indiceCabecalho)
        }
    }
    LazyColumn(Modifier.fillMaxSize(), state = estadoLista, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TituloSecao("Minhas atividades", "Acompanhe pedidos, itens emprestados e devoluções.", Modifier.alvoTutorial(TutorialProfessorAlvos.ATIV_TITULO)) }
        item { OutlinedTextField(pesquisa, onPesquisa, Modifier.fillMaxWidth().alvoTutorial(TutorialProfessorAlvos.ATIV_BUSCA), shape = EmprestaButtonShape, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text("Buscar equipamento") }, singleLine = true) }
        item { Row(Modifier.alvoTutorial(TutorialProfessorAlvos.ATIV_FILTROS), horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Todos", "Em aberto", "Concluídos").forEach { estado -> EmprestaFilter(text = estado, selected = filtro == estado, onClick = { onFiltro(estado) }) } } }
        if (lista.isEmpty()) item { EmptyActivityCard("Nenhuma atividade ainda", "Seus pedidos e devoluções aparecerão aqui.") }
        itemsIndexed(listaVisivel, key = { _, em -> em.id }) { posicao, em ->
            var codigoParaConfirmar by remember(em.id) { mutableStateOf<String?>(null) }
            var detalheAberto by remember(em.id) { mutableStateOf(false) }
            val concluido = em.devolucao != null
            val ativoVisivel = emprestimoAtivoVisivel(em, banco.equipamentos)
            val corFaixa = when {
                concluido -> paleta.verde
                ativoVisivel -> paleta.azul
                else -> paleta.laranja
            }
            EmprestaCard(Modifier.fillMaxWidth().alvoTutorial(if (posicao == 0) TutorialProfessorAlvos.ATIV_CARD else null), onClick = { detalheAberto = true }) {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Box(Modifier.width(5.dp).fillMaxHeight().background(corFaixa))
                    Column(Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Empréstimo #${em.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(formatarDataHora(em.inicio), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(if (concluido) "Concluído" else if (ativoVisivel) "Em aberto" else "Manutenção")
                        }
                        em.codigos.forEach { codigo ->
                            val item = banco.equipamentos.firstOrNull { it.codigo == codigo }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                                    Icon(iconeDoEquipamento(item?.tipo), null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(9.dp).size(22.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(item?.nome ?: "Equipamento", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Text("Código $codigo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (codigo in em.devolvidos) Icon(Icons.Default.CheckCircle, contentDescription = "Devolvido", tint = paleta.verde)
                                else if (em.devolucao == null && item?.status == "Manutenção") StatusPill("Manutenção")
                                else TextButton(onClick = { codigoParaConfirmar = codigo }, enabled = em.devolucao == null) { Text("Devolver", fontWeight = FontWeight.SemiBold) }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (em.devolucao != null) "Devolvido em ${em.devolucao} por ${em.devolvidoPor ?: "você"}" else "Toque para ver os detalhes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Abrir detalhes do empréstimo ${em.id}", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            if (detalheAberto) DialogoDetalheEmprestimo(
                em = em,
                equipamentos = banco.equipamentos,
                onDevolver = { codigoParaConfirmar = it },
                onFechado = { detalheAberto = false }
            )
            codigoParaConfirmar?.let { codigo ->
                val item = banco.equipamentos.firstOrNull { it.codigo == codigo }
                DialogoConfirmarDevolucao(
                    nome = item?.nome ?: codigo,
                    codigo = codigo,
                    tipo = item?.tipo,
                    onConfirmar = { onDevolver(em, codigo) },
                    onVoltar = { codigoParaConfirmar = null }
                )
            }
        }
        if (restantes > 0) {
            item(key = "ver-mais-atividades") {
                OutlinedButton(
                    onClick = { limiteVisivel += 10 },
                    shape = EmprestaButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(
                        "Ver mais ($restantes restantes)",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        if (banco.problemas.isNotEmpty()) item { EmprestaSectionHeader("Problemas informados (${banco.problemas.size})", Modifier.padding(top = 8.dp).alvoTutorial(TutorialProfessorAlvos.ATIV_PROBLEMAS)) }
        // Chave própria ("problema-") para não repetir a chave de um empréstimo com o mesmo número.
        itemsIndexed(banco.problemas, key = { _, p -> "problema-${p.id}" }) { _, p ->
            EmprestaCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(color = paleta.laranja.copy(alpha = .14f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Default.ReportProblem, null, tint = paleta.laranja, modifier = Modifier.padding(7.dp).size(20.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${p.codigo} • ${p.data}", fontWeight = FontWeight.SemiBold)
                        Text(p.descricao, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

/** "30/11/2026 18:19" vira "30/11/2026 às 18:19". */
private fun formatarDataHora(texto: String): String =
    if (' ' in texto) "${texto.substringBefore(' ')} às ${texto.substringAfter(' ')}" else texto

/** Passo da linha do tempo (bolinha + linha ligando ao próximo passo). */
@Composable
private fun PassoTempo(cor: Color, titulo: String, detalhe: String, ultimo: Boolean) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.width(16.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.padding(top = 3.dp).size(14.dp).background(cor, CircleShape))
            if (!ultimo) Box(Modifier.width(2.dp).weight(1f).background(MaterialTheme.colorScheme.outlineVariant))
        }
        Column(Modifier.weight(1f).padding(bottom = if (ultimo) 0.dp else 18.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(detalhe, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Detalhes de um empréstimo: situação, linha do tempo e os equipamentos, com espaço entre as informações. */
@Composable
private fun DialogoDetalheEmprestimo(em: Emprestimo, equipamentos: List<Equipamento>, onDevolver: (String) -> Unit, onFechado: () -> Unit) {
    val paleta = rememberPaletaProfessor()
    val devolucao = em.devolucao
    val concluido = devolucao != null
    val temManutencao = !concluido && em.codigos.any { c -> equipamentos.firstOrNull { it.codigo == c }?.status == "Manutenção" }
    val corFaixaTopo = when {
        concluido -> paleta.verde
        temManutencao -> paleta.laranja
        else -> BrandYellow
    }
    EmprestaAnimatedDialog(onDismissRequest = onFechado) { fechar ->
        // Cabeçalho com identidade visual Emprestaê Jovem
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
                    modifier = Modifier.size(60.dp)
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
                    "Empréstimo #${em.id}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmprestaOnHero,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = when {
                        concluido -> AvailableGreen
                        temManutencao -> PendingOrange
                        else -> BrandYellow
                    },
                    shape = CircleShape
                ) {
                    Text(
                        when {
                            concluido -> "Concluído"
                            temManutencao -> "Manutenção"
                            else -> "Em aberto"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (!concluido && !temManutencao) BrandNavy else Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(corFaixaTopo))

        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            EmprestaEntrada(0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Linha do tempo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            PassoTempo(paleta.azul, "Retirada", formatarDataHora(em.inicio), ultimo = false)
                            PassoTempo(
                                if (concluido) paleta.verde else paleta.cinza,
                                "Devolução",
                                if (devolucao != null) "${formatarDataHora(devolucao)} · por ${em.devolvidoPor ?: "você"}" else "Ainda não devolvido",
                                ultimo = true
                            )
                        }
                    }
                }
            }
            EmprestaEntrada(1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (em.codigos.size == 1) "Equipamento" else "Equipamentos (${em.codigos.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    em.codigos.forEach { codigo ->
                        val item = equipamentos.firstOrNull { it.codigo == codigo }
                        val devolvidoItem = codigo in em.devolvidos
                        val manutencaoItem = em.devolucao == null && item?.status == "Manutenção"
                        val corItem = when {
                            devolvidoItem -> paleta.verde
                            manutencaoItem -> paleta.laranja
                            else -> paleta.azul
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.width(4.dp).fillMaxHeight().background(corItem))
                                Row(
                                    Modifier.weight(1f).padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                                        Icon(iconeDoEquipamento(item?.tipo), null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(9.dp).size(22.dp))
                                    }
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(item?.nome ?: "Equipamento", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                        Text("Código $codigo" + (item?.tipo?.let { " · $it" } ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (devolvidoItem) StatusPill("Devolvido")
                                    else if (manutencaoItem) StatusPill("Manutenção")
                                    else Button(
                                        onClick = { onDevolver(codigo) },
                                        enabled = !concluido,
                                        shape = EmprestaButtonShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = BrandNavy),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) { Text("Devolver", fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }
            }
            EmprestaEntrada(2) {
                Button(onClick = fechar, shape = EmprestaButtonShape, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text("Fechar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Confirmação de devolução: ícone animado, equipamento em destaque e botões lado a lado. */
@Composable
private fun DialogoConfirmarDevolucao(nome: String, codigo: String?, tipo: String?, onConfirmar: () -> Unit, onVoltar: () -> Unit) {
    val paleta = rememberPaletaProfessor()
    EmprestaAnimatedDialog(onDismissRequest = onVoltar) { fechar ->
        EmprestaDialogHeader(icone = Icons.Default.SwapHoriz, titulo = "Confirmar devolução", cor = paleta.azul)
        Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            EmprestaEntrada(0) {
                Text(
                    "Confirma a devolução de $nome${codigo?.let { " ($it)" } ?: ""}?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
            EmprestaEntrada(1) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                            Icon(iconeDoEquipamento(tipo), null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(9.dp).size(24.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(nome, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (codigo != null) Text("Código $codigo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            EmprestaEntrada(2) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = fechar, shape = EmprestaButtonShape, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Voltar") }
                    Button(onClick = { onConfirmar(); fechar() }, shape = EmprestaButtonShape, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Confirmar", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun DialogoAjuda(
    atualizando: Boolean,
    resultado: ResultadoAtualizacao?,
    avisoPersistente: Boolean,
    alturaMinima: Dp,
    onAtualizar: () -> Unit,
    onFecharAviso: () -> Unit,
    onInformarProblema: () -> Unit,
    onFechar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text("Ajuda") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Orientações rápidas para o dia a dia.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Para pedir um equipamento, toque em Pedir e escaneie o QR Code.", style = MaterialTheme.typography.bodyMedium)
                Text("• Para devolver, toque em Devolver no equipamento que está com você.", style = MaterialTheme.typography.bodyMedium)
                Text("• Se alguma informação parecer errada, toque em Atualizar dados, logo abaixo.", style = MaterialTheme.typography.bodyMedium)
                Text("• Se o problema continuar, procure a administração da escola.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onAtualizar, enabled = !atualizando, modifier = Modifier.fillMaxWidth().heightIn(min = alturaMinima)) {
                    if (atualizando) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                    else Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (atualizando) "Atualizando…" else "Atualizar dados")
                }
                resultado?.let { r ->
                    Row(
                        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            if (r.sucesso) Icons.Default.CheckCircle else Icons.Default.ReportProblem,
                            contentDescription = null,
                            tint = if (r.sucesso) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Text(
                            r.texto,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (r.sucesso) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        if (avisoPersistente) {
                            TextButton(
                                onClick = onFecharAviso,
                                modifier = Modifier.heightIn(min = alturaMinima).semantics { contentDescription = "Fechar aviso" }
                            ) { Text("Fechar") }
                        }
                    }
                }
                OutlinedButton(onClick = onInformarProblema, modifier = Modifier.fillMaxWidth().heightIn(min = alturaMinima)) {
                    Icon(Icons.Default.ReportProblem, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Informar problema com um equipamento")
                }
            }
        },
        confirmButton = { TextButton(onClick = onFechar) { Text("Fechar") } }
    )
}

@Composable
private fun Mais(
    modoVisual: String,
    onModoVisual: (String) -> Unit,
    acessibilidade: PreferenciasAcessibilidade,
    onAcessibilidade: (PreferenciasAcessibilidade) -> Unit,
    onSair: () -> Unit,
    onReabrirTutorial: () -> Unit
) {
    val alturaMinima = if (acessibilidade.toqueAmpliado) 64.dp else 52.dp
    var documentoLegalAberto by remember { mutableStateOf<DocumentoLegal?>(null) }
    documentoLegalAberto?.let { doc -> DialogoDocumentoLegal(documento = doc, onFechar = { documentoLegalAberto = null }) }
    // ETAPA 6C: confirmação antes de sair da conta.
    var confirmarSaida by rememberSaveable { mutableStateOf(false) }
    if (confirmarSaida) {
        AlertDialog(
            onDismissRequest = { confirmarSaida = false },
            title = { Text("Sair da conta?") },
            text = { Text("Tem certeza de que deseja sair da sua conta?") },
            confirmButton = {
                TextButton(
                    onClick = { confirmarSaida = false; onSair() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Sair") }
            },
            dismissButton = { TextButton(onClick = { confirmarSaida = false }) { Text("Cancelar") } }
        )
    }
    val estadoLista = androidx.compose.foundation.lazy.rememberLazyListState()
    RolarParaAlvoDoTutorial(estadoLista, TutorialProfessorRolagem.CONFIGURACOES)
    LazyColumn(
        Modifier.fillMaxSize(),
        state = estadoLista,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(EmprestaCardShape)
                    .background(emprestaHeroBrush())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = BrandYellow.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = null,
                                tint = BrandYellow,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Configurações",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmprestaOnHero,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            "Deixe o aplicativo do seu jeito.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmprestaOnHero.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        // A) Acessibilidade
        item {
            SecaoConfig("Acessibilidade", "Ajustes para ler e tocar com mais facilidade.", Icons.Default.Accessibility) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tamanho do texto", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            acessibilidade.tamanhoTexto.rotulo,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                BoxWithConstraints(Modifier.fillMaxWidth().alvoTutorial(TutorialProfessorAlvos.CFG_TEXTO)) {
                    val emUmaLinha = maxWidth >= 320.dp && acessibilidade.tamanhoTexto.fator <= 1.5f
                    if (emUmaLinha) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TamanhoTexto.entries.forEach { opcao ->
                                BotaoTamanhoTexto(
                                    rotulo = opcao.rotulo,
                                    selecionado = acessibilidade.tamanhoTexto == opcao,
                                    alturaMinima = alturaMinima,
                                    modifier = Modifier.weight(1f),
                                    aoSelecionar = { onAcessibilidade(acessibilidade.copy(tamanhoTexto = opcao)) }
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TamanhoTexto.entries.take(3).forEach { opcao ->
                                    BotaoTamanhoTexto(
                                        rotulo = opcao.rotulo,
                                        selecionado = acessibilidade.tamanhoTexto == opcao,
                                        alturaMinima = alturaMinima,
                                        modifier = Modifier.weight(1f),
                                        aoSelecionar = { onAcessibilidade(acessibilidade.copy(tamanhoTexto = opcao)) }
                                    )
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TamanhoTexto.entries.drop(3).forEach { opcao ->
                                    BotaoTamanhoTexto(
                                        rotulo = opcao.rotulo,
                                        selecionado = acessibilidade.tamanhoTexto == opcao,
                                        alturaMinima = alturaMinima,
                                        modifier = Modifier.weight(1f),
                                        aoSelecionar = { onAcessibilidade(acessibilidade.copy(tamanhoTexto = opcao)) }
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                )
                Box(Modifier.fillMaxWidth().alvoTutorial(TutorialProfessorAlvos.CFG_CONTRASTE)) {
                    LinhaChave(
                        "Contraste alto",
                        "Deixa textos e bordas mais fortes.",
                        acessibilidade.altoContraste,
                        alturaMinima,
                        Icons.Default.Contrast
                    ) { onAcessibilidade(acessibilidade.copy(altoContraste = it)) }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                Box(Modifier.fillMaxWidth().alvoTutorial(TutorialProfessorAlvos.CFG_TOQUE)) {
                    LinhaChave(
                        "Aumentar áreas de toque",
                        "Deixa os botões maiores e mais fáceis de tocar.",
                        acessibilidade.toqueAmpliado,
                        alturaMinima,
                        Icons.Default.TouchApp
                    ) { onAcessibilidade(acessibilidade.copy(toqueAmpliado = it)) }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                LinhaChave(
                    "Avisos ficam na tela",
                    "Os avisos só somem quando você fechar.",
                    acessibilidade.avisosPersistentes,
                    alturaMinima,
                    Icons.Default.NotificationsActive
                ) { onAcessibilidade(acessibilidade.copy(avisosPersistentes = it)) }
            }
        }

        // B) Aparência
        item {
            SecaoConfig("Aparência", "Escolha como prefere ver o aplicativo.", Icons.Default.Palette) {
                Row(
                    Modifier.fillMaxWidth().alvoTutorial(TutorialProfessorAlvos.CFG_TEMA),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CartaoTemaVisual(
                        titulo = "Claro",
                        escuroPreview = false,
                        icone = Icons.Default.LightMode,
                        selecionado = modoVisual == "Claro",
                        alturaMinima = alturaMinima,
                        modifier = Modifier.weight(1f),
                        aoSelecionar = { onModoVisual("Claro") }
                    )
                    CartaoTemaVisual(
                        titulo = "Escuro",
                        escuroPreview = true,
                        icone = Icons.Default.DarkMode,
                        selecionado = modoVisual == "Escuro",
                        alturaMinima = alturaMinima,
                        modifier = Modifier.weight(1f),
                        aoSelecionar = { onModoVisual("Escuro") }
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "O contraste alto pode ser usado com qualquer tema. Ligue em Acessibilidade.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // D) Sobre
        item {
            SecaoConfig("Sobre", icone = Icons.Default.Info) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = BrandNavy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Devices,
                                contentDescription = null,
                                tint = BrandYellow,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Emprestaê Jovem", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Controle de equipamentos escolares",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Manual do usuário: reabre o tutorial existente do professor.
        item {
            SecaoConfig(
                "Manual do Usuário",
                "Acesse novamente o tutorial e conheça as funcionalidades do aplicativo.",
                icone = Icons.AutoMirrored.Filled.MenuBook
            ) {
                OutlinedButton(
                    onClick = onReabrirTutorial,
                    shape = EmprestaButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = alturaMinima)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver tutorial novamente", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // D2) Termos de Uso e Política de Privacidade
        item {
            SecaoConfig("Termos e privacidade", "Leia as regras de uso e como seus dados são tratados.", icone = Icons.Default.PrivacyTip) {
                OutlinedButton(
                    onClick = { documentoLegalAberto = DocumentosLegais.termosDeUso },
                    shape = EmprestaButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = alturaMinima)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Termos de Uso", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { documentoLegalAberto = DocumentosLegais.politicaDePrivacidade },
                    shape = EmprestaButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = alturaMinima)
                ) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Política de Privacidade", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // E) Sair
        item {
            OutlinedButton(
                onClick = { confirmarSaida = true },
                shape = EmprestaButtonShape,
                modifier = Modifier.fillMaxWidth().heightIn(min = alturaMinima).alvoTutorial(TutorialProfessorAlvos.CFG_SAIR),
                border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.error),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sair da conta", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SecaoConfig(titulo: String, descricao: String? = null, icone: ImageVector? = null, conteudo: @Composable ColumnScope.() -> Unit) {
    EmprestaCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (icone != null) Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                    Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(9.dp).size(22.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                    if (descricao != null) Text(descricao, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            conteudo()
        }
    }
}

@Composable
private fun BotaoTamanhoTexto(
    rotulo: String,
    selecionado: Boolean,
    alturaMinima: Dp,
    modifier: Modifier = Modifier,
    aoSelecionar: () -> Unit
) {
    val fundo = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val textoCor = if (selecionado) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borda = if (selecionado) BorderStroke(1.5.dp, BrandYellow) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    Surface(
        color = fundo,
        shape = RoundedCornerShape(14.dp),
        border = borda,
        modifier = modifier
            .heightIn(min = alturaMinima)
            .clip(RoundedCornerShape(14.dp))
            .selectable(selected = selecionado, role = Role.RadioButton, onClick = aoSelecionar)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)) {
            Text(
                rotulo,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Medium,
                color = textoCor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CartaoTemaVisual(
    titulo: String,
    escuroPreview: Boolean,
    icone: ImageVector,
    selecionado: Boolean,
    alturaMinima: Dp,
    modifier: Modifier = Modifier,
    aoSelecionar: () -> Unit
) {
    val borda = if (selecionado) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val fundo = if (selecionado) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
    Surface(
        color = fundo,
        shape = RoundedCornerShape(16.dp),
        border = borda,
        modifier = modifier
            .heightIn(min = alturaMinima)
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selecionado, role = Role.RadioButton, onClick = aoSelecionar)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mini prévia visual do tema com identidade Emprestaê Jovem
            Surface(
                color = if (escuroPreview) DarkBackground else Color(0xFFF5F7FB),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Column(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .background(if (escuroPreview) DarkSurface else BrandNavy)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(BrandYellow))
                    }
                    Row(
                        Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (escuroPreview) DarkSurface else BrandWhite)
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (escuroPreview) Color.White.copy(alpha = 0.22f) else BrandNavy.copy(alpha = 0.16f))
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    icone,
                    contentDescription = null,
                    tint = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Medium,
                    color = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (selecionado) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/** Opção liga/desliga: a linha inteira é tocável e o leitor de tela anuncia "ligado/desligado". */
@Composable
private fun LinhaChave(
    titulo: String,
    detalhe: String,
    marcado: Boolean,
    alturaMinima: Dp,
    icone: ImageVector? = null,
    aoMudar: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = alturaMinima)
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = marcado, role = Role.Switch, onValueChange = aoMudar)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icone != null) {
            Surface(
                color = if (marcado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icone,
                        contentDescription = null,
                        tint = if (marcado) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(detalhe, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = marcado, onCheckedChange = null)
    }
}

@Composable
private fun EmprestimoCard(em: Emprestimo, equipamentos: List<Equipamento>, onAbrir: () -> Unit) {
    Card(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { Text("Empréstimo", fontWeight = FontWeight.SemiBold); Text("Solicitado em ${em.inicio}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                StatusPill("Em uso")
            }
            em.codigos.forEach { codigo ->
                val item = equipamentos.firstOrNull { it.codigo == codigo }
                Text("${item?.nome ?: "Equipamento"} • $codigo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            TextButton(onClick = onAbrir, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)) { Text("Acompanhar devolução") }
        }
    }
}

@Composable
private fun AtivoCard(em: Emprestimo, equipamentos: List<Equipamento>, onDevolver: (Emprestimo) -> Unit, onProblema: (String) -> Unit, idAlvo: String? = null) {
    val paleta = rememberPaletaProfessor()
    val codigo = em.codigos.firstOrNull().orEmpty()
    val item = equipamentos.firstOrNull { it.codigo == codigo }
    EmprestaCard(Modifier.fillMaxWidth().alvoTutorial(idAlvo)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(paleta.azul))
            Column(Modifier.weight(1f).padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Icon(iconeDoEquipamento(item?.tipo), null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(9.dp).size(22.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(item?.nome ?: "Equipamento", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("Código $codigo  •  desde ${em.inicio}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill("Em uso")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onDevolver(em) }, shape = EmprestaButtonShape, modifier = Modifier.weight(1f).heightIn(min = 46.dp)) { Text("Devolver", fontWeight = FontWeight.SemiBold) }
                    OutlinedButton(
                        onClick = { onProblema(codigo) },
                        shape = EmprestaButtonShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 46.dp)
                    ) {
                        Icon(Icons.Default.ReportProblem, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Informar problema", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val paleta = rememberPaletaProfessor()
    val cor = when (status) {
        "Disponível", "Devolvido", "Concluído" -> paleta.verde
        "Manutenção", "Em aberto" -> paleta.laranja
        "Em uso", "Com você" -> paleta.azul
        else -> MaterialTheme.colorScheme.primary
    }
    EmprestaStatusPill(text = status, cor = cor)
}

@Composable
private fun TituloSecao(titulo: String, descricao: String, modifier: Modifier = Modifier) { Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) { Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() }); Text(descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) } }

@Composable
private fun EmptyCard(titulo: String, detalhe: String, icone: ImageVector = Icons.Default.Inbox) {
    EmprestaCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp)) { Icon(icone, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(10.dp).size(24.dp)) }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { Text(titulo, fontWeight = FontWeight.SemiBold); Text(detalhe, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun EmptyActivityCard(titulo: String, detalhe: String) {
    EmprestaCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(24.dp)) {
                Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(20.dp).size(42.dp))
            }
            Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(detalhe, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun EquipmentLabelDialog(
    equipment: Equipamento,
    onDismiss: () -> Unit,
    onShare: (EquipmentLabel) -> Unit,
    onPrint: (EquipmentLabel) -> Unit
) {
    var format by remember(equipment.id) { mutableStateOf(LabelFormat.QR) }
    val generated = remember(equipment.id, equipment.codigo, equipment.nome, equipment.tipo, format) {
        runCatching { EquipmentLabelGenerator.generate(equipment, format) }
    }
    EmprestaAnimatedDialog(onDismissRequest = onDismiss) { _ ->
        // Cabeçalho com identidade visual Emprestaê Jovem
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
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = BrandYellow,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Etiqueta do equipamento",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmprestaOnHero
                    )
                    Text(
                        "${equipment.nome} · Código ${equipment.codigo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmprestaOnHero.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(BrandYellow))

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Seletor simétrico de formato
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(LabelFormat.QR to "QR Code", LabelFormat.CODE_128 to "Código 128").forEach { (fmt, rotulo) ->
                    val selecionado = format == fmt
                    Surface(
                        color = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (selecionado) 1.5.dp else 1.dp, if (selecionado) BrandYellow else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { format = fmt }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                rotulo,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selecionado) FontWeight.Bold else FontWeight.Medium,
                                color = if (selecionado) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            generated.onSuccess { label ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    androidx.compose.foundation.Image(
                        bitmap = label.bitmap.asImageBitmap(),
                        contentDescription = "Prévia da etiqueta ${equipment.codigo} em ${format.title}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .heightIn(max = 220.dp),
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                    )
                }
                Text(
                    if (format == LabelFormat.QR) "O QR identifica este item pelo seu ID interno permanente." else "O código de barras representa ${equipment.codigo}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }.onFailure { error ->
                Text(
                    error.message ?: "Não foi possível gerar esta etiqueta.",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { generated.getOrNull()?.let(onPrint) },
                    enabled = generated.isSuccess,
                    shape = EmprestaButtonShape,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Imprimir", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { generated.getOrNull()?.let(onShare) },
                    enabled = generated.isSuccess,
                    shape = EmprestaButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandYellow,
                        contentColor = BrandNavy
                    ),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Compartilhar", fontWeight = FontWeight.Bold)
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
            ) {
                Text("Fechar", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
