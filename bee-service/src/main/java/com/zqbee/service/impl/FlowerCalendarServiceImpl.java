package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.dao.mapper.FlowerCalendarMapper;
import com.zqbee.entity.FlowerCalendar;
import com.zqbee.service.FlowerCalendarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowerCalendarServiceImpl implements FlowerCalendarService {

    private final FlowerCalendarMapper flowerCalendarMapper;

    @Override
    @Cacheable(value = "flowerCalendarCache", key = "'all'")
    public List<FlowerCalendar> getAllFlowerCalendars() {
        LambdaQueryWrapper<FlowerCalendar> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(FlowerCalendar::getRegion)
               .orderByAsc(FlowerCalendar::getStartMonth);
        return flowerCalendarMapper.selectList(wrapper);
    }

    @Override
    @Cacheable(value = "flowerCalendarCache", key = "'month:' + #month")
    public List<FlowerCalendar> getFlowerCalendarsByMonth(Integer month) {
        if (month < 1 || month > 12) {
            throw new BusinessException("无效的月份");
        }
        
        LambdaQueryWrapper<FlowerCalendar> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(FlowerCalendar::getStartMonth, month)
               .ge(FlowerCalendar::getEndMonth, month)
               .orderByAsc(FlowerCalendar::getRegion);
        return flowerCalendarMapper.selectList(wrapper);
    }

    @Override
    @Cacheable(value = "flowerCalendarCache", key = "'region:' + #region")
    public List<FlowerCalendar> getFlowerCalendarsByRegion(String region) {
        LambdaQueryWrapper<FlowerCalendar> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlowerCalendar::getRegion, region)
               .orderByAsc(FlowerCalendar::getStartMonth);
        return flowerCalendarMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public FlowerCalendar createFlowerCalendar(FlowerCalendar flowerCalendar) {
        flowerCalendarMapper.insert(flowerCalendar);
        return flowerCalendar;
    }

    @Override
    @Transactional
    public FlowerCalendar updateFlowerCalendar(Long id, FlowerCalendar flowerCalendar) {
        FlowerCalendar existing = flowerCalendarMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("花期记录不存在");
        }
        flowerCalendar.setId(id);
        flowerCalendarMapper.updateById(flowerCalendar);
        return flowerCalendar;
    }

    @Override
    @Transactional
    public void deleteFlowerCalendar(Long id) {
        FlowerCalendar existing = flowerCalendarMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("花期记录不存在");
        }
        flowerCalendarMapper.deleteById(id);
    }

    @Override
    public void checkUpcomingFlowering() {
        LocalDate now = LocalDate.now();
        int currentMonth = now.getMonthValue();
        int nextMonth = currentMonth == 12 ? 1 : currentMonth + 1;
        
        List<FlowerCalendar> upcomingFlowers = getFlowerCalendarsByMonth(nextMonth);
        
        if (!upcomingFlowers.isEmpty()) {
            log.info("发现即将进入花期的花种数量: {}", upcomingFlowers.size());
            for (FlowerCalendar flower : upcomingFlowers) {
                log.info("地区: {}, 花种: {}, 花期: {}月-{}月, 花蜜质量: {}, 转场建议: {}",
                        flower.getRegion(),
                        flower.getFlowerName(),
                        flower.getStartMonth(),
                        flower.getEndMonth(),
                        flower.getNectarQuality() != null ? flower.getNectarQuality().getDescription() : "未知",
                        flower.getTips());
            }
        }
        
        log.info("花期提醒检查完成");
    }
}
