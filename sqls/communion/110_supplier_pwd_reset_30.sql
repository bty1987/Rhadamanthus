-- ============================================================================ 
-- 110_supplier_pwd_reset_30.sql
-- ============================================================================ 
-- 用途: 30 个聚美家家俱/伟美家家具系供应商账号 + syhuaxi(沈阳华熙)批量重置密码 + isLogin 登录授权
--       (2026-12-08 用户点名清单, 照 77/80/82/83/88/106/107/108 号家法):
--       每账号独立 14 位密码(大小写+数字+@#*, 排除易混字符)+独立 16 字节盐,
--       pwdalgo=1 = PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64大写;
--       30 组哈希已全量过独立 Java 复核(exports/pwd_reset_110/VerifyBatch110.java, TOTAL=30 OK=30);
--       isLogin 同步置 1(登录授权, 照 83/88/106 号口径)。
--
-- 清单去重: 用户原始 32 行去重后 30 个唯一账号(syflzzjumeijiajiaju 与 xaflweimeijiajiaju
--   在清单中重复出现各两次, 同一账号只重置一次)。
--
-- ⚠️ 本机 DNS 断, 12-08 经云助手只读通道实勘 30/30 全部在库(roleId=16 主材厂商族):
--   sbaljumeijiaju(uid 54433) 与 hfflweimeijiaju(uid 55292) 为库中真实短拼账号, 非笔误,
--   库中无对应全拼 sbaljumeijiajiaju; 本批按用户清单原拼写执行。
--
-- 🔴 与既有批次关系: 与 83/103/104/106/107/108 号名单零重叠。
--   特别核对: 本批 hfflweimeijiaju(短拼, uid 55292) ≠ 104号的 hfflweimeijiajiaju(全拼, uid 55105),
--   两者为不同账号, 互不覆盖, 本批与 104 号可任意顺序执行。
--   ⚠️ 覆盖提示: 清单内多数账号现值已是 pwdalgo=1(部分 isLogin 已=1), 本次重置后
--   旧密码全部作废, 登录一律以本批新明文为准(线下交付)。
--
-- 明文密码: 仅线下交付管理员(桌面: 供应商密码20261208-聚美伟美系30账号.txt), 不落仓库。
--
-- 前置条件: 73号DDL + 密码加固 jar 已部署(生产已具备)
-- 幂等性: 值幂等可重跑; 回滚方式: 段3(需先有 bak, 段1 建表含 IF NOT EXISTS 守卫)
-- ============================================================================ 

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_20261208_110 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId IN (
'syhuaxi',
'syflzzjumeijiajiaju',
'dlfljumeijiajiaju',
'xaaljumeijiajiaju',
'hebaljumeijiajiaju',
'cqaljumeijiajiaju',
'hfaljumeijiajiaju',
'ccaljumeijiajiaju',
'whaljumeijiajiaju',
'syaljumeijiajiaju',
'sbaljumeijiaju',
'qdaljumeijiajiaju',
'ycaljumeijiajiaju',
'xaflweimeijiajiaju',
'ccflweimeijiajiaju',
'njaljumeijiajiaju',
'elweimeijiajiaju',
'whflweimeijiajiaju',
'hebflweimeijiajiaju',
'hfflweimeijiaju',
'syyjweimeijiajiaju',
'syflweimeijiajiaju',
'hkflweimeijiajiaju',
'cqflweimeijiajiaju',
'njflweimeijiajiaju',
'asaljumeijiajiaju',
'pjflweimeijiajiaju',
'bjflzzjumeijiajiaju',
'cdaljumeijiajiaju',
'cdflweimeijiajiaju'
);

-- ---------- 段2: 30 条独立重置(每号独立密码+独立盐+isLogin授权) ----------

UPDATE communion.user
SET password = '1AA1114F233C23EBC027C021436C11337A3B5721FD1CC8D927615872BC8BD718',
    pwdsalt  = 'E2807D7352407D937C3AFF4D10BAB9B6',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syhuaxi' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'CE1A20A66477260B7DA01770545289CC150F9AAB0CFD7F0714778843E910F187',
    pwdsalt  = '33CE11EEE280568ACE6DD306D2C14C20',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflzzjumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '5DFC0DBC88D3BCA40EA70D0D77C96DB8260D269CC8F6ACBD6F42950DE4180279',
    pwdsalt  = '5076964CC86849B8CCE4435236824165',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'dlfljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '7428813A614F56C88524B95CD89D05108636D99701B2870F1D3EDE24AB215316',
    pwdsalt  = '71B78B76D194EF262B527D2D000F59BC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '91A4F3698455315849C2DE5F1D8EA2B2B489B3D46612C0FCA5E345D0C57895AF',
    pwdsalt  = '2CC9B66DF151C7FE264EB26D5AF1A919',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '8EA5A3EAC7EFC0910A1B22185F7970EBEC6C9BB7F865A327B88F70B738840CD5',
    pwdsalt  = '509FDD66B6D7CA11F2B7E4D4F18AC067',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cqaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '5DA379D6749C8DD3892128C7169B07C2FE5A7F8506B98E16E30981A3E55FA525',
    pwdsalt  = '726B100D43210C7F68DEC4BC240F8E9A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'BD1D5AB787E546CC01681BF509E0B2755EFE8775C8D3168C0ED4554AB04F179A',
    pwdsalt  = 'C99C99BCFFB10AFBB53275DB60E08A28',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ccaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '88449D13107032394B466E0E410D6B2FCAF28818FA2192F0324AE0EE5D20AE8D',
    pwdsalt  = '40DCC1E2E210916A0C50E24CED9119DA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '5320E658FBDA11E417136E5AE24EAFA5C6FFD7F2D9FD4CA30D4A46B80E7AA09A',
    pwdsalt  = '6B2182F7D658423FCA2CB75B49C900EF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '7A618E39E3F59F4DC2B1F9FE09E88AFE9D01795DE80297E3946751825D920071',
    pwdsalt  = 'CF53D848F76DCFE48AF7839C9E38BA08',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'sbaljumeijiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'CAAD39C2286E9E3811FDD58B78B5F39F3F8B68EAD32A202DADD6DF84432F3075',
    pwdsalt  = 'C93C5A0FC483327FEB919C01F19D027F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qdaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'D461A2CF6F19540CFF82F64CB62BB5FA387326FFC8431426619463A5FF397903',
    pwdsalt  = 'DEC0D5A3BDE7F85492CFCF496B1CCB73',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ycaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '30931C4DBBD3FEB4C856B8407E0A3602199FF6581C7E83EDC1D1744BC45E99FB',
    pwdsalt  = '4C1A056E705DA0FA958CD9CFA824536F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '5B16196AD467F1C6356B9C89AEC3022475D6FF6F7E88FE22E4A37251367DE0CA',
    pwdsalt  = 'A6170F782834ABEFFD4198661925B74C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ccflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'A3089E4DFF749FDDBBBF527E7D61AB09150E04C7467EB6681A2803CC071EAE2D',
    pwdsalt  = 'CBF452E3B64FCF47E011EBC26ECF84E4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '332507058E271B17A7DCD95FE97E3AA694A1F93BBD3B3CD5FBD9DECC8762EDD6',
    pwdsalt  = '85C3C5FE33816B2F2DFE02A51854DB20',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'DF99347D8401B8873E1424DC6AF07BFD088FB286423C8605ABC80698C3E3B954',
    pwdsalt  = '16C82D67E2119C55552B9BD14ABA4765',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'A2940AB19E407BBD5CCE88E4BB780179053D59239C9DE267D7EEE1D16C6F29A5',
    pwdsalt  = '014829EBC47F4D39593DD56CEDABB321',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '9412CBEC2F78B2C4032802ECB348FE65AB454309580F9F46ABD513A2CA37A652',
    pwdsalt  = 'F3C21B528C50D16A0BAF1469E1C83C88',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflweimeijiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '0F20D2BC60375AC886DF9CF35EDFC944E27FE416527D40B35C728775AB86CF1E',
    pwdsalt  = '8329302185823D11EC4B2C36C9F4A35B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syyjweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '2BCECD4AEB0E9D5514C1414FA16A07C24D031163805A4DD4D6AEC4BA8F4F2856',
    pwdsalt  = '800328D61BFC570B171217EAACA747F4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '2D5A3D9008EF83644A8EB9315B720C13F2C6B5957CC0E3EA42A1CEE3A17B4E4C',
    pwdsalt  = '100B26B1F704FEF11A0407F7143593C8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hkflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'CD30936030C192A0C94DACD1E922243C56B5D45EE3C862335F34D1EE6D7CC5E9',
    pwdsalt  = '1F04480C5B4901CC0733088B74C57199',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cqflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'C72A5EAFF6C6B149E913F70FB1BDF0B0870F7D7D8B3B8F4ED46CEF4681DF2B02',
    pwdsalt  = '3930F952EC91F8E09185D31739B5794F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = 'D49C5E80B262B15FB92B8B768E91B5B346507E8DC59151D5751BEE762B78528C',
    pwdsalt  = '57382D40C73DEDF203093A5C968F6574',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '1A4C435AF1B385FEB8FF9F1D59A2E835645CBDAA739D50031CE33EA6017E2DF1',
    pwdsalt  = '3A7F53EA2913AF6FA99CEDE1D5B2F907',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'pjflweimeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '1B0EAEFA68860F2F535679F6229E6E058D12B9CA688125AC3E2F29FC3BC478A6',
    pwdsalt  = '0512B65BE1D4F0E583C54F7F1C1141D9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'bjflzzjumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '9B07DB65043CC571275B1078768960C0D963A758FCC854CB61CD3A968F5150B4',
    pwdsalt  = '536649831D48FB612F7341CC0F4B2D62',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cdaljumeijiajiaju' AND pwdalgo IN (0,1);

UPDATE communion.user
SET password = '67313830922A16DC0A5395ED56BE74BB90FF0FFA30916FAE3CEC64FAF7C8B8B0',
    pwdsalt  = '4E9CEBC65EFE4D065A0AE1F12E99F8B3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cdflweimeijiajiaju' AND pwdalgo IN (0,1);

-- ---------- 段3: 回滚(仅需要时执行) ----------
-- UPDATE communion.user u, communion.bak_user_pwd_20261208_110 b
-- SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
-- WHERE u.uid=b.uid;

-- ---------- 段4: 验证 ----------
-- SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (
'syhuaxi',
'syflzzjumeijiajiaju',
'dlfljumeijiajiaju',
'xaaljumeijiajiaju',
'hebaljumeijiajiaju',
'cqaljumeijiajiaju',
'hfaljumeijiajiaju',
'ccaljumeijiajiaju',
'whaljumeijiajiaju',
'syaljumeijiajiaju',
'sbaljumeijiaju',
'qdaljumeijiajiaju',
'ycaljumeijiajiaju',
'xaflweimeijiajiaju',
'ccflweimeijiajiaju',
'njaljumeijiajiaju',
'elweimeijiajiaju',
'whflweimeijiajiaju',
'hebflweimeijiajiaju',
'hfflweimeijiaju',
'syyjweimeijiajiaju',
'syflweimeijiajiaju',
'hkflweimeijiajiaju',
'cqflweimeijiajiaju',
'njflweimeijiajiaju',
'asaljumeijiajiaju',
'pjflweimeijiajiaju',
'bjflzzjumeijiajiaju',
'cdaljumeijiajiaju',
'cdflweimeijiajiaju'
);
-- 期望: 30(若某账号库中不存在则 <30, 缺谁看下一条);
-- SELECT loginId, pwdalgo, pwdreset, isLogin FROM communion.user WHERE loginId IN (
'syhuaxi',
'syflzzjumeijiajiaju',
'dlfljumeijiajiaju',
'xaaljumeijiajiaju',
'hebaljumeijiajiaju',
'cqaljumeijiajiaju',
'hfaljumeijiajiaju',
'ccaljumeijiajiaju',
'whaljumeijiajiaju',
'syaljumeijiajiaju',
'sbaljumeijiaju',
'qdaljumeijiajiaju',
'ycaljumeijiajiaju',
'xaflweimeijiajiaju',
'ccflweimeijiajiaju',
'njaljumeijiajiaju',
'elweimeijiajiaju',
'whflweimeijiajiaju',
'hebflweimeijiajiaju',
'hfflweimeijiaju',
'syyjweimeijiajiaju',
'syflweimeijiajiaju',
'hkflweimeijiajiaju',
'cqflweimeijiajiaju',
'njflweimeijiajiaju',
'asaljumeijiajiaju',
'pjflweimeijiajiaju',
'bjflzzjumeijiajiaju',
'cdaljumeijiajiaju',
'cdflweimeijiajiaju'
);
