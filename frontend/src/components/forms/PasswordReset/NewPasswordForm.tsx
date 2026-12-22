"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Alert, Button, Form, Input, Typography } from "antd";
import { LockOutlined } from "@ant-design/icons";

import { useAuth } from "@/hooks/useAuth";
import { errorMessage } from "@/services/api";
import { confirmPasswordReset } from "@/services/authService";
import styles from "../Login/LoginForm.module.css";

// A mesma regra do cadastro, conferida também pelo backend
const PASSWORD_RULE = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,72}$/;

export default function NewPasswordForm() {
  const { setUser } = useAuth();
  // null até ler o endereço, que só existe no navegador
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [done, setDone] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const readToken = () => {
      setToken(window.location.hash.slice(1));
      setError(null);
    };
    readToken();
    // Abrir um link mais novo na mesma aba muda só o que vem depois do "#"
    window.addEventListener("hashchange", readToken);
    return () => window.removeEventListener("hashchange", readToken);
  }, []);

  const onFinish = async ({ password }: { password: string }) => {
    setLoading(true);
    setError(null);
    try {
      await confirmPasswordReset(token ?? "", password);
      setUser(null);
      setDone(true);
    } catch (err: unknown) {
      setError(errorMessage(err, "Não foi possível trocar a senha. Tente novamente."));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className={styles.container}>
      <Typography.Title level={2} className={styles.title}>
        Criar nova senha
      </Typography.Title>

      {done && (
        <>
          <Alert
            type="success"
            showIcon
            message="Senha alterada"
            description="As sessões abertas em outros aparelhos foram encerradas."
          />
          <Button type="primary" href="/auth/login" block size="large">
            Entrar
          </Button>
        </>
      )}

      {!done && token === "" && (
        <Alert type="error" showIcon message="Este link está incompleto. Abra o link do e-mail ou peça um novo." />
      )}

      {!done && token && (
        <>
          {error && <Alert type="error" showIcon message={error} />}

          <Form layout="vertical" onFinish={onFinish} className={styles.form}>
            <Form.Item
              label="Nova senha:"
              name="password"
              extra="Pelo menos 8 caracteres, com letra maiúscula, letra minúscula e número."
              rules={[
                { required: true, message: "Digite a nova senha" },
                { pattern: PASSWORD_RULE, message: "A senha não atende às regras abaixo" },
              ]}
            >
              <Input.Password prefix={<LockOutlined />} autoComplete="new-password" size="large" />
            </Form.Item>

            <Form.Item
              label="Confirmar nova senha:"
              name="confirmPassword"
              dependencies={["password"]}
              rules={[
                { required: true, message: "Confirme a nova senha" },
                ({ getFieldValue }) => ({
                  validator: (_, value) =>
                    !value || value === getFieldValue("password")
                      ? Promise.resolve()
                      : Promise.reject(new Error("As senhas não coincidem")),
                }),
              ]}
            >
              <Input.Password prefix={<LockOutlined />} autoComplete="new-password" size="large" />
            </Form.Item>

            <Button type="primary" htmlType="submit" block loading={loading} size="large">
              Salvar nova senha
            </Button>
          </Form>
        </>
      )}

      {!done && (
        <Typography.Paragraph className={styles.helper}>
          <Link href="/auth/recuperar-senha" className={styles.link}>
            Pedir um novo link
          </Link>
        </Typography.Paragraph>
      )}
    </div>
  );
}
