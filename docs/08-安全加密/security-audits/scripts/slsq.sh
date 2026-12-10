#!/bin/bash
# SLS 只读查询包装: slsq.sh <from_epoch> <to_epoch> '<query>' [line] [offset]
# 输出原始 JSON,progress/明细由调用方解析
export PATH="$PATH:/c/Users/Admin/aliyun-cli"
FROM=$1; TO=$2; QUERY=$3; LINE=${4:-100}; OFFSET=${5:-0}
QJSON=$(python -c "import json,sys; print(json.dumps(sys.argv[1]))" "$QUERY")
MSYS_NO_PATHCONV=1 aliyun sls POST /logstores/erp-nginx-access/logs \
  --profile fl-analysis --region cn-beijing --auto-plugin-install false \
  --project fl-erp-prod --logstore erp-nginx-access \
  --header "Content-Type=application/json" \
  --body "{\"from\":$FROM,\"to\":$TO,\"query\":$QJSON,\"line\":$LINE,\"offset\":$OFFSET}"
