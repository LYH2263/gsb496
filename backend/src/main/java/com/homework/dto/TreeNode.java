package com.homework.dto;

import lombok.Data;
import java.util.List;

@Data
public class TreeNode {
    private Long id;
    private String label;
    private String type;
    private List<TreeNode> children;
}
