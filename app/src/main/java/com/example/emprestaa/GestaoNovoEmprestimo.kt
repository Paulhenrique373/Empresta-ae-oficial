package com.example.emprestaa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.emprestaa.data.OpcaoEmprestimo
import com.example.emprestaa.data.normalizarTexto
import com.example.emprestaa.ui.theme.BrandNavy
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.EmprestaAnimatedDialog
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.emprestaHeroBrush

/**
 * Janela da Gestão para emprestar um equipamento livre em nome de um professor.
 * Três passos: escolher o professor, escolher o equipamento, confirmar.
 */
@Composable
internal fun NovoEmprestimoDialog(
    professores: List<OpcaoEmprestimo>,
    equipamentos: List<OpcaoEmprestimo>,
    salvando: Boolean,
    onConfirmar: (OpcaoEmprestimo, OpcaoEmprestimo) -> Unit,
    onFechar: () -> Unit
) {
    var professorId by rememberSaveable { mutableStateOf<String?>(null) }
    var equipamentoId by rememberSaveable { mutableStateOf<String?>(null) }
    var busca by rememberSaveable { mutableStateOf("") }

    val professor = professorId?.let { id -> professores.firstOrNull { it.id == id } }
    val equipamento = equipamentoId?.let { id -> equipamentos.firstOrNull { it.id == id } }
    val passo = when {
        professor == null -> 0
        equipamento == null -> 1
        else -> 2
    }

    EmprestaAnimatedDialog(
        onDismissRequest = { if (!salvando) onFechar() },
        dismissivel = !salvando
    ) { fechar ->
        // Cabeçalho com identidade visual Empresta Aê
        Box(
            Modifier
                .fillMaxWidth()
                .background(emprestaHeroBrush())
                .padding(horizontal = 22.dp, vertical = 20.dp)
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
                            when (passo) {
                                0 -> Icons.Default.Person
                                1 -> Icons.Default.Devices
                                else -> Icons.Default.CheckCircle
                            },
                            contentDescription = null,
                            tint = BrandYellow,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = BrandYellow,
                        shape = CircleShape
                    ) {
                        Text(
                            when (passo) {
                                0 -> "Passo 1 de 2"
                                1 -> "Passo 2 de 2"
                                else -> "Confirmação"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        when (passo) {
                            0 -> "Quem vai usar?"
                            1 -> "Qual equipamento?"
                            else -> "Confirmar empréstimo"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmprestaOnHero
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(BrandYellow))

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (passo == 2 && professor != null && equipamento != null) {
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
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Professor", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(professor.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (professor.apoio.isNotBlank()) {
                                Text(professor.apoio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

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
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Devices, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(21.dp))
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Equipamento", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(equipamento.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (equipamento.apoio.isNotBlank()) {
                                Text(equipamento.apoio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        enabled = !salvando,
                        onClick = {
                            busca = ""
                            equipamentoId = null
                        },
                        shape = EmprestaButtonShape,
                        modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                    ) {
                        Text("Voltar", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onConfirmar(professor, equipamento) },
                        enabled = !salvando,
                        shape = EmprestaButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = BrandNavy),
                        modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                    ) {
                        if (salvando) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BrandNavy)
                            Spacer(Modifier.width(8.dp))
                        } else {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(if (salvando) "Registrando…" else "Emprestar", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                val lista = if (passo == 0) professores else equipamentos
                val termo = normalizarTexto(busca.trim())
                val filtrada = if (termo.isBlank()) lista else lista.filter {
                    normalizarTexto("${it.titulo} ${it.apoio}").contains(termo)
                }

                OutlinedTextField(
                    value = busca,
                    onValueChange = { busca = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = EmprestaButtonShape,
                    label = { Text(if (passo == 0) "Buscar professor" else "Buscar equipamento ou etiqueta") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )

                if (filtrada.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            when {
                                lista.isEmpty() && passo == 0 -> "Nenhuma conta de professor ativa encontrada."
                                lista.isEmpty() -> "Nenhum equipamento livre no momento."
                                else -> "Nada encontrado com essa busca."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filtrada.forEach { opcao ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClickLabel = "Escolher ${opcao.titulo}") {
                                        busca = ""
                                        if (passo == 0) professorId = opcao.id else equipamentoId = opcao.id
                                    }
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(11.dp),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                if (passo == 0) Icons.Default.Person else iconeDoEquipamento(opcao.apoio),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(opcao.titulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                        Text(opcao.apoio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                }

                OutlinedButton(
                    enabled = !salvando,
                    onClick = {
                        busca = ""
                        if (passo == 0) fechar() else professorId = null
                    },
                    shape = EmprestaButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (passo == 0) "Cancelar" else "Voltar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
