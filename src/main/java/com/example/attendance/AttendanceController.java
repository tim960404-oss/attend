package com.example.attendance;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService service;
    private final AiAdviceService aiAdviceService;

    public AttendanceController(AttendanceService service, AiAdviceService aiAdviceService) {
        this.service = service;
        this.aiAdviceService = aiAdviceService;
    }

    @PostMapping
    public AttendanceRecord addRecord(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String date = body.get("date");
        String status = body.get("status");
        return service.addRecord(name, date, status);
    }

    @GetMapping
    public List<AttendanceRecord> getAllRecords() {
        return service.getAllRecords();
    }

    @GetMapping("/{name}/analysis")
    public AnalysisResult analyze(@PathVariable String name) {
        AnalysisResult result = service.analyzeStudent(name);
        String advice = aiAdviceService.generateAdvice(result);
        result.setAiAdvice(advice);
        return result;
    }
}