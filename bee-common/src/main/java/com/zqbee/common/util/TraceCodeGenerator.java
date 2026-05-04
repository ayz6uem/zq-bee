package com.zqbee.common.util;

import cn.hutool.core.util.IdUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TraceCodeGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String PREFIX = "BEE";

    private TraceCodeGenerator() {
    }

    public static String generateTraceCode(Long apiaryId) {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        String apiaryPart = String.format("%04d", apiaryId % 10000);
        String randomPart = IdUtil.simpleUUID().substring(0, 8).toUpperCase();
        return String.format("%s%s%s%s", PREFIX, datePart, apiaryPart, randomPart);
    }

    public static String generateBatchNo(Long apiaryId) {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        String apiaryPart = String.format("%04d", apiaryId % 10000);
        String randomPart = IdUtil.objectId().substring(0, 6).toUpperCase();
        return String.format("HB%s%s%s", datePart, apiaryPart, randomPart);
    }
}
