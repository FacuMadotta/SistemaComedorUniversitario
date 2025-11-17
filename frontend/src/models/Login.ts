import { z } from "zod";

export const SignupRequestSchema = z.object({
    username: z.string().min(1, "El nombre de usuario no puede estar vacío").email("El usuario debe ser una dirección de correo válida"),
    password: z.string().min(8, "La contraseña debe tener al menos 8 caracteres"),
    name: z.string().min(1, "El nombre no puede estar vacío"),
    surname: z.string().min(1, "El apellido no puede estar vacío"),
    age: z.number().int("La edad debe ser un número entero").min(1, "La edad no puede estar vacía").max(120, "La edad no puede ser mayor a 120"),
    direction: z.string().min(1, "La dirección no puede estar vacía"),
    role: z.string(),
    profile_image: z.string(),
    adminPassword: z.string(),
}).refine((data) => {
    if (data.role === "ROLE_ADMIN") {
        return data.adminPassword.length > 0;
    }
    return true;
}, {
    message: "La contraseña de administrador es requerida para usuarios administradores",
    path: ["adminPassword"],
});

export type SignupRequest = z.infer<typeof SignupRequestSchema>;

export const LoginRequestSchema = z.object({
  username: z.string().min(1, "El nombre de usuario no puede estar vacío"),
  password: z.string().min(1, "La contraseña no puede estar vacía"),
});

export type LoginRequest = z.infer<typeof LoginRequestSchema>;

export const AuthResponseSchema = z.object({
  accessToken: z.string().min(1),
  refreshToken: z.string().min(1),
});

export type AuthResponse = z.infer<typeof AuthResponseSchema>;

export const ForgotPasswordRequestSchema = z.object({
  email: z.string().min(1, "El email no puede estar vacío").email("Debe ser una dirección de email válida"),
});

export type ForgotPasswordRequest = z.infer<typeof ForgotPasswordRequestSchema>;

export const ResetPasswordRequestSchema = z.object({
  token: z.string().min(1, "El token no puede estar vacío"),
  newPassword: z.string().min(8, "La contraseña debe tener al menos 8 caracteres"),
});

export type ResetPasswordRequest = z.infer<typeof ResetPasswordRequestSchema>;
