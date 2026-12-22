-- Tempo assistido, unicidade de inscrição/progresso/solicitação e configuração de aprovação automática

-- ============================================
-- 1. Tempo assistido
-- ============================================
ALTER TABLE aula
ADD COLUMN duracao_segundos INTEGER NULL CHECK (duracao_segundos > 0);

ALTER TABLE progresso_aula
ADD COLUMN segundos_assistidos INTEGER NOT NULL DEFAULT 0,
ADD COLUMN ultimo_registro_em TIMESTAMP NULL,
ADD COLUMN assistida_em TIMESTAMP NULL;

COMMENT ON COLUMN aula.duracao_segundos IS 'Duração do vídeo. Nula até um administrador salvar a aula com o vídeo carregado';
COMMENT ON COLUMN progresso_aula.assistida_em IS 'Quando o aluno atingiu 80% do vídeo. Libera marcar a aula como concluída';

-- Aulas concluídas antes desta regra continuam valendo
UPDATE progresso_aula
SET assistida_em = COALESCE(atualizado_em, criado_em, CURRENT_TIMESTAMP)
WHERE concluido;

-- ============================================
-- 2. Inscrições repetidas do mesmo aluno no mesmo curso
-- ============================================
-- Fica a que tem certificado, depois a concluída, depois a mais antiga. As outras são unidas a ela.
CREATE TEMPORARY TABLE inscricao_repetida ON COMMIT DROP AS
SELECT id, mantida_id
FROM (
    SELECT i.id,
           FIRST_VALUE(i.id) OVER (
               PARTITION BY i.usuario_id, i.curso_id
               ORDER BY EXISTS (SELECT 1 FROM certificado c WHERE c.inscricao_id = i.id) DESC,
                        COALESCE(i.concluido, FALSE) DESC,
                        i.id
           ) AS mantida_id
    FROM inscricao i
) ordenada
WHERE id <> mantida_id;

UPDATE progresso_aula p SET inscricao_id = r.mantida_id FROM inscricao_repetida r WHERE p.inscricao_id = r.id;
UPDATE solicitacao_certificado s SET inscricao_id = r.mantida_id FROM inscricao_repetida r WHERE s.inscricao_id = r.id;
UPDATE certificado c SET inscricao_id = r.mantida_id FROM inscricao_repetida r WHERE c.inscricao_id = r.id;
DELETE FROM inscricao i USING inscricao_repetida r WHERE i.id = r.id;

-- Progresso repetido: fica o concluído, depois o mais antigo
DELETE FROM progresso_aula p
USING (
    SELECT id, ROW_NUMBER() OVER (
        PARTITION BY inscricao_id, aula_id ORDER BY COALESCE(concluido, FALSE) DESC, id
    ) AS posicao
    FROM progresso_aula
) o
WHERE p.id = o.id AND o.posicao > 1;

-- Solicitação repetida: fica a aprovada, depois a em análise, depois a reprovada
DELETE FROM solicitacao_certificado s
USING (
    SELECT id, ROW_NUMBER() OVER (
        PARTITION BY inscricao_id
        ORDER BY CASE status WHEN 'aprovado' THEN 1 WHEN 'analise' THEN 2 ELSE 3 END, criado_em, id
    ) AS posicao
    FROM solicitacao_certificado
) o
WHERE s.id = o.id AND o.posicao > 1;

ALTER TABLE inscricao ADD CONSTRAINT uk_inscricao_usuario_curso UNIQUE (usuario_id, curso_id);
ALTER TABLE progresso_aula ADD CONSTRAINT uk_progresso_inscricao_aula UNIQUE (inscricao_id, aula_id);
ALTER TABLE solicitacao_certificado ADD CONSTRAINT uk_solicitacao_inscricao UNIQUE (inscricao_id);

-- ============================================
-- 3. Aprovação automática de certificados (linha única)
-- ============================================
CREATE TABLE configuracao_certificado (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    aprovacao_automatica BOOLEAN NOT NULL DEFAULT FALSE,
    ativada_em TIMESTAMP NULL,
    desativada_em TIMESTAMP NULL
);

INSERT INTO configuracao_certificado (id) VALUES (1);
