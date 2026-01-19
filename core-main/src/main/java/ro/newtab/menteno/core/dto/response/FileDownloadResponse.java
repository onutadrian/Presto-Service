package ro.newtab.menteno.core.dto.response;

import lombok.Data;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;

@Data
public class FileDownloadResponse {
    private String fileName;
    private MediaType contentType;
    private long contentLength;
    private ByteArrayResource content;
}
