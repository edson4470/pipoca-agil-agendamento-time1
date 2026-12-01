package pipocaagil.pipocaagil2026_ciclo3.auth.infrastructure.http.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String identificador,
        @NotBlank String password
) {
}