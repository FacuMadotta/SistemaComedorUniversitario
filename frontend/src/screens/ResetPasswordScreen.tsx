import { useLocation } from "wouter";
import { useEffect, useState } from "react";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { ResetPassword } from "@/components/ResetPassword/ResetPassword";
import { useResetPassword, useValidateResetToken } from "@/services/UserServices";

export const ResetPasswordScreen = () => {
  const [, navigate] = useLocation();
  const { mutate, error, isPending, isSuccess } = useResetPassword();
  const { mutate: validateToken, isPending: isValidating } = useValidateResetToken();
  const [isTokenValid, setIsTokenValid] = useState<boolean | null>(null);

  const handleBackToLogin = () => {
    navigate("/login");
  };

  // Obtener token de los query params
  const urlParams = new URLSearchParams(window.location.search);
  const token = urlParams.get('token');

  // Validar token al cargar la página
  useEffect(() => {
    // Si no hay token, redirigir al login
    if (!token) {
      navigate("/login");
      return;
    }

    validateToken(token, {
      onSuccess: () => setIsTokenValid(true),
      onError: () => setIsTokenValid(false)
    });
  }, [token, validateToken, navigate]);

  // Se muestra loading mientras valida
  if (isValidating || isTokenValid === null) {
    return (
      <CommonLayout>
        <div style={{ textAlign: 'center', padding: '2rem' }}>
          <h1>Verificando enlace...</h1>
        </div>
      </CommonLayout>
    );
  }

  // Se muestra mensaje de error si el token es inválido
  if (isTokenValid === false) {
    return (
      <CommonLayout>
        <div style={{ textAlign: 'center', padding: '2rem' }}>
          <h1>Enlace Inválido</h1>
          <p>Este enlace de recuperación ya no es válido o ha expirado.</p>
          <p>Por favor, solicita un nuevo enlace de recuperación de contraseña.</p>
          <button onClick={handleBackToLogin} style={{ marginTop: '1rem', padding: '0.5rem 1rem' }}>
            Volver al Login
          </button>
        </div>
      </CommonLayout>
    );
  }

  // Solo se muestra el formulario si el token es válido
  return (
    <CommonLayout>
      <ResetPassword 
        onSubmit={mutate} 
        submitError={error} 
        isLoading={isPending}
        isSuccess={isSuccess}
        onBackToLogin={handleBackToLogin}
        token={token!}
      />
    </CommonLayout>
  );
};