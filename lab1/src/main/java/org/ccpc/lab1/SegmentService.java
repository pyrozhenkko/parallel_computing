package org.ccpc.lab1;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class SegmentService {

    private static final Logger logger = LoggerFactory.getLogger(SegmentService.class);

    private List<Segment> segments = new ArrayList<>();


    public String generateData(int count, int range) {
        segments.clear();
        segments.addAll(generateRandomSegments(count, range));
        return "Згенеровано " + count + " відрізків у діапазоні [-" + range + ", " + range + "]";
    }

    public String saveToFile(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(segments.size());
            for (Segment s : segments) {
                writer.println(s.x1 + " " + s.y1 + " " + s.x2 + " " + s.y2);
            }
        }
        return "Дані збережено у файл: " + filename;
    }

    public String loadFromFile(String filename) throws IOException {
        Path path = Paths.get(filename);
        if (!Files.exists(path)) return "Файл не знайдено!";

        try (Scanner scanner = new Scanner(path)) {
            if (!scanner.hasNextInt()) return "Файл порожній!";
            int n = scanner.nextInt();
            segments.clear();
            for (int i = 0; i < n; i++) {
                segments.add(new Segment(scanner.nextInt(), scanner.nextInt(), scanner.nextInt(), scanner.nextInt()));
            }
        }
        return "Завантажено " + segments.size() + " відрізків.";
    }


    private boolean areParallel(Segment s1, Segment s2) {
        long dx1 = s1.x2 - s1.x1;
        long dy1 = s1.y2 - s1.y1;
        long dx2 = s2.x2 - s2.x1;
        long dy2 = s2.y2 - s2.y1;
        return dy1 * dx2 == dy2 * dx1;
    }

    private List<Segment> generateRandomSegments(int n, int r) {
        List<Segment> data = new ArrayList<>(n);
        Random random = new Random();
        for (int i = 0; i < n; i++) {
            int x1 = random.nextInt(2 * r + 1) - r;
            int y1 = random.nextInt(2 * r + 1) - r;
            int x2, y2;
            do {
                x2 = random.nextInt(2 * r + 1) - r;
                y2 = random.nextInt(2 * r + 1) - r;
            } while (x1 == x2 && y1 == y2);
            data.add(new Segment(x1, y1, x2, y2));
        }
        return data;
    }


    private List<Segment> findSequential(List<Segment> data) {
        for (int i = 0; i < data.size(); i++) {
            for (int j = i + 1; j < data.size(); j++) {
                if (areParallel(data.get(i), data.get(j))) {
                    return List.of(data.get(i), data.get(j));
                }
            }
        }
        return null;
    }

    private List<Segment> findParallel(List<Segment> data) {
        int n = data.size();
        int cores = Runtime.getRuntime().availableProcessors();

        Thread[] threads = new Thread[cores];
        AtomicReference<List<Segment>> foundResult = new AtomicReference<>(null);

        int chunkSize = (n + cores - 1) / cores;

        // Створення та запуск потоків
        for (int t = 0; t < cores; t++) {
            final int start = t * chunkSize;
            final int end = Math.min((t + 1) * chunkSize, n);

            if (start >= end) break;

            threads[t] = new Thread(() -> {
                for (int i = start; i < end; i++) {
                    if (foundResult.get() != null) return; // Якщо хтось вже знайшов - стоп

                    for (int j = i + 1; j < n; j++) {
                        if (areParallel(data.get(i), data.get(j))) {
                            List<Segment> pair = List.of(data.get(i), data.get(j));
                            foundResult.compareAndSet(null, pair);
                            return;
                        }
                    }
                }
            });

            threads[t].start();
        }

        for (int t = 0; t < cores; t++) {
            if (threads[t] != null) {
                try {
                    threads[t].join();
                } catch (InterruptedException e) {
                    logger.error("Потік було перервано", e);
                    Thread.currentThread().interrupt();
                }
            }
        }

        return foundResult.get();
    }


    public ResultResponse runSequential() {
        if (segments.size() < 2) return new ResultResponse("Error", "Not enough data", 0, null);

        long startTime = System.nanoTime();
        List<Segment> result = findSequential(this.segments);
        long endTime = System.nanoTime();

        double duration = (endTime - startTime) / 1_000_000.0;

        if (result != null) {
            return new ResultResponse("Success", "Found parallel segments (Sequential)", duration, result);
        } else {
            return new ResultResponse("NotFound", "No parallel segments found", duration, null);
        }
    }

    public ResultResponse runParallel() {
        if (segments.size() < 2) return new ResultResponse("Error", "Not enough data", 0, null);

        long startTime = System.nanoTime();
        List<Segment> result = findParallel(this.segments);
        long endTime = System.nanoTime();

        double duration = (endTime - startTime) / 1_000_000.0;

        if (result != null) {
            return new ResultResponse("Success", "Found parallel segments (Manual Threads)", duration, result);
        } else {
            return new ResultResponse("NotFound", "No parallel segments found", duration, null);
        }
    }

    public Map<String, Object> runBenchmark(int n, int r) {
        List<Segment> benchData = generateRandomSegments(n, r);

        long startSeq = System.nanoTime();
        findSequential(benchData);
        double timeSeq = (System.nanoTime() - startSeq) / 1_000_000.0;

        long startPar = System.nanoTime();
        findParallel(benchData);
        double timePar = (System.nanoTime() - startPar) / 1_000_000.0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items_count", n);
        result.put("range_radius", r);
        result.put("sequential_ms", timeSeq);
        result.put("parallel_ms", timePar);
        result.put("speedup_factor", String.format("%.2fx", timeSeq / timePar));

        return result;
    }
}