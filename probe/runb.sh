#!/bin/bash
# runb.sh 5|7: the criteria builder itself; needs the classes run.sh made
cd "$(dirname "$0")"; C=$HOME/ctsms-b1a/core/target; L=$(echo $HOME/ctsms-b1a/web/target/ctsms-*/WEB-INF/lib)
if [ $1 = 5 ]; then CP="$C/classes:$L/*"; else X=$(ls $L/*.jar | grep -vE "hibernate|persistence|transaction|byte-buddy|jaxb|jboss-logging|classmate|jandex|antlr|activation|istack|txw|postgresql" | tr '\n' ':'); CP="o7e:o7j/*:$C/classes:$X"; fi
rm -rf ob$1; mkdir -p ob$1; javac -nowarn -d ob$1 -cp "$CP" $(find v$1b -name "*.java") common/*.java v$1/*.java 2>&1 | grep -v "^Note"; java -cp "ob$1:$CP" ElemProbe $C/classes > oute$1.txt 2>erre$1.txt; java -cp "ob$1:$CP" BuilderProbe $C/classes > outb$1.txt 2>errb$1.txt; tail -1 outb$1.txt
java -cp "ob$1:$CP" org.phoenixctms.ctsms.query.criteria.PropertyOrder $C/classes 2>/dev/null | grep hbm > order$1.txt; wc -l order$1.txt
[ $1 = 7 ] && java -cp "ob$1:$CP" SetProbe $C/classes 2>/dev/null | grep -v log4j
