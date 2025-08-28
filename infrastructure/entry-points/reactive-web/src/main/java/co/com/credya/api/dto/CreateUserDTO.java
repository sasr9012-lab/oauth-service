package co.com.credya.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "CreateUserDTO", description = "Data transfer object for creating a new user")
public record CreateUserDTO(
        @Schema(example = "John", description = "User's first name") String firstName,
        @Schema(example = "Doe", description = "User's last name") String lastName,
        @Schema(example = "1990-01-01", description = "Birth date (yyyy-MM-dd format)") String birthDate,
        @Schema(example = "123 Main St", description = "User's address") String address,
        @Schema(example = "3001234567", description = "User's phone number") String phone,
        @Schema(example = "john.doe@example.com", description = "User's email address") String email,
        @Schema(example = "1200.00", description = "User's base salary") BigDecimal baseSalary
) {}
