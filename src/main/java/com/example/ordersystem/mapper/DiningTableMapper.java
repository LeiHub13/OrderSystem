package com.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ordersystem.entity.DiningTable;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 桌台 Mapper
 */
@Mapper
public interface DiningTableMapper extends BaseMapper<DiningTable> {

    /** 管理端:全部桌台 */
    @Select("SELECT * FROM dining_table ORDER BY id ASC")
    List<DiningTable> findAllOrderById();

    /** 按状态查桌台 */
    @Select("SELECT * FROM dining_table WHERE status = #{status} ORDER BY id ASC")
    List<DiningTable> findByStatus(@Param("status") Integer status);
}
