do
$$
declare
  r record;
begin

if get_database_version() < '010901002' then

  alter table INPUT_FIELD add column TOP_COMMENT_L10N_KEY TEXT;
  alter table INPUT_FIELD rename column COMMENT_L10N_KEY TO BOTTOM_COMMENT_L10N_KEY;
  
  perform set_database_version('010901002');
  
end if;

if get_database_version() < '010901003' then

  ALTER TABLE MASS_MAIL ADD COLUMN HTML BOOLEAN;
  UPDATE MASS_MAIL SET HTML = 't';
  ALTER TABLE MASS_MAIL ALTER HTML SET NOT NULL;

  alter table MASS_MAIL add column PHONE_TO_EMAIL_FORMAT CHARACTER VARYING(1024);
  
  ALTER TABLE MASS_MAIL ALTER SUBJECT_FORMAT DROP NOT NULL;
  
  perform set_database_version('010901003');
  
end if;


if get_database_version() < '010901004' then

  ALTER TABLE TEAM_MEMBER RENAME COLUMN ecrf TO ecrf_entry;
  
  ALTER TABLE TEAM_MEMBER ADD COLUMN ecrf_design BOOLEAN;
  UPDATE TEAM_MEMBER SET ecrf_design = 'f';
  ALTER TABLE TEAM_MEMBER ALTER ecrf_design SET NOT NULL;  
  
  UPDATE permission set restriction = 'TRIAL_IDENTITY_TEAM_MEMBER_ECRF_ENTRY' where restriction = 'TRIAL_IDENTITY_TEAM_MEMBER_ECRF';

  perform set_database_version('010901004');
  
end if;

if get_database_version() < '010901005' then

  update proband_category set "delete" = 'f' where name_l10n_key = 'signup_verified';

  perform set_database_version('010901005');
  
end if;

if get_database_version() < '010901006' then

  insert into JOB_TYPE 
  (id,module,name_l10n_key,description_l10n_key,command_format,visible,daily,weekly,monthly,input_file,output_file,encrypt_file,email_recipients,trial_fk)
  values (
  nextval('hibernate_sequence'), 
  'TRIAL_JOB',
  'import_inquiry_data',
  'import_inquiry_data',
  '{13} --task=cleanup --task=import_inquiry_data_horizontal --task=cleanup -id={1} -auth={4} -jid={5} -tz={6} --force --skip-errors',
  't',
  'f',
  'f',
  'f',
  't',
  'f',
  'f',
  't',
  null
  );

  perform set_database_version('010901006');
  
end if;

if get_database_version() < '010901007' then

  -- String hash columns are not indexed: concatenated substring search hashes can exceed btree row size limits,
  -- and LIKE '%hash%' does not use btree indexes anyway.

  drop index if exists medication_comment_hash;
  drop index if exists money_transfer_comment_hash;
  drop index if exists proband_contact_particulars_comment_hash;
  drop index if exists procedure_comment_hash;
  drop index if exists proband_tag_value_value_hash;
  drop index if exists proband_status_entry_comment_hash;
  drop index if exists proband_list_status_entry_reason_hash;
  drop index if exists proband_contact_particulars_data_hash;
  drop index if exists proband_contact_particulars_file_name_hash;
  drop index if exists proband_contact_particulars_citizenship_hash;
  drop index if exists proband_contact_particulars_last_name_hash;
  drop index if exists proband_contact_particulars_last_name_normalized_hash;
  drop index if exists proband_contact_particulars_first_name_hash;
  drop index if exists proband_contact_particulars_first_name_normalized_hash;
  drop index if exists proband_contact_detail_value_comment_hash;
  drop index if exists proband_contact_detail_value_value_hash;
  drop index if exists proband_address_care_of_hash;
  drop index if exists proband_address_door_number_hash;
  drop index if exists proband_address_entrance_hash;
  drop index if exists proband_address_house_number_hash;
  drop index if exists proband_address_street_name_hash;
  drop index if exists proband_address_city_name_hash;
  drop index if exists proband_address_zip_code_hash;
  drop index if exists proband_address_country_name_hash;
  drop index if exists journal_entry_title_hash;
  drop index if exists journal_entry_comment_hash;
  drop index if exists file_file_name_hash;
  drop index if exists file_comment_hash;
  drop index if exists file_title_hash;
  drop index if exists diagnosis_comment_hash;
  drop index if exists bank_account_bank_name_hash;
  drop index if exists bank_account_bic_hash;
  drop index if exists bank_account_iban_hash;
  drop index if exists bank_account_bank_code_number_hash;
  drop index if exists bank_account_account_number_hash;
  drop index if exists bank_account_account_holder_name_hash;

  perform set_database_version('010901007');

end if;

if get_database_version() < '010901008' then

  insert into PROBAND_LIST_STATUS_TYPE
    ("id", "color", "initial", "name_l10n_key", "reason_required", "blocking", "count", "screening", "ic", "ecrf_value_input_enabled", "signup", "person")
  values (nextval('hibernate_sequence'), 'ORANGERED', 'f', 'ic_not_signed', 'f', 'f', 'f', 'f', 't', 't', 'f', 't');

  insert into PROBAND_LIST_STATUS_TYPE_LOG_LEVEL
    ("proband_list_status_types_fk","log_levels_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed' limit 1),
    (select id from PROBAND_LIST_STATUS_LOG_LEVEL where log_level = 'PROBAND_STATUS' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TYPE
    ("id", "color", "initial", "name_l10n_key", "reason_required", "blocking", "count", "screening", "ic", "ecrf_value_input_enabled", "signup", "person")
  values (nextval('hibernate_sequence'), 'GOLD', 'f', 'screening_result_pending', 'f', 't', 't', 't', 'f', 't', 'f', 't');

  insert into PROBAND_LIST_STATUS_TYPE_LOG_LEVEL
    ("proband_list_status_types_fk","log_levels_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_LOG_LEVEL where log_level = 'SCREENING' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TYPE
    ("id", "color", "initial", "name_l10n_key", "reason_required", "blocking", "count", "screening", "ic", "ecrf_value_input_enabled", "signup", "person")
  values (nextval('hibernate_sequence'), 'ORANGERED', 'f', 'ic_not_signed_re_screening', 'f', 'f', 'f', 't', 't', 't', 'f', 't');

  insert into PROBAND_LIST_STATUS_TYPE_LOG_LEVEL
    ("proband_list_status_types_fk","log_levels_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed_re_screening' limit 1),
    (select id from PROBAND_LIST_STATUS_LOG_LEVEL where log_level = 'SCREENING' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TYPE
    ("id", "color", "initial", "name_l10n_key", "reason_required", "blocking", "count", "screening", "ic", "ecrf_value_input_enabled", "signup", "person")
  values (nextval('hibernate_sequence'), 'GOLD', 'f', 're_screening_result_pending', 'f', 't', 't', 't', 'f', 't', 'f', 't');

  insert into PROBAND_LIST_STATUS_TYPE_LOG_LEVEL
    ("proband_list_status_types_fk","log_levels_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_LOG_LEVEL where log_level = 'SCREENING' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TYPE
    ("id", "color", "initial", "name_l10n_key", "reason_required", "blocking", "count", "screening", "ic", "ecrf_value_input_enabled", "signup", "person")
  values (nextval('hibernate_sequence'), 'GREEN', 'f', 'ongoing_randomized', 'f', 't', 't', 'f', 'f', 't', 'f', 't');

  insert into PROBAND_LIST_STATUS_TYPE_LOG_LEVEL
    ("proband_list_status_types_fk","log_levels_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1),
    (select id from PROBAND_LIST_STATUS_LOG_LEVEL where log_level = 'ENROLLMENT' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'candidate' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'acceptance' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_signed' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_result_pending' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_ok' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed_re_screening' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_signed_re_screening' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening_result_pending' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_result_pending' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_ok' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_failure' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'dropped_out' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening_result_pending' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_ok' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'screening_failure' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 're_screening_result_pending' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'dropped_out' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'dropped_out' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ongoing_randomized' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'completed' limit 1)
  );

  perform set_database_version('010901008');

end if;

if get_database_version() < '010901009' then

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'cancelled' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'cancelled' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed_re_screening' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'ic_not_signed_re_screening' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'dropped_out' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'dropped_out' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'completed' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'completed' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'animal_dropped_out' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'animal_dropped_out' limit 1)
  );

  insert into PROBAND_LIST_STATUS_TRANSITION
    ("proband_list_status_types_fk","transitions_fk")
  values (
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'animal_completed' limit 1),
    (select id from PROBAND_LIST_STATUS_TYPE where name_l10n_key = 'animal_completed' limit 1)
  );

  perform set_database_version('010901009');

end if;

if get_database_version() < '010901010' then

  ALTER TABLE MASS_MAIL_TYPE ADD COLUMN ECRFS_REQUIRED BOOLEAN;
  UPDATE MASS_MAIL_TYPE SET ECRFS_REQUIRED = 'f';
  ALTER TABLE MASS_MAIL_TYPE ALTER ECRFS_REQUIRED SET NOT NULL;

  insert into MASS_MAIL_TYPE
    ("id", "name_l10n_key", "visible", "trial_required", "proband_list_staus_required", "visit_schedule_items_required", "ecrfs_required")
  values (nextval('hibernate_sequence'), 'ecrf_status', 't', 't', 'f', 'f', 't');

  create table mass_mail_ecrf (
    ECRFS_FK BIGINT not null,
    MASS_MAILS_FK BIGINT not null
  );

  alter table mass_mail_ecrf
    add constraint MASS_MAIL_ECRFS_FKC
    foreign key (ECRFS_FK)
    references ecrf;

  alter table mass_mail_ecrf
    add constraint ecrf_MASS_MAILS_FKC
    foreign key (MASS_MAILS_FK)
    references MASS_MAIL;

  insert into ecrf_status_action
    ("id", "action")
  values (nextval('hibernate_sequence'), 'ADD_MASSMAIL_RECIPIENT');

  insert into ecrf_status_type_action
    ("e_c_r_f_status_types_fk", "actions_fk")
  select
    est."id",
    esa."id"
  from
    ecrf_status_type est,
    ecrf_status_action esa
  where
    esa."action" = 'ADD_MASSMAIL_RECIPIENT';

  perform set_database_version('010901010');

end if;

if get_database_version() < '010901011' then

  ALTER TABLE MASS_MAIL_TYPE RENAME COLUMN PROBAND_LIST_STAUS_REQUIRED TO PROBAND_LIST_STATUS_REQUIRED;

  ALTER TABLE MASS_MAIL_TYPE ADD COLUMN ECRF_STATUS_REQUIRED BOOLEAN;
  UPDATE MASS_MAIL_TYPE SET ECRF_STATUS_REQUIRED = 'f';
  ALTER TABLE MASS_MAIL_TYPE ALTER ECRF_STATUS_REQUIRED SET NOT NULL;

  UPDATE MASS_MAIL_TYPE SET ECRF_STATUS_REQUIRED = 't' WHERE name_l10n_key = 'ecrf_status';

  ALTER TABLE MASS_MAIL ADD COLUMN ECRF_STATUS_RESEND BOOLEAN;
  UPDATE MASS_MAIL SET ECRF_STATUS_RESEND = 'f';
  ALTER TABLE MASS_MAIL ALTER ECRF_STATUS_RESEND SET NOT NULL;

  ALTER TABLE MASS_MAIL ADD COLUMN ECRF_STATUS_FK BIGINT;

  alter table MASS_MAIL
    add constraint MASS_MAIL_ECRF_STATUS_FKC
    foreign key (ECRF_STATUS_FK)
    references ecrf_status_type;

  perform set_database_version('010901011');

end if;

if get_database_version() < '010901012' then

  -- align table indexes with index-create.sql:

  -- rename indexes created under earlier names (drop them if the current name exists as well):
  for r in select * from (values
      ('journal_entry', 'journal_entry_inventory_system_message_code', 'journal_entry_inventory_fk_system_message_code'),
      ('journal_entry', 'journal_entry_staff_system_message_code', 'journal_entry_staff_fk_system_message_code'),
      ('journal_entry', 'journal_entry_course_system_message_code', 'journal_entry_course_fk_system_message_code'),
      ('journal_entry', 'journal_entry_trial_system_message_code', 'journal_entry_trial_fk_system_message_code'),
      ('journal_entry', 'journal_entry_proband_system_message_code', 'journal_entry_proband_fk_system_message_code'),
      ('journal_entry', 'journal_entry_inputfield_system_message_code', 'journal_entry_inputfield_fk_system_message_code'),
      ('journal_entry', 'journal_entry_user_system_message_code', 'journal_entry_user_fk_system_message_code'),
      ('journal_entry', 'journal_entry_criteria_system_message_code', 'journal_entry_criteria_fk_system_message_code'),
      ('ecrf_field', 'ecrf_field_ecrf_section', 'ecrf_field_ecrf_fk_section'),
      ('ecrf_field', 'ecrf_field_trial_ecrf_section', 'ecrf_field_trial_fk_ecrf_fk_section'),
      ('permission', 'service_method', 'permission_service_method'),
      ('ecrf_field_value', 'ecrf_field_value_ecrf_field_list_entry_index_version', 'ecrf_field_value_ecrf_field_fk_list_entry_fk_index_version'),
      ('inquiry', 'ecrf_field_trial_fk_category', 'inquiry_trial_fk_category')
    ) as t(table_name, old_name, new_name) loop
    if exists (select 1 from pg_index where indexrelid = to_regclass(r.old_name) and indrelid = to_regclass(r.table_name)) then
      if to_regclass(r.new_name) is null then
        execute format('ALTER INDEX %I RENAME TO %I', r.old_name, r.new_name);
      else
        execute format('DROP INDEX %I', r.old_name);
      end if;
    end if;
  end loop;

  -- inventory_booking_calendar was created on duty_roster_turn (duplicate of duty_roster_turn_calendar):
  if exists (select 1 from pg_index where indexrelid = to_regclass('inventory_booking_calendar') and indrelid = to_regclass('duty_roster_turn')) then
    DROP INDEX inventory_booking_calendar;
  end if;

  -- duplicates of trial_duty_self_allocation_locked_until_from and trial_duty_self_allocation_locked_from_until:
  DROP INDEX IF EXISTS trial_duty_self_allocation_until_from;
  DROP INDEX IF EXISTS trial_duty_self_allocation_from_until;

  -- duplicates of the unique constraint indexes:
  DROP INDEX IF EXISTS password_password_hash;
  DROP INDEX IF EXISTS department_department_password_hash;

  -- replaced by the visit_schedule_item mode indexes:
  DROP INDEX IF EXISTS visit_schedule_item_start_stop;
  DROP INDEX IF EXISTS visit_schedule_item_stop_start;
  DROP INDEX IF EXISTS visit_schedule_item_trial_fk_start_stop;
  DROP INDEX IF EXISTS visit_schedule_item_trial_fk_stop_start;

  -- create missing indexes (including the new foreign key indexes):
  CREATE INDEX IF NOT EXISTS permission_service_method ON permission (service_method);
  CREATE INDEX IF NOT EXISTS profile_permission_permission_fk_profile_active ON profile_permission (permission_fk,profile,active);
  CREATE INDEX IF NOT EXISTS user_permission_profile_user_fk_active_profile ON user_permission_profile (user_fk,active,profile);
  CREATE INDEX IF NOT EXISTS criterion_property_module_property ON criterion_property (module,property);
  CREATE INDEX IF NOT EXISTS file_logical_path ON file (logical_path);
  CREATE INDEX IF NOT EXISTS file_file_name ON file (file_name);
  CREATE INDEX IF NOT EXISTS file_title ON file (title);
  CREATE INDEX IF NOT EXISTS file_folder_preset_logical_path ON file_folder_preset (logical_path);
  CREATE INDEX IF NOT EXISTS street_country_name_zip_code_street_name ON street (country_name,zip_code,street_name);
  CREATE INDEX IF NOT EXISTS street_country_name_city_name_street_name ON street (country_name,city_name,street_name);
  CREATE INDEX IF NOT EXISTS street_country_name_province_zip_code_street_name ON street (country_name,province,zip_code,street_name);
  CREATE INDEX IF NOT EXISTS street_country_name_province_city_name_street_name ON street (country_name,province,city_name,street_name);
  CREATE INDEX IF NOT EXISTS zip_country_name_city_name ON zip (country_name,city_name);
  CREATE INDEX IF NOT EXISTS zip_country_name_zip_code ON zip (country_name,zip_code);
  CREATE INDEX IF NOT EXISTS zip_country_name_province_city_name ON zip (country_name,province,city_name);
  CREATE INDEX IF NOT EXISTS zip_country_name_province_zip_code ON zip (country_name,province,zip_code);
  CREATE INDEX IF NOT EXISTS bank_identification_bank_code_number ON bank_identification (bank_code_number);
  CREATE INDEX IF NOT EXISTS bank_identification_bank_name ON bank_identification (bank_name);
  CREATE INDEX IF NOT EXISTS proband_list_entry_tag_value_list_entry_fk_tag_fk ON proband_list_entry_tag_value (list_entry_fk,tag_fk);
  CREATE INDEX IF NOT EXISTS inquiry_value_proband_fk_inquiry_fk ON inquiry_value (proband_fk,inquiry_fk);
  CREATE INDEX IF NOT EXISTS ecrf_status_entry_list_entry_fk_ecrf_fk_visit_fk ON ecrf_status_entry (list_entry_fk,ecrf_fk,visit_fk);
  CREATE INDEX IF NOT EXISTS ecrf_field_value_list_entry_fk_visit_fk_ecrf_field_fk_index_version ON ecrf_field_value (list_entry_fk,visit_fk,ecrf_field_fk,index,version);
  CREATE INDEX IF NOT EXISTS ecrf_field_status_entry_list_entry_fk_ecrf_field_fk_index_status_fk_queue ON ecrf_field_status_entry (list_entry_fk,visit_fk,ecrf_field_fk,index,status_fk,queue);
  CREATE INDEX IF NOT EXISTS ecrf_field_value_ecrf_field_fk_list_entry_fk_index_version ON ecrf_field_value (ecrf_field_fk,list_entry_fk,index,version);
  CREATE INDEX IF NOT EXISTS ecrf_field_status_entry_ecrf_field_fk_list_entry_fk_index_queue_status_fk ON ecrf_field_status_entry (ecrf_field_fk,list_entry_fk,index,queue,status_fk);
  CREATE INDEX IF NOT EXISTS inquiry_category ON inquiry (category);
  CREATE INDEX IF NOT EXISTS inquiry_trial_fk_category ON inquiry (trial_fk,category);
  CREATE INDEX IF NOT EXISTS input_field_category ON input_field (category);
  CREATE INDEX IF NOT EXISTS criteria_category ON criteria (category);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_calendar ON duty_roster_turn (calendar);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_title ON duty_roster_turn (title);
  CREATE INDEX IF NOT EXISTS ecrf_field_ecrf_fk_section ON ecrf_field (ecrf_fk,section);
  CREATE INDEX IF NOT EXISTS ecrf_field_trial_fk_ecrf_fk_section ON ecrf_field (trial_fk,ecrf_fk,section);
  CREATE INDEX IF NOT EXISTS inventory_booking_calendar ON inventory_booking (calendar);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_start_stop ON duty_roster_turn (start,stop);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_stop_start ON duty_roster_turn (stop,start);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_staff_fk_start_stop ON duty_roster_turn (staff_fk,start,stop);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_staff_fk_stop_start ON duty_roster_turn (staff_fk,stop,start);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_trial_fk_start_stop ON duty_roster_turn (trial_fk,start,stop);
  CREATE INDEX IF NOT EXISTS duty_roster_turn_trial_fk_stop_start ON duty_roster_turn (trial_fk,stop,start);
  CREATE INDEX IF NOT EXISTS trial_duty_self_allocation_locked_until_from ON trial (duty_self_allocation_locked,duty_self_allocation_locked_until,duty_self_allocation_locked_from);
  CREATE INDEX IF NOT EXISTS trial_duty_self_allocation_locked_from_until ON trial (duty_self_allocation_locked,duty_self_allocation_locked_from,duty_self_allocation_locked_until);
  CREATE INDEX IF NOT EXISTS inventory_booking_start_stop ON inventory_booking (start,stop);
  CREATE INDEX IF NOT EXISTS inventory_booking_stop_start ON inventory_booking (stop,start);
  CREATE INDEX IF NOT EXISTS inventory_booking_inventory_fk_start_stop ON inventory_booking (inventory_fk,start,stop);
  CREATE INDEX IF NOT EXISTS inventory_booking_inventory_fk_stop_start ON inventory_booking (inventory_fk,stop,start);
  CREATE INDEX IF NOT EXISTS inventory_booking_trial_fk_start_stop ON inventory_booking (trial_fk,start,stop);
  CREATE INDEX IF NOT EXISTS inventory_booking_trial_fk_stop_start ON inventory_booking (trial_fk,stop,start);
  CREATE INDEX IF NOT EXISTS inventory_booking_course_fk_start_stop ON inventory_booking (course_fk,start,stop);
  CREATE INDEX IF NOT EXISTS inventory_booking_course_fk_stop_start ON inventory_booking (course_fk,stop,start);
  CREATE INDEX IF NOT EXISTS inventory_booking_proband_fk_start_stop ON inventory_booking (proband_fk,start,stop);
  CREATE INDEX IF NOT EXISTS inventory_booking_proband_fk_stop_start ON inventory_booking (proband_fk,stop,start);
  CREATE INDEX IF NOT EXISTS inventory_status_entry_inventory_fk_start_stop ON inventory_status_entry (inventory_fk,start,stop);
  CREATE INDEX IF NOT EXISTS inventory_status_entry_inventory_fk_stop_start ON inventory_status_entry (inventory_fk,stop,start);
  CREATE INDEX IF NOT EXISTS inventory_status_entry_start_stop ON inventory_status_entry (start,stop);
  CREATE INDEX IF NOT EXISTS inventory_status_entry_stop_start ON inventory_status_entry (stop,start);
  CREATE INDEX IF NOT EXISTS inventory_status_type_fk_entry_start_stop ON inventory_status_entry (type_fk,start,stop);
  CREATE INDEX IF NOT EXISTS inventory_status_type_fk_entry_stop_start ON inventory_status_entry (type_fk,stop,start);
  CREATE INDEX IF NOT EXISTS staff_status_entry_staff_fk_start_stop ON staff_status_entry (staff_fk,start,stop);
  CREATE INDEX IF NOT EXISTS staff_status_entry_staff_fk_stop_start ON staff_status_entry (staff_fk,stop,start);
  CREATE INDEX IF NOT EXISTS staff_status_entry_type_fk_start_stop ON staff_status_entry (type_fk,start,stop);
  CREATE INDEX IF NOT EXISTS staff_status_entry_type_fk_stop_start ON staff_status_entry (type_fk,stop,start);
  CREATE INDEX IF NOT EXISTS staff_status_entry_start_stop ON staff_status_entry (start,stop);
  CREATE INDEX IF NOT EXISTS staff_status_entry_stop_start ON staff_status_entry (stop,start);
  CREATE INDEX IF NOT EXISTS proband_status_entry_proband_fk_start_stop ON proband_status_entry (proband_fk,start,stop);
  CREATE INDEX IF NOT EXISTS proband_status_entry_proband_fk_stop_start ON proband_status_entry (proband_fk,stop,start);
  CREATE INDEX IF NOT EXISTS proband_status_entry_start_stop ON proband_status_entry (start,stop);
  CREATE INDEX IF NOT EXISTS proband_status_entry_stop_start ON proband_status_entry (stop,start);
  CREATE INDEX IF NOT EXISTS proband_status_type_fk_entry_start_stop ON proband_status_entry (type_fk,start,stop);
  CREATE INDEX IF NOT EXISTS proband_status_type_fk_entry_stop_start ON proband_status_entry (type_fk,stop,start);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_mode_start_stop ON visit_schedule_item (mode,start,stop);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_mode_stop_start ON visit_schedule_item (mode,stop,start);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_trial_fk_mode_start_stop ON visit_schedule_item (trial_fk,mode,start,stop);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_trial_fk_mode_stop_start ON visit_schedule_item (trial_fk,mode,stop,start);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_mode_start_tag_fk_stop_tag_fk ON visit_schedule_item (mode,start_tag_fk,stop_tag_fk);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_mode_stop_tag_fk_start_tag_fk ON visit_schedule_item (mode,stop_tag_fk,start_tag_fk);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_trial_fk_mode_start_tag_fk_stop_tag_fk ON visit_schedule_item (trial_fk,mode,start_tag_fk,stop_tag_fk);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_trial_fk_mode_stop_tag_fk_start_tag_fk ON visit_schedule_item (trial_fk,mode,stop_tag_fk,start_tag_fk);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_visit_fk_group_fk ON visit_schedule_item (visit_fk,group_fk);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_group_fk_visit_fk ON visit_schedule_item (group_fk,visit_fk);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_trial_fk_visit_fk_group_fk ON visit_schedule_item (trial_fk,visit_fk,group_fk);
  CREATE INDEX IF NOT EXISTS visit_schedule_item_trial_fk_group_fk_visit_fk ON visit_schedule_item (trial_fk,group_fk,visit_fk);
  CREATE INDEX IF NOT EXISTS input_field_timestmap_value ON input_field_value (timestamp_value);
  CREATE INDEX IF NOT EXISTS input_field_date_value ON input_field_value (date_value);
  CREATE INDEX IF NOT EXISTS journal_entry_modified_timestamp ON journal_entry (modified_timestamp);
  CREATE INDEX IF NOT EXISTS journal_entry_inventory_fk_system_message_code ON journal_entry (inventory_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_staff_fk_system_message_code ON journal_entry (staff_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_course_fk_system_message_code ON journal_entry (course_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_trial_fk_system_message_code ON journal_entry (trial_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_proband_fk_system_message_code ON journal_entry (proband_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_inputfield_fk_system_message_code ON journal_entry (input_field_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_user_fk_system_message_code ON journal_entry (user_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_massmail_fk_system_message_code ON journal_entry (mass_mail_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_criteria_fk_system_message_code ON journal_entry (criteria_fk,system_message_code);
  CREATE INDEX IF NOT EXISTS journal_entry_category_fk ON journal_entry (category_fk);
  CREATE INDEX IF NOT EXISTS notification_proband_fk ON notification (proband_fk);
  CREATE INDEX IF NOT EXISTS notification_visit_schedule_item_fk_proband_fk ON notification (visit_schedule_item_fk,proband_fk);
  CREATE INDEX IF NOT EXISTS notification_ecrf_status_entry_fk ON notification (ecrf_status_entry_fk);
  CREATE INDEX IF NOT EXISTS notification_ecrf_field_status_entry_fk ON notification (ecrf_field_status_entry_fk);
  CREATE INDEX IF NOT EXISTS notification_proband_status_entry_fk ON notification (proband_status_entry_fk);
  CREATE INDEX IF NOT EXISTS notification_recipient_notification_fk ON notification_recipient (notification_fk);
  CREATE INDEX IF NOT EXISTS notification_recipient_staff_fk ON notification_recipient (staff_fk);
  CREATE INDEX IF NOT EXISTS proband_contact_particulars_date_of_birth_hash ON proband_contact_particulars (date_of_birth_hash);
  CREATE INDEX IF NOT EXISTS proband_contact_particulars_alias_normalized ON proband_contact_particulars (alias_normalized);
  CREATE INDEX IF NOT EXISTS person_contact_particulars_first_name_normalized ON person_contact_particulars (first_name_normalized);
  CREATE INDEX IF NOT EXISTS person_contact_particulars_last_name_normalized ON person_contact_particulars (last_name_normalized);
  CREATE INDEX IF NOT EXISTS organisation_contact_particulars_organisation_name_normalized ON organisation_contact_particulars (organisation_name_normalized);
  CREATE INDEX IF NOT EXISTS data_table_column_user_fk_table_name_column_name ON data_table_column (user_fk,table_name,column_name);

  perform set_database_version('010901012');

end if;

if get_database_version() < '010901013' then

  ALTER TABLE INPUT_FIELD ADD COLUMN PHOTO BOOLEAN;

  ALTER TABLE INPUT_FIELD_VALUE ADD COLUMN FILE_VALUE_FK BIGINT;

  alter table INPUT_FIELD_VALUE
    add constraint INPUT_FIELD_VALUE_FILE_VALUE_FKC
    foreign key (FILE_VALUE_FK)
    references FILE;

  CREATE INDEX input_field_value_file_value_fk ON input_field_value (file_value_fk);

  create table input_field_allowed_mime_type (
    INPUT_FIELDS_FK BIGINT not null,
    ALLOWED_MIME_TYPES_FK BIGINT not null
  );

  alter table input_field_allowed_mime_type
    add constraint INPUT_FIELD_ALLOWED_MIME_TYPES_FKC
    foreign key (ALLOWED_MIME_TYPES_FK)
    references MIME_TYPE;

  alter table input_field_allowed_mime_type
    add constraint MIME_TYPE_INPUT_FIELDS_FKC
    foreign key (INPUT_FIELDS_FK)
    references INPUT_FIELD;

  perform set_database_version('010901013');

end if;

if get_database_version() < '010901014' then

  update JOB_TYPE set COMMAND_FORMAT = '{10} --task=cleanup_all --task=export_ecrf_data_vertical --task=export_ecrf_data_horizontal --task=publish_ecrf_data_sqlite --task=publish_ecrf_data_horizontal_csv --task=publish_ecrf_data_xls --task=publish_ecrf_data_files --task=cleanup_all -id={1} -auth={4} -jid={5} -tz={6} --upload --force' where NAME_L10N_KEY = 'export_ecrf_data';
  update JOB_TYPE set COMMAND_FORMAT = '{10} --task=cleanup_all --task=export_ecrf_data_vertical --task=export_ecrf_data_horizontal --task=publish_ecrf_data_sqlite --task=publish_ecrf_data_horizontal_csv --task=publish_ecrf_data_xls --task=publish_ecrf_data_files --task=cleanup_all -id={1} -auth={4} -jid={5} -tz={6} --upload --signed --force' where NAME_L10N_KEY = 'export_done_ecrf_data';
  update JOB_TYPE set COMMAND_FORMAT = '{11} --task=cleanup_all --task=export_inquiry_data_vertical --task=export_inquiry_data_horizontal --task=publish_inquiry_data_sqlite --task=publish_inquiry_data_horizontal_csv --task=publish_inquiry_data_xls --task=publish_inquiry_data_files --task=cleanup_all -id={1} -auth={4} -jid={5} -tz={6} --upload --force' where NAME_L10N_KEY = 'export_inquiry_data';

  perform set_database_version('010901014');

end if;

if get_database_version() < '010901015' then

  -- keep status-triggered mails of non-status-required types working as triggers:
  -- 'enrollment' is the only type with PROBAND_LIST_STATUS_REQUIRED (also TRIAL_REQUIRED, visit schedule items optional).
  -- trial-less mails never fired (trigger lookup is per trial) and stay as they are.
  update MASS_MAIL m set TYPE_FK = (select ID from MASS_MAIL_TYPE where NAME_L10N_KEY = 'enrollment')
    from MASS_MAIL_TYPE t
    where m.TYPE_FK = t.ID and not t.PROBAND_LIST_STATUS_REQUIRED and m.PROBAND_LIST_STATUS_FK is not null
    and m.TRIAL_FK is not null;

  create table mass_mail_proband_list_status (
    PROBAND_LIST_STATES_FK BIGINT not null,
    MASS_MAILS_FK BIGINT not null
  );

  alter table mass_mail_proband_list_status
    add constraint MASS_MAIL_PROBAND_LIST_STATES_FKC
    foreign key (PROBAND_LIST_STATES_FK)
    references PROBAND_LIST_STATUS_TYPE;

  alter table mass_mail_proband_list_status
    add constraint PROBAND_LIST_STATUS_TYPE_MASS_MAILS_FKC
    foreign key (MASS_MAILS_FK)
    references MASS_MAIL;

  insert into mass_mail_proband_list_status (PROBAND_LIST_STATES_FK, MASS_MAILS_FK)
    select PROBAND_LIST_STATUS_FK, ID from MASS_MAIL where PROBAND_LIST_STATUS_FK is not null;

  alter table MASS_MAIL drop constraint MASS_MAIL_PROBAND_LIST_STATUS_FKC;
  alter table MASS_MAIL drop column PROBAND_LIST_STATUS_FK;

  create table mass_mail_ecrf_status (
    ECRF_STATES_FK BIGINT not null,
    MASS_MAILS_FK BIGINT not null
  );

  alter table mass_mail_ecrf_status
    add constraint MASS_MAIL_ECRF_STATES_FKC
    foreign key (ECRF_STATES_FK)
    references ecrf_status_type;

  alter table mass_mail_ecrf_status
    add constraint ecrf_status_type_MASS_MAILS_FKC
    foreign key (MASS_MAILS_FK)
    references MASS_MAIL;

  insert into mass_mail_ecrf_status (ECRF_STATES_FK, MASS_MAILS_FK)
    select ECRF_STATUS_FK, ID from MASS_MAIL where ECRF_STATUS_FK is not null;

  alter table MASS_MAIL drop constraint MASS_MAIL_ECRF_STATUS_FKC;
  alter table MASS_MAIL drop column ECRF_STATUS_FK;

  perform set_database_version('010901015');

end if;

if get_database_version() < '010901016' then

  -- activity journal of a user:
  CREATE INDEX IF NOT EXISTS journal_entry_modified_user_fk_id ON journal_entry (modified_user_fk,id);

  perform set_database_version('010901016');

end if;

if get_database_version() < '010901017' then

  -- select matrix input field types:
  ALTER TABLE INPUT_FIELD ADD COLUMN MATRIX_TRANSPOSED BOOLEAN;

  ALTER TABLE INPUT_FIELD_SELECTION_SET_VALUE ADD COLUMN ROW_L10N_KEY CHARACTER VARYING(1024);
  ALTER TABLE INPUT_FIELD_SELECTION_SET_VALUE ADD COLUMN COLUMN_L10N_KEY CHARACTER VARYING(1024);

  perform set_database_version('010901017');

end if;

if get_database_version() < '010901018' then

  -- inquiry and proband list tag refs, to match the rows of setup sheets:
  alter table INQUIRY add column REF CHARACTER VARYING(1024);
  update INQUIRY set REF = left(replace(uuid_generate_v4()::text,'-',''),8);
  alter table INQUIRY alter REF set not null;

  alter table PROBAND_LIST_ENTRY_TAG add column REF CHARACTER VARYING(1024);
  update PROBAND_LIST_ENTRY_TAG set REF = left(replace(uuid_generate_v4()::text,'-',''),8);
  alter table PROBAND_LIST_ENTRY_TAG alter REF set not null;

  -- inquiry and proband list tag setup sheet import/export jobs:
  insert into JOB_TYPE 
  (id,module,name_l10n_key,description_l10n_key,command_format,visible,daily,weekly,monthly,input_file,output_file,encrypt_file,email_recipients,trial_fk)
  values (
  nextval('hibernate_sequence'), 
  'TRIAL_JOB',
  'import_inquiries',
  'import_inquiries',
  '{0} -iiq="" -id={1} -auth={4} -jid={5} -f',
  't',
  'f',
  'f',
  'f',
  't',
  'f',
  'f',
  'f',
  null
  );

  insert into JOB_TYPE 
  (id,module,name_l10n_key,description_l10n_key,command_format,visible,daily,weekly,monthly,input_file,output_file,encrypt_file,email_recipients,trial_fk)
  values (
  nextval('hibernate_sequence'), 
  'TRIAL_JOB',
  'export_inquiries',
  'export_inquiries',
  '{0} -eiq="" -id={1} -auth={4} -jid={5} -f',
  't',
  'f',
  'f',
  'f',
  'f',
  't',
  'f',
  'f',
  null
  );

  insert into JOB_TYPE 
  (id,module,name_l10n_key,description_l10n_key,command_format,visible,daily,weekly,monthly,input_file,output_file,encrypt_file,email_recipients,trial_fk)
  values (
  nextval('hibernate_sequence'), 
  'TRIAL_JOB',
  'import_proband_list_entry_tags',
  'import_proband_list_entry_tags',
  '{0} -iplet="" -id={1} -auth={4} -jid={5} -f',
  't',
  'f',
  'f',
  'f',
  't',
  'f',
  'f',
  'f',
  null
  );

  insert into JOB_TYPE 
  (id,module,name_l10n_key,description_l10n_key,command_format,visible,daily,weekly,monthly,input_file,output_file,encrypt_file,email_recipients,trial_fk)
  values (
  nextval('hibernate_sequence'), 
  'TRIAL_JOB',
  'export_proband_list_entry_tags',
  'export_proband_list_entry_tags',
  '{0} -eplet="" -id={1} -auth={4} -jid={5} -f',
  't',
  'f',
  'f',
  'f',
  'f',
  't',
  'f',
  'f',
  null
  );

  -- re-order the trial job types, so related ones are listed together (job types are listed by id):
  alter table JOB drop constraint JOB_TYPE_FKC;
  for r in select t.ID as OLD_ID from JOB_TYPE t left join (values
      ('import_ecrfs', 1),
      ('export_ecrfs', 2),
      ('import_inquiries', 3),
      ('export_inquiries', 4),
      ('import_proband_list_entry_tags', 5),
      ('export_proband_list_entry_tags', 6),
      ('import_randomization_list_codes', 7),
      ('import_ecrf_data', 8),
      ('export_ecrf_data', 9),
      ('export_done_ecrf_data', 10),
      ('export_ecrf_pdfs', 11),
      ('export_done_ecrf_pdfs', 12),
      ('validate_pending_ecrfs', 13),
      ('export_audit_trail', 14),
      ('import_inquiry_data', 15),
      ('export_inquiry_data', 16),
      ('export_inquiry_pdfs', 17),
      ('export_proband_list', 18),
      ('export_proband_status', 19),
      ('export_enrollment_log', 20),
      ('export_screening_log', 21),
      ('export_pre_screening_log', 22),
      ('export_sicl', 23),
      ('export_trial_journal', 24),
      ('export_ecrf_journal', 25),
      ('perform_inquiry_deferred_delete', 26),
      ('perform_ecrf_deferred_delete', 27),
      ('perform_ecrf_field_deferred_delete', 28)
    ) as o(NAME_L10N_KEY, POS) on o.NAME_L10N_KEY = t.NAME_L10N_KEY and t.TRIAL_FK is null
    where t.MODULE = 'TRIAL_JOB'
    order by coalesce(o.POS, 1000), t.ID loop
    with u as (update JOB_TYPE set ID = nextval('hibernate_sequence') where ID = r.OLD_ID returning ID)
      update JOB set TYPE_FK = (select ID from u) where TYPE_FK = r.OLD_ID;
  end loop;
  alter table JOB add constraint JOB_TYPE_FKC foreign key (TYPE_FK) references JOB_TYPE (ID);

  perform set_database_version('010901018');

end if;

if get_database_version() < '010901019' then

  -- localization texts of input fields, eCRF sections and inquiry categories, one row per saved revision:
  create table INPUT_FIELD_L10N_TEXT (
    ID BIGINT not null,
    BUNDLE CHARACTER VARYING(1024) not null,
    LOCALE CHARACTER VARYING(1024) not null,
    TEXT TEXT not null,
    VERSION BIGINT not null,
    MODIFIED_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE not null,
    MODIFIED_USER_FK BIGINT not null,
    primary key (ID),
    unique (BUNDLE, LOCALE, VERSION)
  );
  alter table INPUT_FIELD_L10N_TEXT
    add constraint INPUT_FIELD_L10N_TEXT_MODIFIED_USER_FKC
    foreign key (MODIFIED_USER_FK)
    references users;
  -- show the new localization tab of input fields to users who see the input field tabs:
  update USERS set VISIBLE_INPUT_FIELD_TAB_LIST = VISIBLE_INPUT_FIELD_TAB_LIST || ',inputfieldl10n'
    where VISIBLE_INPUT_FIELD_TAB_LIST is not null and VISIBLE_INPUT_FIELD_TAB_LIST <> ''
    and VISIBLE_INPUT_FIELD_TAB_LIST not like '%inputfieldl10n%';

  perform set_database_version('010901019');

end if;

if get_database_version() < '010901020' then

  -- the comments of eCRF fields, inquiries and proband list attributes are localization keys if the input field is localized:
  alter table ECRF_FIELD rename column COMMENT to COMMENT_L10N_KEY;
  alter table INQUIRY rename column COMMENT to COMMENT_L10N_KEY;
  alter table PROBAND_LIST_ENTRY_TAG rename column COMMENT to COMMENT_L10N_KEY;

  perform set_database_version('010901020');

end if;

if get_database_version() < '010901021' then

  -- eCRF and inquiry value input is switched on per trial instead of by its status; trials keep what their current status allowed:
  alter table TRIAL add column ECRF_VALUE_INPUT_ENABLED BOOLEAN;
  alter table TRIAL add column INQUIRY_VALUE_INPUT_ENABLED BOOLEAN;
  update TRIAL set ECRF_VALUE_INPUT_ENABLED = TRIAL_STATUS_TYPE.ECRF_VALUE_INPUT_ENABLED,
    INQUIRY_VALUE_INPUT_ENABLED = TRIAL_STATUS_TYPE.INQUIRY_VALUE_INPUT_ENABLED
    from TRIAL_STATUS_TYPE where TRIAL.STATUS_FK = TRIAL_STATUS_TYPE.ID;
  alter table TRIAL alter ECRF_VALUE_INPUT_ENABLED set not null;
  alter table TRIAL alter INQUIRY_VALUE_INPUT_ENABLED set not null;
  alter table TRIAL_STATUS_TYPE drop column ECRF_VALUE_INPUT_ENABLED;
  alter table TRIAL_STATUS_TYPE drop column INQUIRY_VALUE_INPUT_ENABLED;

  -- a trial can refuse to randomize a proband list entry again:
  alter table TRIAL add column RANDOMIZATION_LOCKED BOOLEAN;
  update TRIAL set RANDOMIZATION_LOCKED = 'f';
  alter table TRIAL alter RANDOMIZATION_LOCKED set not null;

  -- a proband list entry remembers it was randomized; existing ones are found by a status entry written together with
  -- the proband's "randomized and created/updated" journal entry (same modified timestamp), which is a best effort:
  alter table PROBAND_LIST_ENTRY add column RANDOMIZED BOOLEAN;
  update PROBAND_LIST_ENTRY set RANDOMIZED = 'f';
  update PROBAND_LIST_ENTRY set RANDOMIZED = 't'
    where exists (select 1 from PROBAND_LIST_STATUS_ENTRY, JOURNAL_ENTRY
      where PROBAND_LIST_STATUS_ENTRY.LIST_ENTRY_FK = PROBAND_LIST_ENTRY.ID
      and JOURNAL_ENTRY.SYSTEM_MESSAGE_CODE in ('proband_list_entry_randomized_and_created', 'proband_list_entry_randomized_and_updated')
      and JOURNAL_ENTRY.MODIFIED_TIMESTAMP = PROBAND_LIST_STATUS_ENTRY.MODIFIED_TIMESTAMP
      and JOURNAL_ENTRY.PROBAND_FK = PROBAND_LIST_ENTRY.PROBAND_FK);
  alter table PROBAND_LIST_ENTRY alter RANDOMIZED set not null;

  perform set_database_version('010901021');

end if;

if get_database_version() < '010901022' then

  -- browsers remembered after a 2FA logon from outside the trusted ip ranges (the hash of the device cookie token):
  create table TRUSTED_DEVICE (
    ID BIGINT not null,
    DEVICE_TOKEN CHARACTER VARYING(1024) not null unique,
    USER_AGENT CHARACTER VARYING(1024),
    CREATED TIMESTAMP WITHOUT TIME ZONE not null,
    CREATED_HOST CHARACTER VARYING(1024),
    LAST_USED TIMESTAMP WITHOUT TIME ZONE,
    LAST_USED_HOST CHARACTER VARYING(1024),
    PASSWORD_FK BIGINT not null,
    primary key (ID)
  );
  alter table TRUSTED_DEVICE
    add constraint TRUSTED_DEVICE_PASSWORD_FKC
    foreign key (PASSWORD_FK)
    references PASSWORD;
  CREATE INDEX trusted_device_password_fk ON trusted_device (password_fk);

  perform set_database_version('010901022');

end if;

if get_database_version() < '010901023' then

  update USERS set VISIBLE_USER_TAB_LIST = VISIBLE_USER_TAB_LIST || ',trusteddevices'
    where VISIBLE_USER_TAB_LIST is not null and VISIBLE_USER_TAB_LIST <> ''
    and VISIBLE_USER_TAB_LIST not like '%trusteddevices%';

  perform set_database_version('010901023');

end if;

if get_database_version() < '010901024' then

  -- a database whose version was stamped at 010901023 without this update still hides the Devices tab:
  update USERS set VISIBLE_USER_TAB_LIST = VISIBLE_USER_TAB_LIST || ',trusteddevices'
    where VISIBLE_USER_TAB_LIST is not null and VISIBLE_USER_TAB_LIST <> ''
    and VISIBLE_USER_TAB_LIST not like '%trusteddevices%';

  perform set_database_version('010901024');

end if;

if get_database_version() < '010901025' then

  -- hide the query result export job types (on demand and monthly) for now; set VISIBLE back to true to offer them again:
  update JOB_TYPE set VISIBLE = false where MODULE like '%\_CRITERIA\_JOB' and TRIAL_FK is null;

  perform set_database_version('010901025');

end if;

if get_database_version() < '010901026' then

  -- text length comparison operators (criteria):
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) values (nextval('hibernate_sequence'), 'LENGTH_EQ', 'LENGTH_EQ');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) values (nextval('hibernate_sequence'), 'LENGTH_NE', 'LENGTH_NE');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) values (nextval('hibernate_sequence'), 'LENGTH_GT', 'LENGTH_GT');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) values (nextval('hibernate_sequence'), 'LENGTH_GE', 'LENGTH_GE');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) values (nextval('hibernate_sequence'), 'LENGTH_LT', 'LENGTH_LT');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) values (nextval('hibernate_sequence'), 'LENGTH_LE', 'LENGTH_LE');

  -- indexes for criteria starting at a trial, inquiry, proband list attribute or selection value, status history, mass mail recipients:
  CREATE INDEX IF NOT EXISTS proband_list_entry_proband_fk ON proband_list_entry (proband_fk);
  CREATE INDEX IF NOT EXISTS proband_list_entry_trial_fk ON proband_list_entry (trial_fk);
  CREATE INDEX IF NOT EXISTS proband_list_status_entry_list_entry_fk ON proband_list_status_entry (list_entry_fk);
  CREATE INDEX IF NOT EXISTS inquiry_value_inquiry_fk ON inquiry_value (inquiry_fk);
  CREATE INDEX IF NOT EXISTS proband_list_entry_tag_value_tag_fk ON proband_list_entry_tag_value (tag_fk);
  CREATE INDEX IF NOT EXISTS input_field_value_selection_selection_values_fk ON input_field_value_selection (selection_values_fk);
  CREATE INDEX IF NOT EXISTS mass_mail_recipient_mass_mail_fk ON mass_mail_recipient (mass_mail_fk);
  CREATE INDEX IF NOT EXISTS mass_mail_recipient_proband_fk ON mass_mail_recipient (proband_fk);

  perform set_database_version('010901026');

end if;

if get_database_version() < '010901027' then

  -- reminder period per mass mail (visit schedule item reminders), null: mass_mail_visit_schedule_item_reminder_period setting:
  ALTER TABLE MASS_MAIL ADD COLUMN REMINDER_PERIOD CHARACTER VARYING(1024);
  ALTER TABLE MASS_MAIL ADD COLUMN REMINDER_PERIOD_DAYS BIGINT;

  perform set_database_version('010901027');

end if;

if get_database_version() < '010901028' then

  -- department module: version and last modification of departments (existing rows: version 0, now, no modifying user):
  ALTER TABLE DEPARTMENT ADD COLUMN VERSION BIGINT;
  ALTER TABLE DEPARTMENT ADD COLUMN MODIFIED_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE;
  ALTER TABLE DEPARTMENT ADD COLUMN MODIFIED_USER_FK BIGINT;
  UPDATE DEPARTMENT SET VERSION = 0, MODIFIED_TIMESTAMP = now();
  ALTER TABLE DEPARTMENT ALTER COLUMN VERSION SET NOT NULL;
  ALTER TABLE DEPARTMENT ALTER COLUMN MODIFIED_TIMESTAMP SET NOT NULL;
  ALTER TABLE DEPARTMENT ADD CONSTRAINT DEPARTMENT_MODIFIED_USER_FKC FOREIGN KEY (MODIFIED_USER_FK) REFERENCES users;

  -- department journal:
  ALTER TABLE JOURNAL_ENTRY ADD COLUMN DEPARTMENT_FK BIGINT;
  ALTER TABLE JOURNAL_ENTRY ADD CONSTRAINT JOURNAL_ENTRY_DEPARTMENT_FKC FOREIGN KEY (DEPARTMENT_FK) REFERENCES DEPARTMENT;
  CREATE INDEX IF NOT EXISTS journal_entry_department_fk ON journal_entry (department_fk);
  insert into JOURNAL_CATEGORY (ID, MODULE, NAME_L10N_KEY, TITLE_PRESET_L10N_KEY, COLOR, VISIBLE, NODE_STYLE_CLASS, PRESET)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOURNAL', 'general', 'general_title_preset', 'PAPAYAWHIP', true, 'ctsms-journalcategory-general', true);

  -- department jobs, and job types run every few minutes:
  ALTER TABLE JOB ADD COLUMN DEPARTMENT_FK BIGINT;
  ALTER TABLE JOB ADD CONSTRAINT JOB_DEPARTMENT_FKC FOREIGN KEY (DEPARTMENT_FK) REFERENCES DEPARTMENT;
  ALTER TABLE JOB_TYPE ADD COLUMN FREQUENT BOOLEAN NOT NULL DEFAULT false;
  ALTER TABLE JOB_TYPE ALTER COLUMN FREQUENT DROP DEFAULT;
  -- export of saved site searches (hidden like the other search result exports):
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_CRITERIA_JOB', 'export_department_criteria_result', 'export_department_criteria_result',
    '{0} -ecr="" -id={1} -jid={5}', false, false, false, false, false, false, true, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_CRITERIA_JOB', 'export_department_criteria_result_monthly', 'export_department_criteria_result_monthly',
    '{0} -ecr="" -id={1} -jid={5}', false, false, false, true, false, false, true, false, true, null);
  -- site job: the weekly duplicate detection of bulk-processor (replaces its line in the cron file of each site):
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'detect_duplicate_probands', 'detect_duplicate_probands',
    '{14} --task=cleanup_all --task=import_proband --task=create_duplicate --task=update_proband --task=cleanup_all -jid={5} --force',
    true, false, true, false, false, false, false, false, true, null);
  -- site jobs replacing the other cron lines of each site: sending mass mails every few minutes (frequent, dbtool -rfj),
  -- preparing mass mail recipients (daily), performing the deferred deletes (weekly):
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'send_mass_mails', 'send_mass_mails',
    '{0} -smm -jid={5} -l 10', true, false, false, false, true, false, false, false, false, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'prepare_mass_mail_recipients', 'prepare_mass_mail_recipients',
    '{0} -pmmr -jid={5}', true, true, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_deferred_delete_all', 'perform_deferred_delete_all',
    '{0} -pda -dlk "{15}" -jid={5} -f', true, false, true, false, false, false, false, false, true, null);
  -- site jobs for the tasks of the global cron file that take a site ({15}: the site's name key): notifications (prepare daily,
  -- send frequent), proband auto-delete (daily); and the validation of the pending eCRFs of all trials of a site (daily):
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'prepare_notifications', 'prepare_notifications',
    '{0} -pn -dlk "{15}" -jid={5}', true, true, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'send_notifications', 'send_notifications',
    '{0} -sn -dlk "{15}" -jid={5} -l 10', true, false, false, false, true, false, false, false, false, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'remove_probands', 'remove_probands',
    '{0} -rp -dlk "{15}" -jid={5} -f', true, true, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'validate_all_pending_ecrfs', 'validate_all_pending_ecrfs',
    '{0} -vpe -jid={5}', true, true, false, false, false, false, false, false, true, null);
  -- one-shot site jobs (started at once with the JWT of the user who saves them): the deferred deletes and the proband
  -- auto-delete of the site only:
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_deferred_delete_all_now', 'perform_deferred_delete_all_now',
    '{0} -pda -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_inventory_deferred_delete', 'perform_inventory_deferred_delete',
    '{0} -pdidi -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_staff_deferred_delete', 'perform_staff_deferred_delete',
    '{0} -pdsds -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_course_deferred_delete', 'perform_course_deferred_delete',
    '{0} -pdcdc -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_trial_deferred_delete', 'perform_trial_deferred_delete',
    '{0} -pdtdt -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_proband_deferred_delete', 'perform_proband_deferred_delete',
    '{0} -pdpdp -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_mass_mail_deferred_delete', 'perform_mass_mail_deferred_delete',
    '{0} -pdmmdmm -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'perform_user_deferred_delete', 'perform_user_deferred_delete',
    '{0} -pdudu -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    values (nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'remove_probands_now', 'remove_probands_now',
    '{0} -rp -dlk "{15}" -jid={5} -f', true, false, false, false, false, false, false, false, true, null);
  -- jobs get the JWT in the environment (CTSMS_JWT) instead of on the command line (-auth={4}, visible in the process list);
  -- only the job types of ctsms itself, job types added by an installation keep -auth={4} (still filled in):
  update JOB_TYPE set COMMAND_FORMAT = replace(COMMAND_FORMAT, ' -auth={4}', '') where TRIAL_FK is null and NAME_L10N_KEY in (
    'detect_duplicate_probands', 'export_audit_trail', 'export_course_criteria_result', 'export_course_criteria_result_monthly',
    'export_department_criteria_result', 'export_department_criteria_result_monthly', 'export_done_ecrf_data', 'export_done_ecrf_pdfs',
    'export_ecrf_data', 'export_ecrf_journal', 'export_ecrf_pdfs', 'export_ecrfs', 'export_enrollment_log', 'export_input_field',
    'export_input_field_criteria_result', 'export_input_field_criteria_result_monthly', 'export_inquiries', 'export_inquiry_data',
    'export_inquiry_pdfs', 'export_inventory_criteria_result', 'export_inventory_criteria_result_monthly', 'export_mass_mail_criteria_result',
    'export_mass_mail_criteria_result_monthly', 'export_pre_screening_log', 'export_proband_criteria_result', 'export_proband_criteria_result_monthly',
    'export_proband_list', 'export_proband_list_entry_tags', 'export_proband_status', 'export_screening_log', 'export_sicl',
    'export_staff_criteria_result', 'export_staff_criteria_result_monthly', 'export_trial_criteria_result', 'export_trial_criteria_result_monthly',
    'export_trial_journal', 'export_user_criteria_result', 'export_user_criteria_result_monthly', 'import_ecrf_data', 'import_ecrfs',
    'import_input_fields', 'import_inquiries', 'import_inquiry_data', 'import_proband_list_entry_tags', 'import_randomization_list_codes',
    'perform_ecrf_deferred_delete', 'perform_ecrf_field_deferred_delete', 'perform_inquiry_deferred_delete', 'validate_pending_ecrfs');

  -- department module per user, hidden for everyone:
  ALTER TABLE users ADD COLUMN ENABLE_DEPARTMENT_MODULE BOOLEAN NOT NULL DEFAULT false;
  -- site permissions: users without a site profile get "no access" (what they have without one), so their permission tab
  -- shows it selected; users inheriting the site profile group from their parent user are left as they are:
  insert into USER_PERMISSION_PROFILE (ID, PROFILE, ACTIVE, VERSION, MODIFIED_TIMESTAMP, USER_FK, MODIFIED_USER_FK)
    select nextval('hibernate_sequence'), 'DEPARTMENT_NO_ACCESS', true, 0, now(), u.ID, null from USERS u
    where not exists (select 1 from USER_PERMISSION_PROFILE p where p.USER_FK = u.ID
      and p.PROFILE in ('DEPARTMENT_ALL_DEPARTMENTS', 'DEPARTMENT_USER_DEPARTMENT', 'DEPARTMENT_IDENTITY_DEPARTMENT', 'DEPARTMENT_NO_ACCESS'))
    and coalesce(u.INHERITED_PERMISSION_PROFILE_GROUP_LIST, '') !~ '(^|,)\s*DEPARTMENT\s*(,|$)';
  ALTER TABLE users ALTER COLUMN ENABLE_DEPARTMENT_MODULE DROP DEFAULT;
  ALTER TABLE users ADD COLUMN VISIBLE_DEPARTMENT_TAB_LIST CHARACTER VARYING(1024);

  -- one table for the localization texts of input fields and of departments;
  -- the input field bundles NAMES, TITLES, COMMENTS, TEXT_PRESETS, VALIDATION_ERROR_MSGS are prefixed INPUT_FIELD_:
  ALTER TABLE INPUT_FIELD_L10N_TEXT RENAME TO L10N_TEXT;
  ALTER TABLE L10N_TEXT RENAME CONSTRAINT INPUT_FIELD_L10N_TEXT_MODIFIED_USER_FKC TO L10N_TEXT_MODIFIED_USER_FKC;
  ALTER TABLE L10N_TEXT RENAME CONSTRAINT input_field_l10n_text_pkey TO l10n_text_pkey;
  ALTER TABLE L10N_TEXT RENAME CONSTRAINT input_field_l10n_text_bundle_locale_version_key TO l10n_text_bundle_locale_version_key;
  UPDATE L10N_TEXT SET BUNDLE = 'INPUT_FIELD_' || BUNDLE WHERE BUNDLE IN ('NAMES', 'TITLES', 'COMMENTS', 'TEXT_PRESETS', 'VALIDATION_ERROR_MSGS');

  -- the settings of each Signup web app (bulk-processor), by its signup instance name (site module, signup settings tab):
  create table SIGNUP_INSTANCE (
    ID BIGINT not null,
    NAME CHARACTER VARYING(1024) not null unique,
    SETTINGS TEXT not null,
    VERSION BIGINT not null,
    MODIFIED_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE not null,
    MODIFIED_USER_FK BIGINT not null,
    primary key (ID)
  );
  alter table SIGNUP_INSTANCE
    add constraint SIGNUP_INSTANCE_MODIFIED_USER_FKC
    foreign key (MODIFIED_USER_FK)
    references USERS;

  -- criterion restrictions with arguments from the criterion property (a regex format, a bundle):
  alter table CRITERION_PROPERTY add column if not exists RESTRICTION_ARGUMENT1 CHARACTER VARYING(1024);
  alter table CRITERION_PROPERTY add column if not exists RESTRICTION_ARGUMENT2 CHARACTER VARYING(1024);
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'REGEX', 'REGEX' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'REGEX');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'IREGEX', 'IREGEX' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'IREGEX');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'MATCHING_SIGNUP_SETTINGS', 'MATCHING_SIGNUP_SETTINGS' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'MATCHING_SIGNUP_SETTINGS');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'MATCHING_LOCALIZED_TEXTS', 'MATCHING_LOCALIZED_TEXTS' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'MATCHING_LOCALIZED_TEXTS');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'MATCHING_TRIAL_ALIAS_FORMATS', 'MATCHING_TRIAL_ALIAS_FORMATS' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'MATCHING_TRIAL_ALIAS_FORMATS');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'NOT_LIKE', 'NOT_LIKE' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'NOT_LIKE');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'NOT_ILIKE', 'NOT_ILIKE' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'NOT_ILIKE');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'NOT_REGEX', 'NOT_REGEX' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'NOT_REGEX');
  insert into CRITERION_RESTRICTION (ID, RESTRICTION, NAME_L10N_KEY) select nextval('hibernate_sequence'), 'NOT_IREGEX', 'NOT_IREGEX' where not exists (select 1 from CRITERION_RESTRICTION where RESTRICTION = 'NOT_IREGEX');

  perform set_database_version('010901028');

end if;

if get_database_version() < '010901029' then

  -- country names in English, upper case (master-data countries.txt): the country autocomplete suggestions by code,
  -- the street and zip suggestions; addresses keep their country (the inland setting can list the old name too)
  update COUNTRY set COUNTRY_NAME = 'ANDORRA' where COUNTRY_CODE = 'AD';
  update COUNTRY set COUNTRY_NAME = 'UNITED ARAB EMIRATES' where COUNTRY_CODE = 'AE';
  update COUNTRY set COUNTRY_NAME = 'AFGHANISTAN' where COUNTRY_CODE = 'AF';
  update COUNTRY set COUNTRY_NAME = 'ANTIGUA AND BARBUDA' where COUNTRY_CODE = 'AG';
  update COUNTRY set COUNTRY_NAME = 'ANGUILLA' where COUNTRY_CODE = 'AI';
  update COUNTRY set COUNTRY_NAME = 'ALBANIA' where COUNTRY_CODE = 'AL';
  update COUNTRY set COUNTRY_NAME = 'ARMENIA' where COUNTRY_CODE = 'AM';
  update COUNTRY set COUNTRY_NAME = 'NETHERLANDS ANTILLES' where COUNTRY_CODE = 'AN';
  update COUNTRY set COUNTRY_NAME = 'ANGOLA' where COUNTRY_CODE = 'AO';
  update COUNTRY set COUNTRY_NAME = 'ANTARCTICA' where COUNTRY_CODE = 'AQ';
  update COUNTRY set COUNTRY_NAME = 'ARGENTINA' where COUNTRY_CODE = 'AR';
  update COUNTRY set COUNTRY_NAME = 'AMERICAN SAMOA' where COUNTRY_CODE = 'AS';
  update COUNTRY set COUNTRY_NAME = 'AUSTRIA' where COUNTRY_CODE = 'AT';
  update COUNTRY set COUNTRY_NAME = 'AUSTRALIA' where COUNTRY_CODE = 'AU';
  update COUNTRY set COUNTRY_NAME = 'ARUBA' where COUNTRY_CODE = 'AW';
  update COUNTRY set COUNTRY_NAME = 'AZERBAIJAN' where COUNTRY_CODE = 'AZ';
  update COUNTRY set COUNTRY_NAME = 'BOSNIA AND HERZEGOVINA' where COUNTRY_CODE = 'BA';
  update COUNTRY set COUNTRY_NAME = 'BARBADOS' where COUNTRY_CODE = 'BB';
  update COUNTRY set COUNTRY_NAME = 'BANGLADESH' where COUNTRY_CODE = 'BD';
  update COUNTRY set COUNTRY_NAME = 'BELGIUM' where COUNTRY_CODE = 'BE';
  update COUNTRY set COUNTRY_NAME = 'BURKINA FASO' where COUNTRY_CODE = 'BF';
  update COUNTRY set COUNTRY_NAME = 'BULGARIA' where COUNTRY_CODE = 'BG';
  update COUNTRY set COUNTRY_NAME = 'BAHRAIN' where COUNTRY_CODE = 'BH';
  update COUNTRY set COUNTRY_NAME = 'BURUNDI' where COUNTRY_CODE = 'BI';
  update COUNTRY set COUNTRY_NAME = 'BENIN' where COUNTRY_CODE = 'BJ';
  update COUNTRY set COUNTRY_NAME = 'BERMUDA' where COUNTRY_CODE = 'BM';
  update COUNTRY set COUNTRY_NAME = 'BRUNEI' where COUNTRY_CODE = 'BN';
  update COUNTRY set COUNTRY_NAME = 'BOLIVIA' where COUNTRY_CODE = 'BO';
  update COUNTRY set COUNTRY_NAME = 'BRAZIL' where COUNTRY_CODE = 'BR';
  update COUNTRY set COUNTRY_NAME = 'BAHAMAS' where COUNTRY_CODE = 'BS';
  update COUNTRY set COUNTRY_NAME = 'BHUTAN' where COUNTRY_CODE = 'BT';
  update COUNTRY set COUNTRY_NAME = 'BOUVET ISLAND' where COUNTRY_CODE = 'BV';
  update COUNTRY set COUNTRY_NAME = 'BOTSWANA' where COUNTRY_CODE = 'BW';
  update COUNTRY set COUNTRY_NAME = 'BELARUS' where COUNTRY_CODE = 'BY';
  update COUNTRY set COUNTRY_NAME = 'BELIZE' where COUNTRY_CODE = 'BZ';
  update COUNTRY set COUNTRY_NAME = 'CANADA' where COUNTRY_CODE = 'CA';
  update COUNTRY set COUNTRY_NAME = 'COCOS (KEELING) ISLANDS' where COUNTRY_CODE = 'CC';
  update COUNTRY set COUNTRY_NAME = 'DEMOCRATIC REPUBLIC OF THE CONGO' where COUNTRY_CODE = 'CD';
  update COUNTRY set COUNTRY_NAME = 'CENTRAL AFRICAN REPUBLIC' where COUNTRY_CODE = 'CF';
  update COUNTRY set COUNTRY_NAME = 'CONGO' where COUNTRY_CODE = 'CG';
  update COUNTRY set COUNTRY_NAME = 'SWITZERLAND' where COUNTRY_CODE = 'CH';
  update COUNTRY set COUNTRY_NAME = 'COTE D''IVOIRE' where COUNTRY_CODE = 'CI';
  update COUNTRY set COUNTRY_NAME = 'COOK ISLANDS' where COUNTRY_CODE = 'CK';
  update COUNTRY set COUNTRY_NAME = 'CHILE' where COUNTRY_CODE = 'CL';
  update COUNTRY set COUNTRY_NAME = 'CAMEROON' where COUNTRY_CODE = 'CM';
  update COUNTRY set COUNTRY_NAME = 'CHINA' where COUNTRY_CODE = 'CN';
  update COUNTRY set COUNTRY_NAME = 'COLOMBIA' where COUNTRY_CODE = 'CO';
  update COUNTRY set COUNTRY_NAME = 'COSTA RICA' where COUNTRY_CODE = 'CR';
  update COUNTRY set COUNTRY_NAME = 'CUBA' where COUNTRY_CODE = 'CU';
  update COUNTRY set COUNTRY_NAME = 'CAPE VERDE' where COUNTRY_CODE = 'CV';
  update COUNTRY set COUNTRY_NAME = 'CHRISTMAS ISLAND' where COUNTRY_CODE = 'CX';
  update COUNTRY set COUNTRY_NAME = 'CYPRUS' where COUNTRY_CODE = 'CY';
  update COUNTRY set COUNTRY_NAME = 'CZECHIA' where COUNTRY_CODE = 'CZ';
  update COUNTRY set COUNTRY_NAME = 'GERMANY' where COUNTRY_CODE = 'DE';
  update COUNTRY set COUNTRY_NAME = 'DJIBOUTI' where COUNTRY_CODE = 'DJ';
  update COUNTRY set COUNTRY_NAME = 'DENMARK' where COUNTRY_CODE = 'DK';
  update COUNTRY set COUNTRY_NAME = 'DOMINICA' where COUNTRY_CODE = 'DM';
  update COUNTRY set COUNTRY_NAME = 'DOMINICAN REPUBLIC' where COUNTRY_CODE = 'DO';
  update COUNTRY set COUNTRY_NAME = 'ALGERIA' where COUNTRY_CODE = 'DZ';
  update COUNTRY set COUNTRY_NAME = 'ECUADOR' where COUNTRY_CODE = 'EC';
  update COUNTRY set COUNTRY_NAME = 'ESTONIA' where COUNTRY_CODE = 'EE';
  update COUNTRY set COUNTRY_NAME = 'EGYPT' where COUNTRY_CODE = 'EG';
  update COUNTRY set COUNTRY_NAME = 'ERITREA' where COUNTRY_CODE = 'ER';
  update COUNTRY set COUNTRY_NAME = 'SPAIN' where COUNTRY_CODE = 'ES';
  update COUNTRY set COUNTRY_NAME = 'ETHIOPIA' where COUNTRY_CODE = 'ET';
  update COUNTRY set COUNTRY_NAME = 'EUROPEAN UNION' where COUNTRY_CODE = 'EU';
  update COUNTRY set COUNTRY_NAME = 'FINLAND' where COUNTRY_CODE = 'FI';
  update COUNTRY set COUNTRY_NAME = 'FIJI' where COUNTRY_CODE = 'FJ';
  update COUNTRY set COUNTRY_NAME = 'FALKLAND ISLANDS' where COUNTRY_CODE = 'FK';
  update COUNTRY set COUNTRY_NAME = 'MICRONESIA' where COUNTRY_CODE = 'FM';
  update COUNTRY set COUNTRY_NAME = 'FAROE ISLANDS' where COUNTRY_CODE = 'FO';
  update COUNTRY set COUNTRY_NAME = 'FRANCE' where COUNTRY_CODE = 'FR';
  update COUNTRY set COUNTRY_NAME = 'GABON' where COUNTRY_CODE = 'GA';
  update COUNTRY set COUNTRY_NAME = 'UNITED KINGDOM' where COUNTRY_CODE = 'GB';
  update COUNTRY set COUNTRY_NAME = 'GRENADA' where COUNTRY_CODE = 'GD';
  update COUNTRY set COUNTRY_NAME = 'GEORGIA' where COUNTRY_CODE = 'GE';
  update COUNTRY set COUNTRY_NAME = 'GHANA' where COUNTRY_CODE = 'GH';
  update COUNTRY set COUNTRY_NAME = 'GIBRALTAR' where COUNTRY_CODE = 'GI';
  update COUNTRY set COUNTRY_NAME = 'GREENLAND' where COUNTRY_CODE = 'GL';
  update COUNTRY set COUNTRY_NAME = 'GAMBIA' where COUNTRY_CODE = 'GM';
  update COUNTRY set COUNTRY_NAME = 'GUINEA' where COUNTRY_CODE = 'GN';
  update COUNTRY set COUNTRY_NAME = 'EQUATORIAL GUINEA' where COUNTRY_CODE = 'GQ';
  update COUNTRY set COUNTRY_NAME = 'GREECE' where COUNTRY_CODE = 'GR';
  update COUNTRY set COUNTRY_NAME = 'SOUTH GEORGIA AND SOUTH SANDWICH ISLANDS' where COUNTRY_CODE = 'GS';
  update COUNTRY set COUNTRY_NAME = 'GUATEMALA' where COUNTRY_CODE = 'GT';
  update COUNTRY set COUNTRY_NAME = 'GUAM' where COUNTRY_CODE = 'GU';
  update COUNTRY set COUNTRY_NAME = 'GUINEA-BISSAU' where COUNTRY_CODE = 'GW';
  update COUNTRY set COUNTRY_NAME = 'GUYANA' where COUNTRY_CODE = 'GY';
  update COUNTRY set COUNTRY_NAME = 'HONG KONG' where COUNTRY_CODE = 'HK';
  update COUNTRY set COUNTRY_NAME = 'HEARD AND MCDONALD ISLANDS' where COUNTRY_CODE = 'HM';
  update COUNTRY set COUNTRY_NAME = 'HONDURAS' where COUNTRY_CODE = 'HN';
  update COUNTRY set COUNTRY_NAME = 'CROATIA' where COUNTRY_CODE = 'HR';
  update COUNTRY set COUNTRY_NAME = 'HAITI' where COUNTRY_CODE = 'HT';
  update COUNTRY set COUNTRY_NAME = 'HUNGARY' where COUNTRY_CODE = 'HU';
  update COUNTRY set COUNTRY_NAME = 'INDONESIA' where COUNTRY_CODE = 'ID';
  update COUNTRY set COUNTRY_NAME = 'IRELAND' where COUNTRY_CODE = 'IE';
  update COUNTRY set COUNTRY_NAME = 'ISRAEL' where COUNTRY_CODE = 'IL';
  update COUNTRY set COUNTRY_NAME = 'INDIA' where COUNTRY_CODE = 'IN';
  update COUNTRY set COUNTRY_NAME = 'BRITISH INDIAN OCEAN TERRITORY' where COUNTRY_CODE = 'IO';
  update COUNTRY set COUNTRY_NAME = 'IRAQ' where COUNTRY_CODE = 'IQ';
  update COUNTRY set COUNTRY_NAME = 'IRAN' where COUNTRY_CODE = 'IR';
  update COUNTRY set COUNTRY_NAME = 'ICELAND' where COUNTRY_CODE = 'IS';
  update COUNTRY set COUNTRY_NAME = 'ITALY' where COUNTRY_CODE = 'IT';
  update COUNTRY set COUNTRY_NAME = 'JAMAICA' where COUNTRY_CODE = 'JM';
  update COUNTRY set COUNTRY_NAME = 'JORDAN' where COUNTRY_CODE = 'JO';
  update COUNTRY set COUNTRY_NAME = 'JAPAN' where COUNTRY_CODE = 'JP';
  update COUNTRY set COUNTRY_NAME = 'KENYA' where COUNTRY_CODE = 'KE';
  update COUNTRY set COUNTRY_NAME = 'KYRGYZSTAN' where COUNTRY_CODE = 'KG';
  update COUNTRY set COUNTRY_NAME = 'CAMBODIA' where COUNTRY_CODE = 'KH';
  update COUNTRY set COUNTRY_NAME = 'KIRIBATI' where COUNTRY_CODE = 'KI';
  update COUNTRY set COUNTRY_NAME = 'COMOROS' where COUNTRY_CODE = 'KM';
  update COUNTRY set COUNTRY_NAME = 'SAINT KITTS AND NEVIS' where COUNTRY_CODE = 'KN';
  update COUNTRY set COUNTRY_NAME = 'NORTH KOREA' where COUNTRY_CODE = 'KP';
  update COUNTRY set COUNTRY_NAME = 'SOUTH KOREA' where COUNTRY_CODE = 'KR';
  update COUNTRY set COUNTRY_NAME = 'KUWAIT' where COUNTRY_CODE = 'KW';
  update COUNTRY set COUNTRY_NAME = 'CAYMAN ISLANDS' where COUNTRY_CODE = 'KY';
  update COUNTRY set COUNTRY_NAME = 'KAZAKHSTAN' where COUNTRY_CODE = 'KZ';
  update COUNTRY set COUNTRY_NAME = 'LAOS' where COUNTRY_CODE = 'LA';
  update COUNTRY set COUNTRY_NAME = 'LEBANON' where COUNTRY_CODE = 'LB';
  update COUNTRY set COUNTRY_NAME = 'SAINT LUCIA' where COUNTRY_CODE = 'LC';
  update COUNTRY set COUNTRY_NAME = 'LIECHTENSTEIN' where COUNTRY_CODE = 'LI';
  update COUNTRY set COUNTRY_NAME = 'SRI LANKA' where COUNTRY_CODE = 'LK';
  update COUNTRY set COUNTRY_NAME = 'LIBERIA' where COUNTRY_CODE = 'LR';
  update COUNTRY set COUNTRY_NAME = 'LESOTHO' where COUNTRY_CODE = 'LS';
  update COUNTRY set COUNTRY_NAME = 'LITHUANIA' where COUNTRY_CODE = 'LT';
  update COUNTRY set COUNTRY_NAME = 'LUXEMBOURG' where COUNTRY_CODE = 'LU';
  update COUNTRY set COUNTRY_NAME = 'LATVIA' where COUNTRY_CODE = 'LV';
  update COUNTRY set COUNTRY_NAME = 'LIBYA' where COUNTRY_CODE = 'LY';
  update COUNTRY set COUNTRY_NAME = 'MOROCCO' where COUNTRY_CODE = 'MA';
  update COUNTRY set COUNTRY_NAME = 'MOLDOVA' where COUNTRY_CODE = 'MD';
  update COUNTRY set COUNTRY_NAME = 'MONTENEGRO' where COUNTRY_CODE = 'ME';
  update COUNTRY set COUNTRY_NAME = 'MADAGASCAR' where COUNTRY_CODE = 'MG';
  update COUNTRY set COUNTRY_NAME = 'MARSHALL ISLANDS' where COUNTRY_CODE = 'MH';
  update COUNTRY set COUNTRY_NAME = 'NORTH MACEDONIA' where COUNTRY_CODE = 'MK';
  update COUNTRY set COUNTRY_NAME = 'MALI' where COUNTRY_CODE = 'ML';
  update COUNTRY set COUNTRY_NAME = 'MYANMAR' where COUNTRY_CODE = 'MM';
  update COUNTRY set COUNTRY_NAME = 'MONGOLIA' where COUNTRY_CODE = 'MN';
  update COUNTRY set COUNTRY_NAME = 'MACAO' where COUNTRY_CODE = 'MO';
  update COUNTRY set COUNTRY_NAME = 'NORTHERN MARIANA ISLANDS' where COUNTRY_CODE = 'MP';
  update COUNTRY set COUNTRY_NAME = 'MAURITANIA' where COUNTRY_CODE = 'MR';
  update COUNTRY set COUNTRY_NAME = 'MONTSERRAT' where COUNTRY_CODE = 'MS';
  update COUNTRY set COUNTRY_NAME = 'MALTA' where COUNTRY_CODE = 'MT';
  update COUNTRY set COUNTRY_NAME = 'MAURITIUS' where COUNTRY_CODE = 'MU';
  update COUNTRY set COUNTRY_NAME = 'MALDIVES' where COUNTRY_CODE = 'MV';
  update COUNTRY set COUNTRY_NAME = 'MALAWI' where COUNTRY_CODE = 'MW';
  update COUNTRY set COUNTRY_NAME = 'MEXICO' where COUNTRY_CODE = 'MX';
  update COUNTRY set COUNTRY_NAME = 'MALAYSIA' where COUNTRY_CODE = 'MY';
  update COUNTRY set COUNTRY_NAME = 'MOZAMBIQUE' where COUNTRY_CODE = 'MZ';
  update COUNTRY set COUNTRY_NAME = 'NAMIBIA' where COUNTRY_CODE = 'NA';
  update COUNTRY set COUNTRY_NAME = 'NEW CALEDONIA' where COUNTRY_CODE = 'NC';
  update COUNTRY set COUNTRY_NAME = 'NIGER' where COUNTRY_CODE = 'NE';
  update COUNTRY set COUNTRY_NAME = 'NORFOLK ISLAND' where COUNTRY_CODE = 'NF';
  update COUNTRY set COUNTRY_NAME = 'NIGERIA' where COUNTRY_CODE = 'NG';
  update COUNTRY set COUNTRY_NAME = 'NICARAGUA' where COUNTRY_CODE = 'NI';
  update COUNTRY set COUNTRY_NAME = 'NETHERLANDS' where COUNTRY_CODE = 'NL';
  update COUNTRY set COUNTRY_NAME = 'NORWAY' where COUNTRY_CODE = 'NO';
  update COUNTRY set COUNTRY_NAME = 'NEPAL' where COUNTRY_CODE = 'NP';
  update COUNTRY set COUNTRY_NAME = 'NAURU' where COUNTRY_CODE = 'NR';
  update COUNTRY set COUNTRY_NAME = 'NIUE' where COUNTRY_CODE = 'NU';
  update COUNTRY set COUNTRY_NAME = 'NEW ZEALAND' where COUNTRY_CODE = 'NZ';
  update COUNTRY set COUNTRY_NAME = 'OMAN' where COUNTRY_CODE = 'OM';
  update COUNTRY set COUNTRY_NAME = 'PANAMA' where COUNTRY_CODE = 'PA';
  update COUNTRY set COUNTRY_NAME = 'PERU' where COUNTRY_CODE = 'PE';
  update COUNTRY set COUNTRY_NAME = 'FRENCH POLYNESIA' where COUNTRY_CODE = 'PF';
  update COUNTRY set COUNTRY_NAME = 'PAPUA NEW GUINEA' where COUNTRY_CODE = 'PG';
  update COUNTRY set COUNTRY_NAME = 'PHILIPPINES' where COUNTRY_CODE = 'PH';
  update COUNTRY set COUNTRY_NAME = 'PAKISTAN' where COUNTRY_CODE = 'PK';
  update COUNTRY set COUNTRY_NAME = 'POLAND' where COUNTRY_CODE = 'PL';
  update COUNTRY set COUNTRY_NAME = 'SAINT PIERRE AND MIQUELON' where COUNTRY_CODE = 'PM';
  update COUNTRY set COUNTRY_NAME = 'PITCAIRN ISLANDS' where COUNTRY_CODE = 'PN';
  update COUNTRY set COUNTRY_NAME = 'PALESTINE' where COUNTRY_CODE = 'PS';
  update COUNTRY set COUNTRY_NAME = 'PORTUGAL' where COUNTRY_CODE = 'PT';
  update COUNTRY set COUNTRY_NAME = 'PALAU' where COUNTRY_CODE = 'PW';
  update COUNTRY set COUNTRY_NAME = 'PARAGUAY' where COUNTRY_CODE = 'PY';
  update COUNTRY set COUNTRY_NAME = 'QATAR' where COUNTRY_CODE = 'QA';
  update COUNTRY set COUNTRY_NAME = 'COUNTRIES AND TERRITORIES NOT SPECIFIED' where COUNTRY_CODE = 'QU';
  update COUNTRY set COUNTRY_NAME = 'ROMANIA' where COUNTRY_CODE = 'RO';
  update COUNTRY set COUNTRY_NAME = 'RUSSIA' where COUNTRY_CODE = 'RU';
  update COUNTRY set COUNTRY_NAME = 'RWANDA' where COUNTRY_CODE = 'RW';
  update COUNTRY set COUNTRY_NAME = 'SAUDI ARABIA' where COUNTRY_CODE = 'SA';
  update COUNTRY set COUNTRY_NAME = 'SOLOMON ISLANDS' where COUNTRY_CODE = 'SB';
  update COUNTRY set COUNTRY_NAME = 'SEYCHELLES' where COUNTRY_CODE = 'SC';
  update COUNTRY set COUNTRY_NAME = 'SUDAN' where COUNTRY_CODE = 'SD';
  update COUNTRY set COUNTRY_NAME = 'SWEDEN' where COUNTRY_CODE = 'SE';
  update COUNTRY set COUNTRY_NAME = 'SINGAPORE' where COUNTRY_CODE = 'SG';
  update COUNTRY set COUNTRY_NAME = 'SAINT HELENA' where COUNTRY_CODE = 'SH';
  update COUNTRY set COUNTRY_NAME = 'SLOVENIA' where COUNTRY_CODE = 'SI';
  update COUNTRY set COUNTRY_NAME = 'SLOVAKIA' where COUNTRY_CODE = 'SK';
  update COUNTRY set COUNTRY_NAME = 'SIERRA LEONE' where COUNTRY_CODE = 'SL';
  update COUNTRY set COUNTRY_NAME = 'SAN MARINO' where COUNTRY_CODE = 'SM';
  update COUNTRY set COUNTRY_NAME = 'SENEGAL' where COUNTRY_CODE = 'SN';
  update COUNTRY set COUNTRY_NAME = 'SOMALIA' where COUNTRY_CODE = 'SO';
  update COUNTRY set COUNTRY_NAME = 'SURINAME' where COUNTRY_CODE = 'SR';
  update COUNTRY set COUNTRY_NAME = 'SAO TOME AND PRINCIPE' where COUNTRY_CODE = 'ST';
  update COUNTRY set COUNTRY_NAME = 'EL SALVADOR' where COUNTRY_CODE = 'SV';
  update COUNTRY set COUNTRY_NAME = 'SYRIA' where COUNTRY_CODE = 'SY';
  update COUNTRY set COUNTRY_NAME = 'ESWATINI' where COUNTRY_CODE = 'SZ';
  update COUNTRY set COUNTRY_NAME = 'TURKS AND CAICOS ISLANDS' where COUNTRY_CODE = 'TC';
  update COUNTRY set COUNTRY_NAME = 'CHAD' where COUNTRY_CODE = 'TD';
  update COUNTRY set COUNTRY_NAME = 'FRENCH SOUTHERN TERRITORIES' where COUNTRY_CODE = 'TF';
  update COUNTRY set COUNTRY_NAME = 'TOGO' where COUNTRY_CODE = 'TG';
  update COUNTRY set COUNTRY_NAME = 'THAILAND' where COUNTRY_CODE = 'TH';
  update COUNTRY set COUNTRY_NAME = 'TAJIKISTAN' where COUNTRY_CODE = 'TJ';
  update COUNTRY set COUNTRY_NAME = 'TOKELAU' where COUNTRY_CODE = 'TK';
  update COUNTRY set COUNTRY_NAME = 'TIMOR-LESTE' where COUNTRY_CODE = 'TL';
  update COUNTRY set COUNTRY_NAME = 'TURKMENISTAN' where COUNTRY_CODE = 'TM';
  update COUNTRY set COUNTRY_NAME = 'TUNISIA' where COUNTRY_CODE = 'TN';
  update COUNTRY set COUNTRY_NAME = 'TONGA' where COUNTRY_CODE = 'TO';
  update COUNTRY set COUNTRY_NAME = 'TURKIYE' where COUNTRY_CODE = 'TR';
  update COUNTRY set COUNTRY_NAME = 'TRINIDAD AND TOBAGO' where COUNTRY_CODE = 'TT';
  update COUNTRY set COUNTRY_NAME = 'TUVALU' where COUNTRY_CODE = 'TV';
  update COUNTRY set COUNTRY_NAME = 'TAIWAN' where COUNTRY_CODE = 'TW';
  update COUNTRY set COUNTRY_NAME = 'TANZANIA' where COUNTRY_CODE = 'TZ';
  update COUNTRY set COUNTRY_NAME = 'UKRAINE' where COUNTRY_CODE = 'UA';
  update COUNTRY set COUNTRY_NAME = 'UGANDA' where COUNTRY_CODE = 'UG';
  update COUNTRY set COUNTRY_NAME = 'UNITED STATES MINOR OUTLYING ISLANDS' where COUNTRY_CODE = 'UM';
  update COUNTRY set COUNTRY_NAME = 'UNITED STATES' where COUNTRY_CODE = 'US';
  update COUNTRY set COUNTRY_NAME = 'URUGUAY' where COUNTRY_CODE = 'UY';
  update COUNTRY set COUNTRY_NAME = 'UZBEKISTAN' where COUNTRY_CODE = 'UZ';
  update COUNTRY set COUNTRY_NAME = 'VATICAN CITY' where COUNTRY_CODE = 'VA';
  update COUNTRY set COUNTRY_NAME = 'SAINT VINCENT AND THE GRENADINES' where COUNTRY_CODE = 'VC';
  update COUNTRY set COUNTRY_NAME = 'VENEZUELA' where COUNTRY_CODE = 'VE';
  update COUNTRY set COUNTRY_NAME = 'BRITISH VIRGIN ISLANDS' where COUNTRY_CODE = 'VG';
  update COUNTRY set COUNTRY_NAME = 'U.S. VIRGIN ISLANDS' where COUNTRY_CODE = 'VI';
  update COUNTRY set COUNTRY_NAME = 'VIETNAM' where COUNTRY_CODE = 'VN';
  update COUNTRY set COUNTRY_NAME = 'VANUATU' where COUNTRY_CODE = 'VU';
  update COUNTRY set COUNTRY_NAME = 'WALLIS AND FUTUNA' where COUNTRY_CODE = 'WF';
  update COUNTRY set COUNTRY_NAME = 'SAMOA' where COUNTRY_CODE = 'WS';
  update COUNTRY set COUNTRY_NAME = 'CEUTA' where COUNTRY_CODE = 'XC';
  update COUNTRY set COUNTRY_NAME = 'KOSOVO' where COUNTRY_CODE = 'XK';
  update COUNTRY set COUNTRY_NAME = 'MELILLA' where COUNTRY_CODE = 'XL';
  update COUNTRY set COUNTRY_NAME = 'SERBIA' where COUNTRY_CODE = 'XS';
  update COUNTRY set COUNTRY_NAME = 'YEMEN' where COUNTRY_CODE = 'YE';
  update COUNTRY set COUNTRY_NAME = 'MAYOTTE' where COUNTRY_CODE = 'YT';
  update COUNTRY set COUNTRY_NAME = 'SOUTH AFRICA' where COUNTRY_CODE = 'ZA';
  update COUNTRY set COUNTRY_NAME = 'ZAMBIA' where COUNTRY_CODE = 'ZM';
  update COUNTRY set COUNTRY_NAME = 'ZIMBABWE' where COUNTRY_CODE = 'ZW';
  update STREET set COUNTRY_NAME = 'AUSTRIA' where COUNTRY_NAME = U&'\00D6sterreich';
  update ZIP set COUNTRY_NAME = 'AUSTRIA' where COUNTRY_NAME = U&'\00D6sterreich';

  perform set_database_version('010901029');

end if;

if get_database_version() < '010901030' then
  -- site job: detect duplicate probands once (started on the Jobs tab of a site), beside the weekly site job:
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    select nextval('hibernate_sequence'), 'DEPARTMENT_JOB', 'detect_duplicate_probands_now', 'detect_duplicate_probands_now',
    '{14} --task=cleanup_all --task=import_proband --task=create_duplicate --task=update_proband --task=cleanup_all -jid={5} --force',
    true, false, false, false, false, false, false, false, true, null
    where not exists (select 1 from JOB_TYPE where NAME_L10N_KEY = 'detect_duplicate_probands_now' and MODULE = 'DEPARTMENT_JOB');

  perform set_database_version('010901030');

end if;

if get_database_version() < '010901031' then
  -- site search permissions: users without a site search profile get "no search" (what they have without one), so their
  -- permission tab shows it selected and can be saved (the site profile group got "no access" in 010901028, the site search
  -- profile group nothing); users inheriting the site search profile group from their parent user are left as they are:
  insert into USER_PERMISSION_PROFILE (ID, PROFILE, ACTIVE, VERSION, MODIFIED_TIMESTAMP, USER_FK, MODIFIED_USER_FK)
    select nextval('hibernate_sequence'), 'DEPARTMENT_NO_SEARCH', true, 0, now(), u.ID, null from USERS u
    where not exists (select 1 from USER_PERMISSION_PROFILE p where p.USER_FK = u.ID
      and p.PROFILE in ('DEPARTMENT_MASTER_SEARCH', 'DEPARTMENT_SAVED_SEARCH', 'DEPARTMENT_NO_SEARCH'))
    and coalesce(u.INHERITED_PERMISSION_PROFILE_GROUP_LIST, '') !~ '(^|,)\s*DEPARTMENT_SEARCH\s*(,|$)';

  perform set_database_version('010901031');

end if;

if get_database_version() < '010901032' then
  -- a localization text revision may have no author, like a site: written by an upgrade script (e.g. the site names moved
  -- from the .properties files into the database) instead of a user:
  alter table L10N_TEXT alter column MODIFIED_USER_FK drop not null;

  perform set_database_version('010901032');

end if;

if get_database_version() < '010901033' then
  -- signup instance: the report of the Signup web app on the last fetched settings (version, applied or why not, the
  -- site keys of its settings.yml, its host name):
  alter table SIGNUP_INSTANCE add column REPORTED_VERSION BIGINT;
  alter table SIGNUP_INSTANCE add column REPORT_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE;
  alter table SIGNUP_INSTANCE add column REPORT_MESSAGE TEXT;
  alter table SIGNUP_INSTANCE add column REPORTED_SITE_LIST TEXT;
  alter table SIGNUP_INSTANCE add column REPORTER CHARACTER VARYING(1024);

  perform set_database_version('010901033');

end if;

if get_database_version() < '010901034' then
  -- re-order the site job types, so a one-shot job type (now) follows its periodic one (job types are listed by id);
  -- the jobs and the saved site search criteria (department.jobs.type.id) keep their job type:
  alter table JOB drop constraint JOB_TYPE_FKC;
  for r in select t.ID as OLD_ID from JOB_TYPE t left join (values
      ('detect_duplicate_probands', 1),
      ('detect_duplicate_probands_now', 2),
      ('send_mass_mails', 3),
      ('prepare_mass_mail_recipients', 4),
      ('perform_deferred_delete_all', 5),
      ('perform_deferred_delete_all_now', 6),
      ('prepare_notifications', 7),
      ('send_notifications', 8),
      ('remove_probands', 9),
      ('remove_probands_now', 10),
      ('validate_all_pending_ecrfs', 11)
    ) as o(NAME_L10N_KEY, POS) on o.NAME_L10N_KEY = t.NAME_L10N_KEY
    where t.MODULE = 'DEPARTMENT_JOB'
    order by coalesce(o.POS, 1000), t.ID loop
    with u as (update JOB_TYPE set ID = nextval('hibernate_sequence') where ID = r.OLD_ID returning ID),
      j as (update JOB set TYPE_FK = (select ID from u) where TYPE_FK = r.OLD_ID)
      update CRITERION set LONG_VALUE = (select ID from u)
        where PROPERTY_NAME_L10N_KEY = 'department.jobs.type.id' and LONG_VALUE = r.OLD_ID;
  end loop;
  alter table JOB add constraint JOB_TYPE_FKC foreign key (TYPE_FK) references JOB_TYPE (ID);

  perform set_database_version('010901034');

end if;

if get_database_version() < '010901035' then

  -- 2FA: TOTP (authenticator apps), and one-time codes sent at the logon by e-mail or SMS: the pending code of a password
  -- (token, HMAC of the code, time sent):
  update PASSWORD set OTP_TYPE = 'TOTP' where OTP_TYPE = 'GOOGLE_AUTHENTICATOR';
  alter table PASSWORD add column OTP_CODE_TOKEN CHARACTER VARYING(1024);
  alter table PASSWORD add column OTP_CODE_HASH CHARACTER VARYING(1024);
  alter table PASSWORD add column OTP_CODE_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE;

  -- SMS text of notifications whose type has an SMS template:
  alter table NOTIFICATION add column SMS_MESSAGE TEXT;

  -- e-mail recipients for the staff and user search exports, like the other search exports (not for the proband
  -- search exports, whose files would carry proband identifying data by e-mail):
  update JOB_TYPE set EMAIL_RECIPIENTS = 't' where MODULE in ('STAFF_CRITERIA_JOB', 'USER_CRITERIA_JOB');

  perform set_database_version('010901035');

end if;

if get_database_version() < '010901036' then
  -- trial job: create accounts (staff, team members, users and passwords) from a spreadsheet; the output file holds the
  -- passwords, so it is encrypted and goes to no e-mail recipients:
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    select nextval('hibernate_sequence'), 'TRIAL_JOB', 'create_accounts', 'create_accounts',
    '{16} --task=cleanup --task=create_accounts --task=cleanup -id={1} -jid={5} -tz={6} --upload --force',
    true, false, false, false, false, true, true, true, false, null
    where not exists (select 1 from JOB_TYPE where NAME_L10N_KEY = 'create_accounts' and MODULE = 'TRIAL_JOB');

  perform set_database_version('010901036');

end if;

if get_database_version() < '010901037' then
  -- notification of a user about a changed password:
  insert into NOTIFICATION_TYPE (ID, TYPE, SEND, SHOW, COLOR, NODE_STYLE_CLASS, NAME_L10N_KEY, SUBJECT_L10N_KEY, MESSAGE_TEMPLATE_L10N_KEY)
    select nextval('hibernate_sequence'), 'PASSWORD_CHANGED', true, true, 'BEIGE', 'ctsms-icon-key', 'PASSWORD_CHANGED', 'PASSWORD_CHANGED', 'PASSWORD_CHANGED'
    where not exists (select 1 from NOTIFICATION_TYPE where TYPE = 'PASSWORD_CHANGED');
  insert into SEND_DEPARTMENT_STAFF_CATEGORY (SEND_DEPARTMENT_NOTIFICATION_TYPES_FK, SEND_DEPARTMENT_STAFF_CATEGORIES_FK)
    select t.ID, c.SEND_DEPARTMENT_STAFF_CATEGORIES_FK
    from NOTIFICATION_TYPE t, NOTIFICATION_TYPE e join SEND_DEPARTMENT_STAFF_CATEGORY c on c.SEND_DEPARTMENT_NOTIFICATION_TYPES_FK = e.ID
    where t.TYPE = 'PASSWORD_CHANGED' and e.TYPE = 'EXPIRING_PASSWORD'
    and not exists (select 1 from SEND_DEPARTMENT_STAFF_CATEGORY x where x.SEND_DEPARTMENT_NOTIFICATION_TYPES_FK = t.ID);

  perform set_database_version('010901037');

end if;

if get_database_version() < '010901038' then
  -- the new Activity tab of sites, for users with a stored tab list:
  update USERS set VISIBLE_DEPARTMENT_TAB_LIST = VISIBLE_DEPARTMENT_TAB_LIST || ',departmentactivity'
    where VISIBLE_DEPARTMENT_TAB_LIST is not null and VISIBLE_DEPARTMENT_TAB_LIST <> ''
    and VISIBLE_DEPARTMENT_TAB_LIST not like '%departmentactivity%';

  -- the same for the new Activity diagrams tab of users:
  update USERS set VISIBLE_USER_TAB_LIST = VISIBLE_USER_TAB_LIST || ',useractivitydiagrams'
    where VISIBLE_USER_TAB_LIST is not null and VISIBLE_USER_TAB_LIST <> ''
    and VISIBLE_USER_TAB_LIST not like '%useractivitydiagrams%';

  perform set_database_version('010901038');

end if;

if get_database_version() < '010901039' then
  -- the job to create accounts sends the account mails itself:
  update JOB_TYPE set COMMAND_FORMAT = replace(COMMAND_FORMAT,'--task=create_accounts','--task=create_accounts --task=send_mail')
    where MODULE = 'TRIAL_JOB' and NAME_L10N_KEY = 'create_accounts'
    and COMMAND_FORMAT not like '%--task=send_mail%';

  perform set_database_version('010901039');

end if;

if get_database_version() < '010901040' then

  -- local passwords of users who log in at an OpenID provider, encrypted with a key in a cookie or claim (the hash of the key):
  create table PASSWORD_UNLOCK (
    ID BIGINT not null,
    KEY_HASH CHARACTER VARYING(1024) not null unique,
    CREATED TIMESTAMP WITHOUT TIME ZONE not null,
    LAST_USED TIMESTAMP WITHOUT TIME ZONE,
    IV BYTEA unique,
    SALT BYTEA unique,
    ENCRYPTED_PASSWORD BYTEA unique,
    PASSWORD_FK BIGINT not null,
    primary key (ID)
  );
  alter table PASSWORD_UNLOCK
    add constraint PASSWORD_UNLOCK_PASSWORD_FKC
    foreign key (PASSWORD_FK)
    references PASSWORD;
  CREATE INDEX password_unlock_password_fk ON password_unlock (password_fk);

  alter table USERS add column AUTH_PROVIDER CHARACTER VARYING(1024);
  -- LDAP1, LDAP2 -> LDAP with the providers 1, 2 (settings ldap_providers=1,2 and ldap_1_..., ldap_2_...)
  update USERS set AUTH_PROVIDER = substring(AUTH_METHOD from 5), AUTH_METHOD = 'LDAP' where AUTH_METHOD in ('LDAP1', 'LDAP2');
  update CRITERION set STRING_VALUE = 'LDAP' where PROPERTY_NAME_L10N_KEY = 'user.authMethod' and STRING_VALUE in ('LDAP1', 'LDAP2');

  perform set_database_version('010901040');

end if;

if get_database_version() < '010901041' then

  -- repeatable eCRFs: an eCRF can be entered several times per subject (and visit), each entry has a repeat index (0, 1, 2...):
  alter table ECRF add column REPEATABLE BOOLEAN;
  update ECRF set REPEATABLE = 'f';
  alter table ECRF alter REPEATABLE set not null;

  alter table ECRF_STATUS_ENTRY add column REPEAT_INDEX BIGINT;
  alter table ECRF_FIELD_VALUE add column REPEAT_INDEX BIGINT;
  alter table ECRF_FIELD_STATUS_ENTRY add column REPEAT_INDEX BIGINT;

  DROP INDEX IF EXISTS ecrf_status_entry_list_entry_fk_ecrf_fk_visit_fk;
  DROP INDEX IF EXISTS ecrf_field_value_list_entry_fk_visit_fk_ecrf_field_fk_index_version;
  DROP INDEX IF EXISTS ecrf_field_status_entry_list_entry_fk_ecrf_field_fk_index_status_fk_queue;
  CREATE INDEX IF NOT EXISTS ecrf_status_entry_list_entry_ecrf_visit_repeat ON ecrf_status_entry (list_entry_fk,ecrf_fk,visit_fk,repeat_index);
  CREATE INDEX IF NOT EXISTS ecrf_field_value_list_entry_visit_repeat_field_index_version ON ecrf_field_value (list_entry_fk,visit_fk,repeat_index,ecrf_field_fk,index,version);
  CREATE INDEX IF NOT EXISTS ecrf_field_status_entry_list_entry_visit_repeat_field_index ON ecrf_field_status_entry (list_entry_fk,visit_fk,repeat_index,ecrf_field_fk,index,status_fk,queue);

  perform set_database_version('010901041');

end if;

if get_database_version() < '010901042' then

  -- inquiries with visits: an inquiry can be assigned to visits, a subject then has one value per inquiry and visit:
  create table inquiry_visit (
    INQUIRIES_FK BIGINT not null,
    VISITS_FK BIGINT not null
  );
  alter table inquiry_visit
    add constraint INQUIRY_VISITS_FKC
    foreign key (VISITS_FK)
    references VISIT;
  alter table inquiry_visit
    add constraint VISIT_INQUIRIES_FKC
    foreign key (INQUIRIES_FK)
    references INQUIRY;
  CREATE INDEX IF NOT EXISTS inquiry_visit_inquiries_fk ON inquiry_visit (inquiries_fk);
  CREATE INDEX IF NOT EXISTS inquiry_visit_visits_fk ON inquiry_visit (visits_fk);

  alter table INQUIRY_VALUE add column VISIT_FK BIGINT;
  alter table INQUIRY_VALUE
    add constraint INQUIRY_VALUE_VISIT_FKC
    foreign key (VISIT_FK)
    references VISIT;

  DROP INDEX IF EXISTS inquiry_value_proband_fk_inquiry_fk;
  CREATE INDEX IF NOT EXISTS inquiry_value_proband_fk_inquiry_fk_visit_fk ON inquiry_value (proband_fk,inquiry_fk,visit_fk);

  perform set_database_version('010901042');

end if;

if get_database_version() < '010901043' then

  -- recruitment plan of a trial (trial diagrams):
  alter table TRIAL add column RECRUITMENT_TARGET BIGINT;
  alter table TRIAL add column RECRUITMENT_START DATE;
  alter table TRIAL add column RECRUITMENT_END DATE;

  perform set_database_version('010901043');

end if;

if get_database_version() < '010901044' then

  -- charts of eCRF field values, defined per trial and shown for each of its probands (proband eCRF charts tab):
  create table ecrf_chart (
    ID BIGINT not null,
    TITLE CHARACTER VARYING(1024) not null,
    TYPE CHARACTER VARYING(1024) not null,
    DEFINITION TEXT not null,
    POSITION BIGINT not null,
    VERSION BIGINT not null,
    MODIFIED_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE not null,
    TRIAL_FK BIGINT not null,
    MODIFIED_USER_FK BIGINT not null,
    primary key (ID)
  );
  alter table ecrf_chart
    add constraint ecrf_chart_TRIAL_FKC
    foreign key (TRIAL_FK)
    references TRIAL;
  alter table ecrf_chart
    add constraint ecrf_chart_MODIFIED_USER_FKC
    foreign key (MODIFIED_USER_FK)
    references USERS;
  create index ecrf_chart_trial_fk on ecrf_chart (trial_fk);

  -- show the new proband tab for existing users:
  update USERS set VISIBLE_PROBAND_TAB_LIST = replace(VISIBLE_PROBAND_TAB_LIST, 'probandecrfstatusentries', 'probandecrfstatusentries,probandecrfcharts')
    where VISIBLE_PROBAND_TAB_LIST like '%probandecrfstatusentries%'
    and VISIBLE_PROBAND_TAB_LIST not like '%probandecrfcharts%';

  perform set_database_version('010901044');

end if;

if get_database_version() < '010901045' then

  -- hyperlinks and files shown to all sites, also to sites created later (the site list is then ignored);
  -- existing ones keep their site lists:
  alter table HYPERLINK add column ALL_DEPARTMENTS BOOLEAN not null default false;
  alter table HYPERLINK alter ALL_DEPARTMENTS drop default;
  alter table FILE add column ALL_DEPARTMENTS BOOLEAN not null default false;
  alter table FILE alter ALL_DEPARTMENTS drop default;

  perform set_database_version('010901045');

end if;

if get_database_version() < '010901046' then

  -- the street and zip suggestions of all other countries too, like those of Austria in 010901029: the country box only offers the
  -- English names since then, so own street and zip data with the German names of the old countries.txt was no longer found:
  create temporary table COUNTRY_NAMES (OLD_NAME, NEW_NAME) on commit drop as values
    ('Andorra', 'ANDORRA'),
    ('Vereinigte Arabische Emirate', 'UNITED ARAB EMIRATES'),
    ('Afghanistan', 'AFGHANISTAN'),
    ('Antigua und Barbuda', 'ANTIGUA AND BARBUDA'),
    ('Anguilla', 'ANGUILLA'),
    ('Albanien', 'ALBANIA'),
    ('Armenien', 'ARMENIA'),
    (U&'Niederl\00E4ndische Antillen', 'NETHERLANDS ANTILLES'),
    ('Angola', 'ANGOLA'),
    ('Antarktis', 'ANTARCTICA'),
    ('Argentinien', 'ARGENTINA'),
    ('Amerikanisch-Samoa', 'AMERICAN SAMOA'),
    (U&'\00D6sterreich', 'AUSTRIA'),
    ('Australien', 'AUSTRALIA'),
    ('Aruba', 'ARUBA'),
    ('Aserbaidschan', 'AZERBAIJAN'),
    ('Bosnien und Herzogowina', 'BOSNIA AND HERZEGOVINA'),
    ('Barbados', 'BARBADOS'),
    ('Bangladesch', 'BANGLADESH'),
    ('Belgien', 'BELGIUM'),
    ('Burkina Faso', 'BURKINA FASO'),
    ('Bulgarien', 'BULGARIA'),
    ('Bahrain', 'BAHRAIN'),
    ('Burundi', 'BURUNDI'),
    ('Benin', 'BENIN'),
    ('Bermuda', 'BERMUDA'),
    ('Brunei Darussalam', 'BRUNEI'),
    ('Bolivien', 'BOLIVIA'),
    ('Brasilien', 'BRAZIL'),
    ('Bahamas', 'BAHAMAS'),
    ('Bhutan', 'BHUTAN'),
    ('Bouvetinsel', 'BOUVET ISLAND'),
    ('Botsuana', 'BOTSWANA'),
    ('Belarus', 'BELARUS'),
    ('Belize', 'BELIZE'),
    ('Kanada', 'CANADA'),
    ('Kokosinseln', 'COCOS (KEELING) ISLANDS'),
    ('Demokratische Republik Kongo', 'DEMOCRATIC REPUBLIC OF THE CONGO'),
    ('Zentralafrikanische Republik', 'CENTRAL AFRICAN REPUBLIC'),
    ('Republik Kongo', 'CONGO'),
    ('Schweiz', 'SWITZERLAND'),
    ('Cote d''Ivoire', 'COTE D''IVOIRE'),
    ('Cookinseln', 'COOK ISLANDS'),
    ('Chile', 'CHILE'),
    ('Kamerun', 'CAMEROON'),
    ('Volksrepublik China', 'CHINA'),
    ('Kolumbien', 'COLOMBIA'),
    ('Costa Rica', 'COSTA RICA'),
    ('Kuba', 'CUBA'),
    ('Kap Verde', 'CAPE VERDE'),
    ('Weihnachtsinsel', 'CHRISTMAS ISLAND'),
    ('Zypern', 'CYPRUS'),
    ('Tschechische Republik', 'CZECHIA'),
    ('Deutschland', 'GERMANY'),
    ('Dschibuti', 'DJIBOUTI'),
    (U&'D\00E4nemark', 'DENMARK'),
    ('Dominica', 'DOMINICA'),
    ('Dominikanische Republik', 'DOMINICAN REPUBLIC'),
    ('Algerien', 'ALGERIA'),
    ('Ecuador', 'ECUADOR'),
    ('Estland', 'ESTONIA'),
    (U&'\00C4gypten', 'EGYPT'),
    ('Eritrea', 'ERITREA'),
    ('Spanien', 'SPAIN'),
    (U&'\00C4thiopien', 'ETHIOPIA'),
    (U&'Europ\00E4ische Gemeinschaft', 'EUROPEAN UNION'),
    ('Finnland', 'FINLAND'),
    ('Fidschi', 'FIJI'),
    ('Falklandinseln', 'FALKLAND ISLANDS'),
    (U&'F\00F6derierte Staaten von Mikronesien', 'MICRONESIA'),
    (U&'F\00E4r\00F6er', 'FAROE ISLANDS'),
    ('Frankreich', 'FRANCE'),
    ('Gabun', 'GABON'),
    (U&'Vereinigtes K\00F6nigreich', 'UNITED KINGDOM'),
    ('Grenada', 'GRENADA'),
    ('Georgien', 'GEORGIA'),
    ('Ghana', 'GHANA'),
    ('Gibraltar', 'GIBRALTAR'),
    (U&'Gr\00F6nland', 'GREENLAND'),
    ('Gambia', 'GAMBIA'),
    ('Guinea', 'GUINEA'),
    (U&'\00C4quatorialguinea', 'EQUATORIAL GUINEA'),
    ('Griechenland', 'GREECE'),
    (U&'S\00FCdgeorgien und die S\00FCdlichen Sandwichinseln', 'SOUTH GEORGIA AND SOUTH SANDWICH ISLANDS'),
    ('Guatemala', 'GUATEMALA'),
    ('Guam', 'GUAM'),
    ('Guinea-Bissau', 'GUINEA-BISSAU'),
    ('Guyana', 'GUYANA'),
    ('Hongkong', 'HONG KONG'),
    ('Heard und die McDonaldinseln', 'HEARD AND MCDONALD ISLANDS'),
    ('Honduras', 'HONDURAS'),
    ('Kroatien', 'CROATIA'),
    ('Haiti', 'HAITI'),
    ('Ungarn', 'HUNGARY'),
    ('Indonesien', 'INDONESIA'),
    ('Irland', 'IRELAND'),
    ('Israel', 'ISRAEL'),
    ('Indien', 'INDIA'),
    ('Britisches Territorium im Indischen Ozean', 'BRITISH INDIAN OCEAN TERRITORY'),
    ('Irak', 'IRAQ'),
    ('Islamische Republik Iran', 'IRAN'),
    ('Island', 'ICELAND'),
    ('Italien', 'ITALY'),
    ('Jamaika', 'JAMAICA'),
    ('Jordanien', 'JORDAN'),
    ('Japan', 'JAPAN'),
    ('Kenia', 'KENYA'),
    ('Kirgisistan', 'KYRGYZSTAN'),
    ('Kambodscha', 'CAMBODIA'),
    ('Kiribati', 'KIRIBATI'),
    ('Komoren', 'COMOROS'),
    ('St. Kitts und Nevis', 'SAINT KITTS AND NEVIS'),
    ('Demokratische Volksrepublik Korea', 'NORTH KOREA'),
    ('Republik Korea', 'SOUTH KOREA'),
    ('Kuwait', 'KUWAIT'),
    ('Kaimaninseln', 'CAYMAN ISLANDS'),
    ('Kasachstan', 'KAZAKHSTAN'),
    ('Demokratische Volksrepublik Laos', 'LAOS'),
    ('Libanon', 'LEBANON'),
    ('St. Lucia', 'SAINT LUCIA'),
    ('Liechtenstein', 'LIECHTENSTEIN'),
    ('Sri Lanka', 'SRI LANKA'),
    ('Liberia', 'LIBERIA'),
    ('Lesotho', 'LESOTHO'),
    ('Litauen', 'LITHUANIA'),
    ('Luxemburg', 'LUXEMBOURG'),
    ('Lettland', 'LATVIA'),
    ('Libysch-Arabische Dschamahirija', 'LIBYA'),
    ('Marokko', 'MOROCCO'),
    ('Repubik Moldau', 'MOLDOVA'),
    ('Montenegro', 'MONTENEGRO'),
    ('Madagaskar', 'MADAGASCAR'),
    ('Marshallinseln', 'MARSHALL ISLANDS'),
    ('Ehemalige Jugoslawische Republik Mazedonien', 'NORTH MACEDONIA'),
    ('Mali', 'MALI'),
    ('Myanmar', 'MYANMAR'),
    ('Mongolei', 'MONGOLIA'),
    ('Macau', 'MACAO'),
    (U&'N\00F6rdliche Marianen', 'NORTHERN MARIANA ISLANDS'),
    ('Mauretanien', 'MAURITANIA'),
    ('Montserrat', 'MONTSERRAT'),
    ('Malta', 'MALTA'),
    ('Mauritius', 'MAURITIUS'),
    ('Malediven', 'MALDIVES'),
    ('Malawi', 'MALAWI'),
    ('Mexiko', 'MEXICO'),
    ('Malaysia', 'MALAYSIA'),
    ('Mosambik', 'MOZAMBIQUE'),
    ('Namibia', 'NAMIBIA'),
    ('Neukaledonien', 'NEW CALEDONIA'),
    ('Niger', 'NIGER'),
    ('Norfolkinseln', 'NORFOLK ISLAND'),
    ('Nigeria', 'NIGERIA'),
    ('Nicaragua', 'NICARAGUA'),
    ('Niederlande', 'NETHERLANDS'),
    ('Norwegen', 'NORWAY'),
    ('Nepal', 'NEPAL'),
    ('Nauru', 'NAURU'),
    ('Niueinsel', 'NIUE'),
    ('Neuseeland', 'NEW ZEALAND'),
    ('Oman', 'OMAN'),
    ('Panama', 'PANAMA'),
    ('Peru', 'PERU'),
    (U&'Franz\00F6sisch-Polynesien', 'FRENCH POLYNESIA'),
    ('Papua-Neuguinea', 'PAPUA NEW GUINEA'),
    ('Philippinen', 'PHILIPPINES'),
    ('Pakistan', 'PAKISTAN'),
    ('Polen', 'POLAND'),
    ('St. Pierre und Miquelon', 'SAINT PIERRE AND MIQUELON'),
    ('Pitcairn', 'PITCAIRN ISLANDS'),
    (U&'Besetzte pal\00E4stinensische Gebiete', 'PALESTINE'),
    ('Portugal', 'PORTUGAL'),
    ('Palau', 'PALAU'),
    ('Paraguay', 'PARAGUAY'),
    ('Katar', 'QATAR'),
    (U&'Nicht ermittelte L\00E4nder und Gebiete', 'COUNTRIES AND TERRITORIES NOT SPECIFIED'),
    (U&'Rum\00E4nien', 'ROMANIA'),
    (U&'Russische F\00F6rderation', 'RUSSIA'),
    ('Ruanda', 'RWANDA'),
    ('Saudi-Arabien', 'SAUDI ARABIA'),
    ('Salomonen', 'SOLOMON ISLANDS'),
    ('Seychellen', 'SEYCHELLES'),
    ('Sudan', 'SUDAN'),
    ('Schweden', 'SWEDEN'),
    ('Singapur', 'SINGAPORE'),
    ('St. Helena', 'SAINT HELENA'),
    ('Slowenien', 'SLOVENIA'),
    ('Slowakei', 'SLOVAKIA'),
    ('Sierra Leone', 'SIERRA LEONE'),
    ('San Marino', 'SAN MARINO'),
    ('Senegal', 'SENEGAL'),
    ('Somalia', 'SOMALIA'),
    ('Suriname', 'SURINAME'),
    (U&'Sao Tom\00E9 und Principe', 'SAO TOME AND PRINCIPE'),
    ('El Salvador', 'EL SALVADOR'),
    ('Arabische Republik Syrien', 'SYRIA'),
    ('Swasiland', 'ESWATINI'),
    ('Turks- und Caicosinseln', 'TURKS AND CAICOS ISLANDS'),
    ('Tschad', 'CHAD'),
    (U&'Franz\00F6sische S\00FCdgebiete', 'FRENCH SOUTHERN TERRITORIES'),
    ('Togo', 'TOGO'),
    ('Thailand', 'THAILAND'),
    ('Tadschikistan', 'TAJIKISTAN'),
    ('Tokelauinseln', 'TOKELAU'),
    ('Timor-Leste', 'TIMOR-LESTE'),
    ('Turkmenistan', 'TURKMENISTAN'),
    ('Tunesien', 'TUNISIA'),
    ('Tonga', 'TONGA'),
    (U&'T\00FCrkei', 'TURKIYE'),
    ('Trinidad und Tobago', 'TRINIDAD AND TOBAGO'),
    ('Tuvalu', 'TUVALU'),
    ('Taiwan', 'TAIWAN'),
    ('Vereinigte Republik Tansania', 'TANZANIA'),
    ('Ukraine', 'UKRAINE'),
    ('Uganda', 'UGANDA'),
    (U&'Kleinere amerikanische \00DCberseeinseln', 'UNITED STATES MINOR OUTLYING ISLANDS'),
    ('Vereinigte Staaten', 'UNITED STATES'),
    ('Uruguay', 'URUGUAY'),
    ('Usbekistan', 'UZBEKISTAN'),
    ('Vatikanstadt', 'VATICAN CITY'),
    ('St. Vincent und die Grenadinen', 'SAINT VINCENT AND THE GRENADINES'),
    ('Venezuela', 'VENEZUELA'),
    ('Britische Jungferninseln', 'BRITISH VIRGIN ISLANDS'),
    ('Amerikanische Jungferninsel', 'U.S. VIRGIN ISLANDS'),
    ('Vietnam', 'VIETNAM'),
    ('Vanuatu', 'VANUATU'),
    ('Wallis und Futuna', 'WALLIS AND FUTUNA'),
    ('Samoa', 'SAMOA'),
    ('Ceuta', 'CEUTA'),
    ('Kosovo', 'KOSOVO'),
    ('Melilla', 'MELILLA'),
    ('Serbien', 'SERBIA'),
    ('Jemen', 'YEMEN'),
    ('Mayotte', 'MAYOTTE'),
    (U&'S\00FCdafrika', 'SOUTH AFRICA'),
    ('Sambia', 'ZAMBIA'),
    ('Simbabwe', 'ZIMBABWE');
  update STREET set COUNTRY_NAME = NEW_NAME from COUNTRY_NAMES where COUNTRY_NAME = OLD_NAME;
  update ZIP set COUNTRY_NAME = NEW_NAME from COUNTRY_NAMES where COUNTRY_NAME = OLD_NAME;
  drop table COUNTRY_NAMES;

  perform set_database_version('010901046');

end if;

if get_database_version() < '010901047' then
  -- trial job: export the proband list forms (proband list attribute values) of every proband list entry as .pdf,
  -- like the eCRF casebook and inquiry form exports:
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK)
    select nextval('hibernate_sequence'), 'TRIAL_JOB', 'export_proband_list_entry_tag_pdfs', 'export_proband_list_entry_tag_pdfs',
    '{10} --task=cleanup_all --task=publish_probandlistentrytag_pdfs --task=cleanup_all -id={1} -jid={5} --upload --force',
    true, false, false, false, false, false, false, false, true, null
    where not exists (select 1 from JOB_TYPE where NAME_L10N_KEY = 'export_proband_list_entry_tag_pdfs' and MODULE = 'TRIAL_JOB');

  -- re-order the trial job types as a new installation lists them, so the new one follows the inquiry form export
  -- (job types are listed by id); job types added by an installation (trial_fk set) stay at the end:
  alter table JOB drop constraint JOB_TYPE_FKC;
  for r in select t.ID as OLD_ID from JOB_TYPE t left join (values
      ('import_ecrfs', 1),
      ('export_ecrfs', 2),
      ('import_inquiries', 3),
      ('export_inquiries', 4),
      ('import_proband_list_entry_tags', 5),
      ('export_proband_list_entry_tags', 6),
      ('import_randomization_list_codes', 7),
      ('import_ecrf_data', 8),
      ('create_accounts', 9),
      ('export_ecrf_data', 10),
      ('export_done_ecrf_data', 11),
      ('export_ecrf_pdfs', 12),
      ('export_done_ecrf_pdfs', 13),
      ('validate_pending_ecrfs', 14),
      ('export_audit_trail', 15),
      ('import_inquiry_data', 16),
      ('export_inquiry_data', 17),
      ('export_inquiry_pdfs', 18),
      ('export_proband_list_entry_tag_pdfs', 19),
      ('export_proband_list', 20),
      ('export_proband_status', 21),
      ('export_enrollment_log', 22),
      ('export_screening_log', 23),
      ('export_pre_screening_log', 24),
      ('export_sicl', 25),
      ('export_trial_journal', 26),
      ('export_ecrf_journal', 27),
      ('perform_inquiry_deferred_delete', 28),
      ('perform_ecrf_deferred_delete', 29),
      ('perform_ecrf_field_deferred_delete', 30)
    ) as o(NAME_L10N_KEY, POS) on o.NAME_L10N_KEY = t.NAME_L10N_KEY and t.TRIAL_FK is null
    where t.MODULE = 'TRIAL_JOB'
    order by coalesce(o.POS, 1000), t.ID loop
    with u as (update JOB_TYPE set ID = nextval('hibernate_sequence') where ID = r.OLD_ID returning ID)
      update JOB set TYPE_FK = (select ID from u) where TYPE_FK = r.OLD_ID;
  end loop;
  alter table JOB add constraint JOB_TYPE_FKC foreign key (TYPE_FK) references JOB_TYPE (ID);

  perform set_database_version('010901047');

end if;

if get_database_version() < '010901048' then
  -- job type category: the "create new job" form groups the job types by it; job types added by an
  -- installation (trial_fk set) keep no category until the installation sets one:
  alter table JOB_TYPE add column CATEGORY CHARACTER VARYING(1024);

  update JOB_TYPE set CATEGORY = 'SETUP' where TRIAL_FK is null and NAME_L10N_KEY in ('import_ecrfs', 'export_ecrfs',
    'import_inquiries', 'export_inquiries', 'import_proband_list_entry_tags', 'export_proband_list_entry_tags',
    'import_randomization_list_codes', 'export_input_field', 'import_input_fields');
  update JOB_TYPE set CATEGORY = 'DATA' where TRIAL_FK is null and NAME_L10N_KEY in ('import_ecrf_data', 'export_ecrf_data',
    'export_done_ecrf_data', 'validate_pending_ecrfs', 'import_inquiry_data', 'export_inquiry_data');
  update JOB_TYPE set CATEGORY = 'DOCUMENTS' where TRIAL_FK is null and NAME_L10N_KEY in ('export_ecrf_pdfs', 'export_done_ecrf_pdfs',
    'export_inquiry_pdfs', 'export_proband_list_entry_tag_pdfs');
  update JOB_TYPE set CATEGORY = 'REPORTS' where TRIAL_FK is null and (NAME_L10N_KEY in ('export_audit_trail', 'export_proband_list',
    'export_proband_status', 'export_enrollment_log', 'export_screening_log', 'export_pre_screening_log', 'export_sicl',
    'export_trial_journal', 'export_ecrf_journal') or MODULE like '%\_CRITERIA\_JOB');
  update JOB_TYPE set CATEGORY = 'MAIL' where TRIAL_FK is null and NAME_L10N_KEY in ('send_mass_mails', 'prepare_mass_mail_recipients',
    'prepare_notifications', 'send_notifications');
  update JOB_TYPE set CATEGORY = 'MAINTENANCE' where TRIAL_FK is null and (NAME_L10N_KEY in ('create_accounts', 'remove_probands',
    'remove_probands_now', 'detect_duplicate_probands', 'detect_duplicate_probands_now', 'validate_all_pending_ecrfs')
    or NAME_L10N_KEY like 'perform\_%deferred\_delete%');

  perform set_database_version('010901048');

end if;

if get_database_version() < '010901049' then
  -- eCRF/inquiry data exports: one job type per format (SQLite, CSV, SPSS .sav, SAS .sas, Excel, uploaded files .zip)
  -- instead of one job type writing all formats; the combined job types are hidden, existing jobs keep them:
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK, CATEGORY)
    select nextval('hibernate_sequence'), 'TRIAL_JOB', n.NAME_L10N_KEY, n.NAME_L10N_KEY, n.COMMAND_FORMAT,
    true, false, false, false, false, false, false, false, true, null, 'DATA'
    from (values
    ('export_ecrf_data_sqlite', '{10} --task=cleanup_all --task=export_ecrf_data_vertical --task=publish_ecrf_data_sqlite --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_ecrf_data_csv', '{10} --task=cleanup_all --task=export_ecrf_data_horizontal --task=publish_ecrf_data_horizontal_csv --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_ecrf_data_sav', '{10} --task=cleanup_all --task=export_ecrf_data_horizontal --task=publish_ecrf_data_sav --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_ecrf_data_sas', '{10} --task=cleanup_all --task=export_ecrf_data_horizontal --task=publish_ecrf_data_sas --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_ecrf_data_xls', '{10} --task=cleanup_all --task=export_ecrf_data_vertical --task=export_ecrf_data_horizontal --task=publish_ecrf_data_xls --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_ecrf_data_files', '{10} --task=cleanup_all --task=publish_ecrf_data_files --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_done_ecrf_data_sqlite', '{10} --task=cleanup_all --task=export_ecrf_data_vertical --task=publish_ecrf_data_sqlite --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --signed --force'),
    ('export_done_ecrf_data_csv', '{10} --task=cleanup_all --task=export_ecrf_data_horizontal --task=publish_ecrf_data_horizontal_csv --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --signed --force'),
    ('export_done_ecrf_data_sav', '{10} --task=cleanup_all --task=export_ecrf_data_horizontal --task=publish_ecrf_data_sav --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --signed --force'),
    ('export_done_ecrf_data_sas', '{10} --task=cleanup_all --task=export_ecrf_data_horizontal --task=publish_ecrf_data_sas --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --signed --force'),
    ('export_done_ecrf_data_xls', '{10} --task=cleanup_all --task=export_ecrf_data_vertical --task=export_ecrf_data_horizontal --task=publish_ecrf_data_xls --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --signed --force'),
    ('export_done_ecrf_data_files', '{10} --task=cleanup_all --task=publish_ecrf_data_files --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --signed --force'),
    ('export_inquiry_data_sqlite', '{11} --task=cleanup_all --task=export_inquiry_data_vertical --task=publish_inquiry_data_sqlite --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_inquiry_data_csv', '{11} --task=cleanup_all --task=export_inquiry_data_horizontal --task=publish_inquiry_data_horizontal_csv --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_inquiry_data_sav', '{11} --task=cleanup_all --task=export_inquiry_data_horizontal --task=publish_inquiry_data_sav --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_inquiry_data_sas', '{11} --task=cleanup_all --task=export_inquiry_data_horizontal --task=publish_inquiry_data_sas --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_inquiry_data_xls', '{11} --task=cleanup_all --task=export_inquiry_data_vertical --task=export_inquiry_data_horizontal --task=publish_inquiry_data_xls --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force'),
    ('export_inquiry_data_files', '{11} --task=cleanup_all --task=publish_inquiry_data_files --task=cleanup_all -id={1} -jid={5} -tz={6} --upload --force')
    ) as n(NAME_L10N_KEY, COMMAND_FORMAT)
    where not exists (select 1 from JOB_TYPE t where t.NAME_L10N_KEY = n.NAME_L10N_KEY and t.MODULE = 'TRIAL_JOB' and t.TRIAL_FK is null)
    order by n.NAME_L10N_KEY;
  update JOB_TYPE set VISIBLE = false where TRIAL_FK is null and MODULE = 'TRIAL_JOB'
    and NAME_L10N_KEY in ('export_ecrf_data', 'export_done_ecrf_data', 'export_inquiry_data');

  -- re-order the trial job types as a new installation lists them (job types are listed by id); the hidden combined
  -- export types and job types added by an installation (trial_fk set) go to the end:
  alter table JOB drop constraint JOB_TYPE_FKC;
  for r in select t.ID as OLD_ID from JOB_TYPE t left join (values
      ('import_ecrfs', 1),
      ('export_ecrfs', 2),
      ('import_inquiries', 3),
      ('export_inquiries', 4),
      ('import_proband_list_entry_tags', 5),
      ('export_proband_list_entry_tags', 6),
      ('import_randomization_list_codes', 7),
      ('import_ecrf_data', 8),
      ('create_accounts', 9),
      ('export_ecrf_data_sqlite', 10),
      ('export_ecrf_data_csv', 11),
      ('export_ecrf_data_sav', 12),
      ('export_ecrf_data_sas', 13),
      ('export_ecrf_data_xls', 14),
      ('export_ecrf_data_files', 15),
      ('export_done_ecrf_data_sqlite', 16),
      ('export_done_ecrf_data_csv', 17),
      ('export_done_ecrf_data_sav', 18),
      ('export_done_ecrf_data_sas', 19),
      ('export_done_ecrf_data_xls', 20),
      ('export_done_ecrf_data_files', 21),
      ('export_ecrf_pdfs', 22),
      ('export_done_ecrf_pdfs', 23),
      ('validate_pending_ecrfs', 24),
      ('export_audit_trail', 25),
      ('import_inquiry_data', 26),
      ('export_inquiry_data_sqlite', 27),
      ('export_inquiry_data_csv', 28),
      ('export_inquiry_data_sav', 29),
      ('export_inquiry_data_sas', 30),
      ('export_inquiry_data_xls', 31),
      ('export_inquiry_data_files', 32),
      ('export_inquiry_pdfs', 33),
      ('export_proband_list_entry_tag_pdfs', 34),
      ('export_proband_list', 35),
      ('export_proband_status', 36),
      ('export_enrollment_log', 37),
      ('export_screening_log', 38),
      ('export_pre_screening_log', 39),
      ('export_sicl', 40),
      ('export_trial_journal', 41),
      ('export_ecrf_journal', 42),
      ('perform_inquiry_deferred_delete', 43),
      ('perform_ecrf_deferred_delete', 44),
      ('perform_ecrf_field_deferred_delete', 45)
    ) as o(NAME_L10N_KEY, POS) on o.NAME_L10N_KEY = t.NAME_L10N_KEY and t.TRIAL_FK is null
    where t.MODULE = 'TRIAL_JOB'
    order by coalesce(o.POS, 1000), t.ID loop
    with u as (update JOB_TYPE set ID = nextval('hibernate_sequence') where ID = r.OLD_ID returning ID)
      update JOB set TYPE_FK = (select ID from u) where TYPE_FK = r.OLD_ID;
  end loop;
  alter table JOB add constraint JOB_TYPE_FKC foreign key (TYPE_FK) references JOB_TYPE (ID);

  perform set_database_version('010901049');

end if;

if get_database_version() < '010901050' then

  -- the uploaded files (.zip) export job types also need the horizontal export, which collects the files of the
  -- exported FILE values (eCRF field, list entry tag and inquiry values):
  update JOB_TYPE set COMMAND_FORMAT = replace(COMMAND_FORMAT, ' --task=publish_ecrf_data_files ',
    ' --task=export_ecrf_data_horizontal --task=publish_ecrf_data_files ')
    where TRIAL_FK is null and NAME_L10N_KEY in ('export_ecrf_data_files', 'export_done_ecrf_data_files')
    and COMMAND_FORMAT not like '%export_ecrf_data_horizontal%';
  update JOB_TYPE set COMMAND_FORMAT = replace(COMMAND_FORMAT, ' --task=publish_inquiry_data_files ',
    ' --task=export_inquiry_data_horizontal --task=publish_inquiry_data_files ')
    where TRIAL_FK is null and NAME_L10N_KEY = 'export_inquiry_data_files'
    and COMMAND_FORMAT not like '%export_inquiry_data_horizontal%';

  perform set_database_version('010901050');

end if;

if get_database_version() < '010901051' then
  -- trial job: export the randomization list(s) of proband groups or selection set values, in the layout the
  -- randomization list import reads (lists of randomization codes are not exported, their code values are blinded):
  insert into JOB_TYPE (ID, MODULE, NAME_L10N_KEY, DESCRIPTION_L10N_KEY, COMMAND_FORMAT, VISIBLE, DAILY, WEEKLY, MONTHLY, FREQUENT, INPUT_FILE, OUTPUT_FILE,
    ENCRYPT_FILE, EMAIL_RECIPIENTS, TRIAL_FK, CATEGORY)
    select nextval('hibernate_sequence'), 'TRIAL_JOB', 'export_randomization_lists', 'export_randomization_lists',
    '{0} -erl="" -id={1} -jid={5} -f',
    true, false, false, false, false, false, true, false, false, null, 'SETUP'
    where not exists (select 1 from JOB_TYPE where NAME_L10N_KEY = 'export_randomization_lists' and MODULE = 'TRIAL_JOB' and TRIAL_FK is null);

  -- re-order the trial job types as a new installation lists them, so the export follows the import (job types are
  -- listed by id); the hidden combined export types and job types added by an installation (trial_fk set) go to the end:
  alter table JOB drop constraint JOB_TYPE_FKC;
  for r in select t.ID as OLD_ID from JOB_TYPE t left join (values
      ('import_ecrfs', 1),
      ('export_ecrfs', 2),
      ('import_inquiries', 3),
      ('export_inquiries', 4),
      ('import_proband_list_entry_tags', 5),
      ('export_proband_list_entry_tags', 6),
      ('import_randomization_list_codes', 7),
      ('export_randomization_lists', 8),
      ('import_ecrf_data', 9),
      ('create_accounts', 10),
      ('export_ecrf_data_sqlite', 11),
      ('export_ecrf_data_csv', 12),
      ('export_ecrf_data_sav', 13),
      ('export_ecrf_data_sas', 14),
      ('export_ecrf_data_xls', 15),
      ('export_ecrf_data_files', 16),
      ('export_done_ecrf_data_sqlite', 17),
      ('export_done_ecrf_data_csv', 18),
      ('export_done_ecrf_data_sav', 19),
      ('export_done_ecrf_data_sas', 20),
      ('export_done_ecrf_data_xls', 21),
      ('export_done_ecrf_data_files', 22),
      ('export_ecrf_pdfs', 23),
      ('export_done_ecrf_pdfs', 24),
      ('validate_pending_ecrfs', 25),
      ('export_audit_trail', 26),
      ('import_inquiry_data', 27),
      ('export_inquiry_data_sqlite', 28),
      ('export_inquiry_data_csv', 29),
      ('export_inquiry_data_sav', 30),
      ('export_inquiry_data_sas', 31),
      ('export_inquiry_data_xls', 32),
      ('export_inquiry_data_files', 33),
      ('export_inquiry_pdfs', 34),
      ('export_proband_list_entry_tag_pdfs', 35),
      ('export_proband_list', 36),
      ('export_proband_status', 37),
      ('export_enrollment_log', 38),
      ('export_screening_log', 39),
      ('export_pre_screening_log', 40),
      ('export_sicl', 41),
      ('export_trial_journal', 42),
      ('export_ecrf_journal', 43),
      ('perform_inquiry_deferred_delete', 44),
      ('perform_ecrf_deferred_delete', 45),
      ('perform_ecrf_field_deferred_delete', 46)
    ) as o(NAME_L10N_KEY, POS) on o.NAME_L10N_KEY = t.NAME_L10N_KEY and t.TRIAL_FK is null
    where t.MODULE = 'TRIAL_JOB'
    order by coalesce(o.POS, 1000), t.ID loop
    with u as (update JOB_TYPE set ID = nextval('hibernate_sequence') where ID = r.OLD_ID returning ID)
      update JOB set TYPE_FK = (select ID from u) where TYPE_FK = r.OLD_ID;
  end loop;
  alter table JOB add constraint JOB_TYPE_FKC foreign key (TYPE_FK) references JOB_TYPE (ID);

  perform set_database_version('010901051');

end if;

if get_database_version() < '010901052' then

  -- the user's latest password, so user search criteria can filter by its logon state and 2FA (user.lastPassword):
  alter table USERS add column LAST_PASSWORD_FK BIGINT;
  alter table USERS add constraint users_LAST_PASSWORD_FKC foreign key (LAST_PASSWORD_FK) references PASSWORD;
  update USERS u set LAST_PASSWORD_FK = (select max(p.ID) from PASSWORD p where p.USER_FK = u.ID);

  perform set_database_version('010901052');

end if;

if get_database_version() < '010901053' then

  -- all decimals from REAL to DOUBLE PRECISION. The cast through text keeps the number as written: a direct cast makes 1.10000002384 of 1.1.
  if current_setting('server_version_num')::int < 120000 then
    raise exception 'PostgreSQL 12 or newer required: older versions round decimals in their text form';
  end if;
  perform set_config('extra_float_digits', '1', true); -- the shortest exact text form of a real, whatever the server default is
  alter table INPUT_FIELD_VALUE
    alter column FLOAT_VALUE type double precision using FLOAT_VALUE::text::double precision;
  alter table INPUT_FIELD
    alter column FLOAT_LOWER_LIMIT type double precision using FLOAT_LOWER_LIMIT::text::double precision,
    alter column FLOAT_UPPER_LIMIT type double precision using FLOAT_UPPER_LIMIT::text::double precision,
    alter column FLOAT_PRESET type double precision using FLOAT_PRESET::text::double precision;
  alter table CRITERION
    alter column FLOAT_VALUE type double precision using FLOAT_VALUE::text::double precision;
  alter table ECRF
    alter column CHARGE type double precision using CHARGE::text::double precision;
  alter table VISIT
    alter column REIMBURSEMENT type double precision using REIMBURSEMENT::text::double precision;
  alter table MONEY_TRANSFER
    alter column AMOUNT type double precision using AMOUNT::text::double precision;
  alter table MEDICATION
    alter column DOSE_VALUE type double precision using DOSE_VALUE::text::double precision;
  alter table MAINTENANCE_SCHEDULE_ITEM
    alter column CHARGE type double precision using CHARGE::text::double precision;

  perform set_database_version('010901053');

end if;

if get_database_version() < '010901054' then

  -- the number of decimals of a decimal input field, and the units of an input field with the unit of each value:
  alter table INPUT_FIELD add column FLOAT_PRECISION INTEGER;

  create table INPUT_FIELD_UNIT (
    ID BIGINT not null,
    VALUE CHARACTER VARYING(1024) not null,
    LOCALIZED BOOLEAN not null,
    NAME_L10N_KEY CHARACTER VARYING(1024) not null,
    PRESET BOOLEAN not null,
    POSITION BIGINT not null,
    LONG_LOWER_LIMIT BIGINT,
    LONG_UPPER_LIMIT BIGINT,
    FLOAT_LOWER_LIMIT DOUBLE PRECISION,
    FLOAT_UPPER_LIMIT DOUBLE PRECISION,
    VALIDATION_ERROR_MSG_L10N_KEY CHARACTER VARYING(1024),
    DEFERRED_DELETE BOOLEAN not null,
    DEFERRED_DELETE_REASON TEXT,
    VERSION BIGINT not null,
    MODIFIED_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE not null,
    FIELD_FK BIGINT not null,
    MODIFIED_USER_FK BIGINT not null,
    primary key (ID)
  );
  alter table INPUT_FIELD_UNIT add constraint INPUT_FIELD_UNIT_FIELD_FKC foreign key (FIELD_FK) references INPUT_FIELD;
  alter table INPUT_FIELD_UNIT add constraint INPUT_FIELD_UNIT_MODIFIED_USER_FKC foreign key (MODIFIED_USER_FK) references USERS;
  CREATE INDEX input_field_unit_field_fk ON input_field_unit (field_fk);

  alter table INPUT_FIELD_VALUE add column UNIT_FK BIGINT;
  alter table INPUT_FIELD_VALUE add constraint INPUT_FIELD_VALUE_UNIT_FKC foreign key (UNIT_FK) references INPUT_FIELD_UNIT;
  CREATE INDEX input_field_value_unit_fk ON input_field_value (unit_fk);

  -- show the new unit tab of input fields to users who see the input field tabs:
  update USERS set VISIBLE_INPUT_FIELD_TAB_LIST = VISIBLE_INPUT_FIELD_TAB_LIST || ',inputfieldunit'
    where VISIBLE_INPUT_FIELD_TAB_LIST is not null and VISIBLE_INPUT_FIELD_TAB_LIST <> ''
    and VISIBLE_INPUT_FIELD_TAB_LIST not like '%inputfieldunit%';

  perform set_database_version('010901054');

end if;

if get_database_version() < '010901055' then

  -- how the keys of a row are derived (CryptoUtil.CRYPTO_VERSION). 0: as before, every key its own PBKDF2-HMAC-SHA1
  -- derivation with one iteration. Such rows are stored again when the user logs in, or all at once by dbtool -ucv.
  alter table DEPARTMENT add column CRYPTO_VERSION BIGINT;
  update DEPARTMENT set CRYPTO_VERSION = 0;
  alter table DEPARTMENT alter CRYPTO_VERSION set not null;

  alter table KEY_PAIR add column CRYPTO_VERSION BIGINT;
  update KEY_PAIR set CRYPTO_VERSION = 0;
  alter table KEY_PAIR alter CRYPTO_VERSION set not null;

  alter table PASSWORD add column CRYPTO_VERSION BIGINT;
  update PASSWORD set CRYPTO_VERSION = 0;
  alter table PASSWORD alter CRYPTO_VERSION set not null;

  alter table PASSWORD_UNLOCK add column CRYPTO_VERSION BIGINT;
  update PASSWORD_UNLOCK set CRYPTO_VERSION = 0;
  alter table PASSWORD_UNLOCK alter CRYPTO_VERSION set not null;

  perform set_database_version('010901055');

end if;

if get_database_version() < '010901056' then

  -- a user can have several key pairs: USERS.KEY_PAIR_FK is the current one, an earlier one keeps its public key to verify
  -- the signatures made with it. New key pairs are made when a user logs in, or all at once by dbtool -ucv.
  alter table KEY_PAIR add column ALGORITHM CHARACTER VARYING(1024);
  update KEY_PAIR set ALGORITHM = 'RSA_1024';
  alter table KEY_PAIR alter ALGORITHM set not null;
  alter table KEY_PAIR add column CREATED_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE;
  alter table KEY_PAIR add column OWNER_FK BIGINT;
  -- a key pair without user was never used by a signature (there was no other reference):
  delete from KEY_PAIR where not exists (select 1 from USERS where USERS.KEY_PAIR_FK = KEY_PAIR.ID);
  update KEY_PAIR set OWNER_FK = USERS.ID from USERS where USERS.KEY_PAIR_FK = KEY_PAIR.ID;
  alter table KEY_PAIR alter OWNER_FK set not null;
  alter table KEY_PAIR add constraint KEY_PAIR_OWNER_FKC foreign key (OWNER_FK) references USERS;
  CREATE INDEX key_pair_owner_fk ON key_pair (owner_fk);
  alter table KEY_PAIR alter PRIVATE_KEY_SALT drop not null;
  alter table KEY_PAIR alter PRIVATE_KEY_IV drop not null;
  alter table KEY_PAIR alter ENCRYPTED_PRIVATE_KEY drop not null;
  alter table USERS alter KEY_PAIR_FK drop not null;

  -- the signatures so far were made with the only key pair of the signee:
  alter table SIGNATURE add column ALGORITHM CHARACTER VARYING(1024);
  update SIGNATURE set ALGORITHM = 'SHA1_WITH_RSA';
  alter table SIGNATURE alter ALGORITHM set not null;
  alter table SIGNATURE add column KEY_PAIR_FK BIGINT;
  update SIGNATURE set KEY_PAIR_FK = USERS.KEY_PAIR_FK from USERS where USERS.ID = SIGNATURE.SIGNEE_FK;
  alter table SIGNATURE alter KEY_PAIR_FK set not null;
  alter table SIGNATURE add constraint SIGNATURE_KEY_PAIR_FKC foreign key (KEY_PAIR_FK) references KEY_PAIR;
  CREATE INDEX signature_key_pair_fk ON signature (key_pair_fk);
  alter table SIGNATURE add column CONTENT_DIGEST BYTEA;
  alter table SIGNATURE add column SUBJECT_DIGEST BYTEA;
  alter table SIGNATURE add column ENCRYPTED_SUBJECT_SALT BYTEA;
  alter table SIGNATURE add column SUBJECT_SALT_IV BYTEA;

  perform set_database_version('010901056');

end if;

if get_database_version() < '010901057' then

  -- the key that signs and encrypts the JWTs of a password. A password without one gets it with its first JWT, or by
  -- dbtool -ucv, which also removes the password itself from ENCRYPTED_PASSWORD (crypto version 2).
  alter table PASSWORD add column TOKEN_KEY BYTEA;

  -- JWTs without expiry (calendar links, credential secrets) are accepted only while their row exists:
  create table AUTH_TOKEN (
    ID BIGINT not null,
    TOKEN_HASH CHARACTER VARYING(1024) not null unique,
    AUDIENCE CHARACTER VARYING(1024),
    DESCRIPTION CHARACTER VARYING(1024),
    CREATED TIMESTAMP WITHOUT TIME ZONE not null,
    LAST_USED TIMESTAMP WITHOUT TIME ZONE,
    LAST_USED_HOST CHARACTER VARYING(1024),
    PASSWORD_FK BIGINT not null,
    primary key (ID)
  );
  alter table AUTH_TOKEN
    add constraint AUTH_TOKEN_PASSWORD_FKC
    foreign key (PASSWORD_FK)
    references PASSWORD;
  CREATE INDEX auth_token_password_fk ON auth_token (password_fk);

  perform set_database_version('010901057');

end if;

if get_database_version() < '010901058' then

  -- made with a key only the password of the owner gives, and checked at the login of the owner. The private keys are
  -- encrypted with such a key too (crypto version 2). Both is done by dbtool -ucv, or when the user logs in.
  alter table KEY_PAIR add column USER_SEAL BYTEA;

  perform set_database_version('010901058');

end if;

if get_database_version() < '010901059' then

  -- the new tab of the tokens without expiry, for users with a stored tab list:
  update USERS set VISIBLE_USER_TAB_LIST = VISIBLE_USER_TAB_LIST || ',authtokens'
    where VISIBLE_USER_TAB_LIST is not null and VISIBLE_USER_TAB_LIST <> ''
    and VISIBLE_USER_TAB_LIST not like '%authtokens%';

  perform set_database_version('010901059');

end if;

if get_database_version() < '010901060' then

  -- forgot password: the pending code sent by e-mail (token, HMAC of the code, time sent)
  alter table PASSWORD add column RESET_CODE_TOKEN CHARACTER VARYING(1024);
  alter table PASSWORD add column RESET_CODE_HASH CHARACTER VARYING(1024);
  alter table PASSWORD add column RESET_CODE_TIMESTAMP TIMESTAMP WITHOUT TIME ZONE;

  perform set_database_version('010901060');

end if;

if get_database_version() < '010901061' then

  -- a password that is not the password of its user any more keeps only the value to check it and its dates: what it
  -- opened (the department password stored with it, the authenticator secret, the key stored for the department, the
  -- token key, pending codes) is removed, as a password change does it from now on. So a copy of the database does not
  -- give the department password to who finds a password a user had once.
  alter table PASSWORD alter column DEPARTMENT_PASSWORD_SALT drop not null;
  alter table PASSWORD alter column DEPARTMENT_PASSWORD_IV drop not null;
  alter table PASSWORD alter column ENCRYPTED_DEPARTMENT_PASSWORD drop not null;
  update PASSWORD set
    DEPARTMENT_PASSWORD_SALT = null, DEPARTMENT_PASSWORD_IV = null, ENCRYPTED_DEPARTMENT_PASSWORD = null,
    PASSWORD_SALT = null, PASSWORD_IV = null, ENCRYPTED_PASSWORD = null,
    OTP_SECRET_SALT = null, OTP_SECRET_IV = null, ENCRYPTED_OTP_SECRET = null,
    TOKEN_KEY = null,
    OTP_CODE_TOKEN = null, OTP_CODE_HASH = null, OTP_CODE_TIMESTAMP = null,
    RESET_CODE_TOKEN = null, RESET_CODE_HASH = null, RESET_CODE_TIMESTAMP = null
    where ID in (select PREVIOUS_PASSWORD_FK from PASSWORD where PREVIOUS_PASSWORD_FK is not null);
  -- crypto version 0: one iteration to try a password against the value to check it
  update PASSWORD set PASSWORD_HASH_SALT = null, PASSWORD_HASH = null
    where CRYPTO_VERSION = 0 and ID in (select PREVIOUS_PASSWORD_FK from PASSWORD where PREVIOUS_PASSWORD_FK is not null);

  perform set_database_version('010901061');

end if;

if get_database_version() < '010901062' then

  -- the texts edited in the web application are not only localization texts: a text can hold the settings and labels of a
  -- department (none: for all departments, as all texts so far)
  alter table L10N_TEXT rename to BUNDLE_TEXT;
  alter table BUNDLE_TEXT rename constraint L10N_TEXT_MODIFIED_USER_FKC to BUNDLE_TEXT_MODIFIED_USER_FKC;
  alter table BUNDLE_TEXT rename constraint l10n_text_pkey to bundle_text_pkey;
  alter table BUNDLE_TEXT drop constraint l10n_text_bundle_locale_version_key;
  alter table BUNDLE_TEXT add column DEPARTMENT_FK BIGINT;
  alter table BUNDLE_TEXT
    add constraint BUNDLE_TEXT_DEPARTMENT_FKC
    foreign key (DEPARTMENT_FK)
    references DEPARTMENT;
  alter table BUNDLE_TEXT add unique (BUNDLE, LOCALE, VERSION, DEPARTMENT_FK);
  -- the constraint does not compare texts without a department (null is not equal to null):
  create unique index bundle_text_bundle_locale_version on bundle_text (bundle, locale, version) where department_fk is null;
  create index bundle_text_department_fk on bundle_text (department_fk);

  -- the department a file belongs to (its files tab); table file_department has the ones it is shown to
  alter table FILE add column DEPARTMENT_FK BIGINT;
  alter table FILE
    add constraint FILE_DEPARTMENT_FKC
    foreign key (DEPARTMENT_FK)
    references DEPARTMENT;
  create index file_department_fk on file (department_fk);

  perform set_database_version('010901062');

end if;

if get_database_version() < '010901063' then

  -- the new files tab of sites, for users with a stored tab list:
  update USERS set VISIBLE_DEPARTMENT_TAB_LIST = VISIBLE_DEPARTMENT_TAB_LIST || ',departmentfiles'
    where VISIBLE_DEPARTMENT_TAB_LIST is not null and VISIBLE_DEPARTMENT_TAB_LIST <> ''
    and VISIBLE_DEPARTMENT_TAB_LIST not like '%departmentfiles%';

  -- the files of a site can have the same types as the files of a trial (a new database: dbtool -imd)
  insert into MIME_TYPE (ID, MIME_TYPE, MODULE, FILE_NAME_EXTENSIONS, NODE_STYLE_CLASS, IMAGE)
    select nextval('hibernate_sequence'), t.MIME_TYPE, 'DEPARTMENT_DOCUMENT', t.FILE_NAME_EXTENSIONS, t.NODE_STYLE_CLASS, t.IMAGE
    from MIME_TYPE t where t.MODULE = 'TRIAL_DOCUMENT'
    and not exists (select 1 from MIME_TYPE d where d.MODULE = 'DEPARTMENT_DOCUMENT' and d.MIME_TYPE = t.MIME_TYPE);

  insert into FILE_FOLDER_PRESET (ID, MODULE, LOGICAL_PATH)
    select nextval('hibernate_sequence'), 'DEPARTMENT_DOCUMENT', p.LOGICAL_PATH
    from (values ('/01 - PDF Templates/'), ('/02 - Excel Templates/'), ('/03 - Miscellaneous/')) as p (LOGICAL_PATH)
    where not exists (select 1 from FILE_FOLDER_PRESET d where d.MODULE = 'DEPARTMENT_DOCUMENT' and d.LOGICAL_PATH = p.LOGICAL_PATH);

  perform set_database_version('010901063');

end if;

if get_database_version() < '010901064' then

  -- the new settings tab of sites, for users with a stored tab list:
  update USERS set VISIBLE_DEPARTMENT_TAB_LIST = VISIBLE_DEPARTMENT_TAB_LIST || ',departmentsettings'
    where VISIBLE_DEPARTMENT_TAB_LIST is not null and VISIBLE_DEPARTMENT_TAB_LIST <> ''
    and VISIBLE_DEPARTMENT_TAB_LIST not like '%departmentsettings%';

  perform set_database_version('010901064');

end if;

if get_database_version() < '010901065' then

  -- nobody may unblind or change the setup of a trial until someone ticks the flags:
  ALTER TABLE TEAM_MEMBER ADD COLUMN UNBLIND BOOLEAN;
  UPDATE TEAM_MEMBER SET UNBLIND = 'f';
  ALTER TABLE TEAM_MEMBER ALTER COLUMN UNBLIND SET NOT NULL;

  ALTER TABLE TEAM_MEMBER ADD COLUMN SETUP BOOLEAN;
  UPDATE TEAM_MEMBER SET SETUP = 'f';
  ALTER TABLE TEAM_MEMBER ALTER COLUMN SETUP SET NOT NULL;

  perform set_database_version('010901065');

end if;

if get_database_version() < '010901066' then

  -- databases installed new did not get it:
  CREATE INDEX IF NOT EXISTS journal_entry_department_fk ON journal_entry (department_fk);

  perform set_database_version('010901066');

end if;

if get_database_version() < '010901067' then

  -- the activity journal and the activity diagrams of users are tabs of the new summaries tab, for users with a stored tab list.
  -- the summaries tab is appended unless it is in the list, each tab is kept once, at its first position:
  update USERS set VISIBLE_USER_TAB_LIST = (
      select string_agg(tabs.TAB, ',' order by tabs.POSITION) from (
        select trim(t.TAB) as TAB, min(t.POSITION) as POSITION
          from unnest(string_to_array(VISIBLE_USER_TAB_LIST || ',userassociations', ',')) with ordinality as t (TAB, POSITION)
          where trim(t.TAB) not in ('', 'useractivity', 'useractivitydiagrams')
          group by trim(t.TAB)) as tabs)
    where VISIBLE_USER_TAB_LIST ~ '(^|,) *useractivity(diagrams)? *(,|$)';

  -- the activity diagrams of sites are a tab of the summaries, their tab of its own is gone:
  update USERS set VISIBLE_DEPARTMENT_TAB_LIST = (
      select string_agg(tabs.TAB, ',' order by tabs.POSITION) from (
        select trim(t.TAB) as TAB, min(t.POSITION) as POSITION
          from unnest(string_to_array(VISIBLE_DEPARTMENT_TAB_LIST || ',departmentassociations', ',')) with ordinality as t (TAB, POSITION)
          where trim(t.TAB) not in ('', 'departmentactivity')
          group by trim(t.TAB)) as tabs)
    where VISIBLE_DEPARTMENT_TAB_LIST ~ '(^|,) *departmentactivity *(,|$)';

  perform set_database_version('010901067');

end if;

if get_database_version() < '010901068' then

  -- the index of a unique constraint cannot hold values above about 2.7 kB: the photo and the comments of subjects. The encrypted values never repeat,
  -- so the constraints were of no use. Upgraded databases lack some of them (or have those of the last two columns only), and they may have any name:
  for r in
    select i.indrelid::regclass as table_name, i.indexrelid::regclass as index_name, c.conname as constraint_name
    from (values ('proband_contact_particulars', 'encrypted_data'), ('proband_contact_particulars', 'data_iv'),
      ('proband_contact_particulars', 'encrypted_file_name'), ('proband_contact_particulars', 'file_name_iv'),
      ('proband_contact_particulars', 'encrypted_comment'),
      ('proband_contact_detail_value', 'encrypted_comment'), ('proband_contact_detail_value', 'comment_iv'),
      ('proband_status_entry', 'encrypted_comment'), ('diagnosis', 'encrypted_comment'), ('medication', 'encrypted_comment'),
      ('procedure', 'encrypted_comment'), ('money_transfer', 'encrypted_comment'),
      ('proband_list_status_entry', 'encrypted_reason'), ('proband_list_status_entry', 'reason_iv')) as t (table_name, column_name)
    join pg_attribute a on a.attrelid = to_regclass(t.table_name) and a.attname = t.column_name
    join pg_index i on i.indrelid = a.attrelid and i.indisunique and i.indnatts = 1 and i.indkey[0] = a.attnum
    left join pg_constraint c on c.conindid = i.indexrelid and c.conrelid = i.indrelid and c.contype = 'u'
  loop
    if r.constraint_name is not null then
      execute format('alter table %s drop constraint %I', r.table_name, r.constraint_name);
    else
      execute format('drop index %s', r.index_name);
    end if;
  end loop;

  perform set_database_version('010901068');

end if;

end
$$;