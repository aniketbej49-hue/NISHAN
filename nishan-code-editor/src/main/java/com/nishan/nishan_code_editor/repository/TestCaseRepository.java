package com.nishan.nishan_code_editor.repository;

import com.nishan.nishan_code_editor.model.TestCase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TestCaseRepository {

    private final JdbcTemplate jdbcTemplate;

    public TestCaseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<TestCase> testCaseRowMapper = (rs, rowNum) -> {
        TestCase tc = new TestCase();
        tc.setId(rs.getLong("id"));
        tc.setProblemId(rs.getLong("problem_id"));
        tc.setInputData(rs.getString("input_data"));
        tc.setExpectedOutput(rs.getString("expected_output"));
        tc.setHidden(rs.getBoolean("is_hidden"));
        return tc;
    };

    public List<TestCase> findByProblemId(long problemId) {
        String sql = "SELECT id, problem_id, input_data, expected_output, is_hidden FROM test_cases WHERE problem_id = ? ORDER BY id";
        return jdbcTemplate.query(sql, testCaseRowMapper, problemId);
    }
}