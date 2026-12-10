#!/bin/bash
for base in /home/fanglin/ROOT /home/fanglin/BOOT; do
  echo "==== $base/logs 最近文件:"
  ls -t "$base/logs" 2>/dev/null | head -8
  LOG=$(ls -t "$base/logs"/catalina*.log "$base/logs"/localhost*.log 2>/dev/null | head -1)
  LOGF=${LOG:-$(find "$base/logs" -type f -mmin -120 2>/dev/null | head -1)}
  echo "---- grep target: $LOGF"
  if [ -n "$LOGF" ]; then
    tail -n 5000 "$LOGF" | grep -acE "110005|110043|aseerror|无操作权限" 2>/dev/null
    tail -n 5000 "$LOGF" | grep -aE "110005|110043|aseerror|无操作权限" 2>/dev/null | tail -15
  fi
done
