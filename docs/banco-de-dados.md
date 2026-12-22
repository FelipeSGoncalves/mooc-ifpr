# Banco de dados

O esquema é criado e versionado pelo Flyway (`backend/src/main/resources/db/migration`). As migrations são a fonte oficial: esta página resume o modelo.

## Tabelas

| Tabela | Finalidade |
|---|---|
| `usuario` | Usuários do sistema (Aluno ou Administrador) |
| `recuperacao_senha` | Pedido de nova senha em aberto, um por usuário |
| `campus` | Campi de origem dos cursos |
| `area_conhecimento` | Áreas de conhecimento usadas para classificar os cursos |
| `curso` | Cursos oferecidos |
| `aula` | Aulas de cada curso |
| `inscricao` | Vínculo entre aluno e curso, com o status de conclusão |
| `progresso_aula` | Progresso do aluno em cada aula |
| `solicitacao_certificado` | Pedido de emissão de certificado e seu status |
| `certificado` | Dados congelados do certificado emitido, com hash e assinatura |
| `configuracao_certificado` | Liga ou desliga a aprovação automática |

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
| senha_alterada_em | TIMESTAMPTZ | NULL | Última recuperação de senha. Sessões anteriores não valem |
| tipo_usuario | VARCHAR(20) | `STUDENT` ou `ADMIN` | Perfil |
| ativo | BOOLEAN | DEFAULT TRUE | Exclusão lógica |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

### recuperacao_senha
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| usuario_id | BIGINT | PK, FK → usuario | Um pedido por usuário |
| token_hash | VARCHAR(64) | NOT NULL, UNIQUE | SHA-256 do código do link |
| expira_em | TIMESTAMPTZ | NOT NULL | Validade, de 30 minutos |

### curso
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador do curso |
| nome | VARCHAR(100) | NOT NULL | Nome |
| descricao | TEXT | NOT NULL | O que é ensinado |
| area_conhecimento_id | BIGINT | FK → area_conhecimento | Área |
| campus_id | BIGINT | FK → campus, NULL | Campus de origem (opcional desde a V9) |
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
| duracao_segundos | INTEGER | NULL | Duração do vídeo, lida pela prévia quando o administrador salva a aula |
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

O par `usuario_id` e `curso_id` é único (RN02).

### progresso_aula
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | BIGSERIAL | PK | Identificador |
| inscricao_id | BIGINT | FK → inscricao | Inscrição |
| aula_id | BIGINT | FK → aula | Aula |
| concluido | BOOLEAN | DEFAULT FALSE | Aula concluída |
| segundos_assistidos | INTEGER | NOT NULL, DEFAULT 0 | Tempo assistido aceito pelo servidor |
| ultimo_registro_em | TIMESTAMP | NULL | Último envio do player |
| assistida_em | TIMESTAMP | NULL | Quando o aluno atingiu 80% do vídeo |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

`inscricao_id` e `aula_id` são únicos em conjunto. O registro é criado quando o aluno dá o primeiro play e atualizado a cada 15 segundos de vídeo. O servidor só aceita o tempo que poderia ter passado desde o último envio (até a velocidade 2x) e conclui a aula aos 80%.

Se a aula não tem `duracao_segundos`, o servidor usa a duração informada pelo player do aluno, que é menos confiável. Salvar a aula no painel registra a duração.

### solicitacao_certificado
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | VARCHAR(36) | PK | Código da solicitação |
| inscricao_id | BIGINT | FK → inscricao, UNIQUE | Inscrição concluída |
| status | VARCHAR(20) | `analise`, `aprovado`, `reprovado` | Situação |
| motivo_reprovacao | TEXT | | Justificativa quando reprovado |
| criado_em / atualizado_em | TIMESTAMP | | Auditoria |

### certificado
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | VARCHAR(36) | PK | Código único do certificado (usado no QR Code) |
| inscricao_id | BIGINT | FK → inscricao | Aluno e curso |
| nome_aluno, cpf_aluno, nome_curso, carga_horaria, data_conclusao | | NOT NULL | Dados no momento da emissão |
| nome_campus | VARCHAR(255) | NULL | Campus no momento da emissão. Nulo se o curso não tinha campus |
| hash_documento | VARCHAR(500) | NOT NULL | SHA-256 da string canônica |
| assinatura_digital | VARCHAR(500) | NOT NULL | Assinatura RSA do hash |
| criado_em | TIMESTAMP | DEFAULT now | Data de emissão |

### configuracao_certificado
| Campo | Tipo | Restrições | Descrição |
|---|---|---|---|
| id | INTEGER | PK, sempre 1 | Linha única |
| aprovacao_automatica | BOOLEAN | NOT NULL, DEFAULT FALSE | Aprova as solicitações sem passar pelo administrador |
| ativada_em / desativada_em | TIMESTAMP | NULL | Última mudança |

As colunas acima já consideram as migrations V1 a V10. A chave pública saiu da tabela na V7 e fica só no servidor. Na dúvida, prevalece o SQL.
