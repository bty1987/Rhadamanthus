#!/usr/bin/python
# -*- coding:UTF-8 -*-

from plan_util import *

class Exporter(Util):

    def __init__(self, host='', username='', password='', media='', pthost="", charset='utf8'):

        self.dbconn = None
        self.cursor = None

        self.host = host
        self.username = username
        self.password = password
        self.charset = charset
        self.media = media
        self.pthost = pthost
        self.flag = True
        self.list = []
        self.size = 400

        # 常量统一在 SQL 侧走 communion.kv 翻译, IFNULL 兜底防键缺失/NULL 单元格下游处理报错
        self.colum = u"""
            a.no,
            a.name,
            a.format,
            IFNULL(communion.kv('information', 'awardstock', 'type', a.type), ''),
            IFNULL(communion.kv('information', 'awardstock', 'storeroom', a.storeroom), ''),
            IFNULL(communion.kv('information', 'awardstock', 'subtype', a.subtype), ''),
            IFNULL(communion.kv('information', 'awardstock', 'isStock', a.isStock), ''),
            a.num,
            a.content,
            IFNULL(communion.kv('information', 'awardstock', 'status', a.status), '')
        """

        self.SQL_QUERY = u"""
            SELECT
                %s
            FROM
                information.awardstock a
            WHERE
                1 = 1
                %s
        """

    def sqler(self, company):

        companyString = u"" if company == 0 else u"AND a.company = %s" % company

        return self.SQL_QUERY % ("%s", companyString)

    def rower(self, row):

        self.divNum(row, [7])

        row[7] = int(row[7])

        return row

    def main(self, pid, company):

        tableheads = [
            u"编号", u"名称", u"规格", u"类型", u"库房", u"子类", u"是否计入库存", u"数量", u"备注", u"状态"
        ]

        self.getDBCursor(self.host, self.username, self.password, self.charset)

        sql = self.sqler(company)

        self.exporter(pid, '', u"奖品库存", tableheads, self.colum, sql, self.rower)

if __name__ == '__main__':

    """
        导出奖品库存脚本说明(简化版):
        分页导出奖品库存并上传文件服务器; 常量列(type/storeroom/subtype/isStock/status)由 SQL 侧 communion.kv 翻译,
        不再使用本地字典映射(旧写法键缺失即报错);

        1.参数说明:
            1.pid         information.plan的主键;
            2.args        预留参数(当前未使用,占位必传);
            3.company     公司cid, 0为全部
        2.脚本传参说明:
             plan_export_information_award_stock.py pid  args  company
             plan_export_information_award_stock.py 929   0      1
    """

    modernFilePath = os.path.realpath(__file__)
    configPath = "%s/%s" % (os.path.dirname(modernFilePath), "config.json")

    config = json.load(open(configPath))
    dbconf = config.get("database")

    pid = sys.argv[1]
    args = sys.argv[2]
    company = sys.argv[3]

    exporter = Exporter(dbconf.get("host"), dbconf.get("username"), dbconf.get("password"), config.get("media"), config.get("pthost"))
    exporter.main(pid, int(company))
