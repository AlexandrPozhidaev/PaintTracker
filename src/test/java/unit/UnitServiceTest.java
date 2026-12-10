package unit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnitServiceTest {

    @Mock private UnitRepository unitRepository;
    @Mock private UnitMapper unitMapper;
    @Mock private FileStorageService fileStorageService;
    @InjectMocks private UnitService unitService;

    @Test
    void getAllWithoutStatus() {
        var pageable = PageRequest.of(0, 10);
        var unit = new Unit();
        when(unitRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(unit)));
        when(unitMapper.toResponse(unit)).thenReturn(new UnitResponse());

        Page<UnitResponse> result = unitService.getAll(null, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getAllWithStatus() {
        var pageable = PageRequest.of(0, 10);
        var unit = new Unit();
        when(unitRepository.findAllByStatus(UnitStatus.PRIMED, pageable))
                .thenReturn(new PageImpl<>(List.of(unit)));
        when(unitMapper.toResponse(unit)).thenReturn(new UnitResponse());

        Page<UnitResponse> result = unitService.getAll(UnitStatus.PRIMED, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getByIdWhenExists() {
        var unit = new Unit();
        var response = new UnitResponse();
        response.setId(1L);
        when(unitRepository.findById(1L)).thenReturn(Optional.of(unit));
        when(unitMapper.toResponse(unit)).thenReturn(response);

        assertThat(unitService.getById(1L).getId()).isEqualTo(1L);
    }

    @Test
    void getByIdWhenMissingThrows() {
        when(unitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> unitService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createUnit() {
        var request = new CreateUnitRequest("TestUnit", null, UnitStatus.ASSEMBLED, null);
        var entity = new Unit();
        var response = new UnitResponse();
        response.setName("TestUnit");
        when(unitMapper.toEntity(request)).thenReturn(entity);
        when(unitRepository.save(entity)).thenReturn(entity);
        when(unitMapper.toResponse(entity)).thenReturn(response);

        assertThat(unitService.create(request).getName()).isEqualTo("TestUnit");
        verify(unitRepository).save(entity);
    }

    @Test
    void updateUnit() {
        var unit = new Unit();
        var request = new UpdateUnitRequest("New", null, null);
        var response = new UnitResponse();
        response.setName("New");
        when(unitRepository.findById(1L)).thenReturn(Optional.of(unit));
        when(unitMapper.toResponse(unit)).thenReturn(response);

        assertThat(unitService.update(1L, request).getName()).isEqualTo("New");
        verify(unitMapper).updateEntityFromRequest(request, unit);
    }

    @Test
    void updateStatus() {
        var unit = new Unit();
        unit.setStatus(UnitStatus.ASSEMBLED);
        var response = new UnitResponse();
        response.setStatus(UnitStatus.PRIMED);
        when(unitRepository.findById(1L)).thenReturn(Optional.of(unit));
        when(unitMapper.toResponse(unit)).thenReturn(response);

        unitService.updateStatus(1L, UnitStatus.PRIMED);

        assertThat(unit.getStatus()).isEqualTo(UnitStatus.PRIMED);
    }

    @Test
    void updateStatusWhenMissingThrows() {
        when(unitRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> unitService.updateStatus(7L, UnitStatus.PRIMED))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteUnit() {
        when(unitRepository.existsById(1L)).thenReturn(true);

        unitService.delete(1L);

        verify(unitRepository).deleteById(1L);
    }

    @Test
    void deleteUnitWhenMissingThrows() {
        when(unitRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> unitService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void uploadPhoto() {
        var unit = new Unit();
        var file = new MockMultipartFile("testfile", "testphoto.jpg", "image/jpeg", new byte[]{1, 2, 3});
        var response = new UnitResponse();
        response.setPhotoUrl("http://storage/testphoto.jpg");
        when(unitRepository.findById(1L)).thenReturn(Optional.of(unit));
        when(fileStorageService.uploadPhoto(file, 1L)).thenReturn("http://storage/testphoto.jpg");
        when(unitMapper.toResponse(unit)).thenReturn(response);

        unitService.uploadPhoto(1L, file);

        assertThat(unit.getPhotoUrl()).isEqualTo("http://storage/testphoto.jpg");
    }

}