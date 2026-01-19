package ro.newtab.menteno.core.common.service;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import ro.newtab.menteno.core.db.model.TenantLocationFloorRoom;
import ro.newtab.menteno.core.dto.request.CreateReportDataRequest;

import java.util.List;

public interface DocumentService {
    ResponseEntity<Resource> downloadQrCodes(String url, List<TenantLocationFloorRoom> roomList, String language) throws Exception;

    ResponseEntity<Resource> downloadReport(CreateReportDataRequest reportData, String language) throws Exception;
}
