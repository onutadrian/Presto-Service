package ro.newtab.menteno.core.db.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import ro.newtab.menteno.core.db.key.WorkOrderUserCompositeKey;

import java.time.LocalDateTime;

@Entity
@Table(name = "work_order_user")
@Getter
@Setter
public class WorkOrderUser {
    @EmbeddedId
    private WorkOrderUserCompositeKey id;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    private long duration;
    private long assignedToStart;
}

