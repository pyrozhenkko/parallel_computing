package org.ccpc.lab1;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SegmentController {

    @Autowired
    private SegmentService segmentService;

    // Postman: POST http://localhost:8085/api/generate?n=50000&r=1000
    @PostMapping("/generate")
    public String generate(@RequestParam(defaultValue = "100") int n,
                           @RequestParam(defaultValue = "100") int r) {
        return segmentService.generateData(n, r);
    }

    // Postman: POST http://localhost:8085/api/save?filename=test.txt
    @PostMapping("/save")
    public String save(@RequestParam String filename) {
        try {
            return segmentService.saveToFile(filename);
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

    // Postman: POST http://localhost:8085/api/load?filename=test.txt
    @PostMapping("/load")
    public String load(@RequestParam String filename) {
        try {
            return segmentService.loadFromFile(filename);
        } catch (IOException e) {
            return "Error: " + e.getMessage();
        }
    }

    // Postman: GET http://localhost:8085/api/run-sequential
    @GetMapping("/run-sequential")
    public ResultResponse runSequential() {
        return segmentService.runSequential();
    }

    // Postman: GET http://localhost:8085/api/run-parallel
    @GetMapping("/run-parallel")
    public ResultResponse runParallel() {
        return segmentService.runParallel();
    }

    // Postman: GET http://localhost:8085/api/benchmark?n=30000&r=100000
    @GetMapping("/benchmark")
    public Map<String, Object> benchmark(@RequestParam(defaultValue = "30000") int n,
                                         @RequestParam(defaultValue = "1000000") int r) {
        return segmentService.runBenchmark(n, r);
    }
}