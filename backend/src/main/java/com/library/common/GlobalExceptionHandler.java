package com.library.common;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<?> handleBusiness(BusinessException ex) { return ResponseEntity.status(statusFor(ex.code())).body(ApiResponse.error(ex.code(), ex.getMessage())); }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) { return ResponseEntity.badRequest().body(ApiResponse.error("INVALID_PARAM", "Validation failed")); }
  @ExceptionHandler(Exception.class)
  public ResponseEntity<?> handleUnexpected(Exception ex) { return ResponseEntity.internalServerError().body(ApiResponse.error("INTERNAL_ERROR", "Internal error")); }
  private HttpStatus statusFor(String code) {
    if (code.equals("NOT_FOUND")) { return HttpStatus.NOT_FOUND; }
    if (code.equals("CONFLICT")) { return HttpStatus.CONFLICT; }
    if (code.equals("FORBIDDEN")) { return HttpStatus.FORBIDDEN; }
    if (code.equals("INVALID_PARAM")) { return HttpStatus.BAD_REQUEST; }
    return HttpStatus.INTERNAL_SERVER_ERROR;
  }
}
