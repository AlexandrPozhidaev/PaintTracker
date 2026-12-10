package painttracker.unit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import painttracker.common.UnitStatus;
import painttracker.common.exception.ResourceNotFoundException;
import painttracker.common.storage.FileStorageService;
import painttracker.unit.dto.CreateUnitRequest;
import painttracker.unit.dto.UnitResponse;
import painttracker.unit.dto.UpdateUnitRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnitService {

    private final UnitRepository unitRepository;

    private final UnitMapper unitMapper;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public Page<UnitResponse> getAll(UnitStatus status, Pageable pageable) {
        log.debug("Получение списка юнитов: status {}, page {}, size {}",
                status, pageable.getPageNumber(), pageable.getPageSize());
        Page<Unit> page;
        if (status == null) {
            page = unitRepository.findAll(pageable);
        } else {
            page = unitRepository.findAllByStatus(status, pageable);
        }
        return page.map(unitMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UnitResponse getById(Long id) {
        log.debug("Получение юнита: id {}", id);
        return unitMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public UnitResponse create(CreateUnitRequest request) {
        log.info("Создание юнита: {}, status: {}", request.getName(), request.getStatus());
        Unit unit = unitMapper.toEntity(request);
        return unitMapper.toResponse(unitRepository.save(unit));
    }

    @Transactional
    public UnitResponse update(Long id, UpdateUnitRequest request) {
        Unit unit = findOrThrow(id);
        log.info("Обновление юнита: id {}", id);
        unitMapper.updateEntityFromRequest(request, unit);
        return unitMapper.toResponse(unit);
    }

    @Transactional
    public UnitResponse updateStatus(Long id, UnitStatus status) {
        Unit unit = findOrThrow(id);
        log.info("Смена статуса: id={}: {} -> {}", id, unit.getStatus(), status);
        unit.setStatus(status);
        return unitMapper.toResponse(unit);
    }

    @Transactional
    public void delete(Long id) {
        if (!unitRepository.existsById(id)) {
            log.warn("Юнит не существует: id={}", id);
            throw new ResourceNotFoundException("Юнит не найден: id " + id);
        }
        unitRepository.deleteById(id);
    }

    @Transactional
    public UnitResponse uploadPhoto(Long id, MultipartFile file) {
        Unit unit = findOrThrow(id);
        log.info("Загрузка фото: id={}", id);
        String photoUrl = fileStorageService.uploadPhoto(file, id);
        unit.setPhotoUrl(photoUrl);
        log.info("Фото загружено");
        return unitMapper.toResponse(unit);
    }

    private Unit findOrThrow(Long id) {
        return unitRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Юнит не найден: id={}", id);
                    return new ResourceNotFoundException("Юнит не найден: id " + id);
                });
    }

}
