-- =====================================================================
-- 95号: 供应商类账号一号一密第五批(128清单→24账号重置)——照77/80/82/83/94号家法
-- =====================================================================
-- 用途:
--   用户给定 128 个供应商类 loginId 清单, 生产实测(2026-12-08)核验分档:
--   - 24 个 pwdalgo=0 未重置 → 本批一号一密重置 + isLogin 0→1;
--   - 100 个已 pwdalgo=1 → 不重新生成(避免在用密码失效), 跳过;
--     (含大小写变体命中: 清单ELyundingmenchuang→库elyundingmenchuang / eltatamumen→elTATAmumen /
--      LNFLmusichuangdian→lnflmusichuangdian, MySQL ci排序规则自动匹配)
--   - 4 个库中确实不存在 → 未包含, 与83号记录一致:
--     syyjzhibangchugu / enlindongnuandiren / hfllaoban(库中为hffllaobandianqi) / wfylhuangshigonjiangmeifeng
--   - 另: linyuqi(FL-49643, roleId=250非主材厂商)已pwdalgo=1跳过, 非本批口径。
--
-- 24 账号明细(uid/userId见明文清单):
--   dlfltusilamen elbainiaoshuicao eldifanniyimen elmakeboluocizhuan elnuobeiercizhuan
--   eloupudiaoding elyundingmenchuang enlinhanshabeieryuping enlinmengnalishacizhuang
--   hfflweimeijiajiaju hkflxinhaoxuanmenchuang hkflzhaoxiaomei lnfljushan lnfloupaichugui
--   njfldaziranjiajudezhijia njflkabailiyishuqi njflsamitecizhuan syfljinsiyumacizhuan
--   syflrilizhonyangkontiao wh1918zhaoxiaomei whflzhaoxiaomei wyfloupaichugui xafloupaichugui yjoupaichugui
--   (全部 roleId=16 主材厂商, status=0, isLogin=0)
--
-- 存储: pwdalgo=1 PBKDF2WithHmacSHA1(MD5(密码)大写hex, 16字节盐, 100000轮, 32字节) hex大写64;
--   24 组哈希经线上同款 PasswordHasher(Java) 交叉验证 24/24 ALL PASS;
-- 明文清单: exports/batch5_95/batch5_password_20261208.txt(线下交付勿入git)。
--
-- 前置条件: 73号DDL + 密码加固 jar(common/personel)已部署。
-- 幂等性: bak 表 IF NOT EXISTS 守卫; 各 UPDATE 按值幂等可重跑。
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_pwd_batch5_20261208_95 b
--   SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
--   WHERE u.uid=b.uid;
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (/*24账号*/);  -- 应=24
-- =====================================================================

-- ---------- 段1: 原值备份 ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_batch5_20261208_95 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId IN (
'dlfltusilamen','elbainiaoshuicao','eldifanniyimen','elmakeboluocizhuan','elnuobeiercizhuan',
'eloupudiaoding','elyundingmenchuang','enlinhanshabeieryuping','enlinmengnalishacizhuang',
'hfflweimeijiajiaju','hkflxinhaoxuanmenchuang','hkflzhaoxiaomei','lnfljushan','lnfloupaichugui',
'njfldaziranjiajudezhijia','njflkabailiyishuqi','njflsamitecizhuan','syfljinsiyumacizhuan',
'syflrilizhonyangkontiao','wh1918zhaoxiaomei','whflzhaoxiaomei','wyfloupaichugui','xafloupaichugui','yjoupaichugui'
);

-- ---------- 段2: 一号一密重置 + isLogin 授权(24账号) ----------

UPDATE communion.user
SET password = '9B88F873B4D79AC002120006AA568FEE7BF21A6D8003045C200335D268DC24F4',
    pwdsalt  = '15177294F63AB2C6C970162CE27BF42C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'dlfltusilamen';

UPDATE communion.user
SET password = '485B5FC379A1CBBD559055175C0F90A3F39A1C13022160AEA4E9483474BC25DF',
    pwdsalt  = '938E758C699B7F2D0DE765FD0B1C77D4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elbainiaoshuicao';

UPDATE communion.user
SET password = 'E03D80CAC6AA815E5830E536B840F52399DDA3125EBF479C02F4697E06265B27',
    pwdsalt  = 'DD703FA064FFE52CB62D0CF8E9970A8E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'eldifanniyimen';

UPDATE communion.user
SET password = 'F20705C4C2753A32E188EFF033409A6588A55AD4EAC5AE84571816D66247E65A',
    pwdsalt  = 'A268E290B29813E95279DBA2A5E5B61F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elmakeboluocizhuan';

UPDATE communion.user
SET password = '84569768CB6D5F029C67FC19BC54FAB42E8E6164AA3841AC6C7FFE961927285D',
    pwdsalt  = 'EAC08907095D9F5A777B96F035F16929',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elnuobeiercizhuan';

UPDATE communion.user
SET password = '1995A12D83264E90E0C8655378740D1E3F90364B88E354D389B2506DAF4A50BD',
    pwdsalt  = '68F9E89ACF4AA4A37664F697439E36B8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'eloupudiaoding';

UPDATE communion.user
SET password = 'F34B1AF9D32C55C96F280F5AED24557F05689AC5B0192910FEE0C2454B80A976',
    pwdsalt  = '6249A55B673BAC36CBDBB5C06516A4A5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elyundingmenchuang';

UPDATE communion.user
SET password = '6101CE4ECF9B8B696813D58E37CCACBB2B0AB667F8DB6A88400ACBFB305E0870',
    pwdsalt  = '391581BFC8A0F13E3297DAF4E7CD78B4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'enlinhanshabeieryuping';

UPDATE communion.user
SET password = '179C65E79682D8AD3A88859C372C8787C6FE8908609AE781101C534D8863B605',
    pwdsalt  = 'A3053325DFFD41BB7E13B5908CFC531F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'enlinmengnalishacizhuang';

UPDATE communion.user
SET password = '5A49FFF80B9CDC44ABA4B3A43D99C92B9A0A2C6BD1BD051F5365632AB7871D9D',
    pwdsalt  = '17EFF8AA6AC5A5066DD03C778283304E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflweimeijiajiaju';

UPDATE communion.user
SET password = 'F31D94AD971CF61F7EB67D870BA65A92A4F9D49D53467859BBC155D5F1937223',
    pwdsalt  = '72ED59B2917DFD412256379234198365',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hkflxinhaoxuanmenchuang';

UPDATE communion.user
SET password = '2F767DCAC0F3487B57F2A4BE76F9279C546B739C6B0805B70E4A2E94F527730A',
    pwdsalt  = '849D8680F707DB18FBEA8ABD332918D8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hkflzhaoxiaomei';

UPDATE communion.user
SET password = '95A5DB02334FCC0191014EBFA8378163BF7D967F279EB29DD6A2CEAADED925DC',
    pwdsalt  = 'D7FCA575632E9495AC1A49D5B93FE824',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnfljushan';

UPDATE communion.user
SET password = 'D83EE908E508BFEF59EE460885E4B3D075B0A182F97083B6D2E2F610EDCC69FF',
    pwdsalt  = 'FB9180ED5C5F7BAF0D9F5D5829E58FAD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnfloupaichugui';

UPDATE communion.user
SET password = 'A84E88718F44626AE96EEBCB9539A286E9D00230BBF8415EF9DEEDE94CAEE224',
    pwdsalt  = '985A27B295FB4D926E1E126246A3B96E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfldaziranjiajudezhijia';

UPDATE communion.user
SET password = '632B0BFDC0E7771B18C8A897D511287528A2C263691888692A4AB4215B6F44A7',
    pwdsalt  = '1848F9EBAF8D40EE672147398DAAC910',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflkabailiyishuqi';

UPDATE communion.user
SET password = '767C23AAEAFBE6B901872332F529F582A5333BCEFE6C1188ED6BFF36B3C070DE',
    pwdsalt  = 'AB5CBF2C2D4F5A5F6E9672C21C6EF475',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflsamitecizhuan';

UPDATE communion.user
SET password = 'A4CFB416881B7E32FAB5A6FAFE45EBE3A8CBBD8A99BDFE95D345F23712441ACB',
    pwdsalt  = '5117645D0540C19DD41C78F271AAA75B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syfljinsiyumacizhuan';

UPDATE communion.user
SET password = 'DF735FD54042D3650FF4DCFA8834F8C0121AF2107EF30E4AD2CBB2AED840A29E',
    pwdsalt  = '3435729F5A28F02193CCCA18E33F1E3A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflrilizhonyangkontiao';

UPDATE communion.user
SET password = '225E6A6849A4D561C23E792A5D501A4B9595D5D59184CEBA3892A02B5F65C72D',
    pwdsalt  = '244E98F83E61C9F35D94DF7B00C7C9ED',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wh1918zhaoxiaomei';

UPDATE communion.user
SET password = 'C683FAA48E17364C37456274DCBE2277CF8A963EAD6C1C56C8D0BD1F79C0D4DC',
    pwdsalt  = 'FE323B3A04A0945DCA5A7DEF0A8C0258',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whflzhaoxiaomei';

UPDATE communion.user
SET password = '84AE264B385F68A6A242B50C482EDF4BEC0E3CC1D538AED24BEF95872EDFBF67',
    pwdsalt  = '1C98E2A8C91D2645B56C421F3B83CFD9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyfloupaichugui';

UPDATE communion.user
SET password = '08D072F9EC0F7214360B0169CF201F54EF59F162C41826ADF14DCBFAE315E3C6',
    pwdsalt  = '6571E7820F3126E00E72DCC3A77A3218',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafloupaichugui';

UPDATE communion.user
SET password = '2F45FA8B28F535B9882BF34E6698C56258AA3E0F395F0CC1F10D480B701FB1BE',
    pwdsalt  = 'AF2A2D3F8D54A41E189C670B356F9217',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjoupaichugui';


-- ---------- 段3: isLogin 补授权守卫复核 ----------
UPDATE communion.user
SET isLogin = 1
WHERE loginId IN (
'dlfltusilamen','elbainiaoshuicao','eldifanniyimen','elmakeboluocizhuan','elnuobeiercizhuan',
'eloupudiaoding','elyundingmenchuang','enlinhanshabeieryuping','enlinmengnalishacizhuang',
'hfflweimeijiajiaju','hkflxinhaoxuanmenchuang','hkflzhaoxiaomei','lnfljushan','lnfloupaichugui',
'njfldaziranjiajudezhijia','njflkabailiyishuqi','njflsamitecizhuan','syfljinsiyumacizhuan',
'syflrilizhonyangkontiao','wh1918zhaoxiaomei','whflzhaoxiaomei','wyfloupaichugui','xafloupaichugui','yjoupaichugui'
) AND pwdalgo = 1 AND isLogin = 0;

-- ---------- 段4: 验证 ----------
-- SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (/*24*/);  -- 应=24
-- SELECT COUNT(*) FROM communion.bak_user_pwd_batch5_20261208_95;                             -- 应=24
