import { useMutation } from "@tanstack/react-query";

import { BASE_API_URL } from "@/config/app-query-client";
import { AuthResponseSchema, LoginRequest, SignupRequest } from "@/models/Login";
import { useToken } from "@/services/TokenContext";
import { handleAuthError, handleNetworkError } from "@/services/AuthErrors";

export function useLogin() {
  const [, setToken] = useToken();

  return useMutation({
    mutationFn: async (req: LoginRequest) => {
      const tokens = await auth(req);
      setToken({ state: "LOGGED_IN", tokens });
    },
  });
}

export function useSignup() {
  return useMutation({
    mutationFn: async (req: SignupRequest) => {
      return await signup(req);
    },
  });
}

async function auth(data: LoginRequest) {
  try {
    const response = await fetch(BASE_API_URL + "/sessions", {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(data),
    });

    if (response.ok) {
      return AuthResponseSchema.parse(await response.json());
    } else {
      handleAuthError(response);
    }
  } catch (error) {
    handleNetworkError(error);
  }
}

async function signup(data: SignupRequest) {
  try {
    const response = await fetch(BASE_API_URL + "/users", {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(data),
    });

    if (response.ok) {
      // Para signup, retornamos el mensaje directamente sin parsing
      return await response.json();
    } else {
      handleAuthError(response);
    }
  } catch (error) {
    handleNetworkError(error);
  }
}
