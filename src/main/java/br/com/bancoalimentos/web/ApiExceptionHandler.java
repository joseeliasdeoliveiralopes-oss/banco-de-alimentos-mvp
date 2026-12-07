package br.com.bancoalimentos.web;

import br.com.bancoalimentos.domain.RegraNegocioException;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converte erros de negocio e de validacao em respostas previsiveis para a interface. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> regraDeNegocio(RegraNegocioException excecao) {
        return ResponseEntity.badRequest()
                .body(new ErroResponse(OffsetDateTime.now(), HttpStatus.BAD_REQUEST.value(),
                        excecao.getMessage(), List.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException excecao) {
        List<String> detalhes = excecao.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .toList();
        return ResponseEntity.badRequest()
                .body(new ErroResponse(OffsetDateTime.now(), HttpStatus.BAD_REQUEST.value(),
                        "Dados invalidos no formulario.", detalhes));
    }

    /** Corpo padrao de erro da API. */
    public record ErroResponse(OffsetDateTime momento, int status, String mensagem, List<String> detalhes) {
    }
}
