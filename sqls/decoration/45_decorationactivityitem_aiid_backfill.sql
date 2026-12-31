-- =====================================================================
-- 45号: decorationactivityitem 历史数据补 aiid
-- =====================================================================
-- 用途: 存量记录按"活动(aid)+奖品(asid)"对应 information.activityitem 补 aiid
-- 口径: 仅补唯一对上的; 同活动同奖品有多条配置、配置已删除、asid=0 的保持 NULL;
--       只改 aiid 一列, 已有 aiid 的不动
-- 前置: 已执行 44号(加列); 建议部署新 jar 后、业务低峰执行
-- 幂等: 可重跑(清单 INSERT IGNORE, 更新只处理 aiid IS NULL)
-- 回滚: 见文件尾, 按清单表精确还原, 不影响新 jar 写入的数据
-- 执行: 请按 ①②③④ 分步执行, 看过①的数量再继续
-- =====================================================================

-- ---------- ① 预览(只读): 待补总数 / 可补 / 多条配置不补 / 无配置不补 ----------
SELECT COUNT(*) AS total,
       COALESCE(SUM(m.cnt = 1), 0) AS fillable,
       COALESCE(SUM(m.cnt > 1), 0) AS multiple,
       COALESCE(SUM(m.cnt IS NULL), 0) AS unmatched
  FROM decoration.decorationactivityitem d
  LEFT JOIN (SELECT aId, asid, COUNT(*) AS cnt
               FROM information.activityitem
              WHERE asid > 0
              GROUP BY aId, asid) m ON m.aId = d.aId AND m.asid = d.asid
 WHERE d.aiid IS NULL;

-- ---------- ② 生成补录清单(兼作回滚依据) ----------
CREATE TABLE IF NOT EXISTS decoration.bak_decorationactivityitem_aiid (
  daiId INT(11) NOT NULL,
  aiid INT(11) NOT NULL,
  PRIMARY KEY (daiId)
) ENGINE=InnoDB COMMENT='45号补aiid清单, 确认无误后可删除';

INSERT IGNORE INTO decoration.bak_decorationactivityitem_aiid (daiId, aiid)
SELECT d.daiId, m.aiid
  FROM decoration.decorationactivityitem d
  JOIN (SELECT aId, asid, MIN(aiId) AS aiid
          FROM information.activityitem
         WHERE asid > 0
         GROUP BY aId, asid
        HAVING COUNT(*) = 1) m ON m.aId = d.aId AND m.asid = d.asid
 WHERE d.aiid IS NULL;

-- ---------- ③ 按清单更新(首次执行影响行数应等于①的 fillable) ----------
UPDATE decoration.decorationactivityitem d
  JOIN decoration.bak_decorationactivityitem_aiid b ON b.daiId = d.daiId
   SET d.aiid = b.aiid
 WHERE d.aiid IS NULL;

-- ---------- ④ 验证 ----------
-- 清单内未补上的, 应为 0
SELECT COUNT(*) AS missed
  FROM decoration.bak_decorationactivityitem_aiid b
  JOIN decoration.decorationactivityitem d ON d.daiId = b.daiId
 WHERE d.aiid IS NULL;

-- 补录后与配置的活动/奖品不一致的, 应为 0
SELECT COUNT(*) AS mismatched
  FROM decoration.bak_decorationactivityitem_aiid b
  JOIN decoration.decorationactivityitem d ON d.daiId = b.daiId
  JOIN information.activityitem ai ON ai.aiId = d.aiid
 WHERE ai.aId <> d.aId OR ai.asid <> d.asid;

-- ---------- 回滚(需要时手动执行) ----------
-- UPDATE decoration.decorationactivityitem d
--   JOIN decoration.bak_decorationactivityitem_aiid b ON b.daiId = d.daiId AND b.aiid = d.aiid
--    SET d.aiid = NULL;
-- 确认无误后清理: DROP TABLE decoration.bak_decorationactivityitem_aiid;
