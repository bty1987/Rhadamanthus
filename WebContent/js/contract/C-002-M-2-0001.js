/**
 * 合同html/js文件命名说明: C-<company>-<module>-<type>-<index>.html C-<公司/模式>-<业务类型>-<合同类型>-<序号>.html
 * 
 * 公司/模式: 001 (方林/半包) 002 (1918/大宅) 003 (宜家/半包/整装) 004 (爱林/整装) 005 (恩林/局改/二改)
 * 
 * 业务类型: D (装修) M (主材)
 * 
 * 合同类型: 0 (工程) 1 (设计费) 2 (主材代购) 3 (服务费)
 * 
 * 举例: C-001-D-3-0001.html 方林装修服务费相关合同 C-005-D-0-0001.html 恩林装修工程相关合同
 * 
 * 此文件为: 1918主材代购合同
 */

jQuery(function($) {

    var contractEdit = {

        customer: null,
        decoration: null,
        holonomy: null,
        quotation: null,

        cover: {},

        items: {},

        modal: {
            talkingModal: com.focusPage('#talkingModal')
        },

        contractArgs: params.decoration.contractargs,
        decorationOrderId: params.decoration.orderId,

        $input: null,

        current: new Date(),
    };

    if (contractEdit.contractArgs.company != "1") {
        com.focusPage(".company", "#form").hide();
    }

    if (contractEdit.contractArgs.company == "1") {
        com.focusPage(".customer", "#form").hide();
    }

    if (contractEdit.contractArgs.type != "1") {
        com.focusPage(".second", "#form").hide();
    }

    com.post(api.common.current, {}, function(res) {

        contractEdit.current = new Date(res.current);
    }, null, false);

    contractEdit.cover["cov-sign-year"] = com.dateFormat(contractEdit.current, "yyyy");
    contractEdit.cover["cov-sign-month"] = com.dateFormat(contractEdit.current, "MM");
    contractEdit.cover["cov-sign-day"] = com.dateFormat(contractEdit.current, "dd");

    com.post(api.decoration.queryDecorationForCommonByOrderId, {
        "decoration.orderId": contractEdit.decorationOrderId
    }, function(res) {
    // 楼号明文覆写(合同文本/收据刚需): HousePO.ptv统一脱敏档在此口豁免自查
    if (res.decoration && res.decoration.house) {
        com.post(api.data.queryHouseForNumber, { "house.hid": res.decoration.house.hid, "orderId": res.decoration.orderId }, function(_hn) {
            res.decoration.house.houseNumber = _hn.houseNumber || res.decoration.house.houseNumber;
        }, null, false);
    }


        var data = res.decoration;
        var house = data.house;
        var village = house.village;
        var proper = village.cityProper;
        var customer = res.decoration.customer;
        
        contractEdit.customer = customer;

        com.focusPage("#con-customer-name", "#form").val(customer.name);

        contractEdit.cover["cov-orderId"] = contractEdit.decorationOrderId;
        contractEdit.cover["cov-customer-name"] = customer.name;
        contractEdit.cover["sin-customer-name"] = customer.name;

        com.focusPage("#con-company-name", "#form").val(customer.companyName);
        com.focusPage("#con-company-phone", "#form").val(customer.companyPhone);
        com.focusPage("#con-contract-total", "#form").val(data.orderTotalPrice);

        contractEdit.cover["sin-company-phone"] = customer.companyPhone;

        contractEdit.decoration = data;

        contractEdit.cover["cov-buildarea"] = data.house.innerArea;
        contractEdit.cover["cov-address"] = data.house.village.name + " " + data.house.houseNumber;
        contractEdit.cover["cov-designer-name"] = data.designer.currentName;
        contractEdit.cover["cov-designer-phone"] = data.designer.phone;
    }, null, false);

    com.post(api.data.queryCustomerForContract, {
        "customerPhone.cid": contractEdit.customer.cid,
        "customerPhone.cpid": 0
    }, function(res) {

        contractEdit.customer = res.customer;

        com.focusPage("#sin-customer-phone", "#form").val(contractEdit.customer.phone);
        com.focusPage("#sin-customer-ident", "#form").val(contractEdit.customer.identity);

        com.focusPage("#con-company-name", "#form").val(contractEdit.customer.companyName);
        com.focusPage("#con-company-phone", "#form").val(contractEdit.customer.companyPhone);

        contractEdit.cover["sin-company-phone"] = contractEdit.customer.companyPhone;
        contractEdit.cover["cov-customer-phone"] = contractEdit.customer.phone;

    }, null, false);
    
    var updateMaterialPrice = function() {
        
        var materialPrice = 0;

        if (contractEdit.holonomy && contractEdit.holonomy.materialPrice > 0) {
            materialPrice = contractEdit.holonomy.materialPrice;
        } else if (contractEdit.midpack && contractEdit.midpack.materialPrice > 0) {
            materialPrice = contractEdit.midpack.materialPrice;
        }

        com.focusPage("#con-material-total", "#form").val(materialPrice);
        com.focusPage("#con-material-first", "#form").val(Math.round(utils.accMul(materialPrice, 0.5)));
        com.focusPage("#con-material-final", "#form").val(Math.round(utils.accMul(materialPrice, 0.5)));
    };

    com.post(api.decoration.queryDecorationHolonomy, {
        "decorationHolonomy.decoration.orderId": contractEdit.decorationOrderId
    }, function(res) {

        var holonomy = res.decorationHolonomy;

        if (!holonomy.materialPrice)
            holonomy.materialPrice = 0;
        
        contractEdit.holonomy = holonomy;
    }, null, false);
    
    com.post(api.decoration.queryDecorationMidpack, {
        "decorationMidpack.decoration.orderId": contractEdit.decorationOrderId
    }, function(res) {

        var midpack = res.decorationMidpack;

        if (!midpack.materialPrice)
            midpack.materialPrice = 0;

        contractEdit.midpack = midpack;
    }, null, false);
    
    updateMaterialPrice();

    if (contractEdit.contractArgs.company == "1" && contractEdit.customer.type == 0) {

        com.showAlert(com.warning, "客户类型为个人");

        com.focusPage("#contractPopUp").empty();

        return false;
    }

    com.focusPage("#preservation").unbind("click").on('click', function() {

        if (com.validate('form'))
            return false;

        var conitems = com.focusPage(".conitem:visible", "#form");

        var data = {};

        $.each(conitems, function(i, e) {

            var content = $(e);
            data[content.attr("id")] = content.val();
        });

        data = $.extend({}, data, contractEdit.cover);

        data["con-sign-year"] = com.dateFormat(contractEdit.current, "yyyy");
        data["con-sign-month"] = com.dateFormat(contractEdit.current, "MM");
        data["con-sign-day"] = com.dateFormat(contractEdit.current, "dd");

        data["con-material-total-cn"] = utils.getCNMoney(parseFloat(data["con-material-total"]));
        data["con-contract-total-cn"] = utils.getCNMoney(parseFloat(data["con-contract-total"]));

        if (contractEdit.contractArgs.company == "1") {
            delete data["con-customer-ident"];
            delete data["cov-customer-name"];
            delete data["con-company-phone"];
            delete data["sin-agent-ident"];
            delete data["sin-agent-name"];
            delete data["sin-agent-phone"];

            data["cov-company-name"] = data["con-company-name"];
            data["sin-company-name"] = data["con-company-name"];
        }

        if (contractEdit.contractArgs.company != "1") {
            delete data["sin-company-phone"];
        }

        com.showConfirm("请仔细认真检查合同填写内容", function() {

            var url = api.decoration.addDecorationContract;
            var options = {
                "decorationContract.orderId": params.decoration.orderId,
                "contract.cid": params.decoration.contractargs.cid,
                "data": JSON.stringify(data)
            };

            if (params.decoration.contract && params.decoration.contract.dcid) {
                url = api.decoration.makeDecorationContract;
                options["decorationContract.dcid"] = params.decoration.contract.dcid
            }

            console.log(options);

            com.post(url, options, function(res) {

                com.closePopup();
            });
        });
    });

});
