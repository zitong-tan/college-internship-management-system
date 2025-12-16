package com.software.collegeinternshipmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.software.collegeinternshipmanagementsystem.dto.request.UpdateSystemConfigRequest;
import com.software.collegeinternshipmanagementsystem.dto.response.SystemConfigResponse;
import com.software.collegeinternshipmanagementsystem.entity.SystemConfig;
import com.software.collegeinternshipmanagementsystem.enums.ErrorCode;
import com.software.collegeinternshipmanagementsystem.exception.BusinessException;
import com.software.collegeinternshipmanagementsystem.mapper.SystemConfigMapper;
import com.software.collegeinternshipmanagementsystem.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;
    private final ObjectMapper objectMapper;

    @Override
    public SystemConfigResponse getSystemConfig() {
        List<SystemConfig> configs = systemConfigMapper.selectList(null);
        
        Map<String, Object> configMap = new HashMap<>();
        LocalDateTime latestUpdateTime = null;
        
        for (SystemConfig config : configs) {
            try {
                // 尝试解析为 JSON 对象
                Object value = objectMapper.readValue(config.getConfigValue(), Object.class);
                configMap.put(config.getConfigKey(), value);
            } catch (JsonProcessingException e) {
                // 如果不是 JSON，直接使用字符串值
                configMap.put(config.getConfigKey(), config.getConfigValue());
            }
            
            if (latestUpdateTime == null || config.getUpdateTime().isAfter(latestUpdateTime)) {
                latestUpdateTime = config.getUpdateTime();
            }
        }
        
        return SystemConfigResponse.builder()
                .configs(configMap)
                .updateTime(latestUpdateTime)
                .build();
    }

    @Override
    public SystemConfigResponse updateSystemConfig(UpdateSystemConfigRequest request) {
        LambdaQueryWrapper<SystemConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SystemConfig::getConfigKey, request.getConfigKey());
        
        SystemConfig config = systemConfigMapper.selectOne(queryWrapper);
        
        if (config == null) {
            // 创建新配置
            config = new SystemConfig();
            config.setConfigKey(request.getConfigKey());
            config.setConfigValue(request.getConfigValue());
            config.setDescription(request.getDescription());
            
            systemConfigMapper.insert(config);
            log.info("System config created: key={}", request.getConfigKey());
        } else {
            // 更新配置
            config.setConfigValue(request.getConfigValue());
            if (request.getDescription() != null) {
                config.setDescription(request.getDescription());
            }
            
            systemConfigMapper.updateById(config);
            log.info("System config updated: key={}", request.getConfigKey());
        }
        
        return getSystemConfig();
    }
}
