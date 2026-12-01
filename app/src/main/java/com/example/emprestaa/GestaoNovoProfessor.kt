package com.example.emprestaa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/** Perfis que a Gestão pode cadastrar pelo app (nomes iguais aos da tabela perfis). */
private val PERFIS_CADASTRO = listOf("Professor FGB", "Professor Técnico", "PAEET")

/**
 * Janela da Gestão para cadastrar uma nova conta de professor.
 * A conta é criada no servidor (Edge Function criar-usuario); aqui só se coletam os dados.
 */
@Composable
internal fun NovoProfessorDialog(
    salvando: Boolean,
    erro: String?,
    onCriar: (nome: String, email: String, senha: String, perfil: String) -> Unit,
    onCancelar: () -> Unit
) {
    var nome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    var perfil by rememberSaveable { mutableStateOf(PERFIS_CADASTRO.first()) }

    AlertDialog(
        onDismissRequest = { if (!salvando) onCancelar() },
        title = { Text("Novo professor") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome completo") },
                    singleLine = true,
                    enabled = !salvando,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("E-mail (usado no login)") },
                    singleLine = true,
                    enabled = !salvando,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    value = senha,
                    onValueChange = { senha = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Senha provisória (mín. 6 caracteres)") },
                    singleLine = true,
                    enabled = !salvando,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                Text("Perfil", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PERFIS_CADASTRO.forEach { opcao ->
                    FilterChip(
                        selected = perfil == opcao,
                        onClick = { if (!salvando) perfil = opcao },
                        label = { Text(opcao) }
                    )
                }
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
                onClick = { onCriar(nome, email, senha, perfil) },
                enabled = nome.isNotBlank() && email.isNotBlank() && senha.isNotEmpty() && !salvando,
                colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())
            ) {
                if (salvando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Cadastrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !salvando, colors = ButtonDefaults.textButtonColors(contentColor = corBotaoTexto())) { Text("Cancelar") }
        }
    )
}