# Envio de e-mails

A plataforma envia e-mails por SMTP. Hoje o único é o link de recuperação de senha ("Esqueci minha senha", na tela de login).

O envio é opcional. Sem `MAIL_USERNAME` e `MAIL_PASSWORD`, o resto do sistema funciona normalmente e a tela de recuperação avisa que ela não está ativada.

## Gmail, com senha de app

A senha de app é um código de 16 letras que o Google cria só para um programa. Ela não é a senha da sua conta, e você pode apagá-la quando quiser.

1. Escolha a conta que vai aparecer como remetente. Prefira uma criada só para a plataforma. Use um Gmail pessoal: contas de escola ou empresa podem não oferecer senha de app.
2. Ative a [verificação em duas etapas](https://myaccount.google.com/signinoptions/twosv) nessa conta.
3. Abra [Senhas de app](https://myaccount.google.com/apppasswords), dê um nome (por exemplo, "Grallia") e clique em **Criar**.
4. Copie o código, que só aparece uma vez, e preencha o `.env` da raiz, sem os espaços:

   ```
   MAIL_USERNAME=suaconta@gmail.com
   MAIL_PASSWORD=abcdefghijklmnop
   ```

5. Confira se `FRONTEND_PUBLIC_URL` tem o endereço que os alunos usam. O link do e-mail é montado com ele.
6. Suba de novo e veja o log:

   ```bash
   docker compose up --build -d
   docker compose logs backend | grep E-mail
   ```

   `E-mail pronto` quer dizer que o Google aceitou a senha. `E-mail com problema` mostra o motivo da recusa.

Guarde a senha só no `.env` do servidor, que não vai para o Git. Trocar a senha da conta Google cancela as senhas de app: crie outra e atualize o `.env`.

O Gmail pessoal tem um limite de cerca de [500 e-mails por dia](https://support.google.com/mail/answer/22839).

## Outros provedores

| Variável | Padrão | Uso |
|---|---|---|
| `MAIL_HOST` | `smtp.gmail.com` | Servidor SMTP |
| `MAIL_PORT` | `587` | Porta |
| `MAIL_SSL` | `false` | Use `true` com a porta 465 |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | vazio | Login no servidor SMTP |
| `MAIL_FROM` | o mesmo de `MAIL_USERNAME` | Remetente, quando o login não é um endereço de e-mail |

A conexão é sempre criptografada. O nome do remetente é o `BRAND_NAME`. Se a senha tiver `$`, `#` ou espaços, coloque-a entre aspas simples no `.env`.

## Como funciona a recuperação de senha

- O link vale por 30 minutos e só funciona uma vez. Pedir outro cancela o anterior.
- O banco guarda só o hash do código do link.
- A tela responde igual com ou sem conta para o e-mail informado, para não revelar quem está cadastrado. Se o envio falhar, o erro aparece só no log do backend.
- Trocar a senha encerra as sessões abertas em todos os aparelhos e libera a conta bloqueada por excesso de tentativas.
- São aceitos até 3 pedidos por e-mail e 30 por IP a cada hora.
- O administrador também pode usar a recuperação, desde que a conta dele tenha um e-mail que receba mensagens. O endereço criado na instalação não recebe.
