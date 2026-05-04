package com.zqbee.service;

import com.zqbee.service.dto.StatisticsDTO;

public interface StatisticsService {

    StatisticsDTO getStatistics();

    byte[] exportStatistics();
}
