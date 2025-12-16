package com.software.collegeinternshipmanagementsystem.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 批量导入用户请求
 */
@Data
public class ImportUsersRequest {
    
    @NotEmpty(message = "用户列表不能为空")
    private List<CreateUserRequest> users;
}
