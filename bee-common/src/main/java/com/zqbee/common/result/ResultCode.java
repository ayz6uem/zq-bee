package com.zqbee.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(400, "参数检验失败"),
    UNAUTHORIZED(401, "暂未登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限"),
    NOT_FOUND(404, "资源不存在"),
    
    BEEHIVE_NOT_FOUND(1001, "蜂箱不存在"),
    APIARY_NOT_FOUND(1002, "蜂场不存在"),
    HARVEST_NOT_FOUND(1003, "采蜜记录不存在"),
    PRODUCT_NOT_FOUND(1004, "产品不存在"),
    
    INSPECTION_OVERDUE(2001, "蜂箱已超过14天未巡检"),
    QUEEN_TOO_OLD(2002, "蜂王年龄超过2年，请及时换王"),
    MOISTURE_TOO_HIGH(2003, "含水量超过20%，不可装瓶销售"),
    QUALITY_TEST_FAILED(2004, "质检不合格，不可生成产品"),
    BATCH_DUPLICATE(2005, "批次号已存在");

    private final Integer code;
    private final String message;
}
