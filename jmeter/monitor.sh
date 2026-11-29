#!/bin/bash
# Simple JVM Monitoring Script for Payara - Captures metrics every 100ms

# Set Java Home
export JAVA_HOME=${JAVA_HOME:-/e/jdk11}
export PATH=$JAVA_HOME/bin:$PATH

# Find Payara Java process ID
find_pid() {
    # Try to find Payara process specifically
    local pid=$(jcmd 2>/dev/null | grep -i "domain1\|GlassFish\|Payara" | head -1 | awk '{print $1}')
    
    # Fallback: get the most recent Java process
    if [ -z "$pid" ]; then
        pid=$(jcmd 2>/dev/null | grep -v "jcmd" | head -1 | awk '{print $1}')
    fi
    
    echo "$pid"
}

# Main monitoring loop
main() {
    local duration=${1:-600}
    local interval=0.1

    echo "🔍 Searching for Payara Java process..."
    local pid=$(find_pid)

    if [ -z "$pid" ]; then
        echo "❌ No Java process found"
        echo "Available Java processes:"
        jcmd
        exit 1
    fi

    echo "✓ Found Payara Process ID: $pid"
    echo "Monitoring for $duration seconds..."
    sleep 2

    # Print title with figure
    echo ""
    echo "╔══════════════════════════════════════════════════════════════════════╗"
    echo "║                   📊 PAYARA JVM MONITORING DASHBOARD 📊             ║"
    echo "║                                                                      ║"
    echo "║              Real-time Heap Usage & Garbage Collection Stats        ║"
    echo "╚══════════════════════════════════════════════════════════════════════╝"
    echo ""
    printf "%-12s %-20s %-15s %-15s\n" "Time(s)" "Heap Usage" "Memory %" "GC Events"
    printf '%.0s═' {1..72}
    echo ""

    local loop_count=0

    while [ $loop_count -lt $((duration * 10)) ]; do
        local elapsed=$(awk "BEGIN {printf \"%.1f\", $loop_count * 0.1}")
        
        # Get GC stats using jstat
        local gc_data=$(jstat -gc -h0 "$pid" 2>/dev/null | tail -1)

        if [ -n "$gc_data" ]; then
            local EU=$(echo $gc_data | awk '{print $6}')
            local OU=$(echo $gc_data | awk '{print $8}')
            local EC=$(echo $gc_data | awk '{print $5}')
            local OC=$(echo $gc_data | awk '{print $7}')
            local YGC=$(echo $gc_data | awk '{print $13}')
            local FGC=$(echo $gc_data | awk '{print $15}')

            local heap_used=$(awk "BEGIN {printf \"%d\", ($EU + $OU) / 1024}")
            local heap_max=$(awk "BEGIN {printf \"%d\", ($EC + $OC) / 1024}")
            local heap_percent=$((heap_used * 100 / (heap_max + 1)))

            # Create visual bar
            local bar_length=$((heap_percent / 5))
            local bar=$(printf '█%.0s' $(seq 1 $bar_length))$(printf '░%.0s' $(seq $((bar_length + 1)) 20))

            printf "[%7s] | %s | %3d%% | YGC:%3d FGC:%2d\n" \
                   "$elapsed""s" "$bar" "$heap_percent" "$YGC" "$FGC"
        fi

        sleep $interval
        loop_count=$((loop_count + 1))
    done

    printf '%.0s═' {1..72}
    echo ""
    echo "✓ Monitoring completed"
}

main "$@"
