package com.homework.config;

import com.homework.entity.Assignment;
import com.homework.entity.Class;
import com.homework.entity.Department;
import com.homework.entity.Major;
import com.homework.entity.User;
import com.homework.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private MajorRepository majorRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (departmentRepository.count() > 0) {
            return;
        }

        // Create departments
        Department dept1 = new Department();
        dept1.setCode("CS");
        dept1.setName("计算机学院");
        dept1.setDescription("计算机科学与技术学院");
        dept1.setCreateTime(LocalDateTime.now());
        dept1.setUpdateTime(LocalDateTime.now());
        departmentRepository.save(dept1);

        Department dept2 = new Department();
        dept2.setCode("EE");
        dept2.setName("电子信息学院");
        dept2.setDescription("电子与信息工程学院");
        dept2.setCreateTime(LocalDateTime.now());
        dept2.setUpdateTime(LocalDateTime.now());
        departmentRepository.save(dept2);

        // Create majors for CS department
        Major major1 = new Major();
        major1.setCode("CS01");
        major1.setName("计算机科学与技术");
        major1.setDepartmentId(dept1.getId());
        major1.setCreateTime(LocalDateTime.now());
        major1.setUpdateTime(LocalDateTime.now());
        majorRepository.save(major1);

        Major major2 = new Major();
        major2.setCode("CS02");
        major2.setName("软件工程");
        major2.setDepartmentId(dept1.getId());
        major2.setCreateTime(LocalDateTime.now());
        major2.setUpdateTime(LocalDateTime.now());
        majorRepository.save(major2);

        // Create majors for EE department
        Major major3 = new Major();
        major3.setCode("EE01");
        major3.setName("电子信息工程");
        major3.setDepartmentId(dept2.getId());
        major3.setCreateTime(LocalDateTime.now());
        major3.setUpdateTime(LocalDateTime.now());
        majorRepository.save(major3);

        // Create classes
        Class class1 = new Class();
        class1.setCode("CS202401");
        class1.setName("2024级计算机1班");
        class1.setGrade("2024");
        class1.setMajorId(major1.getId());
        class1.setCreateTime(LocalDateTime.now());
        class1.setUpdateTime(LocalDateTime.now());
        classRepository.save(class1);

        Class class2 = new Class();
        class2.setCode("CS202402");
        class2.setName("2024级计算机2班");
        class2.setGrade("2024");
        class2.setMajorId(major1.getId());
        class2.setCreateTime(LocalDateTime.now());
        class2.setUpdateTime(LocalDateTime.now());
        classRepository.save(class2);

        Class class3 = new Class();
        class3.setCode("SE202401");
        class3.setName("2024级软件1班");
        class3.setGrade("2024");
        class3.setMajorId(major2.getId());
        class3.setCreateTime(LocalDateTime.now());
        class3.setUpdateTime(LocalDateTime.now());
        classRepository.save(class3);

        Class class4 = new Class();
        class4.setCode("EE202401");
        class4.setName("2024级电信1班");
        class4.setGrade("2024");
        class4.setMajorId(major3.getId());
        class4.setCreateTime(LocalDateTime.now());
        class4.setUpdateTime(LocalDateTime.now());
        classRepository.save(class4);

        // Create admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ROLE_ADMIN");
        admin.setClassId(class1.getId());
        admin.setName("管理员");
        admin.setCreateTime(LocalDateTime.now());
        userRepository.save(admin);

        // Create 20 student users
        String[] studentNames = {
            "张三", "李四", "王五", "赵六", "孙七",
            "周八", "吴九", "郑十", "陈一", "刘二",
            "杨三", "黄四", "朱五", "林六", "何七",
            "罗八", "高九", "梁十", "宋一", "徐二"
        };

        Class[] classes = {class1, class2, class3, class4};
        for (int i = 0; i < 20; i++) {
            User student = new User();
            student.setUsername(String.format("2026%04d", i + 1));
            student.setPassword(passwordEncoder.encode("123456"));
            student.setRole("ROLE_STUDENT");
            student.setClassId(classes[i % 4].getId());
            student.setName(studentNames[i]);
            student.setCreateTime(LocalDateTime.now());
            userRepository.save(student);
        }

        // Create default assignment
        Assignment assignment = new Assignment();
        assignment.setTitle("第一次作业");
        assignment.setDescription("请提交本周的作业文档，支持PDF、Word和压缩包格式。请确保文件命名规范，内容完整。");
        assignment.setAllowedTypes("pdf,doc,docx,zip");
        assignment.setMaxFileSizeMb(20);
        assignment.setMaxSubmitTimes(3);
        assignment.setPublishTime(LocalDateTime.now());
        assignment.setUpdateTime(LocalDateTime.now());
        assignmentRepository.save(assignment);

        System.out.println("Data initialization completed successfully!");
    }
}
