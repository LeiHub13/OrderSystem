package com.example.ordersystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.ordersystem.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 订单 Mapper
 * <p>
 * 按状态查/活跃订单查用 LambdaQueryWrapper(BaseMapper.selectList),不再单独定义 findByStatus。
 * 这里只保留两个有特殊语义的方法:
 *   - findByOrderNo:按业务订单号查单条
 *   - updateStatusIfMatch:状态机核心,带条件 UPDATE 防并发
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 按业务订单号查询 */
    @Select("SELECT * FROM orders WHERE order_no = #{orderNo}")
    Order findByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 状态机核心:带条件更新,保证并发安全
     * UPDATE ... WHERE id=? AND status=?,只有当前状态匹配才会更新成功
     * @return 受影响行数 1=成功 0=状态已变(并发冲突)
     */
    @Update("UPDATE orders SET status = #{toStatus}, update_time = NOW() WHERE id = #{id} AND status = #{fromStatus}")
    int updateStatusIfMatch(@Param("id") Long id,
                            @Param("fromStatus") Integer fromStatus,
                            @Param("toStatus") Integer toStatus);
}
