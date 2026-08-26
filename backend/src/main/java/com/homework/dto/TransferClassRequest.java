package com.homework.dto;

import lombok.Data;
import java.util.List;

@Data
public class TransferClassRequest {
    private List<Long> studentIds;
    private Long targetClassId;
}
