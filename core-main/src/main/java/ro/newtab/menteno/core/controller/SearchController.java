package ro.newtab.menteno.core.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ro.newtab.menteno.core.authentication.model.UserDetailsImpl;
import ro.newtab.menteno.core.authentication.model.enumeration.ERole;
import ro.newtab.menteno.core.common.exception.BadRequestException;
import ro.newtab.menteno.core.common.exception.ErrorCodeEnum;
import ro.newtab.menteno.core.common.service.WorkOrderService;
import ro.newtab.menteno.core.common.utilities.RoleHelper;
import ro.newtab.menteno.core.db.enumeration.SearchResponseType;
import ro.newtab.menteno.core.db.model.WorkOrder;
import ro.newtab.menteno.core.dto.response.SearchResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/search")
@RequiredArgsConstructor
@Log4j2
public class SearchController {

    private final WorkOrderService workOrderService;

    @GetMapping(produces = "application/json")
    @PreAuthorize("hasRole('ROLE_TENANT_ADMIN') OR hasRole('ROLE_TENANT_LEAD') OR hasRole('ROLE_TENANT_RECEPTION')")
    public ResponseEntity<List<SearchResponse>> search(Authentication auth, @RequestParam(name = "q") String query) throws BadRequestException {
        if (query.length() < 2) {
            throw new BadRequestException("Query parameter should contain minimum 2 characters", ErrorCodeEnum.INVALID_REQUEST_PARAMETER.getValue());
        }

        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        List<SearchResponse> response = new ArrayList<>();
        if (RoleHelper.hasRole(userDetails.getAuthorities(), ERole.ROLE_TENANT_ADMIN)) {
            List<WorkOrder> workOrders = workOrderService.findByDescription(query);
            for (WorkOrder workOrder : workOrders) {
                SearchResponse searchResponse = new SearchResponse();
                searchResponse.setTitle(workOrder.getDescription().substring(0, Math.min(workOrder.getDescription().length(), 50)));
                searchResponse.setDescription(workOrder.getDescription());
                searchResponse.setType(SearchResponseType.WORK_ORDER);

                response.add(searchResponse);
            }
        } else if (RoleHelper.hasRole(userDetails.getAuthorities(), ERole.ROLE_TENANT_LEAD)) {

        }

        response.sort(Comparator.comparing(SearchResponse::getTitle));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
