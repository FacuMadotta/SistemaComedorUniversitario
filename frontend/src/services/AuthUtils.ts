import { useToken } from "./TokenContext";

/**
 * Hook para obtener información del usuario autenticado desde el JWT
 */
export function useUserInfo() {
  const [tokenState] = useToken();

  const getUserInfo = () => {
    if (tokenState.state !== "LOGGED_IN") {
      return null;
    }

    try {
      // Decodificar el JWT (solo la parte del payload)
      const token = tokenState.tokens.accessToken;
      const payload = JSON.parse(atob(token.split('.')[1]));
      
      return {
        id: Number(payload.id),
        username: payload.sub,
        role: payload.role,
        isAdmin: payload.role === "ROLE_ADMIN",
        isChef: payload.role === "ROLE_CHEF"
      };
    } catch (error) {
      console.error("Error decoding JWT:", error);
      return null;
    }
  };

  return getUserInfo();
}

/**
 * Hook para verificar si el usuario actual es admin
 */
export function useIsAdmin() {
  const userInfo = useUserInfo();
  return userInfo?.isAdmin ?? false;
}

export function useIsChef() {
  const userInfo = useUserInfo();
  return userInfo?.isChef ?? false;
}