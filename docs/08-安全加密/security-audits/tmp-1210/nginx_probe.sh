#!/bin/bash
find /etc/nginx /usr/local/nginx /www /home/fanglin -maxdepth 6 -name "*.conf" 2>/dev/null | xargs grep -lE "proxy_pass|upstream" 2>/dev/null | sort -u | head -6 | while read f; do
  echo "=== $f"
  grep -nE "proxy_set_header|limit_req|limit_req_zone|listen |server_name" "$f" 2>/dev/null | head -20
done
echo "==== nginx confs with X-Real-IP:"
grep -rln "X-Real-IP" /etc/nginx /usr/local/nginx /home/fanglin 2>/dev/null | head -5
echo "==== done"
