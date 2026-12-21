import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Adicione esta configuração de imagens:
  images: {
    unoptimized: true,
    remotePatterns: [
      {
        protocol: "http",
        hostname: "localhost",
        port: "8080",
        pathname: "/mooc/courses/**", // Permite qualquer imagem dentro da rota de cursos
      },
    ],
  },
  
  // O YouTube exige o cabeçalho Referer nos players incorporados (senão mostra o erro 153)
  async headers() {
    return [
      {
        source: "/:path*",
        headers: [{ key: "Referrer-Policy", value: "strict-origin-when-cross-origin" }],
      },
    ];
  },

  eslint: {
    ignoreDuringBuilds: true,
  },
};



export default nextConfig;