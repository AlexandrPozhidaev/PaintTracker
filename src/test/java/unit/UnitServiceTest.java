package unit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import painttracker.common.UnitStatus;
import painttracker.common.exception.ResourceNotFoundException;
import painttracker.common.storage.FileStorageService;
import painttracker.unit.Unit;
import painttracker.unit.UnitMapper;
import painttracker.unit.UnitRepository;
import painttracker.unit.UnitService;
import painttracker.unit.dto.CreateUnitRequest;
import painttracker.unit.dto.UnitResponse;
import painttracker.unit.dto.UpdateUnitRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnitServiceTest {

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private UnitMapper unitMapper;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private UnitService unitService;

    @Test
    void create_shouldSaveAndReturnResponse() {
        var request = new CreateUnitRequest("Captain", "HQ", UnitStatus.ASSEMBLED, null);
        var entity = new Unit();
        entity.setName("Captain");
        entity.setStatus(UnitStatus.ASSEMBLED);
        var response = new UnitResponse(1L, "Captain", "HQ", UnitStatus.ASSEMBLED, null, null, null);

        when(unitMapper.toEntity(request)).thenReturn(entity);
        when(unitRepository.save(entity)).thenReturn(entity);
        when(unitMapper.toResponse(entity)).thenReturn(response);

        var result = unitService.create(request);

        assertThat(result).isEqualTo(response);
        verify(unitRepository).save(entity);
    }

    @Test
    void getById_whenNotFound_shouldThrow() {
        when(unitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> unitService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateStatus_shouldChangeStatus() {
        var unit = new Unit();
        unit.setId(1L);
        unit.setStatus(UnitStatus.ASSEMBLED);
        var response = new UnitResponse(1L, "Captain", null, UnitStatus.PRIMED, null, null, null);

        when(unitRepository.findById(1L)).thenReturn(Optional.of(unit));
        when(unitMapper.toResponse(unit)).thenReturn(response);

        var result = unitService.updateStatus(1L, UnitStatus.PRIMED);

        assertThat(unit.getStatus()).isEqualTo(UnitStatus.PRIMED);
        assertThat(result.getStatus()).isEqualTo(UnitStatus.PRIMED);
        verify(unitRepository, never()).save(any());
    }

    @Test
    void delete_whenNotExists_shouldThrow() {
        when(unitRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> unitService.delete(5L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(unitRepository, never()).deleteById(any());
    }

    @Test
    void update_whenNotFound_shouldThrow() {
        var request = new UpdateUnitRequest("New", null, null);
        when(unitRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> unitService.update(42L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(unitMapper, never()).updateEntityFromRequest(any(), any());
    }

    @Test
    void uploadPhoto_shouldUpdatePhotoUrl() {
        var unit = new Unit();
        unit.setId(1L);
        var file = new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[]{1,2,3});
        var response = new UnitResponse(1L, "Captain", null, UnitStatus.ASSEMBLED, "http://minio/photo.jpg", null, null);

        when(unitRepository.findById(1L)).thenReturn(Optional.of(unit));
        when(fileStorageService.uploadPhoto(file, 1L)).thenReturn("http://minio/photo.jpg");
        when(unitMapper.toResponse(unit)).thenReturn(response);

        var result = unitService.uploadPhoto(1L, file);

        assertThat(unit.getPhotoUrl()).isEqualTo("http://minio/photo.jpg");
        assertThat(result.getPhotoUrl()).isEqualTo("http://minio/photo.jpg");
    }

}