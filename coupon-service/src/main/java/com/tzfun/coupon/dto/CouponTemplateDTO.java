package com.tzfun.coupon.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板新增/修改入参（id 空=新增，有值=修改）。
 */
@Data
public class CouponTemplateDTO {

    private Long id;
    private String name;
    /** FULL_REDUCTION / DISCOUNT / DIRECT。 */
    private String type;
    /** 满减/立减金额，或折扣率（0.8=8折）。 */
    private BigDecimal value;
    private BigDecimal minSpend;
    private BigDecimal maxDiscount;
    private String scopeCity;
    private Long scopeStore;
    private Long scopeType;
    private Integer totalCount;
    private Integer perUserLimit;
    private LocalDateTime claimStart;
    private LocalDateTime claimEnd;
    private LocalDateTime useStart;
    private LocalDateTime useEnd;
    /** 0普通 1秒杀。 */
    private Integer seckill;
    /** 1上架 0下架。 */
    private Integer status;
}
