package in.amitbaghel.cloudshareapi.controller;

import in.amitbaghel.cloudshareapi.dto.AuditLogDTO;
import in.amitbaghel.cloudshareapi.service.AuditLogService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
@Validated
public class AuditController {

    private final AuditLogService auditLogService;

    @GetMapping("/my-logs")
    public ResponseEntity<Page<AuditLogDTO>> getMyLogs(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {

        return ResponseEntity.ok(auditLogService.getMyLogs(page, size));
    }
}