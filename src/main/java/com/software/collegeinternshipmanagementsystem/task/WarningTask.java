package com.software.collegeinternshipmanagementsystem.task;

import com.software.collegeinternshipmanagementsystem.service.WarningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 预警定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WarningTask {
    
    private final WarningService warningService;
    
    /**
     * 每天凌晨1点执行预警检查
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void generateWarnings() {
        log.info("开始执行预警检查任务");
        try {
            warningService.generateWarnings();
            log.info("预警检查任务执行完成");
        } catch (Exception e) {
            log.error("预警检查任务执行失败", e);
        }
    }
}
