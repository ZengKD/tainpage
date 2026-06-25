package com.example.campuserrand.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SelectRunnerRequest {
    @NotNull(message = "骑手ID不能为空")
    private Long runnerId;
}