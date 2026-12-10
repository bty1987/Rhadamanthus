cat > /root/audit1210b.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT loginid, sourceip, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-11-10' AND loginid IN ('FL-52578','FL-52480') GROUP BY loginid, sourceip ORDER BY loginid, c DESC LIMIT 60")
rows = cur.fetchall()
print('== C: FL-52578/FL-52480 30d sourceip baseline:', len(rows))
for r in rows: print('C|' + '|'.join(str(x) for x in r))
cur.execute("SELECT loginid, successflag, operateType, logintime FROM log.loginlog WHERE logintime >= '2026-12-09 00:00:00' AND loginid IN ('FL-52578','FL-52480') ORDER BY logintime LIMIT 40")
rows = cur.fetchall()
print('== D: FL-52578/FL-52480 since 12-09 ==')
for r in rows: print('D|' + '|'.join(str(x) for x in r))
cur.execute("SELECT COUNT(*) FROM communion.user WHERE loginid IN ('FL-52578','FL-52480')")
print('E| user rows:', cur.fetchone())
c.close()
PYEOF
python3 /root/audit1210b.py
rm -f /root/audit1210b.py
