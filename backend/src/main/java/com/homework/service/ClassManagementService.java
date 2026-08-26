package com.homework.service;

import com.homework.dto.*;
import com.homework.entity.Class;
import com.homework.entity.Department;
import com.homework.entity.Major;
import com.homework.entity.User;
import com.homework.exception.BusinessException;
import com.homework.exception.ResourceNotFoundException;
import com.homework.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassManagementService {

    private final DepartmentRepository departmentRepository;
    private final MajorRepository majorRepository;
    private final ClassRepository classRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    public List<TreeNode> getClassTree() {
        List<Department> departments = departmentRepository.findAll();
        List<TreeNode> tree = new ArrayList<>();

        for (Department dept : departments) {
            TreeNode deptNode = new TreeNode();
            deptNode.setId(dept.getId());
            deptNode.setLabel(dept.getName());
            deptNode.setType("department");
            deptNode.setChildren(new ArrayList<>());

            List<Major> majors = majorRepository.findByDepartmentId(dept.getId());
            for (Major major : majors) {
                TreeNode majorNode = new TreeNode();
                majorNode.setId(major.getId());
                majorNode.setLabel(major.getName());
                majorNode.setType("major");
                majorNode.setChildren(new ArrayList<>());

                List<Class> classes = classRepository.findByMajorId(major.getId());
                Map<String, List<Class>> gradeGroups = classes.stream()
                    .collect(Collectors.groupingBy(Class::getGrade));

                for (Map.Entry<String, List<Class>> entry : gradeGroups.entrySet()) {
                    TreeNode gradeNode = new TreeNode();
                    gradeNode.setId(-1L);
                    gradeNode.setLabel(entry.getKey() + "级");
                    gradeNode.setType("grade");
                    gradeNode.setChildren(new ArrayList<>());

                    for (Class clazz : entry.getValue()) {
                        TreeNode classNode = new TreeNode();
                        classNode.setId(clazz.getId());
                        classNode.setLabel(clazz.getName());
                        classNode.setType("class");
                        gradeNode.getChildren().add(classNode);
                    }

                    majorNode.getChildren().add(gradeNode);
                }

                deptNode.getChildren().add(majorNode);
            }

            tree.add(deptNode);
        }

        return tree;
    }

    public ClassDetailDTO getClassDetail(Long classId) {
        Class clazz = classRepository.findById(classId)
            .orElseThrow(() -> new ResourceNotFoundException("班级不存在"));

        Major major = majorRepository.findById(clazz.getMajorId())
            .orElseThrow(() -> new ResourceNotFoundException("专业不存在"));

        Department department = departmentRepository.findById(major.getDepartmentId())
            .orElseThrow(() -> new ResourceNotFoundException("学院不存在"));

        List<User> students = userRepository.findByClassIdAndRole(classId, "STUDENT");
        List<StudentDTO> studentDTOs = students.stream().map(this::convertToStudentDTO).collect(Collectors.toList());

        ClassStatistics statistics = calculateClassStatistics(classId);

        ClassDetailDTO dto = new ClassDetailDTO();
        dto.setClassInfo(clazz);
        dto.setDepartmentName(department.getName());
        dto.setMajorName(major.getName());
        dto.setClassName(clazz.getName());
        dto.setStudents(studentDTOs);
        dto.setStatistics(statistics);

        return dto;
    }

    public ClassDetailDTO getClassDetailByStudentId(Long studentId) {
        User student = userRepository.findById(studentId).orElse(null);
        if (student == null || student.getClassId() == null) {
            return null;
        }
        return getClassDetail(student.getClassId());
    }

    private StudentDTO convertToStudentDTO(User user) {
        StudentDTO dto = new StudentDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setName(user.getName());
        dto.setClassId(user.getClassId());
        dto.setCreateTime(user.getCreateTime());

        long submissionCount = submissionRepository.countByStudentId(user.getId());
        long totalAssignments = assignmentRepository.count();
        double submissionRate = totalAssignments > 0 ? (submissionCount * 100.0 / totalAssignments) : 0;

        dto.setSubmissionCount((int) submissionCount);
        dto.setSubmissionRate(Math.round(submissionRate * 100.0) / 100.0);

        return dto;
    }

    public ClassStatistics calculateClassStatistics(Long classId) {
        Class clazz = classRepository.findById(classId)
            .orElseThrow(() -> new ResourceNotFoundException("班级不存在"));

        List<User> students = userRepository.findByClassIdAndRole(classId, "STUDENT");
        int studentCount = students.size();

        long totalAssignments = assignmentRepository.count();
        long totalSubmissions = 0;
        int totalStudentSubmissions = 0;

        for (User student : students) {
            long studentSubmissions = submissionRepository.countByStudentId(student.getId());
            totalStudentSubmissions += studentSubmissions;
            if (studentSubmissions > 0) {
                totalSubmissions++;
            }
        }

        double submissionRate = studentCount > 0 ? (totalSubmissions * 100.0 / studentCount) : 0;
        double avgSubmissionCount = studentCount > 0 ? (totalStudentSubmissions * 1.0 / studentCount) : 0;

        ClassStatistics statistics = new ClassStatistics();
        statistics.setClassId(classId);
        statistics.setClassName(clazz.getName());
        statistics.setStudentCount(studentCount);
        statistics.setSubmissionRate(Math.round(submissionRate * 100.0) / 100.0);
        statistics.setAvgSubmissionCount(Math.round(avgSubmissionCount * 100.0) / 100.0);
        statistics.setTotalAssignments((int) totalAssignments);
        statistics.setTotalSubmissions(totalStudentSubmissions);

        return statistics;
    }

    public List<ClassStatistics> getMultipleClassStatistics(List<Long> classIds) {
        return classIds.stream()
            .map(this::calculateClassStatistics)
            .collect(Collectors.toList());
    }

    @Transactional
    public void transferStudents(List<Long> studentIds, Long targetClassId) {
        if (!classRepository.existsById(targetClassId)) {
            throw new ResourceNotFoundException("目标班级不存在");
        }

        for (Long studentId : studentIds) {
            User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("学生不存在: " + studentId));
            student.setClassId(targetClassId);
            userRepository.save(student);
        }
    }

    public List<Class> getAllClasses() {
        return classRepository.findAll();
    }

    public Class createClass(Class clazz) {
        if (classRepository.existsByCode(clazz.getCode())) {
            throw new BusinessException("班级编号已存在");
        }
        return classRepository.save(clazz);
    }

    public Class updateClass(Long id, Class clazz) {
        Class existing = classRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("班级不存在"));

        if (!existing.getCode().equals(clazz.getCode()) && classRepository.existsByCode(clazz.getCode())) {
            throw new BusinessException("班级编号已存在");
        }

        existing.setCode(clazz.getCode());
        existing.setName(clazz.getName());
        existing.setGrade(clazz.getGrade());
        existing.setMajorId(clazz.getMajorId());
        existing.setDescription(clazz.getDescription());

        return classRepository.save(existing);
    }

    @Transactional
    public void deleteClass(Long id) {
        long studentCount = userRepository.countByClassId(id);
        if (studentCount > 0) {
            throw new BusinessException("该班级下还有学生，无法删除");
        }
        classRepository.deleteById(id);
    }

    public Department createDepartment(Department department) {
        if (departmentRepository.existsByCode(department.getCode())) {
            throw new BusinessException("学院编号已存在");
        }
        return departmentRepository.save(department);
    }

    public Major createMajor(Major major) {
        if (majorRepository.existsByCode(major.getCode())) {
            throw new BusinessException("专业编号已存在");
        }
        return majorRepository.save(major);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public List<Major> getMajorsByDepartment(Long departmentId) {
        return majorRepository.findByDepartmentId(departmentId);
    }
}
