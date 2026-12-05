INSERT INTO tenant_scopes (tenant_id) VALUES (:'tenant'), (:'other');

INSERT INTO app_users (username, password_hash, enabled)
SELECT fixture_username, '$2b$12$abcdefghijklmnopqrstuuh5loew6DStcLFPfz.zpk3ku8WK5e7O6', TRUE
FROM (VALUES ('fixture_ciso'), ('fixture_reviewer'), ('fixture_board'), ('fixture_other')) AS fixture(fixture_username);

INSERT INTO tenant_memberships (username, tenant_id, role) VALUES
    ('fixture_ciso', :'tenant', 'CISO'),
    ('fixture_reviewer', :'tenant', 'REVIEWER'),
    ('fixture_board', :'tenant', 'BOARD_VIEWER'),
    ('fixture_other', :'other', 'CISO');
