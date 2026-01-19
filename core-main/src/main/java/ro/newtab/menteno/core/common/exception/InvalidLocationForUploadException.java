package ro.newtab.menteno.core.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.FORBIDDEN)
public class InvalidLocationForUploadException extends Exception {
    public InvalidLocationForUploadException(String message) {
        super(message);
    }
}
