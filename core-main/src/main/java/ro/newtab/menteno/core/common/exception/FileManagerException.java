package ro.newtab.menteno.core.common.exception;

public class FileManagerException extends Exception {
    public FileManagerException(String errorMessage) {
        super(errorMessage);
    }

    public FileManagerException(String errorMessage, Throwable err) {
        super(errorMessage, err);
    }
}
