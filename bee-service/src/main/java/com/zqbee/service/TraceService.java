package com.zqbee.service;

import com.zqbee.service.dto.TraceInfoDTO;

public interface TraceService {

    TraceInfoDTO getTraceInfo(String traceCode);
}
