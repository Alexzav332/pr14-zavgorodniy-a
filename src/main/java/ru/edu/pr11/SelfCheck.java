package ru.edu.pr11;

import java.util.function.Supplier;

/**
 * Самопроверка без Maven и без JUnit: javac + java ru.edu.pr11.SelfCheck.
 * 18 базовых проверок + проверки варианта 3 (часть А – лимит премии, часть Б – addRatingBonusTest).
 */
public class SelfCheck {

    private static int pass = 0;
    private static int fail = 0;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS  " + name); }
        else    { fail++; System.out.println("FAIL  " + name); }
    }

    static boolean near(double actual, double expected) {
        return Math.abs(actual - expected) < 0.01;
    }

    static double calc(double salary, double kpi, int rating, int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    /** Аналог assertThrows: true, если вызов бросил IllegalArgumentException. */
    static boolean rejects(Supplier<Double> call) {
        try {
            call.get();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    /** Вариант 3, часть Б: надбавка за рейтинг – только при rating == 5 (+0.05 к 0.15 при salary 100000). */
    static boolean addRatingBonusTest(int rating) {
        double expected = 15000 + (rating == 5 ? 5000 : 0);
        return near(calc(100000, 80, rating, 2), expected);
    }

    public static void main(String[] args) {
        base();
        partA();
        partB();
        System.out.println("-----------------------------------");
        System.out.printf("Итого: PASS = %d, FAIL = %d, всего = %d%n", pass, fail, pass + fail);
        if (fail > 0) System.exit(1);
    }

    static void base() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);
        check("01 EmployeePerformance: record создан, accessor-методы работают",
                p.salary() == 100000 && p.kpiPercent() == 80 && p.rating() == 4 && p.years() == 2);
        check("02 calculate: типовой случай 100000/80/4/2 -> 15000", near(calc(100000, 80, 4, 2), 15000));
        check("03 calculate: kpi=79.99 -> базовый коэффициент, 5000", near(calc(100000, 79.99, 4, 2), 5000));
        check("04 calculate: kpi=80.00 -> повышенный коэффициент, 15000 (R3)", near(calc(100000, 80.00, 4, 2), 15000));
        check("05 calculate: rating=5 -> надбавка 0.05, 20000", near(calc(100000, 80, 5, 2), 20000));
        check("06 calculate: years=6 -> надбавка 0.02, 17000", near(calc(100000, 80, 4, 6), 17000));
        check("07 calculate: полный набор kpi=80, rating=5, years=6 -> 22000", near(calc(100000, 80, 5, 6), 22000));
        check("08 calculate: salary=-1 -> IllegalArgumentException (R2)", rejects(() -> calc(-1, 80, 4, 2)));
        check("09 calculate: kpi=-1 -> IllegalArgumentException (R2)", rejects(() -> calc(100000, -1, 4, 2)));
        check("10 calculate: rating=0 -> IllegalArgumentException", rejects(() -> calc(100000, 80, 0, 2)));
        check("11 calculate: rating=6 -> IllegalArgumentException", rejects(() -> calc(100000, 80, 6, 2)));
        check("12 calculate: years=-1 -> IllegalArgumentException (R2)", rejects(() -> calc(100000, 80, 4, -1)));
        check("13 calculate: salary=0 -> успех, премия 0.0", calc(0, 80, 4, 2) == 0.0);
        // 14 (R4): результат не зависит от порядка и предыдущих вызовов – у каждого расчёта свои объекты
        double first = calc(100000, 80, 4, 2);
        calc(100000, 79.99, 5, 6);
        double again = calc(100000, 80, 4, 2);
        check("14 независимость расчётов (R4): повторный вызов даёт тот же результат", first == again);
        // 15 (R5): каждый дефект проверяется отдельно, остальные поля корректны
        check("15 один дефект = одна проверка (R5): каждое некорректное поле отклоняется отдельно",
                rejects(() -> calc(-0.01, 80, 4, 2)) && rejects(() -> calc(100000, 100.01, 4, 2))
                        && rejects(() -> calc(100000, 80, 7, 2)) && rejects(() -> calc(100000, 80, 4, -5)));
        // 16: аналог параметризованного теста границы KPI
        double[][] table = {{79.99, 5000}, {80.00, 15000}, {0, 5000}, {100, 15000}};
        boolean allOk = true;
        for (double[] row : table) allOk &= near(calc(100000, row[0], 4, 2), row[1]);
        check("16 таблица границ KPI (79.99, 80.00, 0, 100)", allOk);
        check("17 аналог assertThrows: некорректные значения дают исключение, корректные – нет",
                rejects(() -> calc(100000, -1, 4, 2)) && !rejects(() -> calc(100000, 0, 4, 2)));
        // 18 (R1): коэффициенты складываются: 0.15 + 0.05 + 0.02 = 0.22
        check("18 композиция коэффициентов (R1): 0.15 + 0.05 + 0.02 = 0.22", near(calc(100000, 90, 5, 10), 22000));
    }

    // Часть А (вариант 3): премия не более 30000
    static void partA() {
        check("A1 лимит: 200000 × 0.15 = 30000 – ровно лимит, не ограничивается", near(calc(200000, 80, 4, 2), 30000));
        check("A2 лимит: 300000/80/5/6 -> 66000 ограничено до 30000", near(calc(300000, 80, 5, 6), 30000));
        check("A3 лимит: ниже порога результат без изменений (150000 × 0.15 = 22500)", near(calc(150000, 80, 4, 2), 22500));
        check("A4 лимит: salary=1000000, kpi=100, rating=5 -> 30000", near(calc(1_000_000, 100, 5, 10), 30000));
        check("A5 лимит не скрывает ошибки: salary=-1 по-прежнему отклоняется", rejects(() -> calc(-1, 80, 4, 2)));
    }

    // Часть Б (вариант 3): addRatingBonusTest(int rating)
    static void partB() {
        check("B1 addRatingBonusTest(5): надбавка за рейтинг 5 начисляется (+5000)", addRatingBonusTest(5));
        check("B2 addRatingBonusTest(4): при рейтинге 4 надбавки нет", addRatingBonusTest(4));
        boolean all = true;
        for (int r = 1; r <= 5; r++) all &= addRatingBonusTest(r);
        check("B3 addRatingBonusTest для всех допустимых рейтингов 1..5", all);
        check("B4 addRatingBonusTest(6): недопустимый рейтинг отклоняется, а не получает надбавку",
                rejects(() -> calc(100000, 80, 6, 2)));
    }
}
