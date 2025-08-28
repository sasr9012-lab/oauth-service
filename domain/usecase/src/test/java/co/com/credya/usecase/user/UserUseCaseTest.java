package co.com.credya.usecase.user;

import co.com.credya.model.exception.DomainValidationException;
import co.com.credya.model.user.User;
import co.com.credya.model.user.gateways.UserRepository;
import co.com.credya.model.validator.UserValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserUseCaseTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserValidator userValidator;

    @InjectMocks
    private UserUseCase userUseCase;

    private final User user = User.builder()
            .id(1L)
            .firstName("Sergio")
            .lastName("Sosa")
            .birthDate(LocalDate.of(1990, 1, 1))
            .address("Calle 123")
            .phone("3001234567")
            .email("test@email.com")
            .baseSalary(BigDecimal.valueOf(3500.50))
            .build();

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(true));

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(ex -> ex instanceof DomainValidationException &&
                        ex.getMessage().contains("already registered"))
                .verify();

        verify(userRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void shouldSaveUserWhenValid() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(Mono.just(false));
        doNothing().when(userValidator).validate(user);
        when(userRepository.save(user)).thenReturn(Mono.just(user));

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectNext(user)
                .verifyComplete();

        verify(userRepository).save(user);
    }
}
