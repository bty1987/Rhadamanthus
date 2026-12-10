#!/bin/bash
python3 - <<'PYEOF'
import pymysql, re
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=180, autocommit=True, charset='utf8mb4')
cur = c.cursor()
W = "logintime >= '2026-12-09 01:00:00' AND logintime < '2026-12-10 01:00:00'"
def mask(s):
    s = str(s)
    if re.fullmatch(r'\d{11}', s): return s[:3]+'****'+s[7:]
    return s
cur.execute("SELECT COUNT(*), SUM(CASE WHEN successflag=1 THEN 1 ELSE 0 END) FROM log.loginlog WHERE %s" % W)
print('DAY total,success:', cur.fetchone())
cur.execute("SELECT sourceip, loginid, COUNT(*) c, SUM(successflag=0) f, SUM(successflag=1) ok, MAX(logintime) FROM log.loginlog WHERE %s GROUP BY sourceip, loginid HAVING SUM(successflag=0) >= 10 ORDER BY f DESC LIMIT 40" % W)
print('== A fail>=10 by ipxuser:', cur.rowcount)
for r in cur.fetchall(): print('A|%s|%s|%s|%s|%s|%s' % (r[0], mask(r[1]), r[2], r[3], r[4], r[5]))
cur.execute("SELECT sourceip, COUNT(DISTINCT loginid) accts, COUNT(*) c, SUM(successflag=0) f FROM log.loginlog WHERE %s GROUP BY sourceip HAVING COUNT(DISTINCT loginid) >= 3 AND SUM(successflag=0) >= 5 ORDER BY f DESC LIMIT 30" % W)
print('== B multi-account by ip:', cur.rowcount)
for r in cur.fetchall(): print('B|%s|%s|%s|%s' % (r[0], r[1], r[2], r[3]))
ips = "'8.133.212.119','117.176.133.35','219.142.238.175','123.246.36.236','36.44.166.82','60.16.230.57','112.39.100.20','112.39.101.3'"
cur.execute("SELECT sourceip, loginid, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE %s AND sourceip IN (%s) GROUP BY sourceip, loginid ORDER BY sourceip, c DESC LIMIT 80" % (W, ips))
print('== C focus ips:', cur.rowcount)
for r in cur.fetchall(): print('C|%s|%s|%s|%s|%s|%s' % (r[0], mask(r[1]), r[2], r[3], r[4], r[5]))
c.close()

PYEOF
