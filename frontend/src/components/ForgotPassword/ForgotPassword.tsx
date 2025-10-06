import { useAppForm } from "@/config/use-app-form";
import { ForgotPasswordRequest, ForgotPasswordRequestSchema } from "@/models/Login";

type Props = {
  onSubmit: (value: ForgotPasswordRequest) => void;
  submitError: Error | null;
  isLoading?: boolean;
  isSuccess?: boolean;
  onBackToLogin: () => void;
};

export function ForgotPassword({ onSubmit, submitError, isLoading, isSuccess, onBackToLogin }: Props) {
  const formData = useAppForm({
    defaultValues: {
      email: "",
    },
    validators: {
      onChange: ForgotPasswordRequestSchema,
    },
    onSubmit: async ({ value }: { value: ForgotPasswordRequest }) => onSubmit(value),
  });

  if (isSuccess) {
    return (
      <div className="success-message">
        <h1>Mail enviado</h1>
        <p>
          Si existe una cuenta con ese correo electrónico, recibirás un enlace para restablecer tu contraseña.
          Por favor, revisa tu correo electrónico y sigue las instrucciones para restablecer tu contraseña.
        </p>
        <button onClick={onBackToLogin}>
          Volver al Login
        </button>
      </div>
    );
  }

  return (
    <>
      <h1>Restablecer Contraseña</h1>
      <p>Ingresa tu dirección de correo electrónico y te enviaremos un enlace para restablecer tu contraseña.</p>
      <formData.AppForm>
        <formData.FormContainer extraError={submitError} showSubmitButton={false}>
          <formData.AppField 
            name="email" 
            children={(field: any) => <field.TextField label="Email" type="email" />} 
          />
          <button type="submit" disabled={isLoading}>
            {isLoading ? "Enviando..." : "Enviar Enlace de Restablecimiento"}
          </button>
        </formData.FormContainer>
      </formData.AppForm>
      <div className="auth-links">
        <button onClick={onBackToLogin}>
          Volver al Log in
        </button>
      </div>
    </>
  );
}