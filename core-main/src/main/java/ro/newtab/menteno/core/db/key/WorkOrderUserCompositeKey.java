package ro.newtab.menteno.core.db.key;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ro.newtab.menteno.core.authentication.model.User;
import ro.newtab.menteno.core.db.model.TenantCategory;
import ro.newtab.menteno.core.db.model.TenantLocation;
import ro.newtab.menteno.core.db.model.WorkOrder;

import java.io.Serializable;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Embeddable
public class WorkOrderUserCompositeKey implements Serializable {
    @ManyToOne
    @JoinColumn(name = "work_order_id")
    private WorkOrder workOrder;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkOrderUserCompositeKey that = (WorkOrderUserCompositeKey) o;
        return Objects.equals(workOrder, that.workOrder) && Objects.equals(user, that.user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workOrder, user);
    }
}
