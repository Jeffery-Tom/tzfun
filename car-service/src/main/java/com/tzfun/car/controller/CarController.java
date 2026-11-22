package com.tzfun.car.controller;

import com.tzfun.common.Result;
import com.tzfun.car.dto.CarDTO;
import com.tzfun.car.entity.Car;
import com.tzfun.car.service.CarService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 车辆接口：查询 + 管理 CRUD（均 admin）。
 */
@RestController
@RequestMapping("/car")
public class CarController {

    @Resource
    private CarService carService;

    @GetMapping("/list")
    public Result<List<Car>> list(@RequestParam(required = false) Long storeId,
                                  @RequestParam(required = false) Long carTypeId) {
        return Result.success(carService.list(storeId, carTypeId));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody CarDTO dto) {
        carService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody CarDTO dto) {
        carService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carService.delete(id);
        return Result.success();
    }
}
