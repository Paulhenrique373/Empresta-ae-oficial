package com.example.emprestaa.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emprestaa.BuildConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.Json
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Usuário já pronto para a tela: perfis em texto e quantidade de empréstimos ativos. */
data class ProfessorItem(
    val id: String,
    val nome: String,
    val ativo: Boolean,
    val perfis: List<String>,
    val emprestimosAtivos: Int
) {
    /** Mesmo critério do painel: perfis "Professor FGB" e "Professor Técnico". */
    val ehProfessor: Boolean
        get() = perfis.any { normalizarTexto(it).startsWith("professor") }
}

data class GestaoProfessoresUiState(
    val carregando: Boolean = true,
    val atualizando: Boolean = false,
    val itens: List<ProfessorItem> = emptyList(),
    val erro: String? = null,
    val salvando: Boolean = false,
    /** Erro mostrado dentro da janela aberta (editar nome). */
    val erroSalvar: String? = null,
    /** Mensagem de sucesso/aviso mostrada uma vez (snackbar). */
    val aviso: String? = null
)

@Serializable
internal data class UsuarioAtivoPatch(val ativo: Boolean)

@Serializable
internal data class UsuarioNomePatch(
    @SerialName("nome_completo")
    val nome: String
)

@Serializable
internal data class IdUsuarioRow(
    @SerialName("id_usuario")
    val id: String? = null
)

/**
 * Leitura e alteração de usuários feitas pela Gestão.
 * A RLS do Supabase continua valendo: se a conta não puder alterar, nenhuma linha volta e o app avisa.
 */
class GestaoProfessoresRepository {

    private val client
        get() = SupabaseProvider.client

    suspend fun listar(): List<ProfessorItem> = coroutineScope {
        val usuarios = async {
            client
                .from("usuarios")
                .select(Columns.raw("id_usuario,nome_completo,ativo,usuario_perfil(perfis(nome_perfil))"))
                .decodeList<UsuarioAdminRow>()
        }
        // Se a conta não conseguir ler os empréstimos, a lista de usuários continua aparecendo (contagem 0).
        val ativos = async {
            try {
                client
                    .from("emprestimos")
                    .select(Columns.raw("id_usuario")) {
                        filter { eq("status", "Ativo") }
                    }
                    .decodeList<IdUsuarioRow>()
                    .mapNotNull { it.id }
                    .groupingBy { it }
                    .eachCount()
            } catch (erro: CancellationException) {
                throw erro
            } catch (erro: Throwable) {
                emptyMap<String, Int>()
            }
        }
        val contagem = ativos.await()
        usuarios.await()
            .map { u ->
                ProfessorItem(
                    id = u.id,
                    nome = u.nome,
                    ativo = u.ativo,
                    perfis = u.perfis.map { it.perfil.nome },
                    emprestimosAtivos = contagem[u.id] ?: 0
                )
            }
            .sortedBy { normalizarTexto(it.nome) }
    }

    /**
     * Cria a conta chamando a Edge Function "criar-usuario" que já está publicada no Supabase
     * (ação "criar"). A chave service_role fica só no servidor; o app envia o token da Gestão logada.
     */
    suspend fun criar(nome: String, email: String, senha: String, perfil: String) {
        val token = client.auth.currentAccessTokenOrNull()
            ?: throw IllegalStateException("Sessão expirada. Entre novamente na sua conta.")
        val corpo = buildJsonObject {
            put("acao", JsonPrimitive("criar"))
            put("nome_completo", JsonPrimitive(nome))
            put("email", JsonPrimitive(email))
            put("senha", JsonPrimitive(senha))
            put("perfil", JsonPrimitive(perfil))
        }.toString()
        val http = HttpClient(OkHttp)
        try {
            val resposta = http.post("${BuildConfig.SUPABASE_URL.trimEnd('/')}/functions/v1/criar-usuario") {
                header("Authorization", "Bearer $token")
                header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                contentType(ContentType.Application.Json)
                setBody(corpo)
            }
            if (!resposta.status.isSuccess()) {
                val texto = resposta.bodyAsText()
                val mensagem = runCatching {
                    val json = Json.parseToJsonElement(texto).jsonObject
                    (json["erro"] ?: json["error"])?.jsonPrimitive?.contentOrNull
                }.getOrNull()
                throw IllegalStateException(
                    mensagem ?: "Não foi possível cadastrar (código ${resposta.status.value}). Confira se a função criar-usuario foi publicada."
                )
            }
        } finally {
            http.close()
        }
    }

    suspend fun alterarAtivo(id: String, ativo: Boolean) {
        val alteradas = client
            .from("usuarios")
            .update(UsuarioAtivoPatch(ativo)) {
                select(Columns.raw("id_usuario"))
                filter { eq("id_usuario", id) }
            }
            .decodeList<IdUsuarioRow>()
        check(alteradas.isNotEmpty()) { "Sua conta não tem permissão para alterar este usuário." }
    }

    suspend fun alterarNome(id: String, nome: String) {
        val alteradas = client
            .from("usuarios")
            .update(UsuarioNomePatch(nome)) {
                select(Columns.raw("id_usuario"))
                filter { eq("id_usuario", id) }
            }
            .decodeList<IdUsuarioRow>()
        check(alteradas.isNotEmpty()) { "Sua conta não tem permissão para alterar este usuário." }
    }
}

private fun mensagemProfessores(erro: Throwable): String {
    val texto = (erro.message ?: "").lowercase()
    return when {
        "row-level security" in texto || "permission denied" in texto ->
            "Sua conta não tem permissão para fazer esta alteração."
        else -> traduzirErro(erro)
    }
}

/**
 * Tela de professores e usuários da Gestão: lista, busca, filtros, editar nome e ativar/desativar conta.
 * Antes de gravar, confirma no servidor (usuario_e_gestao) que a conta é da Gestão.
 */
class GestaoProfessoresViewModel(
    private val repository: GestaoProfessoresRepository = GestaoProfessoresRepository(),
    private val gestao: GestaoRepository = GestaoRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(GestaoProfessoresUiState())
    val state = _state.asStateFlow()
    private var trabalho: Job? = null

    /** silencioso = true é a atualização automática: não mostra carregamento nem erro. */
    fun carregar(silencioso: Boolean = false) {
        if (silencioso && (trabalho?.isActive == true || _state.value.salvando)) return
        if (!silencioso) trabalho?.cancel()
        trabalho = viewModelScope.launch {
            if (!silencioso) {
                val atual = _state.value
                _state.value = atual.copy(carregando = atual.itens.isEmpty(), atualizando = atual.itens.isNotEmpty(), erro = null)
            }
            runCatching { repository.listar() }
                .onSuccess { _state.value = _state.value.copy(carregando = false, atualizando = false, itens = it, erro = null) }
                .onFailure { erro ->
                    if (erro is CancellationException) throw erro
                    if (!silencioso) _state.value = _state.value.copy(carregando = false, atualizando = false, erro = mensagemProfessores(erro))
                }
        }
    }

    /** Ativa ou desativa a conta. A Gestão não pode desativar a própria conta. */
    fun alterarAtivo(item: ProfessorItem, ativo: Boolean, usuarioLogadoId: String) {
        if (_state.value.salvando) return
        if (!ativo && item.id == usuarioLogadoId) {
            _state.value = _state.value.copy(aviso = "Você não pode desativar a sua própria conta.")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(salvando = true)
            runCatching {
                check(gestao.usuarioEGestao()) { "Esta conta não tem permissão de Gestão." }
                repository.alterarAtivo(item.id, ativo)
                repository.listar()
            }.onSuccess { lista ->
                _state.value = _state.value.copy(
                    itens = lista,
                    salvando = false,
                    erro = null,
                    aviso = if (ativo) "Conta ativada." else "Conta desativada."
                )
            }.onFailure { erro ->
                if (erro is CancellationException) throw erro
                _state.value = _state.value.copy(salvando = false, aviso = mensagemProfessores(erro))
            }
        }
    }

    /** Altera o nome completo. Chama onSucesso quando terminar. */
    fun renomear(item: ProfessorItem, nome: String, onSucesso: () -> Unit) {
        if (_state.value.salvando) return
        val novo = nome.trim()
        if (novo.isBlank()) {
            _state.value = _state.value.copy(erroSalvar = "Informe o nome completo.")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(salvando = true, erroSalvar = null)
            runCatching {
                check(gestao.usuarioEGestao()) { "Esta conta não tem permissão de Gestão." }
                repository.alterarNome(item.id, novo)
                repository.listar()
            }.onSuccess { lista ->
                _state.value = _state.value.copy(itens = lista, salvando = false, erro = null, aviso = "Nome atualizado.")
                onSucesso()
            }.onFailure { erro ->
                if (erro is CancellationException) throw erro
                _state.value = _state.value.copy(salvando = false, erroSalvar = mensagemProfessores(erro))
            }
        }
    }

    /** Cadastra um novo professor (ou PAEET). Chama onSucesso quando a conta for criada. */
    fun criar(nome: String, email: String, senha: String, perfil: String, onSucesso: () -> Unit) {
        if (_state.value.salvando) return
        val n = nome.trim()
        val e = email.trim().lowercase()
        val erroCampos = when {
            n.length < 3 -> "Informe o nome completo."
            !e.contains("@") || !e.substringAfter("@").contains(".") -> "Informe um e-mail válido, com @."
            senha.length < 6 -> "A senha precisa ter pelo menos 6 caracteres."
            else -> null
        }
        if (erroCampos != null) {
            _state.value = _state.value.copy(erroSalvar = erroCampos)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(salvando = true, erroSalvar = null)
            runCatching {
                check(gestao.usuarioEGestao()) { "Esta conta não tem permissão de Gestão." }
                repository.criar(n, e, senha, perfil)
                repository.listar()
            }.onSuccess { lista ->
                _state.value = _state.value.copy(itens = lista, salvando = false, erro = null, aviso = "Conta de $n criada.")
                onSucesso()
            }.onFailure { erro ->
                if (erro is CancellationException) throw erro
                _state.value = _state.value.copy(salvando = false, erroSalvar = mensagemProfessores(erro))
            }
        }
    }

    fun limparErroSalvar() { _state.value = _state.value.copy(erroSalvar = null) }
    fun consumirAviso() { _state.value = _state.value.copy(aviso = null) }
}