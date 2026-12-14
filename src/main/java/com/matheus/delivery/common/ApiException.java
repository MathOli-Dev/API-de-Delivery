package com.matheus.delivery.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;
import org.springframework.http.ProblemDetail;

/** Erro de negócio devolvido como Problem Details (RFC 9457). */
public class ApiException extends ErrorResponseException {
    private ApiException(HttpStatus status, String detalhe) {
        super(status, ProblemDetail.forStatusAndDetail(status, detalhe), null);
    }
    public static ApiException naoEncontrado(String d) { return new ApiException(HttpStatus.NOT_FOUND, d); }
    public static ApiException proibido() { return new ApiException(HttpStatus.FORBIDDEN, "Acesso negado a este recurso"); }
    public static ApiException conflito(String d) { return new ApiException(HttpStatus.CONFLICT, d); }
    public static ApiException invalido(String d) { return new ApiException(HttpStatus.BAD_REQUEST, d); }
    public static ApiException naoAutenticado() { return new ApiException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"); }
}
