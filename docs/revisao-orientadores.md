# Revisão dos orientadores

Comentários feitos no documento do Projeto Integrador (Google Docs), com o que foi feito ou o que ainda falta em cada um.

| # | Quem | Trecho | Comentário | Status |
|---|---|---|---|---|
| 1 | Felippe Scheidt | Capa | Tirar a capa, porque o documento segue o modelo de artigo do AVA. | ⏳ É do documento (artigo), não do repositório. Ajustar na próxima versão do artigo. |
| 2 | Felippe Scheidt | RF01 – "Administrador" | O administrador é cadastrado pelo front-end? Se for inserido direto no banco, tirar essa linha. | ✅ O admin é criado pelo *seed* (`DataSeeder`). O RF01 agora fala só do cadastro de alunos, e a senha inicial vem de `ADMIN_INITIAL_PASSWORD`. |
| 3 | Humberto Beneduzzi | RF18 – "Top 3 cursos mais acessados" | Esse item foi implementado? Atualizar. | ✅ Não foi implementado no painel administrativo, então saiu do RF18. A ordenação por popularidade existe no catálogo (RF05). |
| 4 | Felippe Scheidt | Requisitos não funcionais | Adicionar um RNF que garanta o acesso massivo (simultâneo), para justificar o termo MOOC. | ⏳ Pendente. Para virar requisito, precisa de uma meta (ex.: N usuários simultâneos com tempo de resposta abaixo de X) e de um teste de carga (k6 ou JMeter) que a comprove. |
| 5 | Felippe Scheidt | RN01 | Validar a RN01. | ✅ Confirmada no código: a inscrição exige o perfil `STUDENT` (`@PreAuthorize("hasRole('STUDENT')")`). |
| 6 | Felippe Scheidt | `inscricao.concluido` | Campo redundante, porque já existe `data_conclusao`. | ⏳ Pendente. O campo continua no esquema e no código. Para removê-lo: criar uma migration que apague a coluna e derivar a conclusão de `data_conclusao IS NOT NULL`. |
| 7 | Felippe Scheidt | `inscricao.data_conclusao` | Esse campo não deve poder ser editado. Uma RN deve garantir isso. | ✅ Criada a RN15. No código, a data só é gravada quando a inscrição passa de não concluída para concluída (`LessonProgressService`), e nenhum endpoint a altera. |
| 8 | Felippe Scheidt | `progresso_aula` | Quando essa tabela é atualizada? Considerar que o curso pode ser editado, com aulas novas adicionadas enquanto ele está público. | ⚠️ A atualização está documentada em [banco-de-dados.md](banco-de-dados.md). **Limitação conhecida:** se uma aula for adicionada depois que o aluno concluiu o curso, a conclusão não é desfeita e o certificado continua válido. Falta decidir a regra (manter a conclusão ou reabrir) e registrá-la como RN. |
| 9 | Felippe Scheidt | Certificado do curso | Explicar como o metadado é gerado e anexado ao certificado. | ✅ Explicado em [certificados.md](certificados.md). |

## Outras correções em relação ao documento original

- A numeração das seções e das regras de negócio foi refeita (antes pulava de 1.1 para 1.3, tinha duas seções 2.4 e não tinha RN09).
- A RN da senha estava cortada. Ela agora diz a regra real: mínimo de 8 caracteres, com maiúscula, minúscula e número.
- A sessão expira em **12 h** (`jwt.expiration.hours`), e não em 24 h como dizia o documento.
- O perfil fica gravado como `STUDENT`/`ADMIN` e a chave do certificado é UUID (`VARCHAR(36)`), conforme as migrations.
- Erros de digitação: `TIMESTEMP` → `TIMESTAMP` e "LURA" → "Alura" nas referências.
