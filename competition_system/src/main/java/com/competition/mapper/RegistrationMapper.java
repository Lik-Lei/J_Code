package com.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.competition.entity.Registration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 报名Mapper接口
 */
@Mapper
public interface RegistrationMapper extends BaseMapper<Registration> {
    
    /**
     * 查询报名列表，关联竞赛和学生信息
     */
    @Select("SELECT r.*, c.title as competitionTitle, s.real_name as studentName, s.student_no as studentNo " +
            "FROM registrations r " +
            "LEFT JOIN competitions c ON r.competition_id = c.id " +
            "LEFT JOIN students s ON r.student_id = s.id " +
            "WHERE r.deleted = 0 " +
            "ORDER BY r.create_time DESC")
    List<Map<String, Object>> selectRegistrationListWithDetails();
}
