package painttracker.unit.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import painttracker.common.UnitStatus;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UnitResponse {

    private Long id;

    private String name;

    private String description;

    private UnitStatus status;

    private String photoUrl;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
