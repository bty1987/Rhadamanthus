#!/bin/bash
python3 - <<'PYEOF'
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
q("SELECT oid, operation, name, through, type, status, write FROM communion.operation WHERE operation IN ('queryChartForLogin','queryCustomerDeptRuleByDbidForSF','updateCustomerChanceForSF','addCustomerLead','queryWorksheet','queryNormpack','checkModule')", "OPS")
q("SELECT o.operation, COUNT(*) ro_rows, COUNT(DISTINCT ro.rid) roles FROM communion.operation o LEFT JOIN communion.roleoperation ro ON ro.oid=o.oid WHERE o.operation IN ('queryChartForLogin','queryCustomerDeptRuleByDbidForSF','addCustomerLead','queryWorksheet') GROUP BY o.operation", "ROLEOP_AUTH")
q("SELECT rid, company, COUNT(*) FROM communion.roleoperation ro JOIN communion.operation o ON o.oid=ro.oid WHERE o.operation='queryChartForLogin' GROUP BY rid, company LIMIT 10", "QCHART_AUTH_DETAIL")
c.close()

PYEOF
