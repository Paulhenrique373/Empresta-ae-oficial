package com.example.emprestaa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.emprestaa.ui.theme.AvailableGreen
import com.example.emprestaa.ui.theme.BrandNavy
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.DarkBar
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaCard
import com.example.emprestaa.ui.theme.EmprestaOnHero
import com.example.emprestaa.ui.theme.EmprestaSectionHeader
import com.example.emprestaa.ui.theme.EmprestaSystemBars
import com.example.emprestaa.ui.theme.LocalAltoContraste
import com.example.emprestaa.ui.theme.PendingOrange
import com.example.emprestaa.ui.theme.emprestaEhEscuro
import com.example.emprestaa.ui.theme.emprestaHeroBrush

/**
 * Tela "Detalhes do equipamento", aberta depois de escanear (ou digitar) um código.
 * Segue o mesmo padrão visual da tela Início, com dados e ícones em destaque e todas as regras de negócio preservadas.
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
        val escuro = emprestaEhEscuro()
        val alto = LocalAltoContraste.current
        val corBarraTopo = if (escuro) DarkBar else BrandNavy
        EmprestaSystemBars(iconesClarosNaStatusBar = true)

        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize()) {
                Surface(color = corBarraTopo, shadowElevation = 4.dp) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = onFechar) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = Color.White
                            )
                        }
                        Text(
                            "Detalhes do equipamento",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.semantics { heading() }
                        )
                    }
                }

                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (equipamento == null) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(emprestaHeroBrush())
                                    .padding(24.dp)
                            ) {
                                Column(
                                    Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = BrandYellow.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(22.dp),
                                        modifier = Modifier.size(80.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.SearchOff,
                                                contentDescription = null,
                                                tint = BrandYellow,
                                                modifier = Modifier.size(42.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "Equipamento não encontrado",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmprestaOnHero,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "Verifique se o código está cadastrado no sistema.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EmprestaOnHero.copy(alpha = 0.85f),
                                        textAlign = TextAlign.Center
                                    )
                                    Surface(
                                        color = Color.White.copy(alpha = 0.14f),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            "Código lido: $codigoLido",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = onFechar,
                                shape = EmprestaButtonShape,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                            ) {
                                Text("Fechar", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            val situacao = if (meuEmprestimo != null) "Com você" else equipamento.status
                            val corSituacao = when (situacao) {
                                "Disponível" -> AvailableGreen
                                "Manutenção" -> PendingOrange
                                else -> MaterialTheme.colorScheme.primary
                            }
                            val mensagemStatus = when {
                                meuEmprestimo != null -> "Este equipamento está emprestado para você."
                                equipamento.status == "Disponível" -> "Disponível para empréstimo imediato."
                                equipamento.status == "Manutenção" -> "Em manutenção. Não pode ser emprestado agora."
                                else -> "Em uso por outra pessoa. Não pode ser emprestado agora."
                            }
                            val iconeStatus = when {
                                meuEmprestimo != null -> Icons.Default.VerifiedUser
                                equipamento.status == "Disponível" -> Icons.Default.CheckCircle
                                equipamento.status == "Manutenção" -> Icons.Default.Build
                                else -> Icons.Default.Info
                            }

                            // Hero no padrão da tela Início
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(emprestaHeroBrush())
                            ) {
                                if (!alto) Canvas(Modifier.matchParentSize()) {
                                    drawCircle(color = Color.White.copy(alpha = .07f), radius = size.minDimension * .8f, center = Offset(size.width, 0f))
                                    drawCircle(color = Color.White.copy(alpha = .04f), radius = size.minDimension * .45f, center = Offset(0f, size.height))
                                }
                                Column(
                                    Modifier.fillMaxWidth().padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(
                                            color = BrandYellow.copy(alpha = if (alto) 0.25f else 0.18f),
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, BrandYellow.copy(alpha = 0.35f)),
                                            modifier = Modifier.size(56.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    iconeDoEquipamento(equipamento.tipo),
                                                    contentDescription = null,
                                                    tint = BrandYellow,
                                                    modifier = Modifier.size(30.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = EmprestaOnHero.copy(alpha = if (alto) .22f else .14f),
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, EmprestaOnHero.copy(alpha = .18f))
                                        ) {
                                            Row(
                                                Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Box(
                                                    Modifier
                                                        .size(8.dp)
                                                        .background(
                                                            when (situacao) {
                                                                "Disponível" -> Color(0xFF4ADE80)
                                                                "Manutenção" -> BrandYellow
                                                                else -> Color(0xFF93C5FD)
                                                            },
                                                            CircleShape
                                                        )
                                                )
                                                Text(
                                                    situacao,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmprestaOnHero
                                                )
                                            }
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            equipamento.nome,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmprestaOnHero
                                        )
                                        Text(
                                            mensagemStatus,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = EmprestaOnHero.copy(alpha = if (alto) 1f else .86f)
                                        )
                                    }

                                    if (meuEmprestimo != null) {
                                        Button(
                                            onClick = onDevolver,
                                            enabled = !ocupado,
                                            shape = RoundedCornerShape(15.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BrandYellow,
                                                contentColor = BrandNavy
                                            ),
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Devolver equipamento", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    } else if (podePedir) {
                                        Button(
                                            onClick = onPedir,
                                            enabled = !ocupado,
                                            shape = RoundedCornerShape(15.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BrandYellow,
                                                contentColor = BrandNavy
                                            ),
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                        ) {
                                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Pedir emprestado", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }

                            // Grade de dados grandes (estilo ResumoCard da tela Início)
                            EmprestaSectionHeader("Dados do equipamento")
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DadoGrandeCard(
                                    titulo = "Categoria",
                                    valor = equipamento.tipo,
                                    cor = MaterialTheme.colorScheme.primary,
                                    icone = Icons.Default.Category,
                                    modifier = Modifier.weight(1f)
                                )
                                DadoGrandeCard(
                                    titulo = "Patrimônio",
                                    valor = equipamento.codigo,
                                    cor = BrandNavy,
                                    icone = Icons.Default.QrCode2,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Card de situação em destaque
                            EmprestaCard(Modifier.fillMaxWidth()) {
                                Row(
                                    Modifier.fillMaxWidth().padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Surface(
                                        color = corSituacao.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(15.dp),
                                        modifier = Modifier.size(52.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                iconeStatus,
                                                contentDescription = null,
                                                tint = corSituacao,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            "Situação atual",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            situacao,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = corSituacao
                                        )
                                    }
                                    Surface(
                                        color = corSituacao.copy(alpha = 0.13f),
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, corSituacao.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            if (situacao == "Disponível") "Liberado" else if (situacao == "Com você") "Em uso" else "Indisponível",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = corSituacao,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Ações rápidas em cards grandes e preenchidos
                            EmprestaSectionHeader("Acesso rápido")
                            AcaoDetalheCard(
                                titulo = "Ver histórico",
                                subtitulo = "Consulte todos os empréstimos deste equipamento",
                                icone = Icons.Default.History,
                                cor = MaterialTheme.colorScheme.primary,
                                onClick = onHistorico
                            )
                            // Em manutenção o defeito já foi informado: não oferece "Informar problema" de novo.
                            if (equipamento.status != "Manutenção") {
                                AcaoDetalheCard(
                                    titulo = "Informar problema",
                                    subtitulo = "Registre falhas ou avarias para a manutenção",
                                    icone = Icons.Default.ReportProblem,
                                    cor = PendingOrange,
                                    onClick = onProblema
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
private fun DadoGrandeCard(
    titulo: String,
    valor: String,
    cor: Color,
    icone: ImageVector,
    modifier: Modifier = Modifier
) {
    EmprestaCard(modifier) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = cor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(25.dp))
                    }
                }
                Box(Modifier.size(width = 18.dp, height = 5.dp).background(cor.copy(alpha = 0.45f), CircleShape))
            }
            Text(
                valor,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                titulo,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AcaoDetalheCard(
    titulo: String,
    subtitulo: String,
    icone: ImageVector,
    cor: Color,
    onClick: () -> Unit
) {
    EmprestaCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = cor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(25.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = cor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
