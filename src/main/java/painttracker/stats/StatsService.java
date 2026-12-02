package painttracker.stats;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import painttracker.common.UnitStatus;
import painttracker.stats.dto.StatsResponse;
import painttracker.unit.UnitRepository;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsService {

    private final UnitRepository unitRepository;

    @Transactional(readOnly = true)
    public StatsResponse getStats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (UnitStatus s : UnitStatus.values()) {
            byStatus.put(s.name(), 0L);
        }
        unitRepository.countGroupByStatus()
                .forEach(v -> byStatus.put(v.getStatus().name(), v.getCount()));

        log.debug("Статистика собрана: total={}, byStatus={}", unitRepository.count(), byStatus);
        return new StatsResponse(unitRepository.count(), byStatus);
    }
}