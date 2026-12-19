# Практическая работа № 14. Автоматические тесты, Maven и проверка граничных условий

Студент: Завгородний Алексей, группа ЭФБО-14-25. Вариант 3.

Сервис расчёта премии `BonusCalculator` с исправленными дефектами и набором JUnit 5 тестов.

- Часть А (вариант 3): премия не более 30000 (`BonusCalculator.MAX_BONUS`).
- Часть Б (вариант 3): параметризованный тест `addRatingBonusTest(int rating)`.

## Структура

```
pom.xml
src/main/java/ru/edu/pr11/   EmployeePerformance, BonusCalculator, CsvRunner, Main, SelfCheck
src/test/java/ru/edu/pr11/   BonusCalculatorTest (24 тестовых метода, 35 запусков)
data/sample.csv              расширенный набор salary;kpi;rating;years;expected
diagrams/                    activity.dot/.png, class.dot/.png
DECISIONS.md, REPORT.docx
```

## Запуск

```
mvn test                                  # JUnit 5 через Surefire (нужен JDK 17+ и Maven)
./run_selfcheck.sh                        # SelfCheck без Maven (27 проверок)
java -cp out ru.edu.pr11.Main data        # data-driven режим (data/sample.csv)
java -cp out ru.edu.pr11.Main             # интерактивный режим (путь вводится с клавиатуры)
```

Отчёты Surefire появляются в `target/surefire-reports`.

Отчёт: [REPORT.docx](REPORT.docx).
