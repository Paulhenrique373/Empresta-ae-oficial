package com.example.emprestaa.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Componentes visuais compartilhados pelas telas de Gestão (mesma linguagem visual da tela do professor). */

enum class TomGestao { AZUL, VERDE, LARANJA, VERMELHO, CINZA }

/** Cor de cada tom, legível nos temas claro e escuro. */
@Composable
fun corDoTom(tom: TomGestao): Color {
    val escuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return when (tom) {
        TomGestao.AZUL -> if (escuro) Color(0xFF7FB2F0) else Color(0xFF2F6DB5)
        TomGestao.VERDE -> if (escuro) Color(0xFF4CC38A) else Color(0xFF287653)
        TomGestao.LARANJA -> if (escuro) Color(0xFFFFC247) else Color(0xFF956500)
        TomGestao.VERMELHO -> if (escuro) Color(0xFFFF8A80) else Color(0xFFB3261E)
        TomGestao.CINZA -> if (escuro) Color(0xFFB7C7D8) else Color(0xFF60758D)
    }
}

/** Escolhe ícone e cor de um indicador pelo texto do rótulo (usado nos relatórios). */
fun estiloIndicador(rotulo: String): Pair<ImageVector, TomGestao> {
    val r = rotulo.lowercase()
    return when {
        "dispon" in r -> Icons.Default.CheckCircle to TomGestao.VERDE
        "manuten" in r -> Icons.Default.Build to TomGestao.LARANJA
        "pendent" in r -> Icons.Default.Warning to TomGestao.VERMELHO
        "resolvid" in r || "devolvid" in r -> Icons.Default.CheckCircle to TomGestao.VERDE
        "an\u00e1lise" in r || "analise" in r -> Icons.Default.Build to TomGestao.LARANJA
        "ativo" in r || "uso" in r || "empr\u00e9stimo" in r -> Icons.Default.SwapHoriz to TomGestao.AZUL
        "total" in r -> Icons.Default.History to TomGestao.AZUL
        "ocorr" in r || "problema" in r -> Icons.Default.Warning to TomGestao.LARANJA
        "equipamento" in r -> Icons.Default.Devices to TomGestao.CINZA
        else -> Icons.Default.Info to TomGestao.CINZA
    }
}

/** Cartão de destaque no topo de cada tela: azul institucional com o número principal. */
@Composable
fun GestaoHero(
    titulo: String,
    valor: String,
    legenda: String,
    icone: ImageVector,
    modifier: Modifier = Modifier,
    detalhe: String? = null
) {
    val azulEscuro = Color(0xFF0B2D5B)
    val azulClaro = Color(0xFF1F5AA6)
    val amarelo = Color(0xFFF4B400)
    Card(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {
            contentDescription = "$titulo: $valor $legenda" + (detalhe?.let { ". $it" } ?: "")
        },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = azulEscuro),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(Modifier.background(Brush.linearGradient(listOf(azulEscuro, azulClaro)))) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = .14f)) {
                        Icon(icone, contentDescription = null, tint = amarelo, modifier = Modifier.padding(9.dp).size(22.dp))
                    }
                    Text(titulo, color = Color.White.copy(alpha = .92f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(valor, color = Color.White, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                    Text(
                        legenda,
                        color = Color.White.copy(alpha = .88f),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
                if (detalhe != null) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .18f)))
                    Text(detalhe, color = Color.White.copy(alpha = .9f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** Indicador com ícone colorido, número grande e rótulo. */
@Composable
fun GestaoIndicador(
    valor: Int,
    rotulo: String,
    icone: ImageVector,
    tom: TomGestao,
    modifier: Modifier = Modifier
) {
    val cor = corDoTom(tom)
    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$rotulo: $valor" },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(11.dp), color = cor.copy(alpha = .14f)) {
                Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.padding(8.dp).size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(valor.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(rotulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Duas colunas de indicadores; se a lista for ímpar, a última linha deixa um espaço vazio. */
@Composable
fun GestaoGradeIndicadores(itens: List<Triple<String, Int, Pair<ImageVector, TomGestao>>>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        itens.chunked(2).forEach { linha ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                linha.forEach { (rotulo, valor, estilo) ->
                    GestaoIndicador(valor, rotulo, estilo.first, estilo.second, Modifier.weight(1f).fillMaxHeight())
                }
                if (linha.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Cartão de item de lista com faixa lateral na cor da situação. */
@Composable
fun GestaoCartaoItem(
    cor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(cor))
            Box(Modifier.weight(1f)) { content() }
        }
    }
}

/** Selo de situação: bolinha colorida + texto, em fundo suave. */
@Composable
fun GestaoSelo(text: String, cor: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = cor.copy(alpha = .14f)) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(cor))
            Text(text, color = cor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
