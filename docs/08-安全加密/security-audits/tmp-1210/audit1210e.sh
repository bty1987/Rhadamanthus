#!/bin/bash
python3 - <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=300, autocommit=True, charset='utf8mb4')
cur = c.cursor()
def q(sql, tag, fetch=True):
    try:
        cur.execute(sql)
        if not fetch: return
        print('== %s (%d rows):' % (tag, cur.rowcount))
        for r in cur.fetchall(): print(tag+'|'+'|'.join(str(x) for x in r))
    except Exception as e:
        print('== %s ERR: %s' % (tag, str(e)[:150]))
# A: 84/85/86 执行状态
q("SHOW COLUMNS FROM communion.systemconfig", "SYSCOLS")
q("SELECT COUNT(*) FROM communion.operation", "OP_TOTAL_NOW")
q("SELECT through, COUNT(*) FROM communion.operation GROUP BY through ORDER BY through", "THROUGH_NOW")
q("SELECT COUNT(*) FROM communion.operation WHERE through=1 AND (name LIKE 'page%' OR name LIKE 'query%')", "READFACE_T1_NOW")
q("SELECT COUNT(*) FROM communion.operation WHERE (name LIKE 'page%' OR name LIKE 'query%') AND through=2", "READFACE_T2_NOW")
q("SELECT COUNT(*) FROM communion.operation WHERE (name LIKE 'page%' OR name LIKE 'query%') AND through=0", "READFACE_T0_NOW")
# B: 用户角色底座
q("SELECT COUNT(*) FROM communion.user WHERE islogin=1", "USER_ENABLED")
q("SELECT SUM(roleid=0), COUNT(DISTINCT roleid) FROM communion.user WHERE islogin=1", "USER_ROLE0_DIST")
q("SELECT roleid, COUNT(*) FROM communion.user WHERE islogin=1 GROUP BY roleid ORDER BY COUNT(*) DESC LIMIT 20", "ROLE_TOP")
q("SHOW TABLES FROM communion LIKE 'userrole'", "USERROLE_TBL")
try:
    cur.execute("SHOW COLUMNS FROM communion.userrole")
    print('== URCOLS (%d rows):' % cur.rowcount)
    for r in cur.fetchall(): print('URCOLS|'+'|'.join(str(x) for x in r))
    q("SELECT COUNT(*) FROM communion.userrole", "UR_TOTAL")
except Exception as e: print('== URCOLS ERR:', str(e)[:150])
# C: 拖库面预演(主角色口径)
q("""SELECT o.oid, o.name, IFNULL(o.moduleId,-1), IFNULL(ra.roles,0), IFNULL(ua.ok,0)
FROM communion.operation o
LEFT JOIN (SELECT oid, COUNT(DISTINCT rid) roles FROM communion.roleoperation GROUP BY oid) ra ON ra.oid=o.oid
LEFT JOIN (
  SELECT ro.oid, SUM(uc.cnt) ok
  FROM (SELECT roleid, COUNT(*) cnt FROM communion.user WHERE islogin=1 GROUP BY roleid) uc
  JOIN communion.roleoperation ro ON ro.rid=uc.roleid
  GROUP BY ro.oid
) ua ON ua.oid=o.oid
WHERE o.through=2 AND (o.name LIKE 'page%' OR o.name LIKE 'query%')
ORDER BY IFNULL(ua.ok,0) ASC""", "PREDICT_FULL", fetch=False)
rows = cur.fetchall()
print('== PREDICT_FULL (%d rows):' % len(rows))
for r in rows: print('P|%s|%s|%s|%s|%s' % tuple(r))
c.close()

PYEOF
