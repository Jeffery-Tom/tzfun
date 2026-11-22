package com.tzfun.coupon.mapper;

import com.tzfun.coupon.entity.CouponTemplate;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 优惠券模板 Mapper。
 */
public interface CouponTemplateMapper {

    @Select("SELECT * FROM coupon_template WHERE id = #{id}")
    CouponTemplate selectById(Long id);

    /** 可领列表：上架且在领取时间窗内。 */
    @Select("SELECT * FROM coupon_template WHERE status = 1 " +
            "AND claim_start <= NOW() AND claim_end >= NOW() ORDER BY id DESC")
    List<CouponTemplate> listAvailable();

    /** 全部模板（管理端）。 */
    @Select("SELECT * FROM coupon_template ORDER BY id DESC")
    List<CouponTemplate> selectAll();

    /** 已领取数 +1，条件更新防超发；行数=0 表示已领完。 */
    @Update("UPDATE coupon_template SET claimed_count = claimed_count + 1 " +
            "WHERE id = #{id} AND claimed_count < total_count")
    int incrementClaimed(@Param("id") Long id);

    /** 下架（条件更新防并发重复下架）；行数=0 表示已下架或不存在。 */
    @Update("UPDATE coupon_template SET status = 0 WHERE id = #{id} AND status = 1")
    int offline(@Param("id") Long id);

    /** 即将开始的秒杀券（预热用）。 */
    @Select("SELECT * FROM coupon_template WHERE seckill = 1 AND status = 1 " +
            "AND claim_start > NOW() AND claim_start <= DATE_ADD(NOW(), INTERVAL 5 MINUTE)")
    List<CouponTemplate> listSeckillStartingSoon();

    /** 已结束的秒杀券（对账用）。 */
    @Select("SELECT * FROM coupon_template WHERE seckill = 1 " +
            "AND claim_end < DATE_SUB(NOW(), INTERVAL 5 MINUTE)")
    List<CouponTemplate> listSeckillEnded();

    @Insert("INSERT INTO coupon_template(name, type, value, min_spend, max_discount, scope_city, scope_store, scope_type, " +
            "total_count, per_user_limit, claim_start, claim_end, use_start, use_end, seckill, status, create_time) " +
            "VALUES(#{name}, #{type}, #{value}, #{minSpend}, #{maxDiscount}, #{scopeCity}, #{scopeStore}, #{scopeType}, " +
            "#{totalCount}, #{perUserLimit}, #{claimStart}, #{claimEnd}, #{useStart}, #{useEnd}, #{seckill}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CouponTemplate t);

    @Update("UPDATE coupon_template SET name=#{name}, type=#{type}, value=#{value}, min_spend=#{minSpend}, " +
            "max_discount=#{maxDiscount}, scope_city=#{scopeCity}, scope_store=#{scopeStore}, scope_type=#{scopeType}, " +
            "total_count=#{totalCount}, per_user_limit=#{perUserLimit}, claim_start=#{claimStart}, claim_end=#{claimEnd}, " +
            "use_start=#{useStart}, use_end=#{useEnd}, seckill=#{seckill}, status=#{status} WHERE id=#{id}")
    int updateById(CouponTemplate t);

    @Delete("DELETE FROM coupon_template WHERE id=#{id}")
    int deleteById(Long id);
}
