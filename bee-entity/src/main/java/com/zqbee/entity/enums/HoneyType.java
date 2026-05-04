package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HoneyType {

    WILDFLOWER("WILDFLOWER", "野花蜜"),
    LYCHEE("LYCHEE", "荔枝蜜"),
    ACACIA("ACACIA", "洋槐蜜"),
    BUCKWHEAT("BUCKWHEAT", "荞麦蜜"),
    RAPE("RAPE", "油菜蜜"),
    JUJUBE("JUJUBE", "枣花蜜"),
    POLYFLORA("POLYFLORA", "百花蜜"),
    OTHER("OTHER", "其他");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static HoneyType fromCode(String code) {
        for (HoneyType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
