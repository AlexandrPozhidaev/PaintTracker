package painttracker.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponse {

    private OffsetDateTime timestamp;

    private int status;

    private String error;

    private String message;

    private Map<String, String> fieldErrors;

    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(OffsetDateTime.now(), status, error, message, null);
    }

}
