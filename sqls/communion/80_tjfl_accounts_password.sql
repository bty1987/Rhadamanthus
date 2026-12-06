-- =====================================================================
-- 80号: 天津系结算账号一号一密(15账号)——照77号家法
-- =====================================================================
-- 用途:
--   15 个天津系结算账号(tjfl* 统一密码批次)一号一密:
--   - 每账号独立 14 位密码(大小写+数字+@#*符号, 排除易混字符)与独立 16 字节盐, 互不相同;
--   - 存储 pwdalgo=1: PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64;
--   - 15 组 (密码,盐,哈希) 已全量过线上 PasswordHasher(Java) 验证: verify=true / isWeak=false / checkStrength=true;
--   - isLogin 同步授权 0→1: 实测 12 账号 isLogin=0 登录禁用(110004), 3 账号已授权维持;
--   - 现状: 3 账号此前已 algo=1(覆盖为新密码), 12 账号旧 MD5;
--   - 明文密码清单仅线下交付管理员(不入库/不进日志), 桌面: 结算账号密码20261206.txt
--
-- 前置条件:
--   - 73号DDL(pwdalgo/pwdsalt/pwdreset/pwdexpire列)已执行;
--   - 密码加固 jar(common/personel)已部署(旧jar不识别 algo=1 行——先发版后改密)。
--
-- 幂等性: bak 表 IF NOT EXISTS 守卫; 各 UPDATE 按值幂等, 可重跑。
--
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_pwd_tjfl_20261206_80 b
--   SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
--   WHERE u.uid=b.uid;
--
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (/*15账号*/);  -- 应=15
-- =====================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_tjfl_20261206_80 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId IN (
'tjflaopudiaoding',
  'tjflmengnalishacizhuan',
  'tjflmakeboluocizhuan',
  'tjfltatamummen',
  'tjfloushennuocizhuan',
  'tjflhuidaweiyu',
  'tjfljinyitaocizhuan',
  'tjfljiumuweiyu',
  'tjfljianleilishi',
  'tjflshengxiangdiban',
  'tjfldongzhikontiao',
  'tjfloupaidingzhijiaju',
  'tjflsonxiadengju',
  'tjflrilizhongyangkontiao',
  'tjflhengjieweiyu'
);

SELECT COUNT(*) AS bak_rows FROM communion.bak_user_pwd_tjfl_20261206_80;  -- 应=15

-- ---------- 段2: 一号一密(15条独立UPDATE, 每号独立密码+独立盐+isLogin授权) ----------

UPDATE communion.user
SET password = 'CE63388589041A895B23AB1C7346506A22BB2E82ECCD1A6DEFC0E88D624A1EDA',
    pwdsalt  = 'A4A2D3E6342256F3F0ED50E5D548E777',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflaopudiaoding';

UPDATE communion.user
SET password = '54E36368D99B3AF2826997C398CE2582C12BAB9AAE999343A8C5D8129FBAD0D1',
    pwdsalt  = 'A33849637EC287B33269DCDF7A7A3F91',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflmengnalishacizhuan';

UPDATE communion.user
SET password = '1F76E139A4D56AE3BCFBE33BC2A16A089D4CECB1F1B759C9966205B30EA8A79C',
    pwdsalt  = 'F0D2E3EC87B6B4ACB1A53959A73F6282',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflmakeboluocizhuan';

UPDATE communion.user
SET password = 'E4AD96D224D07270D84018A81EF6727EC1220AB85C8A2EFF98EE8A4A4D06A28C',
    pwdsalt  = '86CCB7DEEA7285D013180CCC317EBF13',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjfltatamummen';

UPDATE communion.user
SET password = '47BCF924508B7E11D6E29791BA9E673D928406318767A4CEC30D31EC917BB6D6',
    pwdsalt  = '0FB50AD3DF8D720A52E0853455723894',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjfloushennuocizhuan';

UPDATE communion.user
SET password = '94C68C2882D021C6B410945A4190CD3819293189437AA691333AC0CCAEFE6BAE',
    pwdsalt  = '4355404879E18FDB2E628F0DC49FF07C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflhuidaweiyu';

UPDATE communion.user
SET password = '53CF7600DA2CFAF39F3EEACBCCAADB4F0726F63BC3A30572F988DBDFFEACB96E',
    pwdsalt  = 'C92A958AD99EC9D2E73FB69CE90891DA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjfljinyitaocizhuan';

UPDATE communion.user
SET password = 'AB23BF97638D08CD5E9294016A978877419ECD0EBDE93D74F99BEC0354251B14',
    pwdsalt  = 'D8DDD1326F253CC53F2C53DA3AFB7203',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjfljiumuweiyu';

UPDATE communion.user
SET password = 'DCDB21B5E2B75883483A7885F1F0D5E571765A0914F58389C13A7376EE6EBFFE',
    pwdsalt  = '89A716102732549D6BF12B457BCA3A4E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjfljianleilishi';

UPDATE communion.user
SET password = '65037910252E523000FFEB31A63844626A996537DD11D3AE8D967276206905B1',
    pwdsalt  = '762C72673688FB5BABAFE738F261A7E7',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflshengxiangdiban';

UPDATE communion.user
SET password = '4E836E3D68726556CE30C639953FDCC5E663080B9E00F061A6ACCA21EE21E906',
    pwdsalt  = '34F0F57228934E4BF97A052434D278FC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjfldongzhikontiao';

UPDATE communion.user
SET password = '9297ACE1C18252DF183CDF7E27F0FDBEC47DA4848D1C11131342275CFAA59165',
    pwdsalt  = 'FD73F91EC2F2007C78379BFAE96B8D06',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjfloupaidingzhijiaju';

UPDATE communion.user
SET password = '868F874B271EAD7A0163853069ECFFD11F86EAAE9A8530996E5BC9652C8DC207',
    pwdsalt  = '86C8944120D9C1DE59B66C911845A6C5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflsonxiadengju';

UPDATE communion.user
SET password = '585641D76DD340B613C27AC375C841048D8FE7A066E1B89BED038F684AAEC296',
    pwdsalt  = '8F5BD2D10318EECF8E6D9863D9488BF8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflrilizhongyangkontiao';

UPDATE communion.user
SET password = '7A78F9897256915517611DA44BE4381D01CD4AF43BC6DE688F71FEB5C2D47E20',
    pwdsalt  = '7C94C8EFD8D44750D09FFD05F91D9545',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflhengjieweiyu';

-- ---------- 验证 ----------
SELECT COUNT(*) AS verified FROM communion.user
WHERE pwdalgo = 1 AND pwdsalt IS NOT NULL AND isLogin = 1
  AND loginId IN (
'tjflaopudiaoding',
  'tjflmengnalishacizhuan',
  'tjflmakeboluocizhuan',
  'tjfltatamummen',
  'tjfloushennuocizhuan',
  'tjflhuidaweiyu',
  'tjfljinyitaocizhuan',
  'tjfljiumuweiyu',
  'tjfljianleilishi',
  'tjflshengxiangdiban',
  'tjfldongzhikontiao',
  'tjfloupaidingzhijiaju',
  'tjflsonxiadengju',
  'tjflrilizhongyangkontiao',
  'tjflhengjieweiyu'
);  -- 应=15
