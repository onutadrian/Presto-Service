package ro.newtab.menteno.core.dto.response;

import lombok.Data;

@Data
public class EfficiencyResult {
    private long efficiencyNormal = 0;
    private long efficiencyUrgent = 0;
}
