package com.salaoclinica.agendamento.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErroResponse recursoNaoEncontrado(RecursoNaoEncontradoException excecao) {
        return ErroResponse.simples(excecao.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse dadosInvalidos(MethodArgumentNotValidException excecao) {
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError erro : excecao.getBindingResult().getFieldErrors()) {
            erros.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        return new ErroResponse("Dados inválidos.", erros);
    }

    @ExceptionHandler(DadosInvalidosException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse regraInvalida(DadosInvalidosException excecao) {
        return new ErroResponse("Dados inválidos.", excecao.getErros());
    }

    @ExceptionHandler(ConflitoAgendamentoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResponse conflitoAgendamento(ConflitoAgendamentoException excecao) {
        if (excecao.getErros().isEmpty()) {
            return ErroResponse.simples(excecao.getMessage());
        }
        return new ErroResponse(excecao.getMessage(), excecao.getErros());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResponse corpoInvalido(HttpMessageNotReadableException excecao) {
        return ErroResponse.simples("Corpo da requisição inválido.");
    }
}
