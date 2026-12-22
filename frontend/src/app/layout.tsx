"use client";

import { ConfigProvider, App } from "antd";
import AntdRegistry from "@/lib/antd-registry";
import { theme } from "@/lib/antd-theme";
import { brand } from "@/lib/brand";
import { AuthProvider } from "@/hooks/useAuth";
import "./global.css";

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="pt-BR">
      <head>
        <title>{brand.name}</title>
        <meta name="description" content={brand.description} />
        <link rel="icon" type="image/png" href={brand.symbol} />
      </head>
      <body>
        <AntdRegistry>
          <App>
            <ConfigProvider theme={theme}>
              <AuthProvider>
                {children}
              </AuthProvider>
            </ConfigProvider>
          </App>
        </AntdRegistry>
      </body>
    </html>
  );
}