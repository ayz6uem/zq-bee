package com.zqbee.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.dao.mapper.*;
import com.zqbee.entity.*;
import com.zqbee.service.HiveService;
import com.zqbee.service.StatisticsService;
import com.zqbee.service.dto.StatisticsDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final HiveMapper hiveMapper;
    private final ApiaryMapper apiaryMapper;
    private final HarvestRecordMapper harvestRecordMapper;
    private final InspectionRecordMapper inspectionRecordMapper;
    private final HiveService hiveService;

    @Override
    public StatisticsDTO getStatistics() {
        StatisticsDTO dto = new StatisticsDTO();
        
        dto.setApiaryProductions(calculateApiaryProductions());
        dto.setYearlyTrend(calculateYearlyTrend());
        dto.setHealthRate(calculateHealthRate());
        dto.setHoneyTypeProductions(calculateHoneyTypeProductions());
        dto.setInspectionFrequency(calculateInspectionFrequency());
        
        return dto;
    }

    @Override
    public byte[] exportStatistics() {
        StatisticsDTO stats = getStatistics();
        
        List<Map<String, Object>> data = new ArrayList<>();
        
        data.add(createRow("统计类型", "总蜂箱数", "健康蜂箱数", "健康率", ""));
        data.add(createRow("蜂群健康", 
                stats.getApiaryProductions().stream().mapToInt(p -> p.getHiveCount() != null ? p.getHiveCount() : 0).sum(),
                (int) Math.round(stats.getHealthRate() * 100),
                String.format("%.2f%%", stats.getHealthRate() * 100),
                ""));
        
        data.add(createRow("", "", "", "", ""));
        data.add(createRow("统计类型", "蜂场名称", "总产量(kg)", "蜂箱数", ""));
        
        for (StatisticsDTO.ApiaryProduction ap : stats.getApiaryProductions()) {
            data.add(createRow("蜂场产量",
                    ap.getApiaryName(),
                    ap.getTotalWeightKg(),
                    ap.getHiveCount(),
                    ""));
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        EasyExcel.write(outputStream)
                .head(Arrays.asList(
                        Arrays.asList("蜜蜂养殖统计报表"),
                        Arrays.asList("统计类型", "详情1", "详情2", "详情3", "详情4")
                ))
                .sheet("统计数据")
                .doWrite(data);
        
        return outputStream.toByteArray();
    }

    private List<StatisticsDTO.ApiaryProduction> calculateApiaryProductions() {
        List<Apiary> apiaries = apiaryMapper.selectList(null);
        List<HarvestRecord> harvests = harvestRecordMapper.selectList(null);
        
        Map<Long, Double> apiaryProduction = new HashMap<>();
        Map<Long, List<Long>> hiveApiaryMap = new HashMap<>();
        
        List<Hive> hives = hiveMapper.selectList(null);
        for (Hive hive : hives) {
            hiveApiaryMap.computeIfAbsent(hive.getApiaryId(), k -> new ArrayList<>()).add(hive.getId());
        }
        
        for (HarvestRecord harvest : harvests) {
            for (Map.Entry<Long, List<Long>> entry : hiveApiaryMap.entrySet()) {
                if (entry.getValue().contains(harvest.getHiveId())) {
                    apiaryProduction.merge(entry.getKey(), 
                            harvest.getWeightKg() != null ? harvest.getWeightKg() : 0.0, 
                            Double::sum);
                    break;
                }
            }
        }
        
        List<StatisticsDTO.ApiaryProduction> result = new ArrayList<>();
        for (Apiary apiary : apiaries) {
            StatisticsDTO.ApiaryProduction ap = new StatisticsDTO.ApiaryProduction();
            ap.setApiaryId(apiary.getId());
            ap.setApiaryName(apiary.getName());
            ap.setTotalWeightKg(apiaryProduction.getOrDefault(apiary.getId(), 0.0));
            ap.setHiveCount(hiveApiaryMap.getOrDefault(apiary.getId(), Collections.emptyList()).size());
            result.add(ap);
        }
        
        return result;
    }

    private List<StatisticsDTO.MonthlyProduction> calculateYearlyTrend() {
        List<HarvestRecord> harvests = harvestRecordMapper.selectList(null);
        
        Map<String, Double> monthlyMap = new TreeMap<>();
        
        for (HarvestRecord harvest : harvests) {
            if (harvest.getHarvestDate() != null) {
                String key = String.format("%d-%02d", 
                        harvest.getHarvestDate().getYear(), 
                        harvest.getHarvestDate().getMonthValue());
                monthlyMap.merge(key, harvest.getWeightKg() != null ? harvest.getWeightKg() : 0.0, Double::sum);
            }
        }
        
        List<StatisticsDTO.MonthlyProduction> result = new ArrayList<>();
        for (Map.Entry<String, Double> entry : monthlyMap.entrySet()) {
            String[] parts = entry.getKey().split("-");
            StatisticsDTO.MonthlyProduction mp = new StatisticsDTO.MonthlyProduction();
            mp.setYear(Integer.parseInt(parts[0]));
            mp.setMonth(Integer.parseInt(parts[1]));
            mp.setTotalWeightKg(entry.getValue());
            result.add(mp);
        }
        
        return result;
    }

    private Double calculateHealthRate() {
        List<Hive> hives = hiveMapper.selectList(null);
        
        if (hives.isEmpty()) {
            return 1.0;
        }
        
        long healthyCount = hives.stream()
                .filter(h -> "GREEN".equals(hiveService.getHealthColor(h)))
                .count();
        
        return (double) healthyCount / hives.size();
    }

    private List<StatisticsDTO.HoneyTypeProduction> calculateHoneyTypeProductions() {
        List<HarvestRecord> harvests = harvestRecordMapper.selectList(null);
        
        Map<String, Double> typeMap = new HashMap<>();
        double totalWeight = 0.0;
        
        for (HarvestRecord harvest : harvests) {
            String type = harvest.getHoneyType() != null ? 
                    harvest.getHoneyType().getDescription() : "未知";
            double weight = harvest.getWeightKg() != null ? harvest.getWeightKg() : 0.0;
            typeMap.merge(type, weight, Double::sum);
            totalWeight += weight;
        }
        
        List<StatisticsDTO.HoneyTypeProduction> result = new ArrayList<>();
        for (Map.Entry<String, Double> entry : typeMap.entrySet()) {
            StatisticsDTO.HoneyTypeProduction htp = new StatisticsDTO.HoneyTypeProduction();
            htp.setHoneyType(entry.getKey());
            htp.setTotalWeightKg(entry.getValue());
            htp.setPercentage(totalWeight > 0 ? 
                    BigDecimal.valueOf(entry.getValue() / totalWeight * 100)
                            .setScale(2, RoundingMode.HALF_UP) : 
                    BigDecimal.ZERO);
            result.add(htp);
        }
        
        return result;
    }

    private StatisticsDTO.InspectionFrequency calculateInspectionFrequency() {
        List<InspectionRecord> inspections = inspectionRecordMapper.selectList(null);
        List<Hive> hives = hiveMapper.selectList(null);
        
        StatisticsDTO.InspectionFrequency result = new StatisticsDTO.InspectionFrequency();
        result.setTotalInspections(inspections.size());
        
        Map<String, Integer> byMonth = new TreeMap<>();
        for (InspectionRecord inspection : inspections) {
            if (inspection.getInspectionDate() != null) {
                String key = String.format("%d-%02d", 
                        inspection.getInspectionDate().getYear(), 
                        inspection.getInspectionDate().getMonthValue());
                byMonth.merge(key, 1, Integer::sum);
            }
        }
        result.setByMonth(byMonth);
        
        long overdueCount = hives.stream()
                .filter(hiveService::isInspectionOverdue)
                .count();
        result.setOverdueCount((int) overdueCount);
        
        result.setAvgInspectionIntervalDays(14.0);
        
        return result;
    }

    private Map<String, Object> createRow(Object... values) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i++) {
            row.put("col" + i, values[i]);
        }
        return row;
    }
}
