package com.nishan.nishan_code_editor.controller;

import com.nishan.nishan_code_editor.dto.CodeRunRequest;
import com.nishan.nishan_code_editor.dto.ExecutionResult;
import com.nishan.nishan_code_editor.dto.SubmissionSummary;
import com.nishan.nishan_code_editor.repository.SubmissionRepository;
import com.nishan.nishan_code_editor.service.CodeExecutionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/code")
@CrossOrigin(origins = "*")
public class CodeExecutionController {

    private final CodeExecutionService codeExecutionService;
    private final SubmissionRepository submissionRepository;

    public CodeExecutionController(
            CodeExecutionService codeExecutionService,
            SubmissionRepository submissionRepository
    ) {
        this.codeExecutionService = codeExecutionService;
        this.submissionRepository = submissionRepository;
    }

    @PostMapping("/run")
    public ResponseEntity<ExecutionResult> runCode(@Valid @RequestBody CodeRunRequest request) {
        return ResponseEntity.ok(codeExecutionService.runCustomCode(request));
    }

    @PostMapping("/submit")
    public ResponseEntity<ExecutionResult> submitCode(@Valid @RequestBody CodeRunRequest request) {
        return ResponseEntity.ok(codeExecutionService.submitForProblem(request));
    }

    @GetMapping("/history")
    public List<SubmissionSummary> getAllHistory() {
        return submissionRepository.findAllHistory();
    }

    @GetMapping("/history/practice")
    public List<SubmissionSummary> getPracticeHistory() {
        return submissionRepository.findPracticeHistory();
    }
}