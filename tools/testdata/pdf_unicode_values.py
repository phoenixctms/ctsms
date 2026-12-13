"""Fills the PDF-UNICODE test trial (setup from PdfUnicodeSetup.java, imported into the trial) with a proband, a list entry
and values for every eCRF field, inquiry and proband list attribute, in Czech, Latvian, Lithuanian and German with
>= <= != signs, so the filled eCRF, inquiry and proband list attribute PDFs show every special character.

py pdf_unicode_values.py <trial id> <department id> <proband category id>

Prints the proband and list entry ids. Uses rest.py (see its environment variables). The proband is fictitious.
"""
import sys

from rest import call, rows

TEXT = 'Pacientka se cítí lépe (č ř ě ů); ķermenis ā ē ī ū ļ ņ; ąžuolas ę ė į ų; ≥ 1, ≤ 5, ≠ 3'
AREA = ('cs: Příliš žluťoučký kůň úpěl ďábelské ódy. Řeřicha, čtvrť, ůl, ňadra, ďolík.\n'
        'lv: Glāžšķūņu rūķīši dzērumā čiepj Baha koncertflīģeļu vākus. Ķēķis, ļauns, ņaudēt.\n'
        'lt: Įlinkdama fechtuotojo špaga sublykčiojusi pragręžė apvalų arbūzą. Ąžuolas, ęsti, ėjo, įėjimas, ųžuolas.\n'
        'de: Größere Änderungen der Übelkeit; Maße ≥ 10 cm und ≤ 20 cm, Gewicht ≠ 0 kg.')


def value(field, selections):
    """The value of an input field (by its name key, see PdfUnicodeSetup.java)."""
    name = field['nameL10nKey']
    ids = {s['nameL10nKey']: s['id'] for s in field.get('selectionSetValues') or []}
    if name in ('pu.text',):
        return {'textValue': TEXT}
    if name == 'pu.area':
        return {'textValue': AREA}
    if name == 'pu.date':
        return {'dateValue': '2026-12-01 00:00:00'}
    if name == 'pu.float':
        return {'floatValue': 123.5}
    if name == 'pu.check':
        return {'booleanValue': True}
    if ids:
        return {'selectionValueIds': [ids[name + '.v' + str(i)] for i in selections.get(name, [1])]}
    sys.exit('no value for field ' + name)


def main():
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    trial_id, department_id, category_id = (int(a) for a in sys.argv[1:])
    proband = call('POST', 'proband', {'person': True, 'blinded': False, 'firstName': 'Žaneta', 'lastName': 'Čermáková-Ķēniņa',
                                       'dateOfBirth': '1980-05-17 00:00:00', 'gender': 'FEMALE', 'departmentId': department_id,
                                       'categoryId': category_id, 'comment': 'PDF Unicode test proband (fictitious)'})
    # after the last position (positions can have gaps, so not the entry count): the entry with the highest position;
    # total=true: all list entries of the trial (the parameter is required)
    last = rows(call('GET', 'trial/%d/list/probandlistentry?total=true&d=position&s=1' % trial_id))
    position = (last[0]['position'] if last else 0) + 1
    entry = call('POST', 'probandlistentry', {'trialId': trial_id, 'probandId': proband['id'], 'position': position})
    print('proband %d, list entry %d' % (proband['id'], entry['id']))

    values = []
    for f in rows(call('GET', 'trial/%d/list/ecrffield?sort=true' % trial_id)):
        v = value(f['field'], {'pu.radio': [2], 'pu.many': [1, 3], 'pu.dropdown': [3]})
        v.update({'listEntryId': entry['id'], 'ecrfFieldId': f['id']})
        v.setdefault('booleanValue', False)
        values.append(v)
    call('PUT', 'ecrffieldvalue', values)
    print('%d eCRF values' % len(values))

    values = []
    for q in rows(call('GET', 'trial/%d/list/inquiry?sort=true' % trial_id)):
        v = value(q['field'], {'pu.radio': [1], 'pu.many': [2]})
        v.update({'probandId': proband['id'], 'inquiryId': q['id']})
        v.setdefault('booleanValue', False)
        values.append(v)
    call('PUT', 'inquiryvalue', values)
    print('%d inquiry values' % len(values))

    values = []
    for t in rows(call('GET', 'trial/%d/list/probandlistentrytag' % trial_id)):
        v = value(t['field'], {'pu.radio': [3], 'pu.many': [1, 2, 3]})
        v.update({'listEntryId': entry['id'], 'tagId': t['id']})
        v.setdefault('booleanValue', False)
        values.append(v)
    call('PUT', 'probandlistentrytagvalue', values)
    print('%d proband list attribute values' % len(values))


if __name__ == '__main__':
    main()
