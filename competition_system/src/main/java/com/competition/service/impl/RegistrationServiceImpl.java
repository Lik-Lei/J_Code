package com.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.entity.Registration;
import com.competition.mapper.RegistrationMapper;
import com.competition.service.RegistrationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * 报名服务实现类
 */

//调用 Mapper 保存数据
@Service
public class RegistrationServiceImpl extends ServiceImpl<RegistrationMapper, Registration> implements RegistrationService {
    
    @Override
    public long countPending() {
        QueryWrapper<Registration> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0)
               .eq("status", 1);
        return count(wrapper);// ← 具体实现
    }
    
    @Override
    public long countByMonth(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);
        
        QueryWrapper<Registration> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0)
               .between("create_time", startOfMonth, endOfMonth);
        return count(wrapper);// ← 具体实现
    }
    
    @Override
    public List<Map<String, Object>> getRegistrationListWithDetails() {
        return baseMapper.selectRegistrationListWithDetails();// ← 具体实现
    }
}
