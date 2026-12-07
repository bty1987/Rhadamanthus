-- =====================================================================
-- 94号: OC主材厂商账号一号一密(81账号)——照77/80/82/83号家法
-- =====================================================================
-- 用途:
--   81 个 OC* 主材厂商登录账号(roleId=16 主材厂商, 生产实测 2026-12-08)一号一密:
--   - 全部 81 账号 pwdalgo=0(未完成密码重置), 本批全量重置;
--   - 每账号独立 14 位密码(大小写+数字+@#*符号, 排除易混字符0O1lI)与独立 16 字节盐;
--   - 存储 pwdalgo=1: PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex大写64;
--   - 81 组哈希已全量过 PasswordHasher(Java, 线上同款) 交叉验证: 81/81 ALL PASS;
--   - isLogin 同步授权: 78 账号 0→1; OC-04566/04567/04568 三账号已 isLogin=1(SET 同值无变化);
--   - 明文密码清单仅线下交付, exports/oc_maincai_94/oc_maincai_password_20261208.txt(勿入git)。
--
-- 清单核对(生产实测 2026-12-08):
--   - loginId LIKE 'OC%' AND roleId=16 共 81 账号, 全部 pwdalgo=0 命中, 无遗漏;
--   - ⚠️ 含 3 个疑测试账号(OC-04463 测试123供应商 / OC-04503 异常供应商测试 / OC-04531 esigntest...PAAY),
--     已随批生成, 是否启用由管理员甄别(不启用则不下发明文即可);
--   - 全部 status=0(与83号批同口径, 不在本批处理范围)。
--
-- 前置条件:
--   - 73号DDL + 密码加固 jar(common/personel)已部署(旧jar不识别 algo=1 行——先发版后改密)。
--
-- 幂等性: bak 表 IF NOT EXISTS 守卫; 各 UPDATE 按值幂等, 可重跑。
--
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_pwd_oc_maincai_20261208_94 b
--   SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
--   WHERE u.uid=b.uid;
--
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId LIKE 'OC%' AND roleId=16;  -- 应=81
--   SELECT COUNT(*) FROM communion.user WHERE loginId LIKE 'OC%' AND roleId=16 AND pwdalgo=0;               -- 应=0
-- =====================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_oc_maincai_20261208_94 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId LIKE 'OC%' AND roleId = 16;

-- ---------- 段2: 一号一密重置 + isLogin 授权(81账号) ----------

UPDATE communion.user
SET password = '7E7A7803E554A3D4E00B6740A571DA543495DB91C7ECCE4850B02553F8FD2ADD',
    pwdsalt  = '52BE102AC04103D9FA7FC0E6BBAD70CD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04420';

UPDATE communion.user
SET password = 'BF26620952429A54B2CE36C7A018DCEBD0D64B2C064CE450E7ABA59488F1EE03',
    pwdsalt  = '9345F3C60D26E1B42AD9409D435084AB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04446';

UPDATE communion.user
SET password = 'B40C672EB8468971E03B414E8C03B7D16A99BE22251F76B6BFBD7B5E1E327D69',
    pwdsalt  = '1C8DD3E323AD756532B5AE44B7CC7D7F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04450';

UPDATE communion.user
SET password = 'A062D7B4235CD82C041E5AF7053488106CA14C4AF52682A9E48C3625278B3C77',
    pwdsalt  = '22DE8DD05915D0854338B955C24E778E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04451';

UPDATE communion.user
SET password = '7157896CC5E30076BD5C624888E6A0C1570640CD815A86FE2D0DDC0FE2311EC0',
    pwdsalt  = '0335967543960A547B5F8EA367DAE55F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04452';

UPDATE communion.user
SET password = 'AE54A705ECA3FB59A59BAD4D64B9C0BD6DD0B4FC641CEAE4001855D6B18ACFC5',
    pwdsalt  = '3BE025ECD5CF66EB3D4DE92BDE36BAB7',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04453';

UPDATE communion.user
SET password = '639F011EB0E952DD71AC0ABD0D9B5337010245E28DFDFBEC644768D4611AB8A7',
    pwdsalt  = '2B5FB79B5AB9886FF282BD9746DD5856',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04454';

UPDATE communion.user
SET password = '65955F5D8163CB912F06C7EE51481C5CAB8FB9BA97DCC9CEA5E667352EDE9D9A',
    pwdsalt  = '7BBB61F7E9F5E385F3D7BE8962A7CA42',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04456';

UPDATE communion.user
SET password = 'DE1283BC9317FC530C0BDB18B9D1F40FE54F51FC95C71A012123576BE6E63CDE',
    pwdsalt  = '136869ADAC6032A8AB3EA74BFAC57B6B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04457';

UPDATE communion.user
SET password = '6E4D74847CE0ABA8FD74FEFB7F171710EC46FED1FB5DD1A0F9BBC26A5EF9927A',
    pwdsalt  = 'D8E1B9D97135DBA1D5A2C50809F52ACC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04458';

UPDATE communion.user
SET password = '95C721985AF82C8203709ED7A4B713E4A2DD03D8D21D2938E622221007CE85D4',
    pwdsalt  = 'ACB1A31461B29022AFBA991BA41037A6',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04461';

UPDATE communion.user
SET password = '9867F69B34470F655D7D9089000DF6656FE01964798E69E2C225F1CFD7D0EFD6',
    pwdsalt  = 'A2EE3DE03C8667458EE835B195A115D4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04462';

UPDATE communion.user
SET password = '21F436C8E72493CF6BAC94EADA6033443E7591FC9D7F6C5B53506E765510D4C8',
    pwdsalt  = 'C6DE2C769FC426ED7DD45B4F0FDD843E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04463';

UPDATE communion.user
SET password = '949F60E9A05B91B88E6A97057F67CF37AF6972C023E612145FE9D71EC716B7C3',
    pwdsalt  = 'D76939CF379A59692B9D73F95F8CE104',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04464';

UPDATE communion.user
SET password = '0AB66ABA7EF611CEDB15B85094A4D3988F448549FF360608F18D48124FC70249',
    pwdsalt  = 'B54D5E0FCB095EC42C34205C8A963D9E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04465';

UPDATE communion.user
SET password = '291574792E725350FF73834E3B903D21B5F928AB71A4F9A654EDAF2D9A6FE852',
    pwdsalt  = 'CFD2887F416BC799559078238375A97E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04466';

UPDATE communion.user
SET password = '337F18EC720DE2E5FC48EFDFD4EC8F1D55EEE73063613213C5B376289E8DA2C3',
    pwdsalt  = '8F43B1DA5016A8A3B05B6A4AA5662E8E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04468';

UPDATE communion.user
SET password = 'F41FB020894C4D3D447CC210B49ED235ABF26DA73E707B02EE7F8D5EB877217F',
    pwdsalt  = '2C80913A1DD4915FEC7A518B8BB79139',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04469';

UPDATE communion.user
SET password = 'D1C23D8BC5719608725BFC7FFA3B2FB49277905EC99F845D70EC622CBFE5C4B7',
    pwdsalt  = 'DD0096C9CF3A0B44EDB473DC3A6ED377',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04485';

UPDATE communion.user
SET password = 'D4365375CAC90055CDEE813C34882145614DBED98EE095574602E992E5DD7FAC',
    pwdsalt  = '44AAA7050250F7C53CAAF21F71747DAC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04486';

UPDATE communion.user
SET password = '6E1679225DD418550E079A06823DFBEA7B172060CCD13C35ED18C4038DC04628',
    pwdsalt  = '515000E621A0D370104E463208BF576D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04487';

UPDATE communion.user
SET password = '6106F9D030F33CB8F4D10B4B46B83CD5DC61563F628233F2576E3381F03822B9',
    pwdsalt  = '3EF7E5FC3A2E207DEBB1CD3E31EE5A25',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04490';

UPDATE communion.user
SET password = '6D15476CE5EBE2178165C5346BBBCB81E817924F59FA35FD9F33481124B86E21',
    pwdsalt  = '4EB15B94E56C0F475699A7CAEBF2F7AB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04491';

UPDATE communion.user
SET password = 'C061449E3CA792820FC65E8EC9C0CF1E15756DC887043A17F17D63CD2349209B',
    pwdsalt  = 'F9085C26A927FA51E29DAEA182C7328B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04492';

UPDATE communion.user
SET password = '1B517BE20472722862F2103EB97304C0BAE8375A1F5CF157A60D3391770A68A3',
    pwdsalt  = '2F4235E91555BA65576C209A2F2EE09A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04493';

UPDATE communion.user
SET password = 'D283ABFB70F0C1A151B81A21EF0EDD5024DF1E8748F13FBF293EB3804E6E7631',
    pwdsalt  = '3A6F160FEF1979AB56F713023B32710F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04494';

UPDATE communion.user
SET password = 'F715A33AF6476778BBA4D0E1C7A8E5BD0B691210C8E5E3271BB589C6BFF4AA23',
    pwdsalt  = '1AEF2962CD3C58BB86967A736C4ED6CD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04495';

UPDATE communion.user
SET password = '1334F812A4E21A602D075168DAD372FB66EDC80D0623658D0801C98C204732F0',
    pwdsalt  = '2EBFACE8AEC2B16F5212C173B8839455',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04496';

UPDATE communion.user
SET password = 'F5F81F3389AAA1958157E3B39C3DB5B64C1E16C221C0DE1834DAAEB8A03C158D',
    pwdsalt  = 'EE45214180DA83492D8D15CC8EA80FD1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04497';

UPDATE communion.user
SET password = 'A6F1D4F67A81E0D3B909422210690EB264750AADBE8693862D4825BB48D9F9EB',
    pwdsalt  = '82713E107CEAFD41F03A124545A68373',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04498';

UPDATE communion.user
SET password = '979EACFB26A199140EDB82FBA566224697F5CD3E87439458E5F102DC1DF851E1',
    pwdsalt  = '7E25F8EC5AD4223EA76C66F396CFAD56',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04499';

UPDATE communion.user
SET password = 'D6E255166EEC0C575F74D9673E04E26584497F7A4F84B4217D0AB6BEE19ACE63',
    pwdsalt  = '96E7C3F7782151A46534D6B159A315BE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04500';

UPDATE communion.user
SET password = '2CB3D076BD35397D0692093E8E06473637E632D620D00E3ECC9A8B0AA8F5AA43',
    pwdsalt  = '279909ED334E88A83B8C196696E3DD01',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04501';

UPDATE communion.user
SET password = 'C3B92D74AB5E540E6ED5B88AE8229B27A0C80B336B71BF7D854E47EEFA44FDE7',
    pwdsalt  = '4694F754435D975D7F817D05C5C7A926',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04502';

UPDATE communion.user
SET password = 'A33376B01DBF7A11C9F57F29082357A793F546FD6E4F4FD32F108D80FDA96567',
    pwdsalt  = '3FDC60AB0B604664454702C56004BE51',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04503';

UPDATE communion.user
SET password = '0DBBA5C95E97C6872F4E8BF7AD1EA94B12B6511CCF877C432627B8E94777DF77',
    pwdsalt  = '17C233112893478BEB40B70BAC659730',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04504';

UPDATE communion.user
SET password = 'C7EDBD9433C476D1DABA609B9241B529A9D7B19E0E3E1B6B0634872ECC3B80F6',
    pwdsalt  = '6813EBAC3B46AD81A8E08BFB17C1A00A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04505';

UPDATE communion.user
SET password = 'A563501CA67F0D473619301E9AE0F843293CB1FE5BC9710500F194E92BAF40B2',
    pwdsalt  = 'AC3853863FFFDD22D8F803495ABAE5DB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04506';

UPDATE communion.user
SET password = 'DA6EA1B8D04DCCDA361732A2ED4B52637FEABDFF85CEE86BF7EF26888069A464',
    pwdsalt  = '5A009135EE75C0580AEE9F68A07F0399',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04507';

UPDATE communion.user
SET password = '97C893B03AC0431F0949AE41A61E91BF4610705D397AAB7D7045CFDCF8312410',
    pwdsalt  = '3A65DBACB16CB139AAAF1DE7924EB0DB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04508';

UPDATE communion.user
SET password = '4AEAB10DBA57D07CDCCF9B5889CC113802838A4C59A5EC23C2B9F783B9229839',
    pwdsalt  = '9587B0D64386D29012CE178431BB3504',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04509';

UPDATE communion.user
SET password = 'A33F6B4A8EE714DF15E21CEEB2070154D7A2CFA487F4D552CD4DB4411F3728AA',
    pwdsalt  = '3DD83DA7FF5BB29F80661AF790F8C313',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04510';

UPDATE communion.user
SET password = 'C5E443DDA8006AA4121287D148176645A5781EC5A55AD384BA42C681BD01ABFD',
    pwdsalt  = '207413357C7F63F6B41205528EF68F27',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04511';

UPDATE communion.user
SET password = '390C59DB0CA93ECE9BAB08699F57089BA4AADF5920E98F899110B82D01E681A2',
    pwdsalt  = 'FEB7C173797A5346D9977760A2D4898E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04512';

UPDATE communion.user
SET password = 'B363FBF3CA6DC6C391A8AA311ABAFE5159701A59E1EB59148DC5D96AED3500C4',
    pwdsalt  = 'DDCD3745D2A2CFF27F8BF9758C2414EF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04513';

UPDATE communion.user
SET password = '93DA081A42ADD1BC915126823EB91097CC35D96307BFE829A42C1CADF63FCD00',
    pwdsalt  = 'F666F42EC6E762DE67896EBED75B8E3E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04514';

UPDATE communion.user
SET password = 'BB576E8A64D2905344C9594E14B0E316D54F1E3F56E460FB37D159989CB559A4',
    pwdsalt  = '77F5BA9181AA768A6EB772F644815EFB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04515';

UPDATE communion.user
SET password = '5EA8DA7AA528DE7107C7EB1653E00486749C1508C751890AECA5500288ACF795',
    pwdsalt  = 'DFC94D9DC0AB14000AF7AA7453378C72',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04516';

UPDATE communion.user
SET password = 'B80F16FB1C1F95370064F453723BD0222F974BA55DE7B4013EE1F8243F8395FA',
    pwdsalt  = 'E662B2A2C941C3950492C762C3AE2D35',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04517';

UPDATE communion.user
SET password = 'AC59A954AFDA152AE42D27CB8A91AB6E96E34CACD45E88D8B4FB4685763EA246',
    pwdsalt  = 'B3BF9D4A87F4BA6A168D25C5F70983D9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04518';

UPDATE communion.user
SET password = '699E83AD846EADFAB536D6E666084F1334698C15698FA79F1982DE54CDE626A8',
    pwdsalt  = 'FA11125BD927FFF8BDF16CDD1926E6A3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04519';

UPDATE communion.user
SET password = 'D14536B6E5B67B1226B4ACD657290733E8BE3337EC52296ECF9BAB0A7AE3817D',
    pwdsalt  = 'F4662D39C9E48E7F7A6350F7FDCADD61',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04520';

UPDATE communion.user
SET password = 'A2B141153C6A797C4E62CC9AD35D7B115375CF63A259E8AF9AC4EEF7A0B7BACD',
    pwdsalt  = '9C1C5184D90FE795086CE19FEFE29AEC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04521';

UPDATE communion.user
SET password = '0A288176DA9EEB77E47E6ABB0B3D358E4E3C354C536C0ABED97AB7559C376263',
    pwdsalt  = 'C4BCDA06999E2A157162D42DB3C99C05',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04522';

UPDATE communion.user
SET password = '5E9B607CA3E49941CE7F429DBB7F812BF2E519E72A63DBCE244A5036819D5DB1',
    pwdsalt  = 'E3D1F33C1031303B40718AE7CFE6C1E1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04523';

UPDATE communion.user
SET password = 'F74DF1ECA107DD54AA4C410E030EAA29A0A47C6B511FFA38460B0214BBF022BE',
    pwdsalt  = '87D612BDA51798A87C08F43A0BEC0ADC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04524';

UPDATE communion.user
SET password = '2E39FA6ECB94C3D92BC8AED98D3FBCCD7B54DAADD099B2EE837D3FDEE76183D2',
    pwdsalt  = 'C897987FA6618868447E96D87C462FFA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04525';

UPDATE communion.user
SET password = 'F8158CA76665948162D4249FC2987224EB3DDA98E8643C7F6D282E257F7FAEB6',
    pwdsalt  = '60D93DF8FDD568B9DBE121BB656AF4C5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04526';

UPDATE communion.user
SET password = 'A48B835BF99461095867837A3A75ED5AF145FAAD8AB6867FD66F7AF9EDE09FAE',
    pwdsalt  = '20B22BFD6775D0BDCA5431624605D314',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04527';

UPDATE communion.user
SET password = 'C23DAE8981C22654BAB23827BADCEE98F32DFB93C3824FCF3B7E5264DB03B37C',
    pwdsalt  = '1A97FCC160A8D3A64FDCECA7BC28CB08',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04528';

UPDATE communion.user
SET password = '40E49E81B9A58FFF5AF64C10F016F25C0A7419BA68BD5A354EEE394560F4EDF4',
    pwdsalt  = 'C75AC11C4E6320E21187D3D272591B18',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04529';

UPDATE communion.user
SET password = '73907F3C4F9B602FE25C8D6F09CF0C7604BD924880E098A76FD5D9460FC0F131',
    pwdsalt  = '3FF58C87C5EBBA67FE51AE3BAF07B60C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04530';

UPDATE communion.user
SET password = 'CD7DBE83EE9A29382301F3A565A04EE1EC8B6B87D4D47DF0260EB9696F99F52D',
    pwdsalt  = '85A7C952ADBD7588098972332DDEFF83',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04531';

UPDATE communion.user
SET password = '9E8D696792F971942FB395EA2793D8D0F0B2C72DD7AD50FE5A0D06FE0F16A681',
    pwdsalt  = '27FA4AB6780B2710A4B2B38379F19BE4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04532';

UPDATE communion.user
SET password = '8E472E0AAAEC4DF3017C9CC4D85EDF7C38A9DE96E5F0F3C6094E0726921FE39A',
    pwdsalt  = '584064EF7BC8786B399D56D7A7689141',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04533';

UPDATE communion.user
SET password = 'C2D7C8E765538C3A7BC6BF2161068879EBA3D156179FE58CEF7F2E4CAED94519',
    pwdsalt  = '23046093D98761E5F82506FD783FF12E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04534';

UPDATE communion.user
SET password = 'C802C3483CB0D5B8EC63EDF4C17DF51F8AC6B9B69FE43707AC8E2713B1306224',
    pwdsalt  = 'A3590F2933C533B3AFB1DDC633E95F5F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04540';

UPDATE communion.user
SET password = '4AF6AED0D544BB3CC443839ADFB165B8D5C9595935F7D9AB7647C82FD9968A71',
    pwdsalt  = '0F76B50CB2403F8E40EAFB3CF2E5BEB8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04543';

UPDATE communion.user
SET password = '0B9984479035AA7EE52333DD7BD8C0D7791C52261B906E6960A3617F47DB5939',
    pwdsalt  = '6E46E573E1AEEE153F3B0392BD428206',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04544';

UPDATE communion.user
SET password = '8F996A9F404BD5829DD30B1AC4A99118A400A5855402793FC25E0C21FF52F0D0',
    pwdsalt  = 'E7A15322B55FEB350BB3C02F6A1D57E8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04546';

UPDATE communion.user
SET password = 'BD99524FCE5BF8CC64EBF49A49C809690FFBC49E3A4B70CBDA1188B841784689',
    pwdsalt  = '03C286CAF5CB9069B2F3D818D778BB0F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04547';

UPDATE communion.user
SET password = 'F1267EECE09B3AE96822B4CF80EC18D9B09A13828CEBC00A8D354EF8B4D2BB2F',
    pwdsalt  = '9D52868A784F0A6FBFC25928B5549565',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04551';

UPDATE communion.user
SET password = 'FF55AD21633194284ECE772CA57ED16AD0D2DC7574EAD43DFFC3DE9CB5DAD9F7',
    pwdsalt  = '5C38ECFA95D8650B6219A9D09C6E7F7F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04555';

UPDATE communion.user
SET password = '390D91572A94F99D4680560B774F357173EF67EDB8A444688B081D60D6D3214E',
    pwdsalt  = 'D3089EB15E6C0AB44FB37D7CC0F5F7E0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04560';

UPDATE communion.user
SET password = 'A43797FB7314A91B3976D133A6FCB84EFFC1B4D21BAF498B2C205ED32041E23D',
    pwdsalt  = '293B8B018CA9D29B670E624468AD0186',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04562';

UPDATE communion.user
SET password = 'F82168FD6BB3586563B4B4836479256A09B8FC1258B5090A823B928D17B3D102',
    pwdsalt  = '015FFB061D8F4FC47BB2E68E97DCDA43',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04563';

UPDATE communion.user
SET password = 'E0DE28C96EA0ACB4DF2F81A2D1C5348D651EE22333940765167373FC4931BD69',
    pwdsalt  = '80C7935D689A2CDC7EAF980B21928DC7',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04564';

UPDATE communion.user
SET password = '6E22D20163EE5DD889BD7F550EDFC85F27006495531B70AC86F2AA7C07EEA441',
    pwdsalt  = 'FB8CAF2E5D1902F7B0147D4F47755CE4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04565';

UPDATE communion.user
SET password = '74574F6A11F4CC6069A626C047E7B90519E7CEE3C0FB031F215ED906B2B35117',
    pwdsalt  = '66B85991AE2621A33FAD0B47EF91CB8A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04566';

UPDATE communion.user
SET password = '0305827CECE2F7C1A00BD7D805108554BF8B99621C796216A4CF5CF894D3479B',
    pwdsalt  = 'F36BC464091E983F68A22D42254B567E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04567';

UPDATE communion.user
SET password = '7A7259902A5801663F7BB4CF53497B1D3FAD70F8822E36B1596B928E0584D521',
    pwdsalt  = '0F9119B9755540E6C48E8BA6407F9554',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'OC-04568';


-- ---------- 段3: isLogin 补授权守卫复核(81账号, 已=1者零行变化) ----------
UPDATE communion.user
SET isLogin = 1
WHERE loginId LIKE 'OC%' AND roleId = 16 AND pwdalgo = 1 AND isLogin = 0;

-- ---------- 段4: 验证 ----------
-- SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId LIKE 'OC%' AND roleId=16;  -- 应=81
-- SELECT COUNT(*) FROM communion.user WHERE loginId LIKE 'OC%' AND roleId=16 AND pwdalgo=0;               -- 应=0
-- SELECT COUNT(*) FROM bak_user_pwd_oc_maincai_20261208_94;                                               -- 应=81
