package in.amitbaghel.cloudshareapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuditLogDTO {
    private String id;
    private String eventType;
    private String fileName;
    private String fileId;
    private String ipAddress;
    private Instant timestamp;
    private Integer httpStatus;
    private String details;
    // userId intentionally excluded (stored as hash, no need to expose)
}