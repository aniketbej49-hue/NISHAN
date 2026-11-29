package com.nishan.nishan_code_editor.repository;

import com.nishan.nishan_code_editor.dto.ExecutionResult;
import com.nishan.nishan_code_editor.dto.SubmissionSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

@Repository
public class SubmissionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long saveSubmission(Long problemId, String title, int languageId, String sourceCode, String customInput, ExecutionResult result) {
        String sql = """
            INSERT INTO submissions
            (problem_id, title, language_id, source_code, custom_input, status, stdout, stderr, execution_time_ms, memory_used_kb)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        String resolvedTitle = (problemId == null)
                ? (title != null && !title.isBlank() ? title.trim() : "Untitled Practice")
                : null;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            if (problemId != null) {
                ps.setLong(1, problemId);
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            ps.setString(2, resolvedTitle);
            ps.setInt(3, languageId);
            ps.setString(4, sourceCode);
            ps.setString(5, customInput);
            ps.setString(6, result.getStatus());
            ps.setString(7, result.getStdout());
            ps.setString(8, result.getStderr());
            if (result.getExecutionTimeMs() != null) {
                ps.setDouble(9, result.getExecutionTimeMs());
            } else {
                ps.setNull(9, Types.DOUBLE);
            }
            if (result.getMemoryUsedKb() != null) {
                ps.setInt(10, result.getMemoryUsedKb());
            } else {
                ps.setNull(10, Types.INTEGER);
            }
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : -1L;
    }

    private final RowMapper<SubmissionSummary> summaryRowMapper = (rs, rowNum) -> {
        SubmissionSummary s = new SubmissionSummary();
        long probId = rs.getLong("problem_id");
        boolean isPractice = rs.wasNull();

        s.setId(rs.getLong("id"));
        s.setProblemId(isPractice ? null : probId);
        s.setMode(isPractice ? "PRACTICE" : "PROBLEM");
        s.setProblemTitle(isPractice ? rs.getString("practice_title") : rs.getString("problem_title"));
        s.setLanguageName(rs.getString("language_name"));
        s.setSourceCode(rs.getString("source_code"));
        s.setCustomInput(rs.getString("custom_input"));
        s.setStatus(rs.getString("status"));
        s.setStdout(rs.getString("stdout"));
        s.setStderr(rs.getString("stderr"));
        double time = rs.getDouble("execution_time_ms");
        s.setExecutionTimeMs(rs.wasNull() ? null : time);
        int mem = rs.getInt("memory_used_kb");
        s.setMemoryUsedKb(rs.wasNull() ? null : mem);
        s.setSubmittedAt(rs.getTimestamp("submitted_at"));
        return s;
    };

    public List<SubmissionSummary> findAllHistory() {
        String sql = """
            SELECT s.id, s.problem_id, s.title AS practice_title, p.title AS problem_title,
                   l.name AS language_name, s.source_code, s.custom_input, s.status,
                   s.stdout, s.stderr, s.execution_time_ms, s.memory_used_kb, s.submitted_at
            FROM submissions s
            JOIN languages l ON s.language_id = l.id
            LEFT JOIN problems p ON s.problem_id = p.id
            ORDER BY s.submitted_at DESC
        """;
        return jdbcTemplate.query(sql, summaryRowMapper);
    }

    public List<SubmissionSummary> findPracticeHistory() {
        String sql = """
            SELECT s.id, s.problem_id, s.title AS practice_title, NULL AS problem_title,
                   l.name AS language_name, s.source_code, s.custom_input, s.status,
                   s.stdout, s.stderr, s.execution_time_ms, s.memory_used_kb, s.submitted_at
            FROM submissions s
            JOIN languages l ON s.language_id = l.id
            WHERE s.problem_id IS NULL
            ORDER BY s.submitted_at DESC
        """;
        return jdbcTemplate.query(sql, summaryRowMapper);
    }
}