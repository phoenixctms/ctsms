#!/bin/bash
# run.sh 5|7
cd "$(dirname "$0")"; C=$HOME/ctsms-b1a/core/target; L=$(echo $HOME/ctsms-b1a/web/target/ctsms-*/WEB-INF/lib)
if [ $1 = 5 ]; then CP="$C/classes:$L/*"; mkdir -p o5; javac -nowarn -cp "$CP" -d o5 common/*.java v5/*.java 2>&1 | grep -v "^Note" ; java -cp "o5:$CP" Probe $C/classes > out5.txt 2>err5.txt; tail -2 err5.txt
else
 X=$(ls $L/*.jar | grep -vE "hibernate|persistence|transaction|byte-buddy|jaxb|jboss-logging|classmate|jandex|antlr|activation|istack|txw|postgresql" | tr '\n' ':')
 mkdir -p o7e o7
 if [ ! -d o7e/org ]; then S=$C/src/main/java/org/phoenixctms/ctsms/domain; I=$HOME/ctsms-b1a/core/src/main/java/org/phoenixctms/ctsms/domain
  F=""; for h in $C/classes/org/phoenixctms/ctsms/domain/*.hbm.xml; do n=$(basename $h .hbm.xml); for d in $S $I; do for f in $d/$n.java $d/${n}Impl.java; do [ -f $f ] && F="$F $f"; done; done; done
  javac -nowarn -d o7e -cp "o7j/*:$C/classes:$X" $(find v7ut -name "*.java") $F 2>&1 | grep -v "^Note" | head; fi
 CP="o7e:o7j/*:$C/classes:$X"; javac -nowarn -d o7 -cp "$CP" common/*.java v7/*.java 2>&1 | grep -v "^Note"; java -cp "o7:$CP" Probe $C/classes > out7.txt 2>err7.txt; tail -2 err7.txt
fi
