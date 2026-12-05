-- =====================================================================
-- 77号: 结算账号统一复杂密码(62账号清单, 61行生效, 1账号loginId不存在见下)
-- =====================================================================
-- 用途:
--   为 62 个结算账号(驻店/导购类结算登录号)统一设置复杂密码, 替代简单密码, 避免弱密码被撞库:
--   - 密码(明文, 仅线下交付管理员, 不入库不进日志): 58GD9y#VWWyLH
--   - 存储格式按密码加固方案(pwdalgo=1): PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64
--     password = 4C38C7B0D611493A3B22C3231D24BC74AC85B241E39A7A600B1BCACF503CF0B9
--     pwdsalt  = 6F03F11D8DE8B7FC5DF1816D3D26E066
--   - 哈希已与线上 PasswordHasher(Java) 交叉验证一致, verify=true / isWeak=false / checkStrength=true
--   - pwdreset=0 / pwdexpire=NULL: 强密码直设, 不触发强制改密
--
-- ⚠️ 清单核对(生产实测 2026-12-05):
--   - 61/62 命中 communion.user(pwdalgo=0/status=0/password 32位, 全部旧MD5形态);
--   - 'flziysonxiazonhediangi' 不存在, 疑似账单笔误(自营系列无此号), 未纳入本批, 待确认正确loginId后另补;
--   - 'Enlinzhenglinchugui' 生产实际为小写 enlinzhenglinchugui, MySQL 大小写不敏感可正常命中。
--
-- ⚠️ 应用层会话未踢: 直改库不触发 revokeUser, 这批账号已有令牌存活至自然过期(结算账号场景风险低);
--    如需立即生效请改后由管理员按账号走 resetPassword 链(会重新生成随机密码, 与本批统一密码冲突, 二选一)。
--
-- 前置条件:
--   - 73号DDL(pwdalgo/pwdsalt/pwdreset/pwdexpire列)已执行;
--   - 密码加固 jar(core/personel)已部署(旧jar不识别 algo=1 行, 换码后登录将失败——先发版后改密)。
--
-- 幂等性: bak 表 IF NOT EXISTS 守卫; UPDATE 按值重复执行结果一致, 可重跑。
--
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_pwd_settle_20261205_77 b
--   SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire
--   WHERE u.uid=b.uid;
--   (⚠️ 新密码交付前回滚=维持原弱密码, 泄露面不变)
--
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE loginId IN (/*清单*/ ) AND pwdalgo=1
--     AND password='4C38C7B0D611493A3B22C3231D24BC74AC85B241E39A7A600B1BCACF503CF0B9';  -- 应=61
-- =====================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_settle_20261205_77 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire
FROM communion.user
WHERE loginId IN (
  'dlflzhenglinchugui',
  'cqflzhenglindingzhi',
  'ccalzhenglinbanshi',
  'ccflzhenglinbanshi',
  'sbalzhenglinchugui',
  'sbalzhenglinzhengjiadingzhi',
  'Enlinzhenglinchugui',
  'syflzzzhenglinchugui',
  'flzzzhenglinmum',
  'xxalzhenglinmuye',
  'xaalzhenglinchugui',
  'xaflzhenglinzhengjiadingzhi',
  'njalzhenglinchugui',
  'syflxinwanshishicai',
  'ycalzhenglinzhengjiadingzhi',
  'cyflzhenglinzhengjiadingzhi',
  'syalzhenglinzhengjiadingzhi',
  'hebalzhenglinmumen',
  'hfflzhenglinquanwudingzhi',
  'hfalzhenglinzhengjiadingzhi',
  'hfalzhenglinmumen',
  '1918zhenglinchugui',
  'tjalzhenglinmumen',
  'tjflzhenglin',
  'tjflmakeboluocizhuan',
  'tjflmengnalishacizhuan',
  'tjflaopudiaoding',
  'wyflguanzhucizhuan',
  'wyflanxianghejinmen',
  'qdalzhenglinzhengjiadingzhi',
  'qdalzhenglinmumen',
  'cdalzhenglinmumen',
  'aqflzzzhenglin',
  'yjzhenglin',
  'qgzysygs0001',
  'qgzycdgs0001',
  'qgzyqdgs0001',
  'qgzybjgs0001',
  'yjziyingpinpai',
  'flziysonxiazonhediangi',
  'flzylishengjingshui',
  'flzyxilinmenruanti',
  'flzyjiuyangdianqi',
  'flzydongshengheshicai',
  'flzyhaotaitailiangyijia',
  'flzyyundingmenchuang',
  'flzykelinmeifeng',
  'flzyxingyueshenfangdaoanquanmen',
  'flzyruiboshuicao',
  'flzykelejieju',
  'ziyingjiatianhaomanxitongmenchua',
  'flzyhaierziyingdianqi',
  'ahflmeiguihong',
  'aqfldongzhikongtiao',
  'aqflguanzhucizhuan',
  'aqflaopudiaoding',
  'aqflmengnalishacizhuan1',
  'aqflmakeboluocizhuan',
  'aqflzhibang',
  'aqfljianpaiweiyu',
  'aqflshimisiranqireshuiqi',
  'aqflwanglifangdaomen'
);

SELECT COUNT(*) AS bak_rows FROM communion.bak_user_pwd_settle_20261205_77;  -- 应=61

-- ---------- 段2: 统一设置复杂密码(PBKDF2, pwdalgo=1) ----------
UPDATE communion.user
SET password = '4C38C7B0D611493A3B22C3231D24BC74AC85B241E39A7A600B1BCACF503CF0B9',
    pwdsalt  = '6F03F11D8DE8B7FC5DF1816D3D26E066',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL
WHERE loginId IN (
  'dlflzhenglinchugui',
  'cqflzhenglindingzhi',
  'ccalzhenglinbanshi',
  'ccflzhenglinbanshi',
  'sbalzhenglinchugui',
  'sbalzhenglinzhengjiadingzhi',
  'Enlinzhenglinchugui',
  'syflzzzhenglinchugui',
  'flzzzhenglinmum',
  'xxalzhenglinmuye',
  'xaalzhenglinchugui',
  'xaflzhenglinzhengjiadingzhi',
  'njalzhenglinchugui',
  'syflxinwanshishicai',
  'ycalzhenglinzhengjiadingzhi',
  'cyflzhenglinzhengjiadingzhi',
  'syalzhenglinzhengjiadingzhi',
  'hebalzhenglinmumen',
  'hfflzhenglinquanwudingzhi',
  'hfalzhenglinzhengjiadingzhi',
  'hfalzhenglinmumen',
  '1918zhenglinchugui',
  'tjalzhenglinmumen',
  'tjflzhenglin',
  'tjflmakeboluocizhuan',
  'tjflmengnalishacizhuan',
  'tjflaopudiaoding',
  'wyflguanzhucizhuan',
  'wyflanxianghejinmen',
  'qdalzhenglinzhengjiadingzhi',
  'qdalzhenglinmumen',
  'cdalzhenglinmumen',
  'aqflzzzhenglin',
  'yjzhenglin',
  'qgzysygs0001',
  'qgzycdgs0001',
  'qgzyqdgs0001',
  'qgzybjgs0001',
  'yjziyingpinpai',
  'flziysonxiazonhediangi',
  'flzylishengjingshui',
  'flzyxilinmenruanti',
  'flzyjiuyangdianqi',
  'flzydongshengheshicai',
  'flzyhaotaitailiangyijia',
  'flzyyundingmenchuang',
  'flzykelinmeifeng',
  'flzyxingyueshenfangdaoanquanmen',
  'flzyruiboshuicao',
  'flzykelejieju',
  'ziyingjiatianhaomanxitongmenchua',
  'flzyhaierziyingdianqi',
  'ahflmeiguihong',
  'aqfldongzhikongtiao',
  'aqflguanzhucizhuan',
  'aqflaopudiaoding',
  'aqflmengnalishacizhuan1',
  'aqflmakeboluocizhuan',
  'aqflzhibang',
  'aqfljianpaiweiyu',
  'aqflshimisiranqireshuiqi',
  'aqflwanglifangdaomen'
);

SELECT ROW_COUNT() AS updated_rows;  -- 应=61

-- ---------- 验证 ----------
SELECT COUNT(*) AS verified FROM communion.user
WHERE pwdalgo = 1
  AND password = '4C38C7B0D611493A3B22C3231D24BC74AC85B241E39A7A600B1BCACF503CF0B9'
  AND pwdsalt = '6F03F11D8DE8B7FC5DF1816D3D26E066'
  AND loginId IN (
  'dlflzhenglinchugui',
  'cqflzhenglindingzhi',
  'ccalzhenglinbanshi',
  'ccflzhenglinbanshi',
  'sbalzhenglinchugui',
  'sbalzhenglinzhengjiadingzhi',
  'Enlinzhenglinchugui',
  'syflzzzhenglinchugui',
  'flzzzhenglinmum',
  'xxalzhenglinmuye',
  'xaalzhenglinchugui',
  'xaflzhenglinzhengjiadingzhi',
  'njalzhenglinchugui',
  'syflxinwanshishicai',
  'ycalzhenglinzhengjiadingzhi',
  'cyflzhenglinzhengjiadingzhi',
  'syalzhenglinzhengjiadingzhi',
  'hebalzhenglinmumen',
  'hfflzhenglinquanwudingzhi',
  'hfalzhenglinzhengjiadingzhi',
  'hfalzhenglinmumen',
  '1918zhenglinchugui',
  'tjalzhenglinmumen',
  'tjflzhenglin',
  'tjflmakeboluocizhuan',
  'tjflmengnalishacizhuan',
  'tjflaopudiaoding',
  'wyflguanzhucizhuan',
  'wyflanxianghejinmen',
  'qdalzhenglinzhengjiadingzhi',
  'qdalzhenglinmumen',
  'cdalzhenglinmumen',
  'aqflzzzhenglin',
  'yjzhenglin',
  'qgzysygs0001',
  'qgzycdgs0001',
  'qgzyqdgs0001',
  'qgzybjgs0001',
  'yjziyingpinpai',
  'flziysonxiazonhediangi',
  'flzylishengjingshui',
  'flzyxilinmenruanti',
  'flzyjiuyangdianqi',
  'flzydongshengheshicai',
  'flzyhaotaitailiangyijia',
  'flzyyundingmenchuang',
  'flzykelinmeifeng',
  'flzyxingyueshenfangdaoanquanmen',
  'flzyruiboshuicao',
  'flzykelejieju',
  'ziyingjiatianhaomanxitongmenchua',
  'flzyhaierziyingdianqi',
  'ahflmeiguihong',
  'aqfldongzhikongtiao',
  'aqflguanzhucizhuan',
  'aqflaopudiaoding',
  'aqflmengnalishacizhuan1',
  'aqflmakeboluocizhuan',
  'aqflzhibang',
  'aqfljianpaiweiyu',
  'aqflshimisiranqireshuiqi',
  'aqflwanglifangdaomen'
);  -- 应=61
