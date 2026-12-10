cat > /root/audit1209g.py <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT pwdalgo, pwdreset, COUNT(*) FROM communion.user GROUP BY pwdalgo, pwdreset")
print('== G: algo x pwdreset distribution ==')
for r in cur.fetchall(): print('G|' + '|'.join(str(x) for x in r))
accs = "'eljiumuweiyu','ccalzhenglinzhengjiadingzhi01','189****9541','158****1442','155****2801','ahflximenzikaiguan','180****3279','wyflfashilondiaoding','ELyundingmenchuang','wyfloufulaimenchuang','sbalzhenglinzhengjiadingzhi','xafldongzhikongtiao','hebflsasuoluosheshi','njflhongbaoshiruanzhuang','aqflzhibang','flzzzhenglinmum','FL-46448','cdalzhenglinmumen','cqflmabeimeifeng','hkflzhanzhitianhuamumen','aebfldongpengcizhuan','lnflshengxiangdiban','eljianpaiweiyu','aqflzzzhenglin','ahflkelaifu'"
cur.execute("SELECT pwdalgo, pwdreset, COUNT(*) n FROM communion.user WHERE loginid IN (%s) GROUP BY pwdalgo, pwdreset" % accs)
print('== H: today fail>=10 remaining accounts ==')
for r in cur.fetchall(): print('H|' + '|'.join(str(x) for x in r))
cur.execute("SELECT COUNT(*) FROM communion.user WHERE pwdreset=1 AND islogin=1")
print('I| pwdreset=1 AND islogin=1:', cur.fetchone())
c.close()
PYEOF
python3 /root/audit1209g.py
rm -f /root/audit1209g.py
