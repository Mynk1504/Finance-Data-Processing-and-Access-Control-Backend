package com.finance.system.service;

import com.finance.system.dto.DashboardSummaryDto;
import com.finance.system.model.RecordType;
import com.finance.system.repository.FinancialRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private FinancialRecordRepository repository;

    @Mock
    private FinancialRecordService recordService;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getDashboardSummary_Success() {
        when(repository.sumAmountByType(RecordType.INCOME)).thenReturn(new BigDecimal("10000.00"));
        when(repository.sumAmountByType(RecordType.EXPENSE)).thenReturn(new BigDecimal("2000.00"));

        List<Object[]> incomeCategories = new ArrayList<>();
        incomeCategories.add(new Object[]{"Salary", new BigDecimal("10000.00")});
        when(repository.sumAmountByCategoryAndType(RecordType.INCOME)).thenReturn(incomeCategories);

        when(repository.sumAmountByCategoryAndType(RecordType.EXPENSE)).thenReturn(new ArrayList<>());
        when(repository.findTop10ByOrderByDateDesc()).thenReturn(new ArrayList<>());

        DashboardSummaryDto summary = dashboardService.getDashboardSummary();

        assertEquals(new BigDecimal("10000.00"), summary.getTotalIncome());
        assertEquals(new BigDecimal("2000.00"), summary.getTotalExpenses());
        assertEquals(new BigDecimal("8000.00"), summary.getNetBalance());
        assertEquals(new BigDecimal("10000.00"), summary.getIncomeByCategory().get("Salary"));
    }
}
