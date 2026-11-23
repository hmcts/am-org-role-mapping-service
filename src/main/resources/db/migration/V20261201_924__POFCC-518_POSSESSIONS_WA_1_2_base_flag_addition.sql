-- POFCC-101: insert 'possessions_wa_1_0' base flag into flag_config table
INSERT INTO flag_config (flag_name, env, service_name, status) VALUES ('possessions_wa_1_2', 'local', 'pofcc', 'true');
INSERT INTO flag_config (flag_name, env, service_name, status) VALUES ('possessions_wa_1_2', 'pr', 'pofcc', 'true');
INSERT INTO flag_config (flag_name, env, service_name, status) VALUES ('possessions_wa_1_2', 'aat', 'pofcc', 'false');
INSERT INTO flag_config (flag_name, env, service_name, status) VALUES ('possessions_wa_1_2', 'demo', 'pofcc', 'false');
INSERT INTO flag_config (flag_name, env, service_name, status) VALUES ('possessions_wa_1_2', 'perftest', 'pofcc', 'false');
INSERT INTO flag_config (flag_name, env, service_name, status) VALUES ('possessions_wa_1_2', 'ithc', 'pofcc', 'false');
INSERT INTO flag_config (flag_name, env, service_name, status) VALUES ('possessions_wa_1_2', 'prod', 'pofcc', 'false');
