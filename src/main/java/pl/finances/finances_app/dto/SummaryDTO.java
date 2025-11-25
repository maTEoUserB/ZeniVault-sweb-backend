package pl.finances.finances_app.dto;

import pl.finances.finances_app.dto.projection.TransactionProjection;

import java.util.List;

public record SummaryDTO(List<DailyExpensesDTO> lastWeekExpenses, Double averageThisWeek, Double averageLastWeek, Double meanOfWeeklyTransactions, Double meanOfWeeklyIncomes,
                         Double weeklyChange, Integer numberOfWeeklyExpenses, Integer numberOfWeeklyIncomes, Double totalIncome, Double totalExpense, TransactionProjection biggestExpense) {
}
