package ru.edu.pr11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Точка входа приложения.
 *   java ru.edu.pr11.Main data   – data-driven режим (data/sample.csv)
 *   java ru.edu.pr11.Main        – интерактивный режим (путь вводится с клавиатуры)
 */
public class Main {
    public static void main(String[] args) throws IOException {
        CsvRunner runner = new CsvRunner(new BonusCalculator(), System.out);
        if (args.length > 0 && args[0].equals("data")) {
            runner.run(Path.of("data", "sample.csv"));
            return;
        }
        System.out.print("Введите путь к CSV-файлу: ");
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        if (line.isEmpty()) {
            System.out.println("Путь не указан.");
            return;
        }
        Path path = Path.of(line);
        if (!Files.isReadable(path)) {
            System.out.println("Файл не найден или недоступен: " + path);
            return;
        }
        runner.run(path);
    }
}
