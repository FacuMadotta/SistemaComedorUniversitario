package ar.uba.fi.ingsoft1.product_example.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.function.Function;

public record UserCreateDTO(
        @NotBlank(message = "El nombre de usuario no puede estar vacío")
        @Email(message = "El nombre de usuario debe ser un email válido")
            String username,
        @NotBlank(message = "La contraseña no puede estar vacía")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
            String password,
        @NotBlank(message = "El nombre no puede estar vacío")
            String name,
        @NotBlank(message = "El apellido no puede estar vacío")
            String surname,
        @NotNull(message = "La edad no puede estar vacía")
        @Min(value = 0, message = "La edad debe ser un número positivo")
        @Max(value = 120, message = "La edad debe ser menor o igual a 120")
            Integer age,
        @NotBlank(message = "La dirección no puede estar vacía")
            String direction,
        @NotBlank(message = "El rol no puede estar vacío")
            String role,
            String profile_image
) implements UserCredentials {

    private static final String DEFAULT_PROFILE_IMAGE = getDefaultProfileImage();

    public User asUser(Function<String, String> encryptPassword) {
        
        // Si no se proporciona imagen o está vacía, usar la imagen por defecto
        String finalProfileImage = (profile_image == null || profile_image.trim().isEmpty())
                                   ? DEFAULT_PROFILE_IMAGE
                                   : profile_image;
        
        return new User(username,
                encryptPassword.apply(password),
                role,
                name,
                surname,
                age,
                direction,
                finalProfileImage);
    }
    
    private static String getDefaultProfileImage() {
        try {
            ClassPathResource resource = new ClassPathResource("default_profile_image.png");
            if (resource.exists()) {
                try (InputStream inputStream = resource.getInputStream()) {
                    byte[] imageBytes = inputStream.readAllBytes();
                    String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                    return "data:image/png;base64," + base64Image;
                }
            }
        } catch (IOException e) {
            // Si hay error cargando la imagen, retornar una imagen por defecto simple
            System.err.println("Error loading default profile image: " + e.getMessage());
        }
        
        // Imagen por defecto como fallback (un pequeño ícono SVG en base64)
        return "data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgdmlld0JveD0iMCAwIDEwMCAxMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIiBmaWxsPSIjRjNGNEY2Ii8+CjxjaXJjbGUgY3g9IjUwIiBjeT0iMzciIHI9IjE4IiBmaWxsPSIjOUM4QUE2Ii8+CjxwYXRoIGQ9Ik0yMCA4NEM0OCA2OCA3MiA2OCAxMDAgODRWMTAwSDIwVjg0WiIgZmlsbD0iIzlDOEFBNiIvPgo8L3N2Zz4=";
    }
}
