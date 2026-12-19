# Translation tools

Phoenix CTMS is translated directly in this repository (there is no Crowdin any more). These tools translate the UI bundles
(`*.properties`) and the e-mail templates (`*.vsl`) of a language from the current English with AI translator agents, check the
result and write it into the locale files. English (the root bundles) and German (`_de`) are written by hand.

## What is translated

- **Bundles:** every `*.properties` root bundle that has a `_fr` or `_de` file, in `core` and `web` (about 118 bundle families
  with about 8,200 texts). English is the root bundle without suffix; a language file is `<name>_<lang>.properties`.
- **E-mail templates:** every `core/src/main/resources/*.vsl` template that has a `-fr.vsl` file (27 notification and OTP
  templates); a language file is `<name>-<lang>.vsl`.
- **Languages:** the `supported_locales` setting of `core/src/main/resources/ctsms-settings.properties`. Each one is listed in
  `languages.txt` with its name and **translator model**: `opus` for the languages that are used or soon will be, `sonnet`
  (cheaper, much less of the usage limit) for languages not used soon, `manual` for German. The tools refuse a supported
  language that is missing there; change a language's model in this file and it applies to every later translation.

A key missing in a language falls back to English (`BundleControl.getFallbackLocale`), so a new English text is safe until it is
translated. A *changed* English text is not: the old translation stays and says something else.

## Files

| File | Purpose |
|---|---|
| `languages.txt` | Every translated language: name, translator model (`opus`/`sonnet`/`manual`), note. |
| `BRIEF.md` | The translator brief: input/output format and the rules every agent follows. |
| `glossary/en.txt` | The terms (English \| German UI term \| meaning) every language glossary covers. |
| `glossary/<lang>.txt` | The term decisions of a language (English \| translation \| usage). Agents read it; keep it when re-translating. |
| `extract.py <lang>` | Writes `work/<lang>/partNN.txt` (about 45 KB each: `#id [bundle\|key] MF`, `EN:`, `DE:`, `CUR:` lines) and `items.json`. |
| `checkpart.py <lang> <partNN>` | Validates an agent's `partNN.out` (the agents run it themselves). |
| `collect.py <lang>` | Validates all `.out` files of a language, writes `result.json` and `errors.txt` (items to redo). |
| `build.py <lang> [--dry]` | Writes the `_<lang>.properties` files in the layout of the English files (raw UTF-8). |
| `fiximg.py <lang>` | Keeps `<img src\=` where the committed file had it (run after `build.py` for a language that had files before). |
| `vslcheck.py <lang> [--install]` | Checks `work/<lang>/vsl/*.vsl` against English (line count, Velocity tokens per line); `--install` copies the good ones into the repository. |
| `VslParse.java` | Parses the templates with Velocity 1.7 and loads the bundles as UTF-8, as ctsms does. |
| `headcheck.py [lang...]` | The query agent prompts must use the same title/description/note words as the `search_query_text_llm_*_heading` labels. |
| `gaps.py [lang...] [--write]` | Update run: per language, the keys that are missing or whose English changed after the language's translation commit (git), and stale e-mail templates; `--write` prepares `work/<lang>` with only those items (the rest kept with `=`). |
| `asciicheck.py [--fix] [repository...]` | The English and German bundles must be plain ASCII: lists raw umlauts and broken characters (`--fix` escapes them). Run it in every translation run. |
| `addemptynote.py <lang>...` | Adds the query agent's empty note words (`search_query_text_llm_empty_note`); add the words of a new language to the script first. |
| `samples.py <lang> <n>` | Random changed texts: English, committed (old) and new translation, for a review. |
| `batchargs.py <lang>...` | Prints the args of `translate-batch.js` (name, translator model, parts of each language). |
| `translate-batch.js` | Claude Code workflow script that runs the agents of a batch, each language with its translator model. |
| `props.py`, `common.py` | `.properties` reading/escaping; paths and helpers. |

`work/` holds the files of a batch and is not committed (set `CTSMS_L10N_WORK` to put it elsewhere). The tools need Python 3
and git; `VslParse.java` needs Java 11 or newer.

## Translating a language

Work on a branch from master, about two languages per pull request, one commit per language.

0. `py tools/l10n/asciicheck.py`: must report 0 lines (also for the config repositories, given as arguments).
1. `py tools/l10n/extract.py <lang>` (on the current master text; extract again after English texts changed). It moves the files
   of an earlier extraction to `work/<lang>/previous`, as the ids are counted anew.
2. Run the agents: in Claude Code, run the workflow `tools/l10n/translate-batch.js` with the args of
   `py tools/l10n/batchargs.py <lang>...`. Without the Workflow tool, start the same prompts (glossary first, then 8 agents with
   4 parts each, plus one templates agent) as separate agents, with the language's translator model. An `opus` language takes
   about 9 agents and a large share of a 5-hour usage window (batches of 2 languages); a `sonnet` language much less (batches
   of 3-4). Finished parts are kept when a run stops and is resumed.
3. `py tools/l10n/collect.py <lang>`: must report 0 errors (else let an agent fix the items of `errors.txt`).
4. `py tools/l10n/build.py <lang>` (writes nothing if a text has no valid result, or was added to the English files after step 1), then `py tools/l10n/fiximg.py <lang>`.
5. `py tools/l10n/vslcheck.py <lang> --install`: must report `templates bad 0`.
6. `java -cp <velocity classpath> tools/l10n/VslParse.java . <lang>`: must report `0 failed`. The class path needs
   `velocity-1.7.jar`, `commons-collections-3.2.2.jar` and `commons-lang-2.6.jar` (in the local Maven repository after a build;
   `mvn -q -f core/pom.xml dependency:build-classpath -Dmdep.outputFile=cp.txt` lists them, too).
7. `py tools/l10n/headcheck.py <lang>` and, for a new language, `py tools/l10n/addemptynote.py <lang>`.
8. Look at `py tools/l10n/samples.py <lang> 20`, and commit only the
   `_<lang>.properties` and `-<lang>.vsl` files (and the glossary).

## Rules

- **Encoding:** the root (English) and `_de` bundles are ASCII with `\uXXXX` escapes and written by hand. All other languages are
  raw UTF-8 (`BundleControl` reads bundles as UTF-8).
- **MessageFormat:** a text whose English has `{0}` or `''` is a MessageFormat pattern: apostrophes are doubled. The other texts
  write a single apostrophe (`CommonUtil.getMessage` does not pass a text without `{` through MessageFormat: it only turns `''`
  into `'`, so a single apostrophe stays). `{article}` in the prompt templates is filled with the English "a"/"an" at run time and is left out
  in translations.
- **State diagram tooltips:** the images (`../statediagram.jsf?name=<name>`) are drawn by `StateDiagramServlet` in the language of the user, so
  their address is the same in all languages. The `<img>` tag stays byte for byte, including an existing `src\=` (`fiximg.py`).
  The status type bundles provide the state names of the diagrams: short names look best.
- **Query agent:** its prompts are translated completely. The title, description and note headings of the model's answer are
  read by the `search_query_text_llm_*_heading` labels of all languages, so a prompt must use the heading words of its own
  labels (`headcheck.py`).
- **Data, not text:** the keys in `NOT_TRANSLATED` (`common.py`) keep the English value in every language; `extract.py`
  leaves them out. These are the country presets: they must name a country of master-data `countries.txt` (English, upper
  case, e.g. `AUSTRIA`), like the `inland` setting the letters compare the address country with.
- **Templates:** the same number of lines as English, every Velocity construct unchanged, polite form of address.
- **Terms:** each language has a glossary; trial participants get the regulatory term of the language (not "proband"), the
  site is never "department", an eCRF issue is a native word for a data clarification request (not "query").

## Languages done

All languages of `languages.txt` are translated from the current English (de by hand). Since then they are kept up to date by
update runs (`gaps.py --write`, then the steps above from 2). The low-resource languages (yo, ig, ff, ln, kg) and sw need a
native speaker's review; see the notes in `languages.txt`.
