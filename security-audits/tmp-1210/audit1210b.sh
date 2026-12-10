#!/bin/bash
python3 - <<'PYEOF'
import pymysql, re
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=180, autocommit=True, charset='utf8mb4')
cur = c.cursor()
def mask(s):
    s = str(s)
    if re.fullmatch(r'\d{11}', s): return s[:3]+'****'+s[7:]
    return s
# 1) OC-01166 30天 IP 基线
cur.execute("SELECT sourceip, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE loginid='OC-01166' AND logintime >= '2026-11-10 00:00:00' GROUP BY sourceip ORDER BY c DESC LIMIT 20")
print('== OC-01166 30d ips:')
for r in cur.fetchall(): print('D|OC-01166|%s|%s|%s|%s|%s' % (r[0], r[1], r[2], r[3], r[4]))
# 2) 印度IP 30天历史
cur.execute("SELECT COUNT(*), MIN(logintime), MAX(logintime) FROM log.loginlog WHERE sourceip='123.246.36.236'")
print('== 123.246.36.236 30d all:', cur.fetchone())
cur.execute("SELECT loginid, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE sourceip='123.246.36.236' AND logintime >= '2026-11-10 00:00:00' GROUP BY loginid ORDER BY c DESC LIMIT 15")
print('== 123.246.36.236 30d users:')
for r in cur.fetchall(): print('D|ip123|%s|%s|%s|%s|%s' % (mask(r[0]), r[1], r[2], r[3], r[4]))
# 3) 117.176.133.35 30天历史
cur.execute("SELECT COUNT(*), COUNT(DISTINCT loginid), MIN(logintime) FROM log.loginlog WHERE sourceip='117.176.133.35' AND logintime >= '2026-11-10 00:00:00'")
print('== 117.176.133.35 30d:', cur.fetchone())
# 4) 今日成功登录 sourceip 分布 Top60(比对昨日已知出口找新IP)
cur.execute("SELECT sourceip, COUNT(DISTINCT loginid) accts, COUNT(*) c, MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-12-09 01:00:00' AND logintime < '2026-12-10 01:00:00' AND successflag=1 GROUP BY sourceip ORDER BY c DESC LIMIT 60")
print('== today success by ip top60:')
for r in cur.fetchall(): print('E|%s|%s|%s|%s' % (r[0], r[1], r[2], r[3]))
c.close()

PYEOF
