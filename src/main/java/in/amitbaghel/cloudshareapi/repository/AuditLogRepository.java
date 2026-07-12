package in.amitbaghel.cloudshareapi.repository;

import in.amitbaghel.cloudshareapi.document.AuditLogDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AuditLogRepository extends MongoRepository<AuditLogDocument, String> {
    Page<AuditLogDocument> findByUserIdOrderByTimestampDesc(String userId, Pageable pageable);
}