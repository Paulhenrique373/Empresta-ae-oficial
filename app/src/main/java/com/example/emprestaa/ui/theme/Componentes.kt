package com.example.emprestaa.ui.theme

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay

/** Componentes reutilizáveis da identidade institucional do Emprestaê. */

val EmprestaButtonShape = RoundedCornerShape(14.dp)
val EmprestaCardShape = RoundedCornerShape(20.dp)

/** Texto sobre o cartão de destaque (hero): sempre branco, que passa de 9:1 nos fundos usados. */
val EmprestaOnHero = Color.White

/** true quando o esquema de cores ativo é escuro (inclui alto contraste escuro). */
@Composable
fun emprestaEhEscuro(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Cores das barras superiores: azul-marinho no tema claro, azul-noite no tema escuro. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun emprestaTopBarColors(): TopAppBarColors {
    val escuro = emprestaEhEscuro()
    val container = if (escuro) DarkBar else MaterialTheme.colorScheme.primary
    val conteudo = if (escuro) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
    return TopAppBarDefaults.topAppBarColors(
        containerColor = container,
        scrolledContainerColor = container,
        titleContentColor = conteudo,
        actionIconContentColor = conteudo,
        navigationIconContentColor = conteudo
    )
}

/** Cores padrão dos itens da barra inferior (professor e Gestão): selecionado em destaque, os outros discretos. */
@Composable
fun emprestaNavItemColors(): NavigationBarItemColors = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
)

/**
 * Ajusta os ícones das barras do sistema ao tema do app (e não ao tema do aparelho).
 * [iconesClarosNaStatusBar] = true quando o fundo atrás da barra de status é escuro.
 */
@Composable
fun EmprestaSystemBars(iconesClarosNaStatusBar: Boolean, iconesClarosNaNavegacao: Boolean? = null) {
    val view = LocalView.current
    val navegacaoClara = iconesClarosNaNavegacao ?: emprestaEhEscuro()
    if (!view.isInEditMode) {
        SideEffect {
            var contexto = view.context
            while (contexto is ContextWrapper && contexto !is Activity) contexto = contexto.baseContext
            val janela = (contexto as? Activity)?.window
            if (janela != null) {
                val controle = WindowCompat.getInsetsController(janela, view)
                controle.isAppearanceLightStatusBars = !iconesClarosNaStatusBar
                controle.isAppearanceLightNavigationBars = !navegacaoClara
            }
        }
    }
}

/** Fundo do cartão de destaque da tela inicial. No alto contraste vira cor chapada. */
@Composable
fun emprestaHeroBrush(): Brush {
    val escuro = emprestaEhEscuro()
    val alto = LocalAltoContraste.current
    return when {
        alto && escuro -> SolidColor(Color(0xFF244D7A))
        alto -> SolidColor(Color(0xFF06234A))
        escuro -> Brush.linearGradient(listOf(Color(0xFF1C426E), Color(0xFF12304F)))
        else -> Brush.linearGradient(listOf(BrandNavy, Color(0xFF184A85)))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmprestaCard(
    modifier: Modifier = Modifier,
    shape: Shape = EmprestaCardShape,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val alto = LocalAltoContraste.current
    val escuro = emprestaEhEscuro()
    val container = if (!alto && !escuro) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surface
    val cores = CardDefaults.cardColors(containerColor = container)
    val borda = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val elevacao = CardDefaults.cardElevation(defaultElevation = if (alto) 0.dp else 2.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = cores, border = borda, elevation = elevacao) { content() }
    } else {
        Card(modifier = modifier, shape = shape, colors = cores, border = borda, elevation = elevacao) { content() }
    }
}

@Composable
fun EmprestaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = EmprestaButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (leadingIcon != null) {
            androidx.compose.material3.Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun EmprestaHighlightButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = EmprestaButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        )
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
fun EmprestaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = singleLine,
        shape = EmprestaButtonShape,
        label = { Text(label) },
        placeholder = placeholder?.let { hint -> ({ Text(hint) }) },
        leadingIcon = leadingIcon?.let { icon ->
            { androidx.compose.material3.Icon(imageVector = icon, contentDescription = null) }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun EmprestaFilter(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        label = { Text(text) },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun EmprestaIconTile(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = containerColor) {
        Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun EmprestaSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailingContent != null) trailingContent()
    }
}

@Composable
fun EmprestaStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Indicador de estado em formato de pílula, com ponto de cor e texto. No alto contraste ganha contorno. */
@Composable
fun EmprestaStatusPill(text: String, cor: Color, modifier: Modifier = Modifier) {
    val alto = LocalAltoContraste.current
    Surface(
        modifier = modifier,
        color = cor.copy(alpha = if (alto) .10f else .14f),
        shape = RoundedCornerShape(50),
        border = if (alto) BorderStroke(1.dp, cor) else null
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.size(7.dp).background(cor, CircleShape))
            Text(
                text = text,
                color = cor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

/** Título de seção com a marca amarela da identidade. */
@Composable
fun EmprestaSectionHeader(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier.semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(width = 4.dp, height = 18.dp).background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(2.dp)))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Título da barra superior: símbolo do app + título + subtítulo. Usa a cor de conteúdo da própria barra. */
@Composable
fun EmprestaTopBarTitle(titulo: String, subtitulo: String? = null) {
    val conteudo = LocalContentColor.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = conteudo.copy(alpha = .14f), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.Devices, contentDescription = null, tint = conteudo, modifier = Modifier.padding(8.dp).size(22.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() }
            )
            if (subtitulo != null) {
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.labelSmall,
                    color = conteudo.copy(alpha = if (LocalAltoContraste.current) 1f else .82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Diálogo próprio do app, com entrada (fade + zoom elástico + subida) e saída (fade + zoom + descida).
 * O conteúdo recebe [fechar]: chame-o em vez de apagar o estado direto, para a animação de saída tocar.
 * [onDismissRequest] só é chamado quando a animação de saída termina.
 */
@Composable
fun EmprestaAnimatedDialog(
    onDismissRequest: () -> Unit,
    dismissivel: Boolean = true,
    content: @Composable ColumnScope.(fechar: () -> Unit) -> Unit
) {
    val estado = remember { MutableTransitionState(false).apply { targetState = true } }
    val aoFechar by rememberUpdatedState(onDismissRequest)
    LaunchedEffect(estado.currentState, estado.targetState) {
        if (!estado.currentState && !estado.targetState) aoFechar()
    }
    val fechar: () -> Unit = { estado.targetState = false }
    Dialog(
        onDismissRequest = { if (dismissivel) fechar() },
        properties = DialogProperties(
            dismissOnBackPress = dismissivel,
            dismissOnClickOutside = dismissivel,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
            AnimatedVisibility(
                visibleState = estado,
                enter = fadeIn(tween(180)) +
                        scaleIn(initialScale = .86f, animationSpec = spring(dampingRatio = .7f, stiffness = 380f)) +
                        slideInVertically(tween(280)) { it / 6 },
                exit = fadeOut(tween(150)) +
                        scaleOut(targetScale = .92f, animationSpec = tween(150)) +
                        slideOutVertically(tween(190)) { it / 8 }
            ) {
                Surface(
                    modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 12.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.verticalScroll(rememberScrollState())) { content(fechar) }
                }
            }
        }
    }
}

/** Topo colorido dos diálogos: ícone que "salta" ao abrir, com um anel pulsando atrás. */
@Composable
fun EmprestaDialogHeader(
    icone: ImageVector,
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    cor: Color = MaterialTheme.colorScheme.primary
) {
    val escala = remember { Animatable(.35f) }
    LaunchedEffect(Unit) { escala.animateTo(1f, spring(dampingRatio = .45f, stiffness = 260f)) }
    val pulso = rememberInfiniteTransition(label = "pulso")
    val anel by pulso.animateFloat(
        initialValue = 1f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(1700, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "anel"
    )
    val brilho by pulso.animateFloat(
        initialValue = .35f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1700, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "brilho"
    )
    val alto = LocalAltoContraste.current
    val fundoCabecalho = if (alto) {
        SolidColor(cor.copy(alpha = .12f))
    } else {
        Brush.verticalGradient(listOf(cor.copy(alpha = .16f), cor.copy(alpha = .04f)))
    }
    Column(
        modifier.fillMaxWidth().background(fundoCabecalho).padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(64.dp).graphicsLayer { scaleX = anel; scaleY = anel; alpha = brilho }.background(cor, CircleShape))
            Surface(
                modifier = Modifier.size(62.dp).graphicsLayer { scaleX = escala.value; scaleY = escala.value },
                shape = CircleShape,
                color = cor.copy(alpha = .18f),
                border = BorderStroke(1.dp, cor.copy(alpha = .28f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(30.dp))
                }
            }
        }
        Text(
            titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitulo != null) {
            Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

/**
 * Faz o conteúdo surgir deslizando de baixo para cima, com atraso proporcional ao [indice] (efeito escalonado).
 * O espaço do conteúdo já fica reservado desde o início, então a lista não "pula" enquanto anima.
 */
@Composable
fun EmprestaEntrada(indice: Int = 0, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val progresso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(90L + indice * 70L)
        progresso.animateTo(1f, tween(380, easing = LinearOutSlowInEasing))
    }
    Box(modifier.graphicsLayer { alpha = progresso.value; translationY = (1f - progresso.value) * 48.dp.toPx() }) { content() }
}
