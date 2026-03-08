package com.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.competition.entity.Competition;
import com.competition.mapper.CompetitionMapper;
import com.competition.service.CompetitionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * 竞赛服务实现类
 */
@Service
public class CompetitionServiceImpl extends ServiceImpl<CompetitionMapper, Competition> implements CompetitionService {
    
    /**
     * 统计进行中竞赛数
     */
    @Override
    public long countOngoing() {
        LocalDateTime now = LocalDateTime.now();
        QueryWrapper<Competition> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.le("competition_start_time", now);
        wrapper.ge("competition_end_time", now);
        return count(wrapper);
    }
    
    /**
     * 按月份统计竞赛数
     */
    @Override
    public long countByMonth(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startOfMonth = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = yearMonth.atEndOfMonth().atTime(23, 59, 59);
        
        QueryWrapper<Competition> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.between("create_time", startOfMonth, endOfMonth);
        return count(wrapper);
    }
}
