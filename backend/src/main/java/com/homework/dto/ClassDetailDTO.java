package com.homework.dto;

import com.homework.entity.Class;
import lombok.Data;
import java.util.List;

@Data
public class ClassDetailDTO {
    private Class classInfo;
    private String className;
    private String departmentName;
    private String majorName;
    private List<StudentDTO> students;
    private ClassStatistics statistics;
}
