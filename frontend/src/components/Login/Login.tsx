import { useAppForm } from "@/config/use-app-form";
import { LoginRequest, LoginRequestSchema } from "@/models/Login";

import styles from "./Login.module.css";

type Props = {
  onSubmit: (value: LoginRequest) => void;
  submitError: Error | null;
  onForgotPassword: () => void;
};

export function Login({ onSubmit, submitError, onForgotPassword }: Props) {
  const formData = useAppForm({
    defaultValues: {
      username: "",
      password: "",
    },
    validators: {
      onChange: LoginRequestSchema,
    },
    onSubmit: async ({ value }) => onSubmit(value),
  });

  return (
    <div className={styles.loginContainer}>
      <h1 className={styles.centered}>Log In</h1>
      <formData.AppForm>
        <formData.FormContainer extraError={submitError}>
          <formData.AppField name="username" children={(field) => <field.TextField label="Username" />} />
          <formData.AppField name="password" children={(field) => <field.PasswordField label="Password" />} />
        </formData.FormContainer>
      </formData.AppForm>

      <div className={styles.authLinks}>
        <button type="button" onClick={onForgotPassword}>
          Forgot your password?
        </button>
      </div>
    </div>
  );
}
