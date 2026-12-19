package ru.edu.pr11;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Чтение CSV (salary;kpi;rating;years[;expected]) и расчёт премии для каждой строки.
 * Одинаково используется в data-driven и интерактивном режимах.
 */
public class CsvRunner {

    /** Итог прогона файла. */
    public record Result(int calculated, int rejected, int malformed, int mismatches) { }

    private final BonusCalculator calculator;
    private final PrintStream out;

    public CsvRunner(BonusCalculator calculator, PrintStream out) {
        this.calculator = calculator;
        this.out = out;
    }

    public Result run(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        int calculated = 0, rejected = 0, malformed = 0, mismatches = 0;
        boolean headerSkipped = false;

        for (int i = 0; i < lines.size(); i++) {
            int lineNo = i + 1;
            String line = stripComment(lines.get(i)).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (!headerSkipped && line.toLowerCase().startsWith("salary;")) {
                headerSkipped = true;
                continue;
            }
            String[] f = line.split(";", -1);
            if (f.length != 4 && f.length != 5) {
                out.printf("line %d: MALFORMED (expected 4 or 5 fields, got %d)%n", lineNo, f.length);
                malformed++;
                continue;
            }
            EmployeePerformance p;
            try {
                p = new EmployeePerformance(
                        Double.parseDouble(f[0].trim().replace(',', '.')),
                        Double.parseDouble(f[1].trim().replace(',', '.')),
                        Integer.parseInt(f[2].trim()),
                        Integer.parseInt(f[3].trim()));
            } catch (NumberFormatException e) {
                out.printf("line %d: MALFORMED (not a number: %s)%n", lineNo, e.getMessage());
                malformed++;
                continue;
            }
            String expected = f.length == 5 ? f[4].trim() : "";
            boolean ok;
            double bonus = 0;
            String message = "";
            try {
                bonus = calculator.calculate(p);
                ok = true;
                calculated++;
                out.printf("line %d: OK    %s -> %.2f%n", lineNo, describe(p), bonus);
            } catch (IllegalArgumentException e) {
                ok = false;
                message = e.getMessage();
                rejected++;
                out.printf("line %d: FAIL  %s -> %s%n", lineNo, describe(p), message);
            }
            if (!expected.isEmpty() && !matches(expected, ok, bonus)) {
                mismatches++;
                out.printf("        ^ MISMATCH: expected '%s'%n", expected);
            }
        }
        out.printf("Calculated: %d, rejected: %d, malformed: %d, mismatches: %d%n",
                calculated, rejected, malformed, mismatches);
        return new Result(calculated, rejected, malformed, mismatches);
    }

    private static String describe(EmployeePerformance p) {
        return String.format("salary=%s kpi=%s rating=%d years=%d", fmt(p.salary()), fmt(p.kpiPercent()), p.rating(), p.years());
    }

    private static String fmt(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    private static boolean matches(String expected, boolean ok, double bonus) {
        if (expected.toUpperCase().startsWith("FAIL")) {
            return !ok;
        }
        try {
            return ok && Math.abs(Double.parseDouble(expected) - bonus) < 0.01;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String stripComment(String s) {
        int h = s.indexOf('#');
        return h < 0 ? s : s.substring(0, h);
    }
}
