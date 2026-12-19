package ru.edu.pr11;

/** Неизменяемые показатели сотрудника за период. */
public record EmployeePerformance(double salary, double kpiPercent, int rating, int years) { }
