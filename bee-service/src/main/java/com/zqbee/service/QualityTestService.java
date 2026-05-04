package com.zqbee.service;

import com.zqbee.entity.QualityTest;
import com.zqbee.service.dto.QualityTestDTO;

import java.util.List;

public interface QualityTestService {

    QualityTest createQualityTest(QualityTestDTO dto);

    List<QualityTest> getTestsByBatchNo(String batchNo);

    boolean isAllTestsPassed(String batchNo);

    QualityTest getTestById(Long id);

    boolean canCreateProduct(String batchNo);
}
