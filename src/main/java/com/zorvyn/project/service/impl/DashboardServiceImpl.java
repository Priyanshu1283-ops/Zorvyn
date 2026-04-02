package com.zorvyn.project.service.impl;

import com.zorvyn.project.dto.response.DashboardResponse;
import com.zorvyn.project.dto.response.TransactionResponse;
import com.zorvyn.project.enums.TransactionType;
import com.zorvyn.project.exception.BadRequestException;
import com.zorvyn.project.mapper.TransactionMapper;
import com.zorvyn.project.repository.TransactionRepository;
import com.zorvyn.project.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public DashboardResponse getSummary(LocalDate dateFrom, LocalDate dateTo) {
        LocalDate from = dateFrom != null ? dateFrom : LocalDate.now().minusMonths(12);
        LocalDate to = dateTo != null ? dateTo : LocalDate.now();
        
        if (from.isAfter(to)) {
            throw new BadRequestException("dateFrom must be before or equal to dateTo");
        }

        BigDecimal totalIncome = transactionRepository.sumByTypeAndDateRange(TransactionType.INCOME, from, to);
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpenses = transactionRepository.sumByTypeAndDateRange(TransactionType.EXPENSE, from, to);
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> categoryTotals = transactionRepository.sumByCategoryAndDateRange(from, to)
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO
                ));

        List<TransactionResponse> recent = transactionRepository.findTop5ByDateRangeOrderByCreatedAtDesc(from, to)
                .stream().map(transactionMapper::toResponse).toList();

        List<DashboardResponse.MonthlyTrend> trends = buildMonthlyTrends(
                transactionRepository.monthlyTrends(from, to));

        return new DashboardResponse(totalIncome, totalExpenses, netBalance, categoryTotals, recent, trends);
    }

    private List<DashboardResponse.MonthlyTrend> buildMonthlyTrends(List<Object[]> rows) {
        Map<String, BigDecimal[]> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String month = (String) row[0];
            TransactionType type = TransactionType.valueOf((String) row[1]);
            Object amountObj = row[2];
            BigDecimal amount = convertToBigDecimal(amountObj);
            map.computeIfAbsent(month, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (type == TransactionType.INCOME) map.get(month)[0] = map.get(month)[0].add(amount);
            else map.get(month)[1] = map.get(month)[1].add(amount);
        }
        return map.entrySet().stream()
                .map(e -> new DashboardResponse.MonthlyTrend(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .toList();
    }

    private BigDecimal convertToBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return new BigDecimal(String.valueOf(value));
        return BigDecimal.ZERO;
    }
}
