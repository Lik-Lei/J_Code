package com.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.competition.entity.Notice;

/**
 * 通知服务接口
 */
public interface NoticeService extends IService<Notice> {
    long countByMonth(int year, int month);
}
