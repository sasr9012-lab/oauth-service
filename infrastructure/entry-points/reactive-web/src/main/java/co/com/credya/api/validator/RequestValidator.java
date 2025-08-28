package co.com.credya.api.validator;

import co.com.credya.api.dto.CreateUserDTO;
import co.com.credya.api.exception.InvalidRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

@Slf4j
@Component
public class RequestValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Mono<CreateUserDTO> validateCreateUser(CreateUserDTO dto) {
        log.info("Starting validation for CreateUserDTO: firstName={}, lastName={}, email=****, baseSalary={}",
                dto.firstName(), dto.lastName(), dto.baseSalary());

        if (isNullOrEmpty(dto.firstName())) {
            log.warn("Validation failed: firstName is empty");
            return Mono.error(new InvalidRequestException("Field 'names' is required"));
        }
        if (isNullOrEmpty(dto.lastName())) {
            log.warn("Validation failed: lastName is empty");
            return Mono.error(new InvalidRequestException("Field 'lastNames' is required"));
        }
        if (isNullOrEmpty(dto.birthDate())) {
            log.warn("Validation failed: birthDate is empty");
            return Mono.error(new InvalidRequestException("Field 'birthDate' is required"));
        }
        if (!isValidDateFormat(dto.birthDate())) {
            log.warn("Validation failed: birthDate format invalid -> {}", dto.birthDate());
            return Mono.error(new InvalidRequestException("Field 'birthDate' must be in yyyy-MM-dd format"));
        }
        if (isNullOrEmpty(dto.email())) {
            log.warn("Validation failed: email is empty");
            return Mono.error(new InvalidRequestException("Field 'email' is required"));
        }
        if (!EMAIL_PATTERN.matcher(dto.email()).matches()) {
            log.warn("Validation failed: email format invalid -> {}", dto.email());
            return Mono.error(new InvalidRequestException("Field 'email' is invalid"));
        }
        if (dto.baseSalary() == null) {
            log.warn("Validation failed: baseSalary is null");
            return Mono.error(new InvalidRequestException("Field 'baseSalary' is required"));
        }

        log.info("Validation passed for CreateUserDTO: firstName={}, lastName={}, email=****, baseSalary={}",
                dto.firstName(), dto.lastName(), dto.baseSalary());

        return Mono.just(dto);
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
    
    private boolean isValidDateFormat(String dateStr) {
        try {
            LocalDate.parse(dateStr, DATE_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
