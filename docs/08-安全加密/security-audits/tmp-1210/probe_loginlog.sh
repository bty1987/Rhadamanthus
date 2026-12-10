#!/bin/bash
python3 - <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT COUNT(*), SUM(successflag=1) FROM log.loginlog WHERE logintime >= '2026-12-10 01:00:00'")
print('today total,success:', cur.fetchone())
cur.execute("SELECT COUNT(*), SUM(successflag=1) FROM log.loginlog WHERE logintime >= '2026-12-09 01:00:00' AND logintime < '2026-12-10 01:00:00'")
print('yesterday total,success:', cur.fetchone())
cur.execute("SELECT HOUR(logintime) h, COUNT(*), SUM(successflag=0) FROM log.loginlog WHERE logintime >= '2026-12-10 03:00:00' GROUP BY HOUR(logintime) ORDER BY h")
print('== today by hour (total, fail):')
for r in cur.fetchall(): print('H|'+str(r[0])+'|'+str(r[1])+'|'+str(r[2]))
c.close()
PYEOF
