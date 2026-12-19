package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тесты как исполняемая спецификация правил R1–R5 (+ вариант 3).
 * R4: каждый тест сам создаёт BonusCalculator и EmployeePerformance, общего состояния нет.
 * R5: каждый дефект воспроизводится отдельным тестом.
 */
class BonusCalculatorTest {

    private static final double EPS = 0.01;

    private static double calc(double salary, double kpi, int rating, int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    // ---------------- R1: композиция коэффициентов ----------------

    @Test
    void baseCalculationTest() {
        // Arrange
        EmployeePerformance employee = new EmployeePerformance(100000, 80, 4, 2);
        BonusCalculator calculator = new BonusCalculator();
        // Act
        double actual = calculator.calculate(employee);
        // Assert: 100000 × 0.15
        assertEquals(15000, actual, EPS);
    }

    @Test
    void rateCompositionTest() {
        // 0.15 (kpi) + 0.05 (rating 5) + 0.02 (years 6) = 0.22
        assertEquals(22000, calc(100000, 80, 5, 6), EPS);
    }

    @Test
    void ratingInfluenceTest() {
        double fourStars = calc(100000, 80, 4, 2);
        double fiveStars = calc(100000, 80, 5, 2);
        assertEquals(15000, fourStars, EPS);
        assertEquals(20000, fiveStars, EPS);
        assertEquals(5000, fiveStars - fourStars, EPS);
    }

    @Test
    void seniorityInfluenceTest() {
        double fiveYears = calc(100000, 80, 4, 5);   // years > 5 не выполнено
        double sixYears = calc(100000, 80, 4, 6);
        assertEquals(15000, fiveYears, EPS);
        assertEquals(17000, sixYears, EPS);
        assertEquals(2000, sixYears - fiveYears, EPS);
    }

    // ---------------- R3: граница KPI 79.99 / 80.00 ----------------

    @ParameterizedTest
    @CsvSource({
            "100000, 79.99, 4, 2, 5000",
            "100000, 80.00, 4, 2, 15000",
            "100000, 0,     4, 2, 5000",
            "100000, 100,   4, 2, 15000"
    })
    void kpiBoundaryTest(double salary, double kpi, int rating, int years, double expected) {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance employee = new EmployeePerformance(salary, kpi, rating, years);
        assertEquals(expected, calculator.calculate(employee), EPS);
    }

    @Test
    void boundaryAtEightyPercent() {
        // дефект 2: условие > 80 теряло значение 80.00 (получалось 5000 вместо 15000)
        assertEquals(5000, calc(100000, 79.99, 4, 2), EPS);
        assertEquals(15000, calc(100000, 80.00, 4, 2), EPS);
    }

    // ---------------- R2: некорректные значения (по одному тесту на дефект – R5) ----------------

    @Test
    void negativeSalaryMustBeRejected() {              // дефект 1: молча возвращался 0
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance employee = new EmployeePerformance(-1, 80, 4, 2);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(employee));
    }

    @Test
    void negativeKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> calc(100000, -1, 4, 2));
    }

    @Test
    void kpiAboveHundredMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> calc(100000, 100.01, 4, 2));
    }

    @ParameterizedTest
    @CsvSource({"-1", "101"})
    void invalidKpiRangeTest(double kpi) {
        assertThrows(IllegalArgumentException.class, () -> calc(100000, kpi, 4, 2));
    }

    @ParameterizedTest                                   // дефект 3: рейтинг вне 1..5 не проверялся
    @CsvSource({"0", "6"})
    void invalidRatingMustBeRejected(int rating) {
        assertThrows(IllegalArgumentException.class, () -> calc(100000, 80, rating, 2));
    }

    @Test
    void negativeYearsMustBeRejected() {                 // дефект 4: стаж < 0 не проверялся
        assertThrows(IllegalArgumentException.class, () -> calc(100000, 80, 4, -1));
    }

    @Test
    void nanKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> calc(100000, Double.NaN, 4, 2));
    }

    @Test
    void nullPerformanceMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> new BonusCalculator().calculate(null));
    }

    @Test
    void thrownExceptionIsReturnedByAssertThrows() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance employee = new EmployeePerformance(100000, -1, 4, 2);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(employee));
        assertNotNull(ex);
    }

    // ---------------- R2: допустимые граничные значения (не ошибки) ----------------

    @Test
    void zeroSalaryGivesZeroBonus() {
        assertEquals(0.0, calc(0, 80, 4, 2), EPS);
    }

    @Test
    void zeroYearsIsAllowedWithoutSeniorityBonus() {
        assertEquals(15000, calc(100000, 80, 4, 0), EPS);
    }

    @Test
    void ratingBoundariesOneAndFiveAreAllowed() {
        assertEquals(15000, calc(100000, 80, 1, 2), EPS);
        assertEquals(20000, calc(100000, 80, 5, 2), EPS);
    }

    // ---------------- R4: независимость тестов ----------------

    @Test
    void testOrderIndependenceTest() {
        // свои объекты в каждом тесте; два калькулятора не влияют друг на друга
        BonusCalculator first = new BonusCalculator();
        BonusCalculator second = new BonusCalculator();
        EmployeePerformance employee = new EmployeePerformance(100000, 80, 4, 2);
        assertEquals(first.calculate(employee), second.calculate(employee), 0.0);
        assertEquals(15000, first.calculate(employee), EPS);
    }

    // ---------------- Вариант 3, часть А: лимит премии 30000 ----------------

    @Test
    void maxBonusCapTest() {
        assertEquals(30000, calc(300000, 80, 5, 6), EPS);       // 66000 -> 30000
    }

    @Test
    void bonusExactlyAtCapIsNotReduced() {
        assertEquals(30000, calc(200000, 80, 4, 2), EPS);        // ровно лимит
    }

    @Test
    void bonusBelowCapIsNotChanged() {
        assertEquals(22500, calc(150000, 80, 4, 2), EPS);
    }

    @ParameterizedTest
    @CsvSource({
            "199999, 80, 4, 2, 29999.85",
            "200000, 80, 4, 2, 30000",
            "200001, 80, 4, 2, 30000"
    })
    void capBoundaryTest(double salary, double kpi, int rating, int years, double expected) {
        assertEquals(expected, calc(salary, kpi, rating, years), EPS);
    }

    // ---------------- Вариант 3, часть Б: addRatingBonusTest(int rating) ----------------

    /** Надбавка за рейтинг: +0.05 только при rating == 5; для 1..4 результат равен базовым 15000. */
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void addRatingBonusTest(int rating) {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance employee = new EmployeePerformance(100000, 80, rating, 2);
        double expected = 15000 + (rating == 5 ? 5000 : 0);
        assertEquals(expected, calculator.calculate(employee), EPS);
    }
}
