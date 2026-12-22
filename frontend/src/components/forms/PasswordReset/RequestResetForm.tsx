"use client";

import { useState } from "react";
import Link from "next/link";
import { Alert, Button, Form, Input, Typography } from "antd";
import { MailOutlined } from "@ant-design/icons";

import { errorMessage } from "@/services/api";
import { requestPasswordReset } from "@/services/authService";
import styles from "../Login/LoginForm.module.css";

export default function RequestResetForm() {
  const [loading, setLoading] = useState(false);
  const [sentTo, setSentTo] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const onFinish = async ({ email }: { email: string }) => {
    setLoading(true);
    setError(null);
    try {
      await requestPasswordReset(email);
      setSentTo(email);
    } catch (err: unknown) {
      setError(errorMessage(err, "Não foi possível enviar o pedido. Tente novamente."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.container}>
      <Typography.Title level={2} className={styles.title}>
        Recuperar senha
      </Typography.Title>

      {sentTo ? (
        <Alert
          type="success"
          showIcon
          message="Confira seu e-mail"
          description={`Se houver uma conta com ${sentTo}, enviamos um link para criar uma nova senha. Ele vale por 30 minutos. Se não chegar, olhe também a caixa de spam.`}
        />
      ) : (
        <>
          <Typography.Paragraph className={styles.helper}>
            Informe o e-mail da sua conta. Vamos enviar um link para você criar uma nova senha.
          </Typography.Paragraph>

          {error && <Alert type="error" showIcon message={error} />}

          <Form layout="vertical" onFinish={onFinish} className={styles.form}>
            <Form.Item
              label="Email:"
              name="email"
              rules={[
                { required: true, message: "Por favor, insira seu email!" },
                { type: "email", message: "Email inválido!" },
              ]}
            >
              <Input
                prefix={<MailOutlined />}
                placeholder="seuemail@exemplo.com"
                autoComplete="email"
                size="large"
              />
            </Form.Item>

            <Button type="primary" htmlType="submit" block loading={loading} size="large">
              Enviar link
            </Button>
          </Form>
        </>
      )}

      <Typography.Paragraph className={styles.helper}>
        <Link href="/auth/login" className={styles.link}>
          Voltar para o login
        </Link>
      </Typography.Paragraph>
    </div>
  );
}
