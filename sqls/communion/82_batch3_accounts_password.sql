-- =====================================================================
-- 82号: 结算账号一号一密第三批(美居/伟美/整林定制系 31 账号)——照77/80号家法
-- =====================================================================
-- 用途:
--   31 个结算账号(美居家居/伟美家居/整林定制系)一号一密:
--   - 每账号独立 14 位密码(大小写+数字+@#*符号, 排除易混字符)与独立 16 字节盐, 互不相同;
--   - 存储 pwdalgo=1: PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64;
--   - 31 组 (密码,盐,哈希) 已全量过线上 PasswordHasher(Java) 验证: verify=true / isWeak=false / checkStrength=true;
--   - isLogin 同步授权 0→1: 实测 31 账号全部 isLogin=0 登录禁用(110004);
--   - pwdreset=0 / pwdexpire=NULL: 强密码直设, 不触发强制改密;
--   - 明文密码清单仅线下交付管理员(不入库/不进日志), 桌面: 结算账号密码20261206-第三批.txt
--
-- 清单核对(生产实测 2026-12-06):
--   - 用户清单 59 项去重 58 个, 全部存在(含上批缺失的 flziysonxiazonhedianqi(57532, 正确拼写)与 hebfld(60082));
--   - 其中 27 个**已是 pwdalgo=1**(77号已覆盖的 flzy 系/yjziyingpinpai/qgzy 4 个/aqflzzzhenglin/syflxinwanshishicai
--     + 另有 cqalzhenglinchugui/whalzhenglinzhengjiadingzhi/ccalzhenglinzhengjiadingzhi/njalzhenglinzhengjiadingzhi/
--     cqaljumeijiajiaju/hfflweimeijiaju/syyjweimeijiajiaju/syalzhenglinmumen 等已先行配置)——
--     **密码可能已分发使用, 本批不重新生成避免失效**, 仅补尚未配置的 31 个;
--   - 本批 31 个全部 pwdalgo=0/32位旧MD5/isLogin=0。
--
-- ⚠️ 应用层会话未踢: 直改库不触发 revokeUser, 既有令牌存活至自然过期(结算账号场景风险低)。
--
-- 前置条件:
--   - 73号DDL(pwdalgo/pwdsalt/pwdreset/pwdexpire列)已执行;
--   - 密码加固 jar(common/personel)已部署(旧jar不识别 algo=1 行——先发版后改密)。
--
-- 幂等性: bak 表 IF NOT EXISTS 守卫; 各 UPDATE 按值幂等, 可重跑。
--
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_pwd_batch3_20261206_82 b
--   SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
--   WHERE u.uid=b.uid;
--
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (/*31账号*/);  -- 应=31
-- =====================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_batch3_20261206_82 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId IN (
'whalzhenglinmumen',
  'ccalzhenglinzhengjiadingzhi01',
  'whaljumeijiajiaju',
  'sbaljumeijiaju',
  'njaljumeijiajiaju',
  'syaljumeijiajiaju',
  'xaaljumeijiajiaju',
  'asaljumeijiajiaju',
  'syflzzjumeijiajiaju',
  'hfaljumeijiajiaju',
  'hebaljumeijiajiaju',
  'dlfljumeijiajiaju',
  'ccaljumeijiajiaju',
  'elweimeijiajiaju',
  'ccflweimeijiajiaju',
  'cqflweimeijiajiaju',
  'xaflweimeijiajiaju',
  'hebflweimeijiajiaju',
  'whflweimeijiajiaju',
  'hkflweimeijiajiaju',
  'njflweimeijiajiaju',
  'ycaljumeijiajiaju',
  'flziysonxiazonhedianqi',
  'syflweimeijiajiaju',
  'qdaljumeijiajiaju',
  'ycalzhenglinmumengziying',
  'hebfld',
  'cdaljumeijiajiaju',
  'cdflweimeijiajiaju',
  'pjflweimeijiajiaju',
  'bjflzzjumeijiajiaju'
);

SELECT COUNT(*) AS bak_rows FROM communion.bak_user_pwd_batch3_20261206_82;  -- 应=31

-- ---------- 段2: 一号一密(31条独立UPDATE, 每号独立密码+独立盐+isLogin授权) ----------

UPDATE communion.user
SET password = '1277C179BA3E7BFDBBAFB6863BB100E311825AFFCAD9F090E25C8AB255B582F0',
    pwdsalt  = 'FC4B0F49D6F7AFA625BA26628F3E380A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whalzhenglinmumen';

UPDATE communion.user
SET password = 'FA2881702FFE593182541A069EA2324132F38746B5DB0771C9F23D3EFC113D89',
    pwdsalt  = 'C20AD2B7A6D5E3C45D0A8EEA1A189F7B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ccalzhenglinzhengjiadingzhi01';

UPDATE communion.user
SET password = '96EA8E13AD7F583A9EC1BD127040CF624F9871E3E0DBC361A69A1F0EA1A46C81',
    pwdsalt  = 'CD445A2E359916F94F537B5107636E02',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whaljumeijiajiaju';

UPDATE communion.user
SET password = 'B713A05E81DC6F97DC8A38F4DDE3AD1EEB5188C271320051930AB6499EF56CDE',
    pwdsalt  = 'F851BCDD70942B580409AC2D53CBBCB9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'sbaljumeijiaju';

UPDATE communion.user
SET password = '06A105F7225316F683BFCDD7E0D693F59328B1A01D2E64050BA638194AFD62AE',
    pwdsalt  = '4BAB6A9EE14164D577C094B76AA66C46',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njaljumeijiajiaju';

UPDATE communion.user
SET password = '71589BB4897551762FA7575689D77EECE8D338F888EF2B72FA0F2A1AFEBE1C30',
    pwdsalt  = '86B0F054C63BC3368DF150F65AF50A88',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syaljumeijiajiaju';

UPDATE communion.user
SET password = 'C1F96CB5B969AD3463DF913431C2B96D2FEE9BE831945AF739B8A72FB9FDEA63',
    pwdsalt  = '7154FCA77C02CD05B6C041D9C57EBE41',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaaljumeijiajiaju';

UPDATE communion.user
SET password = '082C781EE7489CAFA448427DB6799B69663708CB53225B3446CF9FDD0CC0749F',
    pwdsalt  = '090D1599517CEF1F03C654564BF96DE6',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asaljumeijiajiaju';

UPDATE communion.user
SET password = '080B747AB62E1DEC44E780F3F746D771F64B115CB29D2DB8502A4C6ED9697F4B',
    pwdsalt  = '34D6A2F5DB7247B3BB9C1C081FE283EE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflzzjumeijiajiaju';

UPDATE communion.user
SET password = '0EC8024203968D556F47A55F35D180E8550C0AD0FDEFCA086A319AACBF0D69B1',
    pwdsalt  = '46AFA015F1FE59737A23AB2A0D7B0CCB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfaljumeijiajiaju';

UPDATE communion.user
SET password = '733D2CB138B82F43A27B27D1B5157D48EC3C23455DC70631C02ED166CDB33104',
    pwdsalt  = 'D9BF223C38156C852E9BE0E39E3086B4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebaljumeijiajiaju';

UPDATE communion.user
SET password = 'FD25195A4D11ED6A311FF5AD4688F51B8093168D94F6545E6D472EFC8F97B4A3',
    pwdsalt  = '2FD0C76FA27D0518AB52AF3D0485F34C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'dlfljumeijiajiaju';

UPDATE communion.user
SET password = '3FDEBA52911D3925BAEFB5BDD9EDF58BA9C03AA10D3711138BBBA6A31DAD2806',
    pwdsalt  = '64C812CC7DEDCD23BB74E1FE32241F91',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ccaljumeijiajiaju';

UPDATE communion.user
SET password = 'DB95465C1FAEB6277E01E64F1B0C0F029B656F92B2D8BD4AA1EE6514EC46E4BF',
    pwdsalt  = 'D7278EDDAF400746DA738A80B79F0370',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elweimeijiajiaju';

UPDATE communion.user
SET password = '53DFD172E9829EE4A5136AE8FA175D164D0522BC7E1FAF19E1E4F559A26351CF',
    pwdsalt  = 'A490F33DB26B0965831CAF2526DF5A0D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ccflweimeijiajiaju';

UPDATE communion.user
SET password = '6F590F9FF52B1C9A331A61D581A680CD274CDAFA2546F88668688464049EB394',
    pwdsalt  = 'D8CA2B1C9F72C6A40AE03840B887BD17',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cqflweimeijiajiaju';

UPDATE communion.user
SET password = '6338FB7AD1A122D4598B9B3B0DBAEECEFA114AFAE4084986BCC736D3EF1267E2',
    pwdsalt  = '13FB3E9CDCC17126DF67396F5C95BE46',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflweimeijiajiaju';

UPDATE communion.user
SET password = '333BD8E5D9528F6437DB98FD3D85FA3A271BF53613992A4E3F916AB044DD8A4C',
    pwdsalt  = '3942B379E7DD91BA838B0CBB2651F78A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflweimeijiajiaju';

UPDATE communion.user
SET password = '66EDD7404BE433F4AC934F17EAC6B9114E5DEB0F762B7AF2C3EBEA2BACB32E15',
    pwdsalt  = 'F349137121379205BABF52A5177BBE2E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whflweimeijiajiaju';

UPDATE communion.user
SET password = 'B313D1B002F99FA99BDC7162F9CF639AAF9BF1F360DBA56E0859C29E234FEC55',
    pwdsalt  = '0B416EBAD7DFEC2E6232F3E3105C324E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hkflweimeijiajiaju';

UPDATE communion.user
SET password = 'B05D40E0F62D318AF7AD0A6AB6590EA3403079D0050CD16C6DE37620B69B894A',
    pwdsalt  = '40D9A554D62C716238297F7EFC056744',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflweimeijiajiaju';

UPDATE communion.user
SET password = 'A64833FF063B3B0A0AD881D98DE0A40666FA1A1657FAB5E5789CC4D9F505C317',
    pwdsalt  = 'D08C4D0183DBC8D45F250F94E3EC815B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ycaljumeijiajiaju';

UPDATE communion.user
SET password = '71FAF6F0E2F1E7C856516ACEA0AC10566CF7FE433C6ACF993D48355AC3CD44BC',
    pwdsalt  = 'D23F5F0DDE9F552803C7FFC353304735',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flziysonxiazonhedianqi';

UPDATE communion.user
SET password = '3A8D3FC5A6E1167C7C0EA4C8D2AC973404C91B7659CD805D21FB2AFCB3F693E7',
    pwdsalt  = '6A154B459D4CC75C4D2F2685097920D9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflweimeijiajiaju';

UPDATE communion.user
SET password = 'AB909A791C8CAC140A8D72FC1252127B9283D43C2BF708F09CC9DFBDEE509537',
    pwdsalt  = 'B05EFE2FAAE903161A9EDBDCAACAFBD9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qdaljumeijiajiaju';

UPDATE communion.user
SET password = 'B63F17CE9A7E5CF27DF4CC8EF5C4E4C98BE61AF6A0AC6BD06AF3F0C934240D84',
    pwdsalt  = '13A3C4DE1DAC281D7DC067EE7A04CFA4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ycalzhenglinmumengziying';

UPDATE communion.user
SET password = 'C37D7E84689615626AF09B9C1C5745B7EE3F6A6C129208FC6EACABEEB1DC159B',
    pwdsalt  = '945C79C6E09986589C9758CEF2B2A3E0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfld';

UPDATE communion.user
SET password = '7F26584753BD586575135B58541C9CC2F5A33741501F8E55AE54C35A610EA81B',
    pwdsalt  = '0CEF8359986A167EE850C371FBF79A2F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cdaljumeijiajiaju';

UPDATE communion.user
SET password = '501CEBF6F021F67A8F0D115BA03C527665290E6B81D0BCE37751BE6619C4011B',
    pwdsalt  = '1E337542C4A17EB9CDFBE3764F62B2B5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cdflweimeijiajiaju';

UPDATE communion.user
SET password = '7080F3FA114B35B3AAB261AA0EC32B460594765D510E765F9CE0ABBC5EBDC8DD',
    pwdsalt  = 'FBA0970E259028CEFA2CF7434E742844',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'pjflweimeijiajiaju';

UPDATE communion.user
SET password = '3D8FD2C3C3ED29D02BC926D01E2FB4FBEEF7B53F6DF707D21EC49634E759167D',
    pwdsalt  = 'F78A7EA150D07EDCB4620C772E86826B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'bjflzzjumeijiajiaju';

-- ---------- 验证 ----------
SELECT COUNT(*) AS verified FROM communion.user
WHERE pwdalgo = 1 AND pwdsalt IS NOT NULL AND isLogin = 1
  AND loginId IN (
'whalzhenglinmumen',
  'ccalzhenglinzhengjiadingzhi01',
  'whaljumeijiajiaju',
  'sbaljumeijiaju',
  'njaljumeijiajiaju',
  'syaljumeijiajiaju',
  'xaaljumeijiajiaju',
  'asaljumeijiajiaju',
  'syflzzjumeijiajiaju',
  'hfaljumeijiajiaju',
  'hebaljumeijiajiaju',
  'dlfljumeijiajiaju',
  'ccaljumeijiajiaju',
  'elweimeijiajiaju',
  'ccflweimeijiajiaju',
  'cqflweimeijiajiaju',
  'xaflweimeijiajiaju',
  'hebflweimeijiajiaju',
  'whflweimeijiajiaju',
  'hkflweimeijiajiaju',
  'njflweimeijiajiaju',
  'ycaljumeijiajiaju',
  'flziysonxiazonhedianqi',
  'syflweimeijiajiaju',
  'qdaljumeijiajiaju',
  'ycalzhenglinmumengziying',
  'hebfld',
  'cdaljumeijiajiaju',
  'cdflweimeijiajiaju',
  'pjflweimeijiajiaju',
  'bjflzzjumeijiajiaju'
);  -- 应=31
