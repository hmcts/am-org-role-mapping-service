-- temp disable PR flag for QA
update flag_config set status = 'false' where flag_name = 'possessions_wa_1_3' and env = 'pr';
