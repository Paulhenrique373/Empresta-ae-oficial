package com.example.emprestaa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.emprestaa.ui.theme.AvailableGreen
import com.example.emprestaa.ui.theme.EmprestaCard
import com.example.emprestaa.ui.theme.PendingOrange

/**
 * Tela "Detalhes do equipamento", aberta depois de escanear (ou digitar) um código.
 * Só mostra dados reais do equipamento e mantém as mesmas ações de antes:
 * pedir emprestado, devolver e informar problema. "Ver histórico" abre a aba Atividade filtrada pelo código.
 */
@Composable
internal fun DetalhesEquipamentoDialog(
    codigoLido: String,
    equipamento: Equipamento?,
    meuEmprestimo: Emprestimo?,
    podePedir: Boolean,
    ocupado: Boolean,
    onFechar: () -> Unit,
    onPedir: () -> Unit,
    onDevolver: () -> Unit,
    onProblema: () -> Unit,
    onHistorico: () -> Unit
) {
    Dialog(onDismissRequest = onFechar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize()) {
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                    Row(
                        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onFechar) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            "Detalhes do equipamento",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (equipamento == null) {
                            EmprestaCard(Modifier.fillMaxWidth()) {
                                Column(
                                    Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    IconeGrande(Icons.Default.SearchOff)
                                    Text("Equipamento não encontrado", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    Text("Verifique se o código está cadastrado no sistema.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                    Text("Código lido: $codigoLido", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            OutlinedButton(onClick = onFechar, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Fechar") }
                        } else {
                            val situacao = if (meuEmprestimo != null) "Com você" else equipamento.status
                            EmprestaCard(Modifier.fillMaxWidth()) {
                                Column(
                                    Modifier.fillMaxWidth().padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    IconeGrande(Icons.Default.Devices)
                                    Text(equipamento.nome, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                    Text(equipamento.codigo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    SituacaoChip(situacao)
                                }
                            }
                            EmprestaCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Informações", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                                    LinhaInfo("Categoria", equipamento.tipo)
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    LinhaInfo("Patrimônio / código", equipamento.codigo)
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    LinhaInfo("Situação", situacao)
                                }
                            }
                            Text(
                                when {
                                    meuEmprestimo != null -> "Este equipamento está emprestado para você."
                                    equipamento.status == "Disponível" -> "Disponível para empréstimo."
                                    equipamento.status == "Manutenção" -> "Em manutenção. Não pode ser emprestado agora."
                                    else -> "Em uso por outra pessoa. Não pode ser emprestado agora."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (meuEmprestimo != null) {
                                Button(onClick = onDevolver, enabled = !ocupado, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                    Text("Devolver equipamento", fontWeight = FontWeight.SemiBold)
                                }
                            } else if (podePedir) {
                                Button(onClick = onPedir, enabled = !ocupado, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                    Text("Pedir emprestado", fontWeight = FontWeight.SemiBold)
                                }
                            }
                            OutlinedButton(onClick = onHistorico, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                Icon(Icons.Default.History, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Ver histórico", fontWeight = FontWeight.SemiBold)
                            }
                            // Em manutenção o defeito já foi informado: não oferece "Informar problema" de novo.
                            if (equipamento.status != "Manutenção") {
                                OutlinedButton(onClick = onProblema, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                    Icon(Icons.Default.ReportProblem, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Informar problema", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconeGrande(icone: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(24.dp)) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(22.dp).size(54.dp))
    }
}

@Composable
private fun LinhaInfo(rotulo: String, valor: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SituacaoChip(texto: String) {
    val cor = when (texto) {
        "Disponível" -> AvailableGreen
        "Manutenção" -> PendingOrange
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(color = cor.copy(alpha = .13f), shape = RoundedCornerShape(50), border = BorderStroke(1.dp, cor.copy(alpha = .45f))) {
        Text(texto, Modifier.padding(horizontal = 14.dp, vertical = 6.dp), color = cor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}