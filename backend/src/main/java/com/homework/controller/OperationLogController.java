package com.homework.controller;

import com.homework.config.OperationLogAnnotation;
import com.homework.dto.*;
import com.homework.entity.User;
import com.homework.repository.UserRepository;
import com.homework.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/operation-logs")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ApiResponse<Page<OperationLogDTO>> getOperationLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String operationModule,
            @RequestParam(required = false) Boolean isAbnormal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        OperationLogQueryDTO query = new OperationLogQueryDTO();
        query.setUserId(userId);
        query.setOperationType(operationType);
        query.setOperationModule(operationModule);
        query.setIsAbnormal(isAbnormal);
        query.setStartTime(startTime);
        query.setEndTime(endTime);
        query.setPage(page);
        query.setSize(size);

        Page<OperationLogDTO> logs = operationLogService.getOperationLogs(query);
        return ApiResponse.success(logs);
    }

    @GetMapping("/{id}")
    public ApiResponse<OperationLogDTO> getLogDetail(@PathVariable Long id) {
        OperationLogDTO log = operationLogService.getLogDetail(id);
        return ApiResponse.success(log);
    }

    @GetMapping("/statistics")
    public ApiResponse<OperationStatisticsDTO> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        OperationStatisticsDTO statistics = operationLogService.getStatistics(startTime, endTime);
        return ApiResponse.success(statistics);
    }

    @PostMapping("/process-abnormal")
    @OperationLogAnnotation(operationType = "PROCESS", operationModule = "OPERATION_LOG", operationDesc = "处理异常操作日志")
    public ApiResponse<Void> processAbnormalLog(@RequestBody ProcessAbnormalLogDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User admin = userRepository.findByUsername(username).orElse(null);
        Long processedBy = admin != null ? admin.getId() : null;

        operationLogService.processAbnormalLog(dto.getLogId(), dto.getProcessNote(), processedBy);
        return ApiResponse.success(null);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<OperationLogDTO> logs = operationLogService.getLogsForExport(startTime, endTime);

        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));

            writer.println('\ufeff' + "ID,操作类型,操作模块,操作描述,操作人,操作时间,是否异常,异常类型,是否处理,IP地址");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (OperationLogDTO log : logs) {
                writer.println(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                        log.getId(),
                        log.getOperationType(),
                        log.getOperationModule(),
                        escapeCsv(log.getOperationDesc()),
                        escapeCsv(log.getDisplayName() != null ? log.getDisplayName() : log.getUsername()),
                        log.getCreateTime() != null ? log.getCreateTime().format(formatter) : "",
                        log.getIsAbnormal() ? "是" : "否",
                        log.getAbnormalType() != null ? log.getAbnormalType() : "",
                        log.getIsProcessed() ? "是" : "否",
                        log.getIpAddress() != null ? log.getIpAddress() : ""
                ));
            }

            writer.flush();
            writer.close();

            String filename = "operation_logs_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(outputStream.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("导出失败", e);
        }
    }

    @GetMapping("/abnormal-count")
    public ApiResponse<Long> getUnprocessedAbnormalCount() {
        Long count = operationLogService.getUnprocessedAbnormalCount();
        return ApiResponse.success(count);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
