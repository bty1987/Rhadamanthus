# -*- coding: utf-8 -*-
"""
抽奖券批量补发(全国在窗活动逐个触发引擎差额补发)
用途: 预签适配 jar 部署后执行一次——引擎按差额(应得-已发)自动补:
      全国窗内预签未发签约赠(688张/19家)+北京签约/预签/每满(53号口径)+各活动存量差额
用法:
  python issue_lottery_coupons_batch.py --server https://erp.fanglin.cc --auth "<authentication串>"
  (--aids 可选, 默认69个在窗活动; --auth 为登录后 authentication 值, 管理员身份)
安全: 接口幂等(重复调用 diff=0 零副作用); 只发不删; 单活动失败不中断, 末尾汇总
"""
import argparse
import urllib.parse
import urllib.request
import json
import sys

DEFAULT_AIDS = "3552,3553,3554,3555,3556,3557,3558,3559,3560,3561,3562,3563,3564,3565,3566,3567,3568,3569,3570,3571,3572,3573,3574,3575,3576,3577,3578,3579,3580,3581,3582,3583,3584,3585,3586,3587,3588,3589,3590,3591,3592,3593,3594,3595,3596,3597,3598,3599,3600,3601,3602,3603,3604,3605,3606,3607,3608,3609,3610,3611,3612,3613,3614,3615,3616,3617,3618,3619,3620"


def post(server, auth, aid):
    data = urllib.parse.urlencode({
        "authentication": auth,
        "activity.aid": aid,
    }).encode("utf-8")

    req = urllib.request.Request(server.rstrip("/") + "/issueDecorationActivityItem.do", data=data)
    with urllib.request.urlopen(req, timeout=120) as resp:
        return json.loads(resp.read().decode("utf-8"))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--server", required=True, help="ERP 地址, 如 https://erp.fanglin.cc")
    parser.add_argument("--auth", required=True, help="登录 authentication 值(管理员身份)")
    parser.add_argument("--aids", default=DEFAULT_AIDS, help="逗号分隔的活动 aid(默认69个在窗活动)")
    args = parser.parse_args()

    aids = [a.strip() for a in args.aids.split(",") if a.strip()]
    total = 0
    ok = fail = 0

    for aid in aids:
        try:
            res = post(args.server, args.auth, aid)
            if res.get("errorCode") == 0:
                count = res.get("count") or 0
                total += count
                ok += 1
                print("aid=%s 补发 %s 张" % (aid, count))
            else:
                fail += 1
                print("aid=%s 失败: %s %s" % (aid, res.get("errorCode"), res.get("errorMsg")))
        except Exception as e:
            fail += 1
            print("aid=%s 异常: %s" % (aid, e))

    print("\n完成: 成功 %d / 失败 %d / 累计补发 %d 张" % (ok, fail, total))
    sys.exit(0 if fail == 0 else 1)


if __name__ == "__main__":
    main()
