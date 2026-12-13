package com.hrm.payroll.strategy;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory: chọn chiến lược tính lương theo loại hợp đồng.
 * Spring tự tiêm mọi bean SalaryCalculationStrategy nên không cần sửa Factory khi thêm loại mới.
 */
@Component
public class SalaryStrategyFactory {

    private final Map<String, SalaryCalculationStrategy> strategies;

    public SalaryStrategyFactory(List<SalaryCalculationStrategy> list) {
        this.strategies = list.stream()
                .collect(Collectors.toMap(SalaryCalculationStrategy::contractType, Function.identity()));
    }

    public SalaryCalculationStrategy get(String contractType) {
        SalaryCalculationStrategy s = strategies.get(contractType);
        if (s == null) {
            throw new IllegalArgumentException("Chưa hỗ trợ loại hợp đồng: " + contractType);
        }
        return s;
    }
}
