cat > /root/audit1209e.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
tbl = None
for cand in ('hades.user', 'user'):
    try:
        cur.execute('SELECT COUNT(*) FROM %s' % cand); cur.fetchall(); tbl = cand; break
    except Exception as e:
        print('skip', cand, str(e)[:60])
print('user table =', tbl)
if tbl:
    accs = "'yjdifannilamen','syflxinwanshishicai','ahflweierhansen','xafloupaichugui','eloupudiaoding','hebflmengtianmuzuo','lnflguiran','asalzhenglinchugui','njflmengtianmumen','bjfljinyitao','syelaopudiaodeng','linyuqi'"
    cur.execute("SELECT loginid, pwdalgo, pwdreset, CASE WHEN pwdsalt IS NULL THEN 'SALTNULL' ELSE CONCAT(LENGTH(pwdsalt),'ch') END, islogin FROM %s WHERE loginid IN (%s)" % (tbl, accs))
    print('== E: failed accounts algo state ==')
    for r in cur.fetchall(): print('E|' + '|'.join(str(x) for x in r))
    cur.execute("SELECT pwdalgo, COUNT(*) FROM %s GROUP BY pwdalgo" % tbl)
    print('== global algo distribution ==')
    for r in cur.fetchall(): print('ALGO|' + '|'.join(str(x) for x in r))
accs2 = "'asalzhenglinchugui','bjfljinyitao','syflxinwanshishicai','yjdifannilamen'"
cur.execute("SELECT loginid, sourceip, COUNT(*) c, SUM(successflag=1) ok, MIN(logintime), MAX(logintime) FROM log.loginlog WHERE logintime >= '2026-11-09' AND loginid IN (%s) GROUP BY loginid, sourceip ORDER BY loginid, c DESC LIMIT 50" % accs2)
print('== F: 30d baseline of key failed accounts ==')
for r in cur.fetchall(): print('F|' + '|'.join(str(x) for x in r))
c.close()
PYEOF
python3 /root/audit1209e.py
rm -f /root/audit1209e.py
