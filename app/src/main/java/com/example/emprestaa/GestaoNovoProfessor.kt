package com.example.emprestaa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.emprestaa.ui.theme.BrandNavy
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.EmprestaAnimatedDialog
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaFilter
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.emprestaHeroBrush

/** Perfis que a Gestão pode cadastrar pelo app (nomes iguais aos da tabela perfis). */
private val PERFIS_CADASTRO = listOf("Professor FGB", "Professor Técnico", "PAEET")

/**
 * Janela da Gestão para cadastrar uma nova conta de professor.
 * A conta é criada no servidor (Edge Function criar-usuario); aqui só se coletam os dados.
 */
@OptIn(ExperimentalLayoutApi::class)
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

    EmprestaAnimatedDialog(
        onDismissRequest = { if (!salvando) onCancelar() },
        dismissivel = !salvando
    ) { fechar ->
        // Cabeçalho com identidade visual Empresta Aê (sem verticalScroll aninhado)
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
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(24.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Novo professor", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmprestaOnHero)
                    Text("Cadastre uma nova conta de acesso.", style = MaterialTheme.typography.bodySmall, color = EmprestaOnHero.copy(alpha = 0.82f))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(BrandYellow))

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                shape = EmprestaButtonShape,
                label = { Text("E-mail (usado no login)") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                enabled = !salvando,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            OutlinedTextField(
                value = senha,
                onValueChange = { senha = it },
                modifier = Modifier.fillMaxWidth(),
                shape = EmprestaButtonShape,
                label = { Text("Senha provisória (mín. 6 caracteres)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                singleLine = true,
                enabled = !salvando,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            Text("Perfil", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PERFIS_CADASTRO.forEach { opcao ->
                    EmprestaFilter(
                        selected = perfil == opcao,
                        onClick = { if (!salvando) perfil = opcao },
                        text = opcao
                    )
                }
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
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { fechar() },
                    enabled = !salvando,
                    shape = EmprestaButtonShape,
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                ) { Text("Cancelar", fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = { onCriar(nome, email, senha, perfil) },
                    enabled = nome.isNotBlank() && email.isNotBlank() && senha.isNotEmpty() && !salvando,
                    shape = EmprestaButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = BrandNavy),
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                ) {
                    if (salvando) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BrandNavy)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("Cadastrar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
