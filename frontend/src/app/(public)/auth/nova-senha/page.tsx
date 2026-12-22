import NewPasswordForm from "@/components/forms/PasswordReset/NewPasswordForm";
import styles from "../login/page.module.css";

export default function NovaSenha() {
  return (
    <section className={styles.wrapper}>
      <div className={styles.inner}>
        <NewPasswordForm />
      </div>
    </section>
  );
}
