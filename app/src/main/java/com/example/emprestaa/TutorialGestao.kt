package com.example.emprestaa

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SwapHoriz

/** Alvos independentes para o tutorial da Gestão. */
object TutorialGestaoAlvos {
    const val PAINEL = "gestao_painel_titulo"
    const val VISAO_GERAL = "gestao_visao_geral"
    const val EQUIPAMENTOS = "gestao_nav_equipamentos"
    const val EMPRESTIMOS = "gestao_nav_emprestimos"
    const val PROFESSORES = "gestao_menu_professores"
    const val RELATORIOS = "gestao_nav_relatorios"
}

val LocalTutorialGestaoAlvos = compositionLocalOf<TutorialAlvos?> { null }

@Composable
fun Modifier.alvoTutorialGestao(id: String?): Modifier {
    val alvos = LocalTutorialGestaoAlvos.current
    return if (id.isNullOrBlank() || alvos == null) this else then(tutorialAlvo(alvos, id))
}

private data class EtapaTutorialGestao(val tela: String, val passo: PassoTutorial)

/** Seis passos curtos que apontam apenas para as áreas existentes da Gestão. */
private fun etapasTutorialGestao(): List<EtapaTutorialGestao> = listOf(
    EtapaTutorialGestao(
        "painel",
        PassoTutorial(
            "Bem-vindo à Gestão",
            "Este painel reúne as rotinas administrativas do Emprestaê Jovem. Em poucos passos, você verá onde ficam as principais áreas.",
            Icons.Default.Home,
            alvo = TutorialGestaoAlvos.PAINEL
        )
    ),
    EtapaTutorialGestao(
        "painel",
        PassoTutorial(
            "Visão geral",
            "Consulte a disponibilidade do inventário, os empréstimos ativos e as ocorrências. Os indicadores são atualizados enquanto o painel está aberto.",
            Icons.Default.BarChart,
            alvo = TutorialGestaoAlvos.VISAO_GERAL
        )
    ),
    EtapaTutorialGestao(
        "equipamentos",
        PassoTutorial(
            "Equipamentos",
            "Consulte e atualize o inventário de notebooks e tablets. Edição e etiquetas dos equipamentos ficam nesta área.",
            Icons.Default.Devices,
            alvo = TutorialGestaoAlvos.EQUIPAMENTOS
        )
    ),
    EtapaTutorialGestao(
        "emprestimos",
        PassoTutorial(
            "Empréstimos",
            "Acompanhe os empréstimos e as devoluções registradas. Os filtros ajudam a localizar os registros.",
            Icons.Default.SwapHoriz,
            alvo = TutorialGestaoAlvos.EMPRESTIMOS
        )
    ),
    EtapaTutorialGestao(
        "painel",
        PassoTutorial(
            "Professores e ocorrências",
            "Ocorrências reúne os problemas informados pelos professores. Para gerenciar professores e usuários, abra o menu no topo.",
            Icons.Default.Group,
            alvo = TutorialGestaoAlvos.PROFESSORES
        )
    ),
    EtapaTutorialGestao(
        "relatorios",
        PassoTutorial(
            "Relatórios e histórico",
            "Relatórios resume equipamentos, empréstimos e ocorrências. O histórico administrativo fica em Histórico e auditoria, no menu superior.",
            Icons.Default.History,
            alvo = TutorialGestaoAlvos.RELATORIOS
        )
    )
)

@Composable
fun TutorialGestaoHost(
    alvos: TutorialAlvos,
    onIrParaTela: (String) -> Unit,
    onFinalizar: () -> Unit
) {
    val etapas = remember { etapasTutorialGestao() }
    val passos = remember(etapas) { etapas.map { it.passo } }
    TutorialOverlay(
        titulo = "Tutorial da Gestão",
        passos = passos,
        alvos = alvos,
        onPassoMudou = { passo -> etapas.firstOrNull { it.passo.titulo == passo.titulo }?.let { onIrParaTela(it.tela) } },
        onEncerrar = onFinalizar
    )
}
