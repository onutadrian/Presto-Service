package ro.newtab.menteno.core.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@Getter
@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class BadRequestException extends Exception {
    private int code;

    public BadRequestException(String message, Integer code) {
        super(message);
        this.code = code;
    }
}
