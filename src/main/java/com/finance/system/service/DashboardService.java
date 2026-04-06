package com.finance.system.service;

import com.finance.system.dto.DashboardSummaryDto;
import com.finance.system.model.RecordType;
import com.finance.system.repository.FinancialRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private FinancialRecordRepository repository;

    @Autowired
    private FinancialRecordService recordService;

    public DashboardSummaryDto getDashboardSummary() {
        BigDecimal totalIncome = repository.sumAmountByType(RecordType.INCOME);
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;

        BigDecimal totalExpenses = repository.sumAmountByType(RecordType.EXPENSE);
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;

        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> incomeByCategory = convertToMap(repository.sumAmountByCategoryAndType(RecordType.INCOME));
        Map<String, BigDecimal> expensesByCategory = convertToMap(repository.sumAmountByCategoryAndType(RecordType.EXPENSE));

        return DashboardSummaryDto.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .incomeByCategory(incomeByCategory)
                .expensesByCategory(expensesByCategory)
                .recentTransactions(repository.findTop10ByOrderByDateDesc()
                        .stream().map(recordService::mapToDto).collect(Collectors.toList()))
                .build();
    }

    private Map<String, BigDecimal> convertToMap(List<Object[]> results) {
        Map<String, BigDecimal> map = new HashMap<>();
        for (Object[] result : results) {
            String category = (String) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            map.put(category, amount);
        }
        return map;
    }
}
