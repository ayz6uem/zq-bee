package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ApiaryStatus {

    ACTIVE("ACTIVE", "运营中"),
    INACTIVE("INACTIVE", "停用"),
    RELOCATED("RELOCATED", "已迁移");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static ApiaryStatus fromCode(String code) {
        for (ApiaryStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
