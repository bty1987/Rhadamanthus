import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
def q(sql, tag):
    try:
        cur.execute(sql)
        print('== %s (%d rows):' % (tag, cur.rowcount))
        for r in cur.fetchall(): print(tag+'|'+'|'.join(str(x) for x in r))
    except Exception as e:
        print('== %s ERR: %s' % (tag, str(e)[:150]))
q("SELECT COUNT(*) FROM communion.operation WHERE operation IN ('addGroupUser','affirmDecorationPayment','affirmSalesPayment','confirmDecorationBelong','makeSession','queryDecorationOrderByOrderId','queryGroupInfoByCode','queryGroupUser','queryMemberCard','queryMemberDetail','saveWXOpenUnion','showImg','img','other')", "P118_COUNT14")
q("SELECT operation, through, type FROM communion.operation WHERE operation IN ('img','other','showImg','queryGroupInfoByCode','makeSession','saveWXOpenUnion')", "P118_KEY6")
q("SELECT COUNT(*) FROM communion.operation WHERE type=1", "TYPE1_TOTAL")
q("SELECT through, COUNT(*) FROM communion.operation GROUP BY through ORDER BY through", "THROUGH_FINAL")
q("SELECT `key`, value FROM communion.systemconfig WHERE `key` IN ('authBareCredentialReject','authBareType2Only')", "S85_KEYS")
q("SELECT COUNT(*) FROM communion.operation WHERE name IS NULL", "NAME_NULL_CHECK")
c.close()
