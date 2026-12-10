package painttracker.stats.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class StatsResponse {

    private long count;

    private Map<String, Long> byStatus;

    public StatsResponse(long count, Map<String, Long> byStatus) {
        this.count = count;
        this.byStatus = byStatus;
    }

}
