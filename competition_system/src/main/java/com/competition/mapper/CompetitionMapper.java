package com.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.entity.Competition;
import org.apache.ibatis.annotations.Mapper;

/**
 * 竞赛Mapper接口
 */
@Mapper
public interface CompetitionMapper extends BaseMapper<Competition> {
}
