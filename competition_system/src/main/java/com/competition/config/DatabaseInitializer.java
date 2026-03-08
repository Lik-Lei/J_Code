package com.competition.config;

import com.competition.entity.Admin;
import com.competition.entity.Competition;
import com.competition.entity.Notice;
import com.competition.entity.Registration;
import com.competition.entity.Student;
import com.competition.service.AdminService;
import com.competition.service.CompetitionService;
import com.competition.service.NoticeService;
import com.competition.service.RegistrationService;
import com.competition.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 数据库初始化配置
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private AdminService adminService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private CompetitionService competitionService;

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private RegistrationService registrationService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=========================================");
        System.out.println("开始初始化数据库...");
        
        try {
            // 测试数据库连接
            testDatabaseConnection();
            
            // 初始化管理员账号
            initAdminAccount();
            
            // 初始化学生账号
            initStudentAccount();
            
            // 初始化示例数据
            initSampleData();
            
            System.out.println("数据库初始化完成！");
        } catch (Exception e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("=========================================");
    }

    /**
     * 测试数据库连接
     */
    private void testDatabaseConnection() {
        System.out.println("测试数据库连接...");
        // 通过查询管理员表来测试数据库连接
        try {
            adminService.count();
            System.out.println("数据库连接正常！");
        } catch (Exception e) {
            System.err.println("数据库连接失败，可能是表不存在: " + e.getMessage());
            // 表不存在是正常的，因为我们还没有创建表
        }
    }

    /**
     * 初始化管理员账号
     */
    private void initAdminAccount() {
        Admin admin = adminService.getOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Admin>()
                .eq("username", "admin"));
        
        if (admin == null) {
            admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("admin123");
            admin.setRealName("系统管理员");
            admin.setPhone("13800138000");
            admin.setEmail("admin@example.com");
            admin.setRole("super_admin");
            admin.setStatus(1);
            adminService.save(admin);
            System.out.println("初始化管理员账号成功: admin / admin123");
        }
    }

    /**
     * 初始化学生账号
     */
    private void initStudentAccount() {
        Student student = studentService.getOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Student>()
                .eq("username", "student1"));
        
        if (student == null) {
            student = new Student();
            student.setUsername("student1");
            student.setPassword("student123");
            student.setStudentNo("20240001");
            student.setRealName("张三");
            student.setGender("男");
            student.setCollege("计算机学院");
            student.setMajor("软件工程");
            student.setGrade("2024");
            student.setClassName("1班");
            student.setPhone("13900139000");
            student.setEmail("student1@example.com");
            student.setStatus(1);
            studentService.save(student);
            System.out.println("初始化学生账号成功: student1 / student123");
        }
    }

    /**
     * 初始化示例数据
     */
    private void initSampleData() {
        // 初始化竞赛数据
        if (competitionService.count() == 0) {
            Competition competition = new Competition();
            competition.setTitle("第一届高校编程竞赛");
            competition.setLevel("校级");
            competition.setDescription("面向全校学生的编程竞赛，旨在提高学生的编程能力和创新思维。");
            competition.setRegistrationStartTime(LocalDateTime.now().minusDays(7));
            competition.setRegistrationEndTime(LocalDateTime.now().plusDays(7));
            competition.setCompetitionStartTime(LocalDateTime.now().plusDays(14));
            competition.setCompetitionEndTime(LocalDateTime.now().plusDays(15));
            competition.setMaxParticipants(100);
            competition.setStatus(1);
            competition.setRequirements("具备基本的编程能力，熟悉至少一种编程语言。");
            competitionService.save(competition);
            System.out.println("初始化示例竞赛数据成功");
        }

        // 初始化通知数据
        if (noticeService.count() == 0) {
            Notice notice = new Notice();
            notice.setTitle("竞赛报名通知");
            notice.setType("competition");
            notice.setContent("第一届高校编程竞赛开始报名了，欢迎同学们积极参与！");
            notice.setPriority(1);
            notice.setStatus(1);
            noticeService.save(notice);
            System.out.println("初始化示例通知数据成功");
        }
    }
}
