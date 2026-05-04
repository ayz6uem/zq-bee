package com.zqbee.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqbee.entity.Apiary;
import com.zqbee.service.dto.ApiaryDTO;

import java.util.List;

public interface ApiaryService {

    Apiary createApiary(ApiaryDTO dto);

    Apiary getApiaryById(Long id);

    Page<Apiary> listApiaries(int page, int size, Long beekeeperId);

    Apiary updateApiary(Long id, ApiaryDTO dto);

    void deleteApiary(Long id);

    List<Apiary> getApiariesWithLocation();
}
