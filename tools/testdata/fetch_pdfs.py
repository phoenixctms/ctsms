"""Downloads the eCRF, inquiry and proband list attribute PDFs (filled and blank) of list entries and probands into a folder,
e.g. to compare the PDFs of two builds with ComparePdfs.java.

py fetch_pdfs.py <out folder> --list-entries <id>... [--probands <id>...] [--only <file name part>]

Files: ecrf_<list entry>[_blank].pdf, tags_<list entry>[_blank].pdf, inquiries_<proband>[_blank].pdf; an error response is
written to <file>.err. Uses rest.py (see its environment variables).
"""
import argparse
import os
import time

from rest import request


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('out')
    parser.add_argument('--list-entries', nargs='*', default=[])
    parser.add_argument('--probands', nargs='*', default=[])
    parser.add_argument('--only')
    args = parser.parse_args()
    os.makedirs(args.out, exist_ok=True)
    jobs = []
    for le in args.list_entries:
        for blank in ('false', 'true'):
            suffix = '_blank' if blank == 'true' else ''
            jobs.append(('ecrf_%s%s.pdf' % (le, suffix), 'ecrfstatusentry/%s/ecrfpdf?blank=%s' % (le, blank)))
            jobs.append(('tags_%s%s.pdf' % (le, suffix), 'probandlistentry/%s/tagvalues/pdf?blank=%s' % (le, blank)))
    for p in args.probands:
        for blank in ('false', 'true'):
            suffix = '_blank' if blank == 'true' else ''
            jobs.append(('inquiries_%s%s.pdf' % (p, suffix), 'proband/%s/inquiryvalues/pdf?blank=%s' % (p, blank)))
    if args.only:
        jobs = [j for j in jobs if args.only in j[0]]
    errors = 0
    start = time.time()
    for name, path in jobs:
        status, data = request('GET', path, accept='application/pdf')
        pdf_file = os.path.join(args.out, name)
        err_file = pdf_file + '.err'
        # remove the result of an earlier run, so a stale PDF is not compared as this run's
        for stale in (pdf_file, err_file):
            if os.path.exists(stale):
                os.remove(stale)
        if status >= 400:
            errors += 1
            with open(err_file, 'w', encoding='utf-8') as f:
                f.write('%s %s' % (status, data.decode('utf-8', 'replace')[:500]))
        else:
            with open(pdf_file, 'wb') as f:
                f.write(data)
    print('%d PDFs, %d errors, %.0f s' % (len(jobs), errors, time.time() - start))


if __name__ == '__main__':
    main()
