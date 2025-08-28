package co.com.credya.api.exception;

import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.autoconfigure.web.reactive.error.AbstractErrorWebExceptionHandler;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.ErrorAttributes;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerCodecConfigurer;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.*;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

// SIN @Component
public class GlobalExceptionHandler extends AbstractErrorWebExceptionHandler {

    public GlobalExceptionHandler(ErrorAttributes errorAttributes,
                                  WebProperties.Resources resources,
                                  ApplicationContext applicationContext,
                                  ServerCodecConfigurer codecConfigurer) {
        super(errorAttributes, resources, applicationContext);
        setMessageWriters(codecConfigurer.getWriters());
        setMessageReaders(codecConfigurer.getReaders());
    }

    @Override
    protected RouterFunction<ServerResponse> getRoutingFunction(ErrorAttributes errorAttributes) {
        return RouterFunctions.route(RequestPredicates.all(), this::renderErrorResponse);
    }

    private Mono<ServerResponse> renderErrorResponse(ServerRequest request) {
        Throwable error = getError(request);

        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = extractMessage(error);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", "Bad Request");
        body.put("message", message);
        body.put("path", request.path());

        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }

    private String extractMessage(Throwable error) {
        // Casos comunes en WebFlux/Jackson
        if (error instanceof org.springframework.web.server.ServerWebInputException swe) {
            Throwable cause = swe.getCause();
            if (cause instanceof org.springframework.core.codec.DecodingException de) {
                Throwable root = de.getCause();
                // Invalid format de Jackson (e.g., LocalDate con "pepito")
                if (root instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException ife) {
                    String field = ife.getPath() != null && !ife.getPath().isEmpty()
                            ? ife.getPath().get(ife.getPath().size() - 1).getFieldName()
                            : "unknown";
                    // Si el destino es LocalDate, damos un mensaje claro
                    if (ife.getTargetType() != null && ife.getTargetType().getName().equals("java.time.LocalDate")) {
                        return "Invalid format for field '" + field + "'. Expected pattern 'yyyy-MM-dd'.";
                    }
                    return "Invalid value for field '" + field + "'.";
                }
            }
            // Fallback para otros ServerWebInputException
            return "Invalid request body or parameters.";
        }

        // Fallback genérico
        return (error.getMessage() != null && !error.getMessage().isBlank())
                ? error.getMessage()
                : "Unexpected error.";
    }
}
