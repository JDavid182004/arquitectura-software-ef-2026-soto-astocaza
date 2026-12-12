package pe.edu.soporte.controller;

import java.time.Instant;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.dao.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import pe.edu.soporte.service.NegocioException;
import pe.edu.soporte.dto.Datos.ErrorApi;
@RestControllerAdvice(assignableTypes=ApiController.class)
public class ApiErrores {
 @ExceptionHandler(NegocioException.class) public ResponseEntity<ErrorApi> negocio(NegocioException e){return respuesta(e.status,e.codigo,e.getMessage());}
 @ExceptionHandler(OptimisticLockingFailureException.class) public ResponseEntity<ErrorApi> version(Exception e){return respuesta(409,"VERSION_OBSOLETA","La solicitud cambió. Recargue y vuelva a intentar");}
 @ExceptionHandler(DataIntegrityViolationException.class) public ResponseEntity<ErrorApi> duplicado(Exception e){return respuesta(409,"RESTRICCION_DATOS","Duplicidad o registro vinculado");}
 @ExceptionHandler({MethodArgumentNotValidException.class, org.springframework.validation.BindException.class,
  org.springframework.http.converter.HttpMessageNotReadableException.class,org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
  org.springframework.web.bind.MissingRequestHeaderException.class,IllegalArgumentException.class})
 public ResponseEntity<ErrorApi> invalido(Exception e){
  String mensaje="Entrada inválida. Revise campos, tipos y valores obligatorios";
  if(e instanceof MethodArgumentNotValidException v) mensaje=v.getBindingResult().getFieldErrors().stream().map(f->f.getField()+": "+f.getDefaultMessage()).collect(java.util.stream.Collectors.joining("; "));
  else if(e instanceof IllegalArgumentException)mensaje=e.getMessage();
  return respuesta(400,"ENTRADA_INVALIDA",mensaje);
 }
 @ExceptionHandler(Exception.class) public ResponseEntity<ErrorApi> interno(Exception e){org.slf4j.LoggerFactory.getLogger(getClass()).error("Error interno API",e);return respuesta(500,"ERROR_INTERNO","No se pudo completar la operación");}
 private ResponseEntity<ErrorApi> respuesta(int status,String codigo,String mensaje){return ResponseEntity.status(status).body(new ErrorApi(codigo,mensaje,Instant.now()));}
}
