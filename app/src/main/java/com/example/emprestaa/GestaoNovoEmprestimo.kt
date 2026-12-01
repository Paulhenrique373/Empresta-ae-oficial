package com.example.emprestaa

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.emprestaa.data.OpcaoEmprestimo
import com.example.emprestaa.data.normalizarTexto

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

    AlertDialog(
        onDismissRequest = { if (!salvando) onFechar() },
        title = {
            Text(
                when (passo) {
                    0 -> "Quem vai usar? (1 de 2)"
                    1 -> "Qual equipamento? (2 de 2)"
                    else -> "Confirmar empréstimo"
                }
            )
        },
        text = {
            if (passo == 2 && professor != null && equipamento != null) {
                Text("Emprestar ${equipamento.titulo} (${equipamento.apoio}) para ${professor.titulo}?")
            } else {
                val lista = if (passo == 0) professores else equipamentos
                val termo = normalizarTexto(busca.trim())
                val filtrada = if (termo.isBlank()) lista else lista.filter {
                    normalizarTexto("${it.titulo} ${it.apoio}").contains(termo)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = busca,
                        onValueChange = { busca = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (passo == 0) "Buscar professor" else "Buscar equipamento ou etiqueta") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true
                    )
                    if (filtrada.isEmpty()) {
                        Text(
                            when {
                                lista.isEmpty() && passo == 0 -> "Nenhuma conta de professor ativa encontrada."
                                lista.isEmpty() -> "Nenhum equipamento livre no momento."
                                else -> "Nada encontrado com essa busca."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(Modifier.heightIn(max = 300.dp)) {
                            items(filtrada, key = { it.id }) { opcao ->
                                Column(
                                    Modifier.fillMaxWidth()
                                        .clickable(onClickLabel = "Escolher ${opcao.titulo}") {
                                            busca = ""
                                            if (passo == 0) professorId = opcao.id else equipamentoId = opcao.id
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(opcao.titulo, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Text(opcao.apoio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (passo == 2 && professor != null && equipamento != null) {
                Button(onClick = { onConfirmar(professor, equipamento) }, enabled = !salvando) {
                    Text(if (salvando) "Registrando…" else "Emprestar")
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !salvando,
                onClick = {
                    busca = ""
                    when (passo) {
                        0 -> onFechar()
                        1 -> professorId = null
                        else -> equipamentoId = null
                    }
                },
                colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())
            ) { Text(if (passo == 0) "Cancelar" else "Voltar") }
        }
    )
}