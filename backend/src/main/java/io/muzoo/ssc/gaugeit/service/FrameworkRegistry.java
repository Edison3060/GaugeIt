package io.muzoo.ssc.gaugeit.service;

import io.muzoo.ssc.gaugeit.domain.FrameworkVersion;
import java.net.URI;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class FrameworkRegistry {
    private final JdbcTemplate jdbc;

    public FrameworkRegistry(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<FrameworkVersion> find(FrameworkVersion.Key key) {
        if (key == null || !key.isLookupKey()) {
            return Optional.empty();
        }
        return jdbc.query("""
            SELECT publisher_url
            FROM framework_control_references
            WHERE framework_id = ? AND edition = ? AND control_id = ?
            """, (row, index) -> new FrameworkVersion(key, URI.create(row.getString("publisher_url"))),
            key.frameworkId(), key.edition(), key.controlId()).stream().findFirst();
    }
}
