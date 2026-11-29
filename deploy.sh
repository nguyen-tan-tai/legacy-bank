#!/bin/bash
export PAYARA_HOME=/e/payara5
export JAVA_HOME=/e/jdk11
export PATH=$JAVA_HOME/bin:$PAYARA_HOME/bin:$PATH
mvn clean package -DskipTests -T 1C
cp target/legacy-bank-1.0.war $PAYARA_HOME/glassfish/domains/domain1/autodeploy/legacy-bank.war
$PAYARA_HOME/bin/asadmin stop-domain
$PAYARA_HOME/bin/asadmin start-domain