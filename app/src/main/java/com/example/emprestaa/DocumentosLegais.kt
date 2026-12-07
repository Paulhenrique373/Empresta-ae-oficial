package com.example.emprestaa

import com.example.emprestaa.data.VersoesLegais

/** Um bloco de texto do documento: título, parágrafos e, se houver, uma lista de itens. */
internal data class SecaoLegal(
    val titulo: String,
    val paragrafos: List<String> = emptyList(),
    val itens: List<String> = emptyList()
)

internal data class DocumentoLegal(
    val titulo: String,
    val versao: String,
    val atualizadoEm: String,
    val resumo: String,
    val secoes: List<SecaoLegal>
)

/**
 * Texto dos documentos exibidos na janela de aceite.
 * Ao alterar o conteúdo de forma relevante, aumente a versão em VersoesLegais (data/AceiteTermos.kt):
 * todos os usuários precisarão aceitar de novo.
 */
internal object DocumentosLegais {

    val termosDeUso = DocumentoLegal(
        titulo = "Termos de Uso",
        versao = VersoesLegais.TERMOS_DE_USO,
        atualizadoEm = "02/12/2026",
        resumo = "Regras para usar o Emprestaê Jovem no empréstimo de equipamentos da escola.",
        secoes = listOf(
            SecaoLegal(
                "1. Sobre o Emprestaê Jovem",
                paragrafos = listOf(
                    "O Emprestaê Jovem é o aplicativo da escola para pedir, devolver e informar problemas em equipamentos escolares, como notebooks e tablets, usando a leitura de QR Code ou código de barras.",
                    "Ao usar o aplicativo, você declara que leu e entendeu as regras abaixo."
                )
            ),
            SecaoLegal(
                "2. Quem pode usar",
                paragrafos = listOf(
                    "O aplicativo é destinado a professores, equipe de gestão e equipe de suporte técnico que possuem uma conta criada pela escola.",
                    "A conta é pessoal e intransferível. Mantenha sua senha em sigilo e avise a administração da escola se perceber qualquer uso indevido da sua conta."
                )
            ),
            SecaoLegal(
                "3. Empréstimo e devolução",
                itens = listOf(
                    "Registre no aplicativo todo equipamento que retirar e todo equipamento que devolver.",
                    "Enquanto o empréstimo estiver em seu nome, você é a pessoa responsável pelo equipamento, conforme as normas internas da escola.",
                    "Não repasse um equipamento a outra pessoa sem antes registrar a devolução.",
                    "Devolva o equipamento nas condições e nos prazos definidos pela escola."
                )
            ),
            SecaoLegal(
                "4. Problemas e defeitos",
                paragrafos = listOf(
                    "Se um equipamento apresentar defeito, informe o problema pelo aplicativo com uma descrição verdadeira. Equipamentos com problema informado podem ser colocados em manutenção e ficar indisponíveis para novos empréstimos."
                )
            ),
            SecaoLegal(
                "5. Uso adequado",
                paragrafos = listOf("Ao usar o Emprestaê Jovem, você se compromete a não:"),
                itens = listOf(
                    "acessar ou tentar acessar a conta de outra pessoa;",
                    "informar dados falsos ou registrar empréstimos, devoluções ou problemas que não aconteceram;",
                    "tentar burlar as regras do aplicativo ou prejudicar o seu funcionamento;",
                    "usar o aplicativo para qualquer finalidade diferente da gestão dos equipamentos da escola."
                )
            ),
            SecaoLegal(
                "6. Registro das ações",
                paragrafos = listOf(
                    "As ações feitas no aplicativo (como pedir, devolver e informar problema) ficam registradas com a data, a hora e a conta responsável. Esses registros servem para o controle dos equipamentos e para a segurança do sistema."
                )
            ),
            SecaoLegal(
                "7. Disponibilidade",
                paragrafos = listOf(
                    "O aplicativo precisa de internet para funcionar e pode ficar indisponível por manutenção, falhas de conexão ou outros motivos fora do nosso controle. Buscamos manter o serviço funcionando da melhor forma possível, sem garantia de funcionamento ininterrupto."
                )
            ),
            SecaoLegal(
                "8. Regras da escola",
                paragrafos = listOf(
                    "Estes Termos não substituem as normas internas da escola sobre o uso e a guarda de equipamentos. Em caso de dúvida, vale a orientação da administração escolar."
                )
            ),
            SecaoLegal(
                "9. Alterações",
                paragrafos = listOf(
                    "Estes Termos podem ser atualizados. A versão em vigor e a data da última atualização aparecem no topo deste documento."
                )
            ),
            SecaoLegal(
                "10. Contato",
                paragrafos = listOf("Dúvidas sobre estes Termos devem ser encaminhadas à administração da escola.")
            )
        )
    )

    val politicaDePrivacidade = DocumentoLegal(
        titulo = "Política de Privacidade",
        versao = VersoesLegais.POLITICA_DE_PRIVACIDADE,
        atualizadoEm = "02/12/2026",
        resumo = "Como seus dados pessoais são usados e protegidos, conforme a LGPD.",
        secoes = listOf(
            SecaoLegal(
                "1. Quem trata os seus dados",
                paragrafos = listOf(
                    "Os dados do Emprestaê Jovem são tratados pela escola, responsável pelo aplicativo, de acordo com a Lei Geral de Proteção de Dados Pessoais (LGPD, Lei nº 13.709/2018)."
                )
            ),
            SecaoLegal(
                "2. Quais dados são usados",
                itens = listOf(
                    "Dados da conta: nome completo, e-mail e perfil de acesso (por exemplo, professor, gestão ou suporte técnico).",
                    "Empréstimos e devoluções: qual equipamento, em que data e horário, e por qual conta.",
                    "Problemas informados: descrição, data e equipamento relacionado.",
                    "Registros de auditoria: ações realizadas no sistema, com data, hora e conta responsável.",
                    "Preferências no aparelho: tema, tamanho do texto e opções de acessibilidade, guardados somente no seu celular."
                )
            ),
            SecaoLegal(
                "3. Para que usamos os dados",
                itens = listOf(
                    "identificar você e liberar o acesso adequado ao seu perfil;",
                    "controlar quem está com cada equipamento da escola;",
                    "organizar a manutenção dos equipamentos com problema;",
                    "manter a segurança do sistema e a possibilidade de auditoria;",
                    "cumprir obrigações legais e normas da escola."
                )
            ),
            SecaoLegal(
                "4. Uso da câmera",
                paragrafos = listOf(
                    "A câmera é usada apenas para ler o QR Code ou o código de barras dos equipamentos. As imagens não são gravadas nem enviadas para os servidores do aplicativo."
                )
            ),
            SecaoLegal(
                "5. Compartilhamento",
                paragrafos = listOf(
                    "Não vendemos os seus dados. Eles são acessados somente por quem precisa deles para a gestão dos equipamentos, de acordo com o perfil de cada pessoa: o professor vê os próprios empréstimos, e a gestão e o suporte veem o que precisam para a sua função.",
                    "Os dados ficam armazenados em um serviço de nuvem contratado para o funcionamento do aplicativo. Também poderão ser fornecidos a autoridades quando houver exigência legal."
                )
            ),
            SecaoLegal(
                "6. Segurança",
                paragrafos = listOf(
                    "Usamos conexão protegida, controle de acesso por conta e regras de segurança no banco de dados para que cada pessoa acesse apenas o que lhe cabe. Sua senha é tratada pelo serviço de autenticação e não fica visível para a equipe do aplicativo.",
                    "Nenhum sistema é totalmente livre de riscos. Por isso, não compartilhe sua senha e saia da conta em aparelhos que não são seus."
                )
            ),
            SecaoLegal(
                "7. Por quanto tempo guardamos",
                paragrafos = listOf(
                    "Os dados são mantidos enquanto a sua conta estiver ativa e pelo tempo necessário para o controle dos equipamentos, para a auditoria e para o cumprimento de obrigações legais."
                )
            ),
            SecaoLegal(
                "8. Seus direitos",
                paragrafos = listOf("Pela LGPD, você pode solicitar à escola:"),
                itens = listOf(
                    "confirmação de que seus dados são tratados e acesso a eles;",
                    "correção de dados incompletos ou desatualizados;",
                    "informações sobre com quem os dados são compartilhados;",
                    "eliminação ou anonimização de dados, quando a lei permitir."
                )
            ),
            SecaoLegal(
                "9. Público do aplicativo",
                paragrafos = listOf(
                    "O Emprestaê Jovem é destinado a profissionais da escola. Não é um aplicativo para uso de crianças."
                )
            ),
            SecaoLegal(
                "10. Alterações",
                paragrafos = listOf(
                    "Esta Política pode ser atualizada. A versão em vigor e a data da última atualização aparecem no topo deste documento."
                )
            ),
            SecaoLegal(
                "11. Contato",
                paragrafos = listOf(
                    "Para exercer seus direitos ou tirar dúvidas sobre o uso dos seus dados, procure a administração da escola."
                )
            )
        )
    )
}