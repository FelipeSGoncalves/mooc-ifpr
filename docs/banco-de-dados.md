# Banco de dados

O esquema é criado e versionado pelo Flyway (`backend/src/main/resources/db/migration`). As migrations são a fonte oficial: esta página resume o modelo.

## Tabelas

| Tabela | Finalidade |
|---|---|
| `usuario` | Usuários do sistema (Aluno ou Administrador) |
| `campus` | Campi de origem dos cursos |
| `area_conhecimento` | Áreas de conhecimento usadas para classificar os cursos |
| `curso` | Cursos oferecidos |
| `aula` | Aulas de cada curso |
| `inscricao` | Vínculo entre aluno e curso, com o status de conclusão |
| `progresso_aula` | Progresso do aluno em cada aula |
| `solicitacao_certificado` | Pedido de emissão de certificado e seu status |
| `certificado` | Dados congelados do certificado emitido, com hash e assinatura |

## Detalhes

### usuario
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador |
| nome_completo | VARCHAR(100) | NOT NULL | Nome completo |
| cpf | VARCHAR(11) | NOT NULL, UNIQUE | CPF, só números |
| data_nascimento | DATE | NOT NULL | Data de nascimento |
| email | VARCHAR(70) | NOT NULL, UNIQUE | E-mail de login |
| senha | VARCHAR(255) | NOT NULL | Hash BCrypt |
| tipo_usuario | VARCHAR(20) | `STUDENT` ou `ADMIN` | Perfil |
| ativo | BOOLEAN | DEFAULT TRUE | Exclusão lógica |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

### curso
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador do curso |
| nome | VARCHAR(100) | NOT NULL | Nome |
| descricao | TEXT | NOT NULL | O que é ensinado |
| area_conhecimento_id | BIGINT | FK → area_conhecimento | Área |
| campus_id | BIGINT | FK → campus | Campus de origem |
| nome_professor | VARCHAR(100) | NOT NULL | Professor |
| miniatura | VARCHAR(255) | | Caminho da imagem de capa (opcional desde a V3) |
| carga_horaria | INTEGER | NOT NULL | Horas |
| visivel | BOOLEAN | DEFAULT FALSE | Se aparece no catálogo |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

### area_conhecimento e campus
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador |
| nome | VARCHAR(100) | NOT NULL, UNIQUE | Nome |
| visivel | BOOLEAN | DEFAULT FALSE | Se aparece nos filtros |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

### aula
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador |
| curso_id | BIGINT | FK → curso | Curso da aula |
| titulo | VARCHAR(100) | NOT NULL | Título |
| descricao | TEXT | NOT NULL | Resumo |
| miniatura | VARCHAR(255) | | Imagem de capa |
| url_video | VARCHAR(255) | NOT NULL | Link do YouTube |
| ordem_aula | INT | NOT NULL | Posição no curso |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

### inscricao
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador |
| usuario_id | BIGINT | FK → usuario | Aluno |
| curso_id | BIGINT | FK → curso | Curso |
| concluido | BOOLEAN | DEFAULT FALSE | Curso concluído |
| data_inscricao | TIMESTAMP | DEFAULT now | Data da inscrição |
| data_conclusao | TIMESTAMP | NULL | Gravada uma vez, na conclusão (RN15) |

### progresso_aula
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador |
| inscricao_id | BIGINT | FK → inscricao | Inscrição |
| aula_id | BIGINT | FK → aula | Aula |
| concluido | BOOLEAN | DEFAULT FALSE | Aula concluída |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

O registro é criado na primeira vez que o aluno envia progresso de uma aula e atualizado quando ela é concluída.

### solicitacao_certificado
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | VARCHAR(36) | PK | Código da solicitação |
| inscricao_id | BIGINT | FK → inscricao | Inscrição concluída |
| status | VARCHAR(20) | `analise`, `aprovado`, `reprovado` | Situação |
| motivo_reprovacao | TEXT | | Justificativa quando reprovado |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

### certificado
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | VARCHAR(36) | PK | Código único do certificado (usado no QR Code) |
| inscricao_id | BIGINT | FK → inscricao | Aluno e curso |
| nome_aluno, cpf_aluno, nome_curso, carga_horaria, nome_campus, data_conclusao | | NOT NULL | Dados no momento da emissão |
| hash_documento | VARCHAR(500) | NOT NULL | SHA-256 da string canônica |
| assinatura_digital | VARCHAR(500) | NOT NULL | Assinatura RSA do hash |
| criado_em | TIMESTAMP | DEFAULT now | Data de emissão |

As colunas acima já consideram as migrations V1 a V7. A chave pública saiu da tabela na V7 e fica só no servidor. Na dúvida, prevalece o SQL.
