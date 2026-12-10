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
q("SHOW COLUMNS FROM communion.operation", "OPCOLS")
q("SHOW COLUMNS FROM communion.roleoperation", "ROLCOLS")
q("SELECT COUNT(*) FROM communion.operation", "OP_TOTAL")
q("SELECT through, COUNT(*) FROM communion.operation GROUP BY through ORDER BY through", "THROUGH_DIST")
q("SHOW COLUMNS FROM communion.role", "ROLECOLS")
q("SELECT COUNT(*) FROM communion.role", "ROLE_TOTAL")
q("SELECT COUNT(*), COUNT(DISTINCT roleid) FROM communion.roleoperation", "ROLEOP")
q("SELECT COUNT(*) FROM communion.operation WHERE (name LIKE 'page%' OR name LIKE 'query%') AND through=2", "READFACE_T2_NAME")
q("SELECT COUNT(*) FROM communion.operation WHERE (name LIKE 'page%' OR name LIKE 'query%') AND through=1", "READFACE_T1_NAME")
q("SELECT COUNT(*) FROM communion.operation WHERE (name LIKE 'page%' OR name LIKE 'query%') AND through=0", "READFACE_T0_NAME")
c.close()

PYEOF
