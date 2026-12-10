#!/bin/bash
python3 - <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT operation, type, status, logFlag FROM communion.operation WHERE through=1 ORDER BY operation")
rows = cur.fetchall()
print('== THROUGH1_FULL (%d rows):' % len(rows))
for r in rows: print('T1|%s|%s|%s|%s' % tuple(r))
c.close()

PYEOF
