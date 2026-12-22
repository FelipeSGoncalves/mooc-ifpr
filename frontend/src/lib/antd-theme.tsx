import type { ThemeConfig } from "antd";

// Igual a --cor-destaque (src/app/variaveis.css). Precisa ser hexadecimal: o Ant Design calcula tons a partir dela
const destaque = "#1f5fc4";

export const theme: ThemeConfig = {
  token: {
    colorPrimary: destaque,
    colorText: "var(--cor-texto-principal)",
    colorLink: destaque,
    colorBorder: "var(--cor-destaque)",
    borderRadius: 10,
    fontFamily:
      "-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif",
  },
  components: {
    Button: {
      // Estilos de botão (sem alteração)
      defaultColor: "var(--cor-texto-principal)",
      defaultBorderColor: "var(--cor-texto-principal)",
      defaultHoverColor: "var(--cor-destaque)",
      defaultHoverBorderColor: "var(--cor-destaque)",
      colorText: "var(--cor-texto-principal)",
      colorPrimaryHover: "var(--cor-destaque-escura)",
    },
    Layout: {
      bodyBg: "var(--cor-fundo-pagina)",
      headerBg: "var(--cor-fundo-escuro)",
      footerBg: "var(--cor-fundo-escuro)",
    },
  },
};