# mdedit: editing the MagicDraw model as text

Python 3 helpers to change `mda/src/main/uml/ctsms.xml` (the MagicDraw 17 project, XMI 2.1 with MagicDraw
extensions) without the MagicDraw UI, e.g. for a long list of new literals, attributes, operations,
dependencies and diagram paths, and to write `ctsms.uml` (the EMF UML2 file AndroMDA reads) from it with
`xml2uml.py` instead of MagicDraw's export.

The file is edited line by line as text, so everything not touched stays byte-identical. MagicDraw must be
closed while a script runs, otherwise its next save overwrites the edit.

## Files

| File | Purpose |
|---|---|
| `mdxmi.py` | `Model`: load/save, new ids in MagicDraw's pattern (`_17_0_1_90a0291_<millis>_<random>_<counter>`), element lookup, `add_enum_literal`, `add_dependency`, `check()` |
| `mdcopy.py` | copy existing elements as templates: `copy_attribute`, `copy_association_end` (one-way), `build_operation` (from parameter blocks of other operations, overloads allowed), `insert_param` |
| `mddiag.py` | diagrams: `add_class_shape` (full or compact, `free_rect` finds space), `add_dependency_path`, `add_association_path` (role name and multiplicity labels), `set_path_points`, `resize_shape` |
| `inspect.py Class...` | attributes, operations, dependencies and stereotypes of classes |
| `report.py Class.attr Class.op()...` | types, multiplicities and association ends: run it after every edit |
| `diagrams.py Class...` | the diagrams that show a class |
| `diagdump.py "Diagram name"` | shapes and paths of a diagram with their geometry |
| `xml2uml.py [ctsms.xml [ctsms.uml [out.uml]]]` | writes `ctsms.uml` from `ctsms.xml` (replaces MagicDraw's "Export > Eclipse UML2 (v2.x) XMI", see below) |

The model path defaults to `../../mda/src/main/uml/ctsms.xml` (relative to this folder); set `CTSMS_MODEL` for
another file.

## Writing an edit script

```python
import mdxmi, mdcopy, mddiag

m = mdxmi.Model()
dup_before, _ = m.check()
m.add_enum_literal('JournalModule', 'DEPARTMENT_JOURNAL', 'department_journal')
m.copy_attribute('MassMail', 'version', 'Department', 'version')
m.copy_association_end('User', 'modifiedUser', 'Department', 'modifiedUser', 'User')
m.build_operation('Trial', 'getCount', ('User', 'getChildrenCount'), [('User', 'getChildrenCount', 'parentId', 'departmentId')])
dup, missing = m.check()
print('\n'.join(m.log))
if dup == dup_before and not missing:
    m.save()
```

Run it once without saving, look at `m.log`, save, then run `report.py` for the changed members and look at
the result in MagicDraw.

## Writing ctsms.uml without MagicDraw

`py xml2uml.py` (Windows; `python3 xml2uml.py` on Linux) converts `ctsms.xml` and overwrites `ctsms.uml` in place
(about 2 s). Commit both files. The packages `UML Standard Profile` and `datatype` (MagicDraw's profile, the AndroMDA
datatype module) are taken over from the existing `ctsms.uml`; every other package comes from `ctsms.xml`, so a package
removed there is removed from `ctsms.uml` too.

- The user model (all packages of `ctsms.xml`, i.e. `ctsms` and `java.io`) and the stereotype applications
  of its elements are converted. Everything that comes from MagicDraw's own profiles and the AndroMDA profile
  modules is taken over unchanged from the existing `ctsms.uml`: the header with the profile namespaces,
  the profile applications, the `UML Standard Profile` and `datatype` packages. The `*.profile.uml` files
  are not touched, so a model change no longer rewrites them (MagicDraw's export gives them new ids every
  time).
- Element ids are those of `ctsms.xml`; stereotype applications keep their `ctsms.xml` ids as well, so the
  output is stable (MagicDraw's export makes up new ones every time).
- MagicDraw's export writes the ends of an association (`memberEnd`) and a class's dependencies
  (`clientDependency`) in a random order that changes with every export. `xml2uml.py` keeps the order of
  `ctsms.xml`. AndroMDA does not depend on it.
- Verified against MagicDraw's export of the same `ctsms.xml`: apart from those orders and the stereotype
  application ids, the files are equal line by line, and AndroMDA generates the same code from both.
- The script stops when the model uses something it does not know: a profile that is not applied in
  `ctsms.uml` yet, a reference into a module other than the datatype package, a tagged value with nested
  elements, or a reference that does not resolve in the written file. Export once with MagicDraw in that
  case and extend the script from the difference.

## How the model is stored

- Classes, attributes and operations are nested `packagedElement` / `ownedAttribute` / `ownedOperation` /
  `ownedParameter` elements; references use `xmi:idref` or attributes such as `type=`, `association=`.
- Stereotype applications are separate lines at the end of the file (`<andromda_persistence:Entity
  base_Class=.../>`, `andromda_common:ValueObject`, `andromda_service:Service`). Attributes and operations
  carry no stereotypes.
- Enumerations are classes whose literals are `ownedAttribute`s; some have a `defaultValue` string
  (`mass_mail_journal`), others none. `add_enum_literal` copies the form of the last literal.
- Multiplicity 1..1 is written in MagicDraw `modelExtension` blocks; a 0..1 end has a plain `lowerValue`
  without value. `User.modifiedUser` is a template for a one-way, nullable many-to-one association (one
  `ownedEnd`, owned by the association, typed by the owning class). Two-way associations (both ends are
  class attributes) would bring an inverse end along when copied.
- Services and entities depend on other entities and value objects through `uml:Dependency` elements
  (`supplier`/`client`); a service dependency on an entity gives the service its `getXxxDao()`.
- Diagrams are `<mdElement elementClass='Diagram'>` blocks in `<mdOwnedDiagrams>`, plus a
  `MagicDraw_Profile:DiagramInfo` line at the end. Shapes refer to model elements by `elementID`. A dependency
  path goes from the supplier shape (`linkFirstEndID`) to the client shape; an association path's first end
  is the shape of the navigable role's type.

## Traps

- Names are not unique: `CriterionRestriction` and `CriterionTie` exist twice (entity and enumeration). Take
  ids from existing dependencies instead of looking them up by name.
- The model has duplicate ids of its own (profiles mounted twice). `check()` returns them; the set must be the
  same before and after an edit.
- A pattern like `\btype='...'` also matches `xmi:type='...'` (word boundary after the colon). Use
  `(?<![\w:])type=`. `check()` cannot notice such a mistake because all ids still resolve, which is why
  `report.py` exists.
- New elements are on no diagram until a shape or path is added; existing shapes keep their size, so a
  shape may need to be enlarged (`resize_shape`) when it gets new members.
- MagicDraw 17 runs out of memory with this model at a small heap (`-Xmx1200M`); a failed save can delete files.
  Raise `-Xmx` in `JAVA_ARGS` of `bin/mduml.properties` of the MagicDraw installation.
