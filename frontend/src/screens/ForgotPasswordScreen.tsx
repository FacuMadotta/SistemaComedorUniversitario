import { useLocation } from "wouter";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { ForgotPassword } from "@/components/ForgotPassword/ForgotPassword";
import { useForgotPassword } from "@/services/UserServices";

export const ForgotPasswordScreen = () => {
  const [, navigate] = useLocation();
  const { mutate, error, isPending, isSuccess } = useForgotPassword();

  const handleBackToLogin = () => {
    navigate("/login");
  };

  return (
    <CommonLayout>
      <ForgotPassword 
        onSubmit={mutate} 
        submitError={error} 
        isLoading={isPending}
        isSuccess={isSuccess}
        onBackToLogin={handleBackToLogin}
      />
    </CommonLayout>
  );
};