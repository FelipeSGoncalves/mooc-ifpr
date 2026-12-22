# Certificados digitais

O certificado precisa provar duas coisas: que foi emitido pela plataforma (**autenticidade**) e que os dados não foram alterados depois da emissão (**integridade**). Para isso, o sistema usa um hash SHA-256 e uma assinatura digital RSA.

## Chaves

- Na primeira execução, o backend gera um par de chaves **RSA de 2048 bits** e o grava em `KEYS_PATH` (`private_key.pem` e `public_key.pem`). Nas execuções seguintes, ele carrega esse mesmo par (`CryptographyService`).
- A chave privada nunca sai do servidor. A pública é usada só para verificar a assinatura.
- **Faça backup da pasta de chaves.** Se ela se perder, um novo par é gerado e os PDFs já emitidos deixam de passar na verificação por arquivo.

## Emissão

1. O aluno conclui todas as aulas. O sistema marca a inscrição como concluída, grava `data_conclusao` e abre uma **solicitação de certificado**.
2. A solicitação é aprovada automaticamente ou por um administrador, conforme a configuração (RF14 e RF17).
3. O backend monta a **string canônica**, juntando os dados com `|` em ordem fixa:
   ```
   nome_aluno|cpf|nome_curso|carga_horaria|nome_campus|data_conclusao
   ```
   Sem campus, a posição dele fica vazia (`...|40||22/12/2026`).
4. Calcula o **SHA-256** dessa string (resultado em Base64).
5. **Assina** o hash com a chave privada (`SHA256withRSA`).
6. Grava os dados, o hash e a assinatura na tabela `certificado`, com um código único (UUID).
7. Gera o PDF (`PdfGeneratorService`, iText) sobre o modelo `certificado-template.pdf`, com o nome e o símbolo da [marca configurada](marca.md).

## O que vai no PDF

**Visível na página:** nome do aluno, CPF, curso, carga horária, data de conclusão, campus (se o curso tiver) e um **QR Code** que leva à página de verificação com o código do certificado.

**Metadados do documento:** gravados no dicionário *Info* do PDF, em campos personalizados (`PdfDocumentInfo.setMoreInfo`). Eles não aparecem na página, mas podem ser vistos em *Propriedades do documento* do leitor de PDF:

| Chave | Conteúdo |
|---|---|
| CertificateId | Código único |
| StudentName, StudentCpf | Aluno |
| CourseName, Workload, CampusName | Curso. `CampusName` só existe se o curso tiver campus |
| CompletionDate | Data de conclusão |
| Algorithm | `SHA256withRSA` |
| Hash | SHA-256 da string canônica |
| Signature | Assinatura RSA do hash |

## Verificação

A página pública (RF23) oferece duas formas de verificar:

- **Por código** (digitado ou lido pelo QR Code): o sistema procura o certificado no banco e mostra os dados registrados. Assim, quem verifica compara o que está no papel com o que a instituição emitiu.
- **Por upload do PDF** (`CertificateValidationService`):
  1. lê os metadados do arquivo;
  2. remonta a string canônica e recalcula o SHA-256;
  3. confere se o hash recalculado é igual ao gravado;
  4. verifica a assinatura com a chave pública.

  Se alguém editar qualquer dado no PDF, o hash muda e a assinatura não confere mais. Sem a chave privada, não dá para gerar uma assinatura nova que seja válida.
