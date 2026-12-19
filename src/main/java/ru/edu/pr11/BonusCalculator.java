package ru.edu.pr11;

/**
 * Расчёт премии: salary × (базовый коэффициент от KPI + надбавка за рейтинг + надбавка за стаж).
 *
 * <p>Исправленные дефекты исходной версии:
 * <ol>
 *   <li>salary &lt; 0 молча возвращал 0 – теперь IllegalArgumentException (R2);</li>
 *   <li>kpiPercent() &gt; 80 терял значение 80.00 – теперь &gt;= 80 (R3);</li>
 *   <li>рейтинг не проверялся на диапазон 1..5 – теперь проверяется (R2);</li>
 *   <li>стаж &lt; 0 не отклонялся – теперь отклоняется (R2).</li>
 * </ol>
 * Вариант 3, часть А: премия не может превышать {@link #MAX_BONUS}.
 */
public class BonusCalculator {

    /** Вариант 3, часть А: ограничение максимальной премии (было: без ограничения). */
    static final double MAX_BONUS = 30000.0;

    static final double KPI_THRESHOLD = 80.0;
    static final double BASE_RATE = 0.05;
    static final double HIGH_KPI_RATE = 0.15;
    static final double RATING_BONUS = 0.05;
    static final double SENIORITY_BONUS = 0.02;

    public double calculate(EmployeePerformance p) {
        validate(p);                                                     // R2 (дефекты 1, 3, 4)
        double rate = p.kpiPercent() >= KPI_THRESHOLD ? HIGH_KPI_RATE : BASE_RATE; // R3 (дефект 2)
        if (p.rating() == 5) rate += RATING_BONUS;
        if (p.years() > 5) rate += SENIORITY_BONUS;
        return Math.min(p.salary() * rate, MAX_BONUS);                   // вариант 3, часть А
    }

    /** Отклонение некорректных значений (R2): выбрасывается исключение, а не молчаливый 0. */
    private void validate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("performance must not be null");
        }
        // Условия записаны «в положительной форме»: NaN не проходит ни одно сравнение и тоже отклоняется.
        if (!(p.salary() >= 0)) {
            throw new IllegalArgumentException("salary must be >= 0");
        }
        if (!(p.kpiPercent() >= 0 && p.kpiPercent() <= 100)) {
            throw new IllegalArgumentException("kpiPercent must be in [0, 100]");
        }
        if (p.rating() < 1 || p.rating() > 5) {
            throw new IllegalArgumentException("rating must be in [1, 5]");
        }
        if (p.years() < 0) {
            throw new IllegalArgumentException("years must be >= 0");
        }
    }
}
