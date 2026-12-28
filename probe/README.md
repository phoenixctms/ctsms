# Trial of the criteria builder and of HQL constructs on Hibernate 5.6 and 7.4

Throw-away code of step B2a, not to be merged. The same source runs on both versions, against the test database of `tools/finder-tests`, and needs a built tree.

- `common/Probe.java`: 43 HQL texts. `v5/Jpa.java`, `v7/Jpa.java`: JPA Criteria.
- `v5/BuilderProbe.java`, `v7/BuilderProbe.java`: the criteria builder. `v5b` is the builder as it was in the pilot, `v7b` the same for 7.4: `SqlRestrictionFunction`, `EntityMetadata`, and `BindableType` instead of `Type` are different.
- `v7/SetProbe.java`: intersect, except and count of `QueryUtil` as HQL of 7.4.
- `v7ut`: the user types for 7.4. `o7j` (not here): the jars of Hibernate 7.4.18 and what it needs.
- `run.sh 5|7` compiles and runs the HQL texts, `runb.sh 5|7` the builder.
