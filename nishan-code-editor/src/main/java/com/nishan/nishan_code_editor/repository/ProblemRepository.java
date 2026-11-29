package com.nishan.nishan_code_editor.repository;

import com.nishan.nishan_code_editor.model.Problem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProblemRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProblemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Problem> problemRowMapper = (rs, rowNum) -> {
        Problem p = new Problem();
        p.setId(rs.getLong("id"));
        p.setTitle(rs.getString("title"));
        p.setStatement(rs.getString("statement"));
        p.setDifficulty(rs.getString("difficulty"));
        p.setSampleInput(rs.getString("sample_input"));
        p.setSampleOutput(rs.getString("sample_output"));
        p.setTimeLimitMs(rs.getInt("time_limit_ms"));
        p.setMemoryLimitKb(rs.getInt("memory_limit_kb"));
        return p;
    };

    public List<Problem> findAll() {
        String sql = "SELECT id, title, statement, difficulty, sample_input, sample_output, time_limit_ms, memory_limit_kb FROM problems ORDER BY id";
        return jdbcTemplate.query(sql, problemRowMapper);
    }

    public Optional<Problem> findById(long id) {
        String sql = "SELECT id, title, statement, difficulty, sample_input, sample_output, time_limit_ms, memory_limit_kb FROM problems WHERE id = ?";
        List<Problem> results = jdbcTemplate.query(sql, problemRowMapper, id);
        return results.stream().findFirst();
    }
}