cat > /root/audit1209d.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=180, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT COUNT(*), SUM(CASE WHEN successflag=1 THEN 1 ELSE 0 END) FROM log.loginlog WHERE logintime >= '2026-12-09 01:00:00'")
print('DAY12-09 total,success:', cur.fetchone())
cur.execute("SELECT sourceip, loginid, COUNT(*) c, SUM(CASE WHEN successflag=0 THEN 1 ELSE 0 END) f, MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-12-09 01:00:00' GROUP BY sourceip, loginid HAVING f >= 10 ORDER BY f DESC LIMIT 40")
rows = cur.fetchall()
print('== A: fail>=10 by ip x user:', len(rows))
for r in rows: print('FAIL10|' + '|'.join(str(x) for x in r))
cur.execute("SELECT sourceip, COUNT(DISTINCT loginid) accts, COUNT(*) c, SUM(CASE WHEN successflag=0 THEN 1 ELSE 0 END) f FROM log.loginlog WHERE logintime >= '2026-12-09 01:00:00' GROUP BY sourceip HAVING accts >= 3 AND f >= 5 ORDER BY f DESC LIMIT 30")
rows = cur.fetchall()
print('== B: multi-account try by ip:', len(rows))
for r in rows: print('MULTI|' + '|'.join(str(x) for x in r))
ips = "'175.147.95.98','223.101.29.141','119.118.30.184','8.133.212.119','175.168.140.15'"
cur.execute("SELECT sourceip, loginid, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-12-09 01:00:00' AND sourceip IN (%s) GROUP BY sourceip, loginid ORDER BY sourceip, c DESC LIMIT 60" % ips)
rows = cur.fetchall()
print('== C: focus ips loginlog:', len(rows))
for r in rows: print('C|' + '|'.join(str(x) for x in r))
c.close()
PYEOF
python3 /root/audit1209d.py
rm -f /root/audit1209d.py
