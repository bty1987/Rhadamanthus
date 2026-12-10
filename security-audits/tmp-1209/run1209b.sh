cat > /root/audit1209b.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=180, autocommit=True, charset='utf8mb4')
cur = c.cursor()
ips = "'219.140.114.68','119.108.192.253','222.91.149.94','113.132.67.118','117.152.206.166','113.9.27.67','223.100.59.161','42.80.78.18','221.198.239.205'"
cur.execute("SELECT sourceip, loginid, COUNT(*) c, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-12-08 01:00:00' AND successflag=1 AND sourceip IN (%s) GROUP BY sourceip, loginid ORDER BY c DESC LIMIT 30" % ips)
print('== D: single-account high-freq identities ==')
for r in cur.fetchall(): print('ID|' + '|'.join(str(x) for x in r))
cur.execute("SELECT loginid, sourceip, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-11-08' AND loginid IN ('eloupudiaoding','219.140.114.68') GROUP BY loginid, sourceip ORDER BY loginid, c DESC LIMIT 40")
print('== E: 30d history of eloupudiaoding ==')
for r in cur.fetchall(): print('HIST|' + '|'.join(str(x) for x in r))
accs = "'hebfisuofeiyaquanwudingzhixin','xaflshengyaruanzheng','ccalzhenglinzhengjiadingzhi01','hebflqinyuanjingshui','eloupudiaoding'"
cur.execute("SELECT loginid, sourceip, COUNT(*) c, SUM(successflag=1) ok, MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-11-20' AND loginid IN (%s) GROUP BY loginid, sourceip ORDER BY loginid, c DESC LIMIT 50" % accs)
print('== F: 30d history of failed>=10 supplier accounts ==')
for r in cur.fetchall(): print('F|' + '|'.join(str(x) for x in r))
c.close()
PYEOF
python3 /root/audit1209b.py
rm -f /root/audit1209b.py
