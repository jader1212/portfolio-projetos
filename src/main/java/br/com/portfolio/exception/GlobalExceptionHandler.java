package br.com.portfolio.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroApi> tratarNaoEncontrado(RecursoNaoEncontradoException exception) {
        return criarResposta(HttpStatus.NOT_FOUND, List.of(exception.getMessage()));
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErroApi> tratarRegraDeNegocio(NegocioException exception) {
        return criarResposta(HttpStatus.BAD_REQUEST, List.of(exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroApi> tratarValidacao(MethodArgumentNotValidException exception) {
        List<String> mensagens = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .toList();

        return criarResposta(HttpStatus.BAD_REQUEST, mensagens);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroApi> tratarViolacaoDeConstraint(ConstraintViolationException exception) {
        List<String> mensagens = exception.getConstraintViolations()
                .stream()
                .map(violacao -> violacao.getPropertyPath() + ": " + violacao.getMessage())
                .toList();

        return criarResposta(HttpStatus.BAD_REQUEST, mensagens);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroApi> tratarErroDeBanco(DataIntegrityViolationException exception) {
        return criarResposta(HttpStatus.BAD_REQUEST, List.of("Não foi possível salvar os dados informados."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroApi> tratarErroInesperado(Exception exception) {
        return criarResposta(HttpStatus.INTERNAL_SERVER_ERROR, List.of("Ocorreu um erro inesperado."));
    }

    private ResponseEntity<ErroApi> criarResposta(HttpStatus status, List<String> mensagens) {
        ErroApi erro = new ErroApi(
                LocalDateTime.now(),
                status.value(),
                descricaoStatus(status),
                mensagens
        );
        return ResponseEntity.status(status).body(erro);
    }

    private String descricaoStatus(HttpStatus status) {
        return switch (status) {
            case BAD_REQUEST -> "Requisição inválida";
            case NOT_FOUND -> "Recurso não encontrado";
            case INTERNAL_SERVER_ERROR -> "Erro interno do servidor";
            default -> "Erro na requisição";
        };
    }
}
