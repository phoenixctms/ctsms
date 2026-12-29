# The criteria builder instead of Hibernate's legacy criteria API

`org.hibernate.Criteria` and `org.hibernate.criterion` are gone in Hibernate 6. The DAOs, their generated base classes and searches (`SpringHibernateDaoBase.vsl`, `HibernateSearch.vsl`,
`PropertySearch.java.vsl`) and the helpers `CriteriaUtil`, `SubCriteriaMap` and `CategoryCriterion` make their queries with `org.phoenixctms.ctsms.query.criteria`, which has the same class
names and calls and renders HQL.

Nothing uses the legacy API any more. The build of core fails if a class does again (`LegacyCriteriaCheck`, which also names the class). This happens when a finder made for the legacy API
comes in with a merge. Then:

    python tools/legacy-criteria/move.py core/src/main/java/org/phoenixctms/ctsms/domain/ProbandDaoImpl.java

moves the DAO: imports, names, and `this.getSession().createCriteria(...)` to `this.createCriteria(...)`. After a move: `tools/finder-tests/run.sh results` (nothing may differ), then
`tools/finder-tests/sqldiff.py` for the SQL, and only then record the snapshots again.

Left for Hibernate 7: `QueryUtil` (the criteria searches) does not use the criteria API, but the classes Hibernate 5 translates HQL to SQL with (`QueryTranslator`,
`ASTQueryTranslatorFactory`), `ClassMetadata` and `SQLQuery`. They are gone in Hibernate 6 too. The names of tables and columns come from `AbstractEntityPersister`, also in
`EntityMetadata` of the builder; Hibernate 6 has another way to it.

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
