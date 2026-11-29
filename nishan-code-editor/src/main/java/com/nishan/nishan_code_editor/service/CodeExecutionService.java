package com.nishan.nishan_code_editor.service;

import com.nishan.nishan_code_editor.dto.CodeRunRequest;
import com.nishan.nishan_code_editor.dto.ExecutionResult;
import com.nishan.nishan_code_editor.model.Language;
import com.nishan.nishan_code_editor.model.TestCase;
import com.nishan.nishan_code_editor.repository.LanguageRepository;
import com.nishan.nishan_code_editor.repository.SubmissionRepository;
import com.nishan.nishan_code_editor.repository.TestCaseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CodeExecutionService {

    private final LanguageRepository languageRepository;
    private final TestCaseRepository testCaseRepository;
    private final SubmissionRepository submissionRepository;
    private final RestClient restClient;
    private final String apiKey;
    private final String apiHost;

    public CodeExecutionService(
            LanguageRepository languageRepository,
            TestCaseRepository testCaseRepository,
            SubmissionRepository submissionRepository,
            @Value("${judge0.base-url}") String baseUrl,
            @Value("${judge0.api-key:}") String apiKey,
            @Value("${judge0.api-host:}") String apiHost
    ) {
        this.languageRepository = languageRepository;
        this.testCaseRepository = testCaseRepository;
        this.submissionRepository = submissionRepository;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.apiHost = apiHost;
    }

    public ExecutionResult runCustomCode(CodeRunRequest request) {
        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new IllegalArgumentException("Unsupported or inactive languageId: " + request.getLanguageId()));

        Map<String, Object> judge0Response = executeOnJudge0(
                language.getJudge0Id(),
                request.getSourceCode(),
                request.getStdin()
        );

        ExecutionResult result = mapJudge0ResponseToResult(judge0Response);
        long subId = submissionRepository.saveSubmission(
                request.getProblemId(),
                request.getTitle(),
                language.getId(),
                request.getSourceCode(),
                request.getStdin(),
                result
        );
        result.setSubmissionId(subId);
        return result;
    }

    public ExecutionResult submitForProblem(CodeRunRequest request) {
        if (request.getProblemId() == null) {
            throw new IllegalArgumentException("problemId is required for submission");
        }

        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new IllegalArgumentException("Unsupported or inactive languageId: " + request.getLanguageId()));

        List<TestCase> testCases = testCaseRepository.findByProblemId(request.getProblemId());
        if (testCases.isEmpty()) {
            throw new IllegalArgumentException("No test cases found for problemId: " + request.getProblemId());
        }

        int passed = 0;
        String finalStatus = "ACCEPTED";
        String firstStdout = null;
        String firstStderr = null;
        String firstCompileOutput = null;
        Double maxTimeMs = 0.0;
        Integer maxMemoryKb = 0;

        for (TestCase tc : testCases) {
            Map<String, Object> raw = executeOnJudge0(
                    language.getJudge0Id(),
                    request.getSourceCode(),
                    tc.getInputData()
            );

            ExecutionResult single = mapJudge0ResponseToResult(raw);

            if (firstStdout == null && single.getStdout() != null) {
                firstStdout = single.getStdout();
            }
            if (firstStderr == null && single.getStderr() != null) {
                firstStderr = single.getStderr();
            }
            if (firstCompileOutput == null && single.getCompileOutput() != null) {
                firstCompileOutput = single.getCompileOutput();
            }
            if (single.getExecutionTimeMs() != null) {
                maxTimeMs = Math.max(maxTimeMs, single.getExecutionTimeMs());
            }
            if (single.getMemoryUsedKb() != null) {
                maxMemoryKb = Math.max(maxMemoryKb, single.getMemoryUsedKb());
            }

            if (single.getCompileOutput() != null && !single.getCompileOutput().isBlank()) {
                finalStatus = "COMPILATION_ERROR";
                break;
            }
            if (single.getStderr() != null && !single.getStderr().isBlank()) {
                finalStatus = "RUNTIME_ERROR";
                break;
            }

            String actual = normalize(single.getStdout());
            String expected = normalize(tc.getExpectedOutput());

            if (actual.equals(expected)) {
                passed++;
            } else if ("ACCEPTED".equals(finalStatus)) {
                finalStatus = "WRONG_ANSWER";
            }
        }

        ExecutionResult finalResult = new ExecutionResult();
        finalResult.setStatus(finalStatus);
        finalResult.setStdout(firstStdout);
        finalResult.setStderr(firstStderr);
        finalResult.setCompileOutput(firstCompileOutput);
        finalResult.setExecutionTimeMs(maxTimeMs);
        finalResult.setMemoryUsedKb(maxMemoryKb);
        finalResult.setPassedTestCases(passed);
        finalResult.setTotalTestCases(testCases.size());

        long subId = submissionRepository.saveSubmission(
                request.getProblemId(),
                null,
                language.getId(),
                request.getSourceCode(),
                null,
                finalResult
        );
        finalResult.setSubmissionId(subId);
        return finalResult;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> executeOnJudge0(int judge0LanguageId, String sourceCode, String stdin) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("language_id", judge0LanguageId);
        payload.put("source_code", sourceCode);
        payload.put("stdin", stdin != null ? stdin : "");

        RestClient.RequestBodySpec spec = restClient.post()
                .uri("/submissions?base64_encoded=false&wait=true")
                .contentType(MediaType.APPLICATION_JSON);
     if (apiKey != null && !apiKey.isBlank()) {
    spec = spec.header("Authorization", apiKey);
}

        Map<String, Object> response = spec.body(payload)
                .retrieve()
                .body(Map.class);

        return response != null ? response : Map.of();
    }

    @SuppressWarnings("unchecked")
    private ExecutionResult mapJudge0ResponseToResult(Map<String, Object> raw) {
        ExecutionResult res = new ExecutionResult();

        Map<String, Object> statusObj = (Map<String, Object>) raw.get("status");
        String description = statusObj != null && statusObj.get("description") != null
                ? statusObj.get("description").toString()
                : "COMPLETED";
        res.setStatus(description.toUpperCase().replace(' ', '_'));

        res.setStdout(raw.get("stdout") != null ? raw.get("stdout").toString() : null);
        res.setStderr(raw.get("stderr") != null ? raw.get("stderr").toString() : null);
        res.setCompileOutput(raw.get("compile_output") != null ? raw.get("compile_output").toString() : null);

        if (raw.get("time") != null) {
            try {
                double seconds = Double.parseDouble(raw.get("time").toString());
                res.setExecutionTimeMs(seconds * 1000.0);
            } catch (NumberFormatException ignored) {
            }
        }

        if (raw.get("memory") != null) {
            try {
                res.setMemoryUsedKb(Integer.parseInt(raw.get("memory").toString()));
            } catch (NumberFormatException ignored) {
            }
        }

        return res;
    }

    private String normalize(String text) {
        if (text == null) return "";
        return text.replace("\r\n", "\n").trim();
    }
}