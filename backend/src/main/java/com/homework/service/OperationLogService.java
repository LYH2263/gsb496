package com.homework.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.homework.dto.*;
import com.homework.entity.OperationLog;
import com.homework.entity.User;
import com.homework.repository.OperationLogRepository;
import com.homework.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class OperationLogService {

    @Autowired
    private OperationLogRepository operationLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private static final int FREQUENT_OPERATION_THRESHOLD = 50;
    private static final int WORKING_HOUR_START = 8;
    private static final int WORKING_HOUR_END = 22;

    private static final List<String> SENSITIVE_FIELDS = Arrays.asList(
            "password", "token", "secret", "key", "credential"
    );

    @Async
    @Transactional
    public void saveOperationLogAsync(OperationLog log) {
        detectAbnormalOperation(log);
        operationLogRepository.save(log);
    }

    public OperationLog createOperationLog(
            String operationType,
            String operationModule,
            String operationDesc,
            Long targetId,
            String targetType,
            String targetName,
            Object beforeData,
            Object afterData) {
        
        OperationLog log = new OperationLog();
        log.setOperationType(operationType);
        log.setOperationModule(operationModule);
        log.setOperationDesc(operationDesc);
        log.setTargetId(targetId);
        log.setTargetType(targetType);
        log.setTargetName(targetName);

        try {
            if (beforeData != null) {
                String beforeJson = objectMapper.writeValueAsString(beforeData);
                log.setBeforeData(maskSensitiveData(beforeJson));
            }
            if (afterData != null) {
                String afterJson = objectMapper.writeValueAsString(afterData);
                log.setAfterData(maskSensitiveData(afterJson));
            }
        } catch (Exception e) {
            // 忽略序列化错误
        }

        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                log.setUserId(user.getId());
                log.setUsername(user.getUsername());
                log.setDisplayName(user.getName());
            }
        } catch (Exception e) {
            // 未登录用户，不设置用户信息
        }

        return log;
    }

    private String maskSensitiveData(String json) {
        if (json == null) return null;
        String masked = json;
        for (String field : SENSITIVE_FIELDS) {
            Pattern pattern = Pattern.compile("\"" + field + "\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE);
            masked = pattern.matcher(masked).replaceAll("\"" + field + "\":\"******\"");
        }
        return masked;
    }

    private void detectAbnormalOperation(OperationLog log) {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();

        if (hour < WORKING_HOUR_START || hour >= WORKING_HOUR_END) {
            log.setIsAbnormal(true);
            log.setAbnormalType("NON_WORKING_HOURS");
            return;
        }

        if (log.getUserId() != null) {
            LocalDateTime oneHourAgo = now.minusHours(1);
            List<OperationLog> recentLogs = operationLogRepository.findUserRecentOperations(
                    log.getUserId(), oneHourAgo);
            if (recentLogs.size() >= FREQUENT_OPERATION_THRESHOLD) {
                log.setIsAbnormal(true);
                log.setAbnormalType("FREQUENT");
                return;
            }
        }

        if ("DOWNLOAD".equals(log.getOperationType())) {
            LocalDateTime tenMinutesAgo = now.minusMinutes(10);
            List<OperationLog> downloadLogs = operationLogRepository.findUserRecentOperations(
                    log.getUserId(), tenMinutesAgo);
            long downloadCount = downloadLogs.stream()
                    .filter(l -> "DOWNLOAD".equals(l.getOperationType()))
                    .count();
            if (downloadCount >= 10) {
                log.setIsAbnormal(true);
                log.setAbnormalType("LARGE_DOWNLOAD");
            }
        }
    }

    public Page<OperationLogDTO> getOperationLogs(OperationLogQueryDTO query) {
        PageRequest pageRequest = PageRequest.of(query.getPage(), query.getSize());
        Page<OperationLog> page = operationLogRepository.findByConditions(
                query.getUserId(),
                query.getOperationType(),
                query.getOperationModule(),
                query.getIsAbnormal(),
                query.getStartTime(),
                query.getEndTime(),
                pageRequest);
        return page.map(this::convertToDTO);
    }

    public OperationLogDTO getLogDetail(Long id) {
        OperationLog log = operationLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("日志不存在"));
        return convertToDTO(log);
    }

    public OperationStatisticsDTO getStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null) {
            startTime = LocalDateTime.now().minusDays(7);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        OperationStatisticsDTO statistics = new OperationStatisticsDTO();

        List<Object[]> typeCount = operationLogRepository.countByOperationType(startTime, endTime);
        List<Map<String, Object>> typeDistribution = new ArrayList<>();
        long total = 0;
        for (Object[] row : typeCount) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", row[0]);
            item.put("count", row[1]);
            typeDistribution.add(item);
            total += ((Number) row[1]).longValue();
        }
        statistics.setOperationTypeDistribution(typeDistribution);
        statistics.setTotalCount(total);

        List<Object[]> dateCount = operationLogRepository.countByDate(startTime, endTime);
        List<Map<String, Object>> dailyTrend = new ArrayList<>();
        for (Object[] row : dateCount) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", row[0].toString());
            item.put("count", row[1]);
            dailyTrend.add(item);
        }
        statistics.setDailyTrend(dailyTrend);

        Long abnormalCount = operationLogRepository.countUnprocessedAbnormalLogs();
        statistics.setAbnormalCount(abnormalCount);

        return statistics;
    }

    @Transactional
    public void processAbnormalLog(Long logId, String processNote, Long processedBy) {
        OperationLog log = operationLogRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("日志不存在"));
        log.setIsProcessed(true);
        log.setProcessedBy(processedBy);
        log.setProcessedTime(LocalDateTime.now());
        log.setProcessNote(processNote);
        operationLogRepository.save(log);
    }

    public List<OperationLogDTO> getLogsForExport(LocalDateTime startTime, LocalDateTime endTime) {
        List<OperationLog> logs = operationLogRepository.findLogsForExport(startTime, endTime);
        return logs.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private OperationLogDTO convertToDTO(OperationLog log) {
        OperationLogDTO dto = new OperationLogDTO();
        dto.setId(log.getId());
        dto.setOperationType(log.getOperationType());
        dto.setOperationModule(log.getOperationModule());
        dto.setOperationDesc(log.getOperationDesc());
        dto.setUserId(log.getUserId());
        dto.setUsername(log.getUsername());
        dto.setDisplayName(log.getDisplayName());
        dto.setTargetId(log.getTargetId());
        dto.setTargetType(log.getTargetType());
        dto.setTargetName(log.getTargetName());
        dto.setBeforeData(log.getBeforeData());
        dto.setAfterData(log.getAfterData());
        dto.setIpAddress(log.getIpAddress());
        dto.setRequestUrl(log.getRequestUrl());
        dto.setRequestMethod(log.getRequestMethod());
        dto.setExecutionTime(log.getExecutionTime());
        dto.setIsSuccess(log.getIsSuccess());
        dto.setErrorMessage(log.getErrorMessage());
        dto.setIsAbnormal(log.getIsAbnormal());
        dto.setAbnormalType(log.getAbnormalType());
        dto.setIsProcessed(log.getIsProcessed());
        dto.setProcessedBy(log.getProcessedBy());
        dto.setProcessedTime(log.getProcessedTime());
        dto.setProcessNote(log.getProcessNote());
        dto.setCreateTime(log.getCreateTime());
        return dto;
    }

    public Long getUnprocessedAbnormalCount() {
        return operationLogRepository.countUnprocessedAbnormalLogs();
    }
}
