package com.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.entity.Registration;

import java.util.List;
import java.util.Map;

/**
 * 报名服务接口
 */
public interface RegistrationService extends IService<Registration> {
    long countPending();
    long countByMonth(int year, int month);
    List<Map<String, Object>> getRegistrationListWithDetails();
}
