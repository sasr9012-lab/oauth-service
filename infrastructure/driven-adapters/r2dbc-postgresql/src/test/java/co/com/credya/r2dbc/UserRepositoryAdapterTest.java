package co.com.credya.r2dbc;

import co.com.credya.model.user.User;
import co.com.credya.r2dbc.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    @Mock
    private UserReactiveRepository userReactiveRepository;

    @Mock
    private ObjectMapper mapper;

    @Mock
    private TransactionalOperator transactionalOperator;

    @InjectMocks
    private UserRepositoryAdapter adapter;

    private User domainUser;
    private UserEntity dataUser;

    @BeforeEach
    void setUp() {
        domainUser = User.builder()
                .id(1L)
                .firstName("Sergio")
                .lastName("Sosa")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address("Calle 123")
                .phone("3001234567")
                .email("test@email.com")
                .baseSalary(BigDecimal.valueOf(3500.50))
                .build();

        dataUser = UserEntity.builder()
                .id(1L)
                .firstName("Sergio")
                .lastName("Sosa")
                .birthDate(LocalDate.of(1990, 1, 1))
                .address("Calle 123")
                .phone("3001234567")
                .email("test@email.com")
                .baseSalary(BigDecimal.valueOf(3500.50))
                .build();
    }

    @Test
    void shouldSaveUserMappingBetweenDomainAndEntity() {
        // Mock de operator::transactional para que retorne el mismo publisher SOLO en este test
        when(transactionalOperator.transactional(any(Mono.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // toData: domain -> entity
        when(mapper.map(domainUser, UserEntity.class)).thenReturn(dataUser);
        // repo save en data layer
        when(userReactiveRepository.save(dataUser)).thenReturn(Mono.just(dataUser));
        // toEntity: entity -> domain
        when(mapper.map(dataUser, User.class)).thenReturn(domainUser);

        Mono<User> result = adapter.save(domainUser);

        StepVerifier.create(result)
                .expectNext(domainUser)
                .verifyComplete();

        Mockito.verify(userReactiveRepository).save(dataUser);
    }

    @Test
    void shouldReturnIfEmailExists() {
        String email = "test@email.com";
        when(userReactiveRepository.existsByEmail(email)).thenReturn(Mono.just(true));

        Mono<Boolean> result = adapter.existsByEmail(email);

        StepVerifier.create(result)
                .expectNext(true)
                .verifyComplete();

        Mockito.verify(userReactiveRepository).existsByEmail(email);
    }

    @Test
    void shouldFindByIdMappingEntityToDomain() {
        when(userReactiveRepository.findById(1L)).thenReturn(Mono.just(dataUser));
        when(mapper.map(dataUser, User.class)).thenReturn(domainUser);

        Mono<User> result = adapter.findById(1L);

        StepVerifier.create(result)
                .expectNext(domainUser)
                .verifyComplete();

        Mockito.verify(userReactiveRepository).findById(1L);
    }

    @Test
    void shouldPropagateErrorOnSave() {
        when(transactionalOperator.transactional(any(Mono.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(mapper.map(domainUser, UserEntity.class)).thenReturn(dataUser);
        when(userReactiveRepository.save(dataUser)).thenReturn(Mono.error(new RuntimeException("db error")));

        Mono<User> result = adapter.save(domainUser);

        StepVerifier.create(result)
                .expectErrorMatches(ex -> ex instanceof RuntimeException && ex.getMessage().equals("db error"))
                .verify();

        Mockito.verify(userReactiveRepository).save(dataUser);
    }
}
