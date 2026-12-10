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
q("SELECT scid, `group`, `key`, LEFT(value,40) FROM communion.systemconfig WHERE `key` LIKE '%%auth%%' LIMIT 15", "SYSKEY_AUTH")
q("SELECT COUNT(*) FROM communion.roleoperation ro WHERE (ro.oid, ro.rid) IN (SELECT oid, rid FROM (SELECT oid, rid, COUNT(*) c FROM communion.roleoperation GROUP BY oid, rid HAVING c>1) d)", "DUP_ROWS")
q("""SELECT o.name, ro.rid, r.name, r.no FROM communion.operation o
JOIN communion.roleoperation ro ON ro.oid=o.oid
JOIN communion.role r ON r.rid=ro.rid
WHERE o.through=2 AND (o.name LIKE 'page%%' OR o.name LIKE 'query%%')
AND o.name IN ('pageCity','queryBankAccount','pageCustomerLog','pageApprovalCustomerOrigin','pageLoginLog','pageWorkerSalaryByUserId','queryWallet','pageReceipt','pageCustomerAfterSales') LIMIT 25""", "C1_ROLE_IDS")
q("""SELECT o.oid, o.name, IFNULL(ra.roles,0), IFNULL(ua.ok,0)
FROM communion.operation o
LEFT JOIN (SELECT oid, COUNT(DISTINCT rid) roles FROM communion.roleoperation GROUP BY oid) ra ON ra.oid=o.oid
LEFT JOIN (
  SELECT t.oid, SUM(uc.cnt) ok FROM (
    SELECT DISTINCT ro.oid, ro.rid FROM communion.roleoperation ro
  ) t
  JOIN (SELECT roleid, COUNT(*) cnt FROM communion.user WHERE islogin=1 GROUP BY roleid) uc ON uc.roleid=t.rid
  GROUP BY t.oid
) ua ON ua.oid=o.oid
WHERE o.through=2 AND (o.name LIKE 'page%%' OR o.name LIKE 'query%%')
ORDER BY IFNULL(ua.ok,0) ASC""", "PREDICT_V2", fetch=False)
rows = cur.fetchall()
print('== PREDICT_V2 (%d rows):' % len(rows))
for r in rows: print('V|%s|%s|%s|%s' % tuple(r))
c.close()

PYEOF
