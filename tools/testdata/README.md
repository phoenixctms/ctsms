# testdata: test data and output checks through the setup sheets and the REST API

Tools to build test data in an instance (e.g. a test VM) and to check what it renders, without clicking through the UI.
They are kept here so a later test run can reuse them; each file says what it does in its header.

Conventions as in `tools/l10n`: Python 3 with the standard library only (`py` on Windows, `python3` on Linux), Java as
single-file source launch (Java 11+, no build step). Hosts and credentials only from environment variables or arguments,
never committed. Scratch output goes to `work/` (git-ignored).

## Files

| File | Purpose |
|---|---|
| `rest.py` | Minimal REST client: `call(method, path, body)`, `request(...)`, `rows(page)`. Environment: `CTSMS_REST_URL` (e.g. `https://<vm>/rest/`), `CTSMS_REST_USER`, `CTSMS_REST_PASSWORD`, `CTSMS_REST_INSECURE=1` for a self-signed certificate. |
| `PdfUnicodeSetup.java <out.xls>` | Writes the setup spreadsheet of a PDF test trial: 8 localized input fields of different types, selection values, an eCRF, eCRF fields in two sections, inquiries in two categories, proband list attributes, and `l10n_*` sheets with English (default), German, Czech, Latvian and Lithuanian texts, including `≥ ≤ ≠` and a long comment that wraps. |
| `pdf_unicode_values.py <trial> <department> <proband category>` | Adds a (fictitious) proband to that trial and fills every eCRF field, inquiry and proband list attribute with Czech, Latvian, Lithuanian and German text. |
| `fetch_pdfs.py <out> --list-entries ... --probands ...` | Downloads the eCRF, inquiry and proband list attribute PDFs, filled and blank. |
| `ComparePdfs.java <folder A> <folder B>` | Compares the PDFs of two folders: page counts and the text lines of each page (lines that differ only in digits, like print timestamps, count as equal). |
| `PdfToPng.java <file.pdf> [dpi] [folder]` | Renders the pages of a PDF to PNG files, to look at an export. |
| `XlsDump.java <file.xls> [rows]` | Prints the sheets of an .xls file, e.g. to check a generated or exported setup sheet. |
| `ExcelCheck.java <file.xls/.xlsx>` | Prints the cells with their formats and the page layout of an Excel file. Diff the output of two files, e.g. a template before and after its conversion to .xlsx. |

## Class paths

- POI (`ExcelCheck.java`): the `WEB-INF/lib/*` of the web application.
- jxl (`PdfUnicodeSetup.java`, `XlsDump.java`): `~/.m2/repository/net/sourceforge/jexcelapi/jxl/2.6.12/jxl-2.6.12.jar`. Write
  .xls files with jxl's default `WorkbookSettings`: with `Cp1252` settings jxl fails in `WriteAccessRecord`.
- PDFBox (`ComparePdfs.java`, `PdfToPng.java`), run in `tools/testdata`:
  `mvn -q -f ../../core/pom.xml dependency:build-classpath -Dmdep.outputFile="$PWD/work/cp.txt"`, then
  `java -cp "$(cat work/cp.txt)" ComparePdfs.java ...`.

## Example: PDF test trial

```bash
java -cp jxl-2.6.12.jar PdfUnicodeSetup.java work/pdf-unicode-setup.xls
# create a trial (REST POST trial, or in the UI), copy the .xls to the server, then import the setup into it:
sudo -u ctsms /ctsms/dbtool.sh -ie=pdf-unicode-setup.xls -id=<trial> -u=<user> -p=<password> -f
sudo -u ctsms /ctsms/dbtool.sh -iiq=pdf-unicode-setup.xls -id=<trial> -u=<user> -p=<password> -f
sudo -u ctsms /ctsms/dbtool.sh -iplet=pdf-unicode-setup.xls -id=<trial> -u=<user> -p=<password> -f
py pdf_unicode_values.py <trial> <department> <proband category>
py fetch_pdfs.py work/pdf-a --list-entries <list entry> --probands <proband>
```

The PDF texts follow the `ecrf_pdf_locale`, `inquiries_pdf_locale` and `proband_list_entry_tags_pdf_locale` settings in
`ctsms-applicationcontext.properties`, which are read on startup (restart Tomcat after changing them). To check that a change
keeps the layout of the existing PDFs, fetch the same ids from both builds and run `ComparePdfs.java` on the two folders.
