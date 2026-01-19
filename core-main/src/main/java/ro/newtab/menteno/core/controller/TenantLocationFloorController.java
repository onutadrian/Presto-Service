package ro.newtab.menteno.core.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ro.newtab.menteno.core.common.service.TenantLocationFloorService;
import ro.newtab.menteno.core.db.model.TenantLocationFloor;
import ro.newtab.menteno.core.dto.response.TenantLocationFloorSearchResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/floors")
@RequiredArgsConstructor
@Log4j2
public class TenantLocationFloorController {
    private final TenantLocationFloorService tenantLocationFloorService;

    @GetMapping(produces = "application/json", value = "/search")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<TenantLocationFloorSearchResponse>> searchFloor(@RequestParam UUID location, @RequestParam(required = false) String name) {
        Iterable<TenantLocationFloor> tenantLocationFloors = tenantLocationFloorService.search(location, name);

        List<TenantLocationFloorSearchResponse> response = new ArrayList<>();
        for (TenantLocationFloor tenantLocationFloor : tenantLocationFloors) {
            TenantLocationFloorSearchResponse tenantLocationFloorSearchResponse = new TenantLocationFloorSearchResponse();
            tenantLocationFloorSearchResponse.setId(tenantLocationFloor.getId());
            tenantLocationFloorSearchResponse.setName(tenantLocationFloor.getName());

            response.add(tenantLocationFloorSearchResponse);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
