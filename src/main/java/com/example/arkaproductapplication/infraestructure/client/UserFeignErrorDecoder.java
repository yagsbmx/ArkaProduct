package com.example.arkaproductapplication.infraestructure.client;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class UserFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        return switch (response.status()) {
            case 401 -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autorizado en user-service");
            case 404 -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado en user-service");
            default -> defaultDecoder.decode(methodKey, response);
        };
    }
}
