import RequestResetForm from "@/components/forms/PasswordReset/RequestResetForm";
import styles from "../login/page.module.css";

export default function RecuperarSenha() {
  return (
    <section className={styles.wrapper}>
      <div className={styles.inner}>
        <RequestResetForm />
      </div>
    </section>
  );
}
