package com.ecommerce.agent.ai.gateway.eval.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalDataset;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalSample;
import com.ecommerce.agent.ai.gateway.eval.mapper.EvalDatasetMapper;
import com.ecommerce.agent.ai.gateway.eval.mapper.EvalSampleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评估数据集服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvalDatasetService {

    private final EvalDatasetMapper datasetMapper;
    private final EvalSampleMapper sampleMapper;

    /**
     * 获取租户的数据集列表
     */
    public List<EvalDataset> listDatasets(Long tenantId) {
        return datasetMapper.selectList(
                new LambdaQueryWrapper<EvalDataset>()
                        .eq(EvalDataset::getTenantId, tenantId)
                        .eq(EvalDataset::getStatus, "ACTIVE")
                        .orderByDesc(EvalDataset::getCreatedAt)
        );
    }

    /**
     * 根据 datasetCode 获取数据集
     */
    public EvalDataset getByCode(Long tenantId, String datasetCode) {
        return datasetMapper.selectOne(
                new LambdaQueryWrapper<EvalDataset>()
                        .eq(EvalDataset::getTenantId, tenantId)
                        .eq(EvalDataset::getDatasetCode, datasetCode)
                        .last("LIMIT 1")
        );
    }

    /**
     * 保存数据集（创建/更新）
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveDataset(EvalDataset dataset) {
        if (dataset.getId() == null) {
            dataset.setCreatedAt(LocalDateTime.now());
            dataset.setUpdatedAt(LocalDateTime.now());
            datasetMapper.insert(dataset);
            log.info("Created eval dataset: code={}, tenantId={}", dataset.getDatasetCode(), dataset.getTenantId());
        } else {
            dataset.setUpdatedAt(LocalDateTime.now());
            datasetMapper.updateById(dataset);
            log.info("Updated eval dataset: id={}", dataset.getId());
        }
    }

    /**
     * 添加评估样本，并更新数据集的样本计数
     */
    @Transactional(rollbackFor = Exception.class)
    public void addSample(EvalSample sample) {
        if (sample.getCreatedAt() == null) {
            sample.setCreatedAt(LocalDateTime.now());
        }
        sampleMapper.insert(sample);

        // 更新数据集的样本计数
        Long count = sampleMapper.selectCount(
                new LambdaQueryWrapper<EvalSample>()
                        .eq(EvalSample::getDatasetId, sample.getDatasetId())
        );
        EvalDataset dataset = new EvalDataset();
        dataset.setId(sample.getDatasetId());
        dataset.setSampleCount(count.intValue());
        dataset.setUpdatedAt(LocalDateTime.now());
        datasetMapper.updateById(dataset);

        log.info("Added eval sample: datasetId={}, sampleIndex={}", sample.getDatasetId(), sample.getSampleIndex());
    }

    /**
     * 获取数据集下的所有样本
     */
    public List<EvalSample> listSamples(Long datasetId) {
        return sampleMapper.selectList(
                new LambdaQueryWrapper<EvalSample>()
                        .eq(EvalSample::getDatasetId, datasetId)
                        .orderByAsc(EvalSample::getSampleIndex)
        );
    }
}
