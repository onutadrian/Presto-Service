package ro.newtab.menteno.core.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.FORBIDDEN)
public class OnboardingCompletedException extends Exception {
    public OnboardingCompletedException(String message) {
        super(message);
    }
}
