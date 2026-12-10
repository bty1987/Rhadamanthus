#!/bin/bash
find /home/fanglin -maxdepth 5 -name "catalina.out" -o -maxdepth 5 -name "*.log" -path "*logs*" 2>/dev/null | head -5
for d in /home/fanglin/ROOT /home/fanglin/BOOT /home/fanglin; do
  ls "$d/logs" 2>/dev/null | head -3 && echo "-- logs dir found: $d/logs"
done
LOG=$(ls -t /home/fanglin/*/logs/catalina.out 2>/dev/null | head -1)
echo "==== target: $LOG"
if [ -n "$LOG" ]; then
  tail -n 20000 "$LOG" 2>/dev/null | grep -aE "110005|无操作权限|登陆超时|110043|aseerror|无权限" | tail -30
  echo "==== count last 20k lines:"
  tail -n 20000 "$LOG" | grep -acE "110005|110043|aseerror" 
fi
