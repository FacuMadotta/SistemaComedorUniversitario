/**
 * Mensajes de error personalizados para autenticación
 */
export const AUTH_ERROR_MESSAGES = {
  400: "Los datos enviados son inválidos. Verifica los campos.",
  401: "Usuario o contraseña incorrectos / Email no verificado.",
  403: "No tienes permisos para realizar esta acción.",
  409: "El nombre de usuario ya existe.",
  500: "Error interno del servidor. Intenta nuevamente.",
  502: "El servidor no está disponible. Intenta más tarde.",
  503: "El servidor no está disponible. Intenta más tarde.",
  504: "El servidor no está disponible. Intenta más tarde.",
  NETWORK: "No se pudo conectar con el servidor. Verifica tu conexión.",
  UNKNOWN: "Ocurrió un error inesperado. Intenta nuevamente.",
} as const;

/**
 * Clase de error personalizada para errores de autenticación
 */
export class AuthError extends Error {
  constructor(message: string) {
    super(message);
    this.name = 'AuthError';
  }
}

/**
 * Maneja errores de respuesta HTTP para autenticación
 */
export function handleAuthError(response: Response): never {
  const statusCode = response.status;
  const errorMessage = AUTH_ERROR_MESSAGES[statusCode as keyof typeof AUTH_ERROR_MESSAGES] 
    || `Error inesperado (${statusCode}). Contacta al soporte.`;
  
  throw new AuthError(errorMessage);
}

/**
 * Maneja errores de red y otros errores no relacionados con HTTP
 */
export function handleNetworkError(error: unknown): never {
  // Error de red (fetch fallido)
  if (error instanceof TypeError && error.message.includes('fetch')) {
    throw new AuthError(AUTH_ERROR_MESSAGES.NETWORK);
  }
  
  // Si es un Error genérico, lo convertimos a AuthError
  if (error instanceof Error) {
    throw new AuthError(error.message);
  }
  
  // Error completamente desconocido
  throw new AuthError(AUTH_ERROR_MESSAGES.UNKNOWN);
}