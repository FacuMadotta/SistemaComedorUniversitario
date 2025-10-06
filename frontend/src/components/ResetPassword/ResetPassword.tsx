import { useAppForm } from "@/config/use-app-form";
import { ResetPasswordRequest, ResetPasswordRequestSchema } from "@/models/Login";

type Props = {
  onSubmit: (value: ResetPasswordRequest) => void;
  submitError: Error | null;
  isLoading?: boolean;
  isSuccess?: boolean;
  onBackToLogin: () => void;
  token: string;
};

export function ResetPassword({ onSubmit, submitError, isLoading, isSuccess, onBackToLogin, token }: Props) {
  const formData = useAppForm({
    defaultValues: {
      token: token,
      newPassword: "",
    },
    validators: {
      onChange: ResetPasswordRequestSchema,
    },
    onSubmit: async ({ value }: { value: ResetPasswordRequest }) => onSubmit(value),
  });

  if (isSuccess) {
    return (
      <div className="success-message">
        <h1>Restablecimiento de Contraseña Exitoso</h1>
        <p>
          Tu contraseña ha sido restablecida con éxito. Ahora puedes iniciar sesión con tu nueva contraseña.
        </p>
        <button onClick={onBackToLogin}>
          Go to Login
        </button>
      </div>
    );
  }

  return (
    <>
      <h1>Restablecer Contraseña</h1>
      <p>Ingresa tu nueva contraseña a continuación.</p>
      <formData.AppForm>
        <formData.FormContainer extraError={submitError} showSubmitButton={false}>
          <formData.AppField
            name="newPassword"
            children={(field: any) => <field.PasswordField label="Nueva Contraseña" />}
          />
          <button type="submit" disabled={isLoading}>
            {isLoading ? "Restableciendo..." : "Restablecer Contraseña"}
          </button>
        </formData.FormContainer>
      </formData.AppForm>
      <div className="auth-links">
        <button onClick={onBackToLogin}>
          Volver al Login
        </button>
      </div>
    </>
  );
}