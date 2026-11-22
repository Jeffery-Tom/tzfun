package com.tzfun.car.service;

import com.tzfun.common.CustomException;
import com.tzfun.common.UserContext;
import com.tzfun.car.dto.CarDTO;
import com.tzfun.car.entity.Car;
import com.tzfun.car.mapper.CarMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车辆查询 + 管理 CRUD（均 admin）。
 */
@Service
public class CarService {

    @Resource
    private CarMapper carMapper;

    public List<Car> list(Long storeId, Long carTypeId) {
        UserContext.requireAdmin();
        return carMapper.selectList(storeId, carTypeId);
    }

    public void create(CarDTO dto) {
        UserContext.requireAdmin();
        Car car = new Car();
        car.setStoreId(dto.getStoreId());
        car.setCarTypeId(dto.getCarTypeId());
        car.setPlateNo(dto.getPlateNo());
        car.setStatus(dto.getStatus() == null || dto.getStatus().isBlank() ? "在库" : dto.getStatus());
        carMapper.insert(car);
    }

    public void update(CarDTO dto) {
        UserContext.requireAdmin();
        if (dto.getId() == null) {
            throw new CustomException("400", "id 不能为空");
        }
        Car car = new Car();
        car.setId(dto.getId());
        car.setStoreId(dto.getStoreId());
        car.setCarTypeId(dto.getCarTypeId());
        car.setPlateNo(dto.getPlateNo());
        car.setStatus(dto.getStatus());
        if (carMapper.updateById(car) != 1) {
            throw new CustomException("404", "车辆不存在");
        }
    }

    public void delete(Long id) {
        UserContext.requireAdmin();
        if (carMapper.deleteById(id) != 1) {
            throw new CustomException("404", "车辆不存在");
        }
    }
}
