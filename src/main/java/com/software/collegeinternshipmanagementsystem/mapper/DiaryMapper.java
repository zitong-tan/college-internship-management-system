package com.software.collegeinternshipmanagementsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.software.collegeinternshipmanagementsystem.entity.Diary;
import org.apache.ibatis.annotations.Mapper;

/**
 * 实习日志Mapper
 */
@Mapper
public interface DiaryMapper extends BaseMapper<Diary> {
}
