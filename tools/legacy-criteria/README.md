# Move away from Hibernate's legacy criteria API

`org.hibernate.Criteria` and `org.hibernate.criterion` are gone in Hibernate 6. The DAOs move one by one to `org.phoenixctms.ctsms.query.criteria`, which has the same class names
and calls and renders HQL. Until the last one has moved, `CriteriaUtil`, `SubCriteriaMap` and `CategoryCriterion` exist twice: those in `org.phoenixctms.ctsms.query` for the DAOs
on the legacy API, those in `org.phoenixctms.ctsms.query.criteria` for the moved ones. A change of one has to be made in the other too.

| command | what it does |
| --- | --- |
| `python tools/legacy-criteria/inventory.py` | what is still in use of the legacy API, as tables |
| `python tools/legacy-criteria/inventory.py --files` | the files that still use it |
| `python tools/legacy-criteria/move.py core/src/main/java/org/phoenixctms/ctsms/domain/ProbandDaoImpl.java` | moves a DAO: imports, names, and `this.getSession().createCriteria(...)` to `this.createCriteria(...)` |

After a move: `tools/finder-tests/run.sh results` (nothing may differ), then `tools/finder-tests/sqldiff.py` for the SQL, and only then record the snapshots again.

The joins of the statement are in the order of the mapping, as before, not in the one of the calls. This matters: PostgreSQL is set up with `join_collapse_limit = 1`, so it joins
in the order of the statement.

What differs from the legacy API:

- A property of an association can only be used if the association is joined and has an alias (`createCriteria("trial", "trial0")`, then `trial0.name`). Its id needs no join (`trial.id`).
- An association can be selected (`Projections.property("trial")`), but not grouped by or aggregated: use its id for that.
- SQL conditions, projections and orders name columns as `{alias}.column`, or `{name}.column` for the criteria with this alias (`Criteria.getSqlColumn` returns it for a property),
  and must not have a question mark within a text.
- Results are those of the query: a left joined collection is not initialized with the rows found.
- `in` with an empty list finds nothing, instead of failing in the database. Long lists are split and filled up.
- `sqlProjection` and `sqlGroupProjection` are for one column (`"max({alias}.id) as maxId"`). The columns to group by may be followed by a `having`.
- `SqlOrder` takes the directions within its text. With `distinct`, do not sort by a timestamp that is selected with `sqlProjection`: Hibernate 7 selects it with a cast PostgreSQL
  does not see as the same term.
- A projection with an alias (`Projections.alias`) is there to sort by it. Conditions cannot use the alias.
- There is no `Property`: `Property.forName("a").eqProperty("b")` is `Restrictions.eqProperty("a", "b")`.
