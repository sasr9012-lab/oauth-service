package co.com.credya.api;

import co.com.credya.api.dto.CreateUserDTO;
import co.com.credya.api.mapper.UserDTOMapper;
import co.com.credya.api.validator.RequestValidator;
import co.com.credya.usecase.user.UserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
//import org.springframework.security.access.prepost.PreAuthorize;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class Handler {

    private final UserUseCase userUseCase;
    private final UserDTOMapper userDTOMapper;
    private final RequestValidator requestValidator;

    public Mono<ServerResponse> listenSaveUser(ServerRequest serverRequest){
        return serverRequest.bodyToMono(CreateUserDTO.class)
                .doOnNext(dto -> log.info("Received request to save user: {}", dto))
                .flatMap(requestValidator::validateCreateUser)
                .map(userDTOMapper::toModel)
                .doOnNext(user -> log.info("Mapped DTO to domain model: {}", user))
                .flatMap(userUseCase::saveUser)
                .doOnNext(savedUser -> log.info("User saved successfully: {}", savedUser))
                .flatMap(savedUser -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(savedUser));
    }
}
