# Módulos do backend

O backend é uma única aplicação, com um único banco, e está sendo dividido em módulos por assunto. Cada módulo é um pacote em `ifpr.edu.br.mooc`, com `@ApplicationModule` no `package-info.java`. A divisão é feita um módulo por vez. O que ainda não foi dividido continua nos pacotes por tipo (`controller`, `service`, `repository`...).

| Módulo | Responsável por | Pode usar | Estado |
|---|---|---|---|
| `certificados` | Solicitação, assinatura, PDF e verificação | `aprendizagem`, `catalogo`, `usuarios` | Pronto |
| `aprendizagem` | Inscrição, progresso e conclusão | `catalogo`, `usuarios` | Pronto |
| `catalogo` | Cursos, aulas, áreas e campi | `usuarios` | Pronto |
| `usuarios` | Contas, login e perfis | Nenhum | A fazer |
| `notificacoes` | E-mails | Só reage a eventos | A fazer |

## Regras

- Um módulo só pode usar as classes que estão na raiz do pacote do outro. Os subpacotes (`service`, `repository`...) são internos.
- Não pode haver círculo: se `certificados` usa `aprendizagem`, `aprendizagem` não usa `certificados`.
- Para avisar um módulo que não pode usar, publique um evento.

O teste `ModulesTest` confere as regras com o [Spring Modulith](https://docs.spring.io/spring-modulith/reference/2.1/verification.html) e falha se alguma for quebrada. O Modulith só enxerga os pacotes que já são módulos. Por isso, um segundo teste garante que o resto do código não use os módulos prontos.

## Inscrições vistas de fora

- **Outros módulos** consultam as inscrições por `EnrollmentLookup`. Só `aprendizagem` altera uma inscrição.
- **O catálogo** mostra a inscrição e o progresso do aluno em cada curso, mas não pode usar `aprendizagem`. Por isso, ele define a interface `CourseEnrollments`, e `aprendizagem` a implementa.
- **Ao excluir uma aula**, `LessonService` publica `LessonDeletedEvent`, e `aprendizagem` apaga o progresso dela na mesma transação.
- **Na lista por popularidade**, `aprendizagem` informa o número de inscritos, e `CourseService` ordena os cursos na memória. Isso serve para centenas de cursos. Com milhares, vale guardar o número de inscritos na tabela `curso`.

Os outros módulos consultam os cursos por `CourseLookup`. Só `catalogo` altera um curso.

O `ModulesTest` não enxerga consultas SQL. Um módulo não deve ler a tabela de outro em uma consulta nativa.

## Conclusão do curso e certificado

Ao concluir um curso, `LessonProgressService` publica `CourseCompletedEvent`, e o módulo `certificados` abre a solicitação. Isso acontece na mesma transação: se a solicitação falhar, a conclusão também é desfeita.

A lista de cursos concluídos com o status do certificado também fica em `certificados`, mas mantém o endereço `/enrollments/courses-with-certificate-status`.
