package com.example.emprestaa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Explicação curta de uma tela: um título e uma lista de frases simples. */
internal data class AjudaDaTela(val titulo: String, val itens: List<String>)

/** Texto da lâmpada de cada tela do professor. Só explica como a tela funciona. */
internal fun ajudaDaTela(aba: String): AjudaDaTela? = when (aba) {
    "Início" -> AjudaDaTela(
        "Como funciona o Início",
        listOf(
            "Aqui você vê o resumo: a saudação, quantos notebooks, tablets e equipamentos livres existem.",
            "O botão Escanear e pedir equipamento abre a câmera para ler a etiqueta do equipamento.",
            "Em Seus empréstimos aparecem os equipamentos que estão com você agora.",
            "Em cada um, toque em Devolver para entregar ou em Informar problema se ele estiver com defeito.",
            "Para atualizar, puxe a tela para baixo."
        )
    )
    "Pedir" -> AjudaDaTela(
        "Como funciona o Pedir",
        listOf(
            "Toque em Escanear equipamento e aponte a câmera para o QR Code ou código de barras da etiqueta.",
            "Sem câmera? Digite o código da etiqueta e toque em Buscar equipamento.",
            "Depois de ler, abre uma janela com o nome, o código e a situação do equipamento.",
            "Se estiver disponível, toque em Pedir emprestado. Se estiver com você, aparece Devolver.",
            "Em Com você agora ficam os equipamentos que você já pegou, para devolver ou informar problema rápido."
        )
    )
    "Atividade" -> AjudaDaTela(
        "Como funciona a Atividade",
        listOf(
            "Aqui fica o seu histórico: os empréstimos em aberto e os já devolvidos, do mais recente para o mais antigo.",
            "Use a busca para achar um equipamento pelo código.",
            "Use os filtros Todos, Em aberto e Concluídos para organizar a lista.",
            "Toque em um empréstimo para ver os detalhes.",
            "Mais abaixo aparecem os problemas que você informou."
        )
    )
    else -> null
}

/** Janela aberta pela lâmpada do topo. Fecha em Entendi, tocando fora ou pelo voltar do celular. */
@Composable
internal fun DialogoAjudaTela(aba: String, onFechar: () -> Unit) {
    val ajuda = ajudaDaTela(aba) ?: return
    AlertDialog(
        onDismissRequest = onFechar,
        icon = { Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(ajuda.titulo, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                ajuda.itens.forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = { TextButton(onClick = onFechar) { Text("Entendi") } }
    )
}