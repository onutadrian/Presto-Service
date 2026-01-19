package ro.newtab.menteno.core.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.authentication.service.UserService;
import ro.newtab.menteno.core.common.config.AppProperties;
import ro.newtab.menteno.core.common.service.DocumentService;
import ro.newtab.menteno.core.common.service.TenantRoomService;
import ro.newtab.menteno.core.db.model.TenantLocationFloorRoom;
import ro.newtab.menteno.core.dto.response.TenantLocationFloorRoomSearchResponse;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/rooms")
@RequiredArgsConstructor
@Log4j2
public class TenantLocationFloorRoomController {
    private final TenantRoomService tenantRoomService;
    private final DocumentService documentService;
    private final UserService userService;
    private final AppProperties appProperties;

    @GetMapping(produces = "application/json", value = "/search")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<TenantLocationFloorRoomSearchResponse>> searchFloor(@RequestParam Long floor, @RequestParam(required = false) Integer name) {
        Iterable<TenantLocationFloorRoom> tenantLocationRooms = tenantRoomService.search(floor, name);

        List<TenantLocationFloorRoomSearchResponse> response = new ArrayList<>();
        for (TenantLocationFloorRoom tenantLocationFloor : tenantLocationRooms) {
            TenantLocationFloorRoomSearchResponse tenantLocationFloorRoomSearchResponse = new TenantLocationFloorRoomSearchResponse();
            tenantLocationFloorRoomSearchResponse.setId(tenantLocationFloor.getId());
            tenantLocationFloorRoomSearchResponse.setName(tenantLocationFloor.getName() + "");

            response.add(tenantLocationFloorRoomSearchResponse);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/download-qr")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<Resource> downloadQr(HttpServletRequest request, Principal principal) throws Exception {
        User user = userService.find(principal.getName());

        List<TenantLocationFloorRoom> rooms = tenantRoomService.getAll(user.getSelectedLocation());
        String url = request.getScheme() + "://" + appProperties.getWebAppURL();
        return documentService.downloadQrCodes(url, rooms, user.getLanguage());
    }
}
