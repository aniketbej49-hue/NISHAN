package com.nishan.nishan_code_editor.repository;

import com.nishan.nishan_code_editor.model.Language;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class LanguageRepository {

    private final JdbcTemplate jdbcTemplate;

    public LanguageRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Language> languageRowMapper = (rs, rowNum) -> new Language(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getInt("judge0_id"),
            rs.getString("boilerplate_code")
    );

    public List<Language> findAllActive() {
        String sql = "SELECT id, name, judge0_id, boilerplate_code FROM languages WHERE is_active = TRUE ORDER BY id";
        return jdbcTemplate.query(sql, languageRowMapper);
    }

    public Optional<Language> findById(int id) {
        String sql = "SELECT id, name, judge0_id, boilerplate_code FROM languages WHERE id = ? AND is_active = TRUE";
        List<Language> results = jdbcTemplate.query(sql, languageRowMapper, id);
        return results.stream().findFirst();
    }
}