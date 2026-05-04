package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AlertType {

    VARROA_MITE("VARROA_MITE", "瓦螨"),
    WAX_MOTH("WAX_MOTH", "巢虫"),
    CHALKBROOD("CHALKBROOD", "白垩病"),
    AMERICAN_FOULBROOD("AMERICAN_FOULBROOD", "美洲幼虫腐臭病"),
    QUEENLESS("QUEENLESS", "失王"),
    STARVING("STARVING", "饥饿"),
    INSPECTION_OVERDUE("INSPECTION_OVERDUE", "巡检逾期"),
    QUEEN_AGING("QUEEN_AGING", "蜂王老化");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static AlertType fromCode(String code) {
        for (AlertType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    public String getSuggestedAction() {
        return switch (this) {
            case VARROA_MITE -> "使用甲酸或草酸等杀螨剂，或采用生物防治方法";
            case WAX_MOTH -> "清理蜂箱，更换巢脾，加强通风";
            case CHALKBROOD -> "移除病脾，加强通风，补充饲料";
            case AMERICAN_FOULBROOD -> "焚烧病脾，消毒蜂箱，严重时需销毁";
            case QUEENLESS -> "引入新蜂王或合并到其他蜂群";
            case STARVING -> "紧急饲喂糖浆";
            case INSPECTION_OVERDUE -> "尽快安排巡检";
            case QUEEN_AGING -> "准备换王";
        };
    }
}
