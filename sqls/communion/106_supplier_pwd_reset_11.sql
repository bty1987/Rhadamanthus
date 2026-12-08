-- ============================================================================ 
-- 106_supplier_pwd_reset_11.sql
-- ============================================================================ 
-- 用途: 11 个供应商类账号(wyfl/wfyl/xafl 系)批量重置密码 + isLogin 登录授权(2026-12-07 用户点名清单)
--       照 77/80/82/83/88 号家法: 每账号独立 14 位密码(大小写+数字+@#*, 排除易混字符)+独立 16 字节盐,
--       pwdalgo=1 = PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64大写;
--       11 组哈希已全量过独立 Java 复核(exports/pwd_reset_106/VerifyBatch106.java, TOTAL=11 OK=11);
--       isLogin 同步置 1(登录授权, 照 83/88 号口径)。
--
-- 清单去重: 用户原始 15 行去重后 11 个唯一账号(wyfl/wfyl/xafl 四个账号在清单中重复出现各两次, 同一账号只重置一次)。
--
-- 🔴 与 83 号覆盖关系: xaflmaticizhuan 与 wfylhuangshigonjiangmeifeng 在 83 号 208 名单内(83 待执行,
--   UPDATE 无条件覆盖)——本 106 号须在 83 号之后执行, 或执行 83 号前将此二账号从 83 清单剔除,
--   否则 83 号会把本批密码覆盖为 83 清单值。其余 9 个不在 83 名单, 无冲突。
--   xaflmaticizhuan 特别说明: 此账号 pwdalgo=1 且明文从未发放(83 号批次结论), 本次重置正好解决"有密码无明文"问题。
--
-- 明文密码: 仅线下交付管理员(桌面: 供应商密码20261208-11账号.txt), 不落仓库。
--
-- 前置条件: 73号DDL + 密码加固 jar 已部署(生产已具备)
-- ⚠️ 存在性未实勘(本机 DNS 断): loginId 在库中不存在的账号 UPDATE 静默 0 行,
--   执行后按段4 核对, 0 行受影响者回报核拼写(83 号批次先例: wyfl/wfyl 拼写易串)。
-- 幂等性: 值幂等可重跑; 回滚方式: 段3(需先有 bak, 段1 建表含 IF NOT EXISTS 守卫)
-- ============================================================================ 

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_20261208_106 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId IN (
'wyflshengmeiruishicai',
'wfylhuangshigonjiangmeifeng',
'wyflanxianghejinmen',
'wyflguanzhucizhuan',
'xaflshengyaruanzheng',
'xaflrilikongtiao',
'xaflmaticizhuan',
'xafldongpengcizhuan',
'xafloubohuawei',
'xaflshengmeiruishicai',
'xafldingmeijichengdiaoding'
);

-- ---------- 段2: 11 条独立重置(每号独立密码+独立盐+isLogin授权) ----------

UPDATE communion.user
SET password = '48D582B9C10D2CF1F86184F177D7FAC6BC5F59CD773823541FF610FA54DD088C',
    pwdsalt  = '915BD45147926CC979DDC587C65B4B5B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflshengmeiruishicai' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '75B0CCB8C1BE57C292BDD574308DA51EE5477656B4E3D57085FB42BCC07CD0B8',
    pwdsalt  = 'CB381BB26891D64421FCBBC9047CC3D2',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wfylhuangshigonjiangmeifeng' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'A6A1C690AFF2DD9F552E461A636F3A3DAF5681A894A4A9693D1F8F3EC8B05788',
    pwdsalt  = '863EE1FB63050EEAB6299BF6C0D3640B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflanxianghejinmen' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'A3FE1ACA234ABF40C81D638FAF0E3EF4B7EAC2655D088837DE24BA32C860E7EA',
    pwdsalt  = '50DC247FD80F2A687EB82CB2AA27C818',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflguanzhucizhuan' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '20F6AEC63BFF69A918F55FC36A5F7884A14F5368B62386054E35AAABE065B283',
    pwdsalt  = 'DE57A70CF863424E31A9E5DF4E4151DD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflshengyaruanzheng' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '0779000612A006DF584DFDF46036BC4BA77E2F4EC63E8DA1A506E564F66C667F',
    pwdsalt  = '3D63E2912C59C46B6A6426635B0CCD41',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflrilikongtiao' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'C02B2217E47164D846BF7345BAF9DC17FF14E291887F063B80A9C1F26B463F65',
    pwdsalt  = 'BC8DB87EB48D2C22ED03A7BAA89BD260',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflmaticizhuan' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'A0BFE6B8115B32292C91D533A361D748E1EBBCF3ACC7B5CED10E47364CF2706A',
    pwdsalt  = '5DDA0A3E9A6DF2D14AF3DAF187BEAEC5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafldongpengcizhuan' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '71ADEF512C277DE32BE73886933D88CABA66706D359B22CA08189E4F019BD12A',
    pwdsalt  = '1C337A5F693EF1CA1FA2BE9B6947B88E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafloubohuawei' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'BE46402327C9069512FEA6CAC1E077817239F52AAE122C06DB0D567FB3BBA474',
    pwdsalt  = 'D3440F40359988D278F4B997CCF76A45',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflshengmeiruishicai' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '3F9A7FEEBA86E8DE4DE108480B4F208FC02658EED22754C469E5094F2C240DE4',
    pwdsalt  = 'B8E6096FD8A9ED0EDB35ED7225C084E3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafldingmeijichengdiaoding' AND pwdalgo IN (0,1);

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user u, communion.bak_user_pwd_20261208_106 b
-- SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
-- WHERE u.uid=b.uid;

-- ---------- 段4: 验证 ----------
-- SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (
'wyflshengmeiruishicai',
'wfylhuangshigonjiangmeifeng',
'wyflanxianghejinmen',
'wyflguanzhucizhuan',
'xaflshengyaruanzheng',
'xaflrilikongtiao',
'xaflmaticizhuan',
'xafldongpengcizhuan',
'xafloubohuawei',
'xaflshengmeiruishicai',
'xafldingmeijichengdiaoding'
);
-- 期望: 11(若某账号库中不存在则 <11, 缺谁看下一条);
-- SELECT loginId, pwdalgo, pwdreset, isLogin FROM communion.user WHERE loginId IN (
'wyflshengmeiruishicai',
'wfylhuangshigonjiangmeifeng',
'wyflanxianghejinmen',
'wyflguanzhucizhuan',
'xaflshengyaruanzheng',
'xaflrilikongtiao',
'xaflmaticizhuan',
'xafldongpengcizhuan',
'xafloubohuawei',
'xaflshengmeiruishicai',
'xafldingmeijichengdiaoding'
);
