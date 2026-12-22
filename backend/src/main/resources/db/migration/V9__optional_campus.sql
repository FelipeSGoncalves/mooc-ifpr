-- Campus opcional: nem toda instituição tem campi. Cursos e certificados existentes não mudam

ALTER TABLE curso ALTER COLUMN campus_id DROP NOT NULL;
ALTER TABLE certificado ALTER COLUMN nome_campus DROP NOT NULL;
