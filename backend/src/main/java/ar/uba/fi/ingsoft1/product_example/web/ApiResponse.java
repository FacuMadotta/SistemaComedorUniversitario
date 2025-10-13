package ar.uba.fi.ingsoft1.product_example.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public final class ApiResponse {
    private ApiResponse() {}

    public static record GoodResponse<T>(String status, T data) {}

    public static record BadResponse(String status, String message, String url) {}

    public static <T> GoodResponse<T> success(T data) {
        return new GoodResponse<>("success", data == null ? null : data);
    }

    public static <T> ResponseEntity<GoodResponse<T>> successEntity(T data) {
        return ResponseEntity.ok(success(data));
    }

    public static BadResponse error(String message, String url) {
        return new BadResponse("error", message == null ? null : message, url == null ? "" : url);
    }

    public static ResponseEntity<BadResponse> errorEntity(HttpStatus status, String message, String url) {
        return ResponseEntity.status(status).body(error(message, url));
    }
}
