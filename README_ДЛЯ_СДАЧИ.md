# Генератор лабиринтов — ПР 4 и 5
Открыть maze-generator/pom.xml в IntelliJ IDEA как Maven-проект, выбрать JDK 17+.
Запуск App без аргументов. В пункте 4: 1 — DFS, 2 — BFS. Генерация всегда DFS. Пункт 4 выводит последовательные кадры (точки — посещённые клетки, @ — текущая позиция, * — решение). Для демонстрации выбрать 3×3 или 5×5; свыше 400 клеток только итог. Задержка 80 мс.
Готовый JAR: `java -jar dist/maze-generator.jar` из корня архива.
В каталоге maze-generator: `mvn clean test`, `mvn clean package`.
Docker: `docker build --target build -t maze-tests .`, `docker run --rm maze-tests mvn -B test`, `docker build -t maze-generator .`, `docker run --rm -it maze-generator`.
Результаты Maven и Docker внесены в ПР5 на основании подтверждения автора проекта. Повторная независимая проверка не проводилась.
