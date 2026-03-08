package com.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.competition.common.PermissionUtil;
import com.competition.common.Result;
import com.competition.entity.Admin;
import com.competition.entity.Competition;
import com.competition.entity.Registration;
import com.competition.service.CompetitionService;
import com.competition.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * 竞赛控制器
 */
@RestController
@RequestMapping("/api/competition")
public class CompetitionController {
    
    @Autowired
    private CompetitionService competitionService;
    
    @Autowired
    private RegistrationService registrationService;
    
    /**
     * 分页查询竞赛列表
     */
    @GetMapping("/list")
    public Result<IPage<Competition>> list(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String level,
                                           @RequestParam(required = false) Integer status) {
        Page<Competition> competitionPage = new Page<>(page, size);
        QueryWrapper<Competition> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("title", keyword).or().like("description", keyword);
        }
        
        if (level != null && !level.isEmpty()) {
            wrapper.eq("level", level);
        }
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("create_time");
        
        IPage<Competition> result = competitionService.page(competitionPage, wrapper);
        // 动态更新报名人数
        result.getRecords().forEach(competition -> {
            QueryWrapper<Registration> regWrapper = new QueryWrapper<>();
            regWrapper.eq("competition_id", competition.getId());
            regWrapper.in("status", 1, 2); // 待审核和已通过
            int count = (int) registrationService.count(regWrapper);
            competition.setCurrentParticipants(count);
        });
        return Result.success(result);
    }
    
    /**
     * 查询所有竞赛（不分页）
     */
    @GetMapping("/all")
    public Result<List<Competition>> getAllCompetitions() {
        QueryWrapper<Competition> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1).orderByDesc("create_time");
        List<Competition> competitions = competitionService.list(wrapper);
        // 动态更新报名人数
        competitions.forEach(competition -> {
            QueryWrapper<Registration> regWrapper = new QueryWrapper<>();
            regWrapper.eq("competition_id", competition.getId());
            regWrapper.in("status", 1, 2); // 待审核和已通过
            int count = (int) registrationService.count(regWrapper);
            competition.setCurrentParticipants(count);
        });
        return Result.success(competitions);
    }
    
    /**
     * 根据ID查询竞赛详情
     */
    @GetMapping("/{id}")
    public Result<Competition> getById(@PathVariable Long id) {
        Competition competition = competitionService.getById(id);
        if (competition != null) {
            // 动态更新报名人数
            QueryWrapper<Registration> regWrapper = new QueryWrapper<>();
            regWrapper.eq("competition_id", id);
            regWrapper.in("status", 1, 2); // 待审核和已通过
            int count = (int) registrationService.count(regWrapper);
            competition.setCurrentParticipants(count);
            return Result.success(competition);
        } else {
            return Result.error("竞赛不存在");
        }
    }
    
    /**
     * 创建竞赛（管理员）
     */
    @PostMapping("/create")
    public Result<String> create(@RequestBody Competition competition, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        competition.setAdminId(admin.getId());
        competition.setCurrentParticipants(0);
        competition.setStatus(1);
        
        boolean success = competitionService.save(competition);
        if (success) {
            return Result.success("创建成功");
        } else {
            return Result.error("创建失败");
        }
    }
    
    /**
     * 更新竞赛（管理员）
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Competition competition, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        competition.setId(id);
        boolean success = competitionService.updateById(competition);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 删除竞赛（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        // 所有已登录的管理员都可以删除竞赛
        boolean success = competitionService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}