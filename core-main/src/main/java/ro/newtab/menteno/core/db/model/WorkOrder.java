package ro.newtab.menteno.core.db.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.db.key.WorkOrderUserCompositeKey;
import ro.newtab.menteno.core.dto.WorkOrderDTO;
import ro.newtab.menteno.core.dto.WorkOrderHistoryDTO;
import ro.newtab.menteno.core.dto.WorkOrderPhotoDTO;
import ro.newtab.menteno.core.dto.response.TeamMemberStatusResponse;
import ro.newtab.menteno.core.dto.response.WorkOrderListResponse;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "work_order")
public class WorkOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "text")
    private String description;
    @Column(name = "tenant_location_id")
    private UUID location;
    @Column(name = "priority", columnDefinition = "int2")
    private WorkOrderPriority priority;
    @Column(name = "status", columnDefinition = "int2")
    private WorkOrderStatus status;
    @Column
    private LocalDateTime lastModified;
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "tenant_category_id")
    @Fetch(value = FetchMode.JOIN)
    private TenantCategory category;
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "room_id")
    @Fetch(value = FetchMode.JOIN)
    private TenantLocationFloorRoom room;
    @OneToMany(mappedBy = "id.workOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkOrderUser> workOrderUsers = new HashSet<>();
    @OneToMany(
            mappedBy = "workOrder",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @jakarta.persistence.OrderBy(value = "creationDate")
    private List<WorkOrderHistory> history = new ArrayList<>();
    @OneToMany(
            mappedBy = "workOrder",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<WorkOrderPhoto> photos = new ArrayList<>();
    @Column
    private UUID tenantId;

    public WorkOrderDTO toDTO(String language, boolean includeHistory, boolean includePhotos) {
        WorkOrderDTO workOrderDTO = new WorkOrderDTO();
        workOrderDTO.setId(id);
        workOrderDTO.setDescription(description);
        if (room != null) {
            workOrderDTO.setRoom(room.toDTO(true));
        }
        workOrderDTO.setCategory(category.toDTO(language));
        workOrderDTO.setStatus(status);
        workOrderDTO.setPriority(priority);
        workOrderDTO.setLastModified(lastModified);
        if (room.getTenantLocationFloor() != null && room.getTenantLocationFloor().getTenantLocation() != null) {
            workOrderDTO.setLocationName(room.getTenantLocationFloor().getTenantLocation().getName());
        }

        List<TeamMemberStatusResponse> team = new ArrayList<>();
        for (WorkOrderUser user : workOrderUsers) {
            if (user.getFinishedAt() == null || status.equals(WorkOrderStatus.RESOLVED)) {
                TeamMemberStatusResponse teamMember = new TeamMemberStatusResponse();
                teamMember.setId(user.getId().getUser().getId());
                teamMember.setName(user.getId().getUser().getFirstName() + " " + user.getId().getUser().getLastName());
                teamMember.setProfileImage(user.getId().getUser().getProfileImage());
                team.add(teamMember);
            }
        }
        workOrderDTO.setTeam(team);

        List<WorkOrderHistoryDTO> workOrderHistoryList = new ArrayList<>();
        for (WorkOrderHistory workOrderHistory : history) {
            if (workOrderHistory.getStatus().equals(WorkOrderStatus.NEW)) {
                workOrderDTO.setCreatedDate(workOrderHistory.getCreationDate());
            } else if (workOrderHistory.getStatus().equals(WorkOrderStatus.STARTED)) {
                workOrderDTO.setAssignDate(workOrderHistory.getCreationDate());
            } else if (workOrderHistory.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                workOrderDTO.setLastModifiedBy(workOrderHistory.getModifiedBy().getFirstName() + " " + workOrderHistory.getModifiedBy().getLastName());
                workOrderDTO.setComment(workOrderHistory.getComment());
            }
            workOrderHistoryList.add(workOrderHistory.toDTO());
        }

        if (includeHistory) {
            workOrderDTO.setHistory(workOrderHistoryList);
        }

        if (includePhotos) {
            List<WorkOrderPhotoDTO> workOrderPhotoList = new ArrayList<>();
            for (WorkOrderPhoto workOrderPhoto : photos) {
                workOrderPhotoList.add(workOrderPhoto.toDTO());
            }

            workOrderDTO.setPhotos(workOrderPhotoList);
        }

        return workOrderDTO;
    }

    public WorkOrderListResponse toListResponse(String language, boolean includeRoom) {
        WorkOrderListResponse workOrderListResponse = new WorkOrderListResponse();
        workOrderListResponse.setId(id);
        workOrderListResponse.setDescription(description);
        workOrderListResponse.setPriority(priority);
        workOrderListResponse.setStatus(status);
        if (room.getTenantLocationFloor() != null && room.getTenantLocationFloor().getTenantLocation() != null) {
            workOrderListResponse.setLocationName(room.getTenantLocationFloor().getTenantLocation().getName());
        }
        if (category != null) {
            workOrderListResponse.setCategory(category.toSearchResponse(language).getName());
        }

        if (history != null) {
            LocalDateTime creationDateTime = null;
            LocalDateTime assignDateTime = null;
            LocalDateTime startDateTime = null;
            LocalDateTime resolutionDateTime = null;

            for (WorkOrderHistory workOrderHistory : history) {
                if (workOrderHistory.getStatus().equals(WorkOrderStatus.NEW)) {
                    creationDateTime = workOrderHistory.getCreationDate();
                } else if (workOrderHistory.getStatus().equals(WorkOrderStatus.ASSIGNED)) {
                    assignDateTime = workOrderHistory.getCreationDate();
                } else if (workOrderHistory.getStatus().equals(WorkOrderStatus.STARTED)) {
                    startDateTime = workOrderHistory.getCreationDate();
                } else if (workOrderHistory.getStatus().equals(WorkOrderStatus.RESOLVED)) {
                    resolutionDateTime = workOrderHistory.getCreationDate();
                }
            }

            if (status.equals(WorkOrderStatus.RESOLVED) && startDateTime != null && resolutionDateTime != null) {
                workOrderListResponse.setResolutionTime(calculateDurationAsHoursAndMinutes(startDateTime, resolutionDateTime));
            } else if (status.equals(WorkOrderStatus.STARTED) && startDateTime != null) {
                workOrderListResponse.setCurrentWorkTime(calculateDurationAsString(startDateTime, LocalDateTime.now()));
            } else if (status.equals(WorkOrderStatus.LATE) && assignDateTime != null) {
                workOrderListResponse.setCurrentWorkTime(calculateDurationAsString(assignDateTime, LocalDateTime.now()));
            }
            workOrderListResponse.setStartDateTime(startDateTime);
            workOrderListResponse.setCreationDateTime(creationDateTime);

        }

        List<TeamMemberStatusResponse> team = new ArrayList<>();
        if (workOrderUsers != null) {
            for (WorkOrderUser workOrderUser : workOrderUsers) {
                if (workOrderUser.getFinishedAt() == null || status.equals(WorkOrderStatus.RESOLVED)) {
                    TeamMemberStatusResponse teamMemberStatusResponse = new TeamMemberStatusResponse();
                    teamMemberStatusResponse.setId(workOrderUser.getId().getUser().getId());
                    teamMemberStatusResponse.setName(workOrderUser.getId().getUser().getFirstName() + " " + workOrderUser.getId().getUser().getLastName());
                    teamMemberStatusResponse.setProfileImage(workOrderUser.getId().getUser().getProfileImage());
                    team.add(teamMemberStatusResponse);
                }
            }
        }
        workOrderListResponse.setTeam(team);

        if (includeRoom) {
            workOrderListResponse.setRoom(room.toDTO(true));
        }

        return workOrderListResponse;
    }

    public void addHistory(WorkOrderHistory workOrderHistory) {
        history.add(workOrderHistory);
        workOrderHistory.setWorkOrder(this);
    }

    public void addPhoto(WorkOrderPhoto workOrderPhoto) {
        photos.add(workOrderPhoto);
        workOrderPhoto.setWorkOrder(this);
    }

    public void addWorkOrderUser(User user) {
        WorkOrderUser workOrderUser = null;
        LocalDateTime now = LocalDateTime.now();

        for (WorkOrderUser wou : workOrderUsers) {
            if (wou.getId().getUser().equals(user)) {
                workOrderUser = wou;
                break;
            }
        }

        if (workOrderUser != null) {
            if (this.getStatus() != null) {
                if (this.getStatus().equals(WorkOrderStatus.ASSIGNED)) {
                    workOrderUser.setAssignedAt(now);
                } else if (this.getStatus().equals(WorkOrderStatus.STARTED) || this.getStatus().equals(WorkOrderStatus.LATE)) {
                    workOrderUser.setAssignedAt(now);
                    workOrderUser.setStartedAt(now);
                    workOrderUser.setFinishedAt(null);
                }
            }
        } else {
            workOrderUser = new WorkOrderUser();
            WorkOrderUserCompositeKey workOrderUserCompositeKey = new WorkOrderUserCompositeKey();
            workOrderUserCompositeKey.setWorkOrder(this);
            workOrderUserCompositeKey.setUser(user);
            workOrderUser.setId(workOrderUserCompositeKey);

            if (this.getStatus() != null) {
                if (this.getStatus().equals(WorkOrderStatus.ASSIGNED)) {
                    workOrderUser.setAssignedAt(now);
                } else if (this.getStatus().equals(WorkOrderStatus.STARTED) || this.getStatus().equals(WorkOrderStatus.LATE)) {
                    workOrderUser.setAssignedAt(now);
                    workOrderUser.setStartedAt(now);
                    workOrderUser.setAssignedToStart(0);
                }
            }

            workOrderUsers.add(workOrderUser);
        }
    }

    public void removeWorkOrderUser(WorkOrderUser workOrderUser) {
        if (workOrderUser.getFinishedAt() == null) {
            workOrderUser.setFinishedAt(LocalDateTime.now());
            if (workOrderUser.getStartedAt() != null) {
                if (workOrderUser.getAssignedAt() != null) {
                    long diffInMinutes = ChronoUnit.MINUTES.between(workOrderUser.getStartedAt(), workOrderUser.getFinishedAt());
                    workOrderUser.setAssignedToStart(diffInMinutes + workOrderUser.getAssignedToStart());
                }
                long diffInMinutes2 = ChronoUnit.MINUTES.between(workOrderUser.getStartedAt(), workOrderUser.getFinishedAt());
                workOrderUser.setDuration(diffInMinutes2 + workOrderUser.getDuration());
            }
        }
    }

    private String calculateDurationAsString(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        Duration duration = Duration.between(dateTime1, dateTime2);
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        return String.format("%02d:%02d", hours, minutes);
    }

    private String calculateDurationAsHoursAndMinutes(LocalDateTime dateTime1, LocalDateTime dateTime2) {
        Duration duration = Duration.between(dateTime1, dateTime2);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;

        String result;
        if (hours == 0) {
            result = minutes + "m";
        } else {
            result = hours + "h" + minutes + "m";
        }
        return result;
    }
}
