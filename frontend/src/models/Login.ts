import { z } from "zod";

export const SignupRequestSchema = z.object({
    username: z.string().min(1, "Username must not be empty").email("Username must be an email address"),
    password: z.string().min(8, "Password must have at least 8 characters"),
    name: z.string().min(1, "Name must not be empty"),
    surname: z.string().min(1, "Surname must not be empty"),
    age: z.number().int("Age must be an integer").min(1, "Age must not be empty").max(120, "Age must not be more than 120"),
    direction: z.string().min(1, "Direction must not be empty"),
    role: z.string(),
    profile_image: z.string(),
    adminPassword: z.string(),
}).refine((data) => {
    if (data.role === "ROLE_ADMIN") {
        return data.adminPassword.length > 0;
    }
    return true;
}, {
    message: "Admin password is required for admin users",
    path: ["adminPassword"],
});

export type SignupRequest = z.infer<typeof SignupRequestSchema>;

export const LoginRequestSchema = z.object({
  username: z.string().min(1, "Username must not be empty"),
  password: z.string().min(1, "Password must not be empty"),
});

export type LoginRequest = z.infer<typeof LoginRequestSchema>;

export const AuthResponseSchema = z.object({
  accessToken: z.string().min(1),
  refreshToken: z.string().min(1),
});

export type AuthResponse = z.infer<typeof AuthResponseSchema>;

export const ForgotPasswordRequestSchema = z.object({
  email: z.string().min(1, "Email must not be empty").email("Must be a valid email address"),
});

export type ForgotPasswordRequest = z.infer<typeof ForgotPasswordRequestSchema>;

export const ResetPasswordRequestSchema = z.object({
  token: z.string().min(1, "Token must not be empty"),
  newPassword: z.string().min(8, "Password must be at least 8 characters"),
});

export type ResetPasswordRequest = z.infer<typeof ResetPasswordRequestSchema>;
