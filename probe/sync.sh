#!/bin/bash
# sync.sh <directory of the builder>: takes the builder as it is now into v5b, and into v7b with the types of 7.4. What is written for 7.4 (EntityMetadata and the two functions) stays.
cd "$(dirname "$0")"; V7=v7b/org/phoenixctms/ctsms/query/criteria
for f in $(ls v5b/*.java "$1"/Sql*.java | xargs -n1 basename | sort -u); do
  [ -f "$1/$f" ] || continue; cp "$1/$f" v5b/$f
  case $f in EntityMetadata.java|SqlExpressionFunction.java|SqlRestrictionFunction.java) ;;
  *) sed -E 's/org\.hibernate\.type\.Type;/org.hibernate.type.BindableType;/; s/org\.hibernate\.type\.BasicType;/org.hibernate.type.BasicTypeReference;/; s/\bType(\[| [a-z]+\b)/BindableType\1/g; s/\bBasicType\)/BasicTypeReference)/; s/private final BindableType type;/private final BindableType type;/' "$1/$f" > $V7/$f;; esac
done
sed -i 's/private final BindableType type;/private final BasicTypeReference<?> type;/; s/this\.type = types\[0\];/this.type = (BasicTypeReference<?>) types[0];/' $V7/SqlProjection.java
