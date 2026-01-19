package ro.newtab.menteno.core.common.service.impl;

import hr.ngs.templater.DocumentFactory;
import hr.ngs.templater.TemplateDocument;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.coobird.thumbnailator.Thumbnails;
import net.glxn.qrgen.javase.QRCode;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import ro.newtab.menteno.core.common.exception.EntityNotFoundException;
import ro.newtab.menteno.core.common.service.DocumentService;
import ro.newtab.menteno.core.common.service.FileStorageService;
import ro.newtab.menteno.core.common.utilities.ImageLib;
import ro.newtab.menteno.core.db.enumeration.DocumentTypeEnum;
import ro.newtab.menteno.core.db.model.DocumentTemplate;
import ro.newtab.menteno.core.db.model.TenantLocationFloorRoom;
import ro.newtab.menteno.core.db.repository.DocumentTemplateRepository;
import ro.newtab.menteno.core.dto.request.CreateReportDataRequest;
import ro.newtab.menteno.core.dto.request.QRCodesRequest;
import ro.newtab.menteno.core.dto.request.RoomRequest;
import ro.newtab.menteno.core.dto.response.FileDownloadResponse;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Log4j2
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentTemplateRepository documentTemplateRepository;
    private final FileStorageService fileStorageService;
    private final DocumentFactory documentFactory;

    @Override
    public ResponseEntity<Resource> downloadQrCodes(String url, List<TenantLocationFloorRoom> roomList, String language) throws Exception {
        DocumentTemplate template = getDocumentTemplate(DocumentTypeEnum.QRS, language);
        String fileName = "qr-codes-" + UUID.randomUUID() + "." + template.getFileType();

        QRCodesRequest request = new QRCodesRequest();
        List<RoomRequest> rooms = new ArrayList<>();
        for (TenantLocationFloorRoom room : roomList) {
            RoomRequest roomRequest = new RoomRequest();
            roomRequest.setNumber(room.getName());
            roomRequest.setQr(generateQRCodeImage(url + "/guest?uuid=" + room.getQrCode()));
            if (room.getTenantLocationFloor().getTenantLocation().getLogoImageContent() != null) {
                roomRequest.setLogo(generateLogoImage(room.getTenantLocationFloor().getTenantLocation().getLogoImageContent()));
            }
            rooms.add(roomRequest);
        }
        request.setRooms(rooms);
        byte[] content = processDocumentTemplate(template, request, fileName);

        ByteArrayResource resource = new ByteArrayResource(content);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + fileName)
                .contentType(MediaType.parseMediaType(template.getContentType()))
                .contentLength(content.length)
                .body(resource);

    }

    @Override
    public ResponseEntity<Resource> downloadReport(CreateReportDataRequest reportData, String language) throws Exception {
        DocumentTemplate template = getDocumentTemplate(DocumentTypeEnum.REPORT, language);
        String fileName = "report-" + UUID.randomUUID() + "." + template.getFileType();

        byte[] content = processDocumentTemplate(template, reportData, fileName);

        ByteArrayResource resource = new ByteArrayResource(content);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + fileName)
                .contentType(MediaType.parseMediaType(template.getContentType()))
                .contentLength(content.length)
                .body(resource);
    }

    private DocumentTemplate getDocumentTemplate(DocumentTypeEnum documentType, String language) throws EntityNotFoundException {
        return documentTemplateRepository.findByActiveAndDocumentTypeAndLanguage(true, documentType, language).orElseThrow(() -> new EntityNotFoundException("Entity not found"));

    }

    private byte[] processDocumentTemplate(DocumentTemplate documentTemplate, Object content, String fileName) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        FileDownloadResponse templateFile = fileStorageService.downloadFile(documentTemplate.getFileName(), documentTemplate.getBucket());

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        TemplateDocument tpl = documentFactory.open(templateFile.getContent().getInputStream(), documentTemplate.getFileType(), bos);

        final Long startTime = System.currentTimeMillis();
        log.info("Generating document");

        tpl.process(content);
        tpl.close();

        final Long endTime = System.currentTimeMillis();
        log.info("Finished generating document in " + (endTime - startTime) + "ms");
        bos.close();

        return bos.toByteArray();
    }

    private BufferedImage generateQRCodeImage(String text) throws Exception {
        ByteArrayOutputStream stream = QRCode.from(text)
                .withSize(170, 170)
                .stream();
        ByteArrayInputStream bis = new ByteArrayInputStream(stream.toByteArray());

        return convertByteArrayToBufferedImage(bis);
    }

    private BufferedImage generateLogoImage(byte[] content) throws Exception {
        byte[] data = ImageLib.decompressBytes(content);
        ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        Thumbnails.of(inputStream).size(150, 100).toOutputStream(os);

        return convertByteArrayToBufferedImage(new ByteArrayInputStream(os.toByteArray()));
    }

    private BufferedImage convertByteArrayToBufferedImage(ByteArrayInputStream buffer) throws IOException {
        BufferedImage bufferedImage = ImageIO.read(buffer);
        buffer.close();

        return bufferedImage;
    }
}
