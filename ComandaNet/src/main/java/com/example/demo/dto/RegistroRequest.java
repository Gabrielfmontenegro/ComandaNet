package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroRequest(

        @NotBlank(message = "Informe o usuário.")
        @Pattern(
                regexp = "[A-Za-z0-9_.-]{3,10}",
                message = "O usuário deve ter de 3 a 10 caracteres válidos."
        )
        String username,

        @NotBlank(message = "Informe a senha.")
        @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres.")
        String senha

) {}