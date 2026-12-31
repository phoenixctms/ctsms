
    set client_min_messages = WARNING;

    alter table if exists ALPHA_ID 
       drop constraint if exists ALPHA_ID_SYSTEMATICS_FKC;

    alter table if exists ANIMAL_CONTACT_PARTICULARS 
       drop constraint if exists ANIMAL_CONTACT_PARTICULARS_CONTENT_TYPE_FKC;

    alter table if exists ASP_ATC_CODE 
       drop constraint if exists ASP_ATC_CODE_ASP_FKC;

    alter table if exists asp_ingredient 
       drop constraint if exists ASP_SUBSTANCE_ASPS_FKC;

    alter table if exists asp_ingredient 
       drop constraint if exists ASP_SUBSTANCES_FKC;

    alter table if exists AUTH_TOKEN 
       drop constraint if exists AUTH_TOKEN_PASSWORD_FKC;

    alter table if exists BANK_ACCOUNT 
       drop constraint if exists BANK_ACCOUNT_MODIFIED_USER_FKC;

    alter table if exists BANK_ACCOUNT 
       drop constraint if exists BANK_ACCOUNT_PROBAND_FKC;

    alter table if exists BUNDLE_TEXT 
       drop constraint if exists BUNDLE_TEXT_DEPARTMENT_FKC;

    alter table if exists BUNDLE_TEXT 
       drop constraint if exists BUNDLE_TEXT_MODIFIED_USER_FKC;

    alter table if exists CATEGORY_PRESET 
       drop constraint if exists CATEGORY_PRESET_DUTY_ROSTER_CALENDAR_FILTER_USER_FKC;

    alter table if exists CATEGORY_PRESET 
       drop constraint if exists CATEGORY_PRESET_INVENTORY_BOOKING_CALENDAR_FILTER_USER_FKC;

    alter table if exists COURSE 
       drop constraint if exists COURSE_CATEGORY_FKC;

    alter table if exists COURSE 
       drop constraint if exists COURSE_CV_SECTION_PRESET_FKC;

    alter table if exists COURSE 
       drop constraint if exists COURSE_DEPARTMENT_FKC;

    alter table if exists COURSE 
       drop constraint if exists COURSE_INSTITUTION_FKC;

    alter table if exists COURSE 
       drop constraint if exists COURSE_MODIFIED_USER_FKC;

    alter table if exists COURSE 
       drop constraint if exists COURSE_TRAINING_RECORD_SECTION_PRESET_FKC;

    alter table if exists COURSE 
       drop constraint if exists COURSE_TRIAL_FKC;

    alter table if exists course_participation_admin_self_registration_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_ADMIN_SELF_REGISTRATION_TRC;

    alter table if exists course_participation_admin_self_registration_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_COURSE_PARTICIPATION_STATUP;

    alter table if exists course_participation_admin_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_ADMIN_TRANSITIONS_FKC;

    alter table if exists course_participation_admin_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_COURSE_PARTICIPATION_STATUN;

    alter table if exists COURSE_PARTICIPATION_STATUS_ENTRY 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_ENTRY_CONTENT_TYPE_FKC;

    alter table if exists COURSE_PARTICIPATION_STATUS_ENTRY 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_ENTRY_COURSE_FKC;

    alter table if exists COURSE_PARTICIPATION_STATUS_ENTRY 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_ENTRY_CV_SECTION_FKC;

    alter table if exists COURSE_PARTICIPATION_STATUS_ENTRY 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_ENTRY_MODIFIED_USER_FKC;

    alter table if exists COURSE_PARTICIPATION_STATUS_ENTRY 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_ENTRY_STAFF_FKC;

    alter table if exists COURSE_PARTICIPATION_STATUS_ENTRY 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_ENTRY_STATUS_FKC;

    alter table if exists COURSE_PARTICIPATION_STATUS_ENTRY 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_ENTRY_TRAINING_RECORD_SECTION_FC;

    alter table if exists course_participation_user_self_registration_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_USER_SELF_REGISTRATION_TRAC;

    alter table if exists course_participation_user_self_registration_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_COURSE_PARTICIPATION_STATUT;

    alter table if exists course_participation_user_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_USER_TRANSITIONS_FKC;

    alter table if exists course_participation_user_transition 
       drop constraint if exists COURSE_PARTICIPATION_STATUS_TYPE_COURSE_PARTICIPATION_STATUC;

    alter table if exists course_renewal 
       drop constraint if exists COURSE_RENEWALS_FKC;

    alter table if exists course_renewal 
       drop constraint if exists COURSE_PRECEDING_COURSES_FKC;

    alter table if exists CRITERIA 
       drop constraint if exists CRITERIA_MODIFIED_USER_FKC;

    alter table if exists CRITERION 
       drop constraint if exists CRITERION_CRITERIA_FKC;

    alter table if exists CV_POSITION 
       drop constraint if exists CV_POSITION_INSTITUTION_FKC;

    alter table if exists CV_POSITION 
       drop constraint if exists CV_POSITION_MODIFIED_USER_FKC;

    alter table if exists CV_POSITION 
       drop constraint if exists CV_POSITION_SECTION_FKC;

    alter table if exists CV_POSITION 
       drop constraint if exists CV_POSITION_STAFF_FKC;

    alter table if exists DATA_TABLE_COLUMN 
       drop constraint if exists DATA_TABLE_COLUMN_USER_FKC;

    alter table if exists DEPARTMENT 
       drop constraint if exists DEPARTMENT_MODIFIED_USER_FKC;

    alter table if exists DIAGNOSIS 
       drop constraint if exists DIAGNOSIS_CODE_FKC;

    alter table if exists DIAGNOSIS 
       drop constraint if exists DIAGNOSIS_MODIFIED_USER_FKC;

    alter table if exists DIAGNOSIS 
       drop constraint if exists DIAGNOSIS_PROBAND_FKC;

    alter table if exists DUTY_ROSTER_TURN 
       drop constraint if exists DUTY_ROSTER_TURN_MODIFIED_USER_FKC;

    alter table if exists DUTY_ROSTER_TURN 
       drop constraint if exists DUTY_ROSTER_TURN_STAFF_FKC;

    alter table if exists DUTY_ROSTER_TURN 
       drop constraint if exists DUTY_ROSTER_TURN_TRIAL_FKC;

    alter table if exists DUTY_ROSTER_TURN 
       drop constraint if exists DUTY_ROSTER_TURN_VISIT_SCHEDULE_ITEM_FKC;

    alter table if exists ecrf 
       drop constraint if exists ecrf_MODIFIED_USER_FKC;

    alter table if exists ecrf 
       drop constraint if exists ecrf_PROBAND_LIST_STATUS_FKC;

    alter table if exists ecrf 
       drop constraint if exists ecrf_TRIAL_FKC;

    alter table if exists ecrf_chart 
       drop constraint if exists ecrf_chart_MODIFIED_USER_FKC;

    alter table if exists ecrf_chart 
       drop constraint if exists ecrf_chart_TRIAL_FKC;

    alter table if exists ecrf_field 
       drop constraint if exists ecrf_field_ECRF_FKC;

    alter table if exists ecrf_field 
       drop constraint if exists ecrf_field_FIELD_FKC;

    alter table if exists ecrf_field 
       drop constraint if exists ecrf_field_MODIFIED_USER_FKC;

    alter table if exists ecrf_field 
       drop constraint if exists ecrf_field_TRIAL_FKC;

    alter table if exists ecrf_field_status_entry 
       drop constraint if exists ecrf_field_status_entry_ECRF_FIELD_FKC;

    alter table if exists ecrf_field_status_entry 
       drop constraint if exists ecrf_field_status_entry_LIST_ENTRY_FKC;

    alter table if exists ecrf_field_status_entry 
       drop constraint if exists ecrf_field_status_entry_MODIFIED_USER_FKC;

    alter table if exists ecrf_field_status_entry 
       drop constraint if exists ecrf_field_status_entry_STATUS_FKC;

    alter table if exists ecrf_field_status_entry 
       drop constraint if exists ecrf_field_status_entry_VISIT_FKC;

    alter table if exists ecrf_field_status_transition 
       drop constraint if exists ecrf_field_status_type_TRANSITIONS_FKC;

    alter table if exists ecrf_field_status_transition 
       drop constraint if exists ecrf_field_status_type_E_C_R_F_FIELD_STATUS_TYPES_FKC;

    alter table if exists ecrf_field_value 
       drop constraint if exists ecrf_field_value_ECRF_FIELD_FKC;

    alter table if exists ecrf_field_value 
       drop constraint if exists ecrf_field_value_LIST_ENTRY_FKC;

    alter table if exists ecrf_field_value 
       drop constraint if exists ecrf_field_value_MODIFIED_USER_FKC;

    alter table if exists ecrf_field_value 
       drop constraint if exists ecrf_field_value_VALUE_FKC;

    alter table if exists ecrf_field_value 
       drop constraint if exists ecrf_field_value_VISIT_FKC;

    alter table if exists ecrf_group 
       drop constraint if exists PROBAND_GROUP_ECRFS_FKC;

    alter table if exists ecrf_group 
       drop constraint if exists ecrf_GROUPS_FKC;

    alter table if exists ecrf_status_entry 
       drop constraint if exists ecrf_status_entry_ECRF_FKC;

    alter table if exists ecrf_status_entry 
       drop constraint if exists ecrf_status_entry_LIST_ENTRY_FKC;

    alter table if exists ecrf_status_entry 
       drop constraint if exists ecrf_status_entry_MODIFIED_USER_FKC;

    alter table if exists ecrf_status_entry 
       drop constraint if exists ecrf_status_entry_STATUS_FKC;

    alter table if exists ecrf_status_entry 
       drop constraint if exists ecrf_status_entry_VISIT_FKC;

    alter table if exists ecrf_status_transition 
       drop constraint if exists ecrf_status_type_TRANSITIONS_FKC;

    alter table if exists ecrf_status_transition 
       drop constraint if exists ecrf_status_type_E_C_R_F_STATUS_TYPES_FKC;

    alter table if exists ecrf_status_type_action 
       drop constraint if exists ecrf_status_type_ACTIONS_FKC;

    alter table if exists ecrf_status_type_action 
       drop constraint if exists ecrf_status_action_E_C_R_F_STATUS_TYPES_FKC;

    alter table if exists ecrf_visit 
       drop constraint if exists VISIT_ECRFS_FKC;

    alter table if exists ecrf_visit 
       drop constraint if exists ecrf_VISITS_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_CONTENT_TYPE_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_COURSE_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_DEPARTMENT_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_INVENTORY_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_MASS_MAIL_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_MODIFIED_USER_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_PROBAND_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_STAFF_FKC;

    alter table if exists FILE 
       drop constraint if exists FILE_TRIAL_FKC;

    alter table if exists file_department 
       drop constraint if exists FILE_DEPARTMENTS_FKC;

    alter table if exists file_department 
       drop constraint if exists DEPARTMENT_FILES_FKC;

    alter table if exists HYPERLINK 
       drop constraint if exists HYPERLINK_CATEGORY_FKC;

    alter table if exists HYPERLINK 
       drop constraint if exists HYPERLINK_COURSE_FKC;

    alter table if exists HYPERLINK 
       drop constraint if exists HYPERLINK_INVENTORY_FKC;

    alter table if exists HYPERLINK 
       drop constraint if exists HYPERLINK_MODIFIED_USER_FKC;

    alter table if exists HYPERLINK 
       drop constraint if exists HYPERLINK_STAFF_FKC;

    alter table if exists HYPERLINK 
       drop constraint if exists HYPERLINK_TRIAL_FKC;

    alter table if exists hyperlink_department 
       drop constraint if exists HYPERLINK_DEPARTMENTS_FKC;

    alter table if exists hyperlink_department 
       drop constraint if exists DEPARTMENT_HYPERLINKS_FKC;

    alter table if exists ICD_SYST_BLOCK 
       drop constraint if exists ICD_SYST_BLOCK_ICD_SYST_FKC;

    alter table if exists ICD_SYST_CATEGORY 
       drop constraint if exists ICD_SYST_CATEGORY_ICD_SYST_FKC;

    alter table if exists ICD_SYST_MODIFIER 
       drop constraint if exists ICD_SYST_MODIFIER_ICD_SYST_CATEGORY_FKC;

    alter table if exists INPUT_FIELD 
       drop constraint if exists INPUT_FIELD_CONTENT_TYPE_FKC;

    alter table if exists INPUT_FIELD 
       drop constraint if exists INPUT_FIELD_MODIFIED_USER_FKC;

    alter table if exists input_field_allowed_mime_type 
       drop constraint if exists INPUT_FIELD_ALLOWED_MIME_TYPES_FKC;

    alter table if exists input_field_allowed_mime_type 
       drop constraint if exists MIME_TYPE_INPUT_FIELDS_FKC;

    alter table if exists INPUT_FIELD_SELECTION_SET_VALUE 
       drop constraint if exists INPUT_FIELD_SELECTION_SET_VALUE_FIELD_FKC;

    alter table if exists INPUT_FIELD_SELECTION_SET_VALUE 
       drop constraint if exists INPUT_FIELD_SELECTION_SET_VALUE_MODIFIED_USER_FKC;

    alter table if exists INPUT_FIELD_UNIT 
       drop constraint if exists INPUT_FIELD_UNIT_FIELD_FKC;

    alter table if exists INPUT_FIELD_UNIT 
       drop constraint if exists INPUT_FIELD_UNIT_MODIFIED_USER_FKC;

    alter table if exists INPUT_FIELD_VALUE 
       drop constraint if exists INPUT_FIELD_VALUE_FILE_VALUE_FKC;

    alter table if exists INPUT_FIELD_VALUE 
       drop constraint if exists INPUT_FIELD_VALUE_UNIT_FKC;

    alter table if exists input_field_value_selection 
       drop constraint if exists INPUT_FIELD_VALUE_SELECTION_VALUES_FKC;

    alter table if exists input_field_value_selection 
       drop constraint if exists INPUT_FIELD_SELECTION_SET_VALUE_INPUT_FIELD_VALUES_FKC;

    alter table if exists INQUIRY 
       drop constraint if exists INQUIRY_FIELD_FKC;

    alter table if exists INQUIRY 
       drop constraint if exists INQUIRY_MODIFIED_USER_FKC;

    alter table if exists INQUIRY 
       drop constraint if exists INQUIRY_TRIAL_FKC;

    alter table if exists INQUIRY_VALUE 
       drop constraint if exists INQUIRY_VALUE_INQUIRY_FKC;

    alter table if exists INQUIRY_VALUE 
       drop constraint if exists INQUIRY_VALUE_MODIFIED_USER_FKC;

    alter table if exists INQUIRY_VALUE 
       drop constraint if exists INQUIRY_VALUE_PROBAND_FKC;

    alter table if exists INQUIRY_VALUE 
       drop constraint if exists INQUIRY_VALUE_VALUE_FKC;

    alter table if exists INQUIRY_VALUE 
       drop constraint if exists INQUIRY_VALUE_VISIT_FKC;

    alter table if exists inquiry_visit 
       drop constraint if exists VISIT_INQUIRIES_FKC;

    alter table if exists inquiry_visit 
       drop constraint if exists INQUIRY_VISITS_FKC;

    alter table if exists INVENTORY 
       drop constraint if exists INVENTORY_CATEGORY_FKC;

    alter table if exists INVENTORY 
       drop constraint if exists INVENTORY_DEPARTMENT_FKC;

    alter table if exists INVENTORY 
       drop constraint if exists INVENTORY_MODIFIED_USER_FKC;

    alter table if exists INVENTORY 
       drop constraint if exists INVENTORY_OWNER_FKC;

    alter table if exists INVENTORY 
       drop constraint if exists INVENTORY_PARENT_FKC;

    alter table if exists INVENTORY_BOOKING 
       drop constraint if exists INVENTORY_BOOKING_COURSE_FKC;

    alter table if exists INVENTORY_BOOKING 
       drop constraint if exists INVENTORY_BOOKING_INVENTORY_FKC;

    alter table if exists INVENTORY_BOOKING 
       drop constraint if exists INVENTORY_BOOKING_MODIFIED_USER_FKC;

    alter table if exists INVENTORY_BOOKING 
       drop constraint if exists INVENTORY_BOOKING_ON_BEHALF_OF_FKC;

    alter table if exists INVENTORY_BOOKING 
       drop constraint if exists INVENTORY_BOOKING_PROBAND_FKC;

    alter table if exists INVENTORY_BOOKING 
       drop constraint if exists INVENTORY_BOOKING_TRIAL_FKC;

    alter table if exists INVENTORY_STATUS_ENTRY 
       drop constraint if exists INVENTORY_STATUS_ENTRY_ADDRESSEE_FKC;

    alter table if exists INVENTORY_STATUS_ENTRY 
       drop constraint if exists INVENTORY_STATUS_ENTRY_INVENTORY_FKC;

    alter table if exists INVENTORY_STATUS_ENTRY 
       drop constraint if exists INVENTORY_STATUS_ENTRY_MODIFIED_USER_FKC;

    alter table if exists INVENTORY_STATUS_ENTRY 
       drop constraint if exists INVENTORY_STATUS_ENTRY_ORIGINATOR_FKC;

    alter table if exists INVENTORY_STATUS_ENTRY 
       drop constraint if exists INVENTORY_STATUS_ENTRY_TYPE_FKC;

    alter table if exists INVENTORY_TAG_VALUE 
       drop constraint if exists INVENTORY_TAG_VALUE_INVENTORY_FKC;

    alter table if exists INVENTORY_TAG_VALUE 
       drop constraint if exists INVENTORY_TAG_VALUE_MODIFIED_USER_FKC;

    alter table if exists INVENTORY_TAG_VALUE 
       drop constraint if exists INVENTORY_TAG_VALUE_TAG_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_CONTENT_TYPE_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_CRITERIA_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_DEPARTMENT_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_INPUT_FIELD_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_MODIFIED_USER_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_PROBAND_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_TRIAL_FKC;

    alter table if exists JOB 
       drop constraint if exists JOB_TYPE_FKC;

    alter table if exists JOB_TYPE 
       drop constraint if exists JOB_TYPE_TRIAL_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_CATEGORY_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_COURSE_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_CRITERIA_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_DEPARTMENT_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_INPUT_FIELD_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_INVENTORY_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_MASS_MAIL_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_MODIFIED_USER_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_PROBAND_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_STAFF_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_TRIAL_FKC;

    alter table if exists JOURNAL_ENTRY 
       drop constraint if exists JOURNAL_ENTRY_USER_FKC;

    alter table if exists KEY_PAIR 
       drop constraint if exists KEY_PAIR_OWNER_FKC;

    alter table if exists LECTURER 
       drop constraint if exists LECTURER_COMPETENCE_FKC;

    alter table if exists LECTURER 
       drop constraint if exists LECTURER_COURSE_FKC;

    alter table if exists LECTURER 
       drop constraint if exists LECTURER_MODIFIED_USER_FKC;

    alter table if exists LECTURER 
       drop constraint if exists LECTURER_STAFF_FKC;

    alter table if exists MAINTENANCE_SCHEDULE_ITEM 
       drop constraint if exists MAINTENANCE_SCHEDULE_ITEM_COMPANY_CONTACT_FKC;

    alter table if exists MAINTENANCE_SCHEDULE_ITEM 
       drop constraint if exists MAINTENANCE_SCHEDULE_ITEM_INVENTORY_FKC;

    alter table if exists MAINTENANCE_SCHEDULE_ITEM 
       drop constraint if exists MAINTENANCE_SCHEDULE_ITEM_MODIFIED_USER_FKC;

    alter table if exists MAINTENANCE_SCHEDULE_ITEM 
       drop constraint if exists MAINTENANCE_SCHEDULE_ITEM_RESPONSIBLE_PERSON_FKC;

    alter table if exists MAINTENANCE_SCHEDULE_ITEM 
       drop constraint if exists MAINTENANCE_SCHEDULE_ITEM_RESPONSIBLE_PERSON_PROXY_FKC;

    alter table if exists MAINTENANCE_SCHEDULE_ITEM 
       drop constraint if exists MAINTENANCE_SCHEDULE_ITEM_TYPE_FKC;

    alter table if exists MASS_MAIL 
       drop constraint if exists MASS_MAIL_DEPARTMENT_FKC;

    alter table if exists MASS_MAIL 
       drop constraint if exists MASS_MAIL_MODIFIED_USER_FKC;

    alter table if exists MASS_MAIL 
       drop constraint if exists MASS_MAIL_STATUS_FKC;

    alter table if exists MASS_MAIL 
       drop constraint if exists MASS_MAIL_TRIAL_FKC;

    alter table if exists MASS_MAIL 
       drop constraint if exists MASS_MAIL_TYPE_FKC;

    alter table if exists mass_mail_ecrf 
       drop constraint if exists MASS_MAIL_ECRFS_FKC;

    alter table if exists mass_mail_ecrf 
       drop constraint if exists ecrf_MASS_MAILS_FKC;

    alter table if exists mass_mail_ecrf_status 
       drop constraint if exists MASS_MAIL_ECRF_STATES_FKC;

    alter table if exists mass_mail_ecrf_status 
       drop constraint if exists ecrf_status_type_MASS_MAILS_FKC;

    alter table if exists mass_mail_proband_list_status 
       drop constraint if exists MASS_MAIL_PROBAND_LIST_STATES_FKC;

    alter table if exists mass_mail_proband_list_status 
       drop constraint if exists PROBAND_LIST_STATUS_TYPE_MASS_MAILS_FKC;

    alter table if exists MASS_MAIL_RECIPIENT 
       drop constraint if exists MASS_MAIL_RECIPIENT_MASS_MAIL_FKC;

    alter table if exists MASS_MAIL_RECIPIENT 
       drop constraint if exists MASS_MAIL_RECIPIENT_MODIFIED_USER_FKC;

    alter table if exists MASS_MAIL_RECIPIENT 
       drop constraint if exists MASS_MAIL_RECIPIENT_PROBAND_FKC;

    alter table if exists mass_mail_status_transition 
       drop constraint if exists MASS_MAIL_STATUS_TYPE_TRANSITIONS_FKC;

    alter table if exists mass_mail_status_transition 
       drop constraint if exists MASS_MAIL_STATUS_TYPE_MASS_MAIL_STATUS_TYPES_FKC;

    alter table if exists mass_mail_visit_schedule_item 
       drop constraint if exists VISIT_SCHEDULE_ITEM_MASS_MAILS_FKC;

    alter table if exists mass_mail_visit_schedule_item 
       drop constraint if exists MASS_MAIL_VISIT_SCHEDULE_ITEMS_FKC;

    alter table if exists MEDICATION 
       drop constraint if exists MEDICATION_ASP_FKC;

    alter table if exists MEDICATION 
       drop constraint if exists MEDICATION_DIAGNOSIS_FKC;

    alter table if exists MEDICATION 
       drop constraint if exists MEDICATION_MODIFIED_USER_FKC;

    alter table if exists MEDICATION 
       drop constraint if exists MEDICATION_PROBAND_FKC;

    alter table if exists MEDICATION 
       drop constraint if exists MEDICATION_PROCEDURE_FKC;

    alter table if exists medication_ingredient 
       drop constraint if exists MEDICATION_SUBSTANCES_FKC;

    alter table if exists medication_ingredient 
       drop constraint if exists ASP_SUBSTANCE_MEDICATIONS_FKC;

    alter table if exists MONEY_TRANSFER 
       drop constraint if exists MONEY_TRANSFER_BANK_ACCOUNT_FKC;

    alter table if exists MONEY_TRANSFER 
       drop constraint if exists MONEY_TRANSFER_MODIFIED_USER_FKC;

    alter table if exists MONEY_TRANSFER 
       drop constraint if exists MONEY_TRANSFER_PROBAND_FKC;

    alter table if exists MONEY_TRANSFER 
       drop constraint if exists MONEY_TRANSFER_TRIAL_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_COURSE_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_COURSE_PARTICIPATION_STATUS_ENTRY_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_DEPARTMENT_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_DUTY_ROSTER_TURN_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_ECRF_FIELD_STATUS_ENTRY_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_ECRF_STATUS_ENTRY_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_INVENTORY_BOOKING_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_INVENTORY_STATUS_ENTRY_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_MAINTENANCE_SCHEDULE_ITEM_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_PASSWORD_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_PROBAND_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_PROBAND_STATUS_ENTRY_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_STAFF_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_STAFF_STATUS_ENTRY_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_TIMELINE_EVENT_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_TRIAL_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_TRIAL_TAG_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_TYPE_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_USER_FKC;

    alter table if exists NOTIFICATION 
       drop constraint if exists NOTIFICATION_VISIT_SCHEDULE_ITEM_FKC;

    alter table if exists NOTIFICATION_RECIPIENT 
       drop constraint if exists NOTIFICATION_RECIPIENT_NOTIFICATION_FKC;

    alter table if exists NOTIFICATION_RECIPIENT 
       drop constraint if exists NOTIFICATION_RECIPIENT_STAFF_FKC;

    alter table if exists OPS_CODE 
       drop constraint if exists OPS_CODE_SYSTEMATICS_FKC;

    alter table if exists OPS_SYST_BLOCK 
       drop constraint if exists OPS_SYST_BLOCK_OPS_SYST_FKC;

    alter table if exists OPS_SYST_CATEGORY 
       drop constraint if exists OPS_SYST_CATEGORY_OPS_SYST_FKC;

    alter table if exists OPS_SYST_MODIFIER 
       drop constraint if exists OPS_SYST_MODIFIER_OPS_SYST_CATEGORY_FKC;

    alter table if exists PASSWORD 
       drop constraint if exists PASSWORD_PREVIOUS_PASSWORD_FKC;

    alter table if exists PASSWORD 
       drop constraint if exists PASSWORD_USER_FKC;

    alter table if exists PASSWORD_UNLOCK 
       drop constraint if exists PASSWORD_UNLOCK_PASSWORD_FKC;

    alter table if exists PERSON_CONTACT_PARTICULARS 
       drop constraint if exists PERSON_CONTACT_PARTICULARS_CONTENT_TYPE_FKC;

    alter table if exists privacy_consent_status_transition 
       drop constraint if exists PRIVACY_CONSENT_STATUS_TYPE_TRANSITIONS_FKC;

    alter table if exists privacy_consent_status_transition 
       drop constraint if exists PRIVACY_CONSENT_STATUS_TYPE_PRIVACY_CONSENT_STATUS_TYPES_FKC;

    alter table if exists PROBAND 
       drop constraint if exists PROBAND_ANIMAL_PARTICULARS_FKC;

    alter table if exists PROBAND 
       drop constraint if exists PROBAND_CATEGORY_FKC;

    alter table if exists PROBAND 
       drop constraint if exists PROBAND_DEPARTMENT_FKC;

    alter table if exists PROBAND 
       drop constraint if exists PROBAND_MODIFIED_USER_FKC;

    alter table if exists PROBAND 
       drop constraint if exists PROBAND_PERSON_PARTICULARS_FKC;

    alter table if exists PROBAND 
       drop constraint if exists PROBAND_PHYSICIAN_FKC;

    alter table if exists PROBAND 
       drop constraint if exists PROBAND_PRIVACY_CONSENT_STATUS_FKC;

    alter table if exists PROBAND_ADDRESS 
       drop constraint if exists PROBAND_ADDRESS_MODIFIED_USER_FKC;

    alter table if exists PROBAND_ADDRESS 
       drop constraint if exists PROBAND_ADDRESS_PROBAND_FKC;

    alter table if exists PROBAND_ADDRESS 
       drop constraint if exists PROBAND_ADDRESS_TYPE_FKC;

    alter table if exists proband_children 
       drop constraint if exists PROBAND_PARENTS_FKC;

    alter table if exists proband_children 
       drop constraint if exists PROBAND_CHILDREN_FKC;

    alter table if exists PROBAND_CONTACT_DETAIL_VALUE 
       drop constraint if exists PROBAND_CONTACT_DETAIL_VALUE_MODIFIED_USER_FKC;

    alter table if exists PROBAND_CONTACT_DETAIL_VALUE 
       drop constraint if exists PROBAND_CONTACT_DETAIL_VALUE_PROBAND_FKC;

    alter table if exists PROBAND_CONTACT_DETAIL_VALUE 
       drop constraint if exists PROBAND_CONTACT_DETAIL_VALUE_TYPE_FKC;

    alter table if exists PROBAND_CONTACT_PARTICULARS 
       drop constraint if exists PROBAND_CONTACT_PARTICULARS_CONTENT_TYPE_FKC;

    alter table if exists PROBAND_GROUP 
       drop constraint if exists PROBAND_GROUP_MODIFIED_USER_FKC;

    alter table if exists PROBAND_GROUP 
       drop constraint if exists PROBAND_GROUP_TRIAL_FKC;

    alter table if exists PROBAND_LIST_ENTRY 
       drop constraint if exists PROBAND_LIST_ENTRY_GROUP_FKC;

    alter table if exists PROBAND_LIST_ENTRY 
       drop constraint if exists PROBAND_LIST_ENTRY_LAST_STATUS_FKC;

    alter table if exists PROBAND_LIST_ENTRY 
       drop constraint if exists PROBAND_LIST_ENTRY_MODIFIED_USER_FKC;

    alter table if exists PROBAND_LIST_ENTRY 
       drop constraint if exists PROBAND_LIST_ENTRY_PROBAND_FKC;

    alter table if exists PROBAND_LIST_ENTRY 
       drop constraint if exists PROBAND_LIST_ENTRY_TRIAL_FKC;

    alter table if exists PROBAND_LIST_ENTRY_TAG 
       drop constraint if exists PROBAND_LIST_ENTRY_TAG_FIELD_FKC;

    alter table if exists PROBAND_LIST_ENTRY_TAG 
       drop constraint if exists PROBAND_LIST_ENTRY_TAG_MODIFIED_USER_FKC;

    alter table if exists PROBAND_LIST_ENTRY_TAG 
       drop constraint if exists PROBAND_LIST_ENTRY_TAG_TRIAL_FKC;

    alter table if exists PROBAND_LIST_ENTRY_TAG_VALUE 
       drop constraint if exists PROBAND_LIST_ENTRY_TAG_VALUE_LIST_ENTRY_FKC;

    alter table if exists PROBAND_LIST_ENTRY_TAG_VALUE 
       drop constraint if exists PROBAND_LIST_ENTRY_TAG_VALUE_MODIFIED_USER_FKC;

    alter table if exists PROBAND_LIST_ENTRY_TAG_VALUE 
       drop constraint if exists PROBAND_LIST_ENTRY_TAG_VALUE_TAG_FKC;

    alter table if exists PROBAND_LIST_ENTRY_TAG_VALUE 
       drop constraint if exists PROBAND_LIST_ENTRY_TAG_VALUE_VALUE_FKC;

    alter table if exists PROBAND_LIST_STATUS_ENTRY 
       drop constraint if exists PROBAND_LIST_STATUS_ENTRY_LIST_ENTRY_FKC;

    alter table if exists PROBAND_LIST_STATUS_ENTRY 
       drop constraint if exists PROBAND_LIST_STATUS_ENTRY_MODIFIED_USER_FKC;

    alter table if exists PROBAND_LIST_STATUS_ENTRY 
       drop constraint if exists PROBAND_LIST_STATUS_ENTRY_STATUS_FKC;

    alter table if exists proband_list_status_entry_visit_schedule_item 
       drop constraint if exists VISIT_SCHEDULE_ITEM_PROBAND_LIST_STATUS_ENTRIES_FKC;

    alter table if exists proband_list_status_entry_visit_schedule_item 
       drop constraint if exists PROBAND_LIST_STATUS_ENTRY_VISIT_SCHEDULE_ITEMS_FKC;

    alter table if exists proband_list_status_transition 
       drop constraint if exists PROBAND_LIST_STATUS_TYPE_TRANSITIONS_FKC;

    alter table if exists proband_list_status_transition 
       drop constraint if exists PROBAND_LIST_STATUS_TYPE_PROBAND_LIST_STATUS_TYPES_FKC;

    alter table if exists proband_list_status_type_log_level 
       drop constraint if exists PROBAND_LIST_STATUS_TYPE_LOG_LEVELS_FKC;

    alter table if exists proband_list_status_type_log_level 
       drop constraint if exists PROBAND_LIST_STATUS_LOG_LEVEL_PROBAND_LIST_STATUS_TYPES_FKC;

    alter table if exists PROBAND_STATUS_ENTRY 
       drop constraint if exists PROBAND_STATUS_ENTRY_MODIFIED_USER_FKC;

    alter table if exists PROBAND_STATUS_ENTRY 
       drop constraint if exists PROBAND_STATUS_ENTRY_PROBAND_FKC;

    alter table if exists PROBAND_STATUS_ENTRY 
       drop constraint if exists PROBAND_STATUS_ENTRY_TYPE_FKC;

    alter table if exists PROBAND_TAG_VALUE 
       drop constraint if exists PROBAND_TAG_VALUE_MODIFIED_USER_FKC;

    alter table if exists PROBAND_TAG_VALUE 
       drop constraint if exists PROBAND_TAG_VALUE_PROBAND_FKC;

    alter table if exists PROBAND_TAG_VALUE 
       drop constraint if exists PROBAND_TAG_VALUE_TAG_FKC;

    alter table if exists PROCEDURE 
       drop constraint if exists PROCEDURE_CODE_FKC;

    alter table if exists PROCEDURE 
       drop constraint if exists PROCEDURE_MODIFIED_USER_FKC;

    alter table if exists PROCEDURE 
       drop constraint if exists PROCEDURE_PROBAND_FKC;

    alter table if exists PROFILE_PERMISSION 
       drop constraint if exists PROFILE_PERMISSION_PERMISSION_FKC;

    alter table if exists RANDOMIZATION_LIST_CODE 
       drop constraint if exists RANDOMIZATION_LIST_CODE_BREAK_USER_FKC;

    alter table if exists RANDOMIZATION_LIST_CODE 
       drop constraint if exists RANDOMIZATION_LIST_CODE_MODIFIED_USER_FKC;

    alter table if exists RANDOMIZATION_LIST_CODE 
       drop constraint if exists RANDOMIZATION_LIST_CODE_RANDOMIZATION_LIST_FKC;

    alter table if exists RANDOMIZATION_LIST_CODE 
       drop constraint if exists RANDOMIZATION_LIST_CODE_TRIAL_FKC;

    alter table if exists RANDOMIZATION_LIST_CODE_VALUE 
       drop constraint if exists RANDOMIZATION_LIST_CODE_VALUE_CODE_FKC;

    alter table if exists send_department_staff_category 
       drop constraint if exists STAFF_CATEGORY_SEND_DEPARTMENT_NOTIFICATION_TYPES_FKC;

    alter table if exists send_department_staff_category 
       drop constraint if exists NOTIFICATION_TYPE_SEND_DEPARTMENT_STAFF_CATEGORIES_FKC;

    alter table if exists SIGNATURE 
       drop constraint if exists SIGNATURE_ECRF_STATUS_ENTRY_FKC;

    alter table if exists SIGNATURE 
       drop constraint if exists SIGNATURE_KEY_PAIR_FKC;

    alter table if exists SIGNATURE 
       drop constraint if exists SIGNATURE_SIGNEE_FKC;

    alter table if exists SIGNATURE 
       drop constraint if exists SIGNATURE_TRIAL_FKC;

    alter table if exists SIGNUP_INSTANCE 
       drop constraint if exists SIGNUP_INSTANCE_MODIFIED_USER_FKC;

    alter table if exists STAFF 
       drop constraint if exists STAFF_CATEGORY_FKC;

    alter table if exists STAFF 
       drop constraint if exists STAFF_DEPARTMENT_FKC;

    alter table if exists STAFF 
       drop constraint if exists STAFF_MODIFIED_USER_FKC;

    alter table if exists STAFF 
       drop constraint if exists STAFF_ORGANISATION_PARTICULARS_FKC;

    alter table if exists STAFF 
       drop constraint if exists STAFF_PARENT_FKC;

    alter table if exists STAFF 
       drop constraint if exists STAFF_PERSON_PARTICULARS_FKC;

    alter table if exists STAFF_ADDRESS 
       drop constraint if exists STAFF_ADDRESS_MODIFIED_USER_FKC;

    alter table if exists STAFF_ADDRESS 
       drop constraint if exists STAFF_ADDRESS_STAFF_FKC;

    alter table if exists STAFF_ADDRESS 
       drop constraint if exists STAFF_ADDRESS_TYPE_FKC;

    alter table if exists STAFF_CONTACT_DETAIL_VALUE 
       drop constraint if exists STAFF_CONTACT_DETAIL_VALUE_MODIFIED_USER_FKC;

    alter table if exists STAFF_CONTACT_DETAIL_VALUE 
       drop constraint if exists STAFF_CONTACT_DETAIL_VALUE_STAFF_FKC;

    alter table if exists STAFF_CONTACT_DETAIL_VALUE 
       drop constraint if exists STAFF_CONTACT_DETAIL_VALUE_TYPE_FKC;

    alter table if exists STAFF_STATUS_ENTRY 
       drop constraint if exists STAFF_STATUS_ENTRY_MODIFIED_USER_FKC;

    alter table if exists STAFF_STATUS_ENTRY 
       drop constraint if exists STAFF_STATUS_ENTRY_STAFF_FKC;

    alter table if exists STAFF_STATUS_ENTRY 
       drop constraint if exists STAFF_STATUS_ENTRY_TYPE_FKC;

    alter table if exists STAFF_TAG_VALUE 
       drop constraint if exists STAFF_TAG_VALUE_MODIFIED_USER_FKC;

    alter table if exists STAFF_TAG_VALUE 
       drop constraint if exists STAFF_TAG_VALUE_STAFF_FKC;

    alter table if exists STAFF_TAG_VALUE 
       drop constraint if exists STAFF_TAG_VALUE_TAG_FKC;

    alter table if exists STRATIFICATION_RANDOMIZATION_LIST 
       drop constraint if exists STRATIFICATION_RANDOMIZATION_LIST_MODIFIED_USER_FKC;

    alter table if exists STRATIFICATION_RANDOMIZATION_LIST 
       drop constraint if exists STRATIFICATION_RANDOMIZATION_LIST_TRIAL_FKC;

    alter table if exists stratification_randomization_list_selection_set_value 
       drop constraint if exists STRATIFICATION_RANDOMIZATION_LIST_SELECTION_SET_VALUES_FKC;

    alter table if exists stratification_randomization_list_selection_set_value 
       drop constraint if exists INPUT_FIELD_SELECTION_SET_VALUE_RANDOMIZATION_LISTS_FKC;

    alter table if exists TEAM_MEMBER 
       drop constraint if exists TEAM_MEMBER_MODIFIED_USER_FKC;

    alter table if exists TEAM_MEMBER 
       drop constraint if exists TEAM_MEMBER_ROLE_FKC;

    alter table if exists TEAM_MEMBER 
       drop constraint if exists TEAM_MEMBER_STAFF_FKC;

    alter table if exists TEAM_MEMBER 
       drop constraint if exists TEAM_MEMBER_TRIAL_FKC;

    alter table if exists TIMELINE_EVENT 
       drop constraint if exists TIMELINE_EVENT_MODIFIED_USER_FKC;

    alter table if exists TIMELINE_EVENT 
       drop constraint if exists TIMELINE_EVENT_PARENT_FKC;

    alter table if exists TIMELINE_EVENT 
       drop constraint if exists TIMELINE_EVENT_TRIAL_FKC;

    alter table if exists TIMELINE_EVENT 
       drop constraint if exists TIMELINE_EVENT_TYPE_FKC;

    alter table if exists TRIAL 
       drop constraint if exists TRIAL_DEPARTMENT_FKC;

    alter table if exists TRIAL 
       drop constraint if exists TRIAL_MODIFIED_USER_FKC;

    alter table if exists TRIAL 
       drop constraint if exists TRIAL_SPONSORING_FKC;

    alter table if exists TRIAL 
       drop constraint if exists TRIAL_STATUS_FKC;

    alter table if exists TRIAL 
       drop constraint if exists TRIAL_SURVEY_STATUS_FKC;

    alter table if exists TRIAL 
       drop constraint if exists TRIAL_TYPE_FKC;

    alter table if exists trial_status_transition 
       drop constraint if exists TRIAL_STATUS_TYPE_TRANSITIONS_FKC;

    alter table if exists trial_status_transition 
       drop constraint if exists TRIAL_STATUS_TYPE_TRIAL_STATUS_TYPES_FKC;

    alter table if exists trial_status_type_action 
       drop constraint if exists TRIAL_STATUS_TYPE_ACTIONS_FKC;

    alter table if exists trial_status_type_action 
       drop constraint if exists TRIAL_STATUS_ACTION_TRIAL_STATUS_TYPES_FKC;

    alter table if exists TRIAL_TAG_VALUE 
       drop constraint if exists TRIAL_TAG_VALUE_MODIFIED_USER_FKC;

    alter table if exists TRIAL_TAG_VALUE 
       drop constraint if exists TRIAL_TAG_VALUE_TAG_FKC;

    alter table if exists TRIAL_TAG_VALUE 
       drop constraint if exists TRIAL_TAG_VALUE_TRIAL_FKC;

    alter table if exists TRUSTED_DEVICE 
       drop constraint if exists TRUSTED_DEVICE_PASSWORD_FKC;

    alter table if exists USER_PERMISSION_PROFILE 
       drop constraint if exists USER_PERMISSION_PROFILE_MODIFIED_USER_FKC;

    alter table if exists USER_PERMISSION_PROFILE 
       drop constraint if exists USER_PERMISSION_PROFILE_USER_FKC;

    alter table if exists users 
       drop constraint if exists users_DEPARTMENT_FKC;

    alter table if exists users 
       drop constraint if exists users_IDENTITY_FKC;

    alter table if exists users 
       drop constraint if exists users_KEY_PAIR_FKC;

    alter table if exists users 
       drop constraint if exists users_LAST_PASSWORD_FKC;

    alter table if exists users 
       drop constraint if exists users_MODIFIED_USER_FKC;

    alter table if exists users 
       drop constraint if exists users_PARENT_FKC;

    alter table if exists valid_criterion_property_restriction 
       drop constraint if exists CRITERION_PROPERTY_VALID_RESTRICTIONS_FKC;

    alter table if exists valid_criterion_property_restriction 
       drop constraint if exists CRITERION_RESTRICTION_CRITERION_PROPERTIES_FKC;

    alter table if exists VISIT 
       drop constraint if exists VISIT_MODIFIED_USER_FKC;

    alter table if exists VISIT 
       drop constraint if exists VISIT_TRIAL_FKC;

    alter table if exists VISIT 
       drop constraint if exists VISIT_TYPE_FKC;

    alter table if exists VISIT_SCHEDULE_ITEM 
       drop constraint if exists VISIT_SCHEDULE_ITEM_GROUP_FKC;

    alter table if exists VISIT_SCHEDULE_ITEM 
       drop constraint if exists VISIT_SCHEDULE_ITEM_MODIFIED_USER_FKC;

    alter table if exists VISIT_SCHEDULE_ITEM 
       drop constraint if exists VISIT_SCHEDULE_ITEM_START_TAG_FKC;

    alter table if exists VISIT_SCHEDULE_ITEM 
       drop constraint if exists VISIT_SCHEDULE_ITEM_STOP_TAG_FKC;

    alter table if exists VISIT_SCHEDULE_ITEM 
       drop constraint if exists VISIT_SCHEDULE_ITEM_TRIAL_FKC;

    alter table if exists VISIT_SCHEDULE_ITEM 
       drop constraint if exists VISIT_SCHEDULE_ITEM_VISIT_FKC;

    drop table if exists ADDRESS_TYPE cascade;

    drop table if exists ALPHA_ID cascade;

    drop table if exists ANIMAL_CONTACT_PARTICULARS cascade;

    drop table if exists ANNOUNCEMENT cascade;

    drop table if exists ASP cascade;

    drop table if exists ASP_ATC_CODE cascade;

    drop table if exists asp_ingredient cascade;

    drop table if exists ASP_SUBSTANCE cascade;

    drop table if exists AUTH_TOKEN cascade;

    drop table if exists BANK_ACCOUNT cascade;

    drop table if exists BANK_IDENTIFICATION cascade;

    drop table if exists BUNDLE_TEXT cascade;

    drop table if exists CATEGORY_PRESET cascade;

    drop table if exists CONTACT_DETAIL_TYPE cascade;

    drop table if exists COUNTRY cascade;

    drop table if exists COURSE cascade;

    drop table if exists COURSE_CATEGORY cascade;

    drop table if exists course_participation_admin_self_registration_transition cascade;

    drop table if exists course_participation_admin_transition cascade;

    drop table if exists COURSE_PARTICIPATION_STATUS_ENTRY cascade;

    drop table if exists COURSE_PARTICIPATION_STATUS_TYPE cascade;

    drop table if exists course_participation_user_self_registration_transition cascade;

    drop table if exists course_participation_user_transition cascade;

    drop table if exists course_renewal cascade;

    drop table if exists CRITERIA cascade;

    drop table if exists CRITERION cascade;

    drop table if exists CRITERION_PROPERTY cascade;

    drop table if exists CRITERION_RESTRICTION cascade;

    drop table if exists CRITERION_TIE cascade;

    drop table if exists CV_POSITION cascade;

    drop table if exists CV_SECTION cascade;

    drop table if exists DATA_TABLE_COLUMN cascade;

    drop table if exists DEPARTMENT cascade;

    drop table if exists DIAGNOSIS cascade;

    drop table if exists DUTY_ROSTER_TURN cascade;

    drop table if exists ecrf cascade;

    drop table if exists ecrf_chart cascade;

    drop table if exists ecrf_field cascade;

    drop table if exists ecrf_field_status_entry cascade;

    drop table if exists ecrf_field_status_transition cascade;

    drop table if exists ecrf_field_status_type cascade;

    drop table if exists ecrf_field_value cascade;

    drop table if exists ecrf_group cascade;

    drop table if exists ecrf_status_action cascade;

    drop table if exists ecrf_status_entry cascade;

    drop table if exists ecrf_status_transition cascade;

    drop table if exists ecrf_status_type cascade;

    drop table if exists ecrf_status_type_action cascade;

    drop table if exists ecrf_visit cascade;

    drop table if exists ERROR cascade;

    drop table if exists FILE cascade;

    drop table if exists file_department cascade;

    drop table if exists FILE_FOLDER_PRESET cascade;

    drop table if exists HOLIDAY cascade;

    drop table if exists HYPERLINK cascade;

    drop table if exists HYPERLINK_CATEGORY cascade;

    drop table if exists hyperlink_department cascade;

    drop table if exists ICD_SYST cascade;

    drop table if exists ICD_SYST_BLOCK cascade;

    drop table if exists ICD_SYST_CATEGORY cascade;

    drop table if exists ICD_SYST_MODIFIER cascade;

    drop table if exists INPUT_FIELD cascade;

    drop table if exists input_field_allowed_mime_type cascade;

    drop table if exists INPUT_FIELD_SELECTION_SET_VALUE cascade;

    drop table if exists INPUT_FIELD_UNIT cascade;

    drop table if exists INPUT_FIELD_VALUE cascade;

    drop table if exists input_field_value_selection cascade;

    drop table if exists INQUIRY cascade;

    drop table if exists INQUIRY_VALUE cascade;

    drop table if exists inquiry_visit cascade;

    drop table if exists INVENTORY cascade;

    drop table if exists INVENTORY_BOOKING cascade;

    drop table if exists INVENTORY_CATEGORY cascade;

    drop table if exists INVENTORY_STATUS_ENTRY cascade;

    drop table if exists INVENTORY_STATUS_TYPE cascade;

    drop table if exists INVENTORY_TAG cascade;

    drop table if exists INVENTORY_TAG_VALUE cascade;

    drop table if exists JOB cascade;

    drop table if exists JOB_TYPE cascade;

    drop table if exists JOURNAL_CATEGORY cascade;

    drop table if exists JOURNAL_ENTRY cascade;

    drop table if exists KEY_PAIR cascade;

    drop table if exists LECTURER cascade;

    drop table if exists LECTURER_COMPETENCE cascade;

    drop table if exists MAINTENANCE_SCHEDULE_ITEM cascade;

    drop table if exists MAINTENANCE_TYPE cascade;

    drop table if exists MASS_MAIL cascade;

    drop table if exists mass_mail_ecrf cascade;

    drop table if exists mass_mail_ecrf_status cascade;

    drop table if exists mass_mail_proband_list_status cascade;

    drop table if exists MASS_MAIL_RECIPIENT cascade;

    drop table if exists mass_mail_status_transition cascade;

    drop table if exists MASS_MAIL_STATUS_TYPE cascade;

    drop table if exists MASS_MAIL_TYPE cascade;

    drop table if exists mass_mail_visit_schedule_item cascade;

    drop table if exists MEDICATION cascade;

    drop table if exists medication_ingredient cascade;

    drop table if exists MIME_TYPE cascade;

    drop table if exists MONEY_TRANSFER cascade;

    drop table if exists NOTIFICATION cascade;

    drop table if exists NOTIFICATION_RECIPIENT cascade;

    drop table if exists NOTIFICATION_TYPE cascade;

    drop table if exists OPS_CODE cascade;

    drop table if exists OPS_SYST cascade;

    drop table if exists OPS_SYST_BLOCK cascade;

    drop table if exists OPS_SYST_CATEGORY cascade;

    drop table if exists OPS_SYST_MODIFIER cascade;

    drop table if exists ORGANISATION_CONTACT_PARTICULARS cascade;

    drop table if exists PASSWORD cascade;

    drop table if exists PASSWORD_UNLOCK cascade;

    drop table if exists PERMISSION cascade;

    drop table if exists PERSON_CONTACT_PARTICULARS cascade;

    drop table if exists privacy_consent_status_transition cascade;

    drop table if exists PRIVACY_CONSENT_STATUS_TYPE cascade;

    drop table if exists PROBAND cascade;

    drop table if exists PROBAND_ADDRESS cascade;

    drop table if exists PROBAND_CATEGORY cascade;

    drop table if exists proband_children cascade;

    drop table if exists PROBAND_CONTACT_DETAIL_VALUE cascade;

    drop table if exists PROBAND_CONTACT_PARTICULARS cascade;

    drop table if exists PROBAND_GROUP cascade;

    drop table if exists PROBAND_LIST_ENTRY cascade;

    drop table if exists PROBAND_LIST_ENTRY_TAG cascade;

    drop table if exists PROBAND_LIST_ENTRY_TAG_VALUE cascade;

    drop table if exists PROBAND_LIST_STATUS_ENTRY cascade;

    drop table if exists proband_list_status_entry_visit_schedule_item cascade;

    drop table if exists PROBAND_LIST_STATUS_LOG_LEVEL cascade;

    drop table if exists proband_list_status_transition cascade;

    drop table if exists PROBAND_LIST_STATUS_TYPE cascade;

    drop table if exists proband_list_status_type_log_level cascade;

    drop table if exists PROBAND_STATUS_ENTRY cascade;

    drop table if exists PROBAND_STATUS_TYPE cascade;

    drop table if exists PROBAND_TAG cascade;

    drop table if exists PROBAND_TAG_VALUE cascade;

    drop table if exists PROCEDURE cascade;

    drop table if exists PROFILE_PERMISSION cascade;

    drop table if exists RANDOMIZATION_LIST_CODE cascade;

    drop table if exists RANDOMIZATION_LIST_CODE_VALUE cascade;

    drop table if exists send_department_staff_category cascade;

    drop table if exists SIGNATURE cascade;

    drop table if exists SIGNUP_INSTANCE cascade;

    drop table if exists SPONSORING_TYPE cascade;

    drop table if exists STAFF cascade;

    drop table if exists STAFF_ADDRESS cascade;

    drop table if exists STAFF_CATEGORY cascade;

    drop table if exists STAFF_CONTACT_DETAIL_VALUE cascade;

    drop table if exists STAFF_STATUS_ENTRY cascade;

    drop table if exists STAFF_STATUS_TYPE cascade;

    drop table if exists STAFF_TAG cascade;

    drop table if exists STAFF_TAG_VALUE cascade;

    drop table if exists STRATIFICATION_RANDOMIZATION_LIST cascade;

    drop table if exists stratification_randomization_list_selection_set_value cascade;

    drop table if exists STREET cascade;

    drop table if exists SURVEY_STATUS_TYPE cascade;

    drop table if exists TEAM_MEMBER cascade;

    drop table if exists TEAM_MEMBER_ROLE cascade;

    drop table if exists TIMELINE_EVENT cascade;

    drop table if exists TIMELINE_EVENT_TYPE cascade;

    drop table if exists TITLE cascade;

    drop table if exists TRAINING_RECORD_SECTION cascade;

    drop table if exists TRIAL cascade;

    drop table if exists TRIAL_STATUS_ACTION cascade;

    drop table if exists trial_status_transition cascade;

    drop table if exists TRIAL_STATUS_TYPE cascade;

    drop table if exists trial_status_type_action cascade;

    drop table if exists TRIAL_TAG cascade;

    drop table if exists TRIAL_TAG_VALUE cascade;

    drop table if exists TRIAL_TYPE cascade;

    drop table if exists TRUSTED_DEVICE cascade;

    drop table if exists USER_PERMISSION_PROFILE cascade;

    drop table if exists users cascade;

    drop table if exists valid_criterion_property_restriction cascade;

    drop table if exists VISIT cascade;

    drop table if exists VISIT_SCHEDULE_ITEM cascade;

    drop table if exists VISIT_TYPE cascade;

    drop table if exists ZIP cascade;

    drop sequence if exists hibernate_sequence;
