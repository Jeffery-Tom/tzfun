package com.tzfun.car.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 车辆新增/修改入参（id 空=新增，有值=修改）。
 */
@Data
public class CarDTO {

    private Long id;

    @NotNull(message = "门店不能为空")
    private Long storeId;

    @NotNull(message = "车型不能为空")
    private Long carTypeId;

    @NotNull(message = "车牌号不能为空")
    private String plateNo;

    /** 在库/出租中/维护，空默认在库。 */
    private String status;
}
