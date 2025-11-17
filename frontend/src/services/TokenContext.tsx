/* eslint-disable react-refresh/only-export-components */
import React, { Dispatch, useCallback, useContext, useState } from "react";

import { AuthResponse, AuthResponseSchema } from "@/models/Login";
import { useRefresh, auth } from "@/services/UserServices";

const TOKEN_STORAGE_KEY = "tokens";

type TokenContextData =
  | {
      state: "LOGGED_OUT";
    }
  | {
      state: "REFRESHING";
      tokenPromise: Promise<AuthResponse>;
    }
  | {
      state: "LOGGED_IN";
      tokens: AuthResponse;
    };

const TokenContext = React.createContext<[TokenContextData, Dispatch<TokenContextData>] | null>(null);

export const TokenProvider = ({ children }: React.PropsWithChildren) => {
  const [state, setInternalState] = useState<TokenContextData>(getInitialTokenState);
  const setState = useCallback(
    (state: TokenContextData) => {
      if (state.state === "LOGGED_IN") {
        localStorage.setItem(TOKEN_STORAGE_KEY, JSON.stringify(state.tokens));
      } else {
        localStorage.removeItem(TOKEN_STORAGE_KEY);
      }
      setInternalState(state);
    },
    [setInternalState],
  );
  React.useEffect(() => {
    if (state.state === "LOGGED_IN") {
      auth("PUT", "/sessions", { refreshToken: state.tokens.refreshToken })
        .then(newTokens => {
          setState({ state: "LOGGED_IN", tokens: newTokens });
        })
        .catch(err => {
          console.error("Error auto-refresh:", err);
          setState({ state: "LOGGED_OUT" });
        });
    }
  }, []);
  return <TokenContext.Provider value={[state, setState]}>{children}</TokenContext.Provider>;
};

export function useToken() {
  const context = useContext(TokenContext);
  if (context === null) {
    throw new Error("React tree should be wrapped in TokenProvider");
  }
  return context;
}

export function useAccessTokenGetter() {
  const [tokenState] = useToken();

  // memoize returned function so its identity is stable across renders
  return React.useCallback(async function getAccessToken() {
    switch (tokenState.state) {
      case "LOGGED_OUT":
        throw new Error("Auth needed for service");
      case "REFRESHING":
        return (await tokenState.tokenPromise).accessToken;
      case "LOGGED_IN":
        return tokenState.tokens.accessToken;
      default:
        // should be unreachable
        throw new Error("Unexpected token state");
    }
  }, [tokenState]);
}

export function useHandleResponse() {
  const { mutate } = useRefresh();

  // memoize so callers can safely include this function in effect deps
  return React.useCallback(async function handleResponse<T>(response: Response, parse: (json: unknown) => T) {
    if (response.status === 401) {
      mutate();
      throw new Error("Attempting token refresh");
    } else if (response.ok) {
      if (response.status === 204) {
        return parse(undefined);
      }
      return parse(await response.json());
    } else {
      // Extraer mensaje de error del backend
      let errorMessage = `Error ${response.status}`;
      try {
        const errorData = await response.json();
        // El backend devuelve { message: "...", status: ..., error: "...", timestamp: "...", path: "..." }
        if (errorData.message) {
          errorMessage = errorData.message;
        }
      } catch {
        // Si no se puede parsear el JSON, usar el texto plano
        const text = await response.text();
        if (text) {
          errorMessage = text;
        }
      }
      throw new Error(errorMessage);
    }
  }, [mutate]);
}

const getInitialTokenState = (): TokenContextData => {
  const storedData = localStorage.getItem(TOKEN_STORAGE_KEY);
  if (storedData) {
    try {
      const tokens = AuthResponseSchema.parse(JSON.parse(storedData));
      return { state: "LOGGED_IN", tokens };
    } catch (err) {
      console.error(err);
    }
  }
  return { state: "LOGGED_OUT" };
};
