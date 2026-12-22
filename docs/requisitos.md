# Requisitos e regras de negócio

## Escopo

Aplicação web com:

- **Autenticação:** cadastro de alunos com validação de CPF, login e logout com JWT (expira em 12 h) e senhas com hash BCrypt.
- **Perfis:** Aluno e Administrador, com controle de acesso por perfil (*roles*).
- **Cursos:** catálogo público, página de detalhes e inscrição aberta, sem inscrições duplicadas.
- **Progresso:** salvo automaticamente por aula. A aula é concluída ao assistir pelo menos 80% do vídeo, e o curso é concluído quando todas as aulas forem concluídas.
- **Certificados:** PDF com QR Code e metadados assinados (SHA-256 + RSA). Detalhes em [certificados.md](certificados.md).
- **Painel administrativo:** cursos, aulas, áreas de conhecimento, campi e solicitações de certificado.
- **Arquitetura:** API REST + SPA responsiva, com banco PostgreSQL.

## Requisitos funcionais

| Código | Descrição |
|---|---|
| RF01 | O sistema deve permitir o cadastro de alunos com nome completo, CPF, data de nascimento, e-mail e senha. O usuário Administrador não é cadastrado pela interface: ele é criado na inicialização do sistema (*seed*). |
| RF02 | O Administrador deve manter cursos com: nome, descrição, área de conhecimento, campus de origem (opcional), visibilidade, nome do professor, miniatura (*thumbnail*) e carga horária. |
| RF03 | O Administrador deve manter aulas com: título, descrição, URL do vídeo e ordem dentro do curso. |
| RF04 | O sistema deve exibir uma página pública com o catálogo de cursos visíveis. |
| RF05 | O catálogo deve ter busca por título e filtros por área de conhecimento, popularidade, data de lançamento e carga horária. |
| RF06 | O sistema deve exibir ao Aluno os cursos em que ele está inscrito. |
| RF07 | O sistema deve exibir a página de detalhes do curso: nome, descrição, professor, miniatura, carga horária e lista de aulas. |
| RF08 | O Aluno deve poder se inscrever em cursos visíveis. |
| RF09 | O sistema deve oferecer um player de vídeo para cada aula. |
| RF10 | O sistema deve marcar a aula como concluída automaticamente quando o aluno atingir 80% do tempo do vídeo. |
| RF11 | Quando todas as aulas forem concluídas, o sistema deve marcar o curso como concluído automaticamente. |
| RF12 | O sistema deve registrar a data e hora de conclusão do curso. |
| RF13 | O Aluno deve poder consultar os certificados dos cursos concluídos. |
| RF14 | O Administrador deve poder aprovar ou reprovar as solicitações de certificado quando a aprovação automática estiver desativada. |
| RF15 | O sistema deve emitir o certificado em PDF para o aluno que concluir o curso (conteúdo em [certificados.md](certificados.md)). |
| RF16 | O Aluno deve poder baixar os certificados dos cursos concluídos. |
| RF17 | O painel administrativo deve permitir cadastrar áreas de conhecimento e campi e ativar ou desativar a aprovação automática de certificados. |
| RF18 | O painel administrativo deve exibir: usuários cadastrados, certificados emitidos, solicitações pendentes e configurações da plataforma. |
| RF19 | O usuário deve poder fazer login com e-mail e senha. |
| RF20 | O usuário autenticado deve poder fazer logout. |
| RF21 | O sistema deve ter uma página inicial pública que explique o que é um MOOC e mostre um carrossel com os principais cursos. |
| RF22 | O sistema deve ter um painel do Aluno com duas seções: cursos em andamento e cursos sugeridos. |
| RF23 | O sistema deve ter uma página pública para verificar a autenticidade de um certificado pelo código ou pelo upload do PDF. |
| RF24 | O usuário deve poder criar uma nova senha por um link enviado ao seu e-mail, quando o envio de e-mails estiver configurado. |

## Requisitos não funcionais

| Código | Descrição |
|---|---|
| RNF01 | As senhas devem ser armazenadas com hash BCrypt. |
| RNF02 | O banco de dados deve ser PostgreSQL, com versionamento do esquema por migrations (Flyway). |
| RNF03 | A comunicação entre cliente e servidor deve seguir o estilo REST. |
| RNF04 | O sistema deve montar uma string canônica com os dados essenciais do certificado, calcular seu hash SHA-256 e assiná-lo com a chave privada RSA (`SHA256withRSA`, 2048 bits). |
| RNF05 | A interface deve ser responsiva para celular e computador. |

## Regras de negócio

| Código | RF | Regra |
|---|---|---|
| RN01 | RF08 | Somente usuários com perfil Aluno podem se inscrever em cursos (a API exige o perfil `STUDENT`). |
| RN02 | RF08 | O Aluno só pode se inscrever uma vez em cada curso. |
| RN03 | RF10, RF11 | O curso só é marcado como concluído depois que todas as aulas forem concluídas. |
| RN04 | RF10 | A aula é concluída ao atingir no mínimo 80% do tempo de reprodução. O servidor confere o tempo assistido e recusa a conclusão antes disso. |
| RN05 | RF13–RF16 | O certificado só é emitido para cursos 100% concluídos e com solicitação aprovada. |
| RN06 | RF15 | Cada certificado tem um código único (UUID), que não é reaproveitado. |
| RN07 | RF01 | O CPF precisa ser válido e único no sistema. |
| RN08 | RF01 | O e-mail precisa ter formato válido e ser único no sistema. |
| RN09 | RF01 | A senha deve ter no mínimo 8 caracteres, com pelo menos uma letra maiúscula, uma minúscula e um número. |
| RN10 | RF17, RF18 | O painel administrativo só é acessível ao perfil Administrador. |
| RN11 | RF10 | O progresso do curso é calculado a partir das aulas concluídas. |
| RN12 | RF15 | Os dados dos certificados emitidos são mantidos permanentemente para auditoria. |
| RN13 | RF19 | A sessão autenticada expira após 12 horas. |
| RN14 | RF12 | O sistema registra a data e hora de inscrição e de conclusão do curso. |
| RN15 | RF12 | A data de conclusão é gravada uma única vez, quando o curso é concluído, e não pode ser editada. |
| RN16 | RF09 | Os vídeos das aulas ficam no YouTube, como públicos ou não listados, e sem restrição de direitos autorais. |
| RN17 | RF11 | Aulas adicionadas depois que o Aluno concluiu o curso não desfazem a conclusão nem invalidam o certificado. |
| RN18 | RF24 | O link de nova senha vale por 30 minutos e só pode ser usado uma vez. Trocar a senha encerra as sessões abertas. |
