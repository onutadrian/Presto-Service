package ro.newtab.menteno.core.db.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ro.newtab.menteno.core.db.key.WorkOrderStatisticCompositeKey;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "work_order_statistic")
public class WorkOrderStatistic {
    @EmbeddedId
    private WorkOrderStatisticCompositeKey id;
    @Column
    private Short statusAssigned;
    @Column
    private Short statusResolved;
    @Column
    private Short statusLate;
    @Column
    private Short statusStarted;
    @Column
    private Short priorityNormal;
    @Column
    private Short priorityUrgent;
}
