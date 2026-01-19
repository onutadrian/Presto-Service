package ro.newtab.menteno.core.common.service;

import io.minio.errors.*;
import ro.newtab.menteno.core.common.exception.BucketNotFoundException;
import ro.newtab.menteno.core.dto.response.FileDownloadResponse;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public interface FileStorageService {
    String processFileUpload(byte[] fileData, String fileName, String contentType, String bucket) throws BucketNotFoundException, IOException;

    FileDownloadResponse downloadFile(String fileName, String bucket) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException;
}
