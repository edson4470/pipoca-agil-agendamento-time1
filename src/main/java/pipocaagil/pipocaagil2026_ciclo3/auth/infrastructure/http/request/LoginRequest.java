package pipocaagil.pipocaagil2026_ciclo3.auth.infrastructure.http.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Informe o CPF.")
        String identificador,

        @NotBlank(message = "Informe a senha.")
        String password
) {}