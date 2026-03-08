package com.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.competition.common.Result;
import com.competition.common.PermissionUtil;
import com.competition.entity.Admin;
import com.competition.entity.Notice;
import com.competition.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {
    
    @Autowired
    private NoticeService noticeService;
    
    /**
     * 分页查询通知列表
     */
    @GetMapping("/list")
    public Result<IPage<Notice>> list(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size,
                                       @RequestParam(required = false) String type,
                                       @RequestParam(required = false) Long competitionId) {
        Page<Notice> noticePage = new Page<>(page, size);
        QueryWrapper<Notice> wrapper = new QueryWrapper<>();
        
        wrapper.eq("status", 1); // 只查询已发布的
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq("type", type);
        }
        
        if (competitionId != null) {
            wrapper.eq("competition_id", competitionId);
        }
        
        wrapper.orderByDesc("priority").orderByDesc("publish_time");
        
        IPage<Notice> result = noticeService.page(noticePage, wrapper);
        return Result.success(result);
    }
    
    /**
     * 根据ID查询通知详情
     */
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice != null) {
            // 增加浏览次数
            notice.setViewCount(notice.getViewCount() + 1);
            noticeService.updateById(notice);
            return Result.success(notice);
        } else {
            return Result.error("通知不存在");
        }
    }
    
    /**
     * 创建通知（管理员）
     */
    @PostMapping("/create")
    public Result<String> create(@RequestBody Notice notice, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        //设置通知信息
        notice.setPublisherId(admin.getId());
        notice.setPublisherType("admin");
        notice.setViewCount(0);
        // publishTime 由 MyBatis Plus 自动填充，无需手动设置
        
        boolean success = noticeService.save(notice);
        if (success) {
            return Result.success("发布成功");
        } else {
            return Result.error("发布失败");
        }
    }
    
    /**
     * 更新通知（管理员）
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Notice notice, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        notice.setId(id);
        boolean success = noticeService.updateById(notice);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }
    
    /**
     * 删除通知（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return Result.error(401, "未登录或无权限");
        }
        
        // 所有已登录的管理员都可以删除通知
        boolean success = noticeService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }
}
