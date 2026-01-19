package ro.newtab.menteno.core.common.service.impl;

import io.minio.*;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.exception.BucketNotFoundException;
import ro.newtab.menteno.core.common.service.FileStorageService;
import ro.newtab.menteno.core.dto.response.FileDownloadResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Service
@RequiredArgsConstructor
@Log4j2
public class FileStorageServiceImpl implements FileStorageService {

    private final MinioClient minioClient;
    private final AppProperties appProperties;

    @Override
    public String processFileUpload(byte[] fileData, String fileName, String contentType, String bucket) throws BucketNotFoundException, IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(fileData);

        boolean found;
        try {
            found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (found) {
                minioClient.putObject(
                        PutObjectArgs.builder().bucket(bucket).object(fileName).stream(
                                        bais, bais.available(), -1)
                                .contentType(contentType)
                                .build());

                return fileName;
            } else {
                throw new BucketNotFoundException(bucket);
            }

        } catch (ErrorResponseException | InvalidResponseException | InsufficientDataException | InternalException |
                 InvalidKeyException | IOException | NoSuchAlgorithmException | ServerException |
                 XmlParserException e) {
            log.error(e);
        }

        bais.close();
        return null;
    }

    @Override
    public FileDownloadResponse downloadFile(String fileName, String bucket) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        StatObjectResponse objectStat =
                minioClient.statObject(
                        StatObjectArgs.builder().bucket(bucket).object(fileName).build());

        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(fileName)
                        .build())) {
            ByteArrayResource resource = new ByteArrayResource(stream.readAllBytes());

            FileDownloadResponse response = new FileDownloadResponse();
            response.setFileName(fileName);
            response.setContentType(MediaType.parseMediaType(objectStat.contentType()));
            response.setContentLength(objectStat.size());
            response.setContent(resource);

            return response;
        }
    }
}
