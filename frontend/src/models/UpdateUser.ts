import { z } from "zod";

export const UpdateUserSchema = z.object({
  username: z.string().email("Debe ser un email válido").optional(),
  age: z.number().min(0, "La edad no puede ser negativa").max(120, "Edad inválida").optional(),
  direction: z.string().min(1, "La dirección no puede estar vacía").optional(),
  profile_image: z.string().optional(),
});
