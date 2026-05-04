package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.dao.mapper.HarvestRecordMapper;
import com.zqbee.dao.mapper.QualityTestMapper;
import com.zqbee.entity.HarvestRecord;
import com.zqbee.entity.QualityTest;
import com.zqbee.entity.enums.HarvestStatus;
import com.zqbee.entity.enums.TestType;
import com.zqbee.entity.enums.YesNo;
import com.zqbee.service.QualityTestService;
import com.zqbee.service.dto.QualityTestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QualityTestServiceImpl implements QualityTestService {

    private final QualityTestMapper qualityTestMapper;
    private final HarvestRecordMapper harvestRecordMapper;

    @Override
    @Transactional
    public QualityTest createQualityTest(QualityTestDTO dto) {
        HarvestRecord harvest = harvestRecordMapper.selectOne(
                new LambdaQueryWrapper<HarvestRecord>()
                        .eq(HarvestRecord::getBatchNo, dto.getHarvestBatchNo())
        );
        if (harvest == null) {
            throw new BusinessException("采蜜批次不存在");
        }

        QualityTest test = new QualityTest();
        BeanUtils.copyProperties(dto, test);
        test.setStandard(dto.getTestType() != null ? dto.getTestType().getStandardValue() : dto.getStandard());
        test.setTestedAt(dto.getTestedAt() != null ? dto.getTestedAt() : LocalDateTime.now());
        
        if (test.getPassed() == null) {
            test.setPassed(autoEvaluateTestResult(test));
        }

        qualityTestMapper.insert(test);

        if (harvest.getStatus() == HarvestStatus.EXTRACTED) {
            harvest.setStatus(HarvestStatus.TESTING);
            harvestRecordMapper.updateById(harvest);
        }

        return test;
    }

    @Override
    public List<QualityTest> getTestsByBatchNo(String batchNo) {
        LambdaQueryWrapper<QualityTest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityTest::getHarvestBatchNo, batchNo)
               .orderByDesc(QualityTest::getTestedAt);
        return qualityTestMapper.selectList(wrapper);
    }

    @Override
    public boolean isAllTestsPassed(String batchNo) {
        List<QualityTest> tests = getTestsByBatchNo(batchNo);
        if (tests.isEmpty()) {
            return false;
        }
        return tests.stream().allMatch(t -> t.getPassed() == YesNo.YES);
    }

    @Override
    public QualityTest getTestById(Long id) {
        QualityTest test = qualityTestMapper.selectById(id);
        if (test == null) {
            throw new BusinessException("质检记录不存在");
        }
        return test;
    }

    @Override
    public boolean canCreateProduct(String batchNo) {
        List<QualityTest> tests = getTestsByBatchNo(batchNo);
        
        if (tests.isEmpty()) {
            return false;
        }
        
        return tests.stream().allMatch(t -> t.getPassed() == YesNo.YES);
    }

    private YesNo autoEvaluateTestResult(QualityTest test) {
        if (test.getResult() == null || test.getResult().isEmpty()) {
            return YesNo.NO;
        }

        TestType testType = test.getTestType();
        if (testType == null) {
            return YesNo.NO;
        }

        String result = test.getResult().trim().toUpperCase();
        String standard = test.getStandard();

        return switch (testType) {
            case MOISTURE -> evaluateMoisture(result);
            case HMF -> evaluateHMF(result);
            case DIASTASE_NUMBER -> evaluateDiastaseNumber(result);
            case ANTIBIOTIC_RESIDUE -> result.contains("未检出") || result.contains("NEGATIVE") || result.equals("N.D.") 
                    ? YesNo.YES : YesNo.NO;
            case POLLEN_ANALYSIS, HEAVY_METAL -> YesNo.YES;
        };
    }

    private YesNo evaluateMoisture(String result) {
        try {
            double value = Double.parseDouble(result.replace("%", "").trim());
            return value <= 20.0 ? YesNo.YES : YesNo.NO;
        } catch (NumberFormatException e) {
            return YesNo.NO;
        }
    }

    private YesNo evaluateHMF(String result) {
        try {
            double value = Double.parseDouble(result.replace("mg/kg", "").replace("MG/KG", "").trim());
            return value <= 40.0 ? YesNo.YES : YesNo.NO;
        } catch (NumberFormatException e) {
            return YesNo.NO;
        }
    }

    private YesNo evaluateDiastaseNumber(String result) {
        try {
            double value = Double.parseDouble(result.trim());
            return value >= 8.0 ? YesNo.YES : YesNo.NO;
        } catch (NumberFormatException e) {
            return YesNo.NO;
        }
    }
}
