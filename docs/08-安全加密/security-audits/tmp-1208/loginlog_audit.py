import pymysql
accs = "'hebflhaichuangruanzhuang','xafldongpengcizhuan','qdalzhenglinzhengjiadingzhi','hebfixincikejimeifeng','flzykelinmeifeng','xaaldongpecizhuan','njflmengtianmumen','asaltianlishicai','njflrunfengshicai','flzyhaierziyingdianqi','enlinchangchengcizhuan','syelfashilongdiaoding','asaldifanniyimen','njflaopudiaoding','njfljiuyangdiban','tjfloupaidingzhijiaju','tjaloupaidingzihijiaju','hebfldatongsanreqi','hebflsanxiongjiguangkaiguandengj','wyfldongpengcizhuan','flzuhaierziyingdianqi','15145009079','18249709992','15656011155','18745009243','17036611088','13604017070','15601582788'"
ips = "'111.42.247.153','113.132.203.208','218.9.176.78','112.103.8.140','221.215.8.55','123.246.176.31','117.62.160.230','175.146.119.74','180.109.165.66','39.144.60.118','112.41.40.105','121.225.39.50','117.88.188.216','49.65.141.5','119.118.224.45','111.41.167.153','114.222.66.197','117.131.178.11','223.101.29.141'"
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=60, autocommit=True, charset='utf8mb4')
cur = c.cursor()
print('== A: 撞库账号 12-07 01:00 后 loginlog ==')
n = cur.execute("SELECT userid, sourceip, logtime, successflag FROM log.loginlog WHERE logtime >= '2026-12-07 01:00:00' AND userid IN (%s) ORDER BY logtime LIMIT 300" % accs)
print('rows:', n)
for r in cur.fetchall(): print(r)
print('== B: 撞库IP 12-07 01:00 后 loginlog ==')
n = cur.execute("SELECT userid, sourceip, logtime, successflag FROM log.loginlog WHERE logtime >= '2026-12-07 01:00:00' AND sourceip IN (%s) ORDER BY logtime LIMIT 300" % ips)
print('rows:', n)
for r in cur.fetchall(): print(r)
print('== C: 全日成功登录总数 ==')
cur.execute("SELECT COUNT(*), SUM(CASE WHEN successflag=1 THEN 1 ELSE 0 END) FROM log.loginlog WHERE logtime >= '2026-12-07 01:00:00'")
print(cur.fetchone())
c.close()
