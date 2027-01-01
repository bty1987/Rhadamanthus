/* 由 scripts/build_js_bundle.py 生成, 勿手改; 请修改 js/condition 下的源文件后重新生成 */

/* ===== js/condition/approval.js ===== */

Condition.addupRule("approval", {

    "orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "approver-username": {
        label: "姓名",
        type: "autofill",
        submitConfig: {
            name: "senderName",
            op: "cn",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {"user.status":"","departmentType.name":""},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "receiver-name": {
        label: "审批人",
        type: "autofill",
        submitConfig: {
            name: "receiverName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {"user.status":"","departmentType.name":""},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "sender-name": {
        label: "申请人",
        type: "autofill",
        submitConfig: {
            name: "senderName",
            op: "cn",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {"user.status":"","departmentType.name":""},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "type": {
        label: "审批类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.approval().approval.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "status": {
        label: "审批状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.approval().approval.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "createTime": {
        label: "提交时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "approvalTime": {
        label: "审批时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "approvalTime",
            op: "between",
            validate: null
        }
    },
    "process-no": {
        label: "编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "process-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    //状态栏（是否启用）
    "process-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        //dataSource是下拉框
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // ====== 流程定义查询条件 ======
    "flow-code": {
        label: "编码",
        type: "text",
        submitConfig: {
            name: "code",
            op: "cn",
            validate: null
        }
    },
    "flow-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "flow-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // ====== 表单定义查询条件 ======
    "form-code": {
        label: "编码",
        type: "text",
        submitConfig: {
            name: "code",
            op: "cn",
            validate: null
        }
    },
    "form-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "form-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
});
;

/* ===== js/condition/balance.js ===== */
Condition.addupRule("balance", {

    "account-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "account-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.balance().balanceAccount.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "account-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.balance().balanceAccount.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "account-utype": {
        label: "主体类型",
        type: "select",
        submitConfig: {
            name: "belongerType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.balance().balanceAccount.utype ? constant.balance().balanceAccount.utype.datas : [{
                key: "0",
                value: "员工"
            }, {
                key: "1",
                value: "厂商"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },

    "dccount-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "dccount-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.balance().balanceDccount.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "cutpay-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null,
        }
    },
    "cutpay-operater": {
        label: "操作人",
        type: "autofill",
        submitConfig: {
            name: "operaterId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "balance-no": {
        label: "结算单号",
        type: "text",
        submitConfig: {
            name: "balance.no",
            op: "cn",
            validate: null
        }
    },
    "balance-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "balance.type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.balance().balance.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "balance.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.balance().balance.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-isPay": {
        label: "付款标识",
        type: "select",
        submitConfig: {
            name: "balance.isPay",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.balance().balance.isPay.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "sales-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null,
        }
    },
    "sales-brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "brandId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryBrandByPinyin,
            query: "brand.pinyin",
            postData: {},
            listPath: "brands",
            keyPath: "bid",
            valuePath: "name",
        }
    },
    "sales-grade": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "grade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceSales.grade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "sales-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceSales.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "sales-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTimeRange",
            op: "cn",
            validate: null
        }
    },
    "sales-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "createrId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "sales-lockTime": {
        label: "锁定时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "lockTimeRange",
            op: "cn",
            validate: null
        }
    },
    "sales-balanceTime": {
        label: "结算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "balanceTimeRange",
            op: "cn",
            validate: null
        }
    },
    "sales-salesBalance-status": {
        label: "结销状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceSales.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesBalance-sales-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "sales.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },

    "selection-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null,
        }
    },
    "selection-brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "brandId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryBrandByPinyin,
            query: "brand.pinyin",
            postData: {},
            listPath: "brands",
            keyPath: "bid",
            valuePath: "name",
        }
    },
    "selection-grade": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "grade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceSelection.grade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "selection-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceSelection.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "selection-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTimeRange",
            op: "cn",
            validate: null
        }
    },
    "selection-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "createrId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "selection-lockTime": {
        label: "锁定时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "lockTimeRange",
            op: "cn",
            validate: null
        }
    },
    "selection-balanceTime": {
        label: "审核时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "balanceTimeRange",
            op: "cn",
            validate: null
        }
    },
    "selection-brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "brandId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryBrandByPinyin,
            query: "brand.pinyin",
            postData: {},
            listPath: "brands",
            keyPath: "bid",
            valuePath: "name",
        }
    },
    "selection-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceSelection.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "selection-item-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "decoration.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },

    "oales-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null,
        }
    },
    "oales-grade": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "grade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceOales.grade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oales-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balanceOales.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oales-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTimeRange",
            op: "cn",
            validate: null
        }
    },
    "oales-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "createrId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oales-lockTime": {
        label: "锁定时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "lockTimeRange",
            op: "cn",
            validate: null
        }
    },

    "oales-balance-no": {
        label: "结算单号",
        type: "text",
        submitConfig: {
            name: "balance.no",
            op: "eq",
            validate: null
        }
    },
    "oales-balance-type": {
        label: "结算类型",
        type: "select",
        submitConfig: {
            name: "balance.type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balance.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oales-balance-status": {
        label: "结算状态",
        type: "select",
        submitConfig: {
            name: "balance.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balance.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "selection-balance-isPay": {
        label: "是否已付",
        type: "select",
        submitConfig: {
            name: "balance.isPay",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.balance().balance.isPay.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
});
;

/* ===== js/condition/building.js ===== */

Condition.addupRule("building", {
    
    "no" : {
        label:"房产单号",
        type:"text",
        submitConfig : {
            name : "no",
            op : "eq",
            validate:{
                "reg" : /^[A-Z0-9]*$/,
                "msg" : "格式不正确A-Z,0-9"
            }
        }
    },
    "village": {
        label: "楼盘名称",
        type: "autofill",
        submitConfig: {
            name: "villageNo",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "houseNumber",
            op: "cn",
            validate: null
        }
    },
    "node-type" : {
        label: "节点类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().building.payType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customer-no" : {
        label:"客源编号",
        type:"text",
        submitConfig : {
            name : "no",
            op : "eq",
            validate:{
                "reg" : /^[A-Z0-9]*$/,
                "msg" : "格式不正确A-Z,0-9"
            }
        }
    },
    "houseSource-no" : {
        label:"房源编号",
        type:"text",
        submitConfig : {
            name : "no",
            op : "eq",
            validate:{
                "reg" : /^[A-Z0-9]*$/,
                "msg" : "格式不正确A-Z,0-9"
            }
        }
    },
    "roomNum": {
        label: "户型",
        type: "select",
        submitConfig: {
            name: "roomNum",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().house.roomNum.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "orientation": {
        label: "房屋朝向",
        type: "select",
        submitConfig: {
            name: "orientation",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().house.orientation.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "waterVapour": {
        label: "水气设施",
        type: "select",
        submitConfig: {
            name: "waterVapour",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().house.waterVapour.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "parlourType": {
        label: "客厅类型",
        type: "select",
        submitConfig: {
            name: "parlourType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().house.parlourType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "heatingType": {
        label: "供暖类型",
        type: "select",
        submitConfig: {
            name: "heatingType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().house.heatingType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseType": {
        label: "房屋类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().house.houseType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "through": {
        label: "是否越层",
        type: "select",
        submitConfig: {
            name: "through",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().house.through.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "status": {
        label: "房产状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().building.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "area": {
        label: "面积",
        type: "select",
        submitConfig: {
            name: "buildingArea",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingCustomer.area.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "unitPrice": {
        label: "单价",
        type: "select",
        submitConfig: {
            name: "unitPrice",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingHouse.unitPrice.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "totalPrice": {
        label: "总价",
        type: "select",
        submitConfig: {
            name: "totalPrice",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingHouse.totalPrice.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "custumerName": {
        label: "客户姓名",
        type: "autofill",
        submitConfig: {
            name: "custumerName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryCustomerForName,
            postData: {},
            listPath: "autoFillCustomer",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseSource-type": {
        label: "房源类型",
        type: "select",
        submitConfig: {
            name: "houseSourceType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingHouse.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decorateDegree": {
        label: "装修程度",
        type: "select",
        submitConfig: {
            name: "decorateDegree",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingHouse.decorateDegree.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "allowLoan": {
        label: "允许贷款",
        type: "select",
        submitConfig: {
            name: "allowLoan",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingHouse.allowLoan.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "housingGrade": {
        label: "房源等级",
        type: "select",
        submitConfig: {
            name: "housingGrade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingCustomer.grade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "rentType": {
        label: "交租方式",
        type: "select",
        submitConfig: {
            name: "rentType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingHouse.rentType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    
});
;

/* ===== js/condition/customer.js ===== */
Condition.addupRule("customer", {

    "no": {
        label: "客户编号",
        type: "text",
        submitConfig: {
            name: "customerId",
            op: "cn",
            validate: null
        }
    },
    "phone": {
        label: "客户电话",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        },
    },
    "relationship": {
        label: "关系客户",
        type: "select",
        submitConfig: {
            name: "relationshipType",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.customer().customer.relationshipType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customer.customerType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerName": {
        label: "客户名称",
        type: "text",
        submitConfig: {
            name: "customerName",
            op: "cn",
            validate: null
        }
    },
    "service-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "decoration.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "service-creater-name": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "creater",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "userBases",
            keyPath: "userId",
            valuePath: "currentName"
        }
    },
    "service-updater-name": {
        label: "操作人",
        type: "autofill",
        submitConfig: {
            name: "updater",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "service-aepair-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().aepair.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "service-complain-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().complaint.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "service-complain-level": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "level",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().complain.complainType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerDeptRule-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "customerDeptRule-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "cusType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.customer().customerDeptRule.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerDeptRule-atttype": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "cusAtttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.customer().customerDeptRule.atttype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-source-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "source.name",
            op: "cn",
            validate: null,
        }
    },
    "chance-customer-phone": {
        label: "电话",
        type: "text",
        submitConfig: {
            name: "customer.phone",
            op: "eq",
            validate: {
                "reg": /^[0-9]*$/,
                "msg": "电话格式不正确"
            }
        }
    },
    "chance-house-village-no": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "house.village.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-house-houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "house.houseNumber",
            op: "cn",
            validate: null
        }
    },
    "chance-orderId": {
        label: "预派单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: null
        }
    },
    "chance-source-buildArea": {
        label: "面积",
        type: "text",
        submitConfig: {
            name: "source.buildArea",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "chance-belonger": {
        label: "设计师",// 设计师(机会归属人)
        type: "autofill",
        submitConfig: {
            name: "belonger",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-belonger-dept": {
        label: "设计部",// 设计部(机会归属人部门)
        type: "autofill",
        submitConfig: {
            name: "belonger.dept",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 0
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "chance-source-creater": {
        label: "业务员",// 业务员(资源创建人)
        type: "autofill",
        submitConfig: {
            name: "source.creater",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-source-creater-dept": {
        label: "业务部",// 业务部(资源创建人部门)
        type: "autofill",
        submitConfig: {
            name: "source.creater.dept",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 2
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "chance-source-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "source.createTime",
            op: "eq",
            validate: null
        }
    },
    "chance-source-houseAttr": {
        label: "房屋属性",
        type: "select",
        submitConfig: {
            name: "source.houseAttr",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerSource.houseAttr.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-createTime": {
        label: "分配时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validate: null
        }
    },
    "chance-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerChance.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerChance.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-finer": {
        label: "罚款人",
        type: "autofill",
        submitConfig: {
            name: "finer",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chance-fineTime": {
        label: "罚款时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "fineTime",
            op: "cn",
            validate: null
        }
    },
    "chance-isFine": {
        label: "罚款状态",
        type: "select",
        submitConfig: {
            name: "isFine",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerChance.isFine.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "customerOrigine-phone": {
        label: "客源电话",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "eq",
            validate: {
                "reg": /^[0-9]*$/,
                "msg": "电话格式不正确"
            }
        }
    },
    "customerOrigine-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "village",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerOrigine-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },
    "customerOrigine-designer": {
        label: "归属设计师",
        type: "autofill",
        submitConfig: {
            name: "designer",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "userBases",
            keyPath: "uid",
            valuePath: "currentName"
        }
    },
    "customerOrigine-salesman": {
        label: "归属业务员",
        type: "autofill",
        submitConfig: {
            name: "salesman",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "userBases",
            keyPath: "userId",
            valuePath: "currentName"
        }
    },
    "customerOrigine-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("customer", "customerOrigine", "status"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerOrigine-contact": {
        label: "对接人",
        type: "text",
        submitConfig: {
            name: "contact",
            op: "eq",
            validate: null
        }
    },
    "customerOrigine-source": {
        label: "来源方",
        type: "text",
        submitConfig: {
            name: "source",
            op: "eq",
            validate: null
        }
    },
    "customerOrigine-referOrderId": {
        label: "推荐单号",
        type: "text",
        submitConfig: {
            name: "referOrderId",
            op: "eq",
            validate: null
        }
    },
    "customerSource-phone": {
        label: "电话",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "eq",
            validate: {
                "reg": /^[0-9]*$/,
                "msg": "电话格式不正确"
            }
        }
    },
    "customerSource-name": {
        label: "客户名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "customerSource-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "village",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerSource-houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "houseNumber",
            op: "eq",
            validate: null
        }
    },
    "customerSource-contact": {
        label: "对接人",
        type: "text",
        submitConfig: {
            name: "contact",
            op: "eq",
            validate: null
        }
    },
    "customerSource-source": {
        label: "来源方",
        type: "text",
        submitConfig: {
            name: "source",
            op: "eq",
            validate: null
        }
    },
    "customerSource-referOrderId": {
        label: "推荐单号",
        type: "text",
        submitConfig: {
            name: "referOrderId",
            op: "eq",
            validate: null
        }
    },
    "customerSource-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },
    "customerSource-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerSource.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerSource-customerType": {
        label: "客户类型",
        type: "select",
        submitConfig: {
            name: "customerType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerSource.customerType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerSource-demand": {
        label: "装修需求",
        type: "select",
        submitConfig: {
            name: "demand",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerSource.demand.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerSource-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "user.userId",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerSource-salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {
            name: "salesman.userId",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerSource-designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designer.userId",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "v-name": {
        label: "客户名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "v-type": {
        label: "回访类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().revisit.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "feedback-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "feedback-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: null
        }
    },
    "feedback-phone": {
        label: "电话",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "cn",
            validate: null
        }
    },
    "feedback-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                "key": "0",
                "value": "反馈"
            }, {
                "key": "1",
                "value": "投诉"
            }, {
                "key": "2",
                "value": "维修"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "feedback-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().feedback.feedbackStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "feedback-handler": {
        label: "处理人",
        type: "autofill",
        submitConfig: {
            name: "handler",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "feedback-receiver": {
        label: "接收人",
        type: "autofill",
        submitConfig: {
            name: "receiver",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "feedback-handleTime": {
        label: "处理时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "handleTime",
            op: "cn",
            validate: null
        }
    },

    "feedback-receiveTime": {
        label: "接收时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "receiveTime",
            op: "cn",
            validate: null
        }
    },
    "feedback-company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    "member-no": {
        label: "会员编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null,
        }
    },

    "member-phone": {
        label: "手机号",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "eq",
            validate: {
                "reg": /^[0-9]*$/,
                "msg": "请输入数字"
            }
        }
    },

    "vscoreRecord-type": {
        label: "积分类型",
        type: "select",
        submitConfig: {
            name: "VscoreRecordType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().vscoreRecord.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "group-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "group-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: null
        }
    },
    "survey-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: null
        }
    },
    "survey-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validate: null
        }
    },
    "survey-sendTime": {
        label: "推送时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sendTime",
            op: "cn",
            validate: null
        }
    },
    "survey-handleTime": {
        label: "处理时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "handleTime",
            op: "cn",
            validate: null
        }
    },
    "survey-finishTime": {
        label: "完成时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "finishTime",
            op: "cn",
            validate: null
        }
    },
    "survey-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().survey.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "droup-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: null
        }
    },
    "droup-updateTime": {
        label: "更新时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "updateTime",
            op: "cn",
            validate: null
        }
    },
    "droup-handleTime": {
        label: "处理时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "handleTime",
            op: "eq",
            validate: null
        }
    },
    "droup-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().droup.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "droup-isHandle": {
        label: "处理状态",
        type: "select",
        submitConfig: {
            name: "isHandle",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().droup.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "droup-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().droup.dType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerUserRule-user": {
        label: "人员",
        type: "autofill",
        submitConfig: {
            name: "user",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerUserRule-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "creater",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerUserRule-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },
    "customerUserRule-finishTime": {
        label: "结束时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },
    "customerUserRule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.customer().customerUserRule.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerCompanyRule-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().customerCompanyRule.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerCompanyRule-uppval": {
        label: "起始值",
        type: "text",
        submitConfig: {
            name: "uppval",
            op: "eq",
            validate: null
        }
    },
    "customerCompanyRule-lowval": {
        label: "终止值",
        type: "text",
        submitConfig: {
            name: "lowval",
            op: "eq",
            validate: null
        }
    },

    "customerProtectRule-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.customer().customerProtectRule.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerProtectRule-uppval": {
        label: "起始值",
        type: "text",
        submitConfig: {
            name: "uppval",
            op: "ge",
            validate: null
        }
    },
    "customerProtectRule-lowval": {
        label: "终止值",
        type: "text",
        submitConfig: {
            name: "lowval",
            op: "le",
            validate: null
        }
    },
    "customerProtectRule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.customer().customerProtectRule.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerCityProperRule-type": {
        label: "规则类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: Constant().datas("customer", "customerCityProperRule", "type"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerCityProperRule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerCityProperRule-city": {
        label: "城市",
        type: "autofill",
        submitConfig: {
            name: "city.cid",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryCity,
            postData: {},
            listPath: "citys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "customer-aftersales-asNo": {
        label: "售后编号",
        type: "text",
        submitConfig: {
            name: "asNo",
            op: "eq",
            validate: null
        }
    },
    "customer-aftersales-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "customer-aftersales-csid": {
        label: "客源ID",
        type: "text",
        submitConfig: {
            name: "csid",
            op: "eq",
            validate: {
                "reg": /^[0-9]*$/,
                "msg": "格式不正确0-9"
            }
        }
    },
    "customer-aftersales-cid": {
        label: "客户ID",
        type: "text",
        submitConfig: {
            name: "cid",
            op: "eq",
            validate: {
                "reg": /^[0-9]*$/,
                "msg": "格式不正确0-9"
            }
        }
    },
    "customer-aftersales-type": {
        label: "售后类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("customer", "customerAfterSales", "type"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customer-aftersales-source": {
        label: "来源",
        type: "select",
        submitConfig: {
            name: "source",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                "key": "0",
                "value": "手工"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customer-aftersales-priority": {
        label: "优先级",
        type: "select",
        submitConfig: {
            name: "priority",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("customer", "customerAfterSales", "priority"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customer-aftersales-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("customer", "customerAfterSales", "status"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customer-aftersales-owner": {
        label: "负责人",
        type: "autofill",
        submitConfig: {
            name: "owner.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customer-aftersales-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "creater.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },


    "service-revisit-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.customer().revisit.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 客户功能字典 - 名称
    "customerFunction-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    // 客户功能字典 - 键
    "customerFunction-key": {
        label: "键",
        type: "text",
        submitConfig: {
            name: "key",
            op: "cn",
            validate: null
        }
    },

    // 客户功能字典 - 类型
    "customerFunction-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{key: "0", value: "0"}, {key: "1", value: "1"}, {key: "2", value: "2"}, {key: "3", value: "3"}, {key: "4", value: "4"}],
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 客户功能字典 - 子类型
    "customerFunction-subtype": {
        label: "子类型",
        type: "select",
        submitConfig: {
            name: "subtype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{key: "0", value: "0"}, {key: "1", value: "1"}],
            keyPath: "key",
            valuePath: "value"
        }
    }
});
;

/* ===== js/condition/construction.js ===== */
Condition.addupRule("construction", {

    "orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "village-name": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "village",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseNumber-name": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "houseNumber",
            op: "cn",
            validate: null
        }
    },
    "designer": {
        label: "设计师",// 中文名
        type: "autofill",// 类型
        submitConfig: {// 向后台提交的配置
            name: "designer",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        // 校验规则
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "schedule": {
        label: "进度",
        type: "select",
        submitConfig: {
            name: "construction.cnid",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryConstructionNode,
            postData: {},
            listPath: "constructionNodes",
            keyPath: "cnid",
            valuePath: "name"
        }
    },
    "process": {
        label: "进度",
        type: "select",
        submitConfig: {
            name: "construction.process",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().construction.process.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "projectStatusFlag": {
        label: "完工状态",
        type: "select",
        submitConfig: {
            name: "projectStatus",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: [{
                key: "未完工",
                value: "未完工"
            }, {
                key: "已完工",
                value: "已完工"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "supervisor": {
        label: "监理",// 中文名
        type: "autofill",// 类型
        submitConfig: {// 向后台提交的配置
            name: "construction.supervisor",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        // 校验规则
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 3,
                "departmentType.name": "工程部"
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "acceptanceFlag": {
        label: "验收状态",
        type: "select",
        submitConfig: {
            name: "acceptanceFlag",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: [{
                key: "notAcceptanced",
                value: "未验收"
            }, {
                key: "acceptanced",
                value: "已验收"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "createTime": {
        label: "开工时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "construction.createTime",
            op: "between",
            validate: null
        }
    },
    "startTime": {
        label: "开工时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "construction.startTime",
            op: "between",
            validate: null
        }
    },
    "endTime": {
        label: "完工时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "construction.endTime",
            op: "between",
            validate: null
        }
    },
    "camera-deviceSerial": {
        label: "设备号",
        type: "text",
        submitConfig: {
            name: "deviceSerial",
            op: "cn",
            validate: null
        }
    },
    "camera-onlineStatus": {
        label: "在线状态",
        type: "select",
        submitConfig: {
            name: "onlineStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                key: "0",
                value: "未知"
            }, {
                key: "1",
                value: "在线"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "finishTime": {
        label: "验收时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "construction.finishTime",
            op: "between",
            validate: null
        }
    },
    "salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {// 向后台提交的配置
            name: "salesman",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "schedule-decoration-design-region": {
        label: "设计中心",
        type: "autofill",
        submitConfig: {// 向后台提交的配置
            name: "designerRegionId",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.communion.queryDepartmentByName,// 获取数据要调用的接口
            query: "dept.name",
            postData: {
                "dept.type.dtid": 1
            },// 获取数据时的请求参数
            listPath: "deptList",// 响应list的json路径
            keyPath: "no",// 用来向后台提交的字段的json路径
            valuePath: "name"// 用来在页面显示的字段的json路径
        }
    },
    "schedule-decoration-design-dept": {
        label: "设计部",
        type: "autofill",
        submitConfig: {
            name: "designerDepartmentId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 2
            },// 获取数据时的请求参数
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "schedule-decoration-status": {
        label: "订单状态",
        type: "select",
        submitConfig: {
            name: "decorationStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                "key": "0",
                "value": "初始"
            }, {
                "key": "1",
                "value": "开工"
            }, {
                "key": "2",
                "value": "完工"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "schedule-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "schedule-cid": {
        label: "工程编号",
        type: "text",
        submitConfig: {
            name: "cid",
            op: "eq",
            validate: {
                "reg": /^[0-9]*$/,
                "msg": "格式不正确, 请输入数字"
            }
        }
    },
    "schedule-startTime": {
        label: "开工时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "startTime",
            op: "between",
            validate: null
        }
    },
    "schedule-endTime": {
        label: "完工时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "endTime",
            op: "between",
            validate: null
        }
    },
    "schedule-enterTime": {
        label: "进场时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "enterTime",
            op: "between",
            validate: null
        }
    },
    "schedule-leaveTime": {
        label: "离场时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "leaveTime",
            op: "between",
            validate: null
        }
    },

    "drawLine-actualDate": {
        label: "放线时间",
        type: "datePicker",
        submitConfig: {
            name: "actualDate",
            op: "between",
            validate: null
        }
    },
    "drawLine-applayTime": {
        label: "申请时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "applayTime",
            op: "between",
            validate: null
        }
    },

    "drawLine-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("construction", "drawLine", "status"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    
    "info-isIssue": {
        label: "监理状态",
        type: "select",
        submitConfig: {
            name: "isIssue",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().constructionInfo.isIssue.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "info-isCheck": {
        label: "验房",
        type: "select",
        submitConfig: {
            name: "isIssue",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().constructionInfo.isCheck.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "info-keyTime": {
        label: "预交钥匙",
        type: "dateRangePicker",
        submitConfig: {
            name: "keyTime",
            op: "between",
            validate: null
        }
    },
    "info-drawlineTime": {
        label: "预计放线",
        type: "dateRangePicker",
        submitConfig: {
            name: "drawlineTime",
            op: "between",
            validate: null
        }
    },
    "info-finishTime": {
        label: "预计完工",
        type: "dateRangePicker",
        submitConfig: {
            name: "finishTime",
            op: "between",
            validate: null
        }
    },
    "info-designTime": {
        label: "预完设计",
        type: "dateRangePicker",
        submitConfig: {
            name: "designTime",
            op: "between",
            validate: null
        }
    },
    "info-issueTime": {
        label: "分配时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "issueTime",
            op: "between",
            validate: null
        }
    },
    "info-initDesignTime": {
        label: "初始设计完成",
        type: "dateRangePicker",
        submitConfig: {
            name: "initDesignTime",
            op: "between",
            validate: null
        }
    },
    "info-sdesignTimeRange": {
        label: "合同方案确认",
        type: "dateRangePicker",
        submitConfig: {
            name: "sdesignTimeRange",
            op: "between",
            validate: null
        }
    },
    "info-edesignTimeRange": {
        label: "放线方案确认",
        type: "dateRangePicker",
        submitConfig: {
            name: "edesignTimeRange",
            op: "eq",
            validate: null
        }
    },
    "diary-isUpload": {
        label: "是否上传图片",
        type: "select",
        submitConfig: {
            name: "isUpload",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().constructionDiary.isUpload.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "schedule-node-cnid": {
        label: "施工节点",
        type: "select",
        submitConfig: {
            name: "cnid",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryConstructionNode,
            postData: {},
            listPath: "constructionNodes",
            keyPath: "cnid",
            valuePath: "name"
        }
    },
    "schedule-status": {
        label: "环节状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            // 写死选项,不读constant字典(该字典键4~14为历史死值,且新增状态需页面同步)
            // status: 0=初始, 1=开工, 2=完工, 3=工费(未完工已开放工费)
            listPath: [{
                "key": "0",
                "value": "初始"
            }, {
                "key": "1",
                "value": "开工"
            }, {
                "key": "2",
                "value": "完工"
            }, {
                "key": "3",
                "value": "工费"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "schedule-planStatus": {
        label: "预估状态",
        type: "select",
        submitConfig: {
            name: "planStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().constructionSchedule.planStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "schedule-additemStatus": {
        label: "附加状态",
        type: "select",
        submitConfig: {
            name: "additemStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().constructionSchedule.additemStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
});
;

/* ===== js/condition/data.js ===== */
Condition.addupRule("data", {

    "worktype": {
        label: "工种",
        type: "select",
        submitConfig: {
            name: "workTypeName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.common.queryWorkType,
            postData: {},
            listPath: "workTypes",
            keyPath: "name",
            valuePath: "name"
        }
    },

    "unit-name": {
        label: "查询单位",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "serviceNode-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "serviceNode-type": {
        label: "节点类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().serviceNode.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "village-name": {
        label: "楼盘名称",
        type: "text",
        submitConfig: {
            name: "villageName",
            op: "cn",
            validate: null
        }
    },
    "village-developer": {
        label: "开发商",
        type: "text",
        submitConfig: {
            name: "developer",
            op: "cn",
            validate: null
        }
    },

    "village-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "village-deliveryStart": {
        label: "交付时间起始",
        type: "datePicker",
        submitConfig: {
            name: "deliveryTimeStart",
            op: "ge",
            validate: null
        }
    },

    "village-deliveryEnd": {
        label: "交付时间结束",
        type: "datePicker",
        submitConfig: {
            name: "deliveryTimeEnd",
            op: "le",
            validate: null
        }
    },

    "houseLa-name": {
        label: "户型名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "houseLa-village": {
        label: "楼盘名称",
        type: "text",
        submitConfig: {
            name: "villageName",
            op: "cn",
            validate: null
        }
    },
    "houseLa-layout": {
        label: "房型",
        type: "text",
        submitConfig: {
            name: "layout",
            op: "cn",
            validate: null
        }
    },
    "houseLa-area": {
        label: "面积",
        type: "select",
        submitConfig: {
            name: "area",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.building().buildingCustomer.area.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "receiptType-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "receiptType-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.data().receiptType.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    // 业务类型: -1通用 + decoration.typeness全量(对应装修单typeness), 与维护弹窗一致
    "receiptType-atttype": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{ key: "-1", value: "通用" }].concat(constant.decoration().decoration.typeness.datas),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "receiptType-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.data().receiptType.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "receiptType-fund": {
        label: "资金类型",
        type: "select",
        submitConfig: {
            name: "fund",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().receiptType.fund.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "receiptType-grade": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "grade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().receiptType.grade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "receiptType-kino": {
        label: "金蝶编号",
        type: "text",
        submitConfig: {
            name: "kino",
            op: "cn",
            validate: null
        }
    },
    "receiptType-kiname": {
        label: "金蝶名称",
        type: "text",
        submitConfig: {
            name: "kiname",
            op: "cn",
            validate: null
        }
    },
    "receiptType-kibalance": {
        label: "结算方式",
        type: "text",
        submitConfig: {
            name: "kibalance",
            op: "cn",
            validate: null
        }
    },
    "receiptType-bankno": {
        label: "银行账号",
        type: "text",
        submitConfig: {
            name: "bankno",
            op: "cn",
            validate: null
        }
    },
    "receiptType-assistant": {
        label: "辅核项",
        type: "text",
        submitConfig: {
            name: "assistant",
            op: "cn",
            validate: null
        }
    },
    "receiptType-value": {
        label: "POS值",
        type: "text",
        submitConfig: {
            name: "value",
            op: "cn",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.data().receiptType.fund.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "quotation-version-no": {
        label: "版本编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "quotation-version-name": {
        label: "版本名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "quotation-version-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.data().quotationVersion.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-version-split": {
        label: "拆单",
        type: "select",
        submitConfig: {
            name: "split",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("data", "quotationVersion", "split"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-functionArea-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "quotation-version": {
        label: "版本",
        type: "select",
        submitConfig: {
            name: "versionId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationVersion,
            postData: {},
            listPath: "quotationVersions",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "quotation-ctem-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "quotation-item-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "quotation-item-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "quotationTypeId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationType,
            postData: {},
            listPath: "quotationTypes",
            keyPath: "id",
            valuePath: "name"
        }
    },
    "quotation-item-classification": {
        label: "分类",
        type: "select",
        submitConfig: {
            name: "quotationClassificationId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationClassification,
            postData: {},
            listPath: "quotationClassifications",
            keyPath: "id",
            valuePath: "name"
        }
    },
    "quotation-item-bigcategory": {
        label: "大类",
        type: "select",
        submitConfig: {
            name: "quotationBigCategoryId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationBigCategory,
            postData: {},
            listPath: "quotationBigCategorys",
            keyPath: "id",
            valuePath: "name"
        }
    },
    "quotation-item-smallcategory": {
        label: "小类",
        type: "select",
        submitConfig: {
            name: "quotationSmallCategoryId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationSmallCategory,
            postData: {},
            listPath: "quotationSmallCategorys",
            keyPath: "id",
            valuePath: "name"
        }
    },
    "quotation-item-busi": {
        label: "业务",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().quotationItem.type.datas.slice(0, 5),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-item-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-price-createTime": {
        label: "创建时间",
        type: "select",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "quotation-normadd-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "quotation-normadd-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "quotation-normpack-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "quotation-normpack-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "model-no": {
        label: "型号",
        type: "text",
        submitConfig: {
            name: "materialModelNo",
            op: "cn",
            validate: null
        }
    },
    "model-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "materialModelName",
            op: "cn",
            validate: null
        }
    },
    "model-category": {
        label: "品类",
        type: "select",
        submitConfig: {
            name: "materialTypeId",
            op: "cn",
            validate: null
        },
        dataSource: {
            url: api.data.queryCategory,
            postData: {},
            listPath: "categorys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "model-brand": {
        label: "品牌",// 中文名
        type: "autofill",// 类型
        submitConfig: {// 向后台提交的配置
            name: "materialBrandName",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        // 校验规则
        },
        dataSource: { // 从后台取数据的各种配置
            url: api.data.queryBrandByPinyin, // 获取数据要调用的接口
            query: "brand.pinyin",
            postData: {}, // 获取数据时的请求参数
            listPath: "brands", // 响应list的json路径
            keyPath: "name", // 用来向后台提交的字段的json路径
            valuePath: "name" // 用来在页面显示的字段的json路径
        }
    },
    "model-righter": {
        label: "姓名",
        type: "autofill",
        submitConfig: {
            name: "userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": "主材部"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "goods-no": {
        label: "商品编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "cn",
            validate: null
        }
    },
    "goods-name": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "goods-name-one": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "goods-barcode": {
        label: "条形码",
        type: "text",
        submitConfig: {
            name: "barcode",
            op: "cn",
            validate: null
        }
    },
    "goods-gid": {
        label: "商品ID",
        type: "text",
        submitConfig: {
            name: "gid",
            op: "cn",
            validate: null
        }
    },
    // 商品/商品库的品类存的是名称, 故以名称为键
    "goods-category": {
        label: "品类",
        type: "select",
        submitConfig: {
            name: "category",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryCategory,
            postData: {},
            listPath: "categorys",
            keyPath: "name",
            valuePath: "name"
        }
    },
    "goods-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.data().goods.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "brand-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "brand-category": {
        label: "品类",
        type: "select",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.data.queryCategory,
            postData: {},
            listPath: "categorys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "brand-atttype": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                key: "0",
                value: "内销"
            }, {
                key: "1",
                value: "外销"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "brandPool-category": {
        label: "品类",
        type: "select",
        submitConfig: {
            name: "category.cid",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryCategory,
            postData: {},
            listPath: "categorys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "brandPool-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "brandPool-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "category-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "category-isCoupon": {
        label: "券标识",
        type: "select",
        submitConfig: {
            name: "isCoupon",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().category.isCoupon.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "category-isCount": {
        label: "统计标识 ",
        type: "select",
        submitConfig: {
            name: "isCount",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().category.isCount.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "goods-brand-name": {
        label: "商品品牌",
        type: "text",
        submitConfig: {
            name: "brand",
            op: "cn",
            validate: null
        }
    },
    "accessoriesType-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().accessoriesType.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "aoods-name": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "goods.name",
            op: "cn",
            validate: null
        }
    },
    "aoods-type": {
        label: "分类辅类",
        type: "text",
        submitConfig: {
            name: "accessoriesType.name",
            op: "cn",
            validate: null
        }
    },
    "aoods-type-sort": {
        label: "排序辅类",
        type: "text",
        submitConfig: {
            name: "sortType.name",
            op: "cn",
            validate: null
        }
    },
    "aoods-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "aoods-bompany": {
        label: "归属公司",
        type: "select",
        submitConfig: {
            name: "bompany",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    "aoods-atttype": {
        label: "归属类型",
        type: "select",
        submitConfig: {
            name: "atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                key: "0",
                value: "标准"
            }, {
                key: "1",
                value: "外辅"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },

    "soods-name": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "goods.name",
            op: "cn",
            validate: null
        }
    },
    "soods-quotation-item-name": {
        label: "报价名称",
        type: "text",
        submitConfig: {
            name: "quotationItem.name",
            op: "cn",
            validate: null
        }
    },
    "soods-quotation-version": {
        label: "报价版本",
        type: "select",
        submitConfig: {
            name: "quotationItem.quotationVersion.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationVersion,
            postData: {},
            listPath: "quotationVersions",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "soods-category": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "goods.category",
            op: "cn",
            validate: null
        },
    },
    "soods-brand": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "goods.brand",
            op: "cn",
            validate: null
        },
    },
    "soods-quotation-smallcategory": {
        label: "小类",
        type: "select",
        submitConfig: {
            name: "quotationSmallCategory.id",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationSmallCategory,
            postData: {},
            listPath: "quotationSmallCategorys",
            keyPath: "id",
            valuePath: "name"
        }
    },
    "soods-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "noods-no": {
        label: "编码",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },

    "noods-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "noods-calc": {
        label: "计算标识",
        type: "select",
        submitConfig: {
            name: "calc",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().noods.calc.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "noods-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "storehouse-no": {
        label: "库房编号",
        type: "text",
        submitConfig: {
            name: "code",
            op: "cn",
            validate: null
        }
    },

    "storehouse-name": {
        label: "仓库名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "storehouse-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "storehouse-righter": {
        label: "姓名",
        type: "autofill",
        submitConfig: {
            name: "userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "manifest-template-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "drawline-group-name": {
        label: "放线小组",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "construction-node-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "construction-node-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "construction-node-process": {
        label: "进度",
        type: "select",
        submitConfig: {
            name: "process",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().constructionNode.process.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "construction-node-proset": {
        label: "预派",
        type: "select",
        submitConfig: {
            name: "proset",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().constructionNode.proset.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "construction-node-mark": {
        label: "工程标识",
        type: "select",
        submitConfig: {
            name: "mark",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().constructionNode.mark.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "construction-node-kino": {
        label: "金蝶编号",
        type: "text",
        submitConfig: {
            name: "kino",
            op: "cn",
            validate: null
        }
    },
    "construction-node-kiname": {
        label: "金蝶名称",
        type: "text",
        submitConfig: {
            name: "kiname",
            op: "cn",
            validate: null
        }
    },
    "material-plan-node-type": {
        label: "维度",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().materialPlan.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "material-plan-node-action": {
        label: "动作",
        type: "select",
        submitConfig: {
            name: "action",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().materialPlan.action.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "material-plan-node-anchor": {
        label: "时间锚点",
        type: "select",
        submitConfig: {
            name: "anchor",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.construction().materialPlan.anchor.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "material-plan-node-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                "key": 0,
                "value": "启用"
            }, {
                "key": 1,
                "value": "停用"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "material-plan-node-categoryname": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "categoryName",
            op: "cn",
            validate: null
        }
    },
    "material-plan-node-brandname": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "brandName",
            op: "cn",
            validate: null
        }
    },
    "material-plan-node-nodename": {
        label: "施工节点",
        type: "text",
        submitConfig: {
            name: "nodeName",
            op: "cn",
            validate: null
        }
    },
    "construction-cost-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "task-name": {
        label: "任务名称",
        type: "text",
        submitConfig: {
            name: "taskName",
            op: "eq",
            validate: null
        }
    },

    "task-isShow": {
        label: "显示",
        type: "select",
        submitConfig: {
            name: "taskIsShow",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().task.isShow.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "task-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "taskStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "task-level": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "taskLevel",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().task.level.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "chart-no": {
        label: "编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "chart-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "chart-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().chart.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chart-level": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "level",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().chart.level.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "contract-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "contract-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "contract-atttype": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().contract.atttype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "signet-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "signet-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().signet.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "signet-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.data().signet.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "talking-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "talking-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().talking.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "talking-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "taskParam-module": {
        label: "模块",
        type: "select",
        submitConfig: {
            name: "module",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: [{
                key: "decoration",
                value: "装修"
            }, {
                key: "payment",
                value: "款项"
            }, {
                key: "sales",
                value: "销售"
            }, {
                key: "inventory",
                value: "仓储"
            }, {
                key: "construction",
                value: "工程"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "chating-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().chating.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "paymentType-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "paymentType-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().paymentType.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "paymentType-paytype": {
        label: "付款类型",
        type: "select",
        submitConfig: {
            name: "paytype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().paymentType.paytype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "paymentType-bustype": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "bustype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().paymentType.bustype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "paymentType-kiname": {
        label: "金蝶名称",
        type: "text",
        submitConfig: {
            name: "kiname",
            op: "cn",
            validate: null
        }
    },
    "paymentType-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().paymentType.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "custype-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "custype-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().custype.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "custype-no": {
        label: "商户号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "cn",
            validate: null
        }
    },
    "custype-agent": {
        label: "机构号",
        type: "text",
        submitConfig: {
            name: "agent",
            op: "cn",
            validate: null
        }
    },
    "custype-phone": {
        label: "手机号",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "cn",
            validate: null
        }
    },
    "custype-wxapp": {
        label: "小程序appid",
        type: "text",
        submitConfig: {
            name: "wxapp",
            op: "cn",
            validate: null
        }
    },
    "custype-atttype": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.payment().receipt.paymentType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "custype-dgrade": {
        label: "装修等级",
        type: "select",
        submitConfig: {
            name: "dgrade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().custype.dgrade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "custype-sgrade": {
        label: "销售等级",
        type: "select",
        submitConfig: {
            name: "sgrade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().custype.sgrade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "custype-platform": {
        label: "支付平台",
        type: "select",
        submitConfig: {
            name: "platform",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().custype.platform.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "constant-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "decoration-matching-name": {
        label: "类型名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "decoration-matching-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoration-matching-typeness": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "typeness",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryDecorationAtttype,
            postData: {},
            listPath: "decorationAtttypes",
            keyPath: "key",
            valuePath: "name"
        }
    },

    "decoration-matching-isShow": {
        label: "显示",
        type: "select",
        submitConfig: {
            name: "isShow",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().decorationMatching.isShow.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoration-busitype-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoration-busitype-name": {
        label: "类型名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "decoration-busitype-alias": {
        label: "上级",
        type: "text",
        submitConfig: {
            name: "alias",
            op: "cn",
            validate: null
        }
    },

    "decoration-busitype-outside": {
        label: "三方标识",
        type: "select",
        submitConfig: {
            name: "outside",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().decorationBusitype.outside.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoration-busitype-isRefer": {
        label: "推荐标识",
        type: "select",
        submitConfig: {
            name: "isRefer",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().decorationBusitype.isRefer.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoration-busitype-isAward": {
        label: "奖励标识",
        type: "select",
        submitConfig: {
            name: "isAward",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().decorationBusitype.isAward.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoration-busitype-isMember": {
        label: "会员标识",
        type: "select",
        submitConfig: {
            name: "isMember",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: Constant().datas("data", "decorationBusitype", "isMember"),
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoration-busitype-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().decorationBusitype.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "constant-module": {
        label: "模块",
        type: "text",
        submitConfig: {
            name: "module",
            op: "cn",
            validate: null
        }
    },
    "constant-field": {
        label: "字段",
        type: "text",
        submitConfig: {
            name: "field",
            op: "cn",
            validate: null
        }
    },
    "constant-key": {
        label: "键",
        type: "text",
        submitConfig: {
            name: "key",
            op: "cn",
            validate: null
        }
    },
    "surveyTemplate-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "surveyTemplate-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().surveyTemplate.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "assistance-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "assistance-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().assistance.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "assistance-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "normood-quotationItem": {
        label: "报价项",
        type: "text",
        submitConfig: {
            name: "quotationItem.name",
            op: "eq",
            validate: null
        }
    },

    "normood-quotation-version": {
        label: "报价版本",
        type: "select",
        submitConfig: {
            name: "quotationItem.quotationVersion.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationVersion,
            postData: {},
            listPath: "quotationVersions",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "normood-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "normood-no": {
        label: "编号",
        type: "text",
        submitConfig: {
            name: "quotationItem.no",
            op: "eq",
            validate: null
        }
    },
    "normood-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().normood.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "normrice-quotationItem": {
        label: "报价项",
        type: "text",
        submitConfig: {
            name: "quotationItem.name",
            op: "eq",
            validate: null
        }
    },

    "normrice-quotation-version": {
        label: "报价版本",
        type: "select",
        submitConfig: {
            name: "quotationItem.quotationVersion.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationVersion,
            postData: {},
            listPath: "quotationVersions",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "normrice-constructionNode": {
        label: "施工节点",
        type: "text",
        submitConfig: {
            name: "constructionNode.name",
            op: "eq",
            validate: null
        }
    },
    "normrice-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().normood.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "constructionPaceNode-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "constructionPaceNode-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().constructionPaceNode.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    // 工程进度/工期共用: -1通用 + decoration.typeness全量
    "construction-typeness": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "typeness",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{ key: "-1", value: "通用" }].concat(constant.decoration().decoration.typeness.datas),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "label-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().label.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "label-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "constructionPace-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "constructionPace-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().constructionPaceNode.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "bankAccount-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "bankAccount-bankNo": {
        label: "卡号",
        type: "text",
        submitConfig: {
            name: "bankNo",
            op: "eq",
            validate: null
        }
    },
    "flowpath-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "flowpath-no": {
        label: "编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "cn",
            validate: null
        }
    },
    "flowpath-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "bankAccount-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().bankAccount.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    
    "construction-period-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "goodsKind-no": {
        label: "编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },

    "goodsKind-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "goodsKind-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().goodsKind.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "inspect-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "inspect-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().inspect.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "goodsRecord-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.data().goodsRecord.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "goodsRecord-operator": {
        label: "操作人",
        type: "autofill",
        submitConfig: {
            name: "operator.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {"user.status":"0" },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "goodsRecord-operateTime": {
        label: "操作时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "operateTime",
            op: "between",
            validate: null
        }
    },

    "normtime-quotationItem": {
        label: "报价项",
        type: "text",
        submitConfig: {
            name: "quotationItem.name",
            op: "eq",
            validate: null
        }
    },

    "normtime-quotation-version": {
        label: "报价版本",
        type: "select",
        submitConfig: {
            name: "quotationItem.quotationVersion.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationVersion,
            postData: {},
            listPath: "quotationVersions",
            keyPath: "no",
            valuePath: "name"
        }
    },

    "normtime-constructionNode": {
        label: "施工节点",
        type: "text",
        submitConfig: {
            name: "constructionNode.name",
            op: "eq",
            validate: null
        }
    },

    "normtime-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().normtime.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "quotationNamingRule-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "quotationNamingRule-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{key: "0", value: "预留"}, {key: "3", value: "附加项"}],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotationNamingRule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decorationMeasureRule-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "decorationMeasureRule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "holiday-period": {
        label: "年份",
        type: "text",
        submitConfig: {
            name: "period",
            op: "eq",
            validate: null
        }
    },
    "holiday-startTime": {
        label: "开始时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "startTime",
            op: "between",
            validate: null
        }
    },
    "holiday-endTime": {
        label: "结束时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "endTime",
            op: "between",
            validate: null
        }
    },

    // 报价规格 - 名称
    "quotation-format-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    // 报价规格 - 规格
    "quotation-format-format": {
        label: "规格",
        type: "text",
        submitConfig: {
            name: "format",
            op: "cn",
            validate: null
        }
    },

    // 报价规格 - 工种
    "quotation-format-workType": {
        label: "工种",
        type: "select",
        submitConfig: {
            name: "workType.id",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.common.queryWorkType,
            postData: {},
            listPath: "workTypes",
            keyPath: "id",
            valuePath: "name"
        }
    },

    // 报价规格 - 类型
    "quotation-format-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationType,
            postData: {},
            listPath: "quotationTypes",
            keyPath: "id",
            valuePath: "name"
        }
    },

    // 报价规格 - 状态
    "quotation-format-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().format.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-format-classification": {
        label: "分类",
        type: "select",
        submitConfig: {
            name: "quotationClassificationId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationClassification,
            postData: {},
            listPath: "quotationClassifications",
            keyPath: "id",
            valuePath: "name"
        }
    },
    "quotation-format-bigcategory": {
        label: "大类",
        type: "select",
        submitConfig: {
            name: "quotationBigCategoryId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationBigCategory,
            postData: {},
            listPath: "quotationBigCategorys",
            keyPath: "id",
            valuePath: "name"
        }
    },
    "quotation-format-smallcategory": {
        label: "小类",
        type: "select",
        submitConfig: {
            name: "quotationSmallCategoryId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.quotation.queryQuotationSmallCategory,
            postData: {},
            listPath: "quotationSmallCategorys",
            keyPath: "id",
            valuePath: "name"
        }
    },
});
;

/* ===== js/condition/decoration.js ===== */
// 活动物品查询条件(全类型: 券/物品/额度系), 抽奖券(no=LT前缀)同池可查
var decorationActivityItemTypeDatas = [
    { key: 0, value: "券" },
    { key: 1, value: "物品" },
    { key: 10, value: "优惠额度-券" },
    { key: 11, value: "优惠额度-物品" },
    { key: 12, value: "优惠额度-红包" },
    { key: 20, value: "抽奖券" }
];

Condition.addupRule("decoration", {

    "orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "decoration.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "decoration.village.no",
            op: "eq ",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        },
        detail: {
            url: api.index.village4condition.url,
            content: "layerPopUp",
            key: "no",
            value: "name"
        }
    },
    "houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "decoration.house.houseNumber",
            op: "cn",
            validate: null
        }
    },
    "houseArea": {
        label: "面积",
        type: "text",
        submitConfig: {
            name: "decoration.houseArea",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "decoration.designer.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        },
        detail: {
            url: api.index.user4condition.url,
            content: "layerPopUp",
            key: "userId",
            value: "currentName"
        }
    },
    "salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {
            name: "decoration.salesman.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        },
        detail: {
            url: api.index.user4condition.url,
            content: "layerPopUp",
            key: "userId",
            value: "currentName"
        }
    },
    "quoter": {
        label: "报价员",
        type: "autofill",
        submitConfig: {
            name: "decoration.quoter.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "escorter": {
        label: "方案设计",
        type: "autofill",
        submitConfig: {
            name: "decoration.escorter.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "materialer": {
        label: "跟单员",
        type: "autofill",
        submitConfig: {
            name: "decoration.materialer.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "supervisor": {
        label: "监理",
        type: "autofill",
        submitConfig: {
            name: "decoration.supervisor.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": "工程部"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "auditor": {
        label: "审核人",
        type: "autofill",
        submitConfig: {
            name: "auditer",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": "职能部"
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "type": {
        label: "订单类型",
        type: "select",
        submitConfig: {
            name: "decoration.orderType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryDecorationAtttype,
            postData: {},
            listPath: "decorationAtttypes",
            keyPath: "key",
            valuePath: "name"
        }
    },
    "salesType": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "decoration.busitype.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.busitype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseClass": {
        label: "房屋类型",
        type: "select",
        submitConfig: {
            name: "decoration.houseClass",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.houseClass.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseType": {
        label: "房屋类别",
        type: "text",
        submitConfig: {
            name: "decoration.houseType",
            op: "eq",
            validate: null
        }
    },
    "grade": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "decoration.grade",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.grade.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "design-region": {
        label: "设计中心",
        type: "autofill",
        submitConfig: {
            name: "decoration.designer.region.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 1
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        },
        detail: {
            url: api.index.department4condition.url,
            content: "layerPopUp",
            data: {
                "dept.type.dtid": 1
            },
            key: "no",
            value: "name"
        }
    },
    "design-dept": {
        label: "设计部",
        type: "autofill",
        submitConfig: {
            name: "decoration.designer.department.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 2
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "sales-region": {
        label: "业务中心",
        type: "autofill",
        submitConfig: {
            name: "decoration.salesman.region.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 3
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "sales-dept": {
        label: "业务部",
        type: "autofill",
        submitConfig: {
            name: "decoration.salesman.department.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 0
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "cross-company-design-region": {
        label: "设计中心",
        type: "autofill",
        submitConfig: {
            name: "decoration.designer.region.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 1,
                "dept.company": 0
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "cross-company-design-dept": {
        label: "设计部",
        type: "autofill",
        submitConfig: {
            name: "decoration.designer.department.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 2,
                "dept.company": 0
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "cross-company-sales-region": {
        label: "业务中心",
        type: "autofill",
        submitConfig: {
            name: "decoration.salesman.region.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 3,
                "dept.company": 0
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "cross-company-sales-dept": {
        label: "业务部",
        type: "autofill",
        submitConfig: {
            name: "decoration.salesman.department.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 0,
                "dept.company": 0
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.createTime.range",
            op: "cn",
            validate: null
        }
    },
    "issueTime": {
        label: "分尺时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.issueTime.range",
            op: "cn",
            validate: null
        }
    },
    "meetTime": {
        label: "到店时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.meetTime.range",
            op: "cn",
            validate: null
        }
    },
    "measureTime": {
        label: "量尺时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.measureTime.range",
            op: "cn",
            validate: null
        }
    },
    "belongTime": {
        label: "变更时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.belongTime.range",
            op: "cn",
            validate: null
        }
    },
    "depositTime": {
        label: "定金时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.depositTime.range",
            op: "cn",
            validate: null
        }
    },
    "precontractTime": {
        label: "预签时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.precontractTime.range",
            op: "cn",
            validate: null
        }
    },
    "sdesignTime": {
        label: "合同确认",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.sdesignTime.range",
            op: "between",
            validate: null
        }
    },
    "edesignTime": {
        label: "放线确认",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.edesignTime.range",
            op: "between",
            validate: null
        }
    },
    "designTime": {
        label: "设计时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.designTime.range",
            op: "between",
            validate: null
        }
    },
    "signTime": {
        label: "签单时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.signTime.range",
            op: "cn",
            validate: null
        }
    },
    "recontractTime": {
        label: "重签时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.recontractTime.range",
            op: "cn",
            validate: null
        }
    },
    "accountTime": {
        label: "决算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.accountTime.range",
            op: "cn",
            validate: null
        }
    },
    "auditTime": {
        label: "审核时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "auditTime",
            op: "cn",
            validate: null
        }
    },
    "balanceTime": {
        label: "内决时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.balanceTime.range",
            op: "cn",
            validate: null
        }
    },
    "terminalTime": {
        label: "终止时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "decoration.terminalTime.range",
            op: "cn",
            validate: null
        }
    },
    "balanceStatus": {
        label: "内决状态",
        type: "select",
        submitConfig: {
            name: "decoration.balanceStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.balanceStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "status": {
        label: "订单状态",
        type: "select",
        submitConfig: {
            name: "decoration.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "designStatus": {
        label: "设计状态",
        type: "select",
        submitConfig: {
            name: "decoration.designStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.designStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "sourceStatus": {
        label: "确认状态",
        type: "select",
        submitConfig: {
            name: "decoration.sourceStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.sourceStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "projectStatus": {
        label: "工程状态",
        type: "selectCaching",
        submitConfig: {
            name: "decoration.projectStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryConstructionNode,
            postData: {},
            listPath: "constructionNodes",
            keyPath: "cnid",
            valuePath: "name",
            appresult: [{
                "cnid": 0,
                "name": "初始"
            }, {
                "cnid": 1,
                "name": "开工"
            }, {
                "cnid": 2,
                "name": "完工"
            }]
        }
    },
    "auditStatus": {
        label: "审核状态",
        type: "select",
        submitConfig: {
            name: "auditStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().audit.auditStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customerPhone": {
        label: "客户电话",
        type: "text",
        submitConfig: {
            name: "customerPhone",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            },
            alone: true
        }
    },
    "customerName": {
        label: "客户姓名",
        type: "text",
        submitConfig: {
            name: "decoration.customer.name",
            op: "cn"
        }
    },
    "company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "decoration.company",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "repairStatus": {
        label: "保修状态",
        type: "select",
        submitConfig: {
            name: "decoration.repairStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.repairStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "measure-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("decoration", "measure", "status"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "measure-actualDate": {
        label: "量尺时间",
        type: "datePicker",
        submitConfig: {
            name: "actualDate",
            op: "between",
            validate: null
        }
    },
    "measure-applayTime": {
        label: "申请时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "applayTime",
            op: "between",
            validate: null
        }
    },
    "decorationAccount-isAffirm": {
        label: "客户确认",
        type: "select",
        submitConfig: {
            name: "decorationAccount.isAffirm",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                "key": "0",
                "value": "初始"
            }, {
                "key": "1",
                "value": "确认"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decorationAccount-name": {
        label: "决算名称",
        type: "text",
        submitConfig: {
            name: "decorationAccount.name",
            op: "cn",
            validate: null
        }
    },

    // 装修功能字典 - 名称
    "decorationFunction-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    // 装修功能字典 - 键
    "decorationFunction-key": {
        label: "键",
        type: "text",
        submitConfig: {
            name: "key",
            op: "cn",
            validate: null
        }
    },

    // 装修功能字典 - 类型
    "decorationFunction-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{key: "0", value: "0"}, {key: "1", value: "1"}, {key: "2", value: "2"}, {key: "3", value: "3"}, {key: "4", value: "4"}, {key: "5", value: "5"}, {key: "6", value: "6"}, {key: "7", value: "7"}],
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 装修功能字典 - 子类型
    "decorationFunction-subtype": {
        label: "子类型",
        type: "select",
        submitConfig: {
            name: "subtype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{key: "0", value: "0"}, {key: "1", value: "1"}],
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 多选: 装修状态(constant字典)/工程状态(施工节点, 页面列语义=decoration.projectStatus)
    "statuses": {
        label: "装修状态",
        type: "selectMultiple",
        submitConfig: {
            name: "decoration.statuses",
            op: "in",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "projectStatuses": {
        label: "工程状态",
        type: "selectMultiple",
        submitConfig: {
            name: "decoration.projectStatuses",
            op: "in",
            validate: null
        },
        dataSource: {
            url: api.data.queryConstructionNode,
            postData: {},
            listPath: "constructionNodes",
            keyPath: "cnid",
            valuePath: "name",
            appresult: [{
                "cnid": 0,
                "name": "初始"
            }, {
                "cnid": 1,
                "name": "开工"
            }, {
                "cnid": 2,
                "name": "完工"
            }]
        }
    },

    // 活动物品查询条件(键带全名前缀并入decoration模块, 页面引用全名不变), 抽奖券(no=LT前缀)同池可查
    "decorationActivityItem-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "decorationActivityItem.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "decorationActivityItem-no": {
        label: "券编码",
        type: "text",
        submitConfig: {
            name: "decorationActivityItem.no",
            op: "eq",
            validate: null
        }
    },
    "decorationActivityItem-activityName": {
        label: "活动名称",
        type: "text",
        submitConfig: {
            name: "decorationActivityItem.activityName",
            op: "like",
            validate: null
        }
    },
    "decorationActivityItem-activityItemName": {
        label: "奖励名称",
        type: "text",
        submitConfig: {
            name: "decorationActivityItem.activityItemName",
            op: "like",
            validate: null
        }
    },
    "decorationActivityItem-state": {
        label: "券状态",
        type: "select",
        submitConfig: {
            name: "decorationActivityItem.state",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                { key: 0, value: "初始" },
                { key: 1, value: "失效" },
                { key: 2, value: "已领" },
                { key: 3, value: "退货" },
                { key: 10, value: "已领" },
                { key: 11, value: "抽奖" }
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decorationActivityItem-type": {
        label: "物品类型",
        type: "select",
        submitConfig: {
            name: "decorationActivityItem.type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: decorationActivityItemTypeDatas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decorationActivityItem-atttype": {
        label: "线上线下",
        type: "select",
        submitConfig: {
            name: "decorationActivityItem.atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                { key: 0, value: "线下" },
                { key: 1, value: "线上" }
            ],
            keyPath: "key",
            valuePath: "value"
        }
    }
});
;

/* ===== js/condition/information.js ===== */
Condition.addupRule("information", {

    "v-activity-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "v-activity-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "v-prize-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "v-prize-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "v-ticket-no": {
        label: "活动票号",
        type: "text",
        submitConfig: {
            name: "tno",
            op: "eq",
            validate: null
        }
    },
    "v-ticket-name": {
        label: "姓名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "v-ticket-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "v-payment-no": {
        label: "会员号",
        type: "text",
        submitConfig: {
            name: "mno",
            op: "eq",
            validate: null,
        }
    },
    "v-payment-brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "brand",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.data.queryBrandByPinyin,// 获取数据要调用的接口
            query: "brand.pinyin",
            postData: {},// 获取数据时的请求参数
            listPath: "brands",// 响应list的json路径
            keyPath: "name",// 用来向后台提交的字段的json路径
            valuePath: "name"// 用来在页面显示的字段的json路径
        }
    },
    "v-payment-creater-name": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "creater",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "0"
            },
            listPath: "userBases",
            keyPath: "userId",
            valuePath: "currentName"
        }
    },

    "award-no": {
        label: "物品编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "cn",
            validate: null
        }
    },
    "award-name": {
        label: "物品名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "awardStock-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.information().awardStock.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "awardStock-subtype": {
        label: "子类",
        type: "select",
        submitConfig: {
            name: "subtype",
            op: "op",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.information().awardStock.subtype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "awardStock-room": {
        label: "库房信息",
        type: "select",
        submitConfig: {
            name: "storeroom",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.information().awardStock.storeroom.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "awardStock-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.information().awardStock.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "awardRecord-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: null
        }
    },
    "awardRecord-name": {
        label: "物品名称",
        type: "text",
        submitConfig: {
            name: "awardStock.name",
            op: "cn",
            validate: null
        }
    },
    "awardRecord-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.information().awardRecord.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "awardRecord-onetype": {
        label: "一类",
        type: "select",
        submitConfig: {
            name: "onetype",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.information().awardRecord.onetype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "awardRecord-subtype": {
        label: "子类",
        type: "select",
        submitConfig: {
            name: "subtype",
            op: "op",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.information().awardRecord.subtype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "awardRecord-recordTime": {
        label: "记录时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "awardRecordTimeDateRange",
            op: "cn",
            validate: null
        }
    },

    "activity-name": {
        label: "名称", // 中文名
        type: "text", // 类型
        submitConfig: { // 向后台提交的配置
            name: "name", // 接口中的参数名
            op: "cn", // 查询方式
            validate: null
        // 校验规则
        }
    },
    "activity-status": {
        label: "状态", // 中文名
        type: "select", // 类型
        submitConfig: { // 向后台提交的配置
            name: "status", // 接口中的参数名
            op: "eq", // 查询方式
            validate: null
        // 校验规则
        },
        dataSource: { // 从后台取数据的各种配置
            url: null, // 获取数据要调用的接口
            postData: null, // 获取数据时的请求参数
            listPath: [{
                key: "0",
                value: "\u6709\u6548"
            }, {
                key: "1",
                value: "\u65e0\u6548"
            }], // 响应list的json路径
            keyPath: "key", // 用来向后台提交的字段的json路径
            valuePath: "value" // 用来在页面显示的字段的json路径
        }
    },
    "activity-type": {
        label: "类型", // 中文名
        type: "select", // 类型
        submitConfig: { // 向后台提交的配置
            name: "type", // 接口中的参数名
            op: "eq", // 查询方式
            validate: null
        // 校验规则
        },
        dataSource: { // 从后台取数据的各种配置
            url: null, // 获取数据要调用的接口
            postData: null, // 获取数据时的请求参数
            listPath: constant.information().activity.type.datas, // 响应list的json路径
            keyPath: "key", // 用来向后台提交的字段的json路径
            valuePath: "value" // 用来在页面显示的字段的json路径
        }
    },

    "notice-theme": {
        label: "主题", // 中文名
        type: "text", // 类型
        submitConfig: { // 向后台提交的配置
            name: "theme", // 接口中的参数名
            op: "cn", // 查询方式
            validate: null
        // 校验规则
        }
    },
    "notice-creater-name": {
        label: "发布人",
        type: "autofill",
        submitConfig: {
            name: "creater",// 后台判断匹配
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "notice-dateTime": {
        label: "时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "dateRange",
            op: "cn",
            validate: null
        }
    },

    "plan-task": {
        label: "任务名称",
        type: "select",
        submitConfig: {
            name: "taskName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryTask,
            postData: {
                "task.level": 0
            },
            listPath: "tasks",
            keyPath: "tid",
            valuePath: "name"
        }
    },
    "plan-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "planTimeDateRange",
            op: "cn",
            validate: null
        }
    },
    "plan-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.information().plan.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "worksheet-code": {
        label: "单号",
        type: "text",
        submitConfig: {
            name: "code",
            op: "eq",
            validate: null
        }
    },
    "worksheet-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.information().worksheet.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "worksheet-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "creater",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "worksheet-handler": {
        label: "处理人",
        type: "autofill",
        submitConfig: {
            name: "handler",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "award-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.information().awardPurchase.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "awardPurchase-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTimeAwardPurchase",
            op: "cn",
            validate: null
        }
    },
    "awardPurchase-purchaseTime": {
        label: "采购时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "purchaseTimeAwardPurchase",
            op: "cn",
            validate: null
        }
    },
    "awardPurchase-instoreTime": {
        label: "入库时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "instoreTimeAwardPurchase",
            op: "cn",
            validate: null
        }
    },
    "awardPurchase-name": {
        label: "物品名称",
        type: "text",
        submitConfig: {
            name: "awardStock.name",
            op: "cn",
            validate: null
        }
    },
    "awardPurchase-no": {
        label: "物品编号",
        type: "text",
        submitConfig: {
            name: "awardStock.no",
            op: "eq",
            validate: null
        }
    },
    "awardPurchase-activity": {
        label: "活动名称",
        type: "text",
        submitConfig: {
            name: "activity",
            op: "eq",
            validate: null
        }
    },
    "awardPurchase-dept": {
        label: "部门名称",
        type: "text",
        submitConfig: {
            name: "dept",
            op: "eq",
            validate: null
        }
    },
    "awardPurchase-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "awardStock.type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: null,
            listPath: constant.information().awardStock.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

});
;

/* ===== js/condition/inventory.js ===== */
Condition.addupRule("inventory", {
    /* -------辅料单--------- */
    "accessories-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "accessories-no": {
        label: "辅料单号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "accessories-createrName": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "createrName",// 后台判断匹配
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "accessories-approverName": {
        label: "审批人",
        type: "autofill",
        submitConfig: {
            name: "approverName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "accessories-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validate: null
        }
    },
    "accessories-deliveTime": {
        label: "送货时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "deliveTime",
            op: "cn",
            validate: null
        }
    },
    "accessories-receiveTime": {
        label: "到货时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "receiveTime",
            op: "cn",
            validate: null
        }
    },
    "accessories-balanceTime": {
        label: "结算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "balanceTime",
            op: "cn",
            validate: null
        }
    },
    "accessories-approverTime": {
        label: "审批时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "approverTime",
            op: "between",
            validate: null
        }
    },
    "accessories-stauts": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().accessories.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "accessories-assignFlag": {
        label: "配送状态",
        type: "select",
        submitConfig: {
            name: "assignFlag",
            op: "eq",
            validate: null
        },
        dataSource: {
            // 配送执行线四态; 用 Constant().datas 取值, 缺字典时为空列表, 不影响整个条件文件装载
            listPath: Constant().datas("inventory", "accessories", "assignFlag"),
            postData: {},
            keyPath: "key",
            valuePath: "value"
        }
    },
    "accessories-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().accessories.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    /* -------外辅单--------- */
    "occessories-no": {
        label: "外辅单号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "occessories-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().occessories.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "occessories-isEnter": {
        label: "可进园区",
        type: "select",
        submitConfig: {
            name: "isEnter",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().occessories.isEnter.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "occessories-isLift": {
        label: "有无电梯",
        type: "select",
        submitConfig: {
            name: "isLift",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().occessories.isLift.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "occessories-supplier": {
        label: "厂商",
        type: "autofill",
        submitConfig: {
            name: "supplier",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.querySupplierByPinyin,
            postData: {
                "user.status": 0
            },
            listPath: "suppliers",
            keyPath: "uid",
            valuePath: "userName",
            query: "supplier.pinYin"
        }
    },

    /* ---------采购单-------- */
    "purchase-no": {
        label: "采购单号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "cn",
            validate: null
        }
    },
    "purchase-createName": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "purchaseUserName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "purchase-createTime": {
        label: "创建时间",
        type: "datePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "purchase-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "purchaseStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().purchase.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "purchase-balanceStatus": {
        label: "结算状态",
        type: "select",
        submitConfig: {
            name: "purchaseBalanceStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().purchaseBalance.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    /* ---------货单---------- */
    "manifest-code": {
        label: "货单号",
        type: "text",
        submitConfig: {
            name: "code",
            op: "eq",
            validata: null
        }
    },
    "manifest-createTime": {
        label: "创建时间",
        type: "datePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validata: null
        }
    },
    "manifest-manifestTime": {
        label: "货单时间",
        type: "datePicker",
        submitConfig: {
            name: "manifestTime",
            op: "between",
            validata: null
        }
    },
    "manifest-manifestType": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "manifestType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().manifest.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "manifest-manifestStatus": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "manifestStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.inventory().manifest.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    /* --------------库存------------- */
    "goods-name": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "goods.name",
            op: "cn",
            validate: null
        }
    },
    "goods-barcode": {
        label: "条形码",
        type: "text",
        submitConfig: {
            name: "barcode",
            op: "cn",
            validate: null
        }
    },
    "goods-status": {
        label: "商品状态",
        type: "select",
        submitConfig: {
            name: "goods.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "storehouse-name": {
        label: "仓库名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "storehouse-status": {
        label: "仓库状态",
        type: "select",
        submitConfig: {
            name: "storehouse.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.inventory().storehouse.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "goods-goodsName": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "goodsName",
            op: "cn",
            validate: null
        }
    },
    "brand-name": {
        label: "商品品牌",
        type: "text",
        submitConfig: {
            name: "brand",
            op: "cn",
            validate: null
        }
    },

});
;

/* ===== js/condition/logger.js ===== */


Condition.addupRule("log", {

    "loginId": {
        label: "帐号",
        type: "text",
        submitConfig: {
            name: "loginId",
            op: "eq",
            validate: null
        }
    },
    "sourceIp": {
        label: "IP",
        type: "text",
        submitConfig: {
            name: "sourceIp",
            op: "eq",
            validate: null
        }
    },
    "loginTime": {
        label: "登录时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "loginTime",
            op: "between",
            validate: null
        }
    },
    "successFlag": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "successFlag",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {key: "1", value: "成功"},
                {key: "0", value: "失败"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },

    // ===== loginLog 扩展条件（Phase 8）=====
    "loginOperateType": {
        label: "登录方式",
        type: "select",
        submitConfig: { name: "operateType", op: "eq", validate: null },
        dataSource: {
            url: null, postData: null,
            listPath: [
                {key: "PASSWORD", value: "密码"},
                {key: "AUTHCODE", value: "验证码"},
                {key: "PHONE", value: "手机验证码"},
                {key: "CHANGE", value: "切换公司"},
                {key: "UPDATE", value: "刷新令牌"}
            ],
            keyPath: "key", valuePath: "value"
        }
    },
    "loginResultState": {
        label: "结果(三态)",
        type: "select",
        submitConfig: { name: "resultState", op: "eq", validate: null },
        dataSource: {
            url: null, postData: null,
            listPath: [
                {key: "0", value: "成功"},
                {key: "1", value: "失败"},
                {key: "2", value: "异常"}
            ],
            keyPath: "key", valuePath: "value"
        }
    },

    // ===== actionLog 专用条件（Phase 2）=====
    "actionUserId": {
        label: "操作人账号",
        type: "text",
        submitConfig: {
            name: "createUserId",
            op: "eq",
            validate: null
        }
    },
    "actionUserName": {
        label: "操作人姓名",
        type: "text",
        submitConfig: {
            name: "createUser",
            op: "cn",
            validate: null
        }
    },
    "actionName": {
        label: "接口名",
        type: "text",
        submitConfig: {
            name: "actionName",
            op: "cn",
            validate: null
        }
    },
    "actionModule": {
        label: "业务模块",
        type: "select",
        submitConfig: {
            name: "moduleId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {key: "decoration", value: "装修订单"},
                {key: "quotation", value: "报价"},
                {key: "construction", value: "施工"},
                {key: "customer", value: "客户"},
                {key: "balance", value: "结算"},
                {key: "payment", value: "款项"},
                {key: "material", value: "主材"},
                {key: "sales", value: "销售"},
                {key: "personel", value: "人员"},
                {key: "system", value: "系统"},
                {key: "approval", value: "审批"},
                {key: "information", value: "信息"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "actionOperateType": {
        label: "操作类型",
        type: "select",
        submitConfig: {
            name: "operateType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {key: "ADD", value: "新增"},
                {key: "UPDATE", value: "修改"},
                {key: "DELETE", value: "删除"},
                {key: "QUERY", value: "查询"},
                {key: "EXPORT", value: "导出"},
                {key: "LOGIN", value: "登录"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "actionResultState": {
        label: "结果",
        type: "select",
        submitConfig: {
            name: "resultState",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {key: "0", value: "成功"},
                {key: "1", value: "失败"},
                {key: "2", value: "异常"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "actionTime": {
        label: "操作时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "actionIp": {
        label: "来源IP",
        type: "text",
        submitConfig: {
            name: "ip",
            op: "eq",
            validate: null
        }
    },
    "actionBusinessId": {
        label: "业务对象ID",
        type: "text",
        submitConfig: {
            name: "businessId",
            op: "eq",
            validate: null
        }
    },

    // ===== 客户电话查询日志条件（Phase 7）=====
    "customerLog-cid": {
        label: "客户ID",
        type: "text",
        submitConfig: { name: "cid", op: "eq", validate: null }
    },
    "customerLog-operateTime": {
        label: "查询时间",
        type: "dateRangePicker",
        submitConfig: { name: "operateTime", op: "between", validate: null }
    },
    "customerLog-operateUserId": {
        label: "操作人账号",
        type: "text",
        submitConfig: { name: "operateUserId", op: "eq", validate: null }
    },

    // ===== 图纸下载日志条件（Phase 7）=====
    "decorationLog-orderId": {
        label: "订单号",
        type: "text",
        submitConfig: { name: "orderId", op: "eq", validate: null }
    },
    "decorationLog-dpId": {
        label: "图纸ID",
        type: "text",
        submitConfig: { name: "dpId", op: "eq", validate: null }
    },
    "decorationLog-operateTime": {
        label: "下载时间",
        type: "dateRangePicker",
        submitConfig: { name: "operateTime", op: "between", validate: null }
    },
    "decorationLog-operateUserId": {
        label: "操作人账号",
        type: "text",
        submitConfig: { name: "operateUserId", op: "eq", validate: null }
    },

    // ===== 金蝶同步日志条件（Phase 7）=====
    "kingdeeSyncLog-orderId": {
        label: "订单号",
        type: "text",
        submitConfig: { name: "orderId", op: "eq", validate: null }
    },
    "kingdeeSyncLog-createTime": {
        label: "同步时间",
        type: "dateRangePicker",
        submitConfig: { name: "createTime", op: "between", validate: null }
    },
    "kingdeeSyncLog-type": {
        label: "款项类型",
        type: "text",
        submitConfig: { name: "type", op: "cn", validate: null }
    }

});
;

/* ===== js/condition/market.js ===== */

Condition.addupRule("market", {
    
    "ecase-city": {
        label: "城市",
        type: "autofill",
        submitConfig: {
            name: "cityId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.market.queryEcityByPinYin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value",
            query: "ecity.pinyin"
        }
    },
    
    "designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designer",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.market.queryEpersonByPinYin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value",
            query: "epseron.pinyin"
        }
    },
    "supervisor": {
        label: "监理",
        type: "autofill",
        submitConfig: {
            name: "supervisor",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.market.queryEpersonByPinYin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value",
            query: "eperson.pinyin"
        }
    },
    "pictureType": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {"key": "0", "value": "效果图"},
                {"key": "1", "value": "施工图"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "person-name" : {
        label:"姓名",
        type:"text",
        submitConfig : {
            name : "name",
            op : "cn",
            validate:null
        }
    },
    "style" : {
        label:"风格",
        type:"text",
        submitConfig : {
            name : "style",
            op : "cn",
            validate:null
        }
    },
    "houseType": {
        label: "户型",
        type: "select",
        submitConfig: {
            name: "houseType",
            op: "cn",
            validate: null
        },
        dataSource: {
            url: api.ds.market,
            postData: {"timestamp": new Date().getTime()},
            listPath: "room",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "area": {
        label: "面积",
        type: "select",
        submitConfig: {
            name: "area",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.ds.market,
            postData: {"timestamp": new Date().getTime()},
            listPath: "area",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "customer-name": {
        label:"姓名",
        type:"text",
        submitConfig : {
            name : "name",
            op : "cn",
            validate:null
        }
    },
    "city": {
        label:"城市",
        type:"text",
        submitConfig : {
            name : "city",
            op : "cn",
            validate:null
        }
    },
    "phone" : {
        label:"电话",
        type:"text",
        submitConfig : {
            name : "phone",
            op : "cn",
            validate:{
                "reg": /^[0-9]*$/,
                "msg": "电话格式不正确"
            }
        }
    },
    "industry" : {
        label:"行业",
        type:"text",
        submitConfig : {
            name : "industry",
            op : "cn",
            validate:null
        }
    },
    "campaign-name": {
        label: "活动名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "campaign-type": {
        label: "活动类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {"key": "0", "value": "常规"},
                {"key": "1", "value": "线上"},
                {"key": "2", "value": "线下"},
                {"key": "3", "value": "异业"},
                {"key": "4", "value": "转介绍"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "campaign-status": {
        label: "活动状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {"key": "0", "value": "草稿"},
                {"key": "1", "value": "预热"},
                {"key": "2", "value": "进行中"},
                {"key": "3", "value": "暂停"},
                {"key": "4", "value": "结束"},
                {"key": "5", "value": "归档"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "channel-name": {
        label: "渠道名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "channel-platform": {
        label: "平台",
        type: "text",
        submitConfig: {
            name: "platform",
            op: "cn",
            validate: null
        }
    },
    "channel-type": {
        label: "渠道类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {"key": "0", "value": "未知"},
                {"key": "1", "value": "搜索"},
                {"key": "2", "value": "社媒"},
                {"key": "3", "value": "信息流"},
                {"key": "4", "value": "线下"},
                {"key": "5", "value": "合作"},
                {"key": "6", "value": "转介绍"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "channel-status": {
        label: "渠道状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {"key": "0", "value": "启用"},
                {"key": "1", "value": "停用"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "source-code": {
        label: "来源码",
        type: "text",
        submitConfig: {
            name: "code",
            op: "cn",
            validate: null
        }
    },
    "source-campaign": {
        label: "活动ID",
        type: "text",
        submitConfig: {
            name: "campaignId",
            op: "eq",
            validate: {"reg": /^[0-9]*$/, "msg": "活动ID格式不正确"}
        }
    },
    "source-channel": {
        label: "渠道ID",
        type: "text",
        submitConfig: {
            name: "channelId",
            op: "eq",
            validate: {"reg": /^[0-9]*$/, "msg": "渠道ID格式不正确"}
        }
    },
    "source-status": {
        label: "来源状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {"key": "0", "value": "启用"},
                {"key": "1", "value": "停用"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "source-utm": {
        label: "UTM Source",
        type: "text",
        submitConfig: {
            name: "utmSource",
            op: "cn",
            validate: null
        }
    },
    "inbound-no": {
        label: "入站编号",
        type: "text",
        submitConfig: {
            name: "inboundNo",
            op: "cn",
            validate: null
        }
    },
    "inbound-name": {
        label: "称呼",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "inbound-phone-hash": {
        label: "电话哈希",
        type: "text",
        submitConfig: {
            name: "phoneHash",
            op: "cn",
            validate: null
        }
    },
    "inbound-orderId": {
        label: "订单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "cn",
            validate: null
        }
    },
    "inbound-status": {
        label: "入站状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [
                {"key": "0", "value": "待承接"},
                {"key": "1", "value": "成功"},
                {"key": "2", "value": "失败"},
                {"key": "3", "value": "重试中"},
                {"key": "4", "value": "忽略"}
            ],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "inbound-campaign": {
        label: "活动ID",
        type: "text",
        submitConfig: {
            name: "campaignId",
            op: "eq",
            validate: {"reg": /^[0-9]*$/, "msg": "活动ID格式不正确"}
        }
    },
    "inbound-channel": {
        label: "渠道ID",
        type: "text",
        submitConfig: {
            name: "channelId",
            op: "eq",
            validate: {"reg": /^[0-9]*$/, "msg": "渠道ID格式不正确"}
        }
    },
    "inbound-source": {
        label: "来源ID",
        type: "text",
        submitConfig: {
            name: "sourceId",
            op: "eq",
            validate: {"reg": /^[0-9]*$/, "msg": "来源ID格式不正确"}
        }
    },
    "inbound-csid": {
        label: "客资ID",
        type: "text",
        submitConfig: {
            name: "csid",
            op: "eq",
            validate: {"reg": /^[0-9]*$/, "msg": "客资ID格式不正确"}
        }
    },
    "inbound-ccid": {
        label: "机会ID",
        type: "text",
        submitConfig: {
            name: "ccid",
            op: "eq",
            validate: {"reg": /^[0-9]*$/, "msg": "机会ID格式不正确"}
        }
    },
    
});
;

/* ===== js/condition/material.js ===== */
Condition.addupRule("material", {

    orderId: {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "villageId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "houseNumber",
            op: "cn",
            validate: null
        }
    },
    "category-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "category": {
        label: "品类",
        type: "select",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.data.queryCategory,
            postData: {},
            listPath: "categorys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "brand-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "brand",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.data.queryBrandByPinyin,// 获取数据要调用的接口
            query: "brand.pinyin",
            postData: {},// 获取数据时的请求参数
            listPath: "brands",// 响应list的json路径
            keyPath: "name",// 用来向后台提交的字段的json路径
            valuePath: "name"// 用来在页面显示的字段的json路径
        }
    },
    "no": {
        label: "主材号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "designer": {
        label: "设计师",// 中文名
        type: "autofill",// 类型
        submitConfig: {// 向后台提交的配置
            name: "designerName",// 接口中的参数名
            op: "cn",// 查询方式
            validate: null
        // 校验规则
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {// 向后台提交的配置
            name: "salesmanId",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": "",
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "fullpayTime": {
        label: "收款时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "fullCollectTimeRange",
            op: "between",
            validate: null
        }
    },
    "region-name": {
        label: "大区名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "dept-name": {
        label: "归属部门",
        type: "text",
        submitConfig: {
            name: "departmentName",
            op: "cn",
            validate: null
        }
    },
    "balance-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.ds.material,
            postData: {},
            listPath: "balanceStatus",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.ds.material,
            postData: {},
            listPath: "balanceType",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "prebalanceTime": {
        label: "预结算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "preBalanceTimeRange",
            op: "between",
            validate: null
        }
    },
    "vbalanceTime": {
        label: "厂商结算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "vbalanceTimeRange",
            op: "between",
            validate: null
        }
    },
    "postBalanceTime": {
        label: "结算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "postBalanceTimeRange",
            op: "between",
            validate: null
        }
    },

});
;

/* ===== js/condition/payment.js ===== */

Condition.addupRule("payment", {

    "orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "village",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "houseNumber",
            op: "cn",
            validate: null
        }
    },
    "designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designer",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {"user.status":0, "departmentType.name":""},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "collectTime": {
        label: "收款时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "collectTime",
            op: "between",
            validate: null
        }
    },
    "confirmTime":{
        label:"确认时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"confirmTime",
            op:"between",
            validate:null
        }
    },
    "material-no": {
        label: "主材号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "sales-no":{
        label:"销售单号",
        type:"text",
        submitConfig : {
            name : "no",
            op : "eq",
            validate:{
                "reg" : /^[A-Z0-9]*$/,
                "msg" : "格式不正确A-Z,0-9"
            }
        }
    },
    "paymentType" : {
        label: "款项类型",
        type: "select",
        submitConfig: {
            name: "paymentType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().receipt.paymentType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "advancePaymentType" : {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "paymentType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().advancePayment.paymentType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "status" : {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().payment.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decorationPayment-paymentType" : {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "paymentType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryPaymentType,
            postData: {
                "paymentType.type": 1
            },
            listPath: "paymentTypes",
            keyPath: "name",
            valuePath: "name"
        }
    },
    "decorationPayment-paymentStatus" : {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "paymentStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().decorationPayment.paymentStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesPayment-type" : {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().salespayment.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesPayment-status" : {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().salesPayment.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "receiptType" : {
        label:"收据类型",
        type: "select",
        submitConfig: {
            name: "receiptType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().receiptType.receiptType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "activity-no": {
        label: "会员号",
        type: "text",
        submitConfig: {
            name: "mno",
            op: "eq",
            validate:null
        }
    },
    "activity-category": {
        label: "品类",
        type: "autofill",
        submitConfig: {
            name: "category",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryCategory,
            postData: {},
            listPath: "categorys",
            keyPath: "name",
            valuePath: "name"
        }
    },
    "activity-brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "brand",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryBrandByPinyin,
            query: "brand.pinyin",
            postData: {},
            listPath: "brands",
            keyPath: "name",
            valuePath: "name"
        }
    },
    "activity-creater-name": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "creater",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {"user.status":"0" },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "point-sn": {
        label: "机器编号",
        type: "text",
        submitConfig: {
            name: "sn",
            op: "eq",
            validate: null
        }
    },
    "createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "point-status" : {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().paytran.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "wallet-belonger-name": {
        label: "归属人",
        type: "autofill",
        submitConfig: {
            name: "belonger",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {"user.status":"0" },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "kingdee-orderId": {
        label: "单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "name": {
        label: "姓名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "phone": {
        label: "手机号",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "eq",
            validate: null
        }
    },
    "isexpire" : {
        label: "过期标识",
        type: "select",
        submitConfig: {
            name: "isexpire",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().proxyPayment.isexpire.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "statement-custNo": {
        label: "商户号",
        type: "text",
        submitConfig: {
            name: "custNo",
            op: "eq",
            validate: null
        }
    },
    "statement-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().statement.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "statement-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().statement.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "statement-payTime": {
        label: "付款时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "payTime",
            op: "between",
            validate: null
        }
    },
    "paymentActivity-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment().receipt.paymentType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "sales-isAffirm": {
        label: "销售确认",
        type: "select",
        submitConfig: {
            name: "sales.isAffirm",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment.decorationPayment.isAffirm.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "sales-affirmTime": {
        label: "销售确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sales.affirmTime.range",
            op: "between",
            validate: null
        }
    },
    "salesRefunds-isAffirm": {
        label: "退货确认",
        type: "select",
        submitConfig: {
            name: "refunds.isAffirm",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.payment.decorationPayment.isAffirm.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesRefunds-affirmTime": {
        label: "退货确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "refunds.affirmTime.range",
            op: "between",
            validate: null
        }
    }
});
;

/* ===== js/condition/personel.js ===== */
Condition.addupRule("personel", {

    userId: {
        label: "员工号",
        type: "text",
        submitConfig: {
            name: "userId",
            op: "eq",
            validate: null
        }
    },
    userName: {
        label: "姓名",
        type: "text",
        submitConfig: {
            name: "userName",
            op: "cn",
            validate: null
        }
    },
    roleId: {
        label: "角色",
        type: "autofill",
        submitConfig: {
            name: "roleId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryRoleByName,
            postData: {},
            listPath: "roleList",
            keyPath: "rid",
            valuePath: "name",
            query: "role.name"
        }
    },
    deptId: {
        label: "部门",
        type: "autofill",
        submitConfig: {
            name: "deptId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": "0"
            },
            listPath: "deptList",
            keyPath: "did",
            valuePath: "name"
        }
    },
    userstatus: {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            listPath: constant.personel().user.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    name: {
        label: "姓名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    identity: {
        label: "身份证号",
        type: "text",
        submitConfig: {
            name: "identity",
            op: "eq",
            validate: null
        }
    },
    phone: {
        label: "手机号",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "cn",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },

    "recruitment-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            listPath: constant.personel().recruitment.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "recruitment-employway": {
        label: "应聘方式",
        type: "select",
        submitConfig: {
            name: "employWay",
            op: "eq",
            validate: null
        },
        dataSource: {
            listPath: constant.personel().recruitment.employWay.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "info-level": {
        label: "职级",
        type: "select",
        submitConfig: {
            name: "level",
            op: "eq",
            validate: null
        },
        dataSource: {
            listPath: constant.personel().userInfo.level.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "duty-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "region-name": {
        label: "大区名称",
        type: "text",
        submitConfig: {
            name: "deptName",
            op: "cn",
            validate: null
        }
    },

    "dept": {
        label: "名称",
        type: "autofill",
        submitConfig: {
            name: "deptName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": ""
            },
            listPath: "deptList",
            keyPath: "did",
            valuePath: "name"
        }
    },
    "dept-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "dept-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "deptType",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentType,
            postData: {},
            listPath: "departmentTypes",
            keyPath: "dtid",
            valuePath: "name"
        }
    },
    "dept-isdet": {
        label: "定岗",
        type: "select",
        submitConfig: {
            name: "isdet",
            op: "eq",
            validate: null
        },
        dataSource: {
            listPath: constant.personel().dept.isdet.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "dept-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            listPath: constant.personel().dept.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "performance-type": {
        label: "绩效类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.ds.personel,
            postData: {},
            listPath: "perType",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "performance-startTime": {
        label: "开始时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "performancestartTime",
            op: "cn",
            validate: null
        }
    },
    "performance-endTime": {
        label: "结束时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "performanceendTime",
            op: "cn",
            validate: null
        }
    },

    "label-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "recruitment-name": {
        label: "姓名",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "recruitment-phone": {
        label: "电话",
        type: "text",
        submitConfig: {
            name: "phone",
            op: "eq",
            validate: null
        }
    },
    "recruitment-identity": {
        label: "身份证号",
        type: "text",
        submitConfig: {
            name: "identity",
            op: "eq",
            validate: null
        }
    },
});
;

/* ===== js/condition/production.js ===== */

Condition.addupRule("production", {
    
    "quoteType-name": {
        label: "报价类型",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validata: null
        }
    },
    "quoteItem-name":{
        label: "报价名称",
        type: "text",
        submitConfig:{
            name : "name",
            op: "cn",
            validata: null
        }
    },
    "quoteItem-type": {
        label: "报价类型",
        type: "select",
        submitConfig: {
            name: "quoteType.name",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.production.queryQuoteType,
            postData: {},
            listPath: "quoteTypes",
            keyPath: "name",
            valuePath: "name"
        }
    },
    "workshop-name": {
        label: "车间名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "workflow-name" : {
        label : "工序名称",
        type : "text",
        submitConfig : {
            name : "name",
            op : "cn",
            validate: null
        }
    },
    "workplan-name": {
        label: "工序组名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "orderId" : {
        label:"装修单号",
        type:"text",
        submitConfig : {
            name : "orderId",
            op : "eq",
            validate:{
                "reg" : /^[A-Z0-9]*$/,
                "msg" : "格式不正确A-Z,0-9"
            }
        }
    },
    "no":{
        label: "生产单号",
        type: "text",
        submitConfig: {
            name: "pno",
            op: "eq",
            validate: null}
    },
    "plan-no" : {
        label: "计划单号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null
        }
    },
    "hardware-no":{
        label: "五金单号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null}
    },
    "outsource-no":{
        label: "外协单号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null}
    },
    "tranpack-no":{
        label: "物流单号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "eq",
            validate: null}
    },
    "village":{
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "villageId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "houseNumber",
            op: "cn",
            validate: null
        }
    },
    "creater": {
        label: "创建人",//中文名
        type: "autofill",//类型
        submitConfig: {//向后台提交的配置
            name: "createrId",//接口中的参数名
            op: "eq",//查询方式
            validate: null//校验规则
        },
        dataSource: {//从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,//获取数据要调用的接口
            postData: {"user.status":0,"departmentType.name":""},//获取数据时的请求参数
            listPath: "autoFillKeyValue",//响应list的json路径
            keyPath: "key",//用来向后台提交的字段的json路径
            valuePath: "value"//用来在页面显示的字段的json路径
        }
    },
    "designer": {
        label: "设计师",//中文名
        type: "autofill",//类型
        submitConfig: {//向后台提交的配置
            name: "designerId",//接口中的参数名
            op: "eq",//查询方式
            validate: null//校验规则
        },
        dataSource: {//从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,//获取数据要调用的接口
            postData: {"user.status":0,"departmentType.name":""},//获取数据时的请求参数
            listPath: "autoFillKeyValue",//响应list的json路径
            keyPath: "key",//用来向后台提交的字段的json路径
            valuePath: "value"//用来在页面显示的字段的json路径
        }
    },
    "salesman": {
        label: "销售员",//中文名
        type: "autofill",//类型
        submitConfig: {//向后台提交的配置
            name: "salesmanId",//接口中的参数名
            op: "eq",//查询方式
            validate: null//校验规则
        },
        dataSource: {//从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,//获取数据要调用的接口
            postData: {"user.status":0,"departmentType.name":""},//获取数据时的请求参数
            listPath: "autoFillKeyValue",//响应list的json路径
            keyPath: "key",//用来向后台提交的字段的json路径
            valuePath: "value"//用来在页面显示的字段的json路径
        }
    },
    "spliter": {
        label: "拆单员",//中文名
        type: "autofill",//类型
        submitConfig: {//向后台提交的配置
            name: "spliterId",//接口中的参数名
            op: "eq",//查询方式
            validate: null//校验规则
        },
        dataSource: {//从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,//获取数据要调用的接口
            postData: {"user.status":0,"departmentType.name":""},//获取数据时的请求参数
            listPath: "autoFillKeyValue",//响应list的json路径
            keyPath: "key",//用来向后台提交的字段的json路径
            valuePath: "value"//用来在页面显示的字段的json路径
        }
    },
    "supplier": {
        label: "厂商",//中文名
        type: "autofill",//类型
        submitConfig: {//向后台提交的配置
            name: "supplierId",//接口中的参数名
            op: "eq",//查询方式
            validate: null//校验规则
        },
        dataSource: {//从后台取数据的各种配置
            url: api.personel.querySupplierByPinyin,//获取数据要调用的接口
            postData: {"user.status" : 0},//获取数据时的请求参数
            listPath: "suppliers",//响应list的json路径
            keyPath: "userId",//用来向后台提交的字段的json路径
            valuePath: "userName",//用来在页面显示的字段的json路径
            query: "supplier.pinYin"//用来向后台提交要查询的属性值的json路径
        }
    },
    "sender": {
        label: "送货人",//中文名
        type: "autofill",//类型
        submitConfig: {//向后台提交的配置
            name: "senderId",//接口中的参数名
            op: "eq",//查询方式
            validate: null//校验规则
        },
        dataSource: {//从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,//获取数据要调用的接口
            postData: {"user.status":0,"departmentType.name":""},//获取数据时的请求参数
            listPath: "autoFillKeyValue",//响应list的json路径
            keyPath: "key",//用来向后台提交的字段的json路径
            valuePath: "value"//用来在页面显示的字段的json路径
        }
    },
    "mounter": {
        label: "安装人",//中文名
        type: "autofill",//类型
        submitConfig: {//向后台提交的配置
            name: "mounterId",//接口中的参数名
            op: "eq",//查询方式
            validate: null//校验规则
        },
        dataSource: {//从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,//获取数据要调用的接口
            postData: {"user.status":0,"departmentType.name":""},//获取数据时的请求参数
            listPath: "autoFillKeyValue",//响应list的json路径
            keyPath: "key",//用来向后台提交的字段的json路径
            valuePath: "value"//用来在页面显示的字段的json路径
        }
    },
    "createTime":{
        label:"创建时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"createTime",
            op:"between",
            validate:null
        }
    },
    "designTime":{
        label:"设计时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"designTime",
            op:"between",
            validate:null
        }
    },
    "divideTime":{
        label:"生产时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"divideTime",
            op:"between",
            validate:null
        }
    },
    "storeTime":{
        label:"入库时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"storeTime",
            op:"between",
            validate:null
        }
    },
    "planTime":{
        label:"物流时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"planTime",
            op:"between",
            validate:null
        }
    },
    "tranTime":{
        label:"运输时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"tranTime",
            op:"between",
            validate:null
        }
    },
    "mountTime":{
        label:"安装时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"mountTime",
            op:"between",
            validate:null
        }
    },
    "finishTime":{
        label:"完成时间",
        type:"dateRangePicker",
        submitConfig:{
            name:"finishTime",
            op:"between",
            validate:null
        }
    },
    "tranpack-type":{
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource : {
            url : api.ds.production,
            postData : {},
            listPath :"tranpackType",
            keyPath:"key",
            valuePath:"value"
        }
    },
    "type":{
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource : {
            url : api.ds.production,
            postData : {},
            listPath :"productionType",
            keyPath:"key",
            valuePath:"value"
        }
    },
    
    "status":{
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource : {
            url : api.ds.production,
            postData : {},
            listPath :"productionStatus",
            keyPath:"key",
            valuePath:"value"
        }
    },
    "plan-status":{
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource : {
            url : api.ds.production,
            postData : {},
            listPath : "productionPlanStatus",
            keyPath:"key",
            valuePath:"value"
        }
    },
    "hardware-status":{
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource : {
            url : api.ds.production,
            postData : {},
            listPath :"hardwareStatus",
            keyPath:"key",
            valuePath:"value"
        }
    },
    "outsource-status":{
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource : {
            url : api.ds.production,
            postData : {},
            listPath :"outsourceStatus",
            keyPath:"key",
            valuePath:"value"
        }
    },
    "tranpack-status":{
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource : {
            url : api.ds.production,
            postData : {},
            listPath :"tranpackStatus",
            keyPath:"key",
            valuePath:"value"
        }
    },
    
});
;

/* ===== js/condition/quotation.js ===== */
Condition.addupRule("quotation", {

    "worktype": {
        label: "工种",
        type: "select",
        submitConfig: {
            name: "quotationWorkTypeId",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.common.queryWorkType,
            postData: {},
            listPath: "workTypes",
            keyPath: "id",
            valuePath: "name"
        }
    },

    "presignProduce-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "presignProduce-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("data", "presignProduce", "status"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "presignItem-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "presignItem-status": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().presignItem.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "presignPrice-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "presignPrice-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().common.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "presignItem-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.data().presignItem.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 报价-预签单
    "protation-decoration-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "protation-decoration-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "villageId",
            op: "eq ",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "protation-decoration-designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designerId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "protation-decoration-salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {
            name: "salesmanId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "protation-decoration-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "decorationOrderStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "protation-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validate: null
        }
    },
    "protation-status": {
        label: "预签状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            listPath: constant.quotation().protation.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 报价-报价单
    "quotation-decoration-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "quotation-decoration-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "villageId",
            op: "eq ",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-decoration-designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designerId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-decoration-salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {
            name: "salesmanId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-decoration-status": {
        label: "订单状态",
        type: "select",
        submitConfig: {
            name: "decorationOrderStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "quotation-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validate: null
        }
    },
    "quotation-status": {
        label: "报价状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: constant.quotation().quotation.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 报价-报退单
    "ruotation-decoration-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },

    // 报价-拓展单
    "extension-decoration-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "extension-decoration-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "villageId",
            op: "eq ",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "extension-decoration-designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designerId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "extension-salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {
            name: "salesmanId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "extension-decoration-status": {
        label: "订单状态",
        type: "select",
        submitConfig: {
            name: "decorationOrderStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "extension-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },
    "extension-status": {
        label: "扩展状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: constant.quotation().extension.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 选材单
    "selection-decoration-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "selection-decoration-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "villageId",
            op: "eq ",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "selection-decoration-designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designerId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "selection-decoration-salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {
            name: "salesmanId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "selection-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },

    "selection-decoration-status": {
        label: "订单状态",
        type: "select",
        submitConfig: {
            name: "decorationOrderStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "selection-status": {
        label: "选材状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().selection.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "selection-item-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: constant.quotation().selectionItem.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "selection-item-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: constant.quotation().selectionItem.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "selection-category": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "goods.category",
            op: "cn",
            validate: null
        },
    },
    "selection-brand": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "goods.brand",
            op: "cn",
            validate: null
        },
    },
    "selection-item-name": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "goods.name",
            op: "cn",
            validate: null
        }
    },
    "selection-item-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "selection-item-tranTime": {
        label: "配送时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "tranTime",
            op: "between",
            validate: null
        }
    },
    "selection-item-checkTime": {
        label: "审核时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "checkTime",
            op: "between",
            validate: null
        }
    },
    "selection-item-confirmTime": {
        label: "确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "confirmTime",
            op: "between",
            validate: null
        }
    },
    "selection-item-finishTime": {
        label: "完结时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "finishTime",
            op: "between",
            validate: null
        }
    },
    "selection-item-balanceTime": {
        label: "结算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "balanceTime",
            op: "between",
            validate: null
        }
    },

    "selection-item-reviewTime": {
        label: "核对时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "reviewTime",
            op: "between",
            validate: null
        }
    },

    "selection-item-accountStatus": {
        label: "对账状态",
        type: "select",
        submitConfig: {
            name: "accountStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().selectionItem.accountStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    "selection-affirmTime": {
        label: "确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "affirmTime",
            op: "eq",
            validate: null
        }
    },

    "selection-isAffirm": {
        label: "客户确认",
        type: "select",
        submitConfig: {
            name: "isAffirm",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: constant.quotation().selection.isAffirm.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 报价-定额单
    "norm-decoration-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "norm-decoration-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "villageId",
            op: "eq ",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "norm-decoration-designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "designerId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "norm-decoration-salesman": {
        label: "业务员",
        type: "autofill",
        submitConfig: {
            name: "salesmanId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "norm-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },
    "norm-decoration-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "decorationOrderStatus",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.decoration().decoration.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "norm-customerName": {
        label: "客户名",
        type: "text",
        submitConfig: {
            name: "customerName",
            op: "cn",
            validate: null
        }
    },
    "norm-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().normtion.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "norm-split": {
        label: "拆单",
        type: "select",
        submitConfig: {
            name: "split",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("quotation", "normtion", "split"),
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 报价-增减单
    "addreduce-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "decoration.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "addreduce-designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {
            name: "decoration.designer.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 3,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "addreduce-village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "decoration.village.no",
            op: "eq ",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "addreduce-houseNumber": {
        label: "楼号",
        type: "text",
        submitConfig: {
            name: "decoration.house.houseNumber",
            op: "cn",
            validate: null
        }
    },
    "addreduce-houseArea": {
        label: "面积",
        type: "text",
        submitConfig: {
            name: "decoration.houseArea",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "addreduce-isaffirm": {
        label: "客户确认",
        type: "select",
        submitConfig: {
            name: "isAffirm",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: constant.quotation().addreduce.isAffirm.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "addreduce-issalary": {
        label: "工费标识",
        type: "select",
        submitConfig: {
            name: "isSalary",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: constant.quotation().addreduce.isSalary.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "addreduce-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "eq",
            validate: null
        }
    },
    "addreduce-affirmTime": {
        label: "确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "affirmTime",
            op: "eq",
            validate: null
        }
    },
    "addreduce-sendTime": {
        label: "推送时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sendTime",
            op: "eq",
            validate: null
        }
    },
    "addreduce-constructionNode": {
        label: "施工节点",
        type: "select",
        submitConfig: {
            name: "constructionNodeId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryConstructionNode,
            postData: {},
            listPath: "constructionNodes",
            keyPath: "cnid",
            valuePath: "name"
        }
    },

    "quotationLabel-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },

    // 记录
    "quotationRecord-operatTime": {
        label: "记录时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "operatTime",
            op: "eq",
            validate: null
        }
    },

    // ==================== 报价预算员分配相关条件 ====================

    // 预算员规则 - 状态
    "budgetUserRule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "budgetUserRule.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                key: "1",
                value: "可用"
            }, {
                key: "2",
                value: "忙碌"
            }, {
                key: "3",
                value: "已停用"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 预算员规则 - 姓名
    "budgetUserRule-userName": {
        label: "姓名",
        type: "text",
        submitConfig: {
            name: "budgetUserRule.userName",
            op: "cn",
            validate: null
        }
    },

    // 待分配队列 - 状态
    "assign-request-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "quotationAssignRequest.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignRequest.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 待分配队列 - 优先级
    "assign-request-priority": {
        label: "优先级",
        type: "select",
        submitConfig: {
            name: "quotationAssignRequest.priority",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignRequest.priority.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 待分配队列 - 装修单号
    "assign-request-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "quotationAssignRequest.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确，仅支持A-Z,0-9"
            }
        }
    },

    // ==================== 预算配置管理相关条件 ====================

    // 预算配置 - 公司
    "assign-config-company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    // 预算配置 - 启用状态
    "assign-config-enabled": {
        label: "启用状态",
        type: "select",
        submitConfig: {
            name: "enabled",
            op: "eq",
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignConfig.enabled.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 预算配置 - 分配方式
    "assign-config-autoAssign": {
        label: "分配方式",
        type: "select",
        submitConfig: {
            name: "autoAssign",
            op: "eq",
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignConfig.autoAssign.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // ==================== 预算员规则管理相关条件 ====================

    // 预算员规则 - 状态
    "assign-user-rule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignUserRule.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 预算员规则 - 用户姓名
    "assign-user-rule-userName": {
        label: "用户姓名",
        type: "text",
        submitConfig: {
            name: "userName",
            op: "like",
            validate: null
        }
    },

    // ==================== 预算员分配配置相关条件 ====================

    // 预算配置 - 公司
    "assign-config-company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    // 预算配置 - 启用状态
    "assign-config-enabled": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "enabled",
            op: "eq",
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignConfig.enabled.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // ==================== 预算员规则管理相关条件 ====================

    // 预算员规则 - 公司
    "assign-user-rule-company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    // 预算员规则 - 状态
    "assign-user-rule-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignUserRule.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 预算员规则 - 用户姓名
    "assign-user-rule-userName": {
        label: "预算员",
        type: "text",
        submitConfig: {
            name: "userName",
            op: "like",
            validate: null
        }
    },

    // ==================== 预算员规则明细（Item）管理相关条件 ====================

    // 规则明细 - 公司
    "assign-user-rule-item-company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    // 规则明细 - 支持类型
    "assign-user-rule-item-supportedType": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "supportedType",
            op: "eq",
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignUserRule.supportedType.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 规则明细 - 预算员姓名
    "assign-user-rule-item-userName": {
        label: "预算员",
        type: "text",
        submitConfig: {
            name: "userName",
            op: "like",
            validate: null
        }
    },

    // ==================== 分配请求管理相关条件 ====================

    // 分配请求 - 公司
    "assign-request-company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    // 分配请求 - 状态
    "assign-request-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.quotation().quotationAssignRequest.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },

    // 分配请求 - 装修单号
    "assign-request-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "like",
            validate: null
        }
    },

    // 分配请求 - 预算员
    "assign-request-user": {
        label: "预算员",
        type: "text",
        submitConfig: {
            name: "userName",
            op: "cn",
            validate: null
        }
    },

    // 分配请求 - 请求人
    "assign-request-requestUser": {
        label: "请求人",
        type: "text",
        submitConfig: {
            name: "requestUserName",
            op: "cn",
            validate: null
        }
    },

    // 分配请求 - 分配时间
    "assign-request-assignTime": {
        label: "分配时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "assignTime",
            op: "cn",
            validate: null
        }
    },

    // 分配请求 - 请求时间
    "assign-request-requestTime": {
        label: "请求时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "requestTime",
            op: "cn",
            validate: null
        }
    },

    // 分配请求 - 完成时间
    "assign-request-finishTime": {
        label: "完成时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "finishTime",
            op: "cn",
            validate: null
        }
    },

    // 分配请求(设计) - 设计师
    "assign-request-user-designer": {
        label: "设计师",
        type: "text",
        submitConfig: {
            name: "userName",
            op: "cn",
            validate: null
        }
    },

    // ==================== 分配记录管理相关条件 ====================

    // 分配记录 - 公司
    "assign-record-company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    // 分配记录 - 预算员
    "assign-record-user": {
        label: "预算员",
        type: "text",
        submitConfig: {
            name: "budgetUserName",
            op: "like",
            validate: null
        }
    },

    // 分配记录 - 装修单号
    "assign-record-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "like",
            validate: null
        }
    },

});
;

/* ===== js/condition/report.js ===== */
Condition.addupRule("report", {

    "year": {
        label: "年份",
        type: "text",
        submitConfig: {
            name: "year",
            op: "eq",
            validate: null
        }
    },
    "month": {
        label: "月份",
        type: "text",
        submitConfig: {
            name: "month",
            op: "eq",
            validate: null
        }
    },
    "typeness": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "typeness",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryDecorationAtttype,
            postData: {},
            listPath: "decorationAtttypes",
            keyPath: "key",
            valuePath: "name"
        }
    },
    "sales-year": {
        label: "年份",
        type: "text",
        submitConfig: {
            name: "year",
            op: "eq",
            validate: null
        }
    },
    "sales-month": {
        label: "月份",
        type: "text",
        submitConfig: {
            name: "month",
            op: "eq",
            validate: null
        }
    },
    "construction-year": {
        label: "年份",
        type: "text",
        submitConfig: {
            name: "year",
            op: "eq",
            validate: null
        }
    },
    "construction-month": {
        label: "月份",
        type: "text",
        submitConfig: {
            name: "month",
            op: "eq",
            validate: null
        }
    },
    "user-year": {
        label: "年份",
        type: "text",
        submitConfig: {
            name: "year",
            op: "eq",
            validate: null
        }
    },
    "user-month": {
        label: "月份",
        type: "text",
        submitConfig: {
            name: "month",
            op: "eq",
            validate: null
        }
    },
    "approval-year": {
        label: "年份",
        type: "text",
        submitConfig: {
            name: "year",
            op: "eq",
            validate: null
        }
    },
    "approval-month": {
        label: "月份",
        type: "text",
        submitConfig: {
            name: "month",
            op: "eq",
            validate: null
        }
    },
    "approval-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.ds.approval,
            postData: {
                "timestamp": new Date().getTime()
            },
            listPath: "approvalType",
            keyPath: "key",
            valuePath: "value"
        }
    },
});
;

/* ===== js/condition/salary.js ===== */
Condition.addupRule("salary", {

    "user": {
        label: "姓名",
        type: "autofill",
        submitConfig: {
            name: "userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "withhold-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.salary().withhold.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "withhold-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                key: "0",
                value: "初始"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "checkTime": {
        label: "质检时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "checkTime",
            op: "between",
            validate: null
        }
    },
    "operateTime": {
        label: "操作时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "operateTime",
            op: "between",
            validate: null
        }
    },
    "salary-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: Constant().datas("salary", "salary", "status"),
            keyPath: "key",
            valuePath: "value"
        }
    },
    "jober": {
        label: "工人姓名",
        type: "autofill",
        submitConfig: {
            name: "userName",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "checker": {
        label: "质检人",
        type: "autofill",
        submitConfig: {
            name: "checker",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salaryWorkduty": {
        label: "工种",
        type: "select",
        submitConfig: {
            name: "duty",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.ds.construction,
            postData: {},
            listPath: "constructionSchedule",
            keyPath: "value",
            valuePath: "value"
        }
    },
    "salaryschedule": {
        label: "施工节点",
        type: "select",
        submitConfig: {
            name: "cnid",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.data.queryConstructionNode,
            postData: {},
            listPath: "constructionNodes",
            keyPath: "cnid",
            valuePath: "name"
        }
    },
    "salarystatus": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.salary().salary.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "twotype": {
        label: "二类",
        type: "select",
        submitConfig: {
            name: "twotype",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.ds.salary,
            postData: {},
            listPath: "SalaryTwoType",
            keyPath: "key",
            valuePath: "name"
        }
    },
    "isCheck": {
        label: "质检状态",
        type: "select",
        submitConfig: {
            name: "isCheck",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                key: "0",
                value: "初始"
            }, {
                key: "1",
                value: "确认"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },
    "approveTime": {
        label: "审批时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "approveTime",
            op: "between",
            validate: null
        }
    },
    "worker-count": {
        label: "计数",
        type: "select",
        submitConfig: {
            name: "count",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: [{
                key: "1",
                value: "单条"
            }, {
                key: "2",
                value: "多条"
            }],
            keyPath: "key",
            valuePath: "value"
        }
    },

    "decoraitonSalary-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "decoraitonSalary-belonger": {
        label: "归属人",
        type: "autofill",
        submitConfig: {
            name: "userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": "",
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decoraitonSalary-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.salary().decorationSalary.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decoraitonSalary-atttype": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.salary().decorationSalary.atttype.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decoraitonSalary-stage": {
        label: "阶段",
        type: "select",
        submitConfig: {
            name: "stage",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: null,
            listPath: constant.salary().decorationSalary.stage.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "decoraitonSalary-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validata: null
        }
    },

    "materialSalary-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "materialSalary-sales-no": {
        label: "销售单号",
        type: "text",
        submitConfig: {
            name: "sales.no",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "materialSalary-belonger": {
        label: "归属人",
        type: "autofill",
        submitConfig: {
            name: "userId",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "materialSalary-stage": {
        label: "阶段",
        type: "select",
        submitConfig: {
            name: "stage",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.salary().materialSalary.stage.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "materialSalary-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validata: null
        }
    },

});
;

/* ===== js/condition/sales.js ===== */
Condition.addupRule("sales", {

    "orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "sales.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "no": {
        label: "销售单号",
        type: "text",
        submitConfig: {
            name: "sales.no",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "village": {
        label: "楼盘",
        type: "autofill",
        submitConfig: {
            name: "sales.village.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryVillageForNameByPinyin,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "category-name": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "sales.category",
            op: "cn",
            validate: null
        },
    },
    "brand-name": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "sales.brand.name",
            op: "cn",
            validate: null
        },
    },
    "brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "sales.brand.bid",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryBrandByPinyin,
            query: "brand.pinyin",
            postData: {},
            listPath: "brands",
            keyPath: "bid",
            valuePath: "name"
        }
    },
    "brand-all": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "brand",
            op: "cn",
            validate: null
        },
        dataSource: {
            url: api.data.queryBrandForAllByPinyin,
            postData: {},
            listPath: "brands",
            keyPath: "bid",
            valuePath: "name"
        }
    },
    "status": {
        label: "销售状态",
        type: "select",
        submitConfig: {
            name: "sales.status",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().sales.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balanceStatus": {
        label: "销售结算",
        type: "select",
        submitConfig: {
            name: "sales.balanceStatus",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().sales.balanceStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "type": {
        label: "销售类型",
        type: "select",
        submitConfig: {
            name: "sales.type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().sales.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesType": {
        label: "销售类型",
        type: "select",
        submitConfig: {
            name: "sales.type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().sales.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "fullpayStatus": {
        label: "补款状态",
        type: "select",
        submitConfig: {
            name: "sales.fullpayStatus",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().sales.fullpayStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "instorer": {
        label: "驻店员",
        type: "autofill",
        submitConfig: {// 向后台提交的配置
            name: "sales.instorer.userId",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "designer": {
        label: "设计师",
        type: "autofill",
        submitConfig: {// 向后台提交的配置
            name: "sales.salesman.userId",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "salesman": {
        label: "渠道",
        type: "autofill",
        submitConfig: {// 向后台提交的配置
            name: "sales.salesman.userId",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "guider": {
        label: "导购",
        type: "autofill",
        submitConfig: {// 向后台提交的配置
            name: "sales.guider.userId",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.personel.queryUserByPinyin,// 获取数据要调用的接口
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },// 获取数据时的请求参数
            listPath: "autoFillKeyValue",// 响应list的json路径
            keyPath: "key",// 用来向后台提交的字段的json路径
            valuePath: "value"// 用来在页面显示的字段的json路径
        }
    },
    "region-name": {
        label: "大区名称",
        type: "text",
        submitConfig: {
            name: "region.name",
            op: "cn",
            validata: null
        }
    },
    "dept-name": {
        label: "归属部门",
        type: "text",
        submitConfig: {
            name: "dept.name",
            op: "cn",
            validata: null
        }
    },
    "dept": {
        label: "部门",
        type: "selectCaching",
        submitConfig: {
            name: "sales.department.name",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.communion.queryDepartment,
            postData: {},
            listPath: "deptList",
            keyPath: "name",
            valuePath: "name"
        }
    },
    "fullpayTime": {
        label: "补款时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sales.fullpayTime.range",
            op: "between",
            validate: null
        }
    },
    "affirmTime": {
        label: "确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sales.affirmTime.range",
            op: "between",
            validate: null
        }
    },
    "isAffirm": {
        label: "确认状态",
        type: "select",
        submitConfig: {
            name: "sales.isAffirm",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().sales.isAffirm.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "dompany1": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "sales.dompany",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },

    "activity-name": {
        label: "活动名称", // 中文名
        type: "text", // 类型
        submitConfig: { // 向后台提交的配置
            name: "sales.activity.name", // 接口中的参数名
            op: "cn", // 查询方式
            validate: null
        // 校验规则
        }
    },
    "activity-category-name": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "sales.category",
            op: "cn",
            validate: null
        },
    },
    "activity-brand-name": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "sales.brand.name",
            op: "cn",
            validate: null
        },
    },

    "balance-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "sales.orderId",
            op: "eq",
            validata: null
        }
    },
    "balance-no": {
        label: "销售单号",
        type: "text",
        submitConfig: {
            name: "sales.no",
            op: "eq",
            validata: null
        }
    },
    "balance-category-name": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "sales.category",
            op: "cn",
            validate: null
        },
    },
    "balance-brand-name": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "sales.brand.name",
            op: "cn",
            validate: null
        },
    },
    "balance-brand": {
        label: "品牌",// 中文名
        type: "autofill",// 类型
        submitConfig: {// 向后台提交的配置
            name: "brand.bid",// 接口中的参数名
            op: "eq",// 查询方式
            validate: null
        // 校验规则
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.data.queryBrandByPinyin,// 获取数据要调用的接口
            query: "brand.pinyin",
            postData: {},// 获取数据时的请求参数
            listPath: "brands",// 响应list的json路径
            keyPath: "name",// 用来向后台提交的字段的json路径
            valuePath: "name"// 用来在页面显示的字段的json路径
        }
    },
    "balance-status": {
        label: "结算状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.ds.sales,
            postData: {},
            listPath: "balanceStatus",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-type": {
        label: "结算类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.ds.sales,
            postData: {},
            listPath: "balanceType",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-deliverStatus": {
        label: "配送状态",
        type: "select",
        submitConfig: {
            name: "deliverStatus",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().salesBalance.deliverStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-verifyStatus": {
        label: "审核状态",
        type: "select",
        submitConfig: {
            name: "verifyStatus",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().salesBalance.verifyStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-confirmStatus": {
        label: "确认状态",
        type: "select",
        submitConfig: {
            name: "confirmStatus",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().salesBalance.confirmStatus.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "balance-fullpayTime": {
        label: "补款时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sales.fullpayTime",
            op: "between",
            validate: null
        }
    },
    "balance-createTime": {
        label: "预结时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "balance-venderTime": {
        label: "厂结时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "venderTime",
            op: "between",
            validate: null
        }
    },
    "balance-postTime": {
        label: "结算时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "postTime",
            op: "between",
            validate: null
        }
    },
    "balance-grade": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "sales.grade",
            op: "cn",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: api.ds.sales,
            postData: {},
            listPath: "balanceGrade",
            keyPath: "key",
            valuePath: "value"
        }
    },

    "sale-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sales.createTime.range",
            op: "between",
            validate: null
        }
    },
    "salesDelivery-no": {
        label: "销售单号",
        type: "text",
        submitConfig: {
            name: "sales.no",
            op: "eq",
            validata: null
        }
    },
    "salesDelivery-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "sales.orderId",
            op: "eq",
            validata: null
        }
    },
    "salesDelivery-category": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "sales.category",
            op: "cn",
            validata: null
        }
    },
    "salesDelivery-brand": {
        label: "品牌",
        type: "text",
        submitConfig: {
            name: "sales.brand.name",
            op: "cn",
            validata: null
        }
    },
    "salesDelivery-goods": {
        label: "商品名",
        type: "text",
        submitConfig: {
            name: "goods.name",
            op: "cn",
            validata: null
        }
    },
    "salesDelivery-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "between",
            validata: null
        }
    },
    "salesDelivery-tranTime": {
        label: "配送时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "tranTime",
            op: "between",
            validata: null
        }
    },
    "salesDelivery-checkTime": {
        label: "审核时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "checkTime",
            op: "between",
            validata: null
        }
    },
    "salesDelivery-confirmTime": {
        label: "确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "confirmTime",
            op: "between",
            validata: null
        }
    },
    "salesDelivery-finishTime": {
        label: "完结时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "finishTime",
            op: "between",
            validata: null
        }
    },
    "salesDelivery-traner": {
        label: "配送人",
        type: "autofill",
        submitConfig: {
            name: "traner",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesDelivery-creater": {
        label: "创建人",
        type: "autofill",
        submitConfig: {
            name: "creater",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesDelivery-checker": {
        label: "审核人",
        type: "autofill",
        submitConfig: {
            name: "checker",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesDelivery-confirmer": {
        label: "确认人",
        type: "autofill",
        submitConfig: {
            name: "confirmer",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesDelivery-finisher": {
        label: "完结人",
        type: "autofill",
        submitConfig: {
            name: "finisher",
            op: "eq",
            validata: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesDelivery-status": {
        label: "配送状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {// 从后台取数据的各种配置
            url: null,
            postData: {},
            listPath: constant.sales().salesDeliveryItem.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "salesActivity-no": {
        label: "销售单号",
        type: "text",
        submitConfig: {
            name: "sales.no",
            op: "eq",
            validata: null
        }
    },
    "salesActivity-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "sales.orderId",
            op: "eq",
            validata: null
        }
    },
    "salesActivity-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "sales.createTime",
            op: "between",
            validata: null
        }
    },

    "refunds-status": {
        label: "退货状态",
        type: "select",
        submitConfig: {
            name: "refunds.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.sales().refunds.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "refunds-isAffirm": {
        label: "退货状态",
        type: "select",
        submitConfig: {
            name: "refunds.ifAffirm",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.sales().refunds.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "refunds-affirmTime": {
        label: "退货确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "refunds.affirmTime.range",
            op: "between",
            validate: null
        }
    },
    
    "oales-no": {
        label: "外销单号",
        type: "text",
        submitConfig: {
            name: "oales.no",
            op: "eq",
            validate: null
        }
    },
    "oales-orderId": {
        label: "装修单号",
        type: "text",
        submitConfig: {
            name: "sales.orderId",
            op: "eq",
            validate: {
                "reg": /^[A-Z0-9]*$/,
                "msg": "格式不正确A-Z,0-9"
            }
        }
    },
    "oales-dept": {
        label: "部门",
        type: "autofill",
        submitConfig: {
            name: "oales.dept.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 2
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "oales-region": {
        label: "分区",
        type: "autofill",
        submitConfig: {
            name: "oales.region.no",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.communion.queryDepartmentByName,
            query: "dept.name",
            postData: {
                "dept.type.dtid": 1
            },
            listPath: "deptList",
            keyPath: "no",
            valuePath: "name"
        }
    },
    "oales-createTime": {
        label: "创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "oales.createTime",
            op: "cn",
            validata: null
        }
    },
    "oales-confirmTime": {
        label: "确认时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "oales.confirmTime",
            op: "cn",
            validata: null
        }
    },
    "oales-checkTime": {
        label: "复核时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "oales.checkTime",
            op: "cn",
            validata: null
        }
    },
    "oales-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "oales.status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.sales().oales.status.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oales-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "oales.type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.sales().oales.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oales-brand": {
        label: "品牌",
        type: "autofill",
        submitConfig: {
            name: "oales.brand.bid",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.data.queryBrandByPinyin,
            query: "brand.pinyin",
            postData: {},
            listPath: "brands",
            keyPath: "bid",
            valuePath: "name",
        }
    },
    "oales-category": {
        label: "品类",
        type: "text",
        submitConfig: {
            name: "oales.category",
            op: "eq",
            validata: null
        }
    },
    "oalesPay-payTime": {
        label: "付款时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "payTime",
            op: "cn",
            validata: null
        }
    },
    "oalesPay-name": {
        label: "付款名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "oalesPay-comment": {
        label: "付款备注",
        type: "text",
        submitConfig: {
            name: "comment",
            op: "cn",
            validate: null
        }
    },
    "oalesPay-type": {
        label: "付款类型",
        type: "select",
        submitConfig: {
            name: "type",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: null,
            postData: {},
            listPath: constant.sales().oalespay.type.datas,
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oalesPay-createTime": {
        label: "付款创建时间",
        type: "dateRangePicker",
        submitConfig: {
            name: "createTime",
            op: "cn",
            validata: null
        }
    },
    "oalesPay-creater": {
        label: "付款创建人",
        type: "autofill",
        submitConfig: {
            name: "creater.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oalesPay-supplier": {
        label: "厂商",
        type: "autofill",
        submitConfig: {
            name: "oales.supplier.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oalesPay-materialer": {
        label: "主材员",
        type: "autofill",
        submitConfig: {
            name: "oales.materialer.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oalesPay-servicer": {
        label: "服务管家",
        type: "autofill",
        submitConfig: {
            name: "oales.servicer.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "oalesPay-channer": {
        label: "渠道",
        type: "autofill",
        submitConfig: {
            name: "oales.channer.userId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "user.status": 0,
                "departmentType.name": ""
            },
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value"
        }
    },
});
;

/* ===== js/condition/store.js ===== */

Condition.addupRule("store", {
    
    "mcategory" : {
        label:"品类名称",
        type:"text",
        submitConfig : {
            name : "name",
            op : "eq",
            validate:null
        }
    },
    "mbrand" : {
        label:"品牌名称",
        type:"text",
        submitConfig : {
            name : "name",
            op : "eq",
            validate:null
        }
    },
    
    "mgoods-no": {
        label: "商品编号",
        type: "text",
        submitConfig: {
            name: "no",
            op: "cn",
            validate: null
        }
    },
    "mgoods-name": {
        label: "商品名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },

    "mgoods-barcode": {
        label: "商品条形码",
        type: "text",
        submitConfig: {
            name: "barcode",
            op: "eq",
            validate: null
        }
    },

    "mgoods-brand": {
        label: "商品品牌",
        type: "autofill",
        submitConfig: {
            name: "mbrand.bid",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.store.queryBaseMbrandByName,
            postData: {},
            listPath: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value",
            query:"mbrand.name"
        }
    },

    "muser-name" : {
        label:"用户名称",
        type:"text",
        submitConfig : {
            name : "name",
            op : "eq",
            validate:null
        }
    },
    
    "morder-no":{
        label:"订单号",
        type:"text",
        submitConfig : {
            name : "no",
            op : "eq",
            validate:null
        }
    },

    "morder-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.ds.store,
            postData: {},
            listPath: "status",
            keyPath: "key",
            valuePath: "value"
        }
    },
    
    "coupon-mgoods-no": {
        label: "商品编号",
        type: "text",
        submitConfig: {
            name: "mgoods",
            op: "eq",
            validate: null
        }
    },
    
});
;

/* ===== js/condition/system.js ===== */
Condition.addupRule("system", {

    "company-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "eq",
            validate: null
        }
    },
    "company-status": {
        label: "状态",
        type: "select",
        submitConfig: {
            name: "status",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.ds.system,
            postData: {},
            listPath: "status",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "company-atttype": {
        label: "业务类型",
        type: "select",
        submitConfig: {
            name: "atttype",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.ds.system,
            postData: {},
            listPath: "atttype",
            keyPath: "key",
            valuePath: "value"
        }
    },
    "region-name": {
        label: "大区名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "region": {
        label: "所属大区",
        type: "select",
        submitConfig: {
            name: "regionId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryRegion,
            postData: {},
            listPath: "regions",
            keyPath: "rid",
            valuePath: "name"
        }
    },
    "city-name": {
        label: "城市名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "city": {
        label: "所属城市",
        type: "select",
        submitConfig: {
            name: "cityId",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryCity,
            postData: {},
            listPath: "citys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "cityProper-name": {
        label: "城区名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "role-no": {
        label: "角色编号",
        type: "text",
        submitConfig: {
            name: "roleNo",// 字段
            op: "eq",// 查询方式
            validate: null
        }
    },
    "role-name": {
        label: "角色名称",
        type: "autofill",
        submitConfig: {
            name: "roleId",// 字段
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {
            url: api.system.queryRoleByName,// 请求接口
            postData: {},// 获取数据时的请求参数
            listPath: "roleList",// 返回值
            keyPath: "rid",// 元素的key值
            valuePath: "name",// 元素的value值
            query: "role.name"// 请求参数
        }
    },
    "config": {
        label: "关键字",
        type: "text",
        submitConfig: {
            name: "key",
            op: "cn",
            validate: null
        }
    },
    "company": {
        label: "公司",
        type: "select",
        submitConfig: {
            name: "company",
            op: "eq",
            validate: null
        },
        dataSource: {
            url: api.system.queryCompany,
            postData: {},
            listPath: "companys",
            keyPath: "cid",
            valuePath: "name"
        }
    },
    "upgrade-version": {
        label: "适用版本",
        type: "text",
        submitConfig: {
            name: "trialVersion",
            op: "eq",
            validate: null
        }
    },
    "upgrade-createTime": {
        label: "创建时间",
        type: "text",
        submitConfig: {
            name: "createTime",
            op: "between",
            validate: null
        }
    },
    "organization-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },

    "operation-name": {
        label: "操作说明",
        type: "text",
        submitConfig: {
            name: "operationName",
            op: "cn",
            validate: null
        }
    },
    "operation-operation": {
        label: "操作",
        type: "text",
        submitConfig: {
            name: "operation",
            op: "cn",
            validate: null
        }
    },
    "operation-type": {
        label: "类型",
        type: "select",
        submitConfig: {
            name: "operationType",// 字段
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {
            url: api.ds.system,// 请求接口
            postData: {},// 获取数据时的请求参数
            listPath: "operationType",
            keyPath: "key",// 元素的key值
            valuePath: "value",// 元素的value值
        }
    },
    "module-name": {
        label: "名称",
        type: "text",
        submitConfig: {
            name: "name",
            op: "cn",
            validate: null
        }
    },
    "module-level": {
        label: "等级",
        type: "select",
        submitConfig: {
            name: "level",// 字段
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {
            url: api.ds.system,// 请求接口
            postData: {},// 获取数据时的请求参数
            listPath: "level",
            keyPath: "key",// 元素的key值
            valuePath: "value",// 元素的value值
        }
    },
    "module-role-no": {
        label: "角色编号",
        type: "text",
        submitConfig: {
            name: "roleNo",// 字段
            op: "eq",// 查询方式
            validate: null
        }
    },
    "module-role-name": {
        label: "角色名称",
        type: "autofill",
        submitConfig: {
            name: "roleId",// 字段
            op: "eq",// 查询方式
            validate: null
        },
        dataSource: {
            url: api.system.queryRoleByName,// 请求接口
            postData: {},// 获取数据时的请求参数
            listPath: "roleList",// 返回值
            keyPath: "rid",// 元素的key值
            valuePath: "name",// 元素的value值
            query: "role.name"// 请求参数
        }
    },
});
;
