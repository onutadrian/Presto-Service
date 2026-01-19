package ro.newtab.menteno.core.common.exception;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.io.StringWriter;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    protected ResponseEntity<Object> handleEntityNotFound(
            EntityNotFoundException ex) {
        ApiError apiError = new ApiError(HttpStatus.NOT_FOUND);
        apiError.setMessage(ex.getMessage());
        return new ResponseEntity<>(apiError, apiError.getStatus());
    }

    @ExceptionHandler({BadRequestException.class})
    protected ResponseEntity<Object> handleBadRequest(Exception ex) {
        ApiError apiError = new ApiError(HttpStatus.BAD_REQUEST);
        apiError.setMessage(ex.getMessage());

        if (ex instanceof BadRequestException) {
            apiError.setCode(((BadRequestException) ex).getCode());
        }
        return new ResponseEntity<>(apiError, apiError.getStatus());

    }

    @ExceptionHandler({OnboardingCompletedException.class, InvalidLocationForUploadException.class})
    protected ResponseEntity<Object> handleForbidden(Exception ex) {
        ApiError apiError = new ApiError(HttpStatus.FORBIDDEN);
        apiError.setMessage(ex.getMessage());
        return new ResponseEntity<>(apiError, apiError.getStatus());
    }

    @ExceptionHandler({DataAccessException.class})
    protected ResponseEntity<Object> handleDatabaseException(Exception ex) {
        ApiError apiError = new ApiError(HttpStatus.BAD_REQUEST);
        StringWriter sw = new StringWriter();
        logger.error(ex);
        apiError.setMessage("A database error has occurred, check the logs for details.");
        return new ResponseEntity<>(apiError, apiError.getStatus());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        ApiError apiError = new ApiError(status);
        apiError.setMessage("There are " + (ex.getBindingResult().getFieldErrors().size()
                + ex.getBindingResult().getGlobalErrors().size()) + " validation errors");
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            apiError.getErrors().add(new ValidationError(fieldError.getField(), fieldError.getDefaultMessage()));
        }

        for (ObjectError objectError : ex.getGlobalErrors()) {
            apiError.getErrors().add(new ValidationError(objectError.getObjectName(), objectError.getDefaultMessage()));
        }
        return new ResponseEntity<>(apiError, status);
    }
}
