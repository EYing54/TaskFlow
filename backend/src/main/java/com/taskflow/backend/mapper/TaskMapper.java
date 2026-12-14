package com.taskflow.backend.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskflow.backend.entity.Task;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    /**
     * 按任务状态统计数量
     */
    @Select("""
            SELECT status, COUNT(*) AS cnt
            FROM task
            WHERE user_id = #{userId}
            GROUP BY status
            ORDER BY status
            """)
    List<Map<String, Object>> countByStatus(
            @Param("userId") Long userId);

    /**
     * 按任务优先级统计数量
     */
    @Select("""
            SELECT priority, COUNT(*) AS cnt
            FROM task
            WHERE user_id = #{userId}
            GROUP BY priority
            ORDER BY priority
            """)
    List<Map<String, Object>> countByPriority(
            @Param("userId") Long userId);

    /**
     * 按任务分类统计数量
     */
    @Select("""
            SELECT
                COALESCE(NULLIF(TRIM(category), ''), '未分类') AS category,
                COUNT(*) AS cnt
            FROM task
            WHERE user_id = #{userId}
            GROUP BY COALESCE(NULLIF(TRIM(category), ''), '未分类')
            ORDER BY cnt DESC, category ASC
            """)
    List<Map<String, Object>> countByCategory(
            @Param("userId") Long userId);
}