-- 用途: data.contract 新增"设计费变更协议"模板行(no=C-001-D-1-0002 即法大大模板ID, page 指向新录入页)
-- 前置: ① no='C-001-D-1-0001' 模板行已存在(atttype/company 从该行复制, 保证出现在同一公司业务类型的可选模板列表) ② Word 模板已上传法大大, 模板ID=本行 no
-- 回滚: DELETE FROM data.contract WHERE no = 'C-001-D-1-0002';
-- 验证: SELECT cid, no, name, title, page, path, atttype, company, status FROM data.contract WHERE no = 'C-001-D-1-0002';

INSERT INTO data.contract (no, name, title, page, path, status, atttype, company)
SELECT 'C-001-D-1-0002', '设计费变更协议', '设计费变更协议', '/views/contract/C-001-D-1-0002.html', '', 0, atttype, company
FROM data.contract
WHERE no = 'C-001-D-1-0001'
  AND NOT EXISTS (SELECT 1 FROM data.contract WHERE no = 'C-001-D-1-0002');
