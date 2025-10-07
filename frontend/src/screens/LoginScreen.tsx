import { useLocation } from "wouter";
import { CommonLayout } from "@/components/CommonLayout/CommonLayout";
import { Login } from "@/components/Login/Login";
import { useLogin } from "@/services/UserServices";

export const LoginScreen = () => {
  const [, navigate] = useLocation();
  const { mutate, error } = useLogin();

  const handleForgotPassword = () => {
    navigate("/forgot-password");
  };

  return (
    <CommonLayout>
      <Login 
        onSubmit={mutate} 
        submitError={error} 
        onForgotPassword={handleForgotPassword}
      />
    </CommonLayout>
  );
};
