package br.com.sicredi.votacao.sessao_votacao_api.infrastructure.web.exception;

import br.com.sicredi.votacao.sessao_votacao_api.domain.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(PautaNaoEncontradaException.class)
    public ResponseEntity<Map<String, Object>> handlePautaNaoEncontrada(PautaNaoEncontradaException e) {
        log.warn("Pauta não encontrada: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }
    
    @ExceptionHandler(SessaoVotacaoNaoEncontradaException.class)
    public ResponseEntity<Map<String, Object>> handleSessaoNaoEncontrada(SessaoVotacaoNaoEncontradaException e) {
        log.warn("Sessão de votação não encontrada: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }
    
    @ExceptionHandler(SessaoVotacaoEncerradaException.class)
    public ResponseEntity<Map<String, Object>> handleSessaoEncerrada(SessaoVotacaoEncerradaException e) {
        log.warn("Sessão de votação encerrada: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }
    
    @ExceptionHandler(AssociadoJaVotouException.class)
    public ResponseEntity<Map<String, Object>> handleAssociadoJaVotou(AssociadoJaVotouException e) {
        log.warn("Associado já votou: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.CONFLICT, e.getMessage());
    }
    
    @ExceptionHandler(AssociadoNaoAptoException.class)
    public ResponseEntity<Map<String, Object>> handleAssociadoNaoApto(AssociadoNaoAptoException e) {
        log.warn("Associado não apto: {}", e.getMessage());
        return buildErrorResponse(HttpStatus.FORBIDDEN, e.getMessage());
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException e) {
        log.warn("Erro de validação: {}", e.getMessage());
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
        
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("error", "Erro de validação");
        response.put("message", "Dados inválidos");
        response.put("errors", errors);
        
        return ResponseEntity.badRequest().body(response);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception e) {
        log.error("Erro inesperado", e);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor");
    }
    
    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", status.getReasonPhrase());
        response.put("message", message);
        
        return ResponseEntity.status(status).body(response);
    }
}
