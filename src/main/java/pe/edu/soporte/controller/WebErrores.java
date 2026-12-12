package pe.edu.soporte.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.soporte.service.NegocioException;
@ControllerAdvice(assignableTypes=WebController.class)
public class WebErrores {
 @ExceptionHandler(Exception.class) public String error(Exception e,Model m,HttpServletResponse response){
  int status=e instanceof NegocioException n?n.status:e instanceof org.springframework.dao.DataIntegrityViolationException || e instanceof org.springframework.dao.OptimisticLockingFailureException?409:400;
  response.setStatus(status);m.addAttribute("codigo",status);
  m.addAttribute("error",e instanceof NegocioException || e instanceof IllegalArgumentException?e.getMessage():"Revise los datos. Puede existir un registro vinculado o un cambio concurrente.");return "error";
 }
}
