package pipocaagil.pipocaagil2026_ciclo3.scheduling.infrastructure.http.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatientRequest(
        @NotBlank(message = "O nome é obrigatório e não pode conter apenas espaços.")
        @Size(min = 2, max = 150, message = "O nome deve ter entre 2 e 150 caracteres")
        @Schema(description = "Nome completo")
        String name,

        @NotBlank(message = "CPF é obrigatório")
        @Pattern(regexp = "^\\d{11}$", message = "O CPF deve conter 11 números.")
        @Schema(description = "CPF com 11 números, sem validação dos dígitos verificadores")
        String CPF,

        @NotBlank(message = "Número de celular é obrigatório")
        @Pattern(
                regexp = "^(?:\\+?55)?[1-9][1-9]9\\d{8}$",
                message = "Celular inválido. Use DDD + 9 dígitos, ex: 11987654321"
        )
        @Schema(description = "Telefone Celular")
        String cellPhone,

        @NotBlank(message = "A senha é obrigatória")
        @Pattern(
                regexp = "^\\d{8,72}$",
                message = "A senha deve conter de 8 a 72 números."
        )
        @Schema(description = "Senha")
        String password
) {
}