package com.homework.controller;

import com.homework.dto.*;
import com.homework.entity.Class;
import com.homework.entity.Department;
import com.homework.entity.Major;
import com.homework.service.ClassManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class-management")
@RequiredArgsConstructor
public class ClassManagementController {

    private final ClassManagementService classManagementService;

    @GetMapping("/tree")
    public ResponseEntity<ApiResponse<List<TreeNode>>> getClassTree() {
        List<TreeNode> tree = classManagementService.getClassTree();
        return ResponseEntity.ok(ApiResponse.success(tree));
    }

    @GetMapping("/classes/{id}")
    public ResponseEntity<ApiResponse<ClassDetailDTO>> getClassDetail(@PathVariable Long id) {
        ClassDetailDTO detail = classManagementService.getClassDetail(id);
        return ResponseEntity.ok(ApiResponse.success(detail));
    }

    @GetMapping("/classes")
    public ResponseEntity<ApiResponse<List<Class>>> getAllClasses() {
        List<Class> classes = classManagementService.getAllClasses();
        return ResponseEntity.ok(ApiResponse.success(classes));
    }

    @PostMapping("/classes")
    public ResponseEntity<ApiResponse<Class>> createClass(@RequestBody Class clazz) {
        Class created = classManagementService.createClass(clazz);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @PutMapping("/classes/{id}")
    public ResponseEntity<ApiResponse<Class>> updateClass(@PathVariable Long id, @RequestBody Class clazz) {
        Class updated = classManagementService.updateClass(id, clazz);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @DeleteMapping("/classes/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteClass(@PathVariable Long id) {
        classManagementService.deleteClass(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/classes/{id}/statistics")
    public ResponseEntity<ApiResponse<ClassStatistics>> getClassStatistics(@PathVariable Long id) {
        ClassStatistics statistics = classManagementService.calculateClassStatistics(id);
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    @PostMapping("/classes/statistics/batch")
    public ResponseEntity<ApiResponse<List<ClassStatistics>>> getMultipleClassStatistics(@RequestBody List<Long> classIds) {
        List<ClassStatistics> statistics = classManagementService.getMultipleClassStatistics(classIds);
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    @PostMapping("/students/transfer")
    public ResponseEntity<ApiResponse<Void>> transferStudents(@RequestBody TransferClassRequest request) {
        classManagementService.transferStudents(request.getStudentIds(), request.getTargetClassId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<Department>>> getAllDepartments() {
        List<Department> departments = classManagementService.getAllDepartments();
        return ResponseEntity.ok(ApiResponse.success(departments));
    }

    @PostMapping("/departments")
    public ResponseEntity<ApiResponse<Department>> createDepartment(@RequestBody Department department) {
        Department created = classManagementService.createDepartment(department);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @GetMapping("/departments/{departmentId}/majors")
    public ResponseEntity<ApiResponse<List<Major>>> getMajorsByDepartment(@PathVariable Long departmentId) {
        List<Major> majors = classManagementService.getMajorsByDepartment(departmentId);
        return ResponseEntity.ok(ApiResponse.success(majors));
    }

    @PostMapping("/majors")
    public ResponseEntity<ApiResponse<Major>> createMajor(@RequestBody Major major) {
        Major created = classManagementService.createMajor(major);
        return ResponseEntity.ok(ApiResponse.success(created));
    }
}
