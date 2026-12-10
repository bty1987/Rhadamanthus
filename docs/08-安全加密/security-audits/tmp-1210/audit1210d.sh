#!/bin/bash
python3 - <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=180, autocommit=True, charset='utf8mb4')
cur = c.cursor()
def q(sql, tag):
    try:
        cur.execute(sql)
        print('== %s (%d rows):' % (tag, cur.rowcount))
        for r in cur.fetchall(): print(tag+'|'+'|'.join(str(x) for x in r))
    except Exception as e:
        print('== %s ERR: %s' % (tag, str(e)[:150]))
q("SELECT COUNT(*), COUNT(DISTINCT rid), COUNT(DISTINCT oid) FROM communion.roleoperation", "ROLEOP_STAT")
q("SELECT o.name, o.operation, o.moduleId, o.system FROM communion.operation o WHERE o.through=3", "THROUGH3")
q("SELECT o.name, o.operation FROM communion.operation o WHERE o.through=1 AND (o.name LIKE 'page%' OR o.name LIKE 'query%')", "READFACE_T1_LIST")
q("SELECT o.name FROM communion.operation o WHERE o.through=0 AND (o.name LIKE 'page%' OR o.name LIKE 'query%') LIMIT 15", "READFACE_T0_LIST")
c.close()

PYEOF
