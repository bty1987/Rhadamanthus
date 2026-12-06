-- =====================================================================
-- 83号: 结算/供应商类账号一号一密第四批(208 账号)——照77/80/82号家法
-- =====================================================================
-- 用途:
--   208 个 yj*/lnfl*/wyfl*/xafl*/hebfl*/asal*/el*/enlin* 等供应商类登录账号一号一密:
--   - 每账号独立 14 位密码(大小写+数字+@#*符号, 排除易混字符)与独立 16 字节盐, 互不相同;
--   - 存储 pwdalgo=1: PBKDF2WithHmacSHA1(MD5(密码)大写hex, 盐, 100000轮, 32字节) hex64;
--   - 208 组哈希已全量过线上 PasswordHasher(Java) 验证: verify=true / isWeak=false / checkStrength=true;
--   - isLogin 同步授权 0→1(实测 208 账号全部 isLogin=0 登录禁用);
--   - 明文密码清单仅线下交付管理员, 桌面: 结算账号密码20261206-第四批.txt
--
-- 清单核对(生产实测 2026-12-06):
--   - 用户清单去重 259 项, 命中 249(全部存在); 其中 41 个已 pwdalgo=1 不重新生成(避免在用密码失效), 本批仅覆盖 pwdalgo=0 的 208 个;
--   - 🔴 10 个 loginId 库中不存在, 疑拼写差异待确认(本批未含):
--     syyjzhibangchugu / yjoupachugui / lnfloupachugui / xafloupachugui / wyfloupachugui(欧派橱柜系, 库中或为其他拼写)
--     whflshuxiangmendidiban(原单含中文"门") / syflrilizhongyangkontiao(上批为 syflrilizhonyangkontiao 拼错版在库)
--     wfylhuangshigonjiangmeifeng(疑 wfyl→wyfl) / enlindongnuandiren(恩林东暖+地热合并?) / hfllaoban(在库为 hffllaobandianqi)
--
-- 前置条件:
--   - 73号DDL + 密码加固 jar(common/personel)已部署(旧jar不识别 algo=1 行——先发版后改密)。
--
-- 幂等性: bak 表 IF NOT EXISTS 守卫; 各 UPDATE 按值幂等, 可重跑。
--
-- 回滚方式:
--   UPDATE communion.user u, communion.bak_user_pwd_batch4_20261206_83 b
--   SET u.password=b.password, u.pwdsalt=b.pwdsalt, u.pwdalgo=b.pwdalgo, u.pwdreset=b.pwdreset, u.pwdexpire=b.pwdexpire, u.isLogin=b.isLogin
--   WHERE u.uid=b.uid;
--
-- 验证语句:
--   SELECT COUNT(*) FROM communion.user WHERE pwdalgo=1 AND isLogin=1 AND loginId IN (/*208账号*/);  -- 应=208
-- =====================================================================

-- ---------- 段1: 原值备份(三铁律②) ----------
CREATE TABLE IF NOT EXISTS communion.bak_user_pwd_batch4_20261206_83 AS
SELECT uid, userId, loginId, password, pwdsalt, pwdalgo, pwdreset, pwdexpire, isLogin
FROM communion.user
WHERE loginId IN (
'anhuixin3mjingshuiqi',
  'anhuioulinshuicao',
  'lnflliangtai',
  'lfzhanzhimianqi',
  'lnflshinaide',
  'lnflhuadi',
  'lnflmasha',
  'lnflaoshundire',
  'lnflaopudiaoding',
  'lnflfeilingeer',
  'lnflshenghuojia',
  'lnflmengnalisha',
  'lnfljianpaiweiyu',
  'lnfllaobandianqi',
  'lnfldongnuan',
  'lnflnuobeiercizhuan',
  'ahflhengjieweiyu',
  'ahfldajinkongtiao',
  'ahflbenjieming',
  'ahflweimeild',
  'ahflhupo',
  'ahflfaensha',
  'ahflfangtai',
  'ahflshuxiangmendi',
  'ahfloushennuo',
  'ahflmakeboluo',
  'ahfljianpai',
  'ahflpaikesen',
  'ahflximenzikaiguan',
  'ahflkelaifu',
  'yijiataoyilangcizhuan',
  'yijiademinggemenchuang',
  'yjshenghuojiadiban',
  'yjleyashuicao',
  'yjshengxiangdiban',
  'yjjinyitaocizhuan',
  'yjlaobandianqi',
  'yjdongpengcizhuan',
  'yjzhanzhitianhuamumen',
  'yjmakeboluocizhuan',
  'yjmashayuping',
  'yjhuadidianqi',
  'yjmengnalishacizhuan',
  'yjnuobeiercizhuan',
  'haerbinfangtaidianqi',
  'hebflxincikejimeifeng',
  'hebfldongzhizhongyangkongtiao',
  'hebfllgkongtiao',
  'hebflmeididianqi',
  'hebfllinneireshuiqi',
  'hebflchangjingludiban',
  'hebflshimisireshuiqi',
  'hebflxikejijianmen',
  'hebflmengnalishacizhuan',
  'hebflmakeboluocizhuan',
  'hebflruishilusendiban',
  'hebflhaichuangruanzhuang',
  'hebfllaobandianqi',
  'hebfldatongsanreqi',
  'hebflaopudiaoding',
  'hebfltatamumen',
  'yjjiumuweiyu',
  'ahflwanjiajixiang',
  'lnflljwy',
  'lnflsuofeiyayigui',
  'njfllaobandianqi',
  'njflfangtaidianqi',
  'njflguanzhucizhuan',
  'njflmakeboluocizhuan',
  'njfldongpengcizhuan',
  'njflyoubangdiaoding',
  'njfldedunanquanmen',
  'njflsongxiakaiguan',
  'njflmengtianmumen',
  'njfltatamumen',
  'njfloupaijiaju',
  'njflzhibangjiaju',
  'njflaopudiaoding',
  'enlinchuangyiwanjia',
  'hebflyncz',
  'njflrilikongtiao',
  'njflshengxiangdiban',
  'njflrunfengshicai',
  'asaltatamumen',
  'asalshenghuojiadiban',
  'asalshengxiangdiban',
  'asalmengnalishacizhuan',
  'asalzhenglinchugui',
  'asalhengjieweiyu',
  'xaflfangtaidianqi',
  'xaflfeilingeerdiban',
  'xaflanhuaweiyu',
  'xaflsongxiadengju',
  'xafljianpaiweiyu',
  'xaflanjierjingshuiqi',
  'xaflshimisireshuiqi',
  'xaflmakeboluocizhuan',
  'xaflzhibangchugui',
  'xaflfashilongdiaoding',
  'hfflkemudianqi',
  'whfltaotaoanquanmen',
  'yjdifannilamen',
  'cqflshinaidekaiguanchazuo',
  'xaflanxianghejinmen',
  'asaltianlishicai',
  'hfflligaomenchuang',
  'whflhuangpaimenchuang',
  'eljiumuweiyu',
  'hebflhengjieweiyu',
  'eldongpengcizhuan',
  'njflfashidunmenchuang',
  'hfflshinuoyixiyigui',
  'enlinchangchengcizhuan',
  'xaflhaolaikeyigui',
  'hfflzhuzhoushiye',
  'hebflmengtianmuzuo',
  'syfllangjingweiyu',
  'xafldongzhikongtiao',
  'xaflhaierzonhedianqi',
  'lnfloushennuocizhuan',
  'whyjyblangjingweiyu',
  'yijialangjingweiyu',
  'hebflxinjintailishi',
  'hebfljiumuweiyu',
  'hebflqinyuanjingshui',
  'whflwuliwuwaianquanmen',
  'hfflyashijusheshi',
  'yjruihaodire',
  'hebfljianyicizhuan',
  'whflzhilingmenchuang',
  'hebfllvmizhinengjiaju',
  'hfflyipaiaimashicizhuan',
  'hebflanjierjingshui',
  'njfljiumuweiyu',
  'hebflsonxiadianqi',
  'hfflxinxinhaijialanweiyu',
  'yjjindunweiyu',
  'xaflhaixinzhongyangkongtiao',
  'njfljindunweiyu',
  'njflhongbaoshiruanzhuang',
  'aebfldongpengcizhuan',
  'syelaopudiaodeng',
  'xaflfaenshaweiyu',
  'njflfuxuanmenchuang',
  'syelfashilongdiaoding',
  'xafloushennuocizhuan',
  'xaflshunhuicizhuan',
  'hebfloushennuocizhuan',
  'syyjoushennuocizhuan',
  'hfflhaierkasadidianqi',
  'ahflkelinmeifeng',
  'asalfashilondiaoding',
  'hfflweinengnuanqi',
  'asaldifanniyimen',
  'hebflsasuoluosheshi',
  'syyjsuofeiyadingzhi',
  'eljingdianjiaoxian',
  'eloushennuocizhuan',
  'xafldongpengzhengzhuangweiyu',
  'xhebfljianpaiweiyu',
  'xaflxinqianshuitingwujin',
  'xaflzhilingmenchuang',
  'njfljiuyangdiban',
  'elshinaidekaiguan',
  'wyflzhibangquanwudingzhi',
  'wyfloushennuocizhuan',
  'wyflmakeboluocizhuan',
  'wyflcolmodianqi',
  'wyflfashilondiaoding',
  'wyflshimisireshuiqi',
  'wyfloufulaimenchuang',
  'wyflaopudiaoding',
  'wyflyashilanruanzhuang',
  'wyflanjierjingshuiqi',
  'wyfljiumuweiyu',
  'xaflqinyuanjingshuiqi',
  'wyflshengxiangdiban',
  'wyflrilizhongyangkongtiao',
  'wyfllaobandianqi',
  'hkflapdding',
  'hkflanhuaweiyu',
  'eljianpaiweiyu',
  'njflfuxuanshicai',
  'hebalshenghuojiadiban2',
  'wyflshiyoudiban',
  'wyflweiluoyishutuliao',
  'xaflmingzudiaoding',
  'wyflanhuaweiyu',
  'syflsonxiakaiguandengju',
  'wyflhengjieweiyu',
  'hffldeligujinshumen',
  'syylxinyilishabaicizhuan',
  'hfflsankeshumeifeng',
  'hebflsuofeiyaquanwudingzhixin',
  'cqfllankachuanghu',
  'ylxinhengjieweiyu',
  'elhengjieweiyu',
  'njflxinfaenshaweiyu',
  'njflldweimeicizhuan',
  'cqflmabeimeifeng',
  'njfldongzhidianqi',
  'hebflsonxiadianqixin',
  'njflchengbangmeifeng',
  'njfljianpaiweiyu',
  'enlindazirandiban',
  'syflsongxiazhongyangkongtiao',
  'xaflmijiazhineng',
  'hebflsanxiongjiguangkaiguandengj'
);

SELECT COUNT(*) AS bak_rows FROM communion.bak_user_pwd_batch4_20261206_83;  -- 应=208

-- ---------- 段2: 一号一密(208条独立UPDATE, 每号独立密码+独立盐+isLogin授权) ----------

UPDATE communion.user
SET password = '92E80E86EE09B7C2150AD92E08DDB39FE54ADDBE3B4E28E5CB2F268F3EF2804F',
    pwdsalt  = 'DC6300E2D9F095AD01A464D507B82B4E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'anhuixin3mjingshuiqi';

UPDATE communion.user
SET password = 'F261B16B3A2257A188BA3176015764383DF53E64CEA7282336C79D7A103FDA20',
    pwdsalt  = '19BC0CB640236D8ADAD2EF53688E592D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'anhuioulinshuicao';

UPDATE communion.user
SET password = '90F4CFB1DBDF7933B44C99E549CE144CB1E544844B2CE474EE66404853BC30C9',
    pwdsalt  = 'D7D250FD72F4BC23951EBD65B1B1EF15',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflliangtai';

UPDATE communion.user
SET password = '7F2988947FF9B0037086E43C86FA9C544F03EAA6FC2ED5F5B170C74BEBE76A10',
    pwdsalt  = '6D315E8C96398B0104B243E1B2E3C0F2',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lfzhanzhimianqi';

UPDATE communion.user
SET password = '7D8A40F17281CB34396F14809A943F5C5FE2C31FC6A0E489E86F73DF40653A98',
    pwdsalt  = 'B49BD95760C77E429BB14F7902369CBF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflshinaide';

UPDATE communion.user
SET password = '0D65A75E0ED00A207CA771A0A1E8D735DD634309850FB07ED23D92D9F7B560FA',
    pwdsalt  = 'F7230AB80A4B9CADB8722DD726F6EDD3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflhuadi';

UPDATE communion.user
SET password = '3DF84792182FAF16B9F121697DE17F3CC626302AB0F3E4607B5EF12A9008E2F3',
    pwdsalt  = '84F2397972A2E28A5F31C95F964974A2',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflmasha';

UPDATE communion.user
SET password = 'AA039E3A4DA43FAFF060D6CAF51F75CF17520701E219B0F6DE81C9E400158981',
    pwdsalt  = '6DCB0043FDB94C0E1F0C30B9D50D210D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflaoshundire';

UPDATE communion.user
SET password = '9D88E14D953198441851C713B8D21E1522172B1CADC2DB28FA6C1EE1CE0FFEEF',
    pwdsalt  = '9B7E4060A4A946615239B18AE56B56EE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflaopudiaoding';

UPDATE communion.user
SET password = '060BF383F8B1BBE96692F52D14214240D47BE0AC23B20FA4BC1C5152A71387FB',
    pwdsalt  = '121C4AF9F2627CA8E8CC44C7B8E9D7CC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflfeilingeer';

UPDATE communion.user
SET password = '3B3902EF9A991EF2FC8872477E4B675AB0143795FE49E899A75751D8F8F13EE5',
    pwdsalt  = 'E7C5535CBAD7B99B767DCE58835358C3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflshenghuojia';

UPDATE communion.user
SET password = 'B1659FF44F9BC51018C5089E225374F89959A136FB5A81A76BEEF4F48B3EBDFF',
    pwdsalt  = '563AFC019002D41877BFD56E5CADDA2A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflmengnalisha';

UPDATE communion.user
SET password = '6664033D661012E0E931A73AAAA2ED253A9D09D1F19343D71E52427527145517',
    pwdsalt  = 'E733F59346DE903E5E2223A0EA7CDFAE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnfljianpaiweiyu';

UPDATE communion.user
SET password = '956352D375FA4AA928EF79AC199F9CA48D75086908914BDA4DA515EE5D24C637',
    pwdsalt  = '3CF36696EF50A0C07FAF48F09DD314F0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnfllaobandianqi';

UPDATE communion.user
SET password = '6E397F4C9E0E5B672B20DB4ECE1F01FA0766AE5945448CE51D0CC47D0D31558A',
    pwdsalt  = 'E5E932F9B72F5722A1C071E2FD146DE7',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnfldongnuan';

UPDATE communion.user
SET password = '66CF1F9F60A42D55DD862AACBEDB439BDC0122876C0503A533D16EBFFEEB2D3A',
    pwdsalt  = '1A615D8E930353E43330982F068DE10B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflnuobeiercizhuan';

UPDATE communion.user
SET password = 'E7999492EE43F385547C87BB9D8B2909A0A649855BA523BB187A7E3FD335614D',
    pwdsalt  = 'D1CF6053207093B6A89455C1807E506D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflhengjieweiyu';

UPDATE communion.user
SET password = '776AB0AE7032076DF4945F3B38A3AC19BA28DB3989E26607BAB8A30FE6AEEC46',
    pwdsalt  = 'B23D0E3EAE86C42A5253B1CEAEFCD11A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahfldajinkongtiao';

UPDATE communion.user
SET password = 'E5D81783BAADFB267458361DE30D54563CC2BF5BCCFCB24AE1C52F2DD41B35FD',
    pwdsalt  = 'CD04B4CF2E1B3DD61DCF06CACC6663C5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflbenjieming';

UPDATE communion.user
SET password = '586C476DDF8E22890627E2449879C21DA36BB1EEE9A4122027DB989C448E2DDB',
    pwdsalt  = '640CCBD42639F01E12CEF453609C72B1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflweimeild';

UPDATE communion.user
SET password = '85341CC3748194F833CC202252195B02BD1CABE8504263C6AAE32C30014ABA96',
    pwdsalt  = '75575A81280803DCA6300FD0D7AE7706',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflhupo';

UPDATE communion.user
SET password = 'C4F3BD3CBF3D5A964D8C307DAE6F9B55BAC1F9A8EE3AB10AAE432C251B34D61B',
    pwdsalt  = '2244BCCE325ACCED96340971C31F872F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflfaensha';

UPDATE communion.user
SET password = '8882A39F0341B77B619419F74DFD01D9E276621703B7755DC8EE8C766D4ADF7F',
    pwdsalt  = '3EE062215E6449BCE8A636A1ECD0BB21',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflfangtai';

UPDATE communion.user
SET password = 'B6CB69A2E1EB3752B0B7E699B66D006F07E598DCF9E66D79C580220E85EF08EB',
    pwdsalt  = '5D08B7101DFC5E9BA718AE44829C82E3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflshuxiangmendi';

UPDATE communion.user
SET password = 'AC46181F11DA53C9A2664E7BD4B36CD5B9C49959570E39CB5766B42F66729390',
    pwdsalt  = '2F9BFECE27F6F1CFFA5D5B3243ABEECB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahfloushennuo';

UPDATE communion.user
SET password = 'BC79B582E2EC40466702C8AC6A50CF2CEFA028A104652EEBACC32177EFC6938E',
    pwdsalt  = 'DC9B834ABCA4273CAE69BDE9AB42A85C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflmakeboluo';

UPDATE communion.user
SET password = 'BC6FACF7542A71F6CF7CFD242560D8C100B577419DA89506061448772C58C757',
    pwdsalt  = '6D489AF2DFB2D67F4DA1577A2A79C0BD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahfljianpai';

UPDATE communion.user
SET password = 'ECB5ECFDCCC0FCB4078325A9127A719598C59D07AFEE8F52BA73CD6B25E6B6E6',
    pwdsalt  = 'BCE3EC46A9A5121F8E908E1BE055C90C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflpaikesen';

UPDATE communion.user
SET password = 'EF157BC33844981EFD17FB06AD4984DF9F99BCDA07DF739CD7B175BFE6719520',
    pwdsalt  = 'D6C1B4706EC78AA1BE2C1CD62D66BB26',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflximenzikaiguan';

UPDATE communion.user
SET password = '32416EB069EE35A7704DC685245CBF44BD63236C7A4E8C9FB62331A37FD3D9AA',
    pwdsalt  = '47FB5EF85432FC80F6BA8B793771D504',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflkelaifu';

UPDATE communion.user
SET password = '3605C12D6ED9DF1B9F516F3D64D74CE805FF702A814F512DCDDF47A18C62A2B7',
    pwdsalt  = '553547B45E5E7ADC2D7DB54423988FA1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yijiataoyilangcizhuan';

UPDATE communion.user
SET password = 'EAC321BF087CBA5F0DB7DB67152F8D2CA72AA5EE9323EF16BD59E63C5087D266',
    pwdsalt  = 'D8B765A6CF076DAD77691921BCD37274',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yijiademinggemenchuang';

UPDATE communion.user
SET password = '915F02B7FE37E5148EC3A02A74DF738DC846C72C4969C66454D7AC23CCCFDC62',
    pwdsalt  = 'D22FD89F399AE6C85FD263AE1D6514CD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjshenghuojiadiban';

UPDATE communion.user
SET password = 'AA7954CFE036A9268529BAAC3517CD3C7602C254205824FAE0CE9FB3149C8860',
    pwdsalt  = '76BD8B7A3472E2A78870661D5C14DB10',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjleyashuicao';

UPDATE communion.user
SET password = 'B914D9EC4F7D0F569DFDA3A856C7B71DEDD62EA2E8A4317CE937CFBBD184DE03',
    pwdsalt  = '8FA70E0B7102FD9B6106017CF752BA4B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjshengxiangdiban';

UPDATE communion.user
SET password = '2900A0BA1684CE799B8720A40F6FC925122C68C8A0721ABFB8ADB82B1A6A2017',
    pwdsalt  = 'D297495BC92A78F749528CCB27BC9725',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjjinyitaocizhuan';

UPDATE communion.user
SET password = 'EEC382FA5F363252AA85D32667F87C593DF55977AF5E6EA894607E6D817403B9',
    pwdsalt  = 'D6FB7D70FCD932C608BD6EBC42EFDC5D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjlaobandianqi';

UPDATE communion.user
SET password = 'AB8221CE263C91D9C73EED306C13D5622E41FA5463956033108517FBA79A7F67',
    pwdsalt  = 'D060D1878037407512C870EBD097E2AC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjdongpengcizhuan';

UPDATE communion.user
SET password = '210F0801820A535049997EC0A0A971C7E591250A0CC4F5B938D8A8CBD6C67467',
    pwdsalt  = '8BC14DB66ECDD477707FE205EB8C4190',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjzhanzhitianhuamumen';

UPDATE communion.user
SET password = 'D45D778E7A5150B55F782612450E60FCA071C3A0FCD584CD3104B187F3CE7C01',
    pwdsalt  = 'D6681CD1D3E2CF8E2ED8F6607EF133CA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjmakeboluocizhuan';

UPDATE communion.user
SET password = '0A2EFF5B4F3370ED25AA7F76D30CD382FC09098FBBD473C0E5A158EC94952152',
    pwdsalt  = '97965EF8889E9F2C8739BFC0FB296574',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjmashayuping';

UPDATE communion.user
SET password = '9FCFB3230C1CCFFEFECF993BF78B64DDF1DFE42D2ED9DBD2B99645EB3F51599A',
    pwdsalt  = '253B52EE913517FD002BC9927E3E9BD0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjhuadidianqi';

UPDATE communion.user
SET password = '7142038D6FA2316D335602EFE89F9BB91C49D2F81028EF6BBC28E832802B1E57',
    pwdsalt  = 'A806883EA47E51F8EAC5A06A832E6C53',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjmengnalishacizhuan';

UPDATE communion.user
SET password = '7EBD07F3C818B5148FA54FE86875AB1A4468F4735D8CC73282DFECDC1BC92D11',
    pwdsalt  = '72445E3B86FACF4DBF103588403D48EA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjnuobeiercizhuan';

UPDATE communion.user
SET password = '04021D98DD4B507CEBC5E3D82531410E30E68CD32A4D97DDC4C5CF4B574EA8F7',
    pwdsalt  = '13D4824658CA99F291541DA3CA67D78F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'haerbinfangtaidianqi';

UPDATE communion.user
SET password = '01E798F19290B3DD244E72CDF521007DDA79C568F5128F8B7A83B4FDC768CD5E',
    pwdsalt  = 'AECFE7CC37D6C8F87371FE443B4B82F1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflxincikejimeifeng';

UPDATE communion.user
SET password = '55A4ADE533559A7FD26380879C0A6B3805F46786A9CEB15DC6D28F687C4F3A23',
    pwdsalt  = '16BEDB6A160EA9E51DD53DD5C9F412BA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfldongzhizhongyangkongtiao';

UPDATE communion.user
SET password = '1CA945F0E377017AF51A77A6D63EBDB7D16402FCF1C9566D338E8DFF141D6591',
    pwdsalt  = '846B0656BDFB5BDD43B1E6E34BD9043C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfllgkongtiao';

UPDATE communion.user
SET password = '5AFB1EBDD3FE2AE2CEE354D6D343D3A4297133DC6DE24BCCC2D84CFFD6B3F244',
    pwdsalt  = '7645A305221BB241B6C7099CF2B3216C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflmeididianqi';

UPDATE communion.user
SET password = '1B9FE3D16C9586340D4617ADEFB4857823009EDCE241FA58A793B2A72FB90CC9',
    pwdsalt  = 'ABD7BFC30C0261253C5931659D543CB1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfllinneireshuiqi';

UPDATE communion.user
SET password = '421E80B0FB834F67D01CEB5A59D1852354B3EF37EC3A25BC2C8B3FD5808029F2',
    pwdsalt  = 'C6E767883270758CD97E5D25088C1182',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflchangjingludiban';

UPDATE communion.user
SET password = '6CB9B7AC81E999EA489A9E4E52AFF9DAE120F308959C7F00B1304C08C38D4AD3',
    pwdsalt  = '4F4B5E89889A8ABBF9705CBA7D7F1E80',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflshimisireshuiqi';

UPDATE communion.user
SET password = '605D4D94EA1358AD218AF820C385245E56FDB3B9C553EC27FB2E83DA0586B990',
    pwdsalt  = '2CA62697624103CE9331F77C36E2119C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflxikejijianmen';

UPDATE communion.user
SET password = '620BDD58E50074AD6344B6C809DFCD15674B68D5496FB28CA70A2D6EF61CF5CB',
    pwdsalt  = '8B516EC7B01696465C292EA530EDA22D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflmengnalishacizhuan';

UPDATE communion.user
SET password = '8E0EBAF34BBFCD7651EF9C0B2B402CFCD1E2733A3E9362C2F7F0452AFD61C903',
    pwdsalt  = '0A38A65325A99CDA77A7079F61B8081B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflmakeboluocizhuan';

UPDATE communion.user
SET password = '51CF5A4622EAB634E59096015DA255A7CF4B47E274CE4FA68AC615E468D2ED8F',
    pwdsalt  = '50F06792EF350A31864DBEC776B5A6FA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflruishilusendiban';

UPDATE communion.user
SET password = '8EE43ECA508E8728E4FD3C363308FD45D6DB68EE30D827B73A000E95DBD85796',
    pwdsalt  = '3B1537CE033587033BB5B1D547436432',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflhaichuangruanzhuang';

UPDATE communion.user
SET password = 'C277E59A7A8F67BAF47D6ADDF7BCC31CECA99A7E12349B64C1E1EA0CF1F710EC',
    pwdsalt  = '566C7CD6422BF58F663093513BC9CF14',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfllaobandianqi';

UPDATE communion.user
SET password = 'EC7A968DE1805E32DA20FCF6BE1BF613C007E981A808652C5D2792B94240C7F6',
    pwdsalt  = '450E727BF88E2F8CB9D84A4C4F3EBA66',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfldatongsanreqi';

UPDATE communion.user
SET password = 'BC1E0E79455FAE5B3CED8514D2BD219D29AFCCA1FC417B843FB5988E86BA2561',
    pwdsalt  = '222847ABEC855974921A85D556CE52C9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflaopudiaoding';

UPDATE communion.user
SET password = 'F78BFD61FCC1705D0CEBBDE272C4EFD577543FDB1F5F6057C7C2DE5C18238F5C',
    pwdsalt  = '92C92BE3076CB56B480C37CD12E9D68A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfltatamumen';

UPDATE communion.user
SET password = '301DF0C11AF7A151D306B3192DC5B40BA105B0FCB2B1CC51118A9655496801FE',
    pwdsalt  = '25CB89767CD87DF59794271F325E7889',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjjiumuweiyu';

UPDATE communion.user
SET password = '28D31C8870672A40C02F0335C5AEABABED437B0FFC3BF7EEE90B6BDECCC11493',
    pwdsalt  = '1AA383B7B0A86C1C434EA7FFE7413E56',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflwanjiajixiang';

UPDATE communion.user
SET password = '0959A41F937A639B1A77725F8B577657FF22712881A05C6944F32F838B374FA9',
    pwdsalt  = '67209886BED6DA0EF656B7E5B4EAAA6A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflljwy';

UPDATE communion.user
SET password = '151CB9BBE1FECF4270FD124FD07359C9F93E7F1E33B7DC26FCAAB0043ED6B3A1',
    pwdsalt  = 'F83505DD1D6BA3F976167681D5BBAE14',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnflsuofeiyayigui';

UPDATE communion.user
SET password = 'C9556CDD5CB24ACA74E0FB3B144EB78A8A48E11B6428E64FAC7BD6A76360E60D',
    pwdsalt  = 'C85C953884CACF2E153170C8C6CABF6A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfllaobandianqi';

UPDATE communion.user
SET password = '29A4E4AB103CCE4EC03F7BCB2AE45F82239389153731E559123651156C83321B',
    pwdsalt  = '220133EEBCB6874198F46447DD2B9D5B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflfangtaidianqi';

UPDATE communion.user
SET password = 'DF328D816828A5864FE8EC46C396AB22B6DDCA42E2D6ABACBFE01768766601D9',
    pwdsalt  = '6B62ACAE8D71A7312608FA43C67D48EB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflguanzhucizhuan';

UPDATE communion.user
SET password = '251C5989FAAF6038C361226754801B2734BA2F59CE8751666FA5025897976C15',
    pwdsalt  = 'FC7757EE1A460F3D64F551012C81F8A3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflmakeboluocizhuan';

UPDATE communion.user
SET password = '2A65B72724DD4F4416C249C31C21FFFCB263FF2425277C051890B07177372265',
    pwdsalt  = 'DD881D149EE163FC1BD375E87530287E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfldongpengcizhuan';

UPDATE communion.user
SET password = '96374DEC9B3F6E1FD61D1B75832F3A68E037FD94DC36289C021FD955A5323D41',
    pwdsalt  = '2186D50806C7374990B73F7FED97EFA0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflyoubangdiaoding';

UPDATE communion.user
SET password = '0197F9909B2DD5B6EEC8F63ED16F77BFA6554193CC09905B4BDFED62C26CFD9D',
    pwdsalt  = '10BFC16483335C9670696DDA2EF671B1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfldedunanquanmen';

UPDATE communion.user
SET password = 'DF7F903D386468A0C0226E86B029E8ADD314194E2A8010BEB6E9EAFBE8A80191',
    pwdsalt  = '3D61F8E81802DC5A2169CEB5FEAF634B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflsongxiakaiguan';

UPDATE communion.user
SET password = '63D62C42E24A06E58F0C6617BDB87305C5A78260A36BAC1D8163ECE1845F0886',
    pwdsalt  = '9C19636B671D4E7A5C47D8CBFF325EFA',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflmengtianmumen';

UPDATE communion.user
SET password = '592C3A34A8EF584C79B47D9E05A252A3C92882C94E3ED60B412E8EC64746B7F1',
    pwdsalt  = '96DF86B0493A7BCE270F879A1465B721',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfltatamumen';

UPDATE communion.user
SET password = '8DAC647202309F0EFAE8A202F53BE7D3A47F55A2621C188CE7D834D56DE87196',
    pwdsalt  = '9135F90EE7E11F3F3718FE3DF5C4B677',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfloupaijiaju';

UPDATE communion.user
SET password = '157D230A3230205E2E1C8F8DE91261BAB5D197DF3FBF7256217BFAF6E9201832',
    pwdsalt  = 'E87E6D85284F99ECF810EE65D015546E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflzhibangjiaju';

UPDATE communion.user
SET password = '53F6126962CA3F192F0BBC38C4255EE0E6C9F16F6EFE8A8475B5581862D8F309',
    pwdsalt  = '1EE3FB82B1320EEFA6716D3E20D771AC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflaopudiaoding';

UPDATE communion.user
SET password = 'F4ADC020B14FF003823FD2F9C4997C096A0ACD103791F174630E0400164D19A9',
    pwdsalt  = 'A5D8E103BBED0F8CDEBB57AE5C4A9481',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'enlinchuangyiwanjia';

UPDATE communion.user
SET password = '585E4167D0A5A7656E94DCBB5B19EA97B44E2D4C9CE2E3A3463FD874AB394C9F',
    pwdsalt  = '3858AF3A4489ED5E59489B07E7375D0B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflyncz';

UPDATE communion.user
SET password = '4B1A95DDF4ADCDFA27DCD508F3E0809354B5AFF412F44FEC3A917F9A4808818C',
    pwdsalt  = '65ABAD4088DBCDF3C698714B9891AD29',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflrilikongtiao';

UPDATE communion.user
SET password = '285D7C34F7A5893E9B7C1FB07FE41F852A97B6B6E4881779667B57664554F5BE',
    pwdsalt  = 'C48AA026EFAA559F2E8FC5BDF8B299B3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflshengxiangdiban';

UPDATE communion.user
SET password = '39796B91DC18AF70E10F9912D31FCEA68278DE04EB830932FB62379940CF0B90',
    pwdsalt  = '8752A4E7DCF1BDCB17CBDFC98331F3DD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflrunfengshicai';

UPDATE communion.user
SET password = 'D54E571C25645D8AADB32285BD49A3138D001779000AE031ACDF584DA21AA1DA',
    pwdsalt  = '20B76DDD17B3974AF15F04E3EF440720',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asaltatamumen';

UPDATE communion.user
SET password = '3BD42A621BEE36AF72C098EF8E4E7EFF86B43E2E52DC9F047B399A692F44AC11',
    pwdsalt  = 'F55E934076451539911FC04C2D501FFC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asalshenghuojiadiban';

UPDATE communion.user
SET password = '61D72E76E7BD66F42BE8287E9835A28F8EC66D1CCADE171C12EA182B399773B6',
    pwdsalt  = '9053F74BA86724D4914EE3C95B3F0661',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asalshengxiangdiban';

UPDATE communion.user
SET password = '882A21BC3F96D5556C16D17F1AAB141D0A18459F77F9661AC589917A7188D675',
    pwdsalt  = '9D8B9756573FC91FC16544A71ECE500D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asalmengnalishacizhuan';

UPDATE communion.user
SET password = 'BAB2568E625483488C6BEEF6FA83EA0CA28A77DCA93B6F10E23AC8F120F2FF9A',
    pwdsalt  = 'AE6F72BE2484E122D33C470D25DBEB8A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asalzhenglinchugui';

UPDATE communion.user
SET password = '6BC07420F28D1E9DB67499AFCC5763A7E5F8F861FBB87B183524B78652DF2EB6',
    pwdsalt  = '9BB0583DA88CDE4A363AE8B9E43CD4FD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asalhengjieweiyu';

UPDATE communion.user
SET password = '3C1950953F9DEE3BB4AD1067CFC7398F95BF4CCD7E82056696E3DB4CB1A5090E',
    pwdsalt  = '6C89EF22CA7A29E7B6564F84374FF3A0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflfangtaidianqi';

UPDATE communion.user
SET password = '8DDD47C8F382B212300CFDD5A3AA05AE6CBDF3381E2A56605A8E0CE8EBC64E6A',
    pwdsalt  = '3DBF3162FC1F1D68EDBFF7FD119B2576',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflfeilingeerdiban';

UPDATE communion.user
SET password = 'C1884B8EBABC078751AE4910A97B11DD0504A5A6ADF402A074F8F596C15CFF0E',
    pwdsalt  = 'DAEBC648A257BD60B17B8A3092735B6C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflanhuaweiyu';

UPDATE communion.user
SET password = '4D01E6D8ADB73628B2B8E1D975BCA93DB98C77CED7E7D87EDFF8F2BFA73871D9',
    pwdsalt  = 'C3AA61251817A70D3EB2A61B90B19D98',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflsongxiadengju';

UPDATE communion.user
SET password = '4A06D3B963C7B36E046A3BEA57A9DAD29519DEF10C79D242EB33D5520C896998',
    pwdsalt  = '60D5111C30C5F31CDE5FB07C0E24E539',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafljianpaiweiyu';

UPDATE communion.user
SET password = 'A11054BA9CD3EF96B2F282EE311B0A029013D1C4A5C68B551346AB3DE9D74DF5',
    pwdsalt  = '7E38F37498367D4E7B7CCFEF4ADAA25D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflanjierjingshuiqi';

UPDATE communion.user
SET password = '8CEAEE30DA6007301D55415A40E5533D10335033D26D83CA0F6691822E84C655',
    pwdsalt  = '43D2F209E9F40D9BF5B25BF9E3E56B82',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflshimisireshuiqi';

UPDATE communion.user
SET password = '7084D0FC6FC213EF84508706E3A9E0DE19A4E662321DFC0C795A605B486AD033',
    pwdsalt  = 'B1C564291B6E5D4AC3CCCC975F4BDA46',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflmakeboluocizhuan';

UPDATE communion.user
SET password = '51BF0B31176BF0B0ED0D00E0312E3852175928886B4C2FB611F4E3BDCF495920',
    pwdsalt  = 'EC63671F4B93DDA9D8A37D1225857332',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflzhibangchugui';

UPDATE communion.user
SET password = '1DD1B3F3E0C8E4B96D7EDD22E441A3447CDF62CBBDF15007DB9136E8CA90E857',
    pwdsalt  = 'FF3C4BAB0BB2F4436D444976DB719518',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflfashilongdiaoding';

UPDATE communion.user
SET password = 'D9559AECC25301B31CAEDBA2545B76BB4E1F34114ECE45ACB95A429C6A157D1A',
    pwdsalt  = '334D6E26A86A44A804AD35FF931B2FE1',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflkemudianqi';

UPDATE communion.user
SET password = '5A869EB7C79DD71A34D43C9BA260A430D97920EF281582D4B32896A8094B447A',
    pwdsalt  = '08793A63C90118D5139325449CC3904D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whfltaotaoanquanmen';

UPDATE communion.user
SET password = '1F8A49D6281BE96170DFD5C5EF68C05AD83FD984CE1DA761449B49DD89A12137',
    pwdsalt  = 'FFD2BD640042B3A0E6BD5C27098EF469',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjdifannilamen';

UPDATE communion.user
SET password = '17BB0BDD932149A050D7BD620DA75C697622D662D8DBD6CC09F7ADA01A80AC2B',
    pwdsalt  = 'E662A1E62184F39F068806A3D482F852',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cqflshinaidekaiguanchazuo';

UPDATE communion.user
SET password = '865E21D39B175B3299379807077631C91A4008F4192E37F0A4C0EFFF39654DC5',
    pwdsalt  = '7915C0DBAC2DBF9EE67191A05E4AA684',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflanxianghejinmen';

UPDATE communion.user
SET password = '45A4873BD3E3F8EFC6AD3D41BDC70765221C81A3AC1777D03683F876CB4BA384',
    pwdsalt  = '2AD3CA5943FCA405CF73826F0314FBD2',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asaltianlishicai';

UPDATE communion.user
SET password = 'B71028730614C00CA131315201ABC35924A6EDA7027CE3B05E2EF2E80DD84440',
    pwdsalt  = '2324F86498C7AE8426BDFAD448F3F4EE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflligaomenchuang';

UPDATE communion.user
SET password = '0CB0601DF7EF84E396808CA59FC6AE0D70B39F32617E1083185D002A7AD488C4',
    pwdsalt  = '08BB6D53405ECDAF834782459E5306D6',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whflhuangpaimenchuang';

UPDATE communion.user
SET password = '4449BFF682017D88CFF2386E0247F3F42B44616A7F87B8067CA208D7ACE62286',
    pwdsalt  = '4D031A3DCEA52913E8682601ACAFA629',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'eljiumuweiyu';

UPDATE communion.user
SET password = '7223DAA7EDCA807AD3A28FECE38264C2A69273D417A2492EFD5892C907B08BB1',
    pwdsalt  = '88CECE68D752858545DEA04087077090',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflhengjieweiyu';

UPDATE communion.user
SET password = '4D57EA87E78B7FCE68ACB9FAFA9FA0D4EBB361549D24E78CB68F2ECE6B67A701',
    pwdsalt  = '12E2B995910D10C9B73AD568E5FF9EAC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'eldongpengcizhuan';

UPDATE communion.user
SET password = 'FEB82024E16E0577B6A5C12BDBFA7876412DF0C0958B2C91A762A8E22F4FF886',
    pwdsalt  = '99B556D7CE4F7EDBC92973032F029CAF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflfashidunmenchuang';

UPDATE communion.user
SET password = '288D898E53D835255FA0BE4F248F83FBA1E65EB595CDD286FA32C1D2DDD2CE66',
    pwdsalt  = '7FEAF27CB5B3C7B1581DA99FF87B72E9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflshinuoyixiyigui';

UPDATE communion.user
SET password = '1BC06694B85AC58C5A79F1892FBDD52B08DCFB2246C66F14FF718DAB305B37A1',
    pwdsalt  = '2E02C9B08D3195C174E31523CF79B70B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'enlinchangchengcizhuan';

UPDATE communion.user
SET password = 'AE70DA0735B66F0B75A6790A934BD806C585361AF8A2AF7A27BC2BE719CF16A2',
    pwdsalt  = 'FFB2FDDFB3C588C83824A7A40A3C53E4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflhaolaikeyigui';

UPDATE communion.user
SET password = '485AB910283D098C0332852E2848CE90409E830A9341BB6F16BF2E98AB0AEFC4',
    pwdsalt  = 'E8B0DBB7A31DE753F59D7F4A43C89736',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflzhuzhoushiye';

UPDATE communion.user
SET password = '0A5D488574A58EF09283E39DC985023971D4661BC178DE9F43889EA5683E5D63',
    pwdsalt  = 'ED2CC3A96AC074CCA8A2012196B79313',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflmengtianmuzuo';

UPDATE communion.user
SET password = '958479B967EAB65879C25C3BB1C53B592274B47ED15E7CE4000AD40E26A2702C',
    pwdsalt  = 'E48194C75C53F0177839380CD1C3DD30',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syfllangjingweiyu';

UPDATE communion.user
SET password = '2E7117C972A6F87D59448268534B94348E36C7D335B504473B235CE17AEAC44E',
    pwdsalt  = '06CB41C65844467C62AED05DA29477F6',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafldongzhikongtiao';

UPDATE communion.user
SET password = 'FF3E4E3E28E96BD79BD63C1D0FFA87F0C12340EC332F2FB95F32F995F0F5165D',
    pwdsalt  = '54936F94A90A055B0DE2CBE5BA634411',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflhaierzonhedianqi';

UPDATE communion.user
SET password = '1F0DBCE05E935FAE39DB451CF9C40F1B1D3C33D451EE4DEA26D847B1F1A0C68D',
    pwdsalt  = '6CDC57E42BE280BF85DB968679791F5C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'lnfloushennuocizhuan';

UPDATE communion.user
SET password = 'AEA069E4D579315FFF616CB811AD96F6A6BDFCDA7AE70B3C139D20038605C44F',
    pwdsalt  = '996769A9FD7FA6388B9024D2F27F7BE5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whyjyblangjingweiyu';

UPDATE communion.user
SET password = 'F54ED77C52499C6E7BE61E3B04A4CF1F665BF276D1AA0912A2800A1A03E129B6',
    pwdsalt  = 'EC471EC65F5CE436DEABC4193373FD40',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yijialangjingweiyu';

UPDATE communion.user
SET password = 'B3009AB516FA48C869CFE691DB0B31C3FF31A43ABD2AA9D79B954735A319F3D3',
    pwdsalt  = '791513442AFC0A1C62FA4AA6B4213259',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflxinjintailishi';

UPDATE communion.user
SET password = '32A19A77AD7248662B27E479EFA4C5C489F0DC46233AE1CA5F33677245905A01',
    pwdsalt  = '4D92196612E26B333436F69C10045632',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfljiumuweiyu';

UPDATE communion.user
SET password = 'FD5D622D4E01BF39E3B7E166B8C1D9523B2C7A02017C0C7183E4034C5EA53F8E',
    pwdsalt  = '3F5317A324E10DAF34D0B07D5F9DA5E7',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflqinyuanjingshui';

UPDATE communion.user
SET password = '7D5B353AEBB10777F04A406A73808506F78FBB13FA1E5BCCC619A93096353A43',
    pwdsalt  = '41AC26A3736DD461336D514F1BF230E9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whflwuliwuwaianquanmen';

UPDATE communion.user
SET password = 'DF74621D37E7EBC8DEE48A9E2D086BA010AE3B3BEFEDFD6233EAA9578714B053',
    pwdsalt  = '352C79E5468E46C56D5CD92E2AB60FF4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflyashijusheshi';

UPDATE communion.user
SET password = '26375B4C00EC505229CE89D355CE408C2D70026A71A5A4F3AB2C3CAC0850DE88',
    pwdsalt  = 'A85F70561C1510718207D0283C07A599',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjruihaodire';

UPDATE communion.user
SET password = '3675C33ED634D33941E7C81B1F05999D71E9132F0A265B9170A3836429B58ABF',
    pwdsalt  = '6BB5633B24527618D139244C4DE9B124',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfljianyicizhuan';

UPDATE communion.user
SET password = '382E402B3D12A137531C29AF978E0DE8D2EDB053B857720DC7DD245DA1C4B524',
    pwdsalt  = '6DDAA6C03D2FE356FACC07C441D2F523',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'whflzhilingmenchuang';

UPDATE communion.user
SET password = '033ED51965FFDF8B77F61CCC71E5D6DA1351480E96D1447AD6F4E38F40A4FCFA',
    pwdsalt  = '7286B3155F4E5CF681BF25319B07AC07',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfllvmizhinengjiaju';

UPDATE communion.user
SET password = '30FC3D1C0038ABCF6E1718F0C3A929389DC603A7C3A8929BEA4045617D1991F0',
    pwdsalt  = '01A2998107CF5BABFDB5299BD104B15B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflyipaiaimashicizhuan';

UPDATE communion.user
SET password = 'EFE64F5A8688B46BA502561EB2B8E501BD9521F6EA05FA201EF81B5F688B2826',
    pwdsalt  = 'FB2B62D44BD96C3C2CC143D0A86FE724',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflanjierjingshui';

UPDATE communion.user
SET password = 'D5B40899A03812C85DBB5502BB0A5396E66659182A1A8737A0587F3760DE4401',
    pwdsalt  = 'ABC27230993712ED3A3F7036DF3C2258',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfljiumuweiyu';

UPDATE communion.user
SET password = 'C4177D99E7BE4468E1447536A35F5A2B74958D645F56D60D49308C6740EA39B3',
    pwdsalt  = '0CF46956B9DEB74EE442194248D861C0',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflsonxiadianqi';

UPDATE communion.user
SET password = '7F4FCE40AC9F1679312F49CE4484A3572C08F3FD3458D47E9D25AA035FF2414A',
    pwdsalt  = '338C276E6894A554739DF420DA7FB76F',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflxinxinhaijialanweiyu';

UPDATE communion.user
SET password = 'BAF674A254D61E9E29C9F38AAA5A9419AFC487401744EF77593983508694914E',
    pwdsalt  = '8F70EF64730A8298F8A246A1BB09C8CC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'yjjindunweiyu';

UPDATE communion.user
SET password = '3050EC14A344A4FE7CAD3BC4549784F7A0D04FFB1F998688CB8ED9CBC92AD3F6',
    pwdsalt  = 'FC4B0CC8D34CD2DAB27553A6D8F1DB92',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflhaixinzhongyangkongtiao';

UPDATE communion.user
SET password = '6CBCEF95C5E9055FB9D44A4B3D6DDF7CDBCEA7AB2619546CCCD95A583362E2DA',
    pwdsalt  = '15A2502DAE26E5B6C0DDE193EFAB3F9D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfljindunweiyu';

UPDATE communion.user
SET password = 'C9336560FC1FA16F02F49A399D5A7A824DC2DE763921C87F9926A7B4B6D7F8C2',
    pwdsalt  = '3422F34859B93B09063C8C1CDB6E445C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflhongbaoshiruanzhuang';

UPDATE communion.user
SET password = '7D00D95173787ACFD0CE0D999940F1B39A64612FE048F29B82C07E55D076142F',
    pwdsalt  = '970006C9C465EBFC23AABFE07A02A3B4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'aebfldongpengcizhuan';

UPDATE communion.user
SET password = '7F22C816A655E831AFF84A52767CBDEA1DC996478BD6EECFFBC2DACC77FE8EF7',
    pwdsalt  = 'C61EBC7A76FCD215DF10D38455915AA9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syelaopudiaodeng';

UPDATE communion.user
SET password = 'EC2D48159FACFD46E78BEBA54A0AB8C90BEEB1FEB1E077131CDF0D451DBE3841',
    pwdsalt  = '65FFBBDD4F6BFACE0521E6D0638AC09B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflfaenshaweiyu';

UPDATE communion.user
SET password = 'BA0C53CFA78E07844951F2072BA03282B66C449B30C0363EEADB187E9840F6E6',
    pwdsalt  = '55E223D66BB3E7316BCD3C480723E30D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflfuxuanmenchuang';

UPDATE communion.user
SET password = '79B46750C36E4E0F11FAEC9D234107940DAA30EAFB4B2A8C475F259A3FFC44FF',
    pwdsalt  = '7AC32D7A59FFEAAEFC94F0180E3255D4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syelfashilongdiaoding';

UPDATE communion.user
SET password = 'A1555022E6A57C7EC664E097D4B306AC2A92A60EC9DD9D6919E3D320A9554F6D',
    pwdsalt  = 'A606F079176508FEA7CDC0A8D5B2DDA5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafloushennuocizhuan';

UPDATE communion.user
SET password = '58821C4F14B4C573CC1E1C549D8BED4D46AAFB6556C4AE34E1B6AC521E22CF86',
    pwdsalt  = 'ED8AC60E877B90CEE53BCC4A1C04E266',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflshunhuicizhuan';

UPDATE communion.user
SET password = '9C44519FA01C8DA809150A82BD7C0398C8C16ACE7D60A12FAB03FB4A3F074BE3',
    pwdsalt  = '1C712BAB2CEE5896678AFC34FD0B7186',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebfloushennuocizhuan';

UPDATE communion.user
SET password = '39C7D7FECC792F39F8FFA1399C97C397081186C32D1E93E0A193A7148F4F73A2',
    pwdsalt  = '89D12DA0DF39AABDB3DC50E3F0C7CBD4',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syyjoushennuocizhuan';

UPDATE communion.user
SET password = '96636500371393EEDE047F03E31CF9A7ACBF2FE6939177961FE841918B22D315',
    pwdsalt  = 'DFB3F51E5D0ECE97A92228B01B4B9860',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflhaierkasadidianqi';

UPDATE communion.user
SET password = '006E494D914AEA7349F333A10EBFE682A4F6733D84AFB0CB4E7EF52A605A9825',
    pwdsalt  = 'BF79263C2AAE589D865A43A96C4180E5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ahflkelinmeifeng';

UPDATE communion.user
SET password = 'FED64A1D406BDFA4339DFA796944A24B0E41C274F623D70D893C0CF047D48A9A',
    pwdsalt  = '91D0A7B87CBEB30D878974846A4170F8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asalfashilondiaoding';

UPDATE communion.user
SET password = 'D7C69CC73524BCA280394FC3824E23E9426DF01A2114D88AA6358F145ABB20EA',
    pwdsalt  = 'E9EB30845A12A070785860473BB8C891',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflweinengnuanqi';

UPDATE communion.user
SET password = '6E66471EA20DDF6B2C9E81EDFFD477C157D6A3E4FA83F204FA646D9564FCA087',
    pwdsalt  = '713DBBFA13E630DA07917E2F2132178C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'asaldifanniyimen';

UPDATE communion.user
SET password = '2E9775F5B12FF3DBFC4B8A816C1C12042086C83AEC92ED58827C86F5DC623508',
    pwdsalt  = '9913FDEEE920193E03226DEEE3BC8DA2',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflsasuoluosheshi';

UPDATE communion.user
SET password = '9733EA01BBA0B1AF3BE219D176116FBE5E3BCBED6E18478742C34CEEB0DA3358',
    pwdsalt  = '45E8987CB5B88D77635EC4A047ABC722',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syyjsuofeiyadingzhi';

UPDATE communion.user
SET password = '424C692B3AE99BC05FF35642D402C8DE382EFBED1638A668E42F21381A84A8F8',
    pwdsalt  = 'D4215A0FDDFD8CFF5FA3578599BDD70B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'eljingdianjiaoxian';

UPDATE communion.user
SET password = 'B1E2469763072DFE52B2C78EDFCF20255D3EF232E80828593B4776376C1D5474',
    pwdsalt  = 'B6770F2A4A5AAA7D2C6764EDAD344126',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'eloushennuocizhuan';

UPDATE communion.user
SET password = '82455564DB45945D5EC603C9A14B4D574DB0B039F16F84CC73A1B8489663072E',
    pwdsalt  = '8B261957AF1F370FCDD848289490716E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xafldongpengzhengzhuangweiyu';

UPDATE communion.user
SET password = '6EED5D9B2D844FC555151646A425CBC97D1BD1013E257E93BE29B9F0793A82B9',
    pwdsalt  = '2C6D307821D5FE69D8A7B7490873C3B9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xhebfljianpaiweiyu';

UPDATE communion.user
SET password = '6FDE19005877AD495AFA329336F22FF7EDF98AD433A9E6379B24B9578CD963B9',
    pwdsalt  = 'C34154987F16B949BB4867FEA06009DB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflxinqianshuitingwujin';

UPDATE communion.user
SET password = 'E84730A10D4D7246A6FC4D17C09CA0710B4D78167763CD453EBB204028E6BB05',
    pwdsalt  = 'E3415287C9427BE2634263D559F2D5BB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflzhilingmenchuang';

UPDATE communion.user
SET password = 'D87C588A6D7269E2E9FEFB74244087E9DC8FB8010679F0AC26841110D3F946D3',
    pwdsalt  = '911EE267EEDD3C5494E6ACA65181A399',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfljiuyangdiban';

UPDATE communion.user
SET password = '0E342BED3E58ED74DBCFD9406BE70CD45CDFD8DB76C175A67A1AD29335426AA3',
    pwdsalt  = '16562352269A474FC26703FAD5F47630',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elshinaidekaiguan';

UPDATE communion.user
SET password = 'BE02A18A4DEC04FDCF006CE0D78D965CD80031349103D818A1FDD8E7C91B7AA5',
    pwdsalt  = '6BE766C7AA9FC83FD0F82BCC6FDA7A2D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflzhibangquanwudingzhi';

UPDATE communion.user
SET password = 'D11A3DF91791DBD5485EC7BE8D11BACEF2657FDEB4F430FAC58934C673556797',
    pwdsalt  = 'CFEEA3C10F22019A42F3F998EF74DF48',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyfloushennuocizhuan';

UPDATE communion.user
SET password = 'F2C695F1875E71384C9BC70CBEA8C1A4D28EC02B29A04684940B663E8DE86621',
    pwdsalt  = '51920E503BC46F0B5F7697829153F6BD',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflmakeboluocizhuan';

UPDATE communion.user
SET password = 'A861707F79264500EAF50AC5BA47C78BAF062495664D43806CA82BB97FB9CE9F',
    pwdsalt  = 'D5A54D6F9C837FB02D86B96E3A7FB936',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflcolmodianqi';

UPDATE communion.user
SET password = 'F4850FA5AD004E76F3DFB5442910A2AA6FA5F452B4A56FF215AACA4991947F40',
    pwdsalt  = '9AC19CA687615BB86512C9C3193CEB1C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflfashilondiaoding';

UPDATE communion.user
SET password = '6630BFADB15AF67808E81A54C8DBA49E15913030CACCFF55A26622E6E2D944E6',
    pwdsalt  = '405B093CAA1C5DAFF7EF55BDCEC22B73',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflshimisireshuiqi';

UPDATE communion.user
SET password = 'D7C7972A98E52372C288E9F47C36554046C0EA40B3746274D1FF40143AE22391',
    pwdsalt  = '01E83503295C3363A6EF2CA4BE3EF912',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyfloufulaimenchuang';

UPDATE communion.user
SET password = '789FCD65BE4B21B95E1058BEAD8A2103A946D5B313A7DFA8F3865B518BDCC9EE',
    pwdsalt  = 'BA69CD22968E1667430F7C66E54A0BEF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflaopudiaoding';

UPDATE communion.user
SET password = 'D71935AC6A10ACDD59E14AD14CCDC0779B5CE4EDC6601C07FCFFDE6A279957A1',
    pwdsalt  = '1339F7B954A948DA64090D8F05382E08',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflyashilanruanzhuang';

UPDATE communion.user
SET password = '1E5BC3EC7754DA30BBD8FAAF168F50C8159A59ADD57187A824D9CCE8126B2828',
    pwdsalt  = 'B2263FFDAB363886812E492D6BAABA85',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflanjierjingshuiqi';

UPDATE communion.user
SET password = 'B9885EC7FF9B953505901F936587021DC3A50C3CCA47E4CD5611998F25AD519D',
    pwdsalt  = '624258C3160E52148EE30F29F76141E5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyfljiumuweiyu';

UPDATE communion.user
SET password = '9056E644393A3B3B33D643AFEA7F31C1E4485E6BC553044EC1A98CB50563B1ED',
    pwdsalt  = '4FE8457FE18252C2D3E38E9C29A0398A',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflqinyuanjingshuiqi';

UPDATE communion.user
SET password = 'E521E1FA59005FC1B27172BA317EE9D96B35655BFFCDF4631A01A7A271842C5F',
    pwdsalt  = 'D3F35FCE94C09EC99BC8CB1E58D7EBC5',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflshengxiangdiban';

UPDATE communion.user
SET password = 'F67ADF381CD934F7B271E53FC65018B7A9055E41F53D1EB8479DAC45B51DEE47',
    pwdsalt  = 'E85024B5BFA4E949382D31D411FA13AE',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflrilizhongyangkongtiao';

UPDATE communion.user
SET password = '44341822CD1E9E0A97C5877AF83231727CE2FEF97582BA697BD9AB23443F971F',
    pwdsalt  = 'B59C47F1BDB7D9C389017F599F93C129',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyfllaobandianqi';

UPDATE communion.user
SET password = '399BE7EEEB6A8735172ECF6DBC3E6DC9137D52282085F4D10617FA1EAFD94B86',
    pwdsalt  = '21F3B997784A7AF332BCB816B8E04EEC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hkflapdding';

UPDATE communion.user
SET password = '58D49A55D635E02301CE8123045E460CCDBFA8261FE53895FC930B9BEB2E85E0',
    pwdsalt  = '6E3AEA24BAF570ADB4D56187C7A12CDB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hkflanhuaweiyu';

UPDATE communion.user
SET password = '9557C8AB8F4730356DA3E74CB1D5210312C5AA9ADB723D8CA1ABD2A9E1ED0721',
    pwdsalt  = 'C850C0250E5E1C80905A14DDB48C6456',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'eljianpaiweiyu';

UPDATE communion.user
SET password = '6BAF49DC1F9965970A89258084C9AA05FBD617CCC9ECE58D312FE364519306A4',
    pwdsalt  = '0E240775219F41A060086BEF8A8609CC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflfuxuanshicai';

UPDATE communion.user
SET password = 'B6D603508810EB90D9EB82D6E0197C1F085D4E421F3349E52333B16E89E5DD53',
    pwdsalt  = 'BB0AFBD23586782F46D359AFD049F55D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebalshenghuojiadiban2';

UPDATE communion.user
SET password = '138879E4A09DC4B43AB2EE53AC1EC68332B94DD0AD2C15598A9AD783F84C1429',
    pwdsalt  = '1C134D79B752EBE274AF1C67B8CCF76D',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflshiyoudiban';

UPDATE communion.user
SET password = 'F4B884E82FD8789DABFCB392EFDFB8DD7FA1B76285D8943932C979DEA6EB7B64',
    pwdsalt  = '3CDDC84BD4839453F996F75A9DC77F6B',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflweiluoyishutuliao';

UPDATE communion.user
SET password = '4DA11F874B46E3B35D6A3DC69E0B121F2DFF701789E270FA5641054B64C0CB0C',
    pwdsalt  = '414B5FB300CD5626C973E2DAF44A440E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflmingzudiaoding';

UPDATE communion.user
SET password = 'DE28B237C03A70396C32DEF35A154B0B0450FCB9E0F8E530F4945CF913F17EB4',
    pwdsalt  = 'BAE6E058477FB8CAC956BC14CD136411',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflanhuaweiyu';

UPDATE communion.user
SET password = '43CDE76D90C82F6F80F6BB337013D632B26C257CAE03BE3F5BE51E99C6354FD9',
    pwdsalt  = '2CCAAB7F9CA01EBD2292F8030565AD84',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflsonxiakaiguandengju';

UPDATE communion.user
SET password = 'FCD6D569919C718E138B3DE9471720A8EB7EB99A7CD49C007C62CEF0267CBB2F',
    pwdsalt  = '2EB24D76E2909EC0CA48DFEC1A4FF065',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'wyflhengjieweiyu';

UPDATE communion.user
SET password = '43AB98DA764270C922AF69E172B3F804B8069EB65C9B92696A8D4EE29B565DD4',
    pwdsalt  = 'F4DF9696B566CF5B5C955368B817D4EC',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hffldeligujinshumen';

UPDATE communion.user
SET password = '318F3AF607EBFD9EDEEA633C366545EFF2F87F9972C10F423F1046DE906F5157',
    pwdsalt  = '01C7FF5414BA7A5A382175B1C97AB083',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syylxinyilishabaicizhuan';

UPDATE communion.user
SET password = '36F6E0FD7D26325B55F88671D10ACDB801261AD7F5FC5C16D04095B810623307',
    pwdsalt  = '3247EE3B6CF45EBE3D5A1EB465C88243',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hfflsankeshumeifeng';

UPDATE communion.user
SET password = '5D3D78573343E4B8C4A72677931353F73366732A22FC1B2DC5709F1B9BE857D6',
    pwdsalt  = 'BF15A4C8A627FEB465E98D2D50F29190',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflsuofeiyaquanwudingzhixin';

UPDATE communion.user
SET password = 'C47590CE33ADE92408E6C3DDB307C185A9244A2CF6B3C011934E8F3F713109B2',
    pwdsalt  = '84DFCB20E19C54FB88323F27162E2189',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cqfllankachuanghu';

UPDATE communion.user
SET password = 'C677F574299BEB714D837C943AD7CC239D093315FA3EE727641A44EF1FC615DE',
    pwdsalt  = 'FDBAC12146A9513FA2C4F0B02D8202A9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'ylxinhengjieweiyu';

UPDATE communion.user
SET password = 'D6FB643E2374CED2C90B7F026FCE51C1C8F6042865D249546D23FD380B486532',
    pwdsalt  = '4D961BBD000F6941DE66A85B167796A8',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'elhengjieweiyu';

UPDATE communion.user
SET password = 'E5885D94565C620FD21A7322A32119FA254054880CF3FA786E38E41ED2E4BAE7',
    pwdsalt  = 'FD686C0DE9D6DA6B2515B1C4DA804134',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflxinfaenshaweiyu';

UPDATE communion.user
SET password = '56194348FC757F10AECF98CE3FE86E789D52C92EB422D79E67F14497A9854C17',
    pwdsalt  = '5B4422D71047073F4C8A4A2DBB2B21B9',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflldweimeicizhuan';

UPDATE communion.user
SET password = '7BEAF88EEC0F01FE0192FC1DA1BBD05637C542AD1651D025FFA9A2C71055C582',
    pwdsalt  = '0E8EF6E7CD0829F7CEAA1B7CD8761528',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'cqflmabeimeifeng';

UPDATE communion.user
SET password = '52EA3C44B354E788B9EAA4E41D025E44945C29BF057576A56D8057010B328498',
    pwdsalt  = '219CBA0788DA7949A94CEF188C19AA8E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfldongzhidianqi';

UPDATE communion.user
SET password = 'E1E6503319F4763EB948DE31BF24FA6F4622E3624CE09B07DD7F88AE734F4607',
    pwdsalt  = '756149689396AC89DD01753C3872E87C',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflsonxiadianqixin';

UPDATE communion.user
SET password = '585B87767BF9BC25B3D6709B04E2FDF8E13D7C51AAB84FD41CB7B98C0F936145',
    pwdsalt  = '8EAF9601A2BD28F5B21C95AFCC4362CF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njflchengbangmeifeng';

UPDATE communion.user
SET password = 'F822B3F953777E7BDB0CB3359B6378319192094ABECD03F1CFF9042C0AD97067',
    pwdsalt  = 'A205F32C871ADDE6F05F9C046FF4B7E3',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'njfljianpaiweiyu';

UPDATE communion.user
SET password = 'C98903F0D6FED0E04AEF0CF63AD7E948B786A4B3BE91A3CEED58C326640D6492',
    pwdsalt  = '19AD0176D8A2CA35C4BA8FEA25BD6A94',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'enlindazirandiban';

UPDATE communion.user
SET password = 'CDD3820A3EC464BA5F49D55B7F066BFD19AB4DB312AD9E148357D424A74134F4',
    pwdsalt  = '1171858EC939A4D9B9406ACB1C457AAB',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'syflsongxiazhongyangkongtiao';

UPDATE communion.user
SET password = 'F5124A12EF01F7B4932DB3FC133688A5FFEC1E777CDE24150FC0B88C32B387D4',
    pwdsalt  = '52B5B7AE2BB2BC57ED240AE2021D72CF',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'xaflmijiazhineng';

UPDATE communion.user
SET password = '6686596E2DAEC674940B03F845524244339BC2702A646AEDE826D883E77B7086',
    pwdsalt  = 'E7BF1C5885BA7F527047C57F1E0F649E',
    pwdalgo  = 1,
    pwdreset = 0,
    pwdexpire = NULL,
    isLogin  = 1
WHERE loginId = 'hebflsanxiongjiguangkaiguandengj';

-- ---------- 段3: 补授权(xaflmaticizhuan 2026-12-06 用户指正) ----------
-- 该账号实际存在(uid 46297), 上一批核验误报 MISSING(疑原单行含不可见字符致 IN 不匹配);
-- 其 pwdalgo=1 密码此前已配(不重新生成), 缺的是 isLogin 登录授权, 单独补:
UPDATE communion.user
SET isLogin = 1
WHERE loginId = 'xaflmaticizhuan' AND pwdalgo = 1 AND isLogin = 0;

-- ---------- 验证 ----------
SELECT COUNT(*) AS verified FROM communion.user
WHERE pwdalgo = 1 AND pwdsalt IS NOT NULL AND isLogin = 1
  AND loginId IN (
'anhuixin3mjingshuiqi',
  'anhuioulinshuicao',
  'lnflliangtai',
  'lfzhanzhimianqi',
  'lnflshinaide',
  'lnflhuadi',
  'lnflmasha',
  'lnflaoshundire',
  'lnflaopudiaoding',
  'lnflfeilingeer',
  'lnflshenghuojia',
  'lnflmengnalisha',
  'lnfljianpaiweiyu',
  'lnfllaobandianqi',
  'lnfldongnuan',
  'lnflnuobeiercizhuan',
  'ahflhengjieweiyu',
  'ahfldajinkongtiao',
  'ahflbenjieming',
  'ahflweimeild',
  'ahflhupo',
  'ahflfaensha',
  'ahflfangtai',
  'ahflshuxiangmendi',
  'ahfloushennuo',
  'ahflmakeboluo',
  'ahfljianpai',
  'ahflpaikesen',
  'ahflximenzikaiguan',
  'ahflkelaifu',
  'yijiataoyilangcizhuan',
  'yijiademinggemenchuang',
  'yjshenghuojiadiban',
  'yjleyashuicao',
  'yjshengxiangdiban',
  'yjjinyitaocizhuan',
  'yjlaobandianqi',
  'yjdongpengcizhuan',
  'yjzhanzhitianhuamumen',
  'yjmakeboluocizhuan',
  'yjmashayuping',
  'yjhuadidianqi',
  'yjmengnalishacizhuan',
  'yjnuobeiercizhuan',
  'haerbinfangtaidianqi',
  'hebflxincikejimeifeng',
  'hebfldongzhizhongyangkongtiao',
  'hebfllgkongtiao',
  'hebflmeididianqi',
  'hebfllinneireshuiqi',
  'hebflchangjingludiban',
  'hebflshimisireshuiqi',
  'hebflxikejijianmen',
  'hebflmengnalishacizhuan',
  'hebflmakeboluocizhuan',
  'hebflruishilusendiban',
  'hebflhaichuangruanzhuang',
  'hebfllaobandianqi',
  'hebfldatongsanreqi',
  'hebflaopudiaoding',
  'hebfltatamumen',
  'yjjiumuweiyu',
  'ahflwanjiajixiang',
  'lnflljwy',
  'lnflsuofeiyayigui',
  'njfllaobandianqi',
  'njflfangtaidianqi',
  'njflguanzhucizhuan',
  'njflmakeboluocizhuan',
  'njfldongpengcizhuan',
  'njflyoubangdiaoding',
  'njfldedunanquanmen',
  'njflsongxiakaiguan',
  'njflmengtianmumen',
  'njfltatamumen',
  'njfloupaijiaju',
  'njflzhibangjiaju',
  'njflaopudiaoding',
  'enlinchuangyiwanjia',
  'hebflyncz',
  'njflrilikongtiao',
  'njflshengxiangdiban',
  'njflrunfengshicai',
  'asaltatamumen',
  'asalshenghuojiadiban',
  'asalshengxiangdiban',
  'asalmengnalishacizhuan',
  'asalzhenglinchugui',
  'asalhengjieweiyu',
  'xaflfangtaidianqi',
  'xaflfeilingeerdiban',
  'xaflanhuaweiyu',
  'xaflsongxiadengju',
  'xafljianpaiweiyu',
  'xaflanjierjingshuiqi',
  'xaflshimisireshuiqi',
  'xaflmakeboluocizhuan',
  'xaflzhibangchugui',
  'xaflfashilongdiaoding',
  'hfflkemudianqi',
  'whfltaotaoanquanmen',
  'yjdifannilamen',
  'cqflshinaidekaiguanchazuo',
  'xaflanxianghejinmen',
  'asaltianlishicai',
  'hfflligaomenchuang',
  'whflhuangpaimenchuang',
  'eljiumuweiyu',
  'hebflhengjieweiyu',
  'eldongpengcizhuan',
  'njflfashidunmenchuang',
  'hfflshinuoyixiyigui',
  'enlinchangchengcizhuan',
  'xaflhaolaikeyigui',
  'hfflzhuzhoushiye',
  'hebflmengtianmuzuo',
  'syfllangjingweiyu',
  'xafldongzhikongtiao',
  'xaflhaierzonhedianqi',
  'lnfloushennuocizhuan',
  'whyjyblangjingweiyu',
  'yijialangjingweiyu',
  'hebflxinjintailishi',
  'hebfljiumuweiyu',
  'hebflqinyuanjingshui',
  'whflwuliwuwaianquanmen',
  'hfflyashijusheshi',
  'yjruihaodire',
  'hebfljianyicizhuan',
  'whflzhilingmenchuang',
  'hebfllvmizhinengjiaju',
  'hfflyipaiaimashicizhuan',
  'hebflanjierjingshui',
  'njfljiumuweiyu',
  'hebflsonxiadianqi',
  'hfflxinxinhaijialanweiyu',
  'yjjindunweiyu',
  'xaflhaixinzhongyangkongtiao',
  'njfljindunweiyu',
  'njflhongbaoshiruanzhuang',
  'aebfldongpengcizhuan',
  'syelaopudiaodeng',
  'xaflfaenshaweiyu',
  'njflfuxuanmenchuang',
  'syelfashilongdiaoding',
  'xafloushennuocizhuan',
  'xaflshunhuicizhuan',
  'hebfloushennuocizhuan',
  'syyjoushennuocizhuan',
  'hfflhaierkasadidianqi',
  'ahflkelinmeifeng',
  'asalfashilondiaoding',
  'hfflweinengnuanqi',
  'asaldifanniyimen',
  'hebflsasuoluosheshi',
  'syyjsuofeiyadingzhi',
  'eljingdianjiaoxian',
  'eloushennuocizhuan',
  'xafldongpengzhengzhuangweiyu',
  'xhebfljianpaiweiyu',
  'xaflxinqianshuitingwujin',
  'xaflzhilingmenchuang',
  'njfljiuyangdiban',
  'elshinaidekaiguan',
  'wyflzhibangquanwudingzhi',
  'wyfloushennuocizhuan',
  'wyflmakeboluocizhuan',
  'wyflcolmodianqi',
  'wyflfashilondiaoding',
  'wyflshimisireshuiqi',
  'wyfloufulaimenchuang',
  'wyflaopudiaoding',
  'wyflyashilanruanzhuang',
  'wyflanjierjingshuiqi',
  'wyfljiumuweiyu',
  'xaflqinyuanjingshuiqi',
  'wyflshengxiangdiban',
  'wyflrilizhongyangkongtiao',
  'wyfllaobandianqi',
  'hkflapdding',
  'hkflanhuaweiyu',
  'eljianpaiweiyu',
  'njflfuxuanshicai',
  'hebalshenghuojiadiban2',
  'wyflshiyoudiban',
  'wyflweiluoyishutuliao',
  'xaflmingzudiaoding',
  'wyflanhuaweiyu',
  'syflsonxiakaiguandengju',
  'wyflhengjieweiyu',
  'hffldeligujinshumen',
  'syylxinyilishabaicizhuan',
  'hfflsankeshumeifeng',
  'hebflsuofeiyaquanwudingzhixin',
  'cqfllankachuanghu',
  'ylxinhengjieweiyu',
  'elhengjieweiyu',
  'njflxinfaenshaweiyu',
  'njflldweimeicizhuan',
  'cqflmabeimeifeng',
  'njfldongzhidianqi',
  'hebflsonxiadianqixin',
  'njflchengbangmeifeng',
  'njfljianpaiweiyu',
  'enlindazirandiban',
  'syflsongxiazhongyangkongtiao',
  'xaflmijiazhineng',
  'hebflsanxiongjiguangkaiguandengj'
);  -- 应=208(本批); 另见下条: xaflmaticizhuan 补授权单独核验
SELECT loginId, isLogin FROM communion.user WHERE loginId = 'xaflmaticizhuan';  -- isLogin 应=1
