-- =====================================================================
-- 77号: 结算账号一号一密(62账号清单, 61行生效, 1账号loginId不存在见下)
-- =====================================================================
-- 用途:
--   为 61 个结算账号(驻店/导购类结算登录号)逐一设置独立复杂密码(一号一密, 非统一密码), 替代简单密码:
--   - 每账号独立 14 位密码(大小写+数字+@#*符号, 排除易混字符)与独立 16 字节盐, 互不相同;
--   - 存储按密码加固方案(pwdalgo=1): PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64;
--   - 61 组 (密码,盐,哈希) 已全量过线上 PasswordHasher(Java) 验证: verify=true / isWeak=false / checkStrength=true;
--   - 明文密码清单仅线下交付管理员(不入库/不进日志);
--   - pwdreset=0 / pwdexpire=NULL: 强密码直设, 不触发强制改密;
--   - isLogin 0→1(ISLOGIN_FIP_INT 登录授权位): 实测61账号全部isLogin=0(登录禁用), 同步授权放行
--     doLogin 的 110004 校验(沿 Instorer/Supplier/Worker 建号即置1家法)。
--
-- ⚠️ 清单核对(生产实测 2026-12-05):
--   - 61/62 命中 communion.user(全部 pwdalgo=0/status=0/32位旧MD5);
--   - 'flziysonxiazonhediangi' 不存在, 疑似账单笔误, 未纳入, 待确认正确loginId后另补;
--   - 'Enlinzhenglinchugui' 生产实际为小写 enlinzhenglinchugui, MySQL 大小写不敏感正常命中。
--
-- ⚠️ 应用层会话未踢: 直改库不触发 revokeUser, 既有令牌存活至自然过期(结算账号场景风险低)。
--
-- 前置条件:
--   - 73号DDL(pwdalgo/pwdsalt/pwdreset/pwdexpire列)已执行;
--   - 密码加固 jar(core/personel)已部署(旧jar不识别 algo=1 行——先发版后改密)。
--
-- 幂等性: bak 表 IF NOT EXISTS 守卫; 各 UPDATE 按值幂等, 可重跑。
--
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_pwd_settle_20261205_77 b
--   SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
--   WHERE u.uid=b.uid;
--
-- 备份表清理(必做): bak 表存全部 61 账号旧 MD5(多为弱口令, 可反推明文), 观察 1~3 天确认无需回滚后执行:
--   DROP TABLE IF EXISTS communion.bak_user_pwd_settle_20261205_77;
--
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND loginId IN (/*清单*/) AND password IS NOT NULL AND pwdsalt IS NOT NULL;
--   -- 应=61; 逐账号密码哈希见各 UPDATE 语句
-- =====================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_settle_20261205_77 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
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

-- ---------- 段2: 一号一密(61条独立UPDATE, 每号独立密码+独立盐) ----------

UPDATE communion.user
SET password = '2A3D6C7089DC599010235B194087C9B0DF3D15CFA65B888B02C120B9546A5814',
    pwdsalt  = 'F4690AE7268E450AA516D4173D4FC1BB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'dlflzhenglinchugui';

UPDATE communion.user
SET password = '1D50D0B29F7C723AFDA3BAD6CE26F60D14414DA8316D8008EFFC2A8FA5526B2E',
    pwdsalt  = '88A797C4D6B7AC6C99C9CB92F8141857',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cqflzhenglindingzhi';

UPDATE communion.user
SET password = 'F20F42DEAC1B1919B5500B4B3DC920216D12AC90E53B1294B55664D1238C6499',
    pwdsalt  = '0AE7B4EB12C477E006A7C7037AACA4D6',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ccalzhenglinbanshi';

UPDATE communion.user
SET password = '3CC691EA35AEB07F7619B9627F535127D9FA162A29BF75829ACAB63621272D12',
    pwdsalt  = 'EABCE04FAC0D0DAD319C9EF34A26E6AA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ccflzhenglinbanshi';

UPDATE communion.user
SET password = 'AB36612CF806EEE5A1F32B1580946423D54ED869AA051E27D9FF9F7A143E1336',
    pwdsalt  = 'E88432C63AD2C7A4A59C7EA1E2ECF93C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'sbalzhenglinchugui';

UPDATE communion.user
SET password = 'A49F45EEADE7AC1485E163C531B0BDB2C21E5EEFFD30864A95672029A29ED670',
    pwdsalt  = '9A719A3A25AEAAC46ADDE9D7FF4CD257',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'sbalzhenglinzhengjiadingzhi';

UPDATE communion.user
SET password = '9C4FD16156F8E48ECE98AB568F2C4F0056328CA492B8BC3F8CF9502ED9B32003',
    pwdsalt  = 'A661A15C7D3B4B864489581AA729E7CB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'Enlinzhenglinchugui';

UPDATE communion.user
SET password = '3D69731FE8F6C7BA88A94D6BBA8924AC47BFCF3BDEFFD86388C02690074EDF02',
    pwdsalt  = '6F95FB9A5E7CF5B85E5B2EF14AACEF7B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflzzzhenglinchugui';

UPDATE communion.user
SET password = '7EBA33F64401D7C1BF32C9451448297A6609A0554ADC57BC0BECA7A46B7F524C',
    pwdsalt  = '28D14706AEFEA8F0B8F2F5B99042B278',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzzzhenglinmum';

UPDATE communion.user
SET password = '9A12C0E7656DC896FBF9F38E360998D898DF11786E38FC535E07F95534BF0889',
    pwdsalt  = '1A8DF30A6CCF37A4E3EADDD30431A7A5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xxalzhenglinmuye';

UPDATE communion.user
SET password = '3FA408CCAF2914B540648C0B2EFB70C945958D048D0BE1110926BD9A609EE522',
    pwdsalt  = '71C933E51533CB946C1B645C422C7B83',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaalzhenglinchugui';

UPDATE communion.user
SET password = '5DC27DA1ED4E0E86816EF9B3D769F277500D938DD76CEFAE57A07AF77BA953FD',
    pwdsalt  = 'CFEFE0C6DA9C53A9F51A79DD75660DE1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflzhenglinzhengjiadingzhi';

UPDATE communion.user
SET password = '51B15B74A1D3F72B201E03D9A9675F4D5936BDFB34B70EF6E7D76D1E3E6BC366',
    pwdsalt  = '623676F82DA8CEC002C2F9E5E543FAC7',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njalzhenglinchugui';

UPDATE communion.user
SET password = '72CAC0E38D7846602B2C7650BBF1F0F96D9EE8C66BF850C02328A1493BAD2991',
    pwdsalt  = '727D309F864E1C6FBD21399AAEBBDED4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflxinwanshishicai';

UPDATE communion.user
SET password = '4F6EC72E5E8892DBB9D999A2AB23E15B572682424089E236D6FB6BAEE7D8EFC7',
    pwdsalt  = '9D339EDDD6FE66EF4AF63083B6F3CE90',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ycalzhenglinzhengjiadingzhi';

UPDATE communion.user
SET password = '36813555577D5816482536457A9381144BC43B0ADC45EBD7D255B11ED70C3934',
    pwdsalt  = '1B78C1663440D078554FC85A26D51709',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cyflzhenglinzhengjiadingzhi';

UPDATE communion.user
SET password = '6C3F1B123B53570C34995895A0F21EE293AEB0683A5D7ED3C469E4E711D8A884',
    pwdsalt  = '85A9164DA331EF584800D3B28850012B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syalzhenglinzhengjiadingzhi';

UPDATE communion.user
SET password = 'BCFA56BCCDCAA480336D192CEEC59A7694C5140C37FFF330D479383AE40D1F3C',
    pwdsalt  = '36EFA5164A74A620E661179B7BEEAA14',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebalzhenglinmumen';

UPDATE communion.user
SET password = 'F8BFDE1EDB2261787D3022CB79956959DDB42D166D53D392FA8FED44ED1EDDD1',
    pwdsalt  = '7113B2914F3FB7041C6281CBCA3E2912',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflzhenglinquanwudingzhi';

UPDATE communion.user
SET password = 'B024FB739BF418C73C086C6A6F1B31B9ED98937793C90B9C7019EE520A7C6C71',
    pwdsalt  = 'C44E406E9F48B88324B46F7DA111B0CA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfalzhenglinzhengjiadingzhi';

UPDATE communion.user
SET password = 'D4657E4F7B8F0FE6FAFD78B1B26227257D3F90292ECF1C457059A2D8A9E5E1BA',
    pwdsalt  = '0353CD88D49A0D05D03D42D1CBF37DE9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfalzhenglinmumen';

UPDATE communion.user
SET password = '2BE82992B3EE4D5C672B19D51ED0F1877084853CC88F4F5F43AD2D127296BB8F',
    pwdsalt  = '04CDA1145CB86E2DAFB9D2AC2AE64274',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = '1918zhenglinchugui';

UPDATE communion.user
SET password = 'FEBE1742D8D9C105FBC11BBF3E05EF6FDDB90270A233299D8CA5D2C123C606CA',
    pwdsalt  = 'F5CC13E573FF554E4FAD50B314D8BB50',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjalzhenglinmumen';

UPDATE communion.user
SET password = 'AA1F2AE91E9CC8CD9FF1885894FBE3058AF2D642611B86F8AFF4F0F425C5A082',
    pwdsalt  = '4E6F69B93565261447366079BCF32143',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflzhenglin';

UPDATE communion.user
SET password = '332DB9F6306AA2C6DAB5F9F25091E421E4E57F7E65C32100132B917571D78A36',
    pwdsalt  = '7054E3738DECE05DCF1253D940024127',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflmakeboluocizhuan';

UPDATE communion.user
SET password = '87A036BEF664B1D0DE96CBFD8CB0709C03D3DED040E012E5636EFBA6082D5F87',
    pwdsalt  = '96EF79D10EE9EB9AC86EA82C9B8367C3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflmengnalishacizhuan';

UPDATE communion.user
SET password = 'E641C3BD89E01C079E1EDED31624565B8B553B20E2800FDEEDB91AB44D23EA68',
    pwdsalt  = '66F45D6882FA2F39F353332D214D5059',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'tjflaopudiaoding';

UPDATE communion.user
SET password = '9B915D43C5616C6880705E3F254286EE49D1A1787E07576AE2F6E2EFDDD72B21',
    pwdsalt  = '000770D189CEE51C982B928F144F3548',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflguanzhucizhuan';

UPDATE communion.user
SET password = '59A4A1775B62F673EBF8782A08EFA67B95CDDE4CA4F7345E07A9BBB45DD89D71',
    pwdsalt  = '34459F1A9C2595BE7D5E07540F5F58B1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflanxianghejinmen';

UPDATE communion.user
SET password = 'BE4F7D07972B636C45501DD3A1475C779961213D5269CBD8640DF2A7C156444C',
    pwdsalt  = 'DF53879B562D3DDD7A8A259DE2B67DE4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qdalzhenglinzhengjiadingzhi';

UPDATE communion.user
SET password = '43FF4BE674A4C58F8B5F45A23491BF4ED2D3BE1CE966B0074E4189151F61A617',
    pwdsalt  = 'D8A997E0165961AFB5F4AD33A3815011',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qdalzhenglinmumen';

UPDATE communion.user
SET password = '26F06922E63E8C741F8554EBA0E48C3340D712BB5BCF1B52997442D53C24316B',
    pwdsalt  = '770FDC4EBCD5E1D73D57E5DADA68CF88',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cdalzhenglinmumen';

UPDATE communion.user
SET password = '3F88C0AE83D5437C04582FC8F8C64F7B75D6A09936DCC10892E1E2C022BA8DCF',
    pwdsalt  = 'D816E7E23BF577C55232BD6CE7696566',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflzzzhenglin';

UPDATE communion.user
SET password = '2A2155A4E7D107C5D715A7E672B922A704AE74858DEC11D169E8D1BA71D3DCD2',
    pwdsalt  = '5D5DF284883B1E5621A7FDA50E408A58',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjzhenglin';

UPDATE communion.user
SET password = 'E63937622F65AAF808F904D0876A8108C6A000F1394DD026F2BB9E0D5DE59BF3',
    pwdsalt  = 'F32D485BB8F1D86660A5B268869171EC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qgzysygs0001';

UPDATE communion.user
SET password = 'A9B56324BE44733BB1BD6AFBBE620B0FCE4784E34E0BEE6B1B7E868947DC4FDB',
    pwdsalt  = '2BD9A26E8D907F0C8B8919AB02C67296',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qgzycdgs0001';

UPDATE communion.user
SET password = '4AFA43ABC0702B665857D7186DF2BEF6A4EEEC4F61800558D1A53664C8988858',
    pwdsalt  = '66CE4100B945C42F09E501B1055CC5C3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qgzyqdgs0001';

UPDATE communion.user
SET password = '61C1B8EAA8153C4E73EEF096D8C10E03F1BF2F232E0DAA2BA254BB7B9ED09BE9',
    pwdsalt  = 'DC46209D2A8873A2898358BDF8C3FB80',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'qgzybjgs0001';

UPDATE communion.user
SET password = '021A67420EBAC5695E23AD130BD8206AFFC51360FE2B94DB09416741E64CCA91',
    pwdsalt  = 'F8BCAEB8AFDB323644D4673C7152B1E0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjziyingpinpai';

UPDATE communion.user
SET password = '87E82749A2A5970AC83B281BFC9DA52EDCD163DAA4D9367EA7E1AEAA3E6E500A',
    pwdsalt  = '3FF01AC30AECB7E9530E310AEAF3A72F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzylishengjingshui';

UPDATE communion.user
SET password = '76360D85D07FDC715005D56F7EB0CC5C49279CB74A79DD126FC6C403E7EBA418',
    pwdsalt  = '1E823B5F61E539BDB34BCAD90572EFFB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzyxilinmenruanti';

UPDATE communion.user
SET password = '94522CF1C52F285438F37918CDEAEC2E730BB69CE8A9324C972111EB9C57C5DF',
    pwdsalt  = '898EF17A418D4430DF671C4864CEF204',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzyjiuyangdianqi';

UPDATE communion.user
SET password = 'A3DE82C71EAD830274052AA46F000C1AF839696CB1B354F0AF2D8F546FB79CCD',
    pwdsalt  = '8809198D2DEA0357E900A54A1CE2348F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzydongshengheshicai';

UPDATE communion.user
SET password = 'B22D267B95B8A4892A9590B221CD5DA043D07C2F27D00046725A7A7EBB1AA4D4',
    pwdsalt  = '845ED6740789895E6086C36BC7194870',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzyhaotaitailiangyijia';

UPDATE communion.user
SET password = '2BA92C96B18DB5300374396BADBCF05A035041EA56560BA93D9D195CFB6258AA',
    pwdsalt  = '49FD5B20E2347271F7586B6C249A21D2',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzyyundingmenchuang';

UPDATE communion.user
SET password = '953241AD4FD694393B35DC28AA8C250CE7A2B7E05961942C98895D9283C44942',
    pwdsalt  = '5E1D10F7B5124D8E38A1F72F12587947',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzykelinmeifeng';

UPDATE communion.user
SET password = 'D3A08C9966D746108FAD2C869B19F5653E879267EDB9DE896BD0FBCE838AD898',
    pwdsalt  = '81E9826796715F6F6152BB04B9EB69B7',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzyxingyueshenfangdaoanquanmen';

UPDATE communion.user
SET password = '24FA842F6D3F1C263493D80F46F0817874C55CBFAEBD2BF6FFFB9F8575080F5B',
    pwdsalt  = 'A1AA5C20F180795300C92874C51CE696',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzyruiboshuicao';

UPDATE communion.user
SET password = '977D022498FFD56F8ACF02A5FEEF7F3BAFBBA3132B452EE770751FA8B0AAF33D',
    pwdsalt  = '7A89C33BDFF5B94C1EB89BFE1C5C892E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzykelejieju';

UPDATE communion.user
SET password = '6E5A9C2B1A539907814E663D5792F88B57CD58BC07C8B4A3FD50E11E8273C0FD',
    pwdsalt  = '41DB751A5DC2CB72BD61D517C0AA73FE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ziyingjiatianhaomanxitongmenchua';

UPDATE communion.user
SET password = '398A9CADF679D3E5F6226E5E213BEB2B0D97DDC5A56884AE77B48950EEA25F13',
    pwdsalt  = 'C63DBC3EDBA9843E8E2016C30649AC21',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'flzyhaierziyingdianqi';

UPDATE communion.user
SET password = '15DD8EB62411C0BC10C49E053EB35F07C0CFB99429EC3D259BE823E4D6DC6805',
    pwdsalt  = '4D807642C17E49EB011AC2ED98BC20FA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflmeiguihong';

UPDATE communion.user
SET password = 'B7EFFF452459F27FD7C8E2D96CEACB02DCFBFC340C6F824C0FF4EC152EAF871A',
    pwdsalt  = '9F843729E8780E388BF90D5CD27D64CC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqfldongzhikongtiao';

UPDATE communion.user
SET password = 'DE6E746762A8AC188BE3B6F0B33FDCE4D506E5E64C6B41148CDB3559B1D5DE8F',
    pwdsalt  = '6AABFAC85694C99FFC130A6133D26FB3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflguanzhucizhuan';

UPDATE communion.user
SET password = '9FE52B8566262098668E6E5957C914C4B12E4041EE8E79B964AA2631E2150FA7',
    pwdsalt  = 'AF53E59FEF4EAEC60D9E74AE931E1045',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflaopudiaoding';

UPDATE communion.user
SET password = 'D1E2512B35A60B8BA34AA05D44FBEF7F728638AA2B84FDBEE53246DDCAAF755B',
    pwdsalt  = '6CA0397DEE3EF17702982F55BA9446EE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflmengnalishacizhuan1';

UPDATE communion.user
SET password = '4E3202A46DF8980227B288D940376767C5F8943525EA1DDB20D9203A9F0EA854',
    pwdsalt  = '615376BDF758162568F4795169081095',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflmakeboluocizhuan';

UPDATE communion.user
SET password = 'A4DC6C69EFA0022D7B6E3CBEE9B35868653FEC5912F444AD2EFD62583230C3FF',
    pwdsalt  = 'F9C194B3DBFDF44C343387EEB588DFF2',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflzhibang';

UPDATE communion.user
SET password = '05115BE91944A16D8BF77F275A50095B9C08257A4C7EA374CEF74820009847CA',
    pwdsalt  = 'E076ED48D68D0C8E15B9EA7592F5A130',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqfljianpaiweiyu';

UPDATE communion.user
SET password = 'C728C4E87CC5FA72D55E9AE29473524C3C9D017F1BCF8C80AE611D270C508F06',
    pwdsalt  = '50209B5A9C02F9E06F62EC853DC707F4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflshimisiranqireshuiqi';

UPDATE communion.user
SET password = '89654FC2C516CCD28D7A89EF47C55555A41B842D84C8CF38C309D69B7DA04363',
    pwdsalt  = '19B32638FD5311FB29D4672374F9E94C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aqflwanglifangdaomen';

-- ---------- 验证 ----------
SELECT COUNT(*) AS verified FROM communion.user
WHERE pwdalgo = 1 AND pwdsalt IS NOT NULL AND isLogin = 1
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

-- ---------- 段3: 备份表清理(生产已于 2026-12-05 执行本脚本并确认无需回滚, 可直接手工执行) ----------
-- DROP TABLE IF EXISTS communion.bak_user_pwd_settle_20261205_77;
