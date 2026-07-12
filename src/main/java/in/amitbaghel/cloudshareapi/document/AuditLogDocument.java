package in.amitbaghel.cloudshareapi.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "audit_logs")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuditLogDocument {
    @Id
    private String id;
    private String eventType;
    private String userId;
    private String username;
    private String fileId;
    private String fileName;
    private String ipAddress;
    private Instant timestamp;
    private Integer httpStatus;
    private String details;
}