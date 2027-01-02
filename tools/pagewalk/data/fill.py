"""Writes the service calls (Calls.java) that build the entities of the page walk, one of each kind with all tabs filled:

  py fill.py > calls.jsonl

Run on the VM (python3) after initdb.sh: ids of reference data are read from the database. All dates are relative to
DAY, the day the clock of a walk is set to (vm/restore.sh), so overviews and calendars show entries.
Entities named "PW ..." are the ones the walk opens. Those named "PW write ..." are for its write pass.
"""
import base64
import datetime
import json
import os
import re
import struct
import subprocess
import zlib

DAY = datetime.datetime(2027, 1, 4)
CALLS = []


def psql(sql):
    sudo = ['sudo', '-A'] if os.environ.get('SUDO_ASKPASS') else ['sudo']
    return subprocess.run(sudo + ['-u', 'postgres', 'psql', '-d', 'ctsms', '-At', '-F', '\t', '-c', sql], check=True, capture_output=True, text=True, cwd='/').stdout


REF = {}


def ref(table, key, where=''):
    """id of a reference data row by its name key"""
    if (table, where) not in REF:
        REF[table, where] = dict(reversed(r.split('\t')) for r in psql('select id, name_l10n_key from %s %s' % (table, where)).splitlines())
    return int(REF[table, where][key])


def first(table, count, order='id'):
    return [int(x) for x in psql('select id from %s order by %s limit %d' % (table, order, count)).split()]


def d(days, hour=0, minute=0):
    return (DAY + datetime.timedelta(days=days, hours=hour, minutes=minute)).strftime('%Y-%m-%d %H:%M:%S')


def call(service, method, vo=None, save=None, **a):
    c = dict(s=service, m=method)
    if vo is not None:
        c['vo'] = vo
    if a:
        c['a'] = a
    if save:
        c['save'] = save
    CALLS.append(c)


def sql(text):
    CALLS.append(dict(sql=text))


def png(width, height):
    """a plain picture with a frame"""
    rows = b''.join(b'\0' + b''.join(b'\x30\x60\x90' if min(x, y, width - 1 - x, height - 1 - y) < 4 else b'\xe8\xf0\xf8' for x in range(width)) for y in range(height))
    chunk = lambda t, b: struct.pack('>I', len(b)) + t + b + struct.pack('>I', zlib.crc32(t + b))
    return base64.b64encode(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 2, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(rows)) + chunk(b'IEND', b'')).decode()


TEXT = base64.b64encode(b'text file of the page walk').decode()
PICTURE = dict(fileName='picture.png', mimeType='image/png', datas=png(400, 300))
MANY = 7  # more than a page (5 rows) of the tables in the tabs
DEPARTMENT = int(psql("select id from department where name_l10n_key = 'my_department'"))


def links(name, module, categories, count=MANY, **owner):
    for n in range(count):
        call('hyperlink', 'addHyperlink', dict(title='%s link %d' % (name, n), url='http://example.org/%d' % n, active=n != 1, allDepartments=True,
             categoryId=ref('hyperlink_category', categories[n % len(categories)], "where module = '%s'" % module), **owner))


def journal(name, module, category='general', count=MANY, **owner):
    for n in range(count):
        call('journal', 'addJournalEntry', dict(title='%s entry %d' % (name, n), comment='comment %d' % n, realTimestamp=d(-n * 5, 9),
             categoryId=ref('journal_category', category, "where module = '%s'" % module), **owner))


def files(name, module, count=3, **owner):
    for n in range(count):
        call('file', 'addFile', dict(module=module, logicalPath=['/documents/', '/documents/old/', '/'][n % 3], title='%s file %d' % (name, n), comment='file', active=n != 1,
             allDepartments=True, publicFile=True, **owner), newFileContent=dict(fileName='file%d.txt' % n, mimeType='text/plain', datas=TEXT))


def staff():
    call('staff', 'addStaff', dict(person=False, employee=False, allocatable=False, supervisor=False, maxOverlappingShifts=0, organisationName='PW Organisation', cvOrganisationName='PW Organisation',
         departmentId=DEPARTMENT, categoryId=ref('staff_category', 'institution')), 'organisation')
    for n, last in enumerate(('Walker', 'Investigator', 'Nurse', 'Student', 'Write')):
        call('staff', 'addStaff', dict(person=True, employee=True, allocatable=True, supervisor=n < 2, maxOverlappingShifts=2, prefixedTitle1='Dr.' if n < 2 else None, firstName='Pw%d' % n, lastName=last,
             cvAcademicTitle='MD' if n < 2 else None, dateOfBirth='1980-01-%02d 00:00:00' % (n + 1), gender=['FEMALE', 'MALE'][n % 2], citizenship='Austria', departmentId=DEPARTMENT,
             categoryId=ref('staff_category', 'physician'), parentId='$organisation'), 'staff%d' % n)
    sql("update users set identity_fk = ${staff0} where name = 'walk'")
    for n in range(2):
        s = '$staff%d' % n
        for i, (t, a, b) in enumerate([('vacation', -300, -290), ('business_trip', -100, -98), ('vacation', -1, 3), ('sick_leave', -400, -390), ('continuing_education', 20, 22), ('consultation', 40, 41), ('vacation', 60, 70)]):
            call('staff', 'addStaffStatusEntry', dict(typeId=ref('staff_status_type', t), start=d(a), stop=d(b), comment='status %d' % i, staffId=s))
        for i, t in enumerate(('business', 'home')):
            call('staff', 'addStaffAddress', dict(countryName='Austria', zipCode='8010', cityName='Graz', streetName='Teststrasse', houseNumber=str(i + 1), cv=i == 0, deliver=i == 0, typeId=ref('address_type', t), staffId=s))
        for i, (t, v) in enumerate([('business_phone_number', '+433163850001'), ('business_email_address', 'staff%d@example.org' % n), ('mobile_phone_number', '+436641234567'), ('fax_number', '+433163850002'),
                                    ('web_page_url', 'http://example.org/staff'), ('home_phone_number', '+433163850003')]):
            call('staff', 'addStaffContactDetailValue', dict(value=v, typeId=ref('contact_detail_type', t), staffId=s))
        for i, t in enumerate(('01_role', '02_description', 'social_security_number', 'mug_badge_number', 'klinikum_badge_number')):
            call('staff', 'addStaffTagValue', dict(value='tag %d' % i, tagId=ref('staff_tag', t), staffId=s))
        for i, t in enumerate(('present_position', 'relevant_education', 'relevant_previous_positions', 'relevant_clinical_trial_and_research_experience', 'relevant_education', 'relevant_previous_positions')):
            call('staff', 'addCvPosition', dict(title='position %d' % i, start=d(-3000 + i * 300), stop=d(-2800 + i * 300) if i else None, showCv=i != 3, showCommentCv=i == 1, comment='comment %d' % i,
                 institutionId='$organisation', sectionId=ref('cv_section', t), staffId=s))
        links('staff', 'STAFF_HYPERLINK', ['website'], staffId=s)
        journal('staff', 'STAFF_JOURNAL', staffId=s)
        files('staff', 'STAFF_DOCUMENT', staffId=s)
        call('staff', 'setStaffImage', dict(id=s, version='$staff%d.version' % n, showCv=True, **PICTURE))


def inventory():
    for n, name in enumerate(('PW room', 'PW device', 'PW write item', 'PW part')):
        call('inventory', 'addInventory', dict(name=name, pieces=1, bookable=True, maxOverlappingBookings=3, departmentId=DEPARTMENT, categoryId=ref('inventory_category', ['room', 'basic_equipment', 'basic_equipment', 'other'][n]),
             ownerId='$staff0', parentId='$inventory0' if n == 3 else None), 'inventory%d' % n)
    for n in range(2):
        i = '$inventory%d' % n
        for k, (t, a, b) in enumerate([('lent', -300, -290), ('defective', -200, -190), ('in_repair', -2, 10), ('servicing', 60, 75), ('inspection', 90, 91), ('calibration', -20, -19), ('quarantine', 120, 121)]):
            call('inventory', 'addInventoryStatusEntry', dict(typeId=ref('inventory_status_type', t), start=d(a, 8), stop=d(b, 8), comment='status %d' % k, inventoryId=i, **(dict(originatorId='$staff1', addresseeId='$staff2') if t not in ('defective', 'quarantine') else {})))
        for k, (t, day, period) in enumerate([('servicing', 20, 'YEAR'), ('inspection', 3, None), ('calibration', -400, 'SIX_MONTHS'), ('warranty_expiration', 200, None), ('other', -2, 'THREE_MONTHS'), ('reorder', 10, None)]):
            call('inventory', 'addMaintenanceScheduleItem', dict(title='maintenance %d' % k, date=d(day), charge=10.5 * k, active=k != 3, recurring=period is not None, recurrencePeriod=period, notify=k < 3, reminderPeriod='MONTH',
                 inventoryId=i, responsiblePersonId='$staff0', responsiblePersonProxyId='$staff1', companyContactId='$organisation', typeId=ref('maintenance_type', t), comment='comment'))
        for k, t in enumerate(('serial_number', 'model', 'mug_inventory_number', 'n_number')):
            call('inventory', 'addInventoryTagValue', dict(value='tag %d' % k, tagId=ref('inventory_tag', t), inventoryId=i))
        links('inventory', 'INVENTORY_HYPERLINK', ['manual', 'customer_service', 'sop'], inventoryId=i)
        journal('inventory', 'INVENTORY_JOURNAL', inventoryId=i)
        files('inventory', 'INVENTORY_DOCUMENT', inventoryId=i)


def fields():
    """one input field of each type"""
    def field(key, type, save=None, **a):
        call('inputField', 'addInputField', dict(fieldType=type, name='PW ' + key, title=key, category='page walk', **a), save or 'field_' + key.replace(' ', '_'))
    field('single line text', 'SINGLE_LINE_TEXT', textPreset='preset')
    field('multi line text', 'MULTI_LINE_TEXT')
    for t in ('SELECT_ONE_DROPDOWN', 'SELECT_ONE_RADIO_H', 'SELECT_ONE_RADIO_V', 'AUTOCOMPLETE', 'SELECT_MANY_H', 'SELECT_MANY_V'):
        key = t.lower().replace('_', ' ')
        field(key, t, **(dict(minSelections=0, maxSelections=3, validationErrorMsg='up to 3') if 'MANY' in t else dict(learn=True, strict=False) if t == 'AUTOCOMPLETE' else {}))
        for v in 'ABC':
            call('inputField', 'addSelectionSetValue', dict(fieldId='$field_' + t.lower(), name='option ' + v, value='value' + v, preset=False), 'value_%s_%s' % (t.lower(), v))
    for n in range(4):
        call('inputField', 'addSelectionSetValue', dict(fieldId='$field_select_one_dropdown', name='more %d' % n, value='more%d' % n, preset=False))
    for t in ('SELECT_MATRIX_ONE', 'SELECT_MATRIX_MANY'):
        field(t.lower().replace('_', ' '), t, **(dict(minSelections=0, maxSelections=4, validationErrorMsg='up to 4') if 'MANY' in t else {}))
        for r in (1, 2):
            for c in (1, 2, 3):
                call('inputField', 'addSelectionSetValue', dict(fieldId='$field_' + t.lower(), name='row %d column %d' % (r, c), value='r%dc%d' % (r, c), row='row %d' % r, column='column %d' % c, preset=False), 'value_%s_%d%d' % (t.lower(), r, c))
    field('checkbox', 'CHECKBOX')
    field('integer', 'INTEGER', longLowerLimit=0, longUpperLimit=1000, validationErrorMsg='0 to 1000')
    field('float', 'FLOAT', floatLowerLimit=0, floatUpperLimit=1000, floatPrecision=2, validationErrorMsg='0 to 1000')
    field('integer unit', 'INTEGER')
    for n, u in enumerate(('mg', 'g', 'kg')):
        call('inputField', 'addUnit', dict(fieldId='$field_integer_unit', value=u, name=u, preset=n == 0, position=n + 1), 'unit%d' % n)
    field('date', 'DATE')
    field('timestamp', 'TIMESTAMP')
    field('time', 'TIME')
    field('sketch', 'SKETCH', width=200, height=150, minSelections=0, maxSelections=10, validationErrorMsg='up to 10', **PICTURE)
    field('file', 'FILE', photo=False, allowedMimeTypeIds=[int(psql("select id from mime_type where mime_type = 'text/plain' and module = 'INPUT_FIELD_VALUE_FILE'"))])
    call('inputField', 'addInputField', dict(fieldType='SELECT_ONE_DROPDOWN', name='PW write field', title='write', category='page walk'), 'write_field')
    for f in ('$field_select_one_dropdown', '$field_integer_unit'):
        journal('field', 'INPUT_FIELD_JOURNAL', inputFieldId=f)


def course():
    for n, (name, a, b) in enumerate((('PW course', 10, 12), ('PW past course', -360, -355), ('PW write course', 30, 31))):
        call('course', 'addCourse', dict(name=name, description='description', selfRegistration=n == 0, maxNumberOfParticipants=10 if n == 0 else None, participationDeadline=d(a - 2) if n == 0 else None, start=d(a), stop=d(b), cvTitle='cv title', showCvPreset=False, certificate=True,
             expires=True, validityPeriod='YEAR', departmentId=DEPARTMENT, categoryId=ref('course_category', 'gcp'), institutionId='$organisation', trialId='$trial' if n == 0 else None), 'course%d' % n)
    for n in range(2):
        c = '$course%d' % n
        for k in range(2):
            call('course', 'addLecturer', dict(courseId=c, staffId='$staff%d' % k, competenceId=ref('lecturer_competence', ['lecturer', 'examiner'][k])))
        # invited to the course with self registration, registered for the other one; the walk user is a participant
        for k in range(4):
            call('course', 'addCourseParticipationStatusEntry', dict(comment='participation', courseId=c, statusId=ref('course_participation_status_type', ['invited', 'registered'][n]), staffId='$staff%d' % k), 'participation%d%d' % (n, k))
        sql("update course_participation_status_entry set status_fk = %d where id = ${participation%d1}" % (ref('course_participation_status_type', ['acknowledged', 'passed'][n]), n))
        links('course', 'COURSE_HYPERLINK', ['course_material'], courseId=c)
        journal('course', 'COURSE_JOURNAL', courseId=c)
        files('course', 'COURSE_DOCUMENT', courseId=c)


def trial():
    def trial(name, save, codes=None, **a):
        call('trial', 'addTrial', dict(name=name, title=name + ' title', description='description', statusId=ref('trial_status_type', 'planned'), departmentId=DEPARTMENT, typeId=ref('trial_type', 'amg'),
             sponsoringId=ref('sponsoring_type', 'academic_trial'), surveyStatusId=ref('survey_status_type', 'na'), blockingPeriod='MONTH', recruitmentTarget=20, recruitmentStart=d(-100), recruitmentEnd=d(200), inquiryValueInputEnabled=True, ecrfValueInputEnabled=True, **a), save, **(dict(newCodes=codes) if codes else {}))
    trial('PW trial', 'trial', randomization='GROUP_STRATIFIED', signupProbandList=True, signupInquiries=True, signupDescription='sign up', dutySelfAllocationLocked=False)
    numbers = ['C%d' % n for n in range(8)]
    trial('PW codes trial', 'codes_trial', randomization='TAG_TEXT_LIST', randomizationList=','.join(numbers),
          codes=dict(codes=[dict(code=c, values=[dict(name='arm', value=['verum', 'placebo'][n % 2], blinded=True), dict(name='kit', value='kit %d' % n, blinded=False)]) for n, c in enumerate(numbers)]))
    trial('PW write trial', 'write_trial')
    t = dict(trialId='$trial')
    for k, tag in enumerate(('ethical_review_committee_number', 'basg_ages_file_number', 'eudract_reference_number', 'clinicaltrialsgov_id', 'billing_address', 'internal_order_number')):
        call('trial', 'addTrialTagValue', dict(value='tag %d' % k, tagId=ref('trial_tag', tag), **t))
    for target in ('$trial', '$codes_trial', '$write_trial'):
        for n, role in enumerate(('principal_investigator', 'project_manager', 'monitor', 'study_nurse')):
            if n == 0 or target == '$trial':
                call('trial', 'addTeamMember', dict(access=True, sign=n == 0, resolve=n < 2, verify=n in (0, 2), ecrfEntry=True, ecrfDesign=n == 0, setup=n == 0, unblind=n == 0, notifyTimelineEvent=True, notifyEcrfValidatedStatus=True,
                     notifyEcrfReviewStatus=True, notifyEcrfVerifiedStatus=True, notifyEcrfFieldStatus=True, notifyOther=True, roleId=ref('team_member_role', role), trialId=target, staffId='$staff%d' % n))
    for n, (type, a, b, parent) in enumerate([('phase', -300, 300, 0), ('phase_recruitment', -100, 200, 1), ('event', 7, None, 1), ('deadline', 25, None, 0), ('deadline_kickoff', -60, None, 0), ('phase_carrying_out', -90, 250, 1), ('event', 1, 2, 0)]):
        call('trial', 'addTimelineEvent', dict(title='event %d' % n, description='description', start=d(a), stop=d(b) if b else None, show=True, importance=['NORMAL', 'HIGH', 'HIGHEST', 'LOW'][n % 4], notify=n in (2, 3), reminderPeriod='MONTH',
             parentId='$event0' if parent else None, typeId=ref('timeline_event_type', type), **t), 'event%d' % n)
    for n, type in enumerate(('screening', 'outpatient', 'inpatient', 'phone', 'final', 'homedosing')):
        call('trial', 'addVisit', dict(token='V%d' % n, title='visit %d' % n, description='description', typeId=ref('visit_type', type), reimbursement=20.5, **t), 'visit%d' % n)
    for n in range(6):
        call('trial', 'addProbandGroup', dict(token='G%d' % n, title='group %d' % n, description='description', randomize=n < 2, **t), 'group%d' % n)
    for n, (key, title, more) in enumerate([('select_one_dropdown', 'stratum', dict(stratification=True)), ('date', 'start date', {}), ('single_line_text', 'remark', {}), ('timestamp', 'appointment', {}), ('checkbox', 'consent', {}),
                                            ('integer', 'number', {}), ('float', 'decimal', {})]):
        call('trial', 'addProbandListEntryTag', dict(fieldId='$field_' + key, title=title, position=n + 1, optional=True, excelValue=True, excelDate=True, ecrfValue=True, jsVariableName='tag%d' % n, ref='t%d' % n, **more, **t), 'tag%d' % n)
    for n, v in enumerate('ABC'):
        call('trial', 'addStratificationRandomizationList', dict(randomizationList='G0,G1,G1,G0,G0,G1', selectionSetValueIds=['$value_select_one_dropdown_' + v], **t))
    for n, (day, a, b) in enumerate([(-7, 9, 12), (0, 9, 11), (0, 10, 12), (1, 9, 12), (3, 14, 16), (30, 9, 10), (8, 8, 9)]):
        call('trial', 'addVisitScheduleItem', dict(token='A%d' % n, mode='STATIC', start=d(day, a), stop=d(day, b), notify=n < 3, visitId='$visit%d' % (n % 6), groupId='$group0' if n % 2 else None, internal=n == 5, description='appointment %d' % n, **t), 'item%d' % n)
    call('trial', 'addVisitScheduleItem', dict(token='AT', mode='TAG_DURATION', startTagId='$tag3', duration=7200, offsetSeconds=86400 * 7, notify=True, visitId='$visit1', description='appointment by attribute', **t), 'item_tag')
    for n, (day, a, b, s) in enumerate([(0, 8, 13, 0), (0, 10, 14, 1), (1, 13, 17, 0), (40, 9, 12, None), (2, 8, 12, 0), (-3, 8, 12, 2), (3, 8, 12, None)]):
        call('staff', 'addDutyRosterTurn', dict(title='duty %d' % n, calendar=['ward', 'lab'][n % 2], selfAllocatable=s is None, start=d(day, a), stop=d(day, b), staffId=None if s is None else '$staff%d' % s, visitScheduleItemId='$item%d' % (n + 1) if n < 2 else None, comment='duty', **t))
    inquiry_fields = [f for f in ('single_line_text', 'multi_line_text', 'select_one_dropdown', 'select_one_radio_h', 'select_one_radio_v', 'autocomplete', 'select_many_h', 'select_many_v', 'select_matrix_one', 'select_matrix_many', 'checkbox', 'integer', 'float',
                                  'integer_unit', 'date', 'timestamp', 'time', 'sketch', 'file')]
    for n, f in enumerate(inquiry_fields):
        call('trial', 'addInquiry', dict(category='form %d' % (1 + n // 10), active=True, activeSignup=True, position=n + 1, optional=True, excelValue=True, excelDate=False, fieldId='$field_' + f, jsVariableName='inquiry%d' % n, ref='i%d' % n, **t), 'inquiry_' + f)
    for e, (name, visits, groups, repeat) in enumerate([('PW all fields', ['$visit0', '$visit1'], [], False), ('PW follow-up', ['$visit2'], ['$group0'], False), ('PW events', [], [], True), ('PW final', ['$visit4'], [], False), ('PW series', [], [], False), ('PW empty', [], [], False)]):
        call('trial', 'addEcrf', dict(name=name, title=name + ' title', active=True, revision='1', enableBrowserFieldCalculation=True, charge=12.5, visitIds=visits, groupIds=groups, repeatable=repeat, **t), 'ecrf%d' % e)
        for n, f in enumerate(inquiry_fields if e == 0 else inquiry_fields[:1] + inquiry_fields[10:13] + inquiry_fields[14:15] if e < 5 else []):
            calculated = e == 0 and f == 'float'
            call('trial', 'addEcrfField', dict(section='series' if e == 4 else 'section %d' % (1 + n // 10), series=e == 4, position=n + 1, ref='r%d' % n, optional=True, auditTrail=True, reasonForChangeRequired=f == 'integer', notify=calculated,
                 ecrfId='$ecrf%d' % e, fieldId='$field_' + f, jsVariableName='v%d' % n, jsValueExpression='function($integer) { return $integer / 2.0; }'.replace('$integer', 'v11') if calculated else None,
                 jsOutputExpression="function(v12) { return 'half of the number: ' + v12; }" if calculated else None, **t), 'ecrf%d_%s' % (e, f))
    links('trial', 'TRIAL_HYPERLINK', ['trial_related_resource', 'trial_related_sop'], trialId='$trial')
    journal('trial', 'TRIAL_JOURNAL', trialId='$trial')
    files('trial', 'TRIAL_DOCUMENT', trialId='$trial')
    sql("update trial set status_fk = %d where name like 'PW %%'" % ref('trial_status_type', 'started'))


def value(f, n):
    """an entered value for a field"""
    return {'single_line_text': dict(textValue='text %d' % n), 'multi_line_text': dict(textValue='line 1\nline %d' % n), 'checkbox': dict(booleanValue=n % 2 == 0), 'integer': dict(longValue=100 + n), 'float': dict(floatValue=50.0 + n / 2), 'integer_unit': dict(longValue=5 + n, unitId='$unit1'),
            'date': dict(dateValue=d(-30 - n)), 'timestamp': dict(timestampValue=d(3 + n, 9)), 'time': dict(timeValue='1970-01-01 10:30:00'), 'sketch': {}, 'file': dict(fileValue=dict(fileName='value.txt', mimeType='text/plain', datas=TEXT)),
            'autocomplete': dict(textValue='valueA'), 'select_many_h': dict(selectionValueIds=['$value_select_many_h_A', '$value_select_many_h_C']), 'select_many_v': dict(selectionValueIds=['$value_select_many_v_B']),
            'select_matrix_one': dict(selectionValueIds=['$value_select_matrix_one_11', '$value_select_matrix_one_23']), 'select_matrix_many': dict(selectionValueIds=['$value_select_matrix_many_11', '$value_select_matrix_many_12'])
            }.get(f) if not f.startswith('select_one') else dict(selectionValueIds=['$value_%s_%s' % (f, 'ABC'[n % 3])])


def probands():
    for n, last in enumerate(('Subject', 'Second', 'Third', 'Fourth', 'Fifth', 'Sixth', 'Seventh', 'Write')):
        call('proband', 'addProband', dict(person=True, blinded=False, firstName='Pw%d' % n, lastName=last, dateOfBirth='19%d-05-05 00:00:00' % (60 + n), gender=['FEMALE', 'MALE'][n % 2], citizenship='Austria', departmentId=DEPARTMENT,
             categoryId=ref('proband_category', 'test'), comment='comment', physicianId='$staff1', rating=3, ratingMax=5, childIds=['$proband1'] if n == 7 else []), 'proband%d' % n)
    call('proband', 'addProband', dict(person=False, blinded=False, animalName='Pw animal', dateOfBirth='2024-05-05 00:00:00', gender='FEMALE', departmentId=DEPARTMENT, categoryId=ref('proband_category', 'new_animal')), 'animal')
    alpha, ops, asp = first('alpha_id', 7), first('ops_code', 7), first('asp', 7)
    for n in range(2):
        p = dict(probandId='$proband%d' % n)
        for k, (type, a, b) in enumerate([('vacation', -300, -285), ('sick', -2, 5), ('no_time', 40, 50), ('vacation', 60, 65), ('other_trial', -100, -90), ('sick', -60, -59)]):
            call('proband', 'addProbandStatusEntry', dict(typeId=ref('proband_status_type', type), start=d(a), stop=d(b), comment='status %d' % k, **p))
        for k, type in enumerate(('home', 'other')):
            call('proband', 'addProbandAddress', dict(countryName='Austria', zipCode='8010', cityName='Graz', streetName='Probenweg', houseNumber=str(k + 1), deliver=k == 0, typeId=ref('address_type', type), **p))
        for k, (type, v) in enumerate([('home_phone_number', '+433162222001'), ('other_email_address', 'subject%d@example.org' % n), ('mobile_phone_number', '+436641234500'), ('business_phone_number', '+433162222002'), ('business_email_address', 'work%d@example.org' % n), ('web_page_url', 'http://example.org/p')]):
            call('proband', 'addProbandContactDetailValue', dict(value=v, notify=k == 1, typeId=ref('contact_detail_type', type), **p))
        for k, tag in enumerate(('social_security_number', 'subject_id', 'unique_id', 'subject_id', 'subject_id', 'subject_id')):
            call('proband', 'addProbandTagValue', dict(value='S%d%d' % (n, k), tagId=ref('proband_tag', tag), **p))
        for k in range(2):
            call('proband', 'addBankAccount', dict(accountHolderName='Pw Subject', accountNumber='123456%d%d' % (n, k), bankCodeNumber='20815', bankName='Steiermaerkische Bank', active=k == 0, **p), 'bank%d%d' % (n, k))
        for k in range(6):
            call('proband', 'addDiagnosis', dict(codeId=alpha[k], start=d(-1000 + k * 100), stop=d(-950 + k * 100) if k else None, comment='diagnosis %d' % k, **p), 'diagnosis%d%d' % (n, k))
            call('proband', 'addProcedure', dict(codeId=ops[k], start=d(-800 + k * 100, 9), stop=d(-800 + k * 100, 11), comment='procedure %d' % k, **p), 'procedure%d%d' % (n, k))
            call('proband', 'addMedication', dict(aspId=asp[k], substanceIds=[], start=d(-700 + k * 50), doseValue=1.5 * k + 1, doseUnit='mg', comment='medication %d' % k, diagnosisId='$diagnosis%d0' % n if k == 0 else None, procedureId='$procedure%d0' % n if k == 1 else None, **p))
        journal('proband', 'PROBAND_JOURNAL', **p)
        files('proband', 'PROBAND_DOCUMENT', **p)
        call('proband', 'setProbandImage', dict(id='$proband%d' % n, version='$proband%d.version' % n, **PICTURE))
    for n in range(7):
        call('trial', 'addProbandListEntry', dict(trialId='$trial', probandId='$proband%d' % n, position=n + 1, groupId='$group%d' % (n % 2) if n < 5 else None, rating=3, ratingMax=5), 'entry%d' % n)
        # the first status is that of now: before DAY - 30, as if the walk was prepared long ago
        sql("update proband_list_status_entry set real_timestamp = '%s' where list_entry_fk = ${entry%d}" % (d(-30 + n), n))
        for k, s in enumerate((['contacted', 'acceptance', 'ic_signed', 'screening_ok', 'ongoing'] if n < 5 else ['contacted', 'cancelled'])[:7 - n]):
            call('trial', 'addProbandListStatusEntry', dict(reason='reason %d' % k, realTimestamp=d(-20 + n + k, 8), statusId=ref('proband_list_status_type', s), listEntryId='$entry%d' % n))
        tags = ('select_one_dropdown', 'date', 'single_line_text', 'timestamp', 'checkbox', 'integer', 'float')
        call('trial', 'setProbandListEntryTagValues', probandListEntryTagValuesIns=[dict(listEntryId='$entry%d' % n, tagId='$tag%d' % k, **value(f, n)) for k, f in enumerate(tags)], force=True)
    call('trial', 'addProbandListEntry', dict(trialId='$write_trial', probandId='$proband7', position=1), 'write_entry')
    for n in range(2):
        for k, f in enumerate(('single_line_text', 'multi_line_text', 'select_one_dropdown', 'select_one_radio_h', 'select_one_radio_v', 'autocomplete', 'select_many_h', 'select_many_v', 'select_matrix_one', 'select_matrix_many', 'checkbox', 'integer', 'float', 'integer_unit', 'date', 'timestamp', 'time', 'file')):
            call('proband', 'setInquiryValues', inquiryValuesIns=[dict(probandId='$proband%d' % n, inquiryId='$inquiry_' + f, **value(f, n))], force=True)
    for n in range(8):
        call('proband', 'addMoneyTransfer', dict(probandId='$proband%d' % (n % 2), bankAccountId='$bank%d0' % (n % 2) if n % 4 < 2 else None, method='WIRE_TRANSFER' if n % 4 < 2 else 'PETTY_CASH', transactionTimestamp=d(-20 + n, 10), amount=10.25 * (n + 1), reasonForPayment='reason %d' % n if n % 4 < 2 else None,
             reference='reference %d' % n if n % 4 < 2 else None, costType=['travel', 'fee'][n % 2], paid=n != 2, trialId='$trial', showComment=True, comment='comment'))
    fields_entered = ('single_line_text', 'multi_line_text', 'select_one_dropdown', 'select_one_radio_h', 'select_one_radio_v', 'autocomplete', 'select_many_h', 'select_many_v', 'select_matrix_one', 'select_matrix_many', 'checkbox', 'integer', 'float', 'integer_unit', 'date', 'timestamp', 'time', 'file')
    progress = ref('ecrf_status_type', 'in_progress')
    for k, (entry, e, visit, repeat, statuses) in enumerate([(0, 0, 0, None, []), (1, 0, 0, None, ['validated', 'complete']), (0, 1, 2, None, ['validated', 'complete']), (0, 2, None, 0, []), (0, 2, None, 1, []), (0, 3, 4, None, ['validated', 'complete', 'complete_verified']), (0, 4, None, None, []), (2, 0, 0, None, []), (2, 3, 4, None, ['validated', 'complete', 'complete_verified', 'complete_signed'])]):
        key = dict(probandListEntryId='$entry%d' % entry, ecrfId='$ecrf%d' % e, visitId=None if visit is None else '$visit%d' % visit, repeatIndex=repeat)
        call('trial', 'setEcrfStatusEntry', save='status%d' % k, version=0, ecrfStatusTypeId=progress, **key)
        entered = fields_entered if e == 0 else ('single_line_text', 'checkbox', 'integer', 'float', 'date')
        values = lambda fields, index: [dict(ecrfFieldId='$ecrf%d_%s' % (e, f), listEntryId=key['probandListEntryId'], visitId=key['visitId'], repeatIndex=repeat, index=index, **value(f, k)) for f in fields]
        # a row of a series is entered at once, other fields one by one, so that one refused value does not lose the others
        for v in [values(entered, index) for index in (0, 1)] if e == 4 else [values([f], None) for f in entered]:
            call('trial', 'setEcrfFieldValues', force=True, ecrfFieldValuesIns=v)
        for queue, s in (('ANNOTATION', 'annotation'), ('QUERY', 'query_new')) if not statuses else ():
            call('trial', 'addEcrfFieldStatusEntry', dict(comment=queue.lower(), statusId=ref('ecrf_field_status_type', s), listEntryId=key['probandListEntryId'], ecrfFieldId='$ecrf%d_integer' % e, visitId=key['visitId'], repeatIndex=repeat, index=0 if e == 4 else None), 'issue%d' % k, queue=queue)
        for s in statuses:
            call('trial', 'getEcrfStatusEntry', save='status%d' % k, **key)
            call('trial', 'setEcrfStatusEntry', save='status%d' % k, ecrfStatusEntryId='$status%d' % k, version='$status%d.version' % k, ecrfStatusTypeId=ref('ecrf_status_type', s), **key)
    for n, (type, definition) in enumerate((('LINE', '{"ecrfId":${ecrf0},"dateFieldId":${ecrf0_date},"valueFieldIds":[${ecrf0_integer},${ecrf0_float}]}'), ('TIMELINE', '{"ecrfId":${ecrf2},"startDateFieldId":${ecrf2_date},"labelFieldId":${ecrf2_single_line_text}}'))):
        call('trial', 'addEcrfChart', dict(trialId='$trial', title='chart %d' % n, type=type, definition=definition))


def bookings():
    for n, (day, a, b, owner) in enumerate([(0, 9, 12, dict(trialId='$trial')), (0, 10, 13, dict(probandId='$proband0')), (1, 9, 12, dict(courseId='$course0')), (-7, 9, 17, dict(trialId='$trial', probandId='$proband0')), (20, 9, 17, dict(courseId='$course0')), (2, 13, 15, dict(trialId='$trial')), (3, 9, 12, dict(trialId='$trial', probandId='$proband1')), (30, 9, 12, dict(courseId='$course1'))]):
        for i in range(2):
            call('inventory', 'addInventoryBooking', dict(calendar=['room', 'device'][n % 2], start=d(day, a + i), stop=d(day, b + i), comment='booking %d' % n, inventoryId='$inventory%d' % i, onBehalfOfId='$staff%d' % (n % 2), **owner))


def mails():
    for n, name in enumerate(('PW mail', 'PW write mail')):
        call('massMail', 'addMassMail', dict(name=name, description='description', departmentId=DEPARTMENT, start=d(5), statusId=ref('mass_mail_status_type', 'paused'), storeMessages=True, typeId=ref('mass_mail_type', 'newsletter'), trialId='$trial', fromAddress='from@example.org', fromName='From', locale='en', maleSalutation='Mr.',
             femaleSalutation='Ms.', subjectFormat='subject', textTemplate='text', replyToAddress='reply@example.org', replyToName='Reply', otherTo='nobody@example.org', html=False), 'mail%d' % n)
    call('massMail', 'addMassMailRecipients', massMailId='$mail0', probandIds=['$proband%d' % n for n in range(7)])
    journal('mail', 'MASS_MAIL_JOURNAL', massMailId='$mail0')
    files('mail', 'MASS_MAIL_DOCUMENT', massMailId='$mail0')


def users():
    walk = int(psql("select id from users where name = 'walk'"))
    for name, save in (('pw_user', 'user'), ('pw_write_user', 'write_user')):
        call('tools', 'addUser', dict(name=name, departmentId=DEPARTMENT, identityId='$staff%d' % (1 if save == 'user' else 3), parentId=None, locale='en', timeZone='UTC', authMethod='LOCAL', decrypt=True, showTooltips=True, **{'enable%sModule' % m: True for m in ('Inventory', 'Staff', 'Course', 'Trial', 'InputField', 'Proband', 'MassMail', 'User', 'Department')}),
             save, newPassword=dict(password='walk-password', expires=True, validityPeriod='TEN_YEARS', limitLogons=False, limitWrongPasswordAttempts=False, prolongable=True), plainDepartmentPassword='walk-department')
        journal('user', 'USER_JOURNAL', userId='$' + save)
    journal('walk user', 'USER_JOURNAL', userId=walk)
    for n in range(2):
        call('tools', 'issueJwt', validityPeriodSecs=8640000, description='token %d' % n)
    journal('site', 'DEPARTMENT_JOURNAL', departmentId=DEPARTMENT)
    files('site', 'DEPARTMENT_DOCUMENT', departmentId=DEPARTMENT)


def codes():
    """a second trial with a list of randomization codes, two of them drawn"""
    t = '$codes_trial'
    call('trial', 'addProbandListEntryTag', dict(trialId=t, fieldId='$field_single_line_text', title='code', position=1, optional=True, randomize=True, ref='code'), 'code_tag')
    for n in range(2):
        call('trial', 'addProbandListEntry', dict(trialId=t, probandId='$proband%d' % n, position=n + 1), 'code_entry%d' % n, randomize=True)


def jobs():
    """finished jobs, written to the table: a job added by the service would start a process"""
    for owner, type, id in (('trial', 'export_proband_list', '${trial}'), ('proband', 'perform_proband_deferred_delete', '${proband0}'), ('input_field', 'export_input_field', '${field_select_one_dropdown}'), ('department', 'send_mass_mails', str(DEPARTMENT))):
        for n in range(MANY):
            sql("insert into job (id, encrypted_file, status, job_output, modified_timestamp, version, type_fk, modified_user_fk, %s_fk) select nextval('hibernate_sequence'), false, '%s', 'output of the job', '%s', 0, t.id, u.id, %s "
                "from job_type t, users u where u.name = 'walk' and t.name_l10n_key = '%s'" % (owner, ['OK', 'FAILED'][n % 2], d(-n, 8), id, type))


def searches():
    """a saved search of each module that finds everything"""
    for module, prefix in (('INVENTORY', 'inventory'), ('STAFF', 'staff'), ('COURSE', 'course'), ('TRIAL', 'trial'), ('PROBAND', 'proband'), ('INPUT_FIELD', 'inputfield'),
                                   ('USER', 'user'), ('MASS_MAIL', 'massmail'), ('DEPARTMENT', 'department')):
        property = int(psql("select id from criterion_property where module = '%s_DB' and lower(property) = '%s.id'" % (module, prefix)))
        call('search', 'addCriteria', dict(module=module + '_DB', label='PW search', category='page walk', comment='finds everything', loadByDefault=False), 'criteria_' + prefix,
             newCriterions=[dict(position=1, propertyId=property, restrictionId=int(psql("select id from criterion_restriction where restriction = 'TRUE'")))])


def columns():
    """the user walk sees the column of the row togglers of every table; some tables hide it by default"""
    webapp = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../../web/src/main/webapp')
    for folder, _, files in sorted(os.walk(webapp)):
        for name in sorted(f for f in files if f.endswith('.xhtml')):
            with open(os.path.join(folder, name), encoding='utf-8') as f:
                page = f.read()
            for table in re.finditer(r'<p:dataTable\b[^>]*?\bid="([^"]+)".*?</p:dataTable>', page, re.S):
                column = re.search(r'visibleDefault" value="false"(?:(?!</p:column>).)*?value="#\{([^}]*)\}"(?:(?!</p:column>).)*?<p:rowToggler', table.group(), re.S)
                if column:
                    full = next(x for x in re.findall(r'name="dataTableId"\s+value="([^"]*)"', page) if x.endswith(':' + table.group(1)))
                    module = name.replace('Searcher.xhtml', '').lower()
                    for t in [full] if '#{' not in full else [re.sub(r'#\{.*\}', module + '%s_result_list' % p, full) for p in ('', '_picker')]:
                        call('user', 'setDataTableColumns', userId='$walk_user', columns=[dict(tableName=t, columnName=column.group(1), visible=True)])


if __name__ == '__main__':
    CALLS.append(dict(ids=dict(department=DEPARTMENT, walk_user=int(psql("select id from users where name = 'walk'")))))
    staff()
    inventory()
    fields()
    trial()
    course()
    probands()
    bookings()
    mails()
    users()
    codes()
    jobs()
    searches()
    columns()
    print('\n'.join(json.dumps(c) for c in CALLS))
