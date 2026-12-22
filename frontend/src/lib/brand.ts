// Marca da plataforma. O nome e a descrição vêm do .env (BRAND_NAME e BRAND_DESCRIPTION
// na raiz do projeto); as imagens ficam em public/marca. Veja docs/marca.md.
export const brand = {
  name: process.env.NEXT_PUBLIC_BRAND_NAME || "Grallia",
  description: process.env.NEXT_PUBLIC_BRAND_DESCRIPTION || "Plataforma de cursos online gratuitos",
  sourceUrl: process.env.NEXT_PUBLIC_SOURCE_URL || "https://github.com/FelipeSGoncalves/mooc-ifpr",
  symbol: "/marca/simbolo.png",
  defaultCover: "/marca/capa-padrao.jpg",
};
