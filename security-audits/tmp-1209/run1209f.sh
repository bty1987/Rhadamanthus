cat > /root/audit1209f.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
accs = "'yjdifannilamen','syflxinwanshishicai','ahflweierhansen','xafloupaichugui','eloupudiaoding','hebflmengtianmuzuo','lnflguiran','asalzhenglinchugui','njflmengtianmumen','bjfljinyitao','syelaopudiaodeng','linyuqi','yjmengnalishacizhuan','189****6962'"
cur.execute("SELECT loginid, pwdalgo, pwdreset, CASE WHEN pwdsalt IS NULL THEN 'SALTNULL' ELSE CONCAT(LENGTH(pwdsalt),'ch') END, islogin FROM communion.user WHERE loginid IN (%s)" % accs)
print('== E: failed accounts algo state ==')
for r in cur.fetchall(): print('E|' + '|'.join(str(x) for x in r))
cur.execute("SELECT pwdalgo, COUNT(*) FROM communion.user GROUP BY pwdalgo")
print('== global algo distribution ==')
for r in cur.fetchall(): print('ALGO|' + '|'.join(str(x) for x in r))
c.close()
PYEOF
python3 /root/audit1209f.py
rm -f /root/audit1209f.py
