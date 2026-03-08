package com.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.entity.Competition;

/**
 * 竞赛服务接口
 */
public interface CompetitionService extends IService<Competition> {
    
    /**
     * 统计进行中竞赛数
     */
    long countOngoing();
    
    /**
     * 按月份统计竞赛数
     */
    long countByMonth(int year, int month);
}
