package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.DomainEventOutbox;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface DomainEventOutboxMapper extends BaseMapper<DomainEventOutbox> {

    /**
     * 批量更新事件状态
     */
    @Update("<script>" +
            "UPDATE domain_event_outbox SET status = #{status}, processed_at = NOW(), error_message = #{errorMessage}" +
            " WHERE id IN" +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateStatus(@Param("ids") List<Long> ids,
                          @Param("status") Integer status,
                          @Param("errorMessage") String errorMessage);
}
