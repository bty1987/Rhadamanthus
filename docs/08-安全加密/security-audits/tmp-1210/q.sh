#!/bin/bash
# usage: bash q.sh "<sls query>" "<outfile>"
export PATH="$PATH:/c/Users/Admin/aliyun-cli"
MSYS_NO_PATHCONV=1 aliyun sls get-logs-v2 \
  --profile fl-analysis --region cn-beijing --auto-plugin-install false \
  --project fl-erp-prod --logstore erp-nginx-access \
  --from 1796749270 --to 1796835670 \
  --query "$1" > "$2" 2>&1
