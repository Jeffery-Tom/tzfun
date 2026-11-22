package com.tzfun.car.controller;

import com.tzfun.common.Result;
import com.tzfun.car.dto.AvailableDTO;
import com.tzfun.car.dto.CarTypeDTO;
import com.tzfun.car.entity.CarType;
import com.tzfun.car.service.CarTypeService;
import com.tzfun.car.vo.AvailableVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 车型接口。
 */
@RestController
@RequestMapping("/carType")
public class CarTypeController {

    @Resource
    private CarTypeService carTypeService;

    @GetMapping("/list")
    public Result<List<CarType>> list() {
        return Result.success(carTypeService.list());
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody CarTypeDTO dto) {
        carTypeService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody CarTypeDTO dto) {
        carTypeService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carTypeService.delete(id);
        return Result.success();
    }

    @GetMapping("/availableCount")
    public Result<Integer> availableCount(@RequestParam Long storeId, @RequestParam Long carTypeId) {
        return Result.success(carTypeService.availableCount(storeId, carTypeId));
    }

    @PostMapping("/available")
    public Result<List<AvailableVO>> available(@Valid @RequestBody AvailableDTO dto) {
        return Result.success(carTypeService.available(dto));
    }
}
