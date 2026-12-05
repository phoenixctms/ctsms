// Claude Code workflow script: translates the bundles and e-mail templates of one or more languages with agents.
// Run it with the Workflow tool, with the args batchargs.py prints:
// {tools: "<absolute path of tools/l10n>", langs: [{code: "pt", name: "Portuguese", model: "opus", parts: ["part01", ...]}]}
// (model: the translator model of languages.txt; parts: the partNN files extract.py wrote to work/<code>/).
// See README.md for the steps before and after.
export const meta = {
  name: 'ctsms-translate-batch',
  description: 'Translate the ctsms bundles and e-mail templates of some languages (glossary, bundle parts, templates)',
  phases: [
    { title: 'Glossary', detail: 'one agent per language writes the term glossary, unless it exists' },
    { title: 'Translate', detail: 'agents translate/review groups of 4 bundle parts each' },
    { title: 'Templates', detail: 'one agent per language translates the e-mail templates' },
  ],
}

const S = args.tools
const REPO = S.replace(/[\\/]tools[\\/]l10n[\\/]?$/, '')
const RESULT = {
  type: 'object',
  properties: {
    done: { type: 'array', items: { type: 'string' } },
    problems_left: { type: 'integer' },
    notes: { type: 'string' },
  },
  required: ['done', 'problems_left', 'notes'],
}

const common = (L) => `You are a professional translator into ${L.name} (language code ${L.code}) for Phoenix CTMS, a clinical trial management system.
Tools folder: ${S} (call it S). Read ${S}\\BRIEF.md first and follow it exactly.
Write every file with the Write tool (never with Bash heredocs or echo: the Bash tool corrupts backslashes). Run commands with the Bash tool as: cd "${S.replace(/\\/g, '/')}" && py <script> ...
Do not modify anything in ${REPO} outside S\\work and S\\glossary.`

const glossaryPrompt = (L) => `${common(L)}

Task: build the term glossary for ${L.name}, unless ${S}\\glossary\\${L.code}.txt exists already (then just return).
Read ${S}\\glossary\\en.txt (English term | German UI term | meaning) and, as examples of the expected depth, one or two finished glossaries in ${S}\\glossary. For orientation you may grep the existing ${L.name} texts in ${S}\\work\\${L.code}\\part*.txt (lines starting with "CUR:"), but they are unreliable machine translation.
Write ${S}\\glossary\\${L.code}.txt with one line per English term: "English term | ${L.name} term(s) | short note on usage (gender, plural, when to keep the English word)". Choose the established clinical-research and hospital-software terminology of ${L.name}: for a trial participant ("proband") prefer the regulatory term of ${L.name} clinical trial law/ICH GCP (e.g. the equivalent of "trial subject"/"participant"), and for an "eCRF issue" a native term for a data clarification request rather than the English word "query". Also add 15-30 further recurring UI terms you see in the parts (e.g. save, delete, add, open, pick, search, export, record, entry, ID, tooltip phrasing "Click this button to ..."), with their ${L.name} rendering, so all translators word the UI the same way.
Return done=["glossary"], problems_left=0, notes = the 10 most important term decisions in one line.`

const partPrompt = (L, parts) => `${common(L)}

Also read the glossary ${S}\\glossary\\${L.code}.txt and use its terms consistently.

Task: translate these parts, one after the other: ${parts.join(', ')}.
For each part P: read ${S}\\work\\${L.code}\\P.txt, write the result to ${S}\\work\\${L.code}\\P.out in the output format of BRIEF.md (every item, in order). Translate faithfully from EN, judge each CUR strictly (keep it with "=" only if it is fully correct for the current EN and uses the glossary terms).
A P.out may already exist from an interrupted earlier run and may be incomplete: run checkpart first; if it is complete with 0 problems keep it, otherwise review/complete it.
Then run: py checkpart.py ${L.code} P
It lists problems (missing items, placeholder/apostrophe/HTML/colon errors). Fix them by rewriting the affected lines of P.out, and run it again until it reports 0 problems.
Large parts: you may write P.out in several steps, but the final file must contain every item once.
Return done = the parts that end with 0 problems, problems_left = total problems left, notes = recurring difficulties or term decisions you had to make (one or two lines).`

const templatePrompt = (L) => `${common(L)}

Also read the glossary ${S}\\glossary\\${L.code}.txt.

Task: translate the notification and OTP e-mail templates into ${L.name}.
List them with: ls ${REPO.replace(/\\/g, '/')}/core/src/main/resources/*-fr.vsl  (each English template is the same name without "-fr", e.g. ctsms-notification-useraccount.vsl; the German one ends in -de.vsl and is hand-written, use it only to understand meaning).
For each template T: read the English T.vsl (the authority), the German T-de.vsl, and the current T-${L.code}.vsl if it exists (it may be an outdated machine translation). Write ${S}\\work\\${L.code}\\vsl\\T-${L.code}.vsl.
Rules: the translation must have EXACTLY the same number of lines as the English template, line by line (line N translates line N; an empty line stays empty). Copy every Velocity construct verbatim: $variables, \${...}, $!{...}, method calls like $string_utils.urlEncode(...), #if(...), #elseif(...), #{else}, #else, #end, #set(...), #foreach(...), ## comments, URLs and HTML. Translate only the human text, including text inside #if/#else branches. Keep the indentation and the bullet layout ("   • Label:   $value"); pad labels with spaces so the values line up as in English. Use the polite form of address and a natural greeting/closing in ${L.name}. Text in a non-Latin script may directly follow a $variable.
Then run: py vslcheck.py ${L.code}   (it writes the problems to ${S}\\work\\${L.code}\\vsl_errors.txt). Fix and rerun until it reports "templates bad 0".
Return done = the template names written, problems_left = number of bad templates, notes = one line.`

const groups = (parts) => {
  const g = []
  for (let i = 0; i < parts.length; i += 4) g.push(parts.slice(i, i + 4))
  return g
}

return await pipeline(
  args.langs,
  (L) => agent(glossaryPrompt(L), { label: `glossary:${L.code}`, phase: 'Glossary', schema: RESULT, model: L.model }),
  (gl, L) => parallel([
    ...groups(L.parts).map((g) => () => agent(partPrompt(L, g), { label: `${L.code}:${g[0]}-${g[g.length - 1]}`, phase: 'Translate', schema: RESULT, model: L.model })),
    () => agent(templatePrompt(L), { label: `${L.code}:templates`, phase: 'Templates', schema: RESULT, model: L.model }),
  ]).then((rs) => ({ lang: L.code, glossary: gl, results: rs })),
)
