package com.zqbee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.common.exception.BusinessException;
import com.zqbee.common.util.JsonUtil;
import com.zqbee.dao.mapper.ApiaryMapper;
import com.zqbee.entity.Apiary;
import com.zqbee.entity.enums.ApiaryStatus;
import com.zqbee.service.ApiaryService;
import com.zqbee.service.dto.ApiaryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiaryServiceImpl implements ApiaryService {

    private final ApiaryMapper apiaryMapper;

    @Override
    @Transactional
    public Apiary createApiary(ApiaryDTO dto) {
        Apiary apiary = new Apiary();
        BeanUtils.copyProperties(dto, apiary);
        
        if (dto.getLocation() != null) {
            apiary.setLocation(JsonUtil.toJsonString(dto.getLocation()));
        }
        if (dto.getSurroundingFlora() != null) {
            apiary.setSurroundingFlora(JsonUtil.toJsonString(dto.getSurroundingFlora()));
        }
        if (dto.getImages() != null) {
            apiary.setImages(JsonUtil.toJsonString(dto.getImages()));
        }
        
        if (apiary.getStatus() == null) {
            apiary.setStatus(ApiaryStatus.ACTIVE);
        }
        if (apiary.getHiveCount() == null) {
            apiary.setHiveCount(0);
        }
        
        apiaryMapper.insert(apiary);
        return apiary;
    }

    @Override
    public Apiary getApiaryById(Long id) {
        Apiary apiary = apiaryMapper.selectById(id);
        if (apiary == null) {
            throw new BusinessException("蜂场不存在");
        }
        return apiary;
    }

    @Override
    public Page<Apiary> listApiaries(int page, int size, Long beekeeperId) {
        Page<Apiary> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Apiary> wrapper = new LambdaQueryWrapper<>();
        
        if (beekeeperId != null) {
            wrapper.eq(Apiary::getBeekeeperId, beekeeperId);
        }
        wrapper.orderByDesc(Apiary::getCreatedAt);
        
        return apiaryMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public Apiary updateApiary(Long id, ApiaryDTO dto) {
        Apiary apiary = getApiaryById(id);
        BeanUtils.copyProperties(dto, apiary, "id", "beekeeperId", "createdAt");
        
        if (dto.getLocation() != null) {
            apiary.setLocation(JsonUtil.toJsonString(dto.getLocation()));
        }
        if (dto.getSurroundingFlora() != null) {
            apiary.setSurroundingFlora(JsonUtil.toJsonString(dto.getSurroundingFlora()));
        }
        if (dto.getImages() != null) {
            apiary.setImages(JsonUtil.toJsonString(dto.getImages()));
        }
        
        apiaryMapper.updateById(apiary);
        return apiary;
    }

    @Override
    @Transactional
    public void deleteApiary(Long id) {
        Apiary apiary = getApiaryById(id);
        apiaryMapper.deleteById(id);
    }

    @Override
    public List<Apiary> getApiariesWithLocation() {
        LambdaQueryWrapper<Apiary> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(Apiary::getLocation)
               .eq(Apiary::getStatus, ApiaryStatus.ACTIVE);
        return apiaryMapper.selectList(wrapper);
    }
}
