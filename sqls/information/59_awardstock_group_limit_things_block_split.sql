-- 用途: 集团限量物品挂接——含 asid=13066(集团-舒达床垫)明细的各公司活动, 按公司业务线挂 type=31 限量物品:
--       atttype=1(装修类) + block IN(1,2,3,5) → asid=13157 集团-潜水艇卫浴组合(基装/恩林)
--       atttype=1(装修类) + block = 4       → asid=13158 集团-空开箱(整装/爱林)
-- 口径: money=600000厘(600元), price=0, orderLimit=1(每单限领1件), 物品窗 2026-12-14 ~ 2027-01-31
-- 前置: awardstock 13157/13158 两行已存在(奖品库存页建立, num=0); 每活动仅 1 行 13066 明细(当前事实);
--       🔴无幂等守卫(用户定稿), 重跑会重复插行
-- 回滚: DELETE FROM information.activityitem WHERE type=31 AND asid IN (13157, 13158);
-- 验证: SELECT ai.aid, a.company, co.block, ai.asid, ai.name, ai.money, ai.orderLimit
--         FROM information.activityitem ai
--         JOIN information.activity a ON a.aid = ai.aid
--         JOIN communion.company co ON co.cid = a.company
--        WHERE ai.asid IN (13157, 13158) ORDER BY co.block, a.company;

insert into information.`activityitem` (aid, asid, activity, name, type, money, integral, level, starttime, endtime, orderlimit, price, freight)
select ai.aid, 13157, ai.activity, '集团-潜水艇卫浴组合', 31, 600000, 0, 0, '2026-12-14 00:00:00', '2027-01-31 00:00:00', 1, 0, 0
from `information`.`activityitem` ai, `information`.`activity` a, communion.company co where ai.asid = 13066 and ai.aid = a.aid and a.company = co.cid and co.atttype = 1 and block in (1, 2, 3, 5);

insert into information.`activityitem` (aid, asid, activity, name, type, money, integral, level, starttime, endtime, orderlimit, price, freight)
select ai.aid, 13158, ai.activity, '集团-空开箱', 31, 600000, 0, 0, '2026-12-14 00:00:00', '2027-01-31 00:00:00', 1, 0, 0
from `information`.`activityitem` ai, `information`.`activity` a, communion.company co where ai.asid = 13066 and ai.aid = a.aid and a.company = co.cid and co.atttype = 1 and block in (4);
