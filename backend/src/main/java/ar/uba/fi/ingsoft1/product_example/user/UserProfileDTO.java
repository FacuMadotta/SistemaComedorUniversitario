package ar.uba.fi.ingsoft1.product_example.user;

public record UserProfileDTO(
    String username,
    String role,
    String name,
    String surname,
    Integer age,
    String direction,
    String profile_image
) {}
