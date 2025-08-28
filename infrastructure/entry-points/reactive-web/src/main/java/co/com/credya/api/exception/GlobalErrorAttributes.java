package co.com.credya.api.exception;


import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class GlobalErrorAttributes extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(ServerRequest request, ErrorAttributeOptions options) {
        Map<String, Object> attributes = new LinkedHashMap<>();
        Throwable exception = getError(request);

        attributes.put("error", "Bad Request");
        attributes.put("message", exception.getMessage());
        attributes.put("path", request.path());

        return attributes;
    }
}
