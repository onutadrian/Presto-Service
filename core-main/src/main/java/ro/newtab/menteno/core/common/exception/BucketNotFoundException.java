package ro.newtab.menteno.core.common.exception;

public class BucketNotFoundException extends FileManagerException {
    public BucketNotFoundException(String bucketName) {
        super("Bucket with name '" + bucketName + "' was not found!");
    }
}
