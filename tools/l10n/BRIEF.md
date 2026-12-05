# Translator brief: Phoenix CTMS UI and notification texts

Phoenix CTMS is a clinical trial management system used at hospitals and research sites: trials, probands (trial participants), staff, eCRFs, visits, courses, inventory, reimbursements. The users are investigators, study nurses, data managers and administrators. Translate for them: professional, concise, correct clinical-research terminology of the target language. Use the formal/polite form of address where the language has one (vous, Sie, usted, Vy, Pan/Pani forms, polite Japanese/Korean). Prefer neutral wording.

The existing translations (CUR) were raw machine translation of OLD English texts. Many are wrong: wrong domain terms ("proband" as proposer/candidate or as the genetics term, "site" as "department", "order" as purchase order), English left untranslated, garbage punctuation (a trailing " ."), or they translate an older English text that has changed since. EN is always the authority; DE is the hand-written German UI and helps you see what a term means.

## Input format

Each item:

    #123 [bundle|key] MF
    EN: English source (newlines appear as \n)
    DE: German translation (reference only)
    CUR: current translation in your language, if any

## Output format

One line per item, every item of the part, in the same order:

    #123 <translation>

- Write the full translation on one line; encode a newline as `\n` exactly where EN has `\n`.
- `#123 =` means "keep CUR unchanged". Use it only when CUR is a fully correct, natural translation of the CURRENT EN text that already uses your glossary terms. When in doubt, write a new translation.
- No other lines, no commentary, no code fences.

## Rules (a validator checks them; violations are sent back)

1. Placeholders: keep every `{0}`, `{1}`, ... and every named one like `{root}`, `{format}` exactly; you may reorder them for grammar. Keep formats verbatim: `{0,number,#,##0.00}`, `{1,number,integer}`. In `{1,choice,0#no steps|1#1 step|1<{1,number,integer} steps}` keep the selectors (`0#`, `1#`, `1<`) and nested placeholders, translate only the words.
2. Items marked MF are Java MessageFormat patterns: every apostrophe you write must be doubled (`l''utilisateur`, `n''est`). If EN quotes something with `''{0}''`, quote it the same way or with your language's quotation marks (they need no doubling, e.g. « », „ “, 「」). Items WITHOUT MF: a plain apostrophe is written once.
3. Keep HTML tags and attributes, entities (`&nbsp;`), URLs, file names, CSS/JavaScript code, Velocity/`$` variables, and technical tokens (ICD-10, OPS, ATC, eCRF, JSON, CSV, XLS, PDF, ID, OTP, REST, JWT, LDAP, SMTP, Signup, Phoenix CTMS) unchanged. In JavaScript snippets translate only the `//` comments.
4. Keep the leading/trailing characters: a trailing `:`, `*:`, ` (`, `...`, leading `#` (it means "count of"), spaces, `\n`. Keep the same number of `\n` as EN.
5. Capitalization follows EN where your language allows: exception and status messages that start lowercase in EN start lowercase in your translation (they get composed into sentences); title-cased EN headers are normal headers in your language (no English Title Case in languages that do not use it).
6. Length: these are UI labels, buttons, column headers and tooltips. Keep them about as short as EN; no added explanations.
7. Be consistent: use the glossary terms of your language for every occurrence, also in CUR texts you keep.
8. Items whose EN is a large prompt for a language model (keys `*_prompt_template`) are translated completely, keeping every `{name}` and every symbol (∧ ∨ ∩ ∪ ∖, %, _) exactly. Exception: `{article}` is replaced by the English article "a"/"an" at runtime; leave it out of your translation.
9. Holiday names (ctsms-holidays) are the usual names of these (mostly Austrian/German Christian and civic) holidays in your language.
10. Text in angle brackets that is not an HTML tag, like `<blank eCRF>`, `<no file>`, `<select trial>`, `<part of the name>`, is UI text: translate it and keep the brackets.
11. A value like `Group \ Visit` contains a literal backslash: keep it single as shown.
