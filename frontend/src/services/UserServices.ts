import { useMutation } from "@tanstack/react-query";

import { BASE_API_URL } from "@/config/app-query-client";
import { AuthResponseSchema, LoginRequest, SignupRequest, ForgotPasswordRequest, ResetPasswordRequest } from "@/models/Login";
import { useToken } from "@/services/TokenContext";

const TOKEN_STORAGE_KEY = "tokens";

export function useLogin() {
  const [, setToken] = useToken();

  return useMutation({
    mutationFn: async (req: LoginRequest) => {
      const tokens = await auth("POST", "/sessions", req);
      setToken({ state: "LOGGED_IN", tokens });
    },
  });
}

export function useRefresh() {
  const [tokenState, setToken] = useToken();

  return useMutation({
    mutationFn: async () => {
      if (tokenState.state !== "LOGGED_IN") {
        return;
      }

      try {
        const refreshToken = tokenState.tokens.refreshToken;
        const tokenPromise = auth("PUT", "/sessions", { refreshToken });
        setToken({ state: "REFRESHING", tokenPromise });
        setToken({ state: "LOGGED_IN", tokens: await tokenPromise });
      } catch (err) {
        setToken({ state: "LOGGED_OUT" });
        throw err;
      }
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

export function useForgotPassword() {
  return useMutation({
    mutationFn: async (req: ForgotPasswordRequest) => {
      return await forgotPassword(req);
    },
  });
}

export function useResetPassword() {
  return useMutation({
    mutationFn: async (req: ResetPasswordRequest) => {
      return await resetPassword(req);
    },
  });
}

export function useValidateResetToken() {
  return useMutation({
    mutationFn: async (token: string) => {
      return await validateResetToken(token);
    },
  });
}

export async function getUsers(token: string) {
  const response = await fetch(`${BASE_API_URL}/users/admin`, {
    headers: {
      Accept: "application/json",
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error("Error al obtener la lista de usuarios");
  }

  return response.json();
}

export async function getUserById(token: string) {
  const response = await fetch(`${BASE_API_URL}/users/me`, {
    headers: {
      Accept: "application/json",
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error("Error al obtener la información del usuario");
  }

  return response.json();
}

export async function updateUserRole(token: string, body: {userId: number; role: string}) {
  const res = await fetch(`${BASE_API_URL}/users/modify/role`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(body),
  });

  if (!res.ok) {
    throw new Error("Error al actualizar rol de usuario");
  }

  return res.json();
}

export async function updateUser(token: string, body: any) {
  const res = await fetch(`${BASE_API_URL}/users/modify`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(body),
  });

  if (!res.ok) {
    const errorData = await res.json().catch(() => ({ message: "Error desconocido" }));
    throw new Error(errorData.message || `Error ${res.status}`);
  }

  return res.json();
}

export async function cancelEmailChange(token: string) {
  const res = await fetch(`${BASE_API_URL}/users/modify/cancel-verification`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) {
    throw new Error("Error al cancelar el cambio de email");
  }

  return res.json();
}


export async function auth(method: "PUT" | "POST", endpoint: string, data: object) {
  const response = await fetch(BASE_API_URL + endpoint, {
    method,
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  });
  if (response.status === 401) {
    if (method === "POST" && endpoint === "/sessions") {
      const errorData = await response.json().catch(() => ({ message: "Usuario o contraseña incorrectos" }));
      throw new Error(errorData.message || "Usuario o contraseña incorrectos");
    } else {
      localStorage.removeItem(TOKEN_STORAGE_KEY);
      window.location.href = "/login";
      throw new Error("Sesión expirada, por favor volvé a iniciar sesión.");
    }
  }
  
  if (response.ok) {
    return AuthResponseSchema.parse(await response.json());
  } else {
    // Obtener el mensaje específico del backend
    const errorData = await response.json().catch(() => ({ message: "Error desconocido" }));
    throw new Error(errorData.message || `Error ${response.status}`);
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
      // Obtener el mensaje específico del backend
      const errorData = await response.json().catch(() => ({ message: "Error desconocido" }));
      throw new Error(errorData.message || `Error ${response.status}`);
    }
  } catch (error) {
    // Si es un error de red, manejarlo apropiadamente
    if (error instanceof TypeError && error.message.includes('fetch')) {
      throw new Error("No se pudo conectar con el servidor. Verifica tu conexión.");
    }
    // Re-lanzar el error si ya tiene un mensaje específico
    throw error;
  }
}

async function forgotPassword(data: ForgotPasswordRequest) {
  try {
    const response = await fetch(BASE_API_URL + "/users/password-reset-request", {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(data),
    });

    if (response.ok) {
      return await response.json();
    } else {
      // Leer el mensaje específico del servidor
      const errorData = await response.json().catch(() => ({ message: "Error desconocido" }));
      throw new Error(errorData.message || "Error al solicitar recuperación de contraseña");
    }
  } catch (error) {
    // Si es un error de red, manejarlo apropiadamente
    if (error instanceof TypeError && error.message.includes('fetch')) {
      throw new Error("No se pudo conectar con el servidor. Verifica tu conexión.");
    }
    // Re-lanzar el error si ya tiene un mensaje específico
    if (error instanceof Error) {
      throw error;
    }
    throw new Error("Error inesperado");
  }
}

async function resetPassword(data: ResetPasswordRequest) {
  try {
    const response = await fetch(BASE_API_URL + "/users/password-reset", {
      method: "POST",
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
      body: JSON.stringify(data),
    });

    if (response.ok) {
      return await response.json();
    } else {
      // Obtener el mensaje específico del backend
      const errorData = await response.json().catch(() => ({ message: "Error desconocido" }));
      throw new Error(errorData.message || `Error ${response.status}`);
    }
  } catch (error) {
    // Si es un error de red, manejarlo apropiadamente
    if (error instanceof TypeError && error.message.includes('fetch')) {
      throw new Error("No se pudo conectar con el servidor. Verifica tu conexión.");
    }
    // Re-lanzar el error si ya tiene un mensaje específico
    throw error;
  }
}

async function validateResetToken(token: string) {
  try {
    const response = await fetch(BASE_API_URL + `/users/password-reset/validate-token?token=${encodeURIComponent(token)}`, {
      method: "GET",
      headers: {
        Accept: "application/json",
      },
    });

    if (response.ok) {
      return await response.json();
    } else {
      // Si no es ok, se lanza error con el mensaje del servidor
      const errorData = await response.json();
      throw new Error(errorData.message || "Token inválido");
    }
  } catch (error) {
    if (error instanceof Error) {
      throw error;
    }
    throw new Error("Error de red al validar token");
  }
}

export async function changePassword(token: string, body: { currentPassword: string; newPassword: string; newPasswordConfirm: string }) {
  const res = await fetch(`${BASE_API_URL}/users/modify/password`, {
    method: "PATCH",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(body),
  });

  if (!res.ok) {
    const errorData = await res.json().catch(() => ({ message: "Error desconocido" }));
    throw new Error(errorData.message || `Error ${res.status}`);
  }

  return res.json();
}