jQuery(function($) {

	var ruleTypeNames = constant.information().activityRule.ruleType.keys;

	var activityRule = {

		editFlg: false,

		arId: null,

		saveBtn: com.focusPage("#saveActivityRuleBtn"),

		modals: {
			activityRuleModal: com.focusPage("#activityRuleModal")
		},

		items: {
			activityName: com.focusPage("#activityName", "#activityRule"),
			activityRules: com.focusPage("#activityRules", "#activityRule"),

			ruleType: com.focusPage("#ruleType", "#activityRuleModal"),
			atttype: com.focusPage("#atttype", "#activityRuleModal"),
			name: com.focusPage("#name", "#activityRuleModal"),
			perAmount: com.focusPage("#perAmount", "#activityRuleModal"),
			threshold: com.focusPage("#threshold", "#activityRuleModal"),
			tickets: com.focusPage("#tickets", "#activityRuleModal"),
			maxTickets: com.focusPage("#maxTickets", "#activityRuleModal"),
			sort: com.focusPage("#sort", "#activityRuleModal")
		}
	};

	activityRule.items.ruleType.bindData(constant.information().activityRule.ruleType.datas, "key", "value", "请选择");

	activityRule.saveBtn.bindClick(saveData);

	activityRule.modals.activityRuleModal.on("hide.bs.modal", function() {

		activityRule.editFlg = false;
		activityRule.arId = null;

		com.clearValidator();
		com.cleanItems(activityRule.items);

		com.cleanTypeahead(activityRule.items.name);
		com.closeTip();
	});

	activityRule.items.activityName.text(params.infomation.activityName);

	// 签单类型: 通用(空=不限, 专用优先通用兜底) + decoration type 字典
	activityRule.items.atttype.bindData(constant.decoration().decoration.type.datas, "key", "value");
	activityRule.items.atttype.prepend(new Option("通用", ""));
	activityRule.items.atttype.val("");

	// 奖品: 奖品库检索(rule.asid=awardstock.asId, 引擎按此发券)
	com.initTypeahead(activityRule.items.name, api.information.queryAwardStockByName, "awardStock.name", {}, "awardStocks", "asId", function(v) {

		return v.name + "-" + constant.information().activityItem.type.keys[v.type] + "-" + constant.information().activityItem.storeroom.keys[v.storeroom];
	}, null);

	com.focusPage("#addBtn").on("click", function() {

		activityRule.modals.activityRuleModal.modal("show");
	});

	loadActivityRules();

	function loadActivityRules() {

		var $tbody = activityRule.items.activityRules.find("tbody");

		$tbody.empty();

		com.post(api.information.queryActivityRuleByAid, {
			"activityRule.aid": params.infomation.aid
		}, function(res) {

			$.each(res.activityRules, function(i, v) {

				drawLine(v).appendTo($tbody);
			});
		});
	}

	function drawLine(v) {

		var $tr = $("<tr></tr>").attr("id", "rule_" + v.arId);

		$("<td></td>").text(ruleTypeNames[v.ruleType] || v.ruleType).appendTo($tr);
		$("<td></td>").text(v.atttype == null ? "通用" : constant.decoration().decoration.type.keys[v.atttype] || v.atttype).appendTo($tr);
		$("<td></td>").text(v.awardStockName || "-").appendTo($tr);
		$("<td></td>").text(v.perAmount || "-").appendTo($tr);
		$("<td></td>").text(v.threshold || "-").appendTo($tr);
		$("<td></td>").text(v.tickets).appendTo($tr);
		$("<td></td>").text(v.maxTickets).appendTo($tr);
		$("<td></td>").text(v.sort).appendTo($tr);

		var $statusTd = $("<td></td>").text(v.status != 0 ? "停用" : "启用").css("color", v.status != 0 ? "red" : "green").appendTo($tr);

		var $operateTd = $("<td></td>").appendTo($tr);

		var $btnEdit = $("<button></button>").addClass("btn btn-minier btn-yellow").text("编辑").css("margin-right", "4px").appendTo($operateTd);

		$btnEdit.on("click", function() {

			editActivityRule(v);
		});

		var $btnStatus = $("<button></button>").addClass("btn btn-minier").text(v.status != 0 ? "启用" : "停用").addClass(v.status != 0 ? "btn-primary" : "btn-danger").css("margin-right", "4px").appendTo($operateTd);

		$btnStatus.on("click", function() {

			var disable = v.status == 0;

			com.post(disable ? api.information.disableActivityRule : api.information.enableActivityRule, {
				"activityRule.arId": v.arId
			}, function(res) {

				com.showAlert(com.info, disable ? "已停用" : "已启用");

				loadActivityRules();
			});
		});

		var $btnDelete = $("<button></button>").addClass("btn btn-minier btn-dark").text("删除").appendTo($operateTd);

		$btnDelete.on("click", function() {

			com.showConfirm("是否需要删除该规则行?", function(result) {

				com.post(api.information.deleteActivityRule, {
					"activityRule.arId": v.arId
				}, function(res) {

					com.showAlert(com.info, "操作成功");

					loadActivityRules();
				});
			});
		});

		return $tr;
	}

	function editActivityRule(v) {

		activityRule.editFlg = true;
		activityRule.arId = v.arId;

		activityRule.items.ruleType.val(v.ruleType);
		activityRule.items.atttype.val(v.atttype == null ? "" : String(v.atttype));
		activityRule.items.name.val(v.awardStockName || "").attr("data-typeahead-key", v.asid);
		activityRule.items.perAmount.val(v.perAmount || "");
		activityRule.items.threshold.val(v.threshold || "");
		activityRule.items.tickets.val(v.tickets);
		activityRule.items.maxTickets.val(v.maxTickets);
		activityRule.items.sort.val(v.sort);

		activityRule.modals.activityRuleModal.modal("show");
	}

	function saveData() {

		if (com.validate('activityRuleModal')) {
			return false;
		}

		var asid = com.typeahead(activityRule.items.name);

		if (!asid) {
			com.showAlert(com.warning, "请从下拉列表中选择奖品");
			return false;
		}

		// 按规则类型提示关键金额(引擎: 每满行按 perAmount 计张, 阶梯行按 threshold 起发)
		var ruleType = activityRule.items.ruleType.val();

		if (ruleType == 2 && !activityRule.items.perAmount.val()) {
			com.showAlert(com.warning, "预存每满行需填写每满金额");
			return false;
		}

		if (ruleType == 3 && !activityRule.items.threshold.val()) {
			com.showAlert(com.warning, "预存阶梯行需填写阶梯门槛");
			return false;
		}

		var options = {
			"activityRule.aid": params.infomation.aid,
			"activityRule.ruleType": ruleType,
			"activityRule.asid": asid,
			"activityRule.tickets": activityRule.items.tickets.val() || 0,
			"activityRule.maxTickets": activityRule.items.maxTickets.val() || 0,
			"activityRule.sort": activityRule.items.sort.val() || 0
		};

		// 有值才传(空串转数值触发参数转换失败): 空则服务端按0/null
		if (activityRule.items.perAmount.val()) {
			options["activityRule.perAmount"] = activityRule.items.perAmount.val();
		}

		if (activityRule.items.threshold.val()) {
			options["activityRule.threshold"] = activityRule.items.threshold.val();
		}

		// 签单类型分档: 空=通用不限
		if (activityRule.items.atttype.val()) {
			options["activityRule.atttype"] = activityRule.items.atttype.val();
		}

		if (activityRule.editFlg) {
			options["activityRule.arId"] = activityRule.arId;
		}

		com.post(activityRule.editFlg ? api.information.updateActivityRule : api.information.addActivityRule, options, function(res) {

			com.showAlert(com.info, "操作成功");

			activityRule.modals.activityRuleModal.modal("hide");

			loadActivityRules();
		});
	}

});
