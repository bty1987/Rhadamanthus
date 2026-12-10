cat > /root/audit1209c.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT loginid, successflag, logintime FROM log.loginlog WHERE logintime >= '2026-12-08 01:00:00' AND sourceip IN ('8.133.212.119','108.186.75.201','8.217.139.154','8.218.76.101','112.39.101.3') ORDER BY logintime LIMIT 80")
rows = cur.fetchall()
print('== G: blacklisted/scanner IP loginlog today:', len(rows))
for r in rows: print('G|' + '|'.join(str(x) for x in r))
c.close()
PYEOF
python3 /root/audit1209c.py
rm -f /root/audit1209c.py
