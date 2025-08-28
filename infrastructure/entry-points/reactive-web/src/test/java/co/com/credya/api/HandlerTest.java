package co.com.credya.api;

import co.com.credya.api.config.UserPath;
import co.com.credya.api.dto.CreateUserDTO;
import co.com.credya.api.dto.UserDTO;
import co.com.credya.api.mapper.UserDTOMapper;
import co.com.credya.api.validator.RequestValidator;
import co.com.credya.model.user.User;
import co.com.credya.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class HandlerTest {

    private WebTestClient client;

    private UserUseCase userUseCase;
    private UserDTOMapper mapper;
    private RequestValidator validator;
    private Handler handler;
    private UserPath userPath;

    @BeforeEach
    void setup() {
        userUseCase = Mockito.mock(UserUseCase.class);
        mapper = Mockito.mock(UserDTOMapper.class);
        validator = new RequestValidator();
        handler = new Handler(userUseCase, mapper, validator);

        userPath = new UserPath();
        userPath.setUsers("/api/v1/usuarios");

        RouterRest router = new RouterRest(userPath, handler);
        client = WebTestClient.bindToRouterFunction(router.routerFunction(handler)).build();
    }

    @Test
    void shouldCreateUser() {
        CreateUserDTO dto = new CreateUserDTO(
                "Sergio", "Sosa", LocalDate.of(1990,1,1),
                "Calle 123", "3001234567", "test@email.com",
                BigDecimal.valueOf(1200)
        );

        User model = User.builder()
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .birthDate(dto.birthDate())
                .address(dto.address())
                .phone(dto.phone())
                .email(dto.email())
                .baseSalary(dto.baseSalary())
                .build();

        when(mapper.toModel(dto)).thenReturn(model);
        when(userUseCase.saveUser(any(User.class))).thenReturn(Mono.just(model));

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(dto)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.firstName").isEqualTo("Sergio")
                .jsonPath("$.lastName").isEqualTo("Sosa")
                .jsonPath("$.email").isEqualTo("test@email.com")
                .jsonPath("$.baseSalary").isEqualTo(1200);
    }
}
