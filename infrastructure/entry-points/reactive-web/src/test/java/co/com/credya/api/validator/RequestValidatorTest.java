package co.com.credya.api.validator;

import co.com.credya.api.dto.CreateUserDTO;
import co.com.credya.api.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

class RequestValidatorTest {

    private final RequestValidator validator = new RequestValidator();

    @Test
    void shouldValidateSuccessfully() {
        CreateUserDTO dto = new CreateUserDTO(
                "Sergio", "Sosa", LocalDate.of(1990,1,1),
                "Calle 123", "3001234567", "test@email.com",
                BigDecimal.valueOf(1000)
        );

        Mono<CreateUserDTO> result = validator.validateCreateUser(dto);

        StepVerifier.create(result)
                .expectNext(dto)
                .verifyComplete();
    }

    @Test
    void shouldFailWhenFirstNameMissing() {
        CreateUserDTO dto = new CreateUserDTO(
                " ", "Sosa", LocalDate.of(1990,1,1),
                "Calle 123", "3001234567", "test@email.com",
                BigDecimal.valueOf(1000)
        );

        StepVerifier.create(validator.validateCreateUser(dto))
                .expectError(InvalidRequestException.class)
                .verify();
    }

    @Test
    void shouldFailWhenEmailInvalid() {
        CreateUserDTO dto = new CreateUserDTO(
                "Sergio", "Sosa", LocalDate.of(1990,1,1),
                "Calle 123", "3001234567", "bad-email",
                BigDecimal.valueOf(1000)
        );

        StepVerifier.create(validator.validateCreateUser(dto))
                .expectError(InvalidRequestException.class)
                .verify();
    }

    @Test
    void shouldFailWhenBaseSalaryNull() {
        CreateUserDTO dto = new CreateUserDTO(
                "Sergio", "Sosa", LocalDate.of(1990,1,1),
                "Calle 123", "3001234567", "test@email.com",
                null
        );

        StepVerifier.create(validator.validateCreateUser(dto))
                .expectError(InvalidRequestException.class)
                .verify();
    }
}
