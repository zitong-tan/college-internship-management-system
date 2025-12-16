package com.software.collegeinternshipmanagementsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.software.collegeinternshipmanagementsystem.entity.ReviewHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 审核历史 Mapper
 */
@Mapper
public interface ReviewHistoryMapper extends BaseMapper<ReviewHistory> {
}
