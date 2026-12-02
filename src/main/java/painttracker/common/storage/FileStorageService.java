package painttracker.common.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import painttracker.common.exception.StorageException;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final S3Client s3Client;

    @Value("${storage.bucket}")
    private String bucket;

    @Value("${storage.endpoint}")
    private String endpoint;

    public String uploadPhoto(MultipartFile file, Long unitId) {
        validate(file);
        String objectName = "units/" + unitId + "/" + UUID.randomUUID() + "-" + sanitize(file.getOriginalFilename());
        try (var in = file.getInputStream()) {
            s3Client.putObject(PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(objectName)
                            .contentType(file.getContentType())
                            .build(),
                    RequestBody.fromInputStream(in, file.getSize()));
        } catch (IOException | SdkException e) {
            log.error("Ошибка загрузки файла: unitId={}, objectName={}, размер={} байт",
                    unitId, objectName, file.getSize(), e);
            throw new StorageException("Не удалось загрузить файл");
        }
        String url = endpoint + "/" + bucket + "/" + objectName;
        log.info("Файл загружен: unitId={}, objectName={}", unitId, objectName);
        return url;
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            log.warn("Загрузка прервана - файл пуст");
            throw new IllegalArgumentException("Файл пустой");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            log.warn("Загрузка прервана - файл слишком большой");
            throw new IllegalArgumentException("Файл больше 5 МБ");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            log.warn("Загрузка прервана - недопустимый тип файла: contentType={}", contentType);
            throw new IllegalArgumentException("Разрешены только изображения");
        }
    }

    private String sanitize(String name) {
        return name == null ? "photo" : name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

}