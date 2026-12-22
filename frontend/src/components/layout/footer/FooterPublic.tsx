"use client";

import { Layout, Row, Col, Typography, Space } from "antd";
import Link from "next/link";
import styles from "./FooterPublic.module.css";
import BrandLogo from "@/components/brand/BrandLogo";
import { brand } from "@/lib/brand";

const { Paragraph, Title } = Typography;

export default function FooterPublic() {
  return (
    <Layout.Footer className={styles.footer}>
      <div className={styles.container}>
        <Row gutter={[48, 40]} justify="space-between">
          <Col xs={24} lg={8}>
            <div className={styles.brandInfo}>
              <BrandLogo />
            </div>
            <Paragraph className={styles.description} style={{color: 'var(--cor-texto-claro-suave)', fontSize: '17px'}}>
              {brand.description}
            </Paragraph>
          </Col>
          <Col xs={12} sm={8} lg={4}>
            <Title level={5} className={styles.footerTitle}>Navegação</Title>
            <Space direction="vertical" size="middle">
              <Link href="/catalogo" className={styles.footerLink}>Cursos</Link>
              <Link href="/verificar-certificado" className={styles.footerLink}>Verificar Certificado</Link>
              <Link href="/auth/login" className={styles.footerLink}>Entrar</Link>
            </Space>
          </Col>
          <Col xs={12} sm={8} lg={6}>
            <Title level={5} className={styles.footerTitle}>Projeto</Title>
            <div>
              <a href={brand.sourceUrl} target="_blank" rel="noopener noreferrer" className={styles.footerLink}>
                Código-fonte
              </a>
            </div>
          </Col>
        </Row>
        <div className={styles.copyright}>
          © {new Date().getFullYear()} {brand.name} – Software livre sob a licença AGPL-3.0.
        </div>
      </div>
    </Layout.Footer>
  );
}