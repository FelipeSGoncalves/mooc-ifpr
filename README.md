# Grallia

Plataforma web de cursos online abertos e gratuitos (MOOC), com emissão de **certificados digitais assinados com RSA** e verificação pública de autenticidade.

O nome vem da gralha-azul, ave símbolo do Paraná. O projeto nasceu como MOOC IFPR, Projeto Integrador do curso de Tecnologia em Análise e Desenvolvimento de Sistemas (IFPR Foz do Iguaçu, 2025).

## Funcionalidades

- Cadastro e login de alunos (validação de CPF, senha com BCrypt, autenticação JWT)
- Recuperação de senha por e-mail (Gmail com senha de app ou outro servidor SMTP)
- Catálogo público de cursos com busca e filtros por área, campus e carga horária
- Player de aulas (vídeos do YouTube) com progresso salvo automaticamente: a aula conta como concluída ao assistir 80% do vídeo
- Conclusão automática do curso e solicitação de certificado
- Painel administrativo: cursos, aulas, áreas de conhecimento, campi e aprovação de certificados (manual ou automática)
- Certificado em PDF com QR Code, hash SHA-256 e assinatura digital RSA nos metadados
- Página pública de verificação de certificado, por código ou por upload do PDF

## Stack

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 4.1, Spring Security, JWT, Flyway, iText |
| Banco | PostgreSQL |
| Frontend | Next.js 15, React 19, TypeScript, Tailwind CSS, Ant Design |
| Criptografia | SHA-256, RSA 2048 bits (`SHA256withRSA`), BCrypt |

## Estrutura

```
mooc-ifpr/
├── backend/            API REST (Spring Boot)
├── frontend/           Interface web (Next.js)
├── docs/               Documentação do projeto
└── docker-compose.yml  Sobe banco, backend e frontend
```

## Como rodar

### Com Docker (recomendado)

```bash
cp .env.example .env
# edite o .env: defina DB_PASSWORD, JWT_SECRET (openssl rand -base64 48) e ADMIN_INITIAL_PASSWORD
docker compose up --build
```

- Frontend: http://localhost:3000
- API: http://localhost:8080/mooc

Na primeira execução, o Flyway cria as tabelas e é criado o administrador, com o e-mail e a senha definidos em `ADMIN_INITIAL_EMAIL` (padrão `admin@grallia.local`) e `ADMIN_INITIAL_PASSWORD`. Se já existe um administrador, nada muda. Para criar também um aluno de teste em desenvolvimento (`estudante@grallia.local`, senha `senha`), use `SEED_TEST_STUDENT=true`. Com a opção desligada, um aluno de teste que ainda tenha essa senha é desativado ao iniciar.

O login usa um cookie `httpOnly`, então abra o site pelo mesmo endereço definido em `FRONTEND_PUBLIC_URL`, com o frontend e a API no mesmo IP ou domínio (em subdomínios diferentes, defina `COOKIE_DOMAIN`). São aceitas até 10 tentativas de login por conta e 100 por IP a cada 15 minutos.

> O volume `keys` guarda o par de chaves RSA. Se ele for apagado, novas chaves são geradas e os certificados já emitidos deixam de ser validados pelo PDF. Faça backup dele.

### Sem Docker

Instruções separadas em [`backend/README.md`](backend/README.md) e [`frontend/README.md`](frontend/README.md). As configurações do backend são lidas de variáveis de ambiente (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `SERVER_BASE_URL`, `FRONTEND_BASE_URL`, `UPLOADS_PATH`, `KEYS_PATH`, `ADMIN_INITIAL_EMAIL`, `ADMIN_INITIAL_PASSWORD`, `SEED_TEST_STUDENT`, `COOKIE_DOMAIN`, `FORWARD_HEADERS_STRATEGY`, `BRAND_NAME`, `BRAND_DESCRIPTION`, `BRAND_IMAGES_PATH`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_SSL`, `MAIL_FROM`). No frontend, use `NEXT_PUBLIC_API_URL` no arquivo `.env`.

## Documentação

- [Requisitos e regras de negócio](docs/requisitos.md)
- [Banco de dados](docs/banco-de-dados.md)
- [Certificados digitais: geração e verificação](docs/certificados.md)
- [Módulos do backend](docs/modulos.md)
- [Marca: como trocar nome e logo](docs/marca.md)
- [Envio de e-mails: Gmail e outros provedores](docs/email.md)
- [Revisão dos orientadores: pontos e status](docs/revisao-orientadores.md)

## Autores

- Artur Henrique Bernardo
- Felipe da Silva Gonçalves
- Matheus Laurentino Alves Barbosa Vieira

**Orientadores:** Prof. Felippe Alex Scheidt e Profª. Juliana Hoffmann Quinonez Benacchio

Este repositório une os antigos [`MathLaurentino/mooc-backend`](https://github.com/MathLaurentino/mooc-backend) e [`FelipeSGoncalves/mooc-frontend`](https://github.com/FelipeSGoncalves/mooc-frontend), mantendo o histórico de commits dos dois.

## Licença

Copyright (C) 2025 Artur Henrique Bernardo, Felipe da Silva Gonçalves e Matheus Laurentino Alves Barbosa Vieira

Distribuído sob a [GNU Affero General Public License v3.0](LICENSE) (AGPL-3.0). Você pode usar, modificar e distribuir o sistema. Se distribuir uma versão modificada ou oferecê-la pela rede, precisa disponibilizar o código dela sob a mesma licença.
