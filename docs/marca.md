# Marca da plataforma

O nome padrão é **Grallia**, de gralha-azul, a ave símbolo do Paraná.

A marca fica nestes pontos:

| O quê | Onde |
|---|---|
| Nome e descrição | `BRAND_NAME` e `BRAND_DESCRIPTION`, no `.env` da raiz |
| Símbolo (site, ícone da aba e certificado) | `frontend/public/marca/simbolo.png`, quadrado, de preferência com 512 × 512 px |
| Imagem dos cursos sem foto | `frontend/public/marca/capa-padrao.jpg`, 1280 × 720 px |
| Cores, cantos e sombras do site | `frontend/src/app/variaveis.css` |
| Moldura do certificado | `backend/src/main/resources/templates/certificado-template.pdf` |

Para trocar, edite o `.env`, substitua as imagens mantendo os nomes dos arquivos e rode `docker compose up --build -d`. O nome entra no site durante o build, então só reiniciar não basta.

As telas usam as variáveis de `variaveis.css`, sem cores fixas. Ao mudar `--cor-destaque`, mude também a constante `destaque` em `frontend/src/lib/antd-theme.tsx`: o Ant Design calcula tons a partir dela e não aceita variável CSS nesse ponto. O verde e o vermelho de sucesso e erro não seguem a marca.

O endereço do código-fonte no rodapé vem de `SOURCE_URL`. A licença AGPL-3.0 exige que quem oferece uma versão modificada pela rede dê acesso ao código dela, então aponte para a sua versão se modificar o sistema.

## Sem Docker

- **Backend:** use as variáveis `BRAND_NAME` e `BRAND_DESCRIPTION`. A pasta das imagens é `../frontend/public/marca`, a partir de `backend/`; para outro lugar, defina `BRAND_IMAGES_PATH`.
- **Frontend:** no `.env`, use `NEXT_PUBLIC_BRAND_NAME`, `NEXT_PUBLIC_BRAND_DESCRIPTION` e `NEXT_PUBLIC_SOURCE_URL`.

## Certificados já emitidos

A marca não faz parte dos dados assinados. Trocar o nome ou o símbolo não invalida nenhum certificado, nem por código nem por arquivo. O PDF é montado a cada download, então quem baixar de novo recebe a marca atual, com o mesmo código e a mesma assinatura.
