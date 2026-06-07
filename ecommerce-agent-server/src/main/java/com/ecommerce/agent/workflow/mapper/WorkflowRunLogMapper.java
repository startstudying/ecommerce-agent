package com.ecommerce.agent.workflow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.workflow.entity.WorkflowRunLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkflowRunLogMapper extends BaseMapper<WorkflowRunLog> {
}
