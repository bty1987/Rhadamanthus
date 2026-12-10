import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
names = open('seg3_names.txt').read().strip()
def q(sql, tag):
    try:
        cur.execute(sql)
        print('== %s (%d rows):' % (tag, cur.rowcount))
        for r in cur.fetchall(): print(tag+'|'+'|'.join(str(x) for x in r))
    except Exception as e:
        print('== %s ERR: %s' % (tag, str(e)[:150]))
q("SELECT COUNT(*) FROM communion.operation", "OP_TOTAL")
q("SELECT through, COUNT(*) FROM communion.operation GROUP BY through ORDER BY through", "THROUGH_NOW")
q("SELECT COUNT(*) FROM communion.operation WHERE type=1", "TYPE1_NOW")
q("SELECT operation FROM communion.operation WHERE through=1 ORDER BY operation", "T1_NOW_FULL")
q("SELECT operation FROM communion.operation WHERE operation IN (%s)" % names, "SEG3_EXISTING")
c.close()
