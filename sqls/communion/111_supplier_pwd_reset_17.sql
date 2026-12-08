-- ============================================================================ 
-- 111_supplier_pwd_reset_17.sql
-- ============================================================================ 
-- 用途: 17 个供应商类账号(yj*系10 + hffl*系2 + ahfl*系3 + cdal/dlfl各1)批量重置密码 + isLogin 登录授权
--       (2026-12-08 用户点名清单, 照 77/80/82/83/88/106/107/108/110 号家法):
--       每账号独立 14 位密码(大小写+数字+@#*, 排除易混字符)+独立 16 字节盐,
--       pwdalgo=1 = PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64大写;
--       17 组哈希已全量过独立 Java 复核(exports/pwd_reset_111/VerifyBatch111.java, TOTAL=17 OK=17);
--       isLogin 同步置 1(登录授权, 照 83/88/106 号口径; 本批 16 个账号现值 isLogin=0 禁用态)。
--
-- 清单: 用户 17 行无重复。
--
-- ⚠️ 拼写修正(12-08 云助手只读实勘 17/17 在库, 照 82 号"以正确拼写纳入"先例):
--   hfllaoban       → ahfllaoban      (uid 27106, 安徽方林系 ah 前缀, 库无 hfllaoban)
--   syyjzhibangchugu → syyjzhibangchugui(uid 54958, 尾缀 "ui", 库无 syyjzhibangchugu)
--   (95/104号批次"hfllaoban/syyjzhibangchugu 真缺失"记录即此两拼写差异)
--
-- 🔴 与 104 号覆盖关系: dlfltusilamen(uid 45319)在 104 号名单内(104 为无条件 UPDATE)——
--   本 111 号须在 104 号之后执行, 或执行 104 号前将 dlfltusilamen 从 104 清单剔除,
--   否则后执行的一方会覆盖先执行一方的密码。其余 16 个账号与 83/103/104/105/106/107/108/110 号零重叠(grep 已核)。
--   ⚠️ 覆盖提示: 本批多数账号现值已 pwdalgo=1, 重置后旧密码全部作废, 一律以本批新明文为准。
--
-- 明文密码: 仅线下交付管理员(桌面: 供应商密码20261208-17账号.txt), 不落仓库。
--
-- 前置条件: 73号DDL + 密码加固 jar 已部署(生产已具备)
-- 幂等性: 值幂等可重跑; 回滚方式: 段3(需先有 bak, 段1 建表含 IF NOT EXISTS 守卫)
-- ============================================================================ 

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_20261208_111 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId IN (
'cdalguanzhucizhuan',
'ahflmeierkaite',
'ahflshengxiang',
'ahfllaoban',
'hfflgejiangmenchuang',
'hfflmeisamenchuang',
'yjdiledire',
'yjshimisijinshuiqi',
'syyjzhibangchugui',
'yjjianpaiweiyu',
'yjyuanlongxingdire',
'yjchangchengcizhuan',
'yjaopudiaoding',
'yjdingfengjiameidiaoding',
'yjsanlingdianjixinfeng',
'yjmingyajumumen',
'dlfltusilamen'
);

-- ---------- 段2: 17 条独立重置(每号独立密码+独立盐+isLogin授权) ----------

UPDATE communion.user
SET password = 'B19612AEF2BAF494325C097878C62223EFE20A7482E87540DBEAC1BF2D9228A6',
    pwdsalt  = '9477D18450C151F15BC8422696E87F52',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cdalguanzhucizhuan' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'B05EE7D9E0222A1C48FE10218D1E2A9D86855CED3E848A003158A36F36C493AF',
    pwdsalt  = '3D486B8D063DC6F8D242151AEA060C38',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflmeierkaite' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'F066FEA0F305C96717DA4C7C55FBABBA4B55033DC9E3DD9FDE4789EF952FD02F',
    pwdsalt  = 'A18C22BAEB0856B23AA54568A3EFA7CB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflshengxiang' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '580012C8A1CE58EA5AB6BEBA79279A9C585289BCAADFBE67DD18C50C6944B2B7',
    pwdsalt  = '66480CC513018F490CE5C14A2CE0A47C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahfllaoban' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '17A6E20E96F6949EA2D599EE44AA15BC408D2FD942D6CC8F9802AEFC607A557F',
    pwdsalt  = '1AD8ED849DA40971EECE237855879C7E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflgejiangmenchuang' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '56A766251C4CD71CF12391B2134B5CD79D18AF38CAA055ACE4E26819E63EAB3F',
    pwdsalt  = 'AF9EC5528A9304C7C55908FFB6CE5BBC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflmeisamenchuang' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'DCC7DD21511F12707A2ACACBD190B30B179E3FB338768AA0E2458FF47DD59253',
    pwdsalt  = 'E3DD1ED2A3FF269C0EFE8F4428253CBF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjdiledire' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '2A6FD01165C0237F5DB4A3242D6C4D8AB1060CC86224D11A06A362989126FC84',
    pwdsalt  = 'B301F7DF2FA21B88312F71451A78E465',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjshimisijinshuiqi' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'CDF97F18FD9D17BA88CC05CC52ADD1636AF57BCB891BF7573EDD3C3F9A586041',
    pwdsalt  = '89201F202A1D76FF13AFE2FF360F8280',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syyjzhibangchugui' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'B6BD14984A9D4C5E69063C3F6FF334B6AD286EF442B900A8AA2411AC1610D378',
    pwdsalt  = '71DF04AF2F77641596829D85F8AF44CB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjjianpaiweiyu' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '0C0FC086E1F8D57E120EF8A20001A0ED3674DEA5FF3A143386B0B17B17DE016E',
    pwdsalt  = '473C5389B5E1DCBB1FA1BE90FBAF9C0B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjyuanlongxingdire' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '6498E916FA253298C61AFE7D1B393B980538BEACB50DC16184F7421EA2CAB77F',
    pwdsalt  = '91FC0A4BAB64A247E46BEFC2BEE1EECA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjchangchengcizhuan' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '998A0E86600E9F3DA5843C0ABFF0E85952E2C990003258D35B8A2CD23A199017',
    pwdsalt  = '432F48676DEF31B4F74F88D09397ED3E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjaopudiaoding' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '0A349DF3FCA67F10C085ED74A4DAFAB5E3FDF071E406A74876D6C3D942168B11',
    pwdsalt  = '28049D30E84359EB2B6237983DCE0EA0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjdingfengjiameidiaoding' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'A5C960DF2955F7294BA529EBCAD4DEE275462559A97A78B5F5E6F05C366F83BC',
    pwdsalt  = '458D9E314FEA8A17117E09EED826FCF5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjsanlingdianjixinfeng' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '204798A9844F0F8EFDF8DBA9F29E3A6E3BF87A853987B0113EA226C30B41433C',
    pwdsalt  = '462C93EFFC13F25F9B7EDF6C48E4AB13',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjmingyajumumen' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'C9E07F4CD8BD14225AFD3E1C0ABDBE1AE45ADBE1A2EC9B1BBB4003E0CCE7D047',
    pwdsalt  = 'DBD3CAE88CCE9ED7927455E3DEBF25BA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'dlfltusilamen' AND pwdalgo IN (0,1);

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user u, communion.bak_user_pwd_20261208_111 b
-- SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
-- WHERE u.uid=b.uid;

-- ---------- 段4: 验证 ----------
-- SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (
'cdalguanzhucizhuan',
'ahflmeierkaite',
'ahflshengxiang',
'ahfllaoban',
'hfflgejiangmenchuang',
'hfflmeisamenchuang',
'yjdiledire',
'yjshimisijinshuiqi',
'syyjzhibangchugui',
'yjjianpaiweiyu',
'yjyuanlongxingdire',
'yjchangchengcizhuan',
'yjaopudiaoding',
'yjdingfengjiameidiaoding',
'yjsanlingdianjixinfeng',
'yjmingyajumumen',
'dlfltusilamen'
);
-- 期望: 17(若某账号库中不存在则 <17, 缺谁看下一条);
-- SELECT loginId, pwdalgo, pwdreset, isLogin FROM communion.user WHERE loginId IN (
'cdalguanzhucizhuan',
'ahflmeierkaite',
'ahflshengxiang',
'ahfllaoban',
'hfflgejiangmenchuang',
'hfflmeisamenchuang',
'yjdiledire',
'yjshimisijinshuiqi',
'syyjzhibangchugui',
'yjjianpaiweiyu',
'yjyuanlongxingdire',
'yjchangchengcizhuan',
'yjaopudiaoding',
'yjdingfengjiameidiaoding',
'yjsanlingdianjixinfeng',
'yjmingyajumumen',
'dlfltusilamen'
);
