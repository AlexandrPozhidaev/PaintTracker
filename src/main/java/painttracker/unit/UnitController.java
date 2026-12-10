package painttracker.unit;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import painttracker.common.UnitStatus;
import painttracker.unit.dto.CreateUnitRequest;
import painttracker.unit.dto.UnitResponse;
import painttracker.unit.dto.UpdateStatusRequest;
import painttracker.unit.dto.UpdateUnitRequest;

@RestController
@RequestMapping("/api/v1/units")
@RequiredArgsConstructor
public class UnitController {

    private final UnitService unitService;

    @GetMapping
    public Page<UnitResponse> getAll(
            @RequestParam(required = false) UnitStatus status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return unitService.getAll(status, pageable);
    }

    @GetMapping("/{id}")
    public UnitResponse getById(@PathVariable Long id) {
        return unitService.getById(id);
    }

    @PostMapping
    public ResponseEntity<UnitResponse> create(@Valid @RequestBody CreateUnitRequest request,
                                               UriComponentsBuilder uriBuilder) {
        var created = unitService.create(request);
        var location = uriBuilder.path("/api/v1/units/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UnitResponse uploadPhoto(@PathVariable Long id,
                                    @RequestParam("file") MultipartFile file) {
        return unitService.uploadPhoto(id, file);
    }

    @PutMapping("/{id}")
    public UnitResponse update(@PathVariable Long id,
                               @Valid @RequestBody UpdateUnitRequest request) {
        return unitService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    public UnitResponse updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody UpdateStatusRequest request) {
        return unitService.updateStatus(id, request.getStatus());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        unitService.delete(id);
    }

}
