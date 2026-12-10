package painttracker.unit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import painttracker.common.UnitStatus;

import java.util.List;

public interface  UnitRepository extends JpaRepository<Unit, Long> {

    Page<Unit> findAllByStatus(UnitStatus status, Pageable pageable);

    @Query("select u.status as status, count(u) as count from Unit u group by u.status")
    List<StatusCountView> countGroupByStatus();

    interface StatusCountView {
        UnitStatus getStatus();

        long getCount();
    }

}
