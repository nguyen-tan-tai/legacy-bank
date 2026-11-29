#!/bin/bash

JMETER_HOME="E:/apache-jmeter-5.6.3"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JMX_FILE="$(echo $PROJECT_DIR | sed 's|/mnt/d|D:|')/jmeter.jmx"
RESULTS_DIR="$PROJECT_DIR/results"
RESULTS_FILE="$(echo $RESULTS_DIR | sed 's|/mnt/d|D:|')/results.jtl"
LOG_FILE="$(echo $RESULTS_DIR | sed 's|/mnt/d|D:|')/jmeter.log"

mkdir -p "$RESULTS_DIR"

echo "Starting JMeter stress test..."
echo "JMeter Home: $JMETER_HOME"
echo "JMX File: $JMX_FILE"
echo "Results: $RESULTS_FILE"
echo ""

java -jar "$JMETER_HOME/bin/ApacheJMeter.jar" -n -t "$JMX_FILE" -l "$RESULTS_FILE" -j "$LOG_FILE"

echo ""
echo "Test completed"
echo "Results saved to: $RESULTS_FILE"
echo "Log saved to: $LOG_FILE"