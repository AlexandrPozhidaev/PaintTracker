package painttracker.unit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import painttracker.common.UnitStatus;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUnitRequest {

    @NotBlank(message = "Название не может быть пустым")
    @Size(max = 100, message = "Название не должно превышать 100 символов")
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Статус обязателен")
    private UnitStatus status;

    @Size(max = 500)
    private String photoUrl;

}
