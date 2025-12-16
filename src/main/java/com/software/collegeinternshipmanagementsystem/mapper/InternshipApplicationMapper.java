package com.software.collegeinternshipmanagementsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.software.collegeinternshipmanagementsystem.entity.InternshipApplication;
import org.apache.ibatis.annotations.Mapper;

/**
 * 实习申报 Mapper
 */
@Mapper
public interface InternshipApplicationMapper extends BaseMapper<InternshipApplication> {
}
