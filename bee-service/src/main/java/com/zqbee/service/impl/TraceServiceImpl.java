package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.JsonUtil;
import com.zqbee.dao.mapper.*;
import com.zqbee.entity.*;
import com.zqbee.entity.enums.HoneyType;
import com.zqbee.service.TraceService;
import com.zqbee.service.dto.TraceInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraceServiceImpl implements TraceService {

    private final ProductMapper productMapper;
    private final HarvestRecordMapper harvestRecordMapper;
    private final HiveMapper hiveMapper;
    private final ApiaryMapper apiaryMapper;
    private final QualityTestMapper qualityTestMapper;

    @Override
    public TraceInfoDTO getTraceInfo(String traceCode) {
        Product product = productMapper.selectOne(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getTraceCode, traceCode)
        );
        if (product == null) {
            throw new BusinessException("溯源码不存在");
        }

        HarvestRecord harvest = harvestRecordMapper.selectOne(
                new LambdaQueryWrapper<HarvestRecord>()
                        .eq(HarvestRecord::getBatchNo, product.getHarvestBatchNo())
        );
        if (harvest == null) {
            throw new BusinessException("采蜜记录不存在");
        }

        Hive hive = hiveMapper.selectById(harvest.getHiveId());
        Apiary apiary = hive != null ? apiaryMapper.selectById(hive.getApiaryId()) : null;

        List<QualityTest> qualityTests = qualityTestMapper.selectList(
                new LambdaQueryWrapper<QualityTest>()
                        .eq(QualityTest::getHarvestBatchNo, product.getHarvestBatchNo())
        );

        return buildTraceInfoDTO(product, harvest, apiary, qualityTests);
    }

    private TraceInfoDTO buildTraceInfoDTO(Product product, HarvestRecord harvest, 
                                            Apiary apiary, List<QualityTest> qualityTests) {
        TraceInfoDTO dto = new TraceInfoDTO();
        
        dto.setTraceCode(product.getTraceCode());
        dto.setProductName(product.getName());
        dto.setHoneyType(product.getHoneyType() != null ? 
                product.getHoneyType().getDescription() : 
                (harvest.getHoneyType() != null ? harvest.getHoneyType().getDescription() : "未知"));
        dto.setWeightGrams(product.getWeightGrams());
        dto.setFloraSource(product.getFloraSource());
        dto.setHarvestSeason(product.getHarvestSeason());
        dto.setShelfLife(product.getShelfLife());
        dto.setStorageAdvice(product.getStorageAdvice());
        dto.setAllQualityPassed(qualityTests.stream().allMatch(qt -> 
                qt.getPassed() != null && qt.getPassed().toBoolean()));

        if (apiary != null) {
            TraceInfoDTO.ApiaryInfo apiaryInfo = new TraceInfoDTO.ApiaryInfo();
            apiaryInfo.setName(apiary.getName());
            apiaryInfo.setAltitude(apiary.getAltitude());
            apiaryInfo.setEnvironmentType(apiary.getEnvironmentType() != null ? 
                    apiary.getEnvironmentType().getDescription() : null);
            
            if (apiary.getSurroundingFlora() != null) {
                apiaryInfo.setSurroundingFlora(parseJsonArray(apiary.getSurroundingFlora()));
            }
            if (apiary.getImages() != null) {
                apiaryInfo.setImages(parseJsonArray(apiary.getImages()));
            }
            if (apiary.getLocation() != null) {
                apiaryInfo.setLocation(parseLocation(apiary.getLocation()));
            }
            dto.setApiary(apiaryInfo);
        }

        if (harvest != null) {
            TraceInfoDTO.HarvestInfo harvestInfo = new TraceInfoDTO.HarvestInfo();
            harvestInfo.setHarvestDate(harvest.getHarvestDate());
            harvestInfo.setWeightKg(harvest.getWeightKg());
            harvestInfo.setMoistureContent(harvest.getMoistureContent());
            harvestInfo.setColor(harvest.getColor() != null ? harvest.getColor().getDescription() : null);
            harvestInfo.setFlavor(harvest.getFlavor());
            harvestInfo.setExtractionMethod(harvest.getExtractionMethod() != null ? 
                    harvest.getExtractionMethod().getDescription() : null);
            harvestInfo.setBatchNo(harvest.getBatchNo());
            dto.setHarvest(harvestInfo);
        }

        List<TraceInfoDTO.QualityTestInfo> testInfos = new ArrayList<>();
        for (QualityTest test : qualityTests) {
            TraceInfoDTO.QualityTestInfo info = new TraceInfoDTO.QualityTestInfo();
            info.setTestType(test.getTestType() != null ? test.getTestType().getDescription() : null);
            info.setResult(test.getResult());
            info.setStandard(test.getStandard());
            info.setPassed(test.getPassed() != null ? test.getPassed().toBoolean() : null);
            info.setLabName(test.getLabName());
            info.setReportUrl(test.getReportUrl());
            testInfos.add(info);
        }
        dto.setQualityTests(testInfos);

        TraceInfoDTO.BeekeeperInfo beekeeperInfo = new TraceInfoDTO.BeekeeperInfo();
        beekeeperInfo.setName("养蜂人");
        beekeeperInfo.setContact("请联系经销商");
        beekeeperInfo.setExperience("专业养蜂经验");
        dto.setBeekeeper(beekeeperInfo);

        return dto;
    }

    private List<String> parseJsonArray(String json) {
        try {
            return JsonUtil.parseArray(json, String.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private String parseLocation(String json) {
        try {
            var map = JsonUtil.parseMap(json);
            if (map != null && map.get("address") != null) {
                return map.get("address").toString();
            }
        } catch (Exception e) {
            // ignore
        }
        return json;
    }
}
