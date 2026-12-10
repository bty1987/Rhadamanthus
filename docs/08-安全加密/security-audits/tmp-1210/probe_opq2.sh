#!/bin/bash
python3 - <<'PYEOF'
import pymysql
c = pymysql.connect(host='rr-2zeu742hyrc68mn5o.mysql.rds.aliyuncs.com', port=3306, user='fanglin1918', password='Fanglin1918!', connect_timeout=20, read_timeout=120, autocommit=True, charset='utf8mb4')
cur = c.cursor()
cur.execute("SELECT oid, operation, through, type, status, `write`, system FROM communion.operation WHERE operation IN ('queryChartForLogin','queryCustomerDeptRuleByDbidForSF','updateCustomerChanceForSF','addCustomerLead','queryWorksheet','queryNormpack','checkModule')")
print('== OPS:')
for r in cur.fetchall(): print('OPS|'+'|'.join(str(x) for x in r))
c.close()
PYEOF
