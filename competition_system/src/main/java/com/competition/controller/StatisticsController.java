package com.competition.controller;

import com.competition.common.Result;
import com.competition.service.CompetitionService;
import com.competition.service.RegistrationService;
import com.competition.service.StudentService;
import com.competition.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * 统计数据控制器
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    
    @Autowired
    private CompetitionService competitionService;
    
    @Autowired
    private RegistrationService registrationService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private NoticeService noticeService;
    
    /**
     * 获取系统概览统计数据
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview(HttpSession session) {
        // 检查登录状态
        Object admin = session.getAttribute("admin");
        Object student = session.getAttribute("student");
        
        if (admin == null && student == null) {
            return Result.error(401, "未登录");
        }
        
        // 构建统计数据
        Map<String, Object> data = new HashMap<>();
        
        // 竞赛总数
        long competitionCount = competitionService.count();
        data.put("competitionCount", competitionCount);
        
        // 待审核报名数
        long pendingRegistrationCount = registrationService.countPending();
        data.put("pendingRegistrationCount", pendingRegistrationCount);
        
        // 学生总数
        long studentCount = studentService.count();
        data.put("studentCount", studentCount);
        
        // 通知总数
        long noticeCount = noticeService.count();
        data.put("noticeCount", noticeCount);
        
        return Result.success(data);
    }
    
    /**
     * 获取系统统计数据
     */
    @GetMapping("/system")
    public Result<Map<String, Object>> getSystemStatistics(HttpSession session) {
        // 检查登录状态
        Object admin = session.getAttribute("admin");
        
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        // 构建统计数据
        Map<String, Object> data = new HashMap<>();
        
        // 竞赛总数
        long competitionCount = competitionService.count();
        data.put("competitionCount", competitionCount);
        
        // 进行中竞赛数
        long ongoingCompetitionCount = competitionService.countOngoing();
        data.put("ongoingCompetitionCount", ongoingCompetitionCount);
        
        // 总报名数
        long registrationCount = registrationService.count();
        data.put("registrationCount", registrationCount);
        
        // 待审核报名数
        long pendingRegistrationCount = registrationService.countPending();
        data.put("pendingRegistrationCount", pendingRegistrationCount);
        
        // 学生总数
        long studentCount = studentService.count();
        data.put("studentCount", studentCount);
        
        // 通知总数
        long noticeCount = noticeService.count();
        data.put("noticeCount", noticeCount);
        
        return Result.success(data);
    }
    
    /**
     * 获取月度统计数据
     */
    @GetMapping("/monthly")
    public Result<Map<String, Object>> getMonthlyStatistics(
            @RequestParam Integer year,
            @RequestParam Integer month,
            HttpSession session) {
        // 检查登录状态
        Object admin = session.getAttribute("admin");
        
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        // 构建统计数据
        Map<String, Object> data = new HashMap<>();
        
        // 月度竞赛数
        long competitionCount = competitionService.countByMonth(year, month);
        data.put("competitionCount", competitionCount);
        
        // 月度报名数
        long registrationCount = registrationService.countByMonth(year, month);
        data.put("registrationCount", registrationCount);
        
        // 月度通知数
        long noticeCount = noticeService.countByMonth(year, month);
        data.put("noticeCount", noticeCount);
        
        return Result.success(data);
    }
}
