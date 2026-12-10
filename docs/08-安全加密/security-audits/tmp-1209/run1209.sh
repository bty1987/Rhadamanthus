cat > /root/audit1209.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=180, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT COUNT(*), SUM(CASE WHEN successflag=1 THEN 1 ELSE 0 END) FROM log.loginlog WHERE logintime >= '2026-12-08 01:00:00'")
print('DAY12-08 total,success:', cur.fetchone())
cur.execute("SELECT sourceip, loginid, COUNT(*) c, SUM(CASE WHEN successflag=0 THEN 1 ELSE 0 END) f, MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-12-08 01:00:00' GROUP BY sourceip, loginid HAVING f >= 10 ORDER BY f DESC LIMIT 60")
rows = cur.fetchall()
print('== A: fail>=10 by ip x user:', len(rows))
for r in rows: print('FAIL10|' + '|'.join(str(x) for x in r))
cur.execute("SELECT sourceip, COUNT(DISTINCT loginid) accts, COUNT(*) c, SUM(CASE WHEN successflag=0 THEN 1 ELSE 0 END) f FROM log.loginlog WHERE logintime >= '2026-12-08 01:00:00' GROUP BY sourceip HAVING accts >= 3 AND f >= 5 ORDER BY f DESC LIMIT 40")
rows = cur.fetchall()
print('== B: multi-account try by ip:', len(rows))
for r in rows: print('MULTI|' + '|'.join(str(x) for x in r))
cur.execute("SELECT sourceip, COUNT(DISTINCT loginid) accts, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-12-08 01:00:00' AND successflag=1 GROUP BY sourceip ORDER BY c DESC LIMIT 45")
rows = cur.fetchall()
print('== C: success login by ip:', len(rows))
for r in rows: print('OK|' + '|'.join(str(x) for x in r))
c.close()
PYEOF
python3 /root/audit1209.py
rm -f /root/audit1209.py
