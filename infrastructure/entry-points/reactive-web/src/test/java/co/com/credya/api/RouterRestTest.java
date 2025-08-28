package co.com.credya.api;

import co.com.credya.api.config.UserPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterRestTest {

    @Mock
    private Handler handler;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        UserPath userPath = new UserPath();
        userPath.setUsers("/api/v1/usuarios");

        RouterRest router = new RouterRest(userPath, handler);
        this.webTestClient = WebTestClient.bindToRouterFunction(router.routerFunction(handler)).build();
    }

    @Test
    void shouldRoutePostToHandler() {
        when(handler.listenSaveUser(any(ServerRequest.class)))
                .thenAnswer(inv -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(Map.of("status", "ok")));

        webTestClient.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("firstName", "Sergio"))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.status").isEqualTo("ok");
    }
}
