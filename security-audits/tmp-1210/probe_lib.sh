#!/bin/bash
for w in /home/fanglin/ROOT /home/fanglin/BOOT; do
  echo "==== $w/WEB-INF/lib fanglin jars:"
  ls "$w/WEB-INF/lib/" 2>/dev/null | grep -i fanglin
  echo "---- $w/WEB-INF/classes 顶层:"
  ls "$w/WEB-INF/classes/" 2>/dev/null | head -5
  ls "$w/WEB-INF/classes/com/fanglin" 2>/dev/null | head -12
done
