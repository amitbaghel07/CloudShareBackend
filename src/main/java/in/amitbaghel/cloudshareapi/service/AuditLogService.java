package in.amitbaghel.cloudshareapi.service;

import in.amitbaghel.cloudshareapi.document.AuditLogDocument;
import in.amitbaghel.cloudshareapi.document.ProfileDocument;
import in.amitbaghel.cloudshareapi.dto.AuditLogDTO;
import in.amitbaghel.cloudshareapi.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ProfileService profileService;

    private String hashUserId(String userId) {
        if (userId == null) return null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(userId.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing userId", e);
        }
    }

    private String resolveIpAddress() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return attributes.getRequest().getRemoteAddr();
            }
        } catch (Exception ignored) {}
        return "UNKNOWN";
    }

    private AuditLogDTO toDTO(AuditLogDocument doc) {
        return AuditLogDTO.builder()
                .id(doc.getId())
                .eventType(doc.getEventType())
                .fileName(doc.getFileName())
                .fileId(doc.getFileId())
                .ipAddress(doc.getIpAddress())
                .timestamp(doc.getTimestamp())
                .httpStatus(doc.getHttpStatus())
                .details(doc.getDetails())
                .build();
    }

    public void logEvent(String eventType, String userId, String username,
                         String fileId, String fileName,
                         Integer httpStatus, String details) {
        AuditLogDocument log = AuditLogDocument.builder()
                .eventType(eventType)
                .userId(hashUserId(userId))
                .username(username)
                .fileId(fileId)
                .fileName(fileName)
                .ipAddress(resolveIpAddress())
                .timestamp(Instant.now())
                .httpStatus(httpStatus)
                .details(details)
                .build();
        auditLogRepository.save(log);
    }

    public Page<AuditLogDTO> getMyLogs(int page, int size) {
        ProfileDocument currentProfile = profileService.getCurrentProfile();
        if (currentProfile == null || currentProfile.getClerkId() == null) {
            return Page.empty();
        }
        return auditLogRepository
                .findByUserIdOrderByTimestampDesc(
                        hashUserId(currentProfile.getClerkId()),
                        PageRequest.of(page, size))
                .map(this::toDTO);
    }
}