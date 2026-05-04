package com.zqbee.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TestType {

    MOISTURE("MOISTURE", "含水量检测"),
    HMF("HMF", "羟甲基糠醛检测"),
    DIASTASE_NUMBER("DIASTASE_NUMBER", "淀粉酶值检测"),
    POLLEN_ANALYSIS("POLLEN_ANALYSIS", "花粉分析"),
    ANTIBIOTIC_RESIDUE("ANTIBIOTIC_RESIDUE", "抗生素残留检测"),
    HEAVY_METAL("HEAVY_METAL", "重金属检测");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    public static TestType fromCode(String code) {
        for (TestType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    public String getStandardValue() {
        return switch (this) {
            case MOISTURE -> "≤20%";
            case HMF -> "≤40mg/kg";
            case DIASTASE_NUMBER -> "≥8";
            case POLLEN_ANALYSIS -> "符合花种特征";
            case ANTIBIOTIC_RESIDUE -> "未检出";
            case HEAVY_METAL -> "符合国家标准";
        };
    }
}
