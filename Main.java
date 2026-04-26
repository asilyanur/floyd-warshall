import java.io.*;
import java.util.*;

public class Main {

    // Настройки (меняй здесь под свои нужды)
    private static final int MIN_N = 10;     // 10×10 = 100 элементов
    private static final int MAX_N = 100;    // 100×100 = 10000 элементов
    private static final int STEP = 1;       // каждый раз +1
    private static final int INF = 1_000_000_000; // условная бесконечность

    // Хранилище результатов
    private static List<String> results = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        System.out.println("Алгоритм Флойда-Уоршелла");
        System.out.println("=========================");

        // Проходим по всем размерам графов
        for (int n = MIN_N; n <= MAX_N; n += STEP) {
            System.out.println("Обработка графа размером " + n + "x" + n);

            // 1. Генерируем случайный граф
            int[][] graph = generateGraph(n);

            // 2. Запускаем алгоритм и замеряем
            runFloydWarshall(graph, n);
        }

        // 3. Сохраняем результаты в файл
        saveResults();

        // 4. Выводим результаты в консоль
        System.out.println("\n=== РЕЗУЛЬТАТЫ (размер | итерации | время, мс) ===");
        for (String line : results) {
            System.out.println(line);
        }
        System.out.println("\nРезультаты сохранены в results.txt");
    }

    // ------------------------------------------------------------
    // 1. ГЕНЕРАЦИЯ СЛУЧАЙНОГО ГРАФА
    // ------------------------------------------------------------
    private static int[][] generateGraph(int n) {
        Random rand = new Random();
        int[][] graph = new int[n][n];

        // Заполняем матрицу
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    graph[i][j] = 0;  // расстояние до себя = 0
                } else {
                    // 70% вероятность, что ребро есть
                    if (rand.nextDouble() < 0.7) {
                        graph[i][j] = rand.nextInt(100) + 1; // вес от 1 до 100
                    } else {
                        graph[i][j] = INF; // ребра нет
                    }
                }
            }
        }
        return graph;
    }

    // ------------------------------------------------------------
    // 2. АЛГОРИТМ ФЛОЙДА-УОРШЕЛЛА С ЗАМЕРАМИ
    // ------------------------------------------------------------
    private static void runFloydWarshall(int[][] graph, int n) {
        // Копируем матрицу, чтобы не испортить оригинал
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++) {
            dist[i] = graph[i].clone();
        }
        long iterations = 0;
        // ЗАМЕР ВРЕМЕНИ (начало)
        long startTime = System.nanoTime();
        // АЛГОРИТМ: три вложенных цикла
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    iterations++; // считаем итерации

                    // Если можно улучшить путь через вершину k
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }

        // ЗАМЕР ВРЕМЕНИ (конец)
        long endTime = System.nanoTime();
        double timeMs = (endTime - startTime) / 1_000_000.0;
        // Проверка на отрицательный цикл (для информации)
        boolean hasNegativeCycle = false;
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                hasNegativeCycle = true;
                break;
            }
        }

        // Сохраняем результат
        String result = n + " " + iterations + " " + String.format("%.3f", timeMs);
        results.add(result);

        // Выводим в консоль
        System.out.println("  Итераций: " + iterations);
        System.out.println("  Время: " + String.format("%.3f", timeMs) + " мс");
        System.out.println("  Отрицательный цикл: " + (hasNegativeCycle ? "есть" : "нет"));
        System.out.println();
    }

    // ------------------------------------------------------------
    // 3. СОХРАНЕНИЕ РЕЗУЛЬТАТОВ В ФАЙЛ
    // ------------------------------------------------------------
    private static void saveResults() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter("results.txt"))) {
            writer.println("# n iterations time_ms");
            for (String line : results) {
                writer.println(line);
            }
        }
    }
}