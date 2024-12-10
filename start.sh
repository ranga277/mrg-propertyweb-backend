#!/bin/bash
# Generic Startup file that would run all the scripts in bin directory
#start.sh
# Copy any of the scripts that should run within the contanier at startup
# Make sure those scripts in bin directory start in the background.

java -XX:+UseG1GC -Xms1g -Xmx1g -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.Log4j2LogDelegateFactory -Dlog4j.configurationFile=logs/log4j2.xml -jar ${artifact} -conf conf/config.json -cp ${vertical_home}/*

tail -f /dev/null
