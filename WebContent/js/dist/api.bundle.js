/* 由 scripts/build_js_bundle.py 生成, 勿手改; 请修改 js/api 下的源文件后重新生成 */

/* ===== js/api/approval.js ===== */
$.extend(api.index, {
    approvalTrackIndex: {
        url: "/views/approval/approval4track.html"
    },
    userApproveIndex: {
        url: "/views/approval/approval4user.html"
    },
    createProcessIndex: {
        url: "views/approval/process2create.html"
    },
    approvalCustomerSharedIndex: {
        url: "/views/approval/approvalCustomerShared.html"
    },
    approvalFlowIndex: {
        url: "views/approval/approvalFlow.html"
    },
    createApprovalFlowIndex: {
        url: "views/approval/approvalFlowCreate.html"
    },
    approvalFormIndex: {
        url: "views/approval/approvalForm.html"
    },
    createApprovalFormIndex: {
        url: "views/approval/approvalFormCreate.html"
    },
    approvalTaskIndex: {
        url: "views/approval/approvalTask.html"
    }

});

$.extend(api, {
    approval: {

        pageApproval: {
            url: "pageApproval.do",
            demo: true
        },
        pageApprovalForReceive: {
            url: "pageApprovalForReceive.do",
            demo: true
        },
        pageApprovalForSend: {
            url: "pageApprovalForSend.do",
            demo: true
        },
        pageApprovalForReceiveDept: {
            url: "pageApprovalForReceiveDept.do",
            demo: true
        },
        queryApprovalByAId: {
            url: "queryApprovalByAId.do"
        },

        pageApprovalSalesRefund: {
            url: "pageApprovalSalesRefund.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-source",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        queryApprovalSalesRefundItem: {
            url: "queryApprovalSalesRefundItem.do",
            type: "query",
            tranargs: [{
                result: "approvalSalesRefundItem",
                args: ["num", "total"]
            }, {
                result: "approvalSalesRefundItem-salesItem",
                args: ["purchase", "num", "total", "selling", "discount", "disPrice", "postDis", "price", "rawCvalue", "cvalue"]
            }]
        },
        queryApprovalManifestDBItem: {
            url: "queryApprovalManifestDBItem.do"
        },
        queryApprovalMaterialRefundItem: {
            url: "queryApprovalMaterialRefundItem.do",
            type: "query",
            tranargs: [{
                result: "approvalMaterialRefundItems",
                args: ["num", "total"]
            }, {
                result: "approvalMaterialRefundItems-materialItem",
                args: ["unitPrice", "purchasePrice", "salePrice", "price", "discount", "postDiscount", "num", "total", "prePoint", "postPoint", "rawPoint"]
            }]
        },

        queryApprovalDecorationActivity: {
            url: "queryApprovalDecorationActivity.do",
            type: "query",
            tranargs: [{
                result: "approvalDecorationActivityItems",
                args: ["num", "money"]
            }]
        },
        queryApprovalCustomerOrigin: {
            url: "queryApprovalCustomerOrigin.do",
            type: "query",
            tranargs: [{
                result: "approvalCustomerOrigin-customerOrigin-house",
                args: ["buildArea"]
            }]
        },
        queryApprovalCustomerOriginTDecoration: {
            url: "queryApprovalCustomerOriginTDecoration.do",
            type: "query",
            tranargs: [{
                result: "approvalCustomerOriginTDecoration-customerOrigin-house",
                args: ["buildArea"]
            }]
        },

        countApprovalForReceive: {
            url: "countApprovalForReceive.do"
        },
        countApprovalForSend: {
            url: "countApprovalForSend.do"
        },

        submitApprovalForCustomerOriginTDecoration: {
            url: "submitApprovalForCustomerOriginTDecoration.do"
        },
        // submitApprovalForDecorationCustomer: {url: "submitApprovalForDecorationCustomer.do"},
        // submitApprovalForDecorationHouse: {url: "submitApprovalForDecorationHouse.do"},
        submitApprovalForDecorationBelong: {
            url: "submitApprovalForDecorationBelong.do",
            type: "update",
            tranargs: {
                args: ["approvalDecorationBelongItems.rate"]
            }
        },
        queryApprovalDecorationBelongByAId: {
            url: "queryApprovalDecorationBelongByAId.do",
            type: "query",
            tranargs: [{
                result: "approvalDecorationBelong-originals",
                args: ["rate"]
            }, {
                result: "approvalDecorationBelong-items",
                args: ["rate"]
            }]
        },
        // 多组串行连发需绕过com.post同端点5秒节流(intercept); rate按0~1比例直传, tranargs照submitApprovalForDecorationBelong先例自动×1000落‰, 防双击由提交按钮禁用兜底
        submitApprovalForBelongTran: {
            url: "submitApprovalForBelongTran.do",
            type: "update",
            tranargs: {
                args: ["approvalBelongTranItems.rate"]
            },
            intercept: true
        },
        queryApprovalBelongTranByAId: {
            url: "queryApprovalBelongTranByAId.do"
        },
        submitApprovalForDecorationContract: {
            url: "submitApprovalForDecorationContract.do",
        },
        submitApprovalForQuotationDiscount: {
            url: "submitApprovalForQuotationDiscount.do",
            type: "update",
            tranargs: {
                args: ["approvalQuotationDiscount.newDiscount", "approvalQuotationDiscount.oldDiscount", "approvalQuotationDiscount.basePrice"]
            }
        },
        submitApprovalForProtationPrefer: {
            url: "submitApprovalForProtationPrefer.do",
            type: "update",
            tranargs: {
                args: ["approvalProtationPrefer.preferPrice", "approvalProtationPrefer.managePrefer", "approvalProtationPrefer.advancePrefer", "approvalProtationPrefer.taxPrice", "approvalProtationPrefer.totalPrice", "approvalProtationPrefer.activityProfit", "protation.quotePrice", "protation.quoteArea", "protation.preferPrice", "protation.managePrice", "protation.manageDiscount", "protation.taxPrice", "protation.costPrice", "protation.mostPrice", "protation.totalCost", "protation.totalProfit", "protation.costRate", "protation.mostRate", "protation.manageRate", "protation.taxRate", "protation.profitRate", "protation.discount", "protation.unitPrice", "protation.basicPrice", "protation.comdPrice", "protation.commPrice", "protation.adddPrice", "protation.addmPrice", "protation.subdPrice", "protation.submPrice", "protation.subcPrice", "protation.accdPrice", "protation.accmPrice", "protation.totalPrice", "protation.manageProfit", "protation.advanceProfit", "protation.activityProfit", "protation.activityPrice"]
            }
        },
        submitApprovalForQuotationPrefer: {
            url: "submitApprovalForQuotationPrefer.do",
            type: "update",
            tranargs: {
                args: ["approvalQuotationPrefer.preferPrice", "approvalQuotationPrefer.managePrefer", "approvalQuotationPrefer.advancePrefer", "approvalQuotationPrefer.activityPrice", "approvalQuotationPrefer.activityProfit", "approvalQuotationPrefer.taxPrice", "approvalQuotationPrefer.totalPrice"]
            }
        },
        submitApprovalForDecorationRefund: {
            url: "submitApprovalForDecorationRefund.do"
        },
        submitApprovalForMaterialFullPayment: {
            url: "submitApprovalForMaterialFullPayment.do",
            type: "update",
            tranargs: {
                args: ["approvalMaterialFullPayment.referMoney"]
            }
        },
        submitApprovalForMaterialRefund: {
            url: "submitApprovalForMaterialRefund.do",
            type: "update",
            tranargs: {
                args: ["approvalMaterialRefund.refund", "approvalMaterialRefund.referMoney", "approvalMaterialRefundItems.num", "approvalMaterialRefundItems.total"]
            }
        },
        submitApprovalForDecorationActivity: {
            url: "submitApprovalForDecorationActivity.do",
            type: "update",
            tranargs: {
                args: ["approvalDecorationActivityItems.num", "approvalDecorationActivityItems.money"]
            }
        },
        submitApprovalForSalesRefund: {
            url: "submitApprovalForSalesRefund.do",
            type: "update",
            tranargs: {
                args: ["approvalSalesRefund.refund", "approvalSalesRefundItem.num", "approvalSalesRefundItem.total"]
            }
        },
        submitApprovalForManifestDB: {
            url: "submitApprovalForManifestDB.do",
            type: "update",
            tranargs: {
                args: ["approvalManifestDBItems.num"]
            }
        },
        submitApprovalForSalesDiscount: {
            url: "submitApprovalForSalesDiscount.do",
            type: "update",
            tranargs: {
                args: ["approvalSalesDiscount.referMoney"]
            }
        },
        submitApprovalForDecorationHolonomy: {
            url: "submitApprovalForDecorationHolonomy.do",
            type: "update",
            tranargs: {
                args: ["approvalDecorationHolonomy.materialPrice"]
            }
        },

        submitApprovalForCustomerOrigin: {
            url: "submitApprovalForCustomerOrigin.do"
        },
        pageApprovalCustomerOrigin: {
            url: "pageApprovalCustomerOrigin.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-source",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },

        submitApprovalForCustomerChance: {
            url: "submitApprovalForCustomerChance.do"
        },
        submitApprovalForCustomerChanceToDisabled: {
            url: "submitApprovalForCustomerChanceToDisabled.do"
        },

        pageApprovalCustomerSource: {
            url: "pageApprovalCustomerSource.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-source",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        submitApprovalForCustomerSource: {
            url: "submitApprovalForCustomerSource.do",
            type: "update",
            tranargs: {
                args: ["approvalCustomerSource.rate"]
            }
        },

        pageApprovalCustomerOriginTDecoration: {
            url: "pageApprovalCustomerOriginTDecoration.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-source",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },

        submitApprovalForDecorationTerminal: {
            url: "submitApprovalForDecorationTerminal.do",
            type: "update",
            tranargs: {
                args: ["approvalDecorationTerminalItems.referMoney"]
            }
        },

        submitApprovalForPaymentWithdraw: {
            url: "submitApprovalForPaymentWithdraw.do",
            type: "update",
            tranargs: {
                args: ["approvalPaymentWithdraw.amount"]
            }
        },

        approveApproval: {
            url: "approveApproval.do"
        },
        affirmApproval: {
            url: "affirmApproval.do"
        },
        refuseApproval: {
            url: "refuseApproval.do"
        },
        updateApprovalForLocal: {
            url: "updateApprovalForLocal.do"
        },
        submitApprovalForSalesDayment: {
            url: "submitApprovalForSalesDayment.do"
        },
        approveForSalesDayment: {
            url: "approveForSalesDayment.do"
        },
        refuseForSalesDayment: {
            url: "refuseForSalesDayment.do"
        },

        pageApprover: {
            url: "pageApprover.do",
            demo: true
        },
        queryApproverByType: {
            url: "queryApproverByType.do"
        },
        deleteApprover: {
            url: "deleteApprover.do"
        },
        addApprover: {
            url: "addApprover.do"
        },

        pageProcess: {
            url: "pageProcess.do"
        },
        queryProcess: {
            url: "queryProcess.do"
        },
        queryProcessByPid: {
            url: "queryProcessByPid.do"
        },
        queryProcessItem: {
            url: "queryProcessItem.do"
        },
        addProcess: {
            url: "addProcess.do"
        },
        updateProcess: {
            url: "updateProcess.do"
        },
        updateProcessForStatus: {
            url: "updateProcessForStatus.do"
        },
        updateProcessItem: {
            url: "updateProcessItem.do"
        },
        deleteProcess: {
            url: "deleteProcess.do"
        },
        deleteProcessItem: {
            url: "deleteProcessItem.do"
        },

        queryProcessRefer: {
            url: "queryProcessRefer.do"
        },
        queryApprovalFunction: {
            url: "queryApprovalFunction.do"
        },

        // ====== P2-P3 新引擎端点 ======

        // 流程定义管理
        pageApprovalFlow: {
            url: "pageApprovalFlow.do",
            demo: true
        },
        queryApprovalFlowByFlowId: {
            url: "queryApprovalFlowByFlowId.do"
        },
        queryApprovalFlowNode: {
            url: "queryApprovalFlowNode.do"
        },
        addApprovalFlow: {
            url: "addApprovalFlow.do"
        },
        updateApprovalFlow: {
            url: "updateApprovalFlow.do"
        },
        updateApprovalFlowForStatus: {
            url: "updateApprovalFlowForStatus.do"
        },
        deleteApprovalFlow: {
            url: "deleteApprovalFlow.do"
        },

        // 任务操作(引擎流转)
        agreeApprovalTask: {
            url: "agreeApprovalTask.do"
        },
        startGeneralApproval: {
            url: "startGeneralApproval.do"
        },
        refuseApprovalTask: {
            url: "refuseApprovalTask.do"
        },
        transferApprovalTask: {
            url: "transferApprovalTask.do"
        },
        queryApprovalTaskTrace: {
            url: "queryApprovalTaskTrace.do"
        },
        queryApprovalTodoTask: {
            url: "queryApprovalTodoTask.do"
        },

        // 表单定义管理
        pageApprovalForm: {
            url: "pageApprovalForm.do",
            demo: true
        },
        queryApprovalFormByFormId: {
            url: "queryApprovalFormByFormId.do"
        },
        queryApprovalFormByFlowId: {
            url: "queryApprovalFormByFlowId.do"
        },
        queryApprovalFormField: {
            url: "queryApprovalFormField.do"
        },
        addApprovalForm: {
            url: "addApprovalForm.do"
        },
        updateApprovalForm: {
            url: "updateApprovalForm.do"
        },
        updateApprovalFormForStatus: {
            url: "updateApprovalFormForStatus.do"
        },
        deleteApprovalForm: {
            url: "deleteApprovalForm.do"
        },
        queryApprovalFormData: {
            url: "queryApprovalFormData.do"
        }

    }
});
;

/* ===== js/api/balance.js ===== */
$.extend(api.index, {
    balanceDetailIndex: {
        url: "/views/balance/balanceDetail.html"
    },
    balanceApportIndex: {
        url: "/views/balance/balanceApport.html"
    },
    balance2balanceIndex: {
        url: "/views/balance/balance2balance.html"
    },
    balance2accountIndex: {
        url: "/views/balance/balance2account.html"
    },
    balanceSalesIndex: {
        url: "/views/balance/balanceSales.html"
    },
    balanceSalesBalanceIndex: {
        url: "/views/balance/balanceSalesBalance.html"
    },
    balanceSales2print: {
        url: "/views/balance/balanceSales2print.html"
    },
    balanceCutpayIndex: {
        url: "/views/balance/balanceCutpay.html"
    },
    balanceDccountDetailIndex: {
        url: "/views/balance/balanceDccountDetail.html"
    },
    balanceCutpay2print: {
        url: "/views/balance/balanceCutpay2print.html"
    },
    balanceSelectionItemIndex: {
        url: "/views/balance/balanceSelectionItem.html"
    },
    balanceSelection2print: {
        url: "/views/balance/balanceSelection2print.html"
    },
    balanceSelectionIndex: {
        url: "/views/balance/balanceSelection.html"
    },
    balanceOalesIndex: {
        url: "/views/balance/balanceOales.html"
    },
    balanceOalesItemIndex: {
        url: "/views/balance/balanceOalesItem.html"
    },
    balanceSelectionRecordIndex: {
        url: "/views/balance/balanceSelectionRecord.html"
    }
});

$.extend(api, {
    balance: {
        pageBalance: {
            url: "pageBalance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["amount", "surplus", "cutpay"]
            }]
        },
        queryBalance: {
            url: "queryBalance.do",
            type: "query",
            tranargs: [{
                result: "balances",
                args: ["amount", "surplus"]
            }]
        },
        addBalance: {
            url: "addBalance.do",
            type: "update",
            tranargs: {
                args: ["balance.amount"]
            }
        },
        balanceBalance: {
            url: "balanceBalance.do",
            type: "update",
            tranargs: {
                args: ["balanceAccountes.money"]
            }
        },
        payBalance: {
            url: "payBalance.do",
            type: "update",
            tranargs: {
                args: ["balanceAccountes.money"]
            }
        },
        payedBalance: {
            url: "payedBalance.do"
        },
        pageBalanceAccount: {
            url: "pageBalanceAccount.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["referMoney", "realMoney", "surplus"]
            }]
        },
        queryBalanceAccount: {
            url: "queryBalanceAccount.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceAccountes",
                args: ["realMoney", "referMoney", "surplus"]
            }]
        },
        queryBalanceAccountForTeller: {
            url: "queryBalanceAccountForTeller.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceAccountes",
                args: ["realMoney", "referMoney", "surplus"]
            }]
        },
        addBalanceAccount: {
            url: "addBalanceAccount.do",
            demo: true
        },
        updateBalanceAccount: {
            url: "updateBalanceAccount.do",
            demo: true,
            type: "update"
        },
        updateBalanceAccountForStatus: {
            url: "updateBalanceAccountForStatus.do",
            demo: true
        },

        withdrawBalanceAccount: {
            url: "withdrawBalanceAccount.do",
            demo: true,
            type: "update",
            tranargs: {
                args: ["balanceAccount.money"]
            }
        },

        queryBalanceDetailForBalance: {
            url: "queryBalanceDetailForBalance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceDetails",
                args: ["money"]
            }]
        },

        queryBalanceApportForBalance: {
            url: "queryBalanceApportForBalance.do",
            type: "query",
            tranargs: [{
                result: "balanceApports",
                args: ["money"]
            }]
        },
        addBalanceApport: {
            url: "addBalanceApport.do",
            type: "update",
            tranargs: {
                args: ["balanceApport.money"]
            }
        },

        queryBalanceSalesForSales: {
            url: "queryBalanceSalesForSales.do",
            type: "query",
            tranargs: [{
                result: "salesBalances",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }]
        },
        queryBalanceSalesForBalance: {
            url: "queryBalanceSalesForBalance.do",
            type: "query",
            tranargs: [{
                result: "balances",
                args: ["amount", "surplus"]
            }]
        },
        pageBalanceCutpay: {
            url: "pageBalanceCutpay.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["cutpay", "surplus", "total", "money"]
            }]
        },
        queryBalanceCutpay: {
            url: "queryBalanceCutpay.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceCutpays",
                args: ["money", "cutpay", "total"]
            }, {
                result: "balanceCutpays-dccount",
                args: ["cutpay", "surplus"]
            }]
        },
        queryBalanceCutpayByOuid: {
            url: "queryBalanceCutpayByOuid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceCutpays",
                args: ["money", "cutpay", "total"]
            }, {
                result: "balanceCutpays-dccount",
                args: ["cutpay", "surplus"]
            }]
        },
        addBalanceCutpay: {
            url: "addBalanceCutpay.do",
            type: "update",
            tranargs: {
                args: ["balanceCutpay.money"]
            }
        },
        submitBalanceCutpay: {
            url: "submitBalanceCutpay.do",
            type: "update",
            tranargs: {
                args: ["balanceCutpay.money"]
            }
        },
        unbindBalanceCutpay: {
            url: "unbindBalanceCutpay.do",
            type: "update",
            tranargs: {
                args: ["balanceCutpay.money"]
            }
        },
        deductBalanceCutpay: {
            url: "deductBalanceCutpay.do",
            type: "update",
            tranargs: {
                args: ["balanceCutpay.money"]
            }
        },

        pageBalanceDccount: {
            url: "pageBalanceDccount.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["cutpay", "surplus"]
            }]
        },
        queryBalanceDccount: {
            url: "queryBalanceDccount.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceDccountes",
                args: ["cutpay", "surplus"]
            }]
        },
        addBalanceDccount: {
            url: "addBalanceDccount.do",
            type: "update",
            tranargs: {
                args: ["balanceDccount.cutpay", "balanceDccount.surplus"]
            }
        },
        updateBalanceDccountForStatus: {
            url: "updateBalanceDccountForStatus.do",
            demo: true
        },
        updateBalanceDccount: {
            url: "updateBalanceDccount.do",
            demo: true
        },
        deleteBalanceSales: {
            url: "deleteBalanceSales.do"
        },
        splitBalanceSales: {
            url: "splitBalanceSales.do"
        },

        pageBalanceSales: {
            url: "pageBalanceSales.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["income", "cost", "payment", "profit"]
            }]
        },
        pageBalanceSalesForBalance: {
            url: "pageBalanceSalesForBalance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["income", "cost", "payment", "profit"]
            }, {
                result: "paging-data-balance",
                args: ["amount", "surplus", "cutpay"]
            }]
        },
        pageBalanceSalesForSupplier: {
            url: "pageBalanceSalesForSupplier.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["income", "cost", "payment", "profit"]
            }]
        },
        queryBalanceSales: {
            url: "queryBalanceSales.do",
            demo: true,
            tranargs: [{
                result: "balanceSaleses",
                args: ["income", "cost", "payment", "profit"]
            }]
        },
        queryBalanceSalesByBsid: {
            url: "queryBalanceSalesByBsid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceSales",
                args: ["income", "cost", "payment", "profit"]
            }]
        },
        createBalanceSales: {
            url: "createBalanceSales.do",
            type: "update",
            tranargs: {
                args: ["balanceSales.income", "balanceSales.cost", "balanceSales.payment", "balanceSales.profit"]
            }
        },
        submitBalanceSales: {
            url: "submitBalanceSales.do",
            type: "update",
            tranargs: {
                args: ["balanceSales.income", "balanceSales.cost", "balanceSales.payment", "balanceSales.profit"]
            }
        },
        unbindBalanceSales: {
            url: "unbindBalanceSales.do",
            type: "update",
            tranargs: {
                args: ["balanceSales.income", "balanceSales.cost", "balanceSales.payment", "balanceSales.profit"]
            }
        },
        countBalanceSalesBalance: {
            url: "countBalanceSalesBalance.do",
            demo: true
        },

        updateBalanceSales: {
            url: "updateBalanceSales.do",
            demo: true
        },

        balanceBalanceSales: {
            url: "balanceBalanceSales.do",
            type: "update",
            tranargs: {
                args: ["balanceSales.income", "balanceSales.payment"]
            }
        },
        lockBalanceSales: {
            url: "lockBalanceSales.do",
            demo: true
        },
        unlockBalanceSales: {
            url: "unlockBalanceSales.do",
            demo: true
        },
        affirmBalanceSales: {
            url: "affirmBalanceSales.do",
            demo: true
        },
        amountBalanceSales: {
            url: "amountBalanceSales.do",
            type: "update",
            tranargs: {
                args: ["balanceSales.income", "balanceSales.cost", "balanceSales.payment", "balanceSales.profit"]
            }
        },
        pageBalanceSalesBalance: {
            url: "pageBalanceSalesBalance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-salesBalance",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }, {
                result: "paging-data-salesBalance-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        queryBalanceSalesBalance: {
            url: "queryBalanceSalesBalance.do",
            type: "query",
            demo: true,
            tranargs: [{
                result: "balanceSalesBalances-salesBalance",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }, {
                result: "balanceSalesBalances-salesBalance-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },

        pageBalanceSelection: {
            url: "pageBalanceSelection.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["income", "cost", "payment", "profit", "discount"]
            }]
        },
        pageBalanceSelectionForBalance: {
            url: "pageBalanceSelectionForBalance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["income", "cost", "payment", "profit", "discount"]
            }, {
                result: "paging-data-balance",
                args: ["amount", "surplus", "cutpay"]
            }]
        },
        pageBalanceSelectionForSupplier: {
            url: "pageBalanceSelectionForSupplier.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["income", "cost", "payment", "profit", "discount"]
            }, {
                result: "paging-data-balance",
                args: ["amount", "surplus", "cutpay"]
            }]
        },
        queryBalanceSelection: {
            url: "queryBalanceSelection.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceSelections",
                args: ["income", "cost", "payment", "profit", "discount"]
            }]
        },
        queryBalanceSelectionByBsid: {
            url: "queryBalanceSelectionByBsid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceSelection",
                args: ["income", "cost", "payment", "profit", "discount"]
            }]
        },

        createBalanceSelection: {
            url: "createBalanceSelection.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.cost", "balanceSelection.payment", "balanceSelection.profit", "balanceSelection.discount"]
            }
        },
        submitBalanceSelection: {
            url: "submitBalanceSelection.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.cost", "balanceSelection.payment", "balanceSelection.profit", "balanceSelection.discount"]
            }
        },
        batchBalanceSelection: {
            url: "batchBalanceSelection.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.cost", "balanceSelection.payment", "balanceSelection.profit", "balanceSelection.discount"]
            }
        },
        unbindBalanceSelection: {
            url: "unbindBalanceSelection.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.cost", "balanceSelection.payment", "balanceSelection.profit", "balanceSelection.discount"]
            }
        },
        lockBalanceSelection: {
            url: "lockBalanceSelection.do",
            demo: true
        },
        unlockBalanceSelection: {
            url: "unlockBalanceSelection.do",
            demo: true
        },
        updateBalanceSelection: {
            url: "updateBalanceSelection.do",
            demo: true
        },
        balanceBalanceSelection: {
            url: "balanceBalanceSelection.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.payment"]
            }
        },
        auditBalanceSelection: {
            url: "auditBalanceSelection.do",
            demo: true
        },
        unauditBalanceSelection: {
            url: "unauditBalanceSelection.do",
            demo: true
        },
        deleteBalanceSelection: {
            url: "deleteBalanceSelection.do"
        },
        splitBalanceSelection: {
            url: "splitBalanceSelection.do"
        },
        amountBalanceSelection: {
            url: "amountBalanceSelection.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.cost", "balanceSelection.payment", "balanceSelection.profit", "balanceSelection.discount"]
            }
        },
        discountBalanceSelection: {
            url: "discountBalanceSelection.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.cost", "balanceSelection.payment", "balanceSelection.profit", "balanceSelection.discount"]
            }
        },

        pageBalanceSelectionItem: {
            url: "pageBalanceSelectionItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-selectionItem",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }, {
                result: "paging-data-selectionItem-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-selectionItem-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        queryBalanceSelectionItem: {
            url: "queryBalanceSelectionItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-selectionItem",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }, {
                result: "paging-data-selectionItem-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-selectionItem-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        fetchBalanceSelectionItem: {
            url: "fetchBalanceSelectionItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceSelection",
                args: ["income", "cost", "payment", "profit", "discount"]
            }]
        },
        countBalanceSelectionItem: {
            url: "countBalanceSelectionItem.do",
            demo: true
        },
        pendingBalanceSelectionItem: {
            url: "pendingBalanceSelectionItem.do",
            type: "update",
            tranargs: {
                args: ["balanceSelection.income", "balanceSelection.cost", "balanceSelection.payment", "balanceSelection.profit"]
            }
        },
        
        pageBalanceOales: {
            url: "pageBalanceOales.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["profit"]
            }]
        },
        pageBalanceOalesForBalance: {
            url: "pageBalanceOalesForBalance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["profit"]
            }, {
                result: "paging-data-balance",
                args: ["amount", "surplus", "cutpay"]
            }]
        },
        queryBalanceOales: {
            url: "queryBalanceOales.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceOaleses",
                args: ["profit"]
            }]
        },
        queryBalanceOalesByBoid: {
            url: "queryBalanceOalesByBoid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "balanceOales",
                args: ["profit"]
            }]
        },
        createBalanceOales: {
            url: "createBalanceOales.do",
            type: "update",
            tranargs: {
                args: ["balanceOales.profit"]
            }
        },
        submitBalanceOales: {
            url: "submitBalanceOales.do",
            type: "update",
            tranargs: {
                args: ["balanceOales.profit"]
            }
        },
        unbindBalanceOales: {
            url: "unbindBalanceOales.do",
            type: "update",
            tranargs: {
                args: ["balanceOales.profit"]
            }
        },
        lockBalanceOales: {
            url: "lockBalanceOales.do",
            demo: true
        },
        unlockBalanceOales: {
            url: "unlockBalanceOales.do",
            demo: true
        },
        updateBalanceOales: {
            url: "updateBalanceOales.do",
            demo: true
        },
        balanceBalanceOales: {
            url: "balanceBalanceOales.do",
        },
        deleteBalanceOales: {
            url: "deleteBalanceOales.do"
        },
        amountBalanceOales: {
            url: "amountBalanceOales.do",
            type: "update",
            tranargs: {
                args: ["balanceOales.profit"]
            }
        },
        pageBalanceOalesItem: {
            url: "pageBalanceOalesItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-oales",
                args: ["total", "award", "profit", "cost", "threshold"]
            }]
        },
        queryBalanceOalesItem: {
            url: "queryBalanceOalesItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-oales",
                args: ["total", "award", "profit", "cost", "threshold"]
            }]
        },
        queryBalanceSelectionRecord: {
            url: "queryBalanceSelectionRecord.do",
            demo: true
        },

        addBalancePicture: {
            url: "addBalancePicture.do",
            intercept: true
        },
        queryBalancePicture: {
            url: "queryBalancePicture.do"
        },
        deleteBalancePicture: {
            url: "deleteBalancePicture.do"
        }
    }
});
;

/* ===== js/api/common.js ===== */
$.extend(api.index, {

});

$.extend(api, {
    common: {
        
        // 登录相关(挑战-响应死代码已删, 密码加固方案§3.8)
        doLogin: {
            url: "doLogin.do",
            intercept: false
        },

        QRCode: {
            url: "QRCode.do",
            demo: true
        },
        wmCode: {
            url: "wmCode.do",
            demo: true
        },

        createTree: {
            url: "createTree.do",
            demo: true
        },

        changeAuthCode: {
            url: "changeAuthCode.do",
            server: "communion"
        },

        // 扫码绑定: 为当前登录用户生成一次性(5分钟)小程序绑定码
        createBindToken: {
            url: "createBindToken.do",
            server: "communion",
            intercept: true
        },

        current: {
            url: "current.do",
            intercept: true
        },

        logout: {
            url: "logout.do"
        },

        pageBuildingNameRule: {
            url: "pageBuildingNameRule.do"
        },
        queryBuildingNameRule: {
            url: "queryBuildingNameRule.do",
            demo: true
        },
        addBuildingNameRule: {
            url: "addBuildingNameRule.do",
            demo: true
        },
        updateBuildingNameRule: {
            url: "updateBuildingNameRule.do",
            demo: true
        },
        deleteBuildingNameRule: {
            url: "deleteBuildingNameRule.do",
            demo: true
        },

        queryMeasurementUnit: {
            url: "queryMeasurementUnit.do",
            demo: true
        },

        queryWorkType: {
            url: "queryWorkType.do",
            demo: true
        },

        updateAuthCode: {
            url: "updateAuthCode.do",
            server: 'communion'
        },

        changeDecorationPaymentForTime: {
            url: "changeDecorationPaymentForTime.do"
        },
        changeMaterialForOrderId: {
            url: "changeMaterialForOrderId.do"
        },
        changeMaterialPaymentForTime: {
            url: "changeMaterialPaymentForTime.do"
        },

        updateQuotationFunctionAreaItemByQuotationIdAType: {
            url: "updateQuotationFunctionAreaItemByQuotationIdAType.do"
        },

        exportMaterialPayment: {
            url: "exportMaterialPayment.do"
        },

        checkMacontrol: {
            url: "checkMacontrol.do",
            server: "communion"
        },
        checkLicense: {
            url: "checkLicense.do",
            server: "communion"
        },

        showImg: {
            url: "showImg.do"
        },
        downloadFile: {
            url: "downloadFile.do"
        },
        uploadImg: {
            url: "uploadImg.do"
        },
        uploadOther: {
            url: "uploadOther.do"
        },
        confirmApproval: {
            url: "confirmApproval.do"
        },
        rejectApproval: {
            url: "rejectApproval.do"
        }
    }
});
;

/* ===== js/api/construction.js ===== */
$.extend(api.index, {
    supervisionIndex: {
        url: "/views/construction/supervision.html"
    },
    supervisionDetailIndex: {
        url: "/views/construction/supervision4detail.html"
    },
    supervisionInDecreaseIndex: {
        url: "/views/construction/supervisionInDecrease.html"
    },
    constructionIndex: {
        url: "/views/construction/construction.html"
    },
    constructionDiaryIndex: {
        url: "/views/construction/constructionDiary.html"
    },
    reworkIndex: {
        url: "/views/construction/rework.html"
    },

    onsiteInspectionRecordIndex: {
        url: "/views/construction/onsiteInspectionRecord.html"
    },
    onsiteInspectionDeductionIndex: {
        url: "/views/construction/onsiteInspectionDeduction.html"
    },

    customerServiceIndex: {
        url: "/views/construction/customer.html"
    },
    customerServiceDetailIndex: {
        url: "/views/construction/customer4detail.html"
    },

    inspectionIndex: {
        url: "/views/construction/inspection.html"
    },
    inspectionDeductionIndex: {
        url: "/views/construction/inspectionDeduction.html"
    },
    inspectionRecordIndex: {
        url: "/views/construction/inspection4record.html"
    },

    acceptanceIndex: {
        url: "/views/construction/acceptance.html"
    },
    acceptanceDetailIndex: {
        url: "/views/construction/acceptance4detail.html"
    },

    customerServiceBackVisitIndex: {
        url: "/views/construction/customer4feedback.html"
    },
    customerServiceComplaintIndex: {
        url: "/views/construction/customer4complaint.html"
    },
    customerServiceGuaranteeIndex: {
        url: "/views/construction/customer4guarantee.html"
    },

    supervisionReworkIndex: {
        url: "/views/construction/supervision4rework.html"
    },
    supervisionAddReduceIndex: {
        url: "/views/construction/supervisionAddReduce.html"
    },
    supervisionReworkDrawingIndex: {
        url: "/views/construction/supervision4drawing.html"
    },

    workerAllocationIndex: {
        url: "/views/construction/allocation.html"
    },
    workerAllocationDetailIndex: {
        url: "/views/construction/allocation4detail.html"
    },

    constructionAccessoryIndex: {
        url: "/views/construction/accessory.html"
    },
    constructionCameraIndex: {
        url: "/views/construction/constructionCamera.html"
    },
    constructionPlan2print: {
        url: "/views/construction/constructionPlan2print.html"
    },
    constructionNode2printIndex: {
        url: "/views/construction/constructionNode2print.html"
    },
    workerSalary2printIndex: {
        url: "/views/construction/workerSalary2print.html"
    },
    constructionRecordIndex: {
        url: "/views/construction/constructionRecord.html"
    },
    constructionProfile4detailIndex: {
        url: "/views/construction/constructionProfile4detail.html"
    },
    drawlineProfile4detailIndex: {
        url: "/views/construction/drawlineProfile4detail.html"
    },
});

$.extend(api, {
    construction: {
        queryAcceptance: {
            url: "queryAcceptance.do",
            demo: true
        },
        updateAcceptance: {
            url: "updateAcceptance.do"
        },

        pageConstruction: {
            url: "pageConstruction.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice"]
            }, {
                result: "paging-data-house",
                args: ["buildArea"]
            }]
        },

        pageConstructionForBase: {
            url: "pageConstructionForBase.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["accessoryLimit", "salaryLimit", "salaryTotal", "accessoryTotal", "salaryLimitTotal"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea"]
            }]
        },

        pageConstructionForSupervision: {
            url: "pageConstructionForSupervision.do",
            demo: true
        },

        pageConstructionForQualiter: {
            url: "pageConstructionForQualiter.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice"]
            }, {
                result: "paging-data-house",
                args: ["buildArea"]
            }]
        },
        pageConstructionForAcceptance: {
            url: "pageConstructionForAcceptance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-house",
                args: ["buildArea"]
            }]
        },

        queryConstructionByOrderId: {
            url: "queryConstructionByOrderId.do",
            demo: true
        },
        updateConstructionByOrderId: {
            url: "updateConstructionByOrderId.do"
        },
        updateConstructionByCid: {
            url: "updateConstructionByCid.do"
        },
        updateConstructionForAdvance: {
            url: "updateConstructionForAdvance.do",
            type: "update",
            tranargs: {
                args: ["construction.accessoryLimit", "construction.salaryLimit"]
            }
        },
        updateConstructionScheduleForNorm: {
            url: "updateConstructionScheduleForNorm.do",
            type: "update",
            tranargs: {
                args: ["constructionSchedule.accessoryLimit", "constructionSchedule.salaryLimit", "constructionSchedule.accessoryTotal", "constructionSchedule.salaryTotal"]
            }
        },
        updateConstructionScheduleForScal: {
            url: "updateConstructionScheduleForScal.do",
            type: "update",
            tranargs: {
                args: ["constructionSchedule.precheck", "constructionSchedule.postcheck", "constructionSchedule.stacheck", "constructionSchedule.fincheck"]
            }
        },
        updateConstructionScheduleForPeriod: {
            url: "updateConstructionScheduleForPeriod.do",
            type: "update",
            tranargs: {
                args: ["constructionSchedule.period"]
            }
        },
        updateConstructionScheduleForSalary: {
            url: "updateConstructionScheduleForSalary.do",
            type: "update"
        },
        limitConstructionScheduleForSalary: {
            url: "limitConstructionScheduleForSalary.do",
            type: "update"
        },
        nextConstructionByOrderId: {
            url: "nextConstructionByOrderId.do"
        },
        openConstruction: {
            url: "openConstruction.do"
        },
        lockConstruction: {
            url: "lockConstruction.do"
        },
        balanceConstruction: {
            url: "balanceConstruction.do"
        },
        rejectConstructionForBalance: {
            url: "rejectConstructionForBalance.do"
        },

        pageConstructionSchedule: {
            url: "pageConstructionSchedule.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "period", "salaryLimit", "accessoryLimit", "salaryTotal", "accessoryTotal", "prenum", "postnum", "planSalary"]
            }, {
                result: "paging-data-construction",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "period", "salaryLimit", "accessoryLimit", "salaryTotal", "accessoryTotal", "planSalary"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea"]
            }]
        },
        queryConstructionScheduleByOrderId: {
            url: "queryConstructionScheduleByOrderId.do",
            tranargs: [{
                result: "constructionSchedules",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "period", "salaryLimit", "accessoryLimit", "salaryTotal", "accessoryTotal", "planSalary"]
            }]
        },
        queryConstructionScheduleByCid: {
            url: "queryConstructionScheduleByCid.do",
            tranargs: [{
                result: "constructionSchedules",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "period", "salaryLimit", "accessoryLimit", "salaryTotal", "accessoryTotal", "planSalary"]
            }]
        },
        queryConstructionScheduleByCsid: {
            url: "queryConstructionScheduleByCsid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "constructionSchedule",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "period", "salaryLimit", "accessoryLimit", "salaryTotal", "accessoryTotal"]
            }]
        },
        queryConstructionScheduleByOrderIdASchedule: {
            url: "queryConstructionScheduleByOrderIdASchedule.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "constructionSchedule",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "period", "salaryLimit", "accessoryLimit", "salaryTotal", "accessoryTotal"]
            }]
        },
        beginConstructionSchedule: {
            url: "beginConstructionSchedule.do"
        },
        finishConstructionSchedule: {
            url: "finishConstructionSchedule.do"
        },
        checkoutConstructionSchedule: {
            url: "checkoutConstructionSchedule.do"
        },
        enterConstructionSchedule: {
            url: "enterConstructionSchedule.do"
        },
        leaveConstructionSchedule: {
            url: "leaveConstructionSchedule.do"
        },
        planConstructionSchedule: {
            url: "planConstructionSchedule.do",
            type: "update",
            tranargs: {
                args: ["constructionSchedule.planSalary"]
            }
        },
        addConstructionSchedule: {
            url: "addConstructionSchedule.do",
            type: "create"
        },
        deleteConstructionSchedule: {
            url: "deleteConstructionSchedule.do",
            type: "del"
        },

        queryConstructionDrawingByOrderId: {
            url: "queryConstructionDrawingByOrderId.do"
        },
        queryConstructionDrawingByCid: {
            url: "queryConstructionDrawingByCid.do"
        },
        addConstructionDrawing: {
            url: "addConstructionDrawing.do",
            intercept: true
        },
        addConstructionDrawings: {
            url: "addConstructionDrawings.do",
            intercept: true
        },
        deleteConstructionDrawing: {
            url: "deleteConstructionDrawing.do"
        },

        pageCustomerServiceBackVisit: {
            url: "pageCustomerServiceBackVisit.do",
            demo: true
        },
        addCustomerServiceBackVisit: {
            url: "addCustomerServiceBackVisit.do"
        },
        updateCustomerServiceBackVisit: {
            url: "updateCustomerServiceBackVisit.do"
        },
        deleteCustomerServiceBackVisit: {
            url: "deleteCustomerServiceBackVisit.do"
        },

        pageCustomerServiceComplaint: {
            url: "pageCustomerServiceComplaint.do",
            demo: true
        },
        addCustomerServiceComplaint: {
            url: "addCustomerServiceComplaint.do"
        },
        updateCustomerServiceComplaint: {
            url: "updateCustomerServiceComplaint.do"
        },
        handleCustomerServiceComplaint: {
            url: "handleCustomerServiceComplaint.do"
        },
        deleteCustomerServiceComplaint: {
            url: "deleteCustomerServiceComplaint.do"
        },

        pageCustomerServiceGuarantee: {
            url: "pageCustomerServiceGuarantee.do",
            demo: true
        },
        addCustomerServiceGuarantee: {
            url: "addCustomerServiceGuarantee.do"
        },
        updateCustomerServiceGuarantee: {
            url: "updateCustomerServiceGuarantee.do"
        },
        deleteCustomerServiceGuarantee: {
            url: "deleteCustomerServiceGuarantee.do"
        },

        pageInspectionRecordByOrderId: {
            url: "pageInspectionRecordByOrderId.do",
            demo: true
        },
        addInspectionRecord: {
            url: "addInspectionRecord.do"
        },
        updateInspectionRecord: {
            url: "updateInspectionRecord.do"
        },
        deleteInspectionRecord: {
            url: "deleteInspectionRecord.do"
        },

        pageReworkByOrderId: {
            url: "pageReworkByOrderId.do",
            demo: true
        },
        addRework: {
            url: "addRework.do"
        },
        updateRework: {
            url: "updateRework.do"
        },
        deleteRework: {
            url: "deleteRework.do"
        },

        queryReworkDrawingByReworkId: {
            url: "queryReworkDrawingByReworkId.do"
        },
        addReworkDrawing: {
            url: "addReworkDrawing.do",
            intercept: true
        },
        deleteReworkDrawingById: {
            url: "deleteReworkDrawingById.do"
        },

        queryConstructerByOrderId: {
            url: "queryConstructerByOrderId.do"
        },
        queryConstructerByCid: {
            url: "queryConstructerByCid.do"
        },
        queryConstructerByCrid: {
            url: "queryConstructerByCrid.do"
        },
        addConstructer: {
            url: "addConstructer.do"
        },
        deleteConstructer: {
            url: "deleteConstructer.do"
        },
        queryConstructerCidByUserId: {
            url: "queryConstructerCidByUserId.do"
        },
        updateConstructerForRate: {
            url: "updateConstructerForRate.do"
        },
        rateConstructer: {
            url: "rateConstructer.do"
        },
        sendConstructer: {
            url: "sendConstructer.do"
        },

        pageConstructerRecord: {
            url: "pageConstructerRecord.do"
        },
        queryConstructerRecord: {
            url: "queryConstructerRecord.do"
        },
        addConstructerRecord: {
            url: "addConstructerRecord.do"
        },

        pageDrawLine: {
            url: "pageDrawLine.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },

        queryDrawLine: {
            url: "queryDrawLine.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "drawLines-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "drawLines-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },

        countDrawLine: {
            url: "countDrawLine.do"
        },
        updateDrawLine: {
            url: "updateDrawLine.do"
        },
        resetDrawLine: {
            url: "resetDrawLine.do"
        },
        applayDrawLine: {
            url: "applayDrawLine.do"
        },
        successDrawLine: {
            url: "successDrawLine.do",
            type: "update",
            tranargs: {
                args: ["constructionNodes.timeLimit","constructionNodes.prenum","constructionNodes.postnum"]
            }
        },
        pretreatDrawLine: {
            url: "pretreatDrawLine.do",
            type: "update",
            tranargs: {
                args: ["constructionNodes.timeLimit","constructionNodes.prenum","constructionNodes.postnum"]
            }
        },
        finishDrawLine: {
            url: "finishDrawLine.do",
            type: "update",
            tranargs: {
                args: ["constructionNodes.timeLimit","constructionNodes.prenum","constructionNodes.postnum"]
            }
        },
        failureDrawLine: {
            url: "failureDrawLine.do"
        },

        pageConstructionInfo: {
            url: "pageConstructionInfo.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["timeLimit", "designPeriod"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea"]
            }]
        },
        queryConstructionInfo: {
            url: "queryConstructionInfo.do",
            type: "query",
            tranargs: [{
                result: "constructionInfo",
                args: ["timeLimit", "designPeriod"]
            }]
        },
        countConstructionInfo: {
            url: "countConstructionInfo.do",
            type: "query",
            tranargs: [{
                result: "constructionInfo",
                args: ["timeLimit", "designPeriod"]
            }]
        },
        queryConstructionInfoByOrderId: {
            url: "queryConstructionInfoByOrderId.do",
            type: "query",
            validate: {
                "constructionInfo.orderId": { required: true, pattern: /^\d{1,15}$/ }
            },
            tranargs: [{
                result: "constructionInfo",
                args: ["timeLimit", "designPeriod"]
            }]
        },
        updateConstructionInfo: {
            url: "updateConstructionInfo.do",
            type: "update",
            tranargs: {
                args: ["constructionInfo.timeLimit", "constructionInfo.designPeriod", "constructionInfo.decoration.house.quoteArea"]
            }
        },
        updateConstructionInfoByOrderId: {
            url: "updateConstructionInfoByOrderId.do",
            type: "update",
            tranargs: {
                args: ["constructionInfo.timeLimit", "constructionInfo.designPeriod", "constructionInfo.decoration.house.quoteArea"]
            }
        },
        handoverConstructionInfo: {
            url: "handoverConstructionInfo.do"
        },

        pageConstructionAccessory: {
            url: "pageConstructionAccessory.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "num", "numLimit"]
            }]
        },
        addConstructionAccessory: {
            url: "addConstructionAccessory.do",
            type: "update",
            tranargs: {
                args: ["constructionAccessory.numLimit"]
            }
        },
        updateConstructionAccessory: {
            url: "updateConstructionAccessory.do",
            type: "update",
            tranargs: {
                args: ["constructionAccessory.numLimit"]
            }
        },

        queryConstructionPlanByOrderId: {
            url: "queryConstructionPlanByOrderId.do",
            type: "query",
            tranargs: [{
                result: "constructionPlans",
                args: ["connum", "comnum", "prenum", "postnum"]
            }]
        },
        makeConstructionPlan: {
            url: "makeConstructionPlan.do",
            type: "update",
            tranargs: {
                args: ["constructionPlan.connum", "constructionPlan.comnum", "constructionPlan.prenum", "constructionPlan.postnum"]
            }
        },
        addConstructionPlan: {
            url: "addConstructionPlan.do",
            type: "update",
            tranargs: {
                args: ["constructionPlan.connum", "constructionPlan.comnum", "constructionPlan.prenum", "constructionPlan.postnum"]
            }
        },
        updateConstructionPlan: {
            url: "updateConstructionPlan.do",
            type: "update",
            tranargs: {
                args: ["constructionPlan.connum", "constructionPlan.comnum", "constructionPlan.prenum", "constructionPlan.postnum"]
            }
        },
        moveConstructionPlan: {
            url: "moveConstructionPlan.do"
        },
        deleteConstructionPlan: {
            url: "deleteConstructionPlan.do"
        },

        queryMaterialPlanByOrderId: {
            url: "queryMaterialPlanByOrderId.do",
            type: "query"
        },
        makeMaterialPlan: {
            url: "makeMaterialPlan.do",
            type: "update"
        },
        addMaterialPlan: {
            url: "addMaterialPlan.do",
            type: "update"
        },
        updateMaterialPlan: {
            url: "updateMaterialPlan.do",
            type: "update"
        },
        confirmMaterialPlan: {
            url: "confirmMaterialPlan.do",
            type: "update"
        },
        cancelMaterialPlan: {
            url: "cancelMaterialPlan.do",
            type: "update"
        },
        deleteMaterialPlan: {
            url: "deleteMaterialPlan.do"
        },

        pageConstructionDiary: {
            url: "pageConstructionDiary.do",
            demo: true
        },
        addConstructionDiary: {
            url: "addConstructionDiary.do",
            intercept: true
        },

        queryConstructionDiaryDrawingByCdid: {
            url: "queryConstructionDiaryDrawingByCdid.do"
        },
        addConstructionDiaryDrawing: {
            url: "addConstructionDiaryDrawing.do",
            intercept: true
        },
        deleteConstructionDiaryDrawing: {
            url: "deleteConstructionDiaryDrawing.do"
        },

        queryQualiter: {
            url: "queryQualiter.do"
        },
        addQualiter: {
            url: "addQualiter.do"
        },
        deleteQualiter: {
            url: "deleteQualiter.do"
        },
        queryConstructionRecordByOrderId: {
            url: "queryConstructionRecordByOrderId.do"
        },

        // -------- 工程单画像/标签 -------------------------
        pageConstructionProfile: {
            url: "pageConstructionProfile.do"
        },
        queryConstructionProfileByCid: {
            url: "queryConstructionProfileByCid.do"
        },
        queryConstructionProfileByOrderId: {
            url: "queryConstructionProfileByOrderId.do"
        },
        queryConstructionProfileByCpid: {
            url: "queryConstructionProfileByCpid.do"
        },
        addConstructionProfile: {
            url: "addConstructionProfile.do"
        },
        makeConstructionProfile: {
            url: "makeConstructionProfile.do"
        },
        handleConstructionProfile: {
            url: "handleConstructionProfile.do"
        },

        // -------- 放线单画像/标签 -------------------------
        pageDrawlineProfile: {
            url: "pageDrawlineProfile.do"
        },
        queryDrawlineProfileByDlid: {
            url: "queryDrawlineProfileByDlid.do"
        },
        queryDrawlineProfileByOrderId: {
            url: "queryDrawlineProfileByOrderId.do"
        },
        queryDrawlineProfileByDpid: {
            url: "queryDrawlineProfileByDpid.do"
        },
        addDrawlineProfile: {
            url: "addDrawlineProfile.do"
        },
        makeDrawlineProfile: {
            url: "makeDrawlineProfile.do"
        },
        handleDrawlineProfile: {
            url: "handleDrawlineProfile.do"
        },

        queryConstructionFunction: {
            url: "queryConstructionFunction.do"
        },
        queryConstructionFunctionByName: {
            url: "queryConstructionFunctionByName.do"
        },
        pageConstructionFunction: {
            url: "pageConstructionFunction.do"
        },
        addConstructionFunction: {
            url: "addConstructionFunction.do"
        },
        updateConstructionFunction: {
            url: "updateConstructionFunction.do"
        },
        deleteConstructionFunction: {
            url: "deleteConstructionFunction.do"
        },

        pageConstructionCamera: {
            url: "pageConstructionCamera.do"
        },
        queryConstructionCameraByOrderId: {
            url: "queryConstructionCameraByOrderId.do"
        },
        queryConstructionCameraLiveUrl: {
            url: "queryConstructionCameraLiveUrl.do"
        },
        addConstructionCamera: {
            url: "addConstructionCamera.do"
        },
        updateConstructionCamera: {
            url: "updateConstructionCamera.do"
        },
        updateConstructionCameraForStatus: {
            url: "updateConstructionCameraForStatus.do"
        },
        updateConstructionCameraForVisible: {
            url: "updateConstructionCameraForVisible.do"
        },
        deleteConstructionCamera: {
            url: "deleteConstructionCamera.do"
        },
        queryConstructionCameraMedia: {
            url: "queryConstructionCameraMedia.do"
        },
        queryConstructionCameraPlayList: {
            url: "queryConstructionCameraPlayList.do"
        },
        captureConstructionCamera: {
            url: "captureConstructionCamera.do"
        }

    }
});
;

/* ===== js/api/data.js ===== */
$.extend(api.index, {
    categoryIndex: {
        url: "/views/data/category.html"
    },
    brandIndex: {
        url: "/views/data/brand.html"
    },
    customerIndex: {
        url: "/views/data/customer.html"
    },
    villageIndex: {
        url: "/views/data/village.html"
    },
    village4condition: {
        url: "/views/data/village4condition.html"
    },
    paymentScale: {
        url: "/views/data/paymentScale.html"
    },
    houseIndex: {
        url: "/views/data/house.html"
    },
    checkUser: {
        url: "/views/data/checkUser.html"
    },
    userLabel: {
        url: "/views/data/userLabel.html"
    },
    customerRecordIndex: {
        url: "/views/data/customerRecord.html"
    },
    customerAccountIndex: {
        url: "/views/data/customerAccount.html"
    },
    assistanceitemIndex: {
        url: "/views/data/assistanceItem.html"
    },
    goods4condition: {
        url: "/views/data/goods4condition.html"
    },
    village4rule: {
        url: "/views/data/village4rule.html"
    },
    buildingNameRuleIndex: {
        url: "/views/data/buildingNameRule.html"
    },
    inspectItem: {
        url: "/views/data/inspectItem.html"
    },
    constructionNodeIndex: {
        url: "/views/data/constructionPeriod4node.html"
    },
    goodsPool4condition: {
        url: "/views/data/goodsPool4condition.html"
    },
});

$.extend(api, {
    data: {
        pageSupplier: {
            url: "pageSupplier.do",
            demo: true
        },
        addSupplier: {
            url: "addSupplier.do",
            server: "communion"
        },
        updateSupplier: {
            url: "updateSupplier.do",
            server: "communion"
        },
        updateSupplierForLogin: {
            url: "updateSupplierForLogin.do",
            server: "communion"
        },
        updateSupplierForPassword: {
            url: "updateSupplierForPassword.do",
            server: "communion"
        },

        pageInstorer: {
            url: "pageInstorer.do",
            demo: true
        },
        addInstorer: {
            url: "addInstorer.do",
            server: "communion"
        },
        updateInstorer: {
            url: "updateInstorer.do",
            server: "communion"
        },
        updateInstorerForLogin: {
            url: "updateInstorerForLogin.do",
            server: "communion"
        },
        updateInstorerForPassword: {
            url: "updateInstorerForPassword.do",
            server: "communion"
        },

        querySupplierUserRightBySId: {
            url: "querySupplierUserRightBySId.do",
            demo: true
        },
        updateSupplierUserRight: {
            url: "updateSupplierUserRight.do",
            server: "communion"
        },

        pageBrand: {
            url: "pageBrand.do",
            demo: true
        },
        queryBrand: {
            url: "queryBrand.do",
            demo: true
        },
        queryBrandByBid: {
            url: "queryBrandByBid.do"
        },
        queryBrandByNo: {
            url: "queryBrandByNo.do"
        },
        queryBrandByCid: {
            url: "queryBrandByCid.do",
            demo: true
        },
        queryBrandByPinyin: {
            url: "queryBrandByPinyin.do"
        },
        queryBrandForAllByPinyin: {
            url: "queryBrandForAllByPinyin.do"
        },
        addBrand: {
            url: "addBrand.do",
            server: "communion"
        },
        updateBrand: {
            url: "updateBrand.do",
            server: "communion"
        },
        updateBrandForStatus: {
            url: "updateBrandForStatus.do",
            server: "communion"
        },
        deleteBrandByBids: {
            url: "deleteBrandByBids.do",
            server: "communion"
        },

        pageBrandPool: {
            url: "pageBrandPool.do"
        },
        queryBrandPoolByName: {
            url: "queryBrandPoolByName.do"
        },
        updateBrandPoolForStatus: {
            url: "updateBrandPoolForStatus.do"
        },
        addBrandPool: {
            url: "addBrandPool.do"
        },
        updateBrandPool: {
            url: "updateBrandPool.do"
        },

        queryRemeasureFormatByBid: {
            url: "queryRemeasureFormatByBid.do",
            type: "query",
            tranargs: [{
                result: "remeasureFormats",
                args: ["value"]
            }]
        },
        queryRemeasureFormatByRfid: {
            url: "queryRemeasureFormatByRfid.do",
            type: "query",
            tranargs: [{
                result: "remeasureFormat",
                args: ["value"]
            }]
        },
        addRemeasureFormat: {
            url: "addRemeasureFormat.do",
            type: "update",
            tranargs: {
                args: ["remeasureFormat.value"]
            }
        },
        updateRemeasureFormat: {
            url: "updateRemeasureFormat.do",
            type: "update",
            tranargs: {
                args: ["remeasureFormat.value"]
            }
        },
        updateRemeasureFormatForStatus: {
            url: "updateRemeasureFormatForStatus.do"
        },

        pageCategory: {
            url: "pageCategory.do",
            demo: true
        },
        queryCategory: {
            url: "queryCategory.do",
            demo: true
        },
        queryCategoryFormatByCid: {
            url: "queryCategoryFormatByCid.do"
        },
        addCategoryFormat: {
            url: "addCategoryFormat.do"
        },
        updateCategoryFormat: {
            url: "updateCategoryFormat.do"
        },
        deleteCategoryFormat: {
            url: "deleteCategoryFormat.do"
        },
        queryCategoryByCId: {
            url: "queryCategoryByCId.do"
        },
        addCategory: {
            url: "addCategory.do",
            server: "communion"
        },
        updateCategory: {
            url: "updateCategory.do",
            server: "communion"
        },
        deleteCategoryByCIds: {
            url: "deleteCategoryByCIds.do",
            server: "communion"
        },

        pageCustomer: {
            url: "pageCustomer.do",
            demo: true
        },
        queryCustomerById: {
            url: "queryCustomerById.do"
        },
        queryCustomerForName: {
            url: "queryCustomerForName.do"
        },
        queryCustomerForContract: {
            url: "queryCustomerForContract.do",
            server: "communion"
        },
        queryCustomerForPhone: {
            url: "queryCustomerForPhone.do",
            server: "communion"
        },
        checkCustomerForPhone: {
            url: "checkCustomerForPhone.do",
            intercept: true
        },
        queryCustomerPhoneByCid: {
            url: "queryCustomerPhoneByCid.do"
        },

        addCustomer: {
            url: "addCustomer.do",
            server: "communion"
        },
        updateCustomer: {
            url: "updateCustomer.do",
            server: "communion"
        },
        updateCustomerForBase: {
            url: "updateCustomerForBase.do",
            server: "communion"
        },
        addCustomerPhone: {
            url: "addCustomerPhone.do",
            server: "communion"
        },
        updateCustomerPhoneForStatus: {
            url: "updateCustomerPhoneForStatus.do",
            server: "communion",
            intercept: true
        },
        updateCustomerNameAPhone: {
            url: "updateCustomerNameAPhone.do",
            server: "communion"
        },
        updateCustomerPhoneForDefault: {
            url: "updateCustomerPhoneForDefault.do",
            server: "communion",
            intercept: true
        },
        existCustomer: {
            url: "existCustomer.do",
            server: "communion"
        },
        registCustomer: {
            url: "registCustomer.do",
            server: "communion"
        },
        authCustomer: {
            url: "authCustomer.do",
            server: "communion"
        },
        confirmCustomer: {
            url: "confirmCustomer.do",
            server: "communion"
        },
        signateCustomer: {
            url: "signateCustomer.do",
            server: "communion"
        },
        resetCustomer: {
            url: "resetCustomer.do",
            server: "communion"
        },

        pageVillage: {
            url: "pageVillage.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["mileage"]
            }]
        },
        queryVillage: {
            url: "queryVillage.do",
            type: "query",
            tranargs: [{
                result: "villages",
                args: ["mileage"]
            }]
        },
        queryVillageByVid: {
            url: "queryVillageByVid.do",
            type: "query",
            tranargs: [{
                result: "villages",
                args: ["mileage"]
            }]
        },
        queryVillageForNameByPinyin: {
            url: "queryVillageForNameByPinyin.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "villages",
                args: ["mileage"]
            }]
        },
        addVillage: {
            url: "addVillage.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["village.mileage"]
            }
        },
        updateVillage: {
            url: "updateVillage.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["village.mileage"]
            }
        },
        updateVillageForStatus: {
            url: "updateVillageForStatus.do",
            server: "communion"
        },
        updateVillageForPosition: {
            url: "updateVillageForPosition.do",
            server: "communion"
        },
        updateVillageForUrl: {
            url: "updateVillageForUrl.do",
            server: "communion"
        },
        locateVillage: {
            url: "locateVillage.do",
            server: "communion"
        },
        queryVillageRule: {
            url: "queryVillageRule.do",
            type: "query",
            tranargs: [{
                result: "villageRules",
                args: ["price"]
            }]
        },
        addVillageRule: {
            url: "addVillageRule.do",
            server: "communion"
        },
        deleteVillageRule: {
            url: "deleteVillageRule.do",
            server: "communion"
        },

        // 楼盘命名规则管理
        pageBuildingNameRule: {
            url: "pageBuildingNameRule.do",
            type: "query"
        },
        queryBuildingNameRule: {
            url: "queryBuildingNameRule.do",
            type: "query"
        },
        addBuildingNameRule: {
            url: "addBuildingNameRule.do",
            server: "communion"
        },
        updateBuildingNameRule: {
            url: "updateBuildingNameRule.do",
            server: "communion"
        },
        deleteBuildingNameRule: {
            url: "deleteBuildingNameRule.do",
            server: "communion"
        },

        pageHouse: {
            url: "pageHouse.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryHouseByHid: {
            url: "queryHouseByHid.do",
            type: "query",
            tranargs: [{
                result: "house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryHouseForNumber: {
            url: "queryHouseForNumber.do",
            validate: {
                "house.hid": { required: true, pattern: /^\d{1,11}$/ }
            }
        },
        queryHouseByNoAHnum: {
            url: "queryHouseByNoAHnum.do",
            type: "query",
            tranargs: [{
                result: "house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        addHouse: {
            url: "addHouse.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["house.buildArea", "house.freeArea", "house.innerArea", "house.totalArea"],
                query: [{
                    result: "house",
                    args: ["buildArea", "freeArea", "innerArea", "totalArea"]
                }]
            }
        },
        updateHouse: {
            url: "updateHouse.do",
            intercept: true,
            server: "communion",
            type: "update",
            tranargs: {
                args: ["house.buildArea", "house.freeArea", "house.innerArea", "house.totalArea"]
            }
        },
        existHouse: {
            url: "existHouse.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["house.buildArea", "house.freeArea", "house.innerArea", "house.totalArea"]
            }
        },

        pageConstructionPace: {
            url: "pageConstructionPace.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["upperArea", "lowerArea", "period", "designPeriod"]
            }]
        },
        queryConstructionPace: {
            url: "queryConstructionPace.do",
            type: "update",
            tranargs: {
                args: ["constructionPace.upperArea", "constructionPace.lowerArea", "constructionPace.period", "constructionPace.designPeriod"],
                query: [{
                    result: "constructionPace",
                    args: ["upperArea", "lowerArea", "period", "designPeriod"]
                }]
            }
        },
        addConstructionPace: {
            url: "addConstructionPace.do",
            type: "update",
            tranargs: {
                args: ["constructionPace.upperArea", "constructionPace.lowerArea", "constructionPace.period", "constructionPace.designPeriod"]
            }
        },
        updateConstructionPace: {
            url: "updateConstructionPace.do",
            type: "update",
            tranargs: {
                args: ["constructionPace.upperArea", "constructionPace.lowerArea", "constructionPace.period", "constructionPace.designPeriod"]
            }
        },
        deleteConstructionPace: {
            url: "deleteConstructionPace.do"
        },

        pageConstructionPaceNode: {
            url: "pageConstructionPaceNode.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["connum", "comnum", "prenum", "postnum"]
            }]
        },
        queryConstructionPaceNode: {
            url: "queryConstructionPaceNode.do",
            type: "query",
            tranargs: [{
                result: "constructionPaceNodes",
                args: ["connum", "comnum", "prenum", "postnum"]
            }]
        },
        addConstructionPaceNode: {
            url: "addConstructionPaceNode.do",
            type: "update",
            tranargs: {
                args: ["constructionPaceNode.connum", "constructionPaceNode.comnum", "constructionPaceNode.prenum", "constructionPaceNode.postnum"]
            }
        },
        updateConstructionPaceNode: {
            url: "updateConstructionPaceNode.do",
            type: "update",
            tranargs: {
                args: ["constructionPaceNode.connum", "constructionPaceNode.comnum", "constructionPaceNode.prenum", "constructionPaceNode.postnum"]
            }
        },
        updateConstructionPaceNodeForStatus: {
            url: "updateConstructionPaceNodeForStatus.do"
        },

        pageConstructionPeriod: {
            url: "pageConstructionPeriod.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["upperArea", "lowerArea", "period"]
            }]
        },
        queryConstructionPeriod: {
            url: "queryConstructionPeriod.do",
            type: "update",
            tranargs: {
                args: ["constructionPeriod.upperArea", "constructionPeriod.lowerArea", "constructionPeriod.period"],
                query: [{
                    result: "constructionPeriods",
                    args: ["upperArea", "lowerArea", "period"]
                }]
            }
        },
        addConstructionPeriod: {
            url: "addConstructionPeriod.do",
            type: "update",
            tranargs: {
                args: ["constructionPeriod.upperArea", "constructionPeriod.lowerArea", "constructionPeriod.period"]
            }
        },
        updateConstructionPeriod: {
            url: "updateConstructionPeriod.do",
            type: "update",
            tranargs: {
                args: ["constructionPeriod.upperArea", "constructionPeriod.lowerArea", "constructionPeriod.period"]
            }
        },
        deleteConstructionPeriod: {
            url: "deleteConstructionPeriod.do"
        },

        queryConstructionPeriodNodeByCpid: {
            url: "queryConstructionPeriodNodeByCpid.do",
            type: "query",
            tranargs: [{
                result: "constructionPeriodNodes",
                args: ["period"]
            }]
        },
        addConstructionPeriodNode: {
            url: "addConstructionPeriodNode.do",
            type: "update",
            tranargs: {
                args: ["constructionPeriodNode.period"]
            }
        },
        deleteConstructionPeriodNodeByCpnid: {
            url: "deleteConstructionPeriodNodeByCpnid.do",
        },

        pageDrawlineGroup: {
            url: "pageDrawlineGroup.do"
        },
        queryDrawlineGroup: {
            url: "queryDrawlineGroup.do"
        },
        addDrawlineGroup: {
            url: "addDrawlineGroup.do"
        },
        updateDrawlineGroup: {
            url: "updateDrawlineGroup.do"
        },
        updateDrawlineGroupForStatus: {
            url: "updateDrawlineGroupForStatus.do"
        },

        pageMeasurementUnit: {
            url: "pageMeasurementUnit.do"
        },
        queryMeasurementUnit: {
            url: "queryMeasurementUnit.do"
        },
        addMeasurementUnit: {
            url: "addMeasurementUnit.do",
            server: "communion"
        },
        updateMeasurementUnit: {
            url: "updateMeasurementUnit.do",
            server: "communion"
        },

        pageConstructionNode: {
            url: "pageConstructionNode.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "timeLimit", "salaryLimit", "salaryFloor", "accessoryLimit", "account"]
            }]
        },
        queryConstructionNode: {
            url: "queryConstructionNode.do",
            type: "query",
            tranargs: [{
                result: "constructionNodes",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "timeLimit", "salaryLimit", "salaryFloor", "accessoryLimit", "account"]
            }]
        },
        queryConstructionNodeByCnid: {
            url: "queryConstructionNodeByCnid.do",
            type: "query",
            tranargs: [{
                result: "constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "timeLimit", "salaryLimit", "salaryFloor", "accessoryLimit", "account"]
            }]
        },
        queryConstructionNodeByOrderId: {
            url: "queryConstructionNodeByOrderId.do",
            type: "query",
            tranargs: [{
                result: "constructionNodes",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "timeLimit", "salaryLimit", "salaryFloor", "accessoryLimit", "account"]
            }]
        },
        queryConstructionNodeForGroup: {
            url: "queryConstructionNodeForGroup.do",
            type: "query",
            tranargs: [{
                result: "constructionNodes",
                args: ["precheck", "postcheck", "stacheck", "fincheck", "timeLimit", "salaryLimit", "salaryFloor", "accessoryLimit", "account"]
            }]
        },
        addConstructionNode: {
            url: "addConstructionNode.do",
            type: "update",
            tranargs: {
                args: ["constructionNode.precheck", "constructionNode.postcheck", "constructionNode.stacheck", "constructionNode.fincheck", "constructionNode.timeLimit", "constructionNode.salaryLimit", "constructionNode.salaryFloor", "constructionNode.accessoryLimit", "constructionNode.account"]
            }
        },
        updateConstructionNode: {
            url: "updateConstructionNode.do",
            type: "update",
            tranargs: {
                args: ["constructionNode.precheck", "constructionNode.postcheck", "constructionNode.stacheck", "constructionNode.fincheck", "constructionNode.timeLimit", "constructionNode.salaryLimit", "constructionNode.salaryFloor", "constructionNode.accessoryLimit", "constructionNode.account"]
            }
        },
        updateConstructionNodeForStatus: {
            url: "updateConstructionNodeForStatus.do"
        },

        pageMaterialPlanNode: {
            url: "pageMaterialPlanNode.do",
            type: "query"
        },
        queryMaterialPlanNode: {
            url: "queryMaterialPlanNode.do",
            type: "query"
        },
        addMaterialPlanNode: {
            url: "addMaterialPlanNode.do",
            type: "update"
        },
        updateMaterialPlanNode: {
            url: "updateMaterialPlanNode.do",
            type: "update"
        },
        updateMaterialPlanNodeForStatus: {
            url: "updateMaterialPlanNodeForStatus.do"
        },

        queryPaymentScale: {
            url: "queryPaymentScale.do"
        },
        addPaymentScale: {
            url: "addPaymentScale.do",
        },
        deletePaymentScale: {
            url: "deletePaymentScale.do"
        },
        updatePaymentScaleForStatus: {
            url: "updatePaymentScaleForStatus.do"
        },
        queryPaymentScaleItemByPsid: {
            url: "queryPaymentScaleItemByPsid.do",
            type: "query",
            tranargs: [{
                result: "paymentScaleItems",
                args: ["scale"]
            }]
        },
        fetchPaymentScaleItem: {
            url: "fetchPaymentScaleItem.do",
            type: "query",
            tranargs: [{
                result: "paymentScaleItems",
                args: ["scale"]
            }]
        },
        queryPaymentScaleItem: {
            url: "queryPaymentScaleItem.do",
            type: "query",
            tranargs: [{
                result: "paymentScaleItem",
                args: ["scale"]
            }]
        },
        addPaymentScaleItem: {
            url: "addPaymentScaleItem.do",
            type: "update",
            tranargs: {
                args: ["paymentScaleItem.scale"]
            }
        },
        deletePaymentScaleItem: {
            url: "deletePaymentScaleItem.do"
        },

        queryChainPage: {
            url: "queryChainPage.do"
        },
        queryChainPageForSelf: {
            url: "queryChainPageForSelf.do"
        },
        addChainPage: {
            url: "addChainPage.do"
        },
        deleteChainPage: {
            url: "deleteChainPage.do"
        },

        querySalesMatching: {
            url: "querySalesMatching.do"
        },
        addSalesMatching: {
            url: "addSalesMatching.do"
        },
        updateSalesMatching: {
            url: "updateSalesMatching.do"
        },
        updateSalesMatchingForStatus: {
            url: "updateSalesMatchingForStatus.do"
        },

        pageLabel: {
            url: "pageLabel.do"
        },
        queryLabel: {
            url: "queryLabel.do"
        },
        addLabel: {
            url: "addLabel.do"
        },
        updateLabel: {
            url: "updateLabel.do"
        },
        updateLabelForStatus: {
            url: "updateLabelForStatus.do"
        },
        queryUserLabelByUid: {
            url: "queryUserLabelByUid.do"
        },
        pickUserLabel: {
            url: "pickUserLabel.do"
        },
        addUserLabel: {
            url: "addUserLabel.do"
        },
        deleteUserLabel: {
            url: "deleteUserLabel.do"
        },

        pageSurveyTemplate: {
            url: "pageSurveyTemplate.do"
        },
        querySurveyTemplate: {
            url: "querySurveyTemplate.do"
        },
        querySurveyTemplateByStid: {
            url: "querySurveyTemplateByStid.do"
        },
        addSurveyTemplate: {
            url: "addSurveyTemplate.do"
        },
        updateSurveyTemplate: {
            url: "updateSurveyTemplate.do"
        },
        updateSurveyTemplateForStatus: {
            url: "updateSurveyTemplateForStatus.do"
        },
        deleteSurveyTemplate: {
            url: "deleteSurveyTemplate.do"
        },
        copySurveyTemplate: {
            url: "copySurveyTemplate.do"
        },

        pageChating: {
            url: "pageChating.do"
        },
        queryChating: {
            url: "queryChating.do"
        },
        addChating: {
            url: "addChating.do"
        },
        updateChating: {
            url: "updateChating.do"
        },
        updateChatingForStatus: {
            url: "updateChatingForStatus.do"
        },
        deleteChating: {
            url: "deleteChating.do"
        },

        pageConstructionCost: {
            url: "pageConstructionCost.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["areaLeft", "areaRight", "accessory", "salary"]
            }]
        },
        queryConstructionCost: {
            url: "queryConstructionCost.do"
        },
        addConstructionCost: {
            url: "addConstructionCost.do",
            type: "update",
            tranargs: {
                args: ["constructionCost.areaLeft", "constructionCost.areaRight", "constructionCost.accessory", "constructionCost.salary"]
            }
        },
        updateConstructionCost: {
            url: "updateConstructionCost.do",
            type: "update",
            tranargs: {
                args: ["constructionCost.areaLeft", "constructionCost.areaRight", "constructionCost.accessory", "constructionCost.salary"]
            }
        },
        updateConstructionCostForStatus: {
            url: "updateConstructionCostForStatus.do"
        },

        pageAccessoriesType: {
            url: "pageAccessoriesType.do"
        },
        queryAccessoriesType: {
            url: "queryAccessoriesType.do"
        },
        queryAccessoriesTypeByWtid: {
            url: "queryAccessoriesTypeByWtid.do"
        },
        updateAccessoriesTypeForStatus: {
            url: "updateAccessoriesTypeForStatus.do"
        },
        addAccessoriesType: {
            url: "addAccessoriesType.do"
        },
        updateAccessoriesType: {
            url: "updateAccessoriesType.do"
        },

        pageColor: {
            url: "pageColor.do",
            type: "query",
            tranargs: [{
                result: "paging-data-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },

        queryColorByGid: {
            url: "queryColorByGid.do",
            type: "query",
            tranargs: [{
                result: "colors-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryColorForEnableByGid: {
            url: "queryColorForEnableByGid.do",
            type: "query",
            tranargs: [{
                result: "colors-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        addColor: {
            url: "addColor.do"
        },
        updateColorForStatus: {
            url: "updateColorForStatus.do"
        },

        pageFormat: {
            url: "pageFormat.do",
            type: "query",
            tranargs: [{
                result: "paging-data-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },

        queryFormatByGid: {
            url: "queryFormatByGid.do",
            type: "query",
            tranargs: [{
                result: "formats-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryFormatForEnableByGid: {
            url: "queryFormatForEnableByGid.do",
            type: "query",
            tranargs: [{
                result: "formats-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        addFormat: {
            url: "addFormat.do"
        },
        updateFormatForStatus: {
            url: "updateFormatForStatus.do"
        },

        pageGoods: {
            url: "pageGoods.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        pageGoodsForAdvance: {
            url: "pageGoodsForAdvance.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryGoods: {
            url: "queryGoods.do",
            type: "query",
            tranargs: [{
                result: "goodes",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryGoodsByNo: {
            url: "queryGoodsByNo.do",
            type: "query",
            tranargs: [{
                result: "goodes",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryGoodsByName: {
            url: "queryGoodsByName.do",
            type: "query",
            tranargs: [{
                result: "goodes",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryGoodsByAtid: {
            url: "queryGoodsByAtid.do",
            type: "query",
            tranargs: [{
                result: "goodes",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryGoodsByBarcode: {
            url: "queryGoodsByBarcode.do",
            type: "query",
            tranargs: [{
                result: "goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryGoodsByGId: {
            url: "queryGoodsByGId.do",
            type: "query",
            tranargs: [{
                result: "goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryGoodsByGpid: {
            url: "queryGoodsByGpid.do",
            type: "query",
            tranargs: [{
                result: "goodes",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        addGoods: {
            url: "addGoods.do",
            type: "update",
            tranargs: {
                args: ["goods.pieceNum", "goods.purchase", "goods.selling", "goods.confine"]
            }
        },

        updateGoods: {
            url: "updateGoods.do",
            type: "update",
            tranargs: {
                args: ["goods.pieceNum", "goods.purchase", "goods.selling", "goods.confine"]
            }
        },
        updateGoodsForStatus: {
            url: "updateGoodsForStatus.do"
        },
        showGoods: {
            url: "showGoods.do"
        },

        pageGoodsRecord: {
            url: "pageGoodsRecord.do"
        },
        addGoodsRecord: {
            url: "addGoodsRecord.do"
        },

        queryGoodsPackage: {
            url: "queryGoodsPackage.do",
            type: "query",
            tranargs: [{
                result: "goodsPackages",
                args: ["num", "purchase", "selling", "pieceNum", "confine", "cvalue"]
            }, {
                result: "goodsPackages-goods",
                args: ["purchase", "selling", "pieceNum", "confine", "cvalue"]
            }]
        },
        addGoodsPackage: {
            url: "addGoodsPackage.do",
            type: "update",
            tranargs: {
                args: ["goodsPackages.num", "goodsPackages.purchase", "goodsPackages.selling", "goodsPackages.pieceNum", "goodsPackages.confine", "goodsPackages.cvalue", ]
            }
        },
        updateGoodsPackage: {
            url: "updateGoodsPackage.do",
            type: "update",
            tranargs: {
                args: ["goodsPackage.num", "goodsPackage.purchase", "goodsPackage.selling", "goodsPackage.pieceNum", "goodsPackage.confine", "goodsPackage.cvalue", ]
            }
        },
        deleteGoodsPackage: {
            url: "deleteGoodsPackage.do",
        },

        pagePrice: {
            url: "pagePrice.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["purchase", "selling", "cvalue", "confine"]
            }, {
                result: "paging-data-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryPriceByGid: {
            url: "queryPriceByGid.do",
            type: "query",
            tranargs: [{
                result: "prices",
                args: ["purchase", "selling", "cvalue", "confine"]
            }, {
                result: "prices-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryPriceByPid: {
            url: "queryPriceByPid.do",
            type: "query",
            tranargs: [{
                result: "price",
                args: ["purchase", "selling", "cvalue", "confine"]
            }, {
                result: "price-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        addPrice: {
            url: "addPrice.do",
            type: "update",
            tranargs: {
                args: ["price.purchase", "price.selling", "price.cvalue", "price.confine"]
            }
        },
        updatePriceForStatus: {
            url: "updatePriceForStatus.do"
        },
        deletePrice: {
            url: "deletePrice.do"
        },

        pageAoods: {
            url: "pageAoods.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["totalimit", "balance", "selling", "normnum", "storenum"]
            }, {
                result: "paging-data-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryAoods: {
            url: "queryAoods.do",
            type: "query",
            tranargs: [{
                result: "aoodes",
                args: ["totalimit", "balance", "selling", "normnum", "storenum"]
            }, {
                result: "aoodes-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryAoodsByName: {
            url: "queryAoodsByName.do",
            type: "query",
            tranargs: [{
                result: "aoodes",
                args: ["totalimit", "balance", "selling", "normnum", "storenum"]
            }, {
                result: "aoodes-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        queryAoodsByAtid: {
            url: "queryAoodsByAtid.do",
            type: "query",
            tranargs: [{
                result: "aoodes",
                args: ["totalimit", "balance", "selling", "normnum", "storenum"]
            }, {
                result: "aoodes-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        addAoods: {
            url: "addAoods.do",
            type: "update",
            tranargs: {
                args: ["aoods.totalimit", "aoods.balance", "aoods.selling", "aoods.normnum", "aoods.storenum"]
            }
        },
        updateAoods: {
            url: "updateAoods.do",
            type: "update",
            tranargs: {
                args: ["aoods.totalimit", "aoods.balance", "aoods.selling", "aoods.normnum", "aoods.storenum"]
            }
        },
        updateAoodsForStatus: {
            url: "updateAoodsForStatus.do"
        },
        updateAoodsForNorm: {
            url: "updateAoodsForNorm.do"
        },
        updateAoodsForAdvance: {
            url: "updateAoodsForAdvance.do"
        },
        copyAoods: {
            url: "copyAoods.do"
        },

        pageSoods: {
            url: "pageSoods.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num", "selling", "cost", "balance"]
            }, {
                result: "paging-data-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        querySoodsByName: {
            url: "querySoodsByName.do",
            type: "query",
            tranargs: [{
                result: "soodes",
                args: ["num", "selling", "cost", "balance"]
            }, {
                result: "soodes-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        querySoods: {
            url: "querySoods.do",
            type: "query",
            tranargs: [{
                result: "soodes",
                args: ["num", "selling", "cost", "balance"]
            }, {
                result: "soodes-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        addSoods: {
            url: "addSoods.do",
            type: "update",
            tranargs: {
                args: ["soods.num", "soods.selling", "soods.cost", "soods.balance"]
            }
        },

        updateSoods: {
            url: "updateSoods.do",
            type: "update",
            tranargs: {
                args: ["soods.selling", "soods.cost", "soods.balance"]
            }
        },
        updateSoodsForStatus: {
            url: "updateSoodsForStatus.do"
        },
        copySoods: {
            url: "copySoods.do"
        },
        deleteSoods: {
            url: "deleteSoods.do"
        },

        pageSoodsItemByQiid: {
            url: "pageSoodsItemByQiid.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num", "selling"]
            }, {
                result: "paging-data-goods",
                args: ["addPrice", "unitPrice", "subPrice"]
            }, {
                result: "paging-data-quotationItem",
                args: ["pieceNum", "purchase", "selling"]
            }]
        },
        pageSoodsItemBySid: {
            url: "pageSoodsItemBySid.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num", "selling"]
            }, {
                result: "paging-data-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }, {
                result: "paging-data-quotationItem",
                args: ["pieceNum", "purchase", "selling"]
            }]
        },
        querySoodsItemByQiid: {
            url: "querySoodsItemByQiid.do",
            type: "query",
            tranargs: [{
                result: "soodsItems",
                args: ["num", "selling"]
            }, {
                result: "soodsItems-goods",
                args: ["pieceNum", "purchase", "selling"]
            }, {
                result: "soodsItems-quotationItem",
                args: ["pieceNum", "purchase", "selling"]
            }, ]
        },
        querySoodsItemBySid: {
            url: "querySoodsItemBySid.do",
            type: "query",
            tranargs: [{
                result: "soodsItems",
                args: ["num", "selling"]
            }, {
                result: "soodsItems-goods",
                args: ["pieceNum", "purchase", "selling"]
            }, {
                result: "soodsItems-quotationItem",
                args: ["pieceNum", "purchase", "selling"]
            }, ]
        },
        addSoodsItem: {
            url: "addSoodsItem.do",
            type: "update",
            tranargs: {
                args: ["soodsItem.quotationItem.unitPrice"]
            }
        },
        deleteSoodsItem: {
            url: "deleteSoodsItem.do"
        },

        pageNoods: {
            url: "pageNoods.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["selling", "balance", "surplus"]
            }]
        },
        queryNoods: {
            url: "queryNoods.do",
            type: "query",
            tranargs: [{
                result: "noodes",
                args: ["selling", "balance", "surplus"]
            }]
        },
        queryNoodsByName: {
            url: "queryNoodsByName.do",
            type: "query",
            tranargs: [{
                result: "noodes",
                args: ["selling", "balance", "surplus"]
            }]
        },
        queryNoodsForGroup: {
            url: "queryNoodsForGroup.do",
            type: "query",
            tranargs: [{
                result: "noodes",
                args: ["selling", "balance", "surplus"]
            }]
        },
        addNoods: {
            url: "addNoods.do",
            type: "update",
            tranargs: {
                args: ["noods.selling", "noods.balance", "noods.surplus"]
            }
        },
        updateNoods: {
            url: "updateNoods.do",
            type: "update",
            tranargs: {
                args: ["noods.selling", "noods.balance", "noods.surplus"]
            }
        },
        updateNoodsForStatus: {
            url: "updateNoodsForStatus.do"
        },

        updateNoodsForParent: {
            url: "updateNoodsForParent.do"
        },
        updateNoodsForCalc: {
            url: "updateNoodsForCalc.do"
        },

        pageAoodsCost: {
            url: "pageAoodsCost.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["numLimit"]
            }, {
                result: "paging-data-constructionCost",
                args: ["areaLeft", "areaRight", "accessory", "salary"]
            }]
        },
        addAoodsCost: {
            url: "addAoodsCost.do",
            type: "update",
            tranargs: {
                args: ["aoodsCost.numLimit"]
            }
        },
        deleteAoodsCost: {
            url: "deleteAoodsCost.do"
        },

        pageAoodsCharge: {
            url: "pageAoodsCharge.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["price", "surplus"]
            }]
        },
        queryAoodsChargeByAid: {
            url: "queryAoodsChargeByAid.do",
            type: "query",
            tranargs: [{
                result: "aoodsCharges",
                args: ["price", "surplus"]
            }]
        },
        addAoodsCharge: {
            url: "addAoodsCharge.do",
            type: "update",
            tranargs: {
                args: ["aoodsCharge.price", "aoodsCharge.surplus"]
            },
        },
        updateAoodsCharge: {
            url: "updateAoodsCharge.do",
            type: "update",
            tranargs: {
                args: ["aoodsCharge.price", "aoodsCharge.surplus"]
            },
        },
        deleteAoodsCharge: {
            url: "deleteAoodsCharge.do"
        },

        pageHouseLayout: {
            url: "pageHouseLayout.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["area"]
            }]
        },
        queryHouseLayout: {
            url: "queryHouseLayout.do",
            type: "query",
            tranargs: [{
                result: "houseLayouts",
                args: ["area"]
            }]
        },
        addHouseLayout: {
            url: "addHouseLayout.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["houseLayout.Area"]
            }
        },
        deleteHouseLayout: {
            url: "deleteHouseLayout.do",
            server: "communion"
        },

        // 公共项-工费
        pageCormrice: {
            url: "pageCormrice.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["trannum", "salary"]
            }]
        },
        queryCormriceByQcid: {
            url: "queryCormriceByQcid.do",
            type: "query",
            tranargs: [{
                result: "cormrices",
                args: ["trannum", "salary"]
            }, {
                result: "cormrices-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }]
        },
        addCormrice: {
            url: "addCormrice.do",
            type: "update",
            tranargs: {
                args: ["cormrice.trannum", "cormrice.salary"]
            }
        },
        queryCormriceByQfid: {
            url: "queryCormriceByQfid.do",
            type: "query",
            tranargs: [{
                result: "cormrices",
                args: ["trannum", "salary"]
            }, {
                result: "cormrices-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }]
        },
        deleteCormrice: {
            url: "deleteCormrice.do"
        },

        // 公共项-工时
        pageCormtime: {
            url: "pageCormtime.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["trannum", "workdays"]
            }]
        },
        queryCormtimeByQfid: {
            url: "queryCormtimeByQfid.do",
            type: "query",
            tranargs: [{
                result: "cormtimes",
                args: ["trannum", "workdays"]
            }, {
                result: "cormtimes-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }]
        },
        addCormtime: {
            url: "addCormtime.do",
            type: "update",
            tranargs: {
                args: ["cormtime.trannum", "cormtime.workdays"]
            }
        },
        deleteCormtime: {
            url: "deleteCormtime.do"
        },

        // 公共项-材料
        pageCormood: {
            url: "pageCormood.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["normnum", "storenum", "price"]
            }]
        },
        queryCormoodByQfid: {
            url: "queryCormoodByQfid.do",
            type: "query",
            tranargs: [{
                result: "cormoods",
                args: ["normnum", "storenum", "price"]
            }]
        },
        addCormood: {
            url: "addCormood.do",
            type: "update",
            tranargs: {
                args: ["cormood.normnum", "cormood.storenum", "cormood.price"]
            }
        },
        deleteCormood: {
            url: "deleteCormood.do"
        },

        // 定额
        pageNormrice: {
            url: "pageNormrice.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["trannum", "salary", "stuff"]
            }, {
                result: "paging-data-quotationItem",
                args: ["unitPrice"]
            }]
        },
        queryNormriceByQiid: {
            url: "queryNormriceByQiid.do",
            type: "query",
            tranargs: [{
                result: "normrices",
                args: ["trannum", "salary", "stuff"]
            }, {
                result: "normrices-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }]
        },
        addNormrice: {
            url: "addNormrice.do",
            type: "update",
            tranargs: {
                args: ["normrice.trannum", "normrice.salary", "normrice.stuff"]
            }
        },
        deleteNormrice: {
            url: "deleteNormrice.do"
        },

        // 定额工期
        pageNormtime: {
            url: "pageNormtime.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["trannum", "workdays"]
            }, {
                result: "paging-data-quotationItem",
                args: ["unitPrice"]
            }]
        },
        queryNormtimeByQiid: {
            url: "queryNormtimeByQiid.do",
            type: "query",
            tranargs: [{
                result: "normtimes",
                args: ["trannum", "workdays"]
            }, {
                result: "normtimes-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }]
        },
        addNormtime: {
            url: "addNormtime.do",
            type: "update",
            tranargs: {
                args: ["normtime.trannum", "normtime.workdays"]
            }
        },
        deleteNormtime: {
            url: "deleteNormtime.do"
        },

        pageNormood: {
            url: "pageNormood.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "paging-data-quotationItem",
                args: ["unitPrice"]
            }]
        },
        queryNormoodByQiid: {
            url: "queryNormoodByQiid.do",
            type: "query",
            tranargs: [{
                result: "normoods",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "normoods-goods",
                args: ["purchase", "selling", "pieceNum", "confine"]
            }]
        },
        addNormood: {
            url: "addNormood.do",
            type: "update",
            tranargs: {
                args: ["normood.normnum", "normood.storenum", "normood.price"]
            }
        },
        deleteNormood: {
            url: "deleteNormood.do"
        },

        pageChart: {
            url: "pageChart.do"
        },
        queryChart: {
            url: "queryChart.do"
        },
        queryChartForLogin: {
            url: "queryChartForLogin.do"
        },
        queryChartByRid: {
            url: "queryChartByRid.do"
        },
        updateRoleChartByRid: {
            url: "updateRoleChartByRid.do"
        },

        // 业务类型
        pageDecorationBusitype: {
            url: "pageDecorationBusitype.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["notSalesmanRate"]
            }]
        },
        queryDecorationBusitype: {
            url: "queryDecorationBusitype.do",
            type: "query",
            intercept: true,
            tranargs: [{
                result: "decorationBusitypes",
                args: ["notSalesmanRate"]
            }]
        },
        addDecorationBusitype: {
            url: "addDecorationBusitype.do",
            type: "update",
            tranargs: {
                args: ["decorationBusitype.notSalesmanRate"]
            }
        },
        updateDecorationBusitype: {
            url: "updateDecorationBusitype.do",
            type: "update",
            tranargs: {
                args: ["decorationBusitype.notSalesmanRate"]
            }
        },
        updateDecorationBusitypeForStatus: {
            url: "updateDecorationBusitypeForStatus.do",
            type: "update",
            tranargs: {
                args: ["decorationBusitype.notSalesmanRate"]
            }
        },

        pageDecorationAtttype: {
            url: "pageDecorationAtttype.do",
            demo: true
        },
        queryDecorationAtttype: {
            url: "queryDecorationAtttype.do"
        },
        updateDecorationAtttype: {
            url: "updateDecorationAtttype.do",
            type: "update"
        },

        pageDecorationMatching: {
            url: "pageDecorationMatching.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["base", "discount", "material", "service"]
            }]
        },
        queryDecorationMatching: {
            url: "queryDecorationMatching.do",
            type: "query",
            tranargs: [{
                result: "decorationMatchings",
                args: ["base", "discount", "material", "service"]
            }]
        },
        addDecorationMatching: {
            url: "addDecorationMatching.do",
            type: "update",
            tranargs: {
                args: ["decorationMatching.base", "decorationMatching.discount", "decorationMatching.material", "decorationMatching.service"]
            }
        },
        updateDecorationMatching: {
            url: "updateDecorationMatching.do",
            type: "update",
            tranargs: {
                args: ["decorationMatching.base", "decorationMatching.discount", "decorationMatching.material", "decorationMatching.service"]
            }
        },

        queryBrandBalance: {
            url: "queryBrandBalance.do",
            type: "query",
            tranargs: [{
                result: "brandBalances",
                args: ["cvalue"]
            }]
        },
        addBrandBalance: {
            url: "addBrandBalance.do",
            type: "update",
            tranargs: {
                args: ["brandBalance.cvalue"]
            }
        },
        deleteBrandBalance: {
            url: "deleteBrandBalance.do"
        },

        queryBrandProduct: {
            url: "queryBrandProduct.do",
            type: "query",
            tranargs: [{
                result: "brandProducts",
                args: ["cvalue"]
            }]
        },
        addBrandProduct: {
            url: "addBrandProduct.do",
        },
        updateBrandProduct: {
            url: "updateBrandProduct.do"
        },
        deleteBrandProduct: {
            url: "deleteBrandProduct.do"
        },

        queryBrandDeliver: {
            url: "queryBrandDeliver.do",
            type: "query",
            tranargs: [{
                result: "brandDelivers",
                args: ["cvalue"]
            }]
        },
        addBrandDeliver: {
            url: "addBrandDeliver.do",
        },
        updateBrandDeliver: {
            url: "updateBrandDeliver.do"
        },
        deleteBrandDeliver: {
            url: "deleteBrandDeliver.do"
        },

        queryBrandInstall: {
            url: "queryBrandInstall.do",
            type: "query",
            tranargs: [{
                result: "brandInstalls",
                args: ["cvalue"]
            }]
        },
        addBrandInstall: {
            url: "addBrandInstall.do",
        },
        updateBrandInstall: {
            url: "updateBrandInstall.do"
        },
        deleteBrandInstall: {
            url: "deleteBrandInstall.do"
        },

        queryBrandServer: {
            url: "queryBrandServer.do",
            type: "query",
            tranargs: [{
                result: "brandServers",
                args: ["cvalue"]
            }]
        },
        addBrandServer: {
            url: "addBrandServer.do",
        },
        updateBrandServer: {
            url: "updateBrandServer.do"
        },
        deleteBrandServer: {
            url: "deleteBrandServer.do"
        },

        pageContract: {
            url: "pageContract.do"
        },
        queryContract: {
            url: "queryContract.do"
        },
        queryContractByCid: {
            url: "queryContractByCid.do"
        },
        addContract: {
            url: "addContract.do"
        },
        updateContract: {
            url: "updateContract.do"
        },
        updateContractForStatus: {
            url: "updateContractForStatus.do"
        },
        countContract: {
            url: "countContract.do"
        },
        querySignTemplateCreateUrl: {
            url: "querySignTemplateCreateUrl.do"
        },
        querySignTemplateEditUrl: {
            url: "querySignTemplateEditUrl.do"
        },
        enableSignTemplate: {
            url: "enableSignTemplate.do"
        },

        pageSignet: {
            url: "pageSignet.do"
        },
        querySignet: {
            url: "querySignet.do"
        },
        querySignetBySid: {
            url: "querySignetBySid.do"
        },
        addSignet: {
            url: "addSignet.do"
        },
        updateSignet: {
            url: "updateSignet.do"
        },
        registSignet: {
            url: "registSignet.do"
        },
        authSignet: {
            url: "authSignet.do"
        },
        esignAutoSignAuth: {
            url: "esignAutoSignAuth.do"
        },
        confirmSignet: {
            url: "confirmSignet.do"
        },
        signateSignet: {
            url: "signateSignet.do"
        },
        autoSignet: {
            url: "autoSignet.do"
        },
        cancelSignet: {
            url: "cancelSignet.do"
        },
        copySignet: {
            url: "copySignet.do"
        },
        selectSignet: {
            url: "selectSignet.do"
        },
        moveSignet: {
            url: "moveSignet.do"
        },

        pollingSignature: {
            url: "pollingSignature.do"
        },
        defaultSignature: {
            url: "defaultSignature.do"
        },
        addSignature: {
            url: "addSignature.do"
        },
        deleteSignature: {
            url: "deleteSignature.do"
        },

        pageTalking: {
            url: "pageTalking.do"
        },
        queryTalking: {
            url: "queryTalking.do"
        },
        addTalking: {
            url: "addTalking.do"
        },
        updateTalking: {
            url: "updateTalking.do"
        },
        updateTalkingForStatus: {
            url: "updateTalkingForStatus.do"
        },
        deleteTalking: {
            url: "deleteTalking.do"
        },

        pageNormadd: {
            url: "pageNormadd.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["price"]
            }]
        },
        queryNormadd: {
            url: "queryNormadd.do",
            type: "query",
            tranargs: [{
                result: "normadds",
                args: ["price"]
            }]
        },
        addNormadd: {
            url: "addNormadd.do",
            type: "update",
            tranargs: {
                args: ["normadd.price"]
            }
        },
        updateNormaddForStatus: {
            url: "updateNormaddForStatus.do"
        },
        updateNormadd: {
            url: "updateNormadd.do",
            type: "update",
            tranargs: {
                args: ["normadd.price"]
            }
        },
        deleteNormadd: {
            url: "deleteNormadd.do"
        },

        pageQuotationNamingRule: {
            url: "pageQuotationNamingRule.do"
        },
        queryQuotationNamingRule: {
            url: "queryQuotationNamingRule.do",
            type: "query"
        },
        addQuotationNamingRule: {
            url: "addQuotationNamingRule.do"
        },
        updateQuotationNamingRule: {
            url: "updateQuotationNamingRule.do"
        },
        updateQuotationNamingRuleForStatus: {
            url: "updateQuotationNamingRuleForStatus.do"
        },
        deleteQuotationNamingRule: {
            url: "deleteQuotationNamingRule.do"
        },
        queryQuotationNamingRuleByPinyin: {
            url: "queryQuotationNamingRuleByPinyin.do",
            type: "query"
        },

        pageNormpack: {
            url: "pageNormpack.do"
        },
        queryNormpack: {
            url: "queryNormpack.do"
        },
        addNormpack: {
            url: "addNormpack.do",
            tranargs: {
                args: ["normpack.trannum"]
            }
        },
        updateNormpackForStatus: {
            url: "updateNormpackForStatus.do"
        },
        deleteNormpack: {
            url: "deleteNormpack.do"
        },

        queryNormpackItem: {
            url: "queryNormpackItem.do",
            type: "query",
            tranargs: [{
                result: "normpackItems",
                args: ["normnum", "storenum", "price"]
            }]
        },
        addNormpackItem: {
            url: "addNormpackItem.do",
            type: "update",
            tranargs: {
                args: ["normpackItem.normnum", "normpackItem.storenum", "normpackItem.price"]
            }
        },
        deleteNormpackItem: {
            url: "deleteNormpackItem.do"
        },

        pageReceiptType: {
            url: "pageReceiptType.do"
        },
        queryReceiptType: {
            url: "queryReceiptType.do",
            demo: true
        },
        queryReceiptTypeByType: {
            url: "queryReceiptTypeByType.do"
        },
        queryReceiptTypeByNo: {
            url: "queryReceiptTypeByNo.do"
        },
        addReceiptType: {
            url: "addReceiptType.do"
        },
        updateReceiptType: {
            url: "updateReceiptType.do"
        },
        updateReceiptTypeForStatus: {
            url: "updateReceiptTypeForStatus.do"
        },

        queryReceiptTypeItem: {
            url: "queryReceiptTypeItem.do"
        },
        addReceiptTypeItem: {
            url: "addReceiptTypeItem.do"
        },
        deleteReceiptTypeItem: {
            url: "deleteReceiptTypeItem.do"
        },

        pagePaymentType: {
            url: "pagePaymentType.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["taxrate"]
            }]
        },
        queryPaymentType: {
            url: "queryPaymentType.do",
            type: "query",
            tranargs: [{
                result: "paymentType",
                args: ["taxrate"]
            }]
        },
        queryPaymentTypeByPtid: {
            url: "queryPaymentTypeByPtid.do",
            type: "query",
            tranargs: [{
                result: "paymentType",
                args: ["taxrate"]
            }]
        },
        queryPaymentTypeByName: {
            url: "queryPaymentTypeByName.do",
            type: "query",
            tranargs: [{
                result: "paymentType",
                args: ["taxrate"]
            }]
        },
        addPaymentType: {
            url: "addPaymentType.do",
            type: "update",
            tranargs: {
                args: ["paymentType.taxrate"]
            }
        },
        updatePaymentType: {
            url: "updatePaymentType.do",
            type: "update",
            tranargs: {
                args: ["paymentType.taxrate"]
            }
        },
        updatePaymentTypeForStatus: {
            url: "updatePaymentTypeForStatus.do"
        },

        pageCustype: {
            url: "pageCustype.do"
        },
        queryCustype: {
            url: "queryCustype.do",
            server: "communion"
        },
        addCustype: {
            url: "addCustype.do",
            server: "communion"
        },
        updateCustype: {
            url: "updateCustype.do"
        },
        pageFlowpath: {
            url: "pageFlowpath.do"
        },
        queryFlowpath: {
            url: "queryFlowpath.do"
        },
        addFlowpath: {
            url: "addFlowpath.do"
        },
        updateFlowpath: {
            url: "updateFlowpath.do"
        },
        deleteFlowpath: {
            url: "deleteFlowpath.do"
        },

        queryFlowitem: {
            url: "queryFlowitem.do",
            type: "query",
            tranargs: [{
                result: "flowitems",
                args: ["x", "y"]
            }]
        },
        addFlowitem: {
            url: "addFlowitem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["flowitems.x", "flowitems.y"],
                query: [{
                    result: "flowitems",
                    args: ["x", "y"]
                }]
            }
        },
        deleteFlowItem: {
            intercept: true,
            url: "deleteFlowItem.do"

        },
        pageAssistance: {
            url: "pageAssistance.do"
        },
        queryAssistance: {
            url: "queryAssistance.do"
        },
        queryAssistanceByAid: {
            url: "queryAssistanceByAid.do"
        },
        queryAssistanceByKeyword: {
            url: "queryAssistanceByKeyword.do"
        },
        addAssistance: {
            url: "addAssistance.do"
        },
        updateAssistance: {
            url: "updateAssistance.do"
        },
        updateAssistanceForStatus: {
            url: "updateAssistanceForStatus.do"
        },
        queryAssistanceItem: {
            url: "queryAssistanceItem.do"
        },
        addAssistanceItem: {
            url: "addAssistanceItem.do"
        },
        updateAssistanceItem: {
            url: "updateAssistanceItem.do"
        },
        pageConstant: {
            url: "pageConstant.do"
        },
        queryConstant: {
            url: "queryConstant.do"
        },
        queryConstantVersion: {
            url: "queryConstantVersion.do"
        },
        addConstant: {
            url: "addConstant.do",
            server: "communion"
        },
        updateConstant: {
            url: "updateConstant.do",
            server: "communion"
        },
        updateConstantForStatus: {
            url: "updateConstantForStatus.do",
            server: "communion"
        },
        deleteConstant: {
            url: "deleteConstant.do",
            server: "communion"
        },
        queryDecorationMeasureRule: {
            url: "queryDecorationMeasureRule.do"
        },
        pageDecorationMeasureRule: {
            url: "pageDecorationMeasureRule.do"
        },
        addDecorationMeasureRule: {
            url: "addDecorationMeasureRule.do"
        },
        updateDecorationMeasureRule: {
            url: "updateDecorationMeasureRule.do"
        },
        updateDecorationMeasureRuleForStatus: {
            url: "updateDecorationMeasureRuleForStatus.do"
        },
        deleteDecorationMeasureRule: {
            url: "deleteDecorationMeasureRule.do"
        },
        queryDecorationMeasureRuleItem: {
            url: "queryDecorationMeasureRuleItem.do"
        },
        addDecorationMeasureRuleItem: {
            url: "addDecorationMeasureRuleItem.do"
        },
        deleteDecorationMeasureRuleItem: {
            url: "deleteDecorationMeasureRuleItem.do"
        },

        pageBankAccount: {
            url: "pageBankAccount.do"
        },
        queryBankAccount: {
            url: "queryBankAccount.do"
        },
        addBankAccount: {
            url: "addBankAccount.do"
        },
        updateBankAccount: {
            url: "updateBankAccount.do"
        },
        updateBankAccountForStatus: {
            url: "updateBankAccountForStatus.do"
        },

        pageGoodsKind: {
            url: "pageGoodsKind.do"
        },
        queryGoodsKind: {
            url: "queryGoodsKind.do"
        },
        queryGoodsKindByFgkid: {
            url: "queryGoodsKindByFgkid.do"
        },
        queryGoodsKindByGkid: {
            url: "queryGoodsKindByGkid.do"
        },
        addGoodsKind: {
            url: "addGoodsKind.do"
        },
        updateGoodsKind: {
            url: "updateGoodsKind.do"
        },
        updateGoodsKindForStatus: {
            url: "updateGoodsKindForStatus.do"
        },

        pageInspect: {
            url: "pageInspect.do"
        },
        queryInspect: {
            url: "queryInspect.do"
        },
        addInspect: {
            url: "addInspect.do"
        },
        updateInspect: {
            url: "updateInspect.do"
        },
        updateInspectForStatus: {
            url: "updateInspectForStatus.do"
        },

        queryInspectItem: {
            url: "queryInspectItem.do"
        },
        addInspectItem: {
            url: "addInspectItem.do"
        },
        updateInspectItem: {
            url: "updateInspectItem.do"
        },
        deleteInspectItem: {
            url: "deleteInspectItem.do"
        },
        pageSupplierSignet: {
            url: "pageSupplierSignet.do"
        },
        querySupplierSignet: {
            url: "querySupplierSignet.do"
        },
        querySupplierSignetBySid: {
            url: "querySupplierSignetBySid.do"
        },
        addSupplierSignet: {
            url: "addSupplierSignet.do"
        },
        updateSupplierSignet: {
            url: "updateSupplierSignet.do"
        },
        registSupplierSignet: {
            url: "registSupplierSignet.do"
        },
        authSupplierSignet: {
            url: "authSupplierSignet.do"
        },
        confirmSupplierSignet: {
            url: "confirmSupplierSignet.do"
        },
        signateSupplierSignet: {
            url: "signateSupplierSignet.do"
        },
        autoSupplierSignet: {
            url: "autoSupplierSignet.do"
        },
        cancelSupplierSignet: {
            url: "cancelSupplierSignet.do"
        },
        copySupplierSignet: {
            url: "copySupplierSignet.do"
        },
        selectSupplierSignet: {
            url: "selectSupplierSignet.do"
        },
        moveSupplierSignet: {
            url: "moveSupplierSignet.do"
        },
        pageHoliday: {
            url: "pageHoliday.do"
        },
        queryHoliday: {
            url: "queryHoliday.do"
        },
        addHoliday: {
            url: "addHoliday.do"
        },
        updateHoliday: {
            url: "updateHoliday.do"
        },
        deleteHoliday: {
            url: "deleteHoliday.do"
        }
    }
});

$.extend(tools, {
    village: {
        info: function(content, vid) {

            com.post(api.data.queryVillageByVid, {
                "village.no": vid
            }, function(res) {

                var village = res.village;

                com.showTip(content, "城市:" + village.cityProper.city.name + "<br\>城区:" + village.cityProper.name + "<br\>楼盘:" + village.name, "bottom");
            });

        }
    },
    house: {
        info: function(content, hid) {

            com.post(api.data.queryHouseByHid, {
                "house.hid": hid
            }, function(res) {

                var house = res.house;

                com.showTip(content, "楼号:" + house.houseNumber + "<br\>户型:" + house.houseType + "<br\>面积:" + house.buildArea, "bottom");
            });
        }
    },
    brand: {
        info: function(content, bid) {

            com.post(api.data.queryBrandByBid, {
                "brand.bid": bid
            }, function(res) {

                var brand = res.brand;

                com.showTip(content, "品类:" + brand.categoryName + "<br\>厂商:" + brand.supplier.currentName, "bottom");
            });
        }
    }
});
;

/* ===== js/api/decoration.js ===== */
$.extend(api.index, {

    decorationIndex: {
        url: "/views/decoration/decoration.html"
    },
    decorationDetailIndex: {
        url: "/views/decoration/decoration4detail.html"
    },
    decoration4userIndex: {
        url: "/views/decoration/decoration4user.html"
    },

    decorationActivityItemIndex: {
        url: "/views/decoration/decoration4activity.html"
    },

    decorationSignPrepareIndex: {
        url: "/views/decoration/decoration4sign.html"
    },

    decorationBelongIndex: {
        url: "/views/decoration/decoration4belong.html"
    },
    decorationBelongDetailIndex: {
        url: "/views/decoration/decorationBelong.html"
    },
    decorationBelongInfoIndex: {
        url: "/views/decoration/decorationBelong4info.html"
    },

    decorationAccountIndex: {
        url: "/views/decoration/decorationAccount.html"
    },
    decorationAccountOutputIndex: {
        url: "/views/decoration/decorationAccountOutput.html"
    },
    decorationBalanceIndex: {
        url: "/views/decoration/decorationBalance.html"
    },

    decorationTimelineIndex: {
        url: "/views/decoration/decoration4timeline.html"
    },
    decorationBackVisitIndex: {
        url: "/views/decoration/decorationBackVisit.html"
    },
    createOrderIndex: {
        url: "/views/decoration/decoration2create.html"
    },

    decorationAuditIndex: {
        url: "/views/decoration/decoration4audit.html"
    },
    decorationAuditRecordIndex: {
        url: "/views/decoration/decorationAuditRecord.html"
    },

    decorationServiceIndex: {
        url: "/views/decoration/decoration4service.html"
    },

    decorationReferIndex: {
        url: "/views/decoration/decoration4refer.html"
    },

    decorationFinalSettlementIndex: {
        url: "/views/decoration/decoration4account.html"
    },

    decorationContractIndex: {
        url: "/views/decoration/decorationContract.html"
    },

    decorationPictureIndex: {
        url: "/views/decoration/decorationPicture.html"
    },

    decorationSales2print: {
        url: "/views/decoration/decorationSales2print.html"
    },
});

$.extend(api, {
    decoration: {
        pageDecorationBackVisitByOrderId: {
            url: "pageDecorationBackVisitByOrderId.do"
        },
        queryDecorationBackVisitByOrderId: {
            url: "queryDecorationBackVisitByOrderId.do",
            demo: true
        },
        addDecorationBackVisit: {
            url: "addDecorationBackVisit.do"
        },

        queryDecorationActivityByOrderId: {
            url: "queryDecorationActivityByOrderId.do",
            demo: true,
            validate: {
                "decorationActivity.orderId": {
                    required: true,
                    pattern: /^\d{1,15}$/
                }
            }
        },
        amountDecorationActivity: {
            url: "amountDecorationActivity.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "decorationActivity",
                args: ["amount"]
            }]
        },
        queryDecorationActivityItem: {
            url: "queryDecorationActivityItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "decorationActivityItems",
                args: ["num", "money"]
            }]
        },
        addDecorationActivityRecord: {
            url: "addDecorationActivityRecord.do"
        },
        queryDecorationActivityItemForScale: {
            url: "queryDecorationActivityItemForScale.do",
            type: "query",
            tranargs: [{
                result: "decorationActivityItems",
                args: ["money"]
            }]
        },
        addDecorationActivity: {
            url: "addDecorationActivity.do"
        },
        deleteDecorationActivity: {
            url: "deleteDecorationActivity.do"
        },
        lockDecorationActivity: {
            url: "lockDecorationActivity.do"
        },
        unlockDecorationActivity: {
            url: "unlockDecorationActivity.do"
        },
        addDecorationActivityItem: {
            url: "addDecorationActivityItem.do",
            type: "update",
            tranargs: {
                args: ["decorationActivityItem.num", "decorationActivityItem.money"]
            }
        },
        addDecorationActivityItemForLottery: {
            url: "addDecorationActivityItemForLottery.do"
        },
        receiveDecorationActivityItem: {
            url: "receiveDecorationActivityItem.do"
        },
        abateDecorationActivityItem: {
            url: "abateDecorationActivityItem.do"
        },
        deliveDecorationActivityItem: {
            url: "deliveDecorationActivityItem.do"
        },
        unrefundDecorationActivityItem: {
            url: "unrefundDecorationActivityItem.do"
        },
        refundDecorationActivityItem: {
            url: "refundDecorationActivityItem.do"
        },
        expendDecorationActivityItem: {
            url: "expendDecorationActivityItem.do"
        },
        discountDecorationActivityItem: {
            url: "discountDecorationActivityItem.do"
        },
        consumeDecorationActivityItem: {
            url: "consumeDecorationActivityItem.do"
        },
        amountDecorationActivityItem: {
            url: "amountDecorationActivityItem.do",
            type: "query",
            tranargs: [{
                result: "decorationActivity",
                args: ["amount"]
            }]
        },
        sendDecorationActivityItem: {
            url: "sendDecorationActivityItem.do"
        },
        affirmDecorationActivityItem: {
            url: "affirmDecorationActivityItem.do"
        },
        pointDecorationActivityItem: {
            url: "pointDecorationActivityItem.do"
        },

        queryDecorationActivityRecord: {
            url: "queryDecorationActivityRecord.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "decorationActivityRecords-decorationActivityItem",
                args: ["num", "money"]
            }]
        },
        addDecorationActivityRecord: {
            url: "addDecorationActivityRecord.do"
        },

        queryDecorationContractByOrderId: {
            url: "queryDecorationContractByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "decorationContract-payments",
                args: ["referMoney"]
            }]
        },
        queryDecorationContractDetailByDcid: {
            url: "queryDecorationContractDetailByDcid.do"
        },
        queryElecsignAuthByCid: {
            url: "queryElecsignAuthByCid.do",
            type: "query"
        },
        queryDecorationContract: {
            url: "queryDecorationContract.do"
        },
        noticeDecorationContract: {
            url: "noticeDecorationContract.do"
        },
        sendDecorationContractForAuth: {
            url: "sendDecorationContractForAuth.do"
        },

        queryDecorationMeasure: {
            url: "queryDecorationMeasure.do"
        },
        sendDecorationContract: {
            url: "sendDecorationContract.do"
        },
        redirectDecorationContract: {
            url: "redirectDecorationContract.do"
        },
        viewDecorationContract: {
            url: "viewDecorationContract.do"
        },
        signDecorationContractForCompany: {
            url: "signDecorationContractForCompany.do"
        },
        signDecorationContractForCustomer: {
            url: "signDecorationContractForCustomer.do"
        },
        addDecorationContract: {
            url: "addDecorationContract.do"
        },
        makeDecorationContract: {
            url: "makeDecorationContract.do"
        },
        affixDecorationContract: {
            url: "affixDecorationContract.do"
        },
        expireDecorationContract: {
            url: "expireDecorationContract.do"
        },
        filingDecorationContract: {
            url: "filingDecorationContract.do"
        },
        showDecorationContract: {
            url: "showDecorationContract.do"
        },
        queryDecorationContractRecord: {
            url: "queryDecorationContractRecord.do",
            demo: true
        },
        updateDecorationContract: {
            url: "updateDecorationContract.do"
        },

        failureDecorationMeasure: {
            url: "failureDecorationMeasure.do"
        },
        applayDecorationMeasure: {
            url: "applayDecorationMeasure.do"
        },
        presignDecorationContract: {
            url: "presignDecorationContract.do",
            type: "update",
            tranargs: {
                args: ["decoration.precontractPrice"]
            }
        },
        signDecorationContract: {
            url: "signDecorationContract.do"
        },
        resignDecorationContract: {
            url: "resignDecorationContract.do"
        },
        saveDecorationContract: {
            url: "saveDecorationContract.do"
        },

        queryDecorationMidpack: {
            url: "queryDecorationMidpack.do",
            type: "query",
            tranargs: [{
                result: "decorationMidpack",
                args: ["materialPrice", "materialPaidup", "servicePrice", "servicePaidup"]
            }]
        },
        makeDecorationMidpack: {
            url: "makeDecorationMidpack.do",
            type: "update",
            tranargs: {
                args: ["decorationMidpack.materialRate", "decorationMidpack.materialOrigin", "decorationMidpack.materialPrice", "decorationMidpack.serviceRate", "decorationMidpack.servicePrice"]
            }
        },
        updateDecorationMidpack: {
            url: "updateDecorationMidpack.do",
            type: "update",
            tranargs: {
                args: ["decorationMidpack.materialPrice"]
            }
        },
        updateDecorationMeasure: {
            url: "updateDecorationMeasure.do"
        },

        pageDecoration: {
            url: "pageDecoration.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationMeasure: {
            url: "pageDecorationMeasure.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationMeasureForApplay: {
            url: "pageDecorationMeasureForApplay.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForGeneral: {
            url: "pageDecorationForGeneral.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForCommon: {
            url: "pageDecorationForCommon.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForCompany: {
            url: "pageDecorationForCompany.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForGrade: {
            url: "pageDecorationForGrade.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForCustomer: {
            url: "pageDecorationForCustomer.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForDesigner: {
            url: "pageDecorationForDesigner.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForDesignerDept: {
            url: "pageDecorationForDesignerDept.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForDesignerManager: {
            url: "pageDecorationForDesignerManager.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForSalesman: {
            url: "pageDecorationForSalesman.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForSalesmanDept: {
            url: "pageDecorationForSalesmanDept.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForSalesmanManager: {
            url: "pageDecorationForSalesmanManager.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForQuoter: {
            url: "pageDecorationForQuoter.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForEscorter: {
            url: "pageDecorationForEscorter.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForMaterialer: {
            url: "pageDecorationForMaterialer.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        pageDecorationForBelong: {
            url: "pageDecorationForBelong.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        queryDecorationByCustomerId: {
            url: "queryDecorationByCustomerId.do",
            type: "query",
            tranargs: [{
                result: "decorations",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }]
        },
        queryDecorationForReferByOrderId: {
            url: "queryDecorationForReferByOrderId.do",
            type: "query",
            tranargs: [{
                result: "decorations",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }]
        },
        queryDecorationByOrderId: {
            url: "queryDecorationByOrderId.do",
            demo: true,
            type: "query",
            validate: {
                "decorationOrderId": { required: true, pattern: /^\d{1,15}$/ }
            },
            tranargs: [{
                result: "decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryDecorationByDoid: {
            url: "queryDecorationByDoid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryDecorationForCommonByOrderId: {
            url: "queryDecorationForCommonByOrderId.do",
            demo: true,
            type: "query",
            validate: {
                "decoration.orderId": { required: true, pattern: /^\d{1,15}$/ }
            },
            tranargs: [{
                result: "decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        checkDecoration: {
            url: "checkDecoration.do",
            intercept: true
        },
        createDecoration: {
            url: "createDecoration.do",
            type: "update",
            tranargs: {
                args: ["decoration.notSalesmanRate"]
            }
        },
        createDecorationForAdvance: {
            url: "createDecorationForAdvance.do",
            type: "update",
            tranargs: {
                args: ["decoration.notSalesmanRate"]
            }
        },
        changeDecorationForAdvance: {
            url: "changeDecorationForAdvance.do",
            type: "update",
            tranargs: {
                args: ["decoration.house.buildArea", "decoration.house.innerArea"]
            }
        },
        changeDecorationForCustomer: {
            url: "changeDecorationForCustomer.do"
        },
        changeDecorationForHouse: {
            url: "changeDecorationForHouse.do"
        },
        changeDecorationForOrderId: {
            url: "changeDecorationForOrderId.do"
        },
        changeDecorationForTime: {
            url: "changeDecorationForTime.do"
        },
        changeDecorationForVersionId: {
            url: "changeDecorationForVersionId.do"
        },
        changeDecorationForPayScale: {
            url: "changeDecorationForPayScale.do"
        },
        changeDecorationForStatus: {
            url: "changeDecorationForStatus.do"
        },
        changeDecorationForRepairStatus: {
            url: "changeDecorationForRepairStatus.do"
        },
        obsoleteDecoration: {
            url: "obsoleteDecoration.do"
        },
        hiddenDecoration: {
            url: "hiddenDecoration.do"
        },
        terminalDecoration: {
            url: "terminalDecoration.do",
            type: "update",
            tranargs: {
                args: ["decorationPayments.referMoney"]
            }
        },
        subDecorationForQuotationTime: {
            url: "subDecorationForQuotationTime.do"
        },
        updateDecorationForAdvance: {
            url: "updateDecorationForAdvance.do",
            type: "update",
            tranargs: {
                args: ["decoration.notSalesmanRate"]
            }
        },
        updateDecorationForGrade: {
            url: "updateDecorationForGrade.do",
            type: "update"
        },
        updateDecorationForPayScale: {
            url: "updateDecorationForPayScale.do"
        },
        updateDecorationForSaleScale: {
            url: "updateDecorationForSaleScale.do"
        },
        resetDecorationFordesignStatus: {
            url: "resetDecorationFordesignStatus.do"
        },

        queryDecorationInfoByOrderId: {
            url: "queryDecorationInfoByOrderId.do"
        },
        queryDecorationInfoForCustomer: {
            url: "queryDecorationInfoForCustomer.do"
        },
        sendDecorationInfoForConfirm: {
            url: "sendDecorationInfoForConfirm.do"
        },
        confirmDecorationInfo: {
            url: "confirmDecorationInfo.do"
        },
        referDecorationInfo: {
            url: "referDecorationInfo.do"
        },
        deleteReferDecorationInfo: {
            url: "deleteReferDecorationInfo.do"
        },

        exportDecorationByContractTime: {
            url: "exportDecorationByContractTime.do"
        },

        queryDecorationBelong: {
            url: "queryDecorationBelong.do",
            type: "query",
            tranargs: [{
                result: "decorationBelongs",
                args: ["rate"]
            }]
        },
        tranDecorationBelong: {
            url: "tranDecorationBelong.do",
            type: "update",
            tranargs: {
                args: ["decorationBelongs.rate"]
            }
        },

        pageDecorationPictureByOrderId: {
            url: "pageDecorationPictureByOrderId.do"
        },
        queryDecorationPictureByOrderId: {
            url: "queryDecorationPictureByOrderId.do",
            demo: true
        },
        downloadDecorationPicture: {
            url: "downloadDecorationPicture.do"
        },
        addDecorationPicture: {
            url: "addDecorationPicture.do",
            intercept: true
        },
        deleteDecorationPicture: {
            url: "deleteDecorationPicture.do"
        },
        batchDecorationPicture: {
            url: "batchDecorationPicture.do",
            intercept: true
        },

        pageDecorationHolonomy: {
            url: "pageDecorationHolonomy.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["maching", "discount", "discountBase", "projectBase", "projectPrice", "managePrice", "manageRate", "materialPrice", "servicePrice", "serviceRate", "materialPaidup", "servicePaidup"]
            }]
        },
        queryDecorationHolonomy: {
            url: "queryDecorationHolonomy.do",
            type: "query",
            tranargs: [{
                result: "decorationHolonomy",
                args: ["maching", "discount", "discountBase", "projectBase", "projectPrice", "managePrice", "manageRate", "materialPrice", "servicePrice", "serviceRate", "materialPaidup", "servicePaidup"]
            }]
        },
        makeDecorationHolonomy: {
            url: "makeDecorationHolonomy.do",
            type: "update",
            tranargs: {
                args: ["decorationHolonomy.maching", "decorationHolonomy.discount", "decorationHolonomy.manageRate", "decorationHolonomy.serviceRate", "decorationHolonomy.discountBase", "decorationHolonomy.trafficRate", "decorationHolonomy.taxRate"],
                query: [{
                    result: "decorationHolonomy",
                    args: ["projectPrice", "managePrice", "materialPrice", "servicePrice", "projectBase", "materialPaidup"]
                }]
            }
        },
        updateDecorationHolonomy: {
            url: "updateDecorationHolonomy.do",
            type: "update",
            tranargs: {
                args: ["decorationHolonomy.materialPrice"]
            }
        },

        pageDecorationInclusive: {
            url: "pageDecorationInclusive.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["contractPrice", "projectPrice", "cdiff", "mdiff", "managePrice", "manageRate", "materialPaidup"]
            }]
        },
        queryDecorationInclusive: {
            url: "queryDecorationInclusive.do",
            type: "query",
            tranargs: [{
                result: "decorationInclusive",
                args: ["contractPrice", "projectPrice", "cdiff", "mdiff", "managePrice", "manageRate", "materialPaidup"]
            }]
        },
        makeDecorationInclusive: {
            url: "makeDecorationInclusive.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "decorationInclusive",
                    args: ["contractPrice", "projectPrice", "cdiff", "mdiff", "managePrice", "materialPaidup"]
                }]
            }
        },

        pageDecorationAudit: {
            url: "pageDecorationAudit.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["unitprice", "num", "discount"]
            }]
        },
        applyDecorationAudit: {
            url: "applyDecorationAudit.do"
        },
        queryDecorationAuditRecordByOrderId: {
            url: "queryDecorationAuditRecordByOrderId.do",
            type: "query",
            tranargs: [{
                result: "auditRecords",
                args: ["unitprice", "num", "discount"]
            }]
        },
        addDecorationAuditRecord: {
            url: "addDecorationAuditRecord.do",
            type: "update",
            tranargs: {
                args: ["auditRecord.unitprice", "auditRecord.num", "auditRecord.discount"]
            }
        },
        updateDecorationAuditRecord: {
            url: "updateDecorationAuditRecord.do",
            type: "update",
            tranargs: {
                args: ["auditRecord.unitprice", "auditRecord.num", "auditRecord.discount"]
            }
        },
        queryDecorationAuditScaleByArid: {
            url: "queryDecorationAuditScaleByArid.do",
            type: "query",
            tranargs: [{
                result: "auditScales",
                args: ["money"]
            }]
        },
        makeDecorationAuditScale: {
            url: "makeDecorationAuditScale.do",
            type: "update",
            tranargs: {
                args: ["auditScales.money"]
            }
        },
        addDecorationAuditScale: {
            url: "addDecorationAuditScale.do",
            type: "update",
            tranargs: {
                args: ["auditScale.money"]
            }
        },
        updateDecorationAuditScaleForStatus: {
            url: "updateDecorationAuditScaleForStatus.do"
        },
        deleteDecorationAuditScale: {
            url: "deleteDecorationAuditScale.do"
        },

        pageDecorationAccount: {
            url: "pageDecorationAccount.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["matching", "discount", "discountBase", "serviceRate", "materialPrice", "servicePrice", "projectPrice", "projectBase", "difference", "coupon", "internal", "fulldel", "cashback", "paidupMatching"]
            }, {
                result: "paging-data-accountStatus",
                args: ["decorationPaymentScale", "decorationPaymentTarget", "salesPaymentScale", "salesPaymentTarget", "constructionCnid", "salesUnfinish", "selectionUnfinish"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        queryDecorationAccount: {
            url: "queryDecorationAccount.do",
            type: "query",
            tranargs: [{
                result: "decorationAccount",
                args: ["matching", "discount", "discountBase", "serviceRate", "materialPrice", "servicePrice", "projectPrice", "projectBase", "difference", "coupon", "internal", "fulldel", "cashback"]
            }]
        },
        updateDecorationAccount: {
            url: "updateDecorationAccount.do",
            type: "update",
            tranargs: {
                args: ["decorationAccount.matching", "decorationAccount.discount", "decorationAccount.discountBase", "decorationAccount.serviceRate", "decorationAccount.materialPrice", "decorationAccount.servicePrice", "decorationAccount.projectPrice", "decorationAccount.projectBase", "decorationAccount.difference", "decorationAccount.coupon", "decorationAccount.internal", "decorationAccount.fulldel", "decorationAccount.cashback", "decorationAccount.paidupMatching"]
            }
        },
        makeDecorationAccount: {
            url: "makeDecorationAccount.do"
        },
        sendDecorationAccount: {
            url: "sendDecorationAccount.do"
        },
        affirmDecorationAccount: {
            url: "affirmDecorationAccount.do"
        },
        queryDecorationAccountItem: {
            url: "queryDecorationAccountItem.do",
            type: "query",
            tranargs: [{
                result: "decorationAccountItems",
                args: ["money", "rate"]
            }]
        },
        updateDecorationAccountItem: {
            url: "updateDecorationAccountItem.do",
            type: "update",
            tranargs: {
                args: ["decorationAccountItems.money", "decorationAccountItems.rate"]
            }
        },

        pageDecorationService: {
            url: "pageDecorationService.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data--house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea", "quoteArea"]
            }]
        },
        queryDecorationServiceByOrderId: {
            url: "queryDecorationServiceByOrderId.do"
        },
        addDecorationService: {
            url: "addDecorationService.do"
        },
        completeDecorationService: {
            url: "completeDecorationService.do"
        },

        queryDecorationAdditionByOrderId: {
            url: "queryDecorationAdditionByOrderId.do"
        },
        queryDecorationConfig: {
            url: "queryDecorationConfig.do"
        },
        queryDecorationSchedule: {
            url: "queryDecorationSchedule.do"
        },

        pageDecorationActivityItem: {
            url: "pageDecorationActivityItem.do",
            demo: true,
            type: "query"
        },
        pageDecorationForUser: {
            url: "pageDecorationForUser.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryDecorationUser: {
            url: "queryDecorationUser.do"
        },
        addDecorationUser: {
            url: "addDecorationUser.do"
        },
        updateDecorationUser: {
            url: "updateDecorationUser.do"
        },
        deleteDecorationUser: {
            url: "deleteDecorationUser.do"
        },

        pageDecorationForBalance: {
            url: "pageDecorationForBalance.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryDecorationBalance: {
            url: "queryDecorationBalance.do",
            type: "query",
            tranargs: [{
                result: "decorationBalance",
                args: ["balance"]
            }]
        },
        makeDecorationBalance: {
            url: "makeDecorationBalance.do",
            type: "update",
            tranargs: {
                args: ["decorationBalance.balance"]
            }
        },

        queryDecorationFunction: {
            url: "queryDecorationFunction.do"
        },
        queryDecorationFunctionByName: {
            url: "queryDecorationFunctionByName.do"
        },
        pageDecorationFunction: {
            url: "pageDecorationFunction.do"
        },
        addDecorationFunction: {
            url: "addDecorationFunction.do"
        },
        updateDecorationFunction: {
            url: "updateDecorationFunction.do"
        },
        deleteDecorationFunction: {
            url: "deleteDecorationFunction.do"
        },
        queryDecorationAtttypeByType: {
            url: "queryDecorationAtttypeByType.do"
        },
        decorationatttype: {
            queryDecorationAtttypeByType: {
                url: "queryDecorationAtttypeByType.do"
            }
        }

    }
});

$.extend(tools, {
    decoration: {
        info: function(content, orderId) {

            com.post(api.decoration.queryDecorationForCommonByOrderId, {
                "decoration.orderId": orderId
            }, function(res) {

                var decoration = res.decoration;
                var typeness = constant.decoration().decoration.typeness.keys[decoration.typeness];

                com.showTip(content, "装修单号:" + decoration.orderId + "<br\>楼盘:" + decoration.house.village.name + "<br\>楼号:" + decoration.house.houseNumber + "<br\>类型:" + typeness + "<br\>等级:" + decoration.grade, "bottom");
            });
        },
        belong: function(content, orderId) {

            com.post(api.decoration.queryDecorationInfoByOrderId, {
                "orderId": orderId
            }, function(res) {

                var decorationInfo = res.decorationInfo;

                com.showTip(content, "非业务员名:" + decorationInfo.notSalesmanName + "<br\>非业务员电话:" + decorationInfo.notSalesmanPhone + "<br\>非业务员备注:" + decorationInfo.notSalesmanContent + "<br\>来源方:" + (decorationInfo.source == null ? "" : decorationInfo.source) + "<br\>对接人:" + (decorationInfo.contact == null ? "" : decorationInfo.contact) + "<br\>返单人员名:" + decorationInfo.backOrderName + "<br\>返单人员电话:" + decorationInfo.backOrderPhone + "<br\>返单人员备注:" + decorationInfo.backOrderContent, "bottom");
            });
        },

    }
});
;

/* ===== js/api/dingding.js ===== */

$.extend(api.index, {
    
});

$.extend(api.ds, {
    
});

$.extend(api, {dd: {
    
    queryDingTalkUserInfo: {url: "queryDingTalkUserInfo.do", demo: true, server: "communion"},
	queryDingTalkUser: {url: "queryDingTalkUser.do", demo: true, server: "communion"},
	queryDingTalkDepartment: {url: "queryDingTalkDepartment.do", demo: true, server: "communion"},
	addDingTalkUser:{url:"addDingTalkUser.do",demo:true, server: "communion"},
	updateDingTalkUser:{url:"updateDingTalkUser.do",demo:true, server: "communion"},
	deleteDingTalkUser:{url:"deleteDingTalkUser.do",demo:true, server: "communion"},
	
}});
;

/* ===== js/api/information.js ===== */
$.extend(api.index, {
    messageIndex: {
        url: "/views/information/message.html"
    },
    moreNoticesIndex: {
        url: "/views/information/notice4more.html"
    },
    noticeIndex: {
        url: "/views/information/noticeMng.html"
    },
    activityIndex: {
        url: "/views/information/activity.html"
    },
    activityItemIndex: {
        url: "/views/information/activityItem.html"
    },
    phoneCallIndex: {
        url: "/views/information/phoneCall.html"
    },
    vpaymentReceiptIndex: {
        url: "/views/information/vpaymentReceipt.html"
    },
    activityItem: {
        url: "/views/information/activityItem.html"
    },
    activityRule: {
        url: "/views/information/activityRule.html"
    },
    stockRecord: {
        url: "/views/information/stockRecord.html"
    },
    vaward: {
        url: "/views/information/vaward.html"
    },
    vaward2print: {
        url: "/views/information/vaward2print.html"
    },
    plan2create: {
        url: "/views/information/plan2create.html"
    },

});

$.extend(api, {
    information: {
        pageMessage: {
            url: "pageMessage.do",
            demo: true
        },
        queryMessageForUnRead: {
            url: "queryMessageForUnRead.do"
        },
        countMessage: {
            url: "countMessage.do",
            demo: true
        },
        queryMessageByMid: {
            url: "queryMessageByMid.do",
            demo: true
        },
        sendMessage: {
            url: "sendMessage.do"
        },
        updateMessageForRead: {
            url: "updateMessageForRead.do"
        },
        deleteMessageById: {
            url: "deleteMessageById.do"
        },
        deleteMessageByIds: {
            url: "deleteMessageByIds.do"
        },

        pageNotice: {
            url: "pageNotice.do",
            demo: true
        },
        pageNoticeForSeenByType: {
            url: "pageNoticeForSeenByType.do",
            demo: true
        },
        queryNoticeByNid: {
            url: "queryNoticeByNid.do"
        },
        addNotice: {
            url: "addNotice.do"
        },
        updateNotice: {
            url: "updateNotice.do"
        },
        deleteNotice: {
            url: "deleteNotice.do"
        },
        updateNoticeDepartments: {
            url: "updateNoticeDepartments.do"
        },
        queryNoticeDepartment: {
            url: "queryNoticeDepartment.do"
        },
        updateNoticeDepartment: {
            url: "updateNoticeDepartment.do"
        },

        pageActivity: {
            url: "pageActivity.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["multiple"]
            }]
        },
        queryActivityForValid: {
            url: "queryActivityForValid.do",
            demo: true
        },
        addActivity: {
            url: "addActivity.do",
            type: "update",
            tranargs: {
                args: ["activity.multiple"]
            }
        },
        updateActivity: {
            url: "updateActivity.do",
            type: "update",
            tranargs: {
                args: ["activity.multiple"]
            }
        },
        updateActivityForStatus: {
            url: "updateActivityForStatus.do"
        },
        updateActivityForDefault: {
            url: "updateActivityForDefault.do"
        },
        copyActivity: {
            url: "copyActivity.do"
        },
        queryActivityItemByAid: {
            url: "queryActivityItemByAid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "activityItems",
                args: ["money", "integral", "stockNum", "unitPrice", "price", "freight"]
            }]
        },
        queryActivityItemByAiid: {
            url: "queryActivityItemByAiid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "activityItem",
                args: ["money", "price", "freight"]
            }]
        },
        addActivityItem: {
            url: "addActivityItem.do",
            type: "update",
            tranargs: {
                args: ["activityItem.money", "activityItem.integral", "activityItem.price", "activityItem.freight"],
                query: [{
                    result: "activityItem",
                    args: ["money", "integral", "price", "freight"]
                }]
            }
        },
        deleteActivityItem: {
            url: "deleteActivityItem.do"
        },

        enableActivityItem: {
            url: "enableActivityItem.do"
        },

        disableActivityItem: {
            url: "disableActivityItem.do"
        },

        queryActivityRuleByAid: {
            url: "queryActivityRuleByAid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "activityRules",
                args: ["threshold", "perAmount"]
            }]
        },
        addActivityRule: {
            url: "addActivityRule.do",
            type: "update",
            tranargs: {
                args: ["activityRule.threshold", "activityRule.perAmount"]
            }
        },
        updateActivityRule: {
            url: "updateActivityRule.do",
            type: "update",
            tranargs: {
                args: ["activityRule.threshold", "activityRule.perAmount"]
            }
        },
        deleteActivityRule: {
            url: "deleteActivityRule.do"
        },
        enableActivityRule: {
            url: "enableActivityRule.do"
        },
        disableActivityRule: {
            url: "disableActivityRule.do"
        },

        queryEvent: {
            url: "queryEvent.do",
            demo: true
        },
        addEvent: {
            url: "addEvent.do"
        },
        deleteEvent: {
            url: "deleteEvent.do"
        },

        pagePhoneCall: {
            url: "pagePhoneCall.do"
        },
        phoneCall: {
            url: "phoneCall.do"
        },
        updatePhoneCallForInfo: {
            url: "updatePhoneCallForInfo.do"
        },
        updatePhoneCallForRecord: {
            url: "updatePhoneCallForRecord.do"
        },

        pageVactivity: {
            url: "pageVactivity.do"
        },
        queryVactivity: {
            url: "queryVactivity.do"
        },
        updateVactivityForStatus: {
            url: "updateVactivityForStatus.do"
        },

        updateVactivityForStatus: {
            url: "updateVactivityForStatus.do"
        },
        pageVprize: {
            url: "pageVprize.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["price"]
            }]
        },
        addVprize: {
            url: "addVprize.do",
            type: "update",
            tranargs: {
                args: ["vprize.price"]
            }
        },
        updateVprize: {
            url: "updateVprize.do",
            type: "update",
            tranargs: {
                args: ["vprize.price"]
            }
        },
        updateVprizeForStatus: {
            url: "updateVprizeForStatus.do"
        },

        pageVticket: {
            url: "pageVticket.do"
        },
        pageVticketForBelonger: {
            url: "pageVticketForBelonger.do"
        },
        countVticket: {
            url: "countVticket.do"
        },
        createVticket: {
            url: "createVticket.do"
        },
        updateVticket: {
            url: "updateVticket.do"
        },

        pageVpayment: {
            url: "pageVpayment.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money", "cash", "bank", "coupon"]
            }]
        },
        countVpayment: {
            url: "countVpayment.do"
        },
        createVpayment: {
            url: "createVpayment.do",
            type: "update",
            tranargs: {
                args: ["vpayment.money"]
            }
        },
        deleteVpaymentId: {
            url: "deleteVpaymentId.do"
        },
        collectVpayment: {
            url: "collectVpayment.do",
            type: "update",
            tranargs: {
                args: ["vreceipt.cash", "vreceipt.bank", "vreceipt.coupon"]
            }
        },
        queryVpaymentByNo: {
            url: "queryVpaymentByNo.do",
            type: "query",
            tranargs: [{
                result: "vpayments",
                args: ["money"]
            }]
        },
        queryVpaymentByVrid: {
            url: "queryVpaymentByVrid.do",
            type: "query",
            tranargs: [{
                result: "vpayments",
                args: ["money"]
            }]
        },
        queryVreceiptByVrid: {
            url: "queryVreceiptByVrid.do",
            type: "query",
            tranargs: [{
                result: "vreceipt",
                args: ["cash", "bank", "coupon"]
            }]
        },
        queryVawardByNo: {
            url: "queryVawardByNo.do",
            type: "query",
            tranargs: [{
                result: "vawards",
                args: ["price", "num"]
            }]
        },

        pagePlan: {
            url: "pagePlan.do"
        },
        existPlan: {
            url: "existPlan.do"
        },
        createPlan: {
            url: "createPlan.do"
        },
        cancelPlan: {
            url: "cancelPlan.do"
        },
        updatePlan: {
            url: "updatePlan.do"
        },

        pageAwardStock: {
            url: "pageAwardStock.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["unitPrice", "purchase", "selling", "num"]
            }]
        },// 分页
        queryAwardStockByAsid: {
            url: "queryAwardStockByAsid.do",
            demo: true,
            tranargs: [{
                result: "paging-data",
                args: ["unitPrice", "purchase", "selling", "num"]
            }]
        }, // 根据asid查
        queryAwardStockByType: {
            url: "queryAwardStockByType.do",
            demo: true,
            tranargs: [{
                result: "paging-data",
                args: ["unitPrice", "purchase", "selling", "num"]
            }]
        }, // 根据type查
        queryAwardStockByName: {
            url: "queryAwardStockByName.do"
        },
        addAwardStock: {
            url: "addAwardStock.do",
            demo: true,
            type: "update",
            tranargs: {
                args: ["awardStock.price", "awardStock.unitPrice", "awardStock.purchase", "awardStock.selling", "awardStock.num"]
            }
        },// 添加
        updateAwardStock: {
            url: "updateAwardStock.do",
            demo: true,
            type: "update",
            tranargs: {
                args: ["awardStock.price", "awardStock.unitPrice", "awardStock.purchase", "awardStock.selling", "awardStock.num"]
            }
        },// 编辑
        updateAwardStockForXG: {
            url: "updateAwardStockForXG.do",
            demo: true,
            type: "update",
            tranargs: {
                args: ["awardStock.price", "awardStock.unitPrice", "awardStock.purchase", "awardStock.selling", "awardStock.num"]
            }
        },// 出库
        updateAwardStockForCG: {
            url: "updateAwardStockForCG.do",
            demo: true,
            type: "update",
            tranargs: {
                args: ["awardStock.price", "awardStock.unitPrice", "awardStock.purchase", "awardStock.selling", "awardStock.num"]
            }
        },// 入库
        checkAwardStock: {
            url: "checkAwardStock.do",
            demo: true,
            type: "update",
            tranargs: {
                args: ["awardStock.price", "awardStock.unitPrice", "awardStock.purchase", "awardStock.selling", "awardStock.num"]
            }
        },// 盘点
        updateAwardStockForStatus: {
            url: "updateAwardStockForStatus.do",
            demo: true
        },// 修改状态

        pageAwardRecord: {
            url: "pageAwardRecord.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["totalPrice", "unitPrice", "num"]
            }]
        },
        deleteVaward: {
            url: "deleteVaward.do"
        },
        countVaward: {
            url: "countVaward.do"
        },

        pageWorksheet: {
            url: "pageWorksheet.do",
            demo: true
        },
        queryWorksheet: {
            url: "queryWorksheet.do",
            demo: true
        },
        addWorksheet: {
            url: "addWorksheet.do",
            demo: true
        },
        updateWorksheet: {
            url: "updateWorksheet.do",
            demo: true
        },
        cancelWorksheet: {
            url: "cancelWorksheet.do",
            demo: true
        },
        handleWorksheet: {
            url: "handleWorksheet.do",
            demo: true
        },
        finishWorksheet: {
            url: "finishWorksheet.do",
            demo: true
        },

        pageAwardPurchase: {
            url: "pageAwardPurchase.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["inprice", "baprice", "num", "surplus"]
            }]
        },
        queryAwardPurchaseByFapid: {
            url: "queryAwardPurchaseByFapid.do",
            type: "query",
            tranargs: [{
                result: "awardPurchases",
                args: ["inprice", "baprice", "num", "surplus"]
            }]
        },
        addAwardPurchase: {
            url: "addAwardPurchase.do",
            type: "update",
            tranargs: {
                args: ["awardPurchase.num"]
            }
        },
        purchaseAwardPurchase: {
            url: "purchaseAwardPurchase.do",
            type: "update",
            tranargs: {
                args: ["awardPurchase.inprice"]
            }
        },
        instoreAwardPurchase: {
            url: "instoreAwardPurchase.do",
            demo: true,
            type: "update",
            tranargs: {
                args: ["awardPurchase.inprice", "awardPurchase.num"]
            }
        },
        balanceAwardPurchase: {
            url: "balanceAwardPurchase.do",
            type: "update",
            tranargs: {
                args: ["awardPurchase.baprice"]
            }
        },
        cancelAwardPurchase: {
            url: "cancelAwardPurchase.do",
            demo: true
        },
    }
});
;

/* ===== js/api/inventory.js ===== */
$.extend(api.index, {
    querySalesIndex: {
        url: "views/sales/sales.html"
    },
    salesItemDetialIndex: {
        url: "views/sales/salesItem.html"
    },
    addSalesItemsIndex: {
        url: "views/sales/sales2add.html"
    },
    refundsItemDetialIndex: {
        url: "views/sales/refundsItem.html"
    },
    salesCollectionIndex: {
        url: "views/sales/sales4payment.html"
    },
    salesPaymentReceiptIndex: {
        url: "/views/payment/salesPaymentReceipt.html"
    },
    salesPrintIndex: {
        url: "/views/sales/sales2print.html"
    },
    purchaseBalanceIndex: {
        url: "/views/manifest/purchaseBalance.html"
    },
    purchaseBalance2balanceIndex: {
        url: "/views/manifest/purchaseBalance2balance.html"
    },
    manifestPrintIndex: {
        url: "/views/manifest/manifest2print.html"
    },
    accessoriesPrintIndex: {
        url: "/views/manifest/accessories2print.html"
    },
    salesActivityIndex: {
        url: "/views/sales/sales4activity.html"
    },
    salesSupplement: {
        url: "views/sales/sales2supple.html"
    },
    occessoriesPrintIndex: {
        url: "/views/manifest/occessories2print.html"
    },
});

$.extend(api, {
    inventory: {
        pageCheckList: {
            url: "pageCheckList.do"
        },

        pageStorehouse: {
            url: "pageStorehouse.do"
        },
        queryStorehouse: {
            url: "queryStorehouse.do"
        },
        queryStorehouseByUId: {
            url: "queryStorehouseByUId.do"
        },
        queryStorehouseForSelf: {
            url: "queryStorehouseForSelf.do"
        },
        addStorehouse: {
            url: "addStorehouse.do"
        },
        updateStorehouseForStatus: {
            url: "updateStorehouseForStatus.do"
        },

        queryStorehouseUserByUserId: {
            url: "queryStorehouseUserByUserId.do"
        },
        updateStorehouseUser: {
            url: "updateStorehouseUser.do"
        },

        updateGoods: {
            url: "updateGoods.do",
            type: "update",
            tranargs: {
                args: ["goods.pieceNum", "goods.purchase", "goods.selling"]
            }
        },
        addSupplier: {
            url: "addSupplier.do"
        },
        updateSupplierForStatus: {
            url: "updateSupplierForStatus.do"
        },
        pageGoodsStorehouseStock: {
            url: "pageGoodsStorehouseStock.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num"]
            }, {
                result: "paging-data-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        plusGoodsStorehouseStock: {
            url: "plusGoodsStorehouseStock.do",
            type: "update",
            tranargs: {
                args: ["goodsStorehouseStock.num"]
            }
        },
        loseGoodsStorehouseStock: {
            url: "loseGoodsStorehouseStock.do",
            type: "update",
            tranargs: {
                args: ["goodsStorehouseStock.num"]
            }
        },
        queryGoodsStorehouseStockByShidAGid: {
            url: "queryGoodsStorehouseStockByShidAGid.do",
            type: "query",
            tranargs: [{
                result: "goodsStorehouseStock",
                args: ["num"]
            }]

        },
        queryGoodsStorehouseStockByGid: {
            url: "queryGoodsStorehouseStockByGid.do",
            type: "query",
            tranargs: [{
                result: "",
                args: ["nums"]
            }]
        },
        makeGoodsStorehouseStock: {
            url: "makeGoodsStorehouseStock.do"
        },
        mergePackage: {
            url: "mergePackage.do",
            type: "update",
            tranargs: {
                args: ["goodsStorehouseStock.num"]
            }
        },
        splitPackage: {
            url: "splitPackage.do",
            type: "update",
            tranargs: {
                args: ["goodsStorehouseStock.num"]
            }
        },

        pageManifestTemplate: {
            url: "pageManifestTemplate.do"
        },
        queryManifestTemplate: {
            url: "queryManifestTemplate.do"
        },
        queryManifestTemplateByMtid: {
            url: "queryManifestTemplateByMtid.do"
        },
        queryManifestTemplateItemByMtid: {
            url: "queryManifestTemplateItemByMtid.do",
            type: "query",
            tranargs: [{
                result: "manifestTemplateItems-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        queryManifestItemByMtId: {
            url: "queryManifestItemByMtId.do"
        },
        queryManifestItemBySiids: {
            url: "queryManifestItemBySiids.do"
        },
        addManifestTemplate: {
            url: "addManifestTemplate.do"
        },
        addManifestTemplateItem: {
            url: "addManifestTemplateItem.do"
        },
        updateManifestTemplate: {
            url: "updateManifestTemplate.do"
        },
        updateManifestTemplateForStatus: {
            url: "updateManifestTemplateForStatus.do"
        },
        deleteManifestTemplate: {
            url: "deleteManifestTemplate.do"
        },
        deleteManifestTemplateItem: {
            url: "deleteManifestTemplateItem.do"
        },

        pageManifest: {
            url: "pageManifest.do"
        },
        queryManifestByMid: {
            url: "queryManifestByMid.do"
        },
        queryManifestItemByMid: {
            url: "queryManifestItemByMid.do",
            type: "query",
            tranargs: [{
                result: "manifestItems",
                args: ["inprice", "outprice", "num", "surplus"]
            }, {
                result: "manifestItems-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        addManifestForCG: {
            url: "addManifestForCG.do",
            type: "update",
            tranargs: {
                args: ["manifestItems.num", "manifestItems.inprice", "manifestItems.outprice", "manifestItems.surplus"]
            }
        },
        addManifestForXG: {
            url: "addManifestForXG.do",
            type: "update",
            tranargs: {
                args: ["manifestItems.num", "manifestItems.inprice", "manifestItems.outprice", "manifestItems.surplus"]
            }
        },
        addManifestForCR: {
            url: "addManifestForCR.do",
            type: "update",
            tranargs: {
                args: ["manifestItems.num", "manifestItems.inprice", "manifestItems.outprice", "manifestItems.surplus"]
            }
        },
        addManifestForXB: {
            url: "addManifestForXB.do",
            type: "update",
            tranargs: {
                args: ["manifestItems.num", "manifestItems.inprice", "manifestItems.outprice", "manifestItems.surplus"]
            }
        },
        addManifestForDB: {
            url: "addManifestForDB.do"
        },
        addManifestForPU: {
            url: "addManifestForPU.do",
            type: "update",
            tranargs: {
                args: ["purchaseItems.inprice", "purchaseItems.num", "purchaseItems.surplus"]
            }
        },
        addManifestForAS: {
            url: "addManifestForAS.do",
            type: "update",
            tranargs: {
                args: ["accessoriesItems.num", "accessoriesItems.outprice"]
            }
        },
        addManifestForAR: {
            url: "addManifestForAR.do",
            type: "update",
            tranargs: {
                args: ["accessoriesItems.num", "accessoriesItems.outprice"]
            }
        },
        addManifestItem: {
            url: "addManifestItem.do"
        },
        updateManifest: {
            url: "updateManifest.do"
        },
        updateManifestItem: {
            url: "updateManifestItem.do"
        },
        confirmManifest: {
            url: "confirmManifest.do"
        },
        deleteManifestItem: {
            url: "deleteManifestItem.do"
        },

        queryStorehouseStock: {
            url: "queryStorehouseStock.do"
        },

        queryInventoryDrawing: {
            url: "queryInventoryDrawing.do"
        },
        addInventoryDrawing: {
            url: "addInventoryDrawing.do",
        },
        deleteInventoryDrawing: {
            url: "deleteInventoryDrawing.do"
        },
        queryPurchaseAmount: {
            url: "queryPurchaseAmount.do"
        },

        pagePurchase: {
            url: "pagePurchase.do"
        },
        addPurchase: {
            url: "addPurchase.do",
            type: "update",
            tranargs: {
                args: ["purchaseItems.inprice", "purchaseItems.num", "purchaseItems.surplus"]
            }
        },
        addPurchaseItem: {
            url: "addPurchaseItem.do",
            type: "update",
            tranargs: {
                args: ["purchaseItem.inprice", "purchaseItem.num", "purchaseItem.surplus"]
            }
        },
        queryPurchaseItemByPid: {
            url: "queryPurchaseItemByPid.do",
            type: "query",
            tranargs: [{
                result: "purchaseItems",
                args: ["inprice", "num", "surplus"]
            }, {
                result: "purchaseItems-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        queryPurchaseByPid: {
            url: "queryPurchaseByPid.do"
        },
        updatePurchase: {
            url: "updatePurchase.do"
        },
        updatePurchaseForStatus: {
            url: "updatePurchaseForStatus.do"
        },
        updatePurchaseForBalanceStatus: {
            url: "updatePurchaseForBalanceStatus.do"
        },
        updatePurchaseItem: {
            url: "updatePurchaseItem.do",
            type: "update",
            tranargs: {
                args: ["purchaseItem.num", "purchaseItem.inprice"]
            }
        },
        deletePurchaseItem: {
            url: "deletePurchaseItem.do"
        },
        queryPurchaseItemByPids: {
            url: "queryPurchaseItemByPids.do"
        },
        queryPurchaseBalanceByPid: {
            url: "queryPurchaseBalanceByPid.do",
            type: "query",
            tranargs: [{
                result: "purchaseBalances",
                args: ["balance"]
            }]
        },
        addPurchaseBalance: {
            url: "addPurchaseBalance.do",
            type: "update",
            tranargs: {
                args: ["purchaseBalance.balance"]
            }
        },
        updatePurchaseBalance: {
            url: "updatePurchaseBalance.do",
            type: "update",
            tranargs: {
                args: ["purchaseBalance.balance"]
            }
        },
        updatePurchaseBalanceForStatus: {
            url: "updatePurchaseBalanceForStatus.do"
        },

        pageAccessories: {
            url: "pageAccessories.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "charge", "balance"]
            }]

        },
        pageAccessoriesForSupplier: {
            url: "pageAccessoriesForSupplier.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "charge", "balance"]
            }]

        },
        queryAccessoriesByOrderId: {
            url: "queryAccessoriesByOrderId.do",
            type: "query",
            tranargs: [{
                result: "accessoriess",
                args: ["total", "charge", "balance"]
            }]
        },
        queryAccessoriesByAid: {
            url: "queryAccessoriesByAid.do",
            type: "query",
            tranargs: [{
                result: "accessoriess",
                args: ["total", "charge", "balance"]
            }]
        },
        queryAccessoriesBalance: {
            url: "queryAccessoriesBalance.do",
            type: "query",
            tranargs: [{
                // Action字段是单数accessories(AccessoriesAction.queryAccessoriesBalance), 复数键名转换落空致结算预览显示厘原值
                result: "accessories",
                args: ["balance"]
            }]
        },
        addAccessories: {
            url: "addAccessories.do",
            type: "update",
            tranargs: {
                args: ["accessories.total", "accessoriesItems.selling", "accessoriesItems.num", "accessoriesItems.surplus", "accessoriesItems.total", "accessoriesItems.normnum", "accessoriesItems.normunit", "accessoriesItems.storenum", "accessoriesItems.storeunit", "accessoriesItems.accessoriesCharges.price", "accessoriesItems.accessoriesCharges.surplus", "accessoriesItems.accessoriesCharges.num"]
            }
        },
        queryAccessoriesCharge: {
            url: "queryAccessoriesCharge.do",
            type: "query",
            tranargs: [{
                result: "accessoriesCharges",
                args: ["price", "surplus"]
            }]
        },
        addAccessoriesCharge: {
            url: "addAccessoriesCharge.do",
            type: "update",
            tranargs: {
                args: ["accessoriesCharge.price", "accessoriesCharge.surplus"]
            }
        },
        updateAccessoriesCharge: {
            url: "updateAccessoriesCharge.do",
            type: "update",
            tranargs: {
                args: ["accessoriesCharge.price", "accessoriesCharge.surplus"]
            }
        },
        deleteAccessoriesCharge: {
            url: "deleteAccessoriesCharge.do"
        },
        batchAccessoriesCharge: {
            url: "batchAccessoriesCharge.do",
            type: "update",
            tranargs: {
                args: ["accessoriesCharges.price", "accessoriesCharges.surplus"]
            }
        },
        bindAccessories: {
            url: "bindAccessories.do",
            type: "update",
            tranargs: {
                args: []
            }
        },
        balanceAccessories: {
            url: "balanceAccessories.do",
            type: "update",
            tranargs: {
                args: ["accessories.balance"]
            }
        },
        refundAccessories: {
            url: "refundAccessories.do"
        },
        preoutAccessories: {
            url: "preoutAccessories.do"
        },
        auditAccessories: {
            url: "auditAccessories.do"
        },
        cancelAccessories: {
            url: "cancelAccessories.do"
        },
        refuseAccessories: {
            url: "refuseAccessories.do"
        },
        updateAccessoriesForPrint: {
            url: "updateAccessoriesForPrint.do",
            intercept: true
        },
        updateAccessoriesForAssign: {
            url: "updateAccessoriesForAssign.do",
            intercept: true
        },
        deliveAccessories: {
            url: "deliveAccessories.do"
        },
        queryAccessoriesItemByOrderId: {
            url: "queryAccessoriesItemByOrderId.do",
            type: "query",
            tranargs: [{
                result: "accessoriesItems",
                args: ["selling", "num", "surplus", "normnum", "storenum"]
            }, {
                result: "accessoriesItems-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        queryAccessoriesItemByAid: {
            url: "queryAccessoriesItemByAid.do",
            type: "query",
            tranargs: [{
                result: "accessoriesItems",
                args: ["selling", "num", "surplus", "normnum", "storenum"]
            }, {
                result: "accessoriesItems-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        queryAccessoriesItemByAids: {
            url: "queryAccessoriesItemByAids.do",
            type: "query",
            tranargs: [{
                result: "accessoriesItems",
                args: ["selling", "num", "surplus", "normnum", "storenum"]
            }, {
                result: "accessoriesItems-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        checkAccessoriesItem: {
            url: "checkAccessoriesItem.do",
            type: "update",
            tranargs: {
                args: ["accessoriesItem.num", "accessoriesItem.normnum", "accessoriesItem.storenum"]
            }
        },
        addAccessoriesItem: {
            url: "addAccessoriesItem.do",
            type: "update",
            tranargs: {
                args: ["accessoriesItem.selling", "accessoriesItem.num", "accessoriesItem.surplus", "accessoriesItem.total", "accessoriesItem.normnum", "accessoriesItem.storenum"]
            }
        },
        updateAccessoriesItem: {
            url: "updateAccessoriesItem.do",
            type: "update",
            tranargs: {
                args: ["accessoriesItem.selling", "accessoriesItem.num", "accessoriesItem.surplus", "accessoriesItem.total", "accessoriesItem.normnum", "accessoriesItem.storenum"]
            }
        },
        deleteAccessoriesItem: {
            url: "deleteAccessoriesItem.do"
        },
        queryManifestByAid: {
            url: "queryManifestByAid.do"
        },

        queryManifestForPUByPids: {
            url: "queryManifestForPUByPids.do"
        },
        queryManifestForXGBySid: {
            url: "queryManifestForXGBySid.do"
        },
        queryPurchaseBySid: {
            url: "queryPurchaseBySid.do"
        },

        pageOccessories: {
            url: "pageOccessories.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["rate", "charge", "total", "rbalance", "vbalance", "rcharge"]
            }]
        },
        pageOccessoriesForSupplier: {
            url: "pageOccessoriesForSupplier.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["rate", "charge", "total", "rbalance", "vbalance", "rcharge"]
            }]
        },
        queryOccessoriesByOrderId: {
            url: "queryOccessoriesByOrderId.do",
            type: "query",
            tranargs: [{
                result: "occessoriess",
                args: ["rate", "charge", "total", "rbalance", "vbalance", "rcharge"]
            }]
        },
        queryOccessoriesByOid: {
            url: "queryOccessoriesByOid.do",
            type: "query",
            tranargs: [{
                result: "occessories",
                args: ["rate", "charge", "total", "rbalance", "vbalance", "rcharge"]
            }]
        },
        addOccessories: {
            url: "addOccessories.do",
            type: "update",
            tranargs: {
                args: [
                    "occessoriesItems.num",
                    "occessoriesItems.goods.selling",
                    "occessoriesItems.sennum",
                    "occessoriesItems.recnum",
                    "occessoriesItems.rbalance",
                    "occessoriesItems.vbalance",
                    "occessoriesItems.charge",
                    "occessoriesItems.occessoriesCharges.price",
                    "occessoriesItems.occessoriesCharges.surplus",
                    "occessoriesItems.occessoriesCharges.num"
                ]
            }
        },
        batchOccessoriesCharge: {
            url: "batchOccessoriesCharge.do",
            type: "update",
            tranargs: {
                args: [
                    "occessoriesCharges.price",
                    "occessoriesCharges.surplus"
                ]
            }
        },
        queryOccessoriesCharge: {
            url: "queryOccessoriesCharge.do",
            type: "query",
            tranargs: [{
                result: "occessoriesCharges",
                args: ["price", "surplus", "num"]
            }]
        },
        bindOccessories: {
            url: "bindOccessories.do",
            type: "update",
            tranargs: {
                args: []
            }
        },
        deliveOccessories: {
            url: "deliveOccessories.do",
            type: "update",
            tranargs: {
                args: ["occessoriesItems.sennum"]
            }
        },
        receiveOccessories: {
            url: "receiveOccessories.do",
            type: "update",
            tranargs: {
                args: ["occessoriesItems.recnum"]
            }
        },
        updateOccessoriesForBalance: {
            url: "updateOccessoriesForBalance.do",
            type: "update",
            tranargs: {
                args: ["occessories.vbalance", "occessories.rcharge"]
            }
        },
        balanceOccessories: {
            url: "balanceOccessories.do",
        },
        batchBalanceOccessories: {
            url: "batchBalanceOccessories.do",
        },
        rejectOccessories: {
            url: "rejectOccessories.do",
        },
        finishOccessories: {
            url: "finishOccessories.do"
        },
        rateOccessories: {
            url: "rateOccessories.do",
            type: "update",
            tranargs: {
                args: ["occessories.rate"]
            }
        },
        updateOccessoriesForRemark: {
            url: "updateOccessoriesForRemark.do",
        },
        cancelOccessories: {
            url: "cancelOccessories.do"
        },
        deleteOccessories: {
            url: "deleteOccessories.do"
        },

        queryOccessoriesItemByOid: {
            url: "queryOccessoriesItemByOid.do",
            type: "query",
            tranargs: [{
                result: "occessoriesItems",
                args: ["num", "sennum", "recnum", "rbalance", "vbalance", "charge"]
            }, {
                result: "occessoriesItems-goods",
                args: ["purchase", "selling", "pieceNum"]
            }]
        },
        amountOccessoriesItem: {
            url: "amountOccessoriesItem.do",
            type: "query",
            tranargs: [{
                result: "occessoriesItem",
                args: ["purchase", "selling", "pieceNum", "amount"]
            }, {
                result: "occessories",
                args: ["amount"]
            }]
        },
        addOccessoriesItem: {
            url: "addOccessoriesItem.do",
            type: "update",
            tranargs: {
                args: ["occessoriesItem.num", "occessoriesItems.sennum", "occessoriesItems.recnum", "occessoriesItems.rbalance", "occessoriesItems.vbalance", "occessoriesItems.charge"]
            }
        },
        updateOccessoriesItem: {
            url: "updateOccessoriesItem.do",
            type: "update",
            tranargs: {
                args: ["occessoriesItem.num", "occessoriesItem.sennum", "occessoriesItem.recnum", "occessoriesItem.rbalance", "occessoriesItem.vbalance", "occessoriesItems.charge"]
            }
        },
        deleteOccessoriesItem: {
            url: "deleteOccessoriesItem.do"
        },

        queryOccessoriesCost: {
            url: "queryOccessoriesCost.do",
            type: "query",
            tranargs: [{
                result: "occessoriesCosts",
                args: ["initPrice", "price", "cost"]
            }]
        },
        addOccessoriesCost: {
            url: "addOccessoriesCost.do",
            type: "update",
            tranargs: {
                args: ["occessoriesCost.price", "occessoriesCost.cost"]
            }
        },
        updateOccessoriesCost: {
            url: "updateOccessoriesCost.do",
            type: "update",
            tranargs: {
                args: ["occessoriesCost.price", "occessoriesCost.cost"]
            }
        },
        deleteOccessoriesCost: {
            url: "deleteOccessoriesCost.do"
        },
    }
});
;

/* ===== js/api/log.js ===== */

$.extend(api.index, {
    actionLogIndex: {url: "/views/log/actionLog.html"},
    loginLogIndex: {url: "/views/log/loginLog.html"},
    customerLogIndex: {url: "/views/log/customerLog.html"},
    decorationLogIndex: {url: "/views/log/decorationLog.html"},
    kingdeeSyncLogIndex: {url: "/views/log/kingdeeSyncLog.html"}
});

$.extend(api, {log: {
    pageActionLog: {url: "pageActionLog.do"},
    pageActionLogWithHistory: {url: "pageActionLogWithHistory.do"},
    pageLoginLog: {url: "pageLoginLog.do", demo: true},
    pageCustomerLog: {url: "pageCustomerLog.do"},
    pageDecorationLog: {url: "pageDecorationLog.do"},
    pageKingdeeSyncLog: {url: "pageKingdeeSyncLog.do"}
}});
;

/* ===== js/api/material.js ===== */
$.extend(api.index, {
    materialModelIndex: {url: "/views/material/materialModel.html"},

    materialBrandRightIndex: {url: "/views/material/materialBrandRight.html"},
    materialBalanceValueIndex: {url: "/views/material/materialBalanceValue.html"},
    materialSaleIndex: {url: "/views/material/materialSale.html"},
    decorationMaterialIndex: {url: "/views/material/decorationMaterial.html"},
    materialIndex: {url: "/views/material/material.html"},
    materialAddIndex: {url: "/views/material/materialAdd.html"},
    materialDetailIndex: {url: "/views/material/materialDetail.html"},
    materialCollectionIndex: {url: "/views/material/materialCollection.html"},
    materialRefundIndex: {url: "/views/material/materialRefund.html"},
    materialReceipt: {url: "/views/material/materialReceipt.html"},
    materialPreBalanceIndex: {url: "/views/material/materialPreBalance.html"},
    materialPreBalanceDetailIndex: {url: "/views/material/materialPreBalanceDetail.html"},
    materialPostBalanceIndex: {url: "/views/material/materialPostBalance.html"},
    materialPostBalanceDetailIndex: {url: "/views/material/materialPostBalanceDetail.html"},
    materialActivityIndex: {url: "/views/material/materialActivity.html"}

});


$.extend(api, {
    material: {
        queryMaterialBrand: {url: "queryMaterialBrand.do"},
        queryMaterialBrandById: {url: "queryMaterialBrandById.do"},
        queryMaterialBrandForName: {url: "queryMaterialBrandForName.do"},
        queryMaterialBrandForNameAType: {url: "queryMaterialBrandForNameAType.do"},
        addMaterialBrand: {url: "addMaterialBrand.do"},
        updateMaterialBrand: {url: "updateMaterialBrand.do"},
        deleteMaterialBrandByIds: {url: "deleteMaterialBrandByIds.do"},

        queryMaterialBrandRight: {url: "queryMaterialBrandRight.do", demo: true},
        queryMaterialBrandRightForLogin: {url: "queryMaterialBrandRightForLogin.do", demo: true},
        queryMaterialBrandRightForBrand: {url: "queryMaterialBrandRightForLogin.do", demo: true},
        updateMaterialBrandRight: {url: "updateMaterialBrandRight.do"},

        pageMaterialModel: {
            url: "pageMaterialModel.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"paging-data",
                args: ["materialUnitPrice", "materialPurchasePrice", "discount", "point", "base"]
            }]
        },
        pageMaterialModelForAdvance: {
            url: "pageMaterialModelForAdvance.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"paging-data",
                args: ["materialUnitPrice", "materialPurchasePrice", "discount", "point", "base"]
            }]
        },
        queryMaterialModel: {url: "queryMaterialModel.do"},
        queryMaterialModelById: {
            url: "queryMaterialModelById.do",
            demo: true,
            type:"query",
            tranargs: [{
                result: "materialModel",
                args: ["materialUnitPrice", "materialPurchasePrice", "discount", "point", "base"]
            }]
        },
        queryMaterialModelByNo: {url: "queryMaterialModelByNo.do"},
        queryMaterialModelForAllByName: {url: "queryMaterialModelForAllByName.do", demo: true},
        queryMaterialModelForAllByNo: {url: "queryMaterialModelForAllByNo.do"},
        addMaterialModel: {
            url: "addMaterialModel.do",
            type:"update",
            tranargs:{
                args:["materialModel.materialUnitPrice", "materialModel.materialPurchasePrice", "materialModel.discount"]
            }
        },
        updateMaterialModel: {
            url: "updateMaterialModel.do",
            type:"update",
            tranargs:{
                args:["materialModel.materialUnitPrice", "materialModel.materialPurchasePrice", "materialModel.discount"]
            }
        },
        updateMaterialModelForStatus: {url: "updateMaterialModelForStatus.do",},
        updateMaterialModelForAdvance: {
            url: "updateMaterialModelForAdvance.do",
            type:"update",
            tranargs:{
                args:["materialModel.point", "materialModel.base"]
            }
        },
        deleteMaterialModelByIds: {url: "deleteMaterialModelByIds.do"},

        pageMaterialBalance: {
            url: "pageMaterialBalance.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"paging-data",
                args:["balance", "difference", "vbalance", "post", "total"]
            },{
                result:"paging-data-material",
                args:["depositPayment", "fullPayment", "total", "distotal", "maling", "venderMaling","coupon"]
            }]
        },
        pageMaterialBalanceForVender: {url: "pageMaterialBalanceForVender.do", demo: true},
        pageMaterialForPreBalance: {
            url: "pageMaterialForPreBalance.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"paging-data",
                args: ["balance", "difference", "vbalance", "post", "total", "coupon", "distotal", "fullPayment"]
            }]
        },
        updateMaterialBalanceForVBalance: {
            url: "updateMaterialBalanceForVBalance.do",
            type:"update",
            tranargs:{
                args:["materialBalance.vbalance"]
            }
        },
        updateMaterialBalanceForBalance: {
            url: "updateMaterialBalanceForBalance.do",
            type:"update",
            tranargs:{
                args:["materialBalance.balance"]
            }
        },
        passBalanceMaterial: {url: "passBalanceMaterial.do"},
        preBalanceMaterial: {url: "preBalanceMaterial.do"},
        vpostMaterialBalance: {url: "vpostMaterialBalance.do"},
        postMaterialBalance: {url: "postMaterialBalance.do"},

        pageMaterial: {url: "pageMaterial.do"},
        pageMaterialByUserId: {
            url: "pageMaterialByUserId.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"paging-data",
                args:["depositPayment", "fullPayment", "total", "distotal", "maling", "venderMaling","coupon"]
            }]
        },//
        pageMaterialByOrderId: {url: "pageMaterialByOrderId.do"},
        pageMaterialByOrderIdADeptId: {url: "pageMaterialByOrderIdADeptId.do"},
        queryMaterialByMid: {
            url: "queryMaterialByMid.do", demo: true,
            type:"query",
            tranargs:[{
                result:"material",
                args:["depositPayment", "fullPayment", "total", "distotal", "maling", "venderMaling","coupon"]
            }]
        },
        // queryMaterialByNo: {url: "queryMaterialByNo.do"},
        queryMaterialByNo: {url: "queryMaterialByNo.do", demo: true},
        addMaterial: {
            url: "addMaterial.do",
            type:"update",
            tranargs:{
                args:["materialItems.unitPrice", "materialItems.purchasePrice", "materialItems.salePrice", "materialItems.price", "materialItems.discount",
                    "materialItems.postDiscount", "materialItems.num", "materialItems.total", "materialItems.prePoint"]
            }
        },
        updateMaterialForCoupon: {
            url: "updateMaterialForCoupon.do",
            type:"update",
            tranargs:{
                args:["material.coupon"]
            }
        },
        updateMaterialForMaling: {
            url: "updateMaterialForMaling.do",
            type:"update",
            tranargs:{
                args:["material.maling", "material.venderMaling"]
            }
        },
        //deliverMaterialSubOrder: {url: "deliverMaterialSubOrder.do"},
        deleteMaterial: {url: "deleteMaterial.do"},

        queryMaterialItemByOrderId: {url: "queryMaterialItemByOrderId.do"},
        queryMaterialItemByMid: {
            url: "queryMaterialItemByMid.do",
            demo: true,
            type:"query",
            tranargs: [{
                result: "materialItems",
                args: ["unitPrice", "purchasePrice", "salePrice", "price", "discount", "postDiscount", "num", "total", "prePoint", "postPoint", "rawPoint"]
            }]
        },
        queryMaterialItemByMiid: {
            url: "queryMaterialItemByMiid.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"materialItem",
                args: ["unitPrice", "purchasePrice", "salePrice", "price", "discount", "postDiscount", "num", "total", "prePoint", "postPoint", "rawPoint"]
            }]
        },
        queryMaterialItemForNameByName: {
            url: "queryMaterialItemForNameByName.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"materialItems",
                args: ["unitPrice", "purchasePrice", "salePrice", "price", "discount", "postDiscount", "num", "total", "prePoint", "postPoint", "rawPoint"]
            }]
        },
        queryMaterialItemForNameByNo: {url: "queryMaterialItemForNameByNo.do"},
        addMaterialItem: {
            url: "addMaterialItem.do",
            type:"update",
            tranargs:{
                args:["materialItems.unitPrice", "materialItems.purchasePrice", "materialItems.salePrice", "materialItems.price", "materialItems.discount",
                      "materialItems.postDiscount", "materialItems.num", "materialItems.total", "materialItems.prePoint"]
            }
        },
        updateMaterialItemForItem: {
            url: "updateMaterialItemForModel.do",
            type:"update",
            tranargs:{
                args:["materialItem.num","materialItem.total"]
            }
        },
        updateMaterialItemForPackage: {
            url: "updateMaterialItemForPackage.do",
            type:"update",
            tranargs:{
                args:["materialItems.num","materialItems.total"]
            }
        },
        updateMaterialItemForPrePT: {
            url: "updateMaterialItemForPrePT.do",
            type:"update",
            tranargs:{
                args:["materialItem.prePoint"]
            }
        },
        updateMaterialItemForPostPT: {url: "updateMaterialItemForPostPT.do"},
        changeMaterialItemForCaclType: {url: "changeMaterialItemForCaclType.do"},
        deleteMaterialItem: {url: "deleteMaterialItem.do"},

        queryMaterialRefundByMid: {
            url: "queryMaterialRefundByMid.do",
            demo: true,
            type:"query",
            tranargs:[{
                result:"materialRefunds",
                args:["unitPrice", "purchasePrice", "salePrice", "price", "discount", "postDiscount", "num", "total", "prePoint"]
            }]
        },
        cancelMaterialRefundForModel: {url: "cancelMaterialRefundForModel.do"},
        cancelMaterialRefundForPackage: {url: "cancelMaterialRefundForPackage.do"},

        pageMaterialType: {url: "pageMaterialType.do"},
        queryMaterialType: {url: "queryMaterialType.do"},
        queryMaterialTypeById: {url: "queryMaterialTypeById.do"},
        addMaterialType: {url: "addMaterialType.do"},
        updateMaterialType: {url: "updateMaterialType.do"},
        deleteMaterialTypeByIds: {url: "deleteMaterialTypeByIds.do"},
        pageMaterialForAdvance: {
            url: "pageMaterialForAdvance.do",
            type:"query",
            tranargs:[{
                result:"paging-data",
                args:["depositPayment", "fullPayment", "total", "distotal", "maling", "venderMaling","coupon"]
            }]
        },

        queryMaterialActivityItem: {
            url: "queryMaterialActivityItem.do",
            type:"query",
            tranargs:[{
                result:"materialActivityItems",
                args:["money","num"]
            }]
        },
        addMaterialActivityItem: {
            url: "addMaterialActivityItem.do",
            type: "update",
            tranargs: {
                args: ["materialActivityItems.money","materialActivityItems.num"]
            }},
        queryMaterialActivity: {url: "queryMaterialActivity.do"},
        updateMaterialForActivity: {url: "updateMaterialForActivity.do"},
        abateMaterialActivityItem: {url: "abateMaterialActivityItem.do"},
        receiveMaterialActivityItem: {url: "receiveMaterialActivityItem.do"},
        deliveMaterialActivityItem: {url: "deliveMaterialActivityItem.do"},
        unrefundMaterialActivityItem: {url: "unrefundMaterialActivityItem.do"},
        upgradeMaterialActivityItem: {url: "upgradeMaterialActivityItem.do"},
        expendMaterialActivityItem: {url: "expendMaterialActivityItem.do"},
        refundMaterialActivityItem: {url: "refundMaterialActivityItem.do"}
    }
});
;

/* ===== js/api/payment.js ===== */
$.extend(api.index, {
    salesPaymentReceiptIndex: {
        url: "/views/payment/salesPaymentReceipt.html"
    },
    oalesPaymentReceiptIndex: {
        url: "/views/payment/oalesPaymentReceipt.html"
    },
    decorationPaymentIndex: {
        url: "/views/payment/decorationPayment.html"
    },
    decorationPaymentCheckIndex: {
        url: "/views/payment/decorationPayment2check.html"
    },
    decorationPaymentReceiptIndex: {
        url: "/views/payment/decorationPaymentReceipt.html"
    },
    activityPaymentReceiptIndex: {
        url: "/views/payment/activityPaymentReceipt.html"
    },

    materialPaymentIndex: {
        url: "/views/payment/materialPayment.html"
    },
    materialPaymentReceiptIndex: {
        url: "/views/payment/materialPaymentReceipt.html"
    },
    materialPaymentCheckIndex: {
        url: "/views/payment/materialPayment2check.html"
    },

    paymentIndex: {
        url: "/views/payment/payment.html"
    },
    paymentCheckIndex: {
        url: "/views/payment/payment2check.html"
    },
    paymentReceiptIndex: {
        url: "/views/payment/paymentReceipt.html"
    },

    servicePaymentReceiptIndex: {
        url: "/views/payment/servicePaymentReceipt.html"
    },

    walletardIndex: {
        url: "/views/payment/walletard.html"
    },
    walletranIndex: {
        url: "/views/payment/walletran.html"
    },
    walletresIndex: {
        url: "/views/payment/walletres.html"
    },
    payment2printIndex: {
        url: "/views/payment/payment2print.html"
    }
});

$.extend(api, {
    payment: {
        pagePaymentActivity: {
            url: "pagePaymentActivity.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["realMoney", "multiple"]
            }]
        },
        amountPaymentActivity: {
            url: "amountPaymentActivity.do",
            type: "query",
            tranargs: {
                result: "",
                args: ["amount"]
            }
        },
        updatePaymentActivity: {
            url: "updatePaymentActivity.do"
        },
        deletePaymentActivity: {
            url: "deletePaymentActivity.do"
        },
        pageAdvancePayment: {
            url: "pageAdvancePayment.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance", "projectBalance", "materialBalance", "zhenglinBalance"]
            }]
        },
        queryAdvancePaymentByOrderId: {
            url: "queryAdvancePaymentByOrderId.do",
            type: "query",
            tranargs: [{
                result: "",
                args: ["balanceAdvance", "projectAdvance", "materialAdvance", "zaterialAdvance"]
            }]
        },
        addAdvancePayment: {
            url: "addAdvancePayment.do"
        },

        pagePayment: {
            url: "pagePayment.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["recharge", "balance", "realMoney", "cash", "bank", "checkv", "installment", "accounts", "transfer"]
            }]
        },
        queryPaymentByOrderId: {
            url: "queryPaymentByOrderId.do"
        }, // 暂时没用到
        queryPaymentByArid: {
            url: "queryPaymentByArid.do",
            type: "query",
            tranargs: [{
                result: "payment",
                args: ["recharge", "balance", "realMoney", "cash", "bank", "checkv", "installment", "accounts", "transfer"]
            }]
        },
        queryPaymentByPaymentId: {
            url: "queryPaymentByPaymentId.do",
            type: "query",
            tranargs: [{
                result: "payment",
                args: ["recharge", "balance", "realMoney", "cash", "bank", "checkv", "installment", "accounts", "transfer"]
            }]
        },
        collectPayment: {
            url: "collectPayment.do",
            type: "update",
            tranargs: {
                args: ["payment.realMoney", "payment.cash", "payment.bank", "payment.checkv"]
            }
        },
        confirmPayment: {
            url: "confirmPayment.do"
        },
        addPayment: {
            url: "addPayment.do",
            type: "update",
            tranargs: {
                args: ["payment.balance", "payment.recharge"]
            }
        },
        updatePayment: {
            url: "updatePayment.do",
            type: "update",
            tranargs: {
                args: ["payment.realMoney", "payment.cash", "payment.bank", "payment.checkv"]
            }
        },
        withdrawPayment: {
            url: "withdrawPayment.do",
            type: "update",
            tranargs: {
                args: ["payment.realMoney", "payment.cash", "payment.bank", "payment.checkv"]
            }
        },
        sendPayment: {
            url: "sendPayment.do"
        },

        pageDecorationPayment: {
            url: "pageDecorationPayment.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["referMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryDecorationPaymentByOrderId: {
            url: "queryDecorationPaymentByOrderId.do",
            demo: true,
            type: "query",
            validate: {
                "decorationPayment.decoration.orderId": { required: true, pattern: /^\d{1,15}$/ }
            },
            tranargs: [{
                result: "decorationPayments",
                args: ["referMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryDecorationPaymentForNotInitByDrId: {
            url: "queryDecorationPaymentForNotInitByDrId.do",
            type: "query",
            tranargs: [{
                result: "decorationPayments",
                args: ["referMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryDecoraionReceiptByDrId: {
            url: "queryDecoraionReceiptByDrId.do",
            type: "query",
            tranargs: [{
                result: "decorationReceipt",
                args: ["cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryDecorationPaymentForContractByOrderId: {
            url: "queryDecorationPaymentForContractByOrderId.do",
            type: "query",
            tranargs: [{
                result: "decorationPayments",
                args: ["referMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        checkDecorationPayment: {
            url: "checkDecorationPayment.do"
        }, // 前台没有用到
        addDecorationPayment: {
            url: "addDecorationPayment.do",
            type: "update",
            tranargs: {
                args: ["decorationPayment.referMoney"]
            }
        },
        updateDecorationPayment: {
            url: "updateDecorationPayment.do",
            type: "update",
            tranargs: {
                args: ["decorationPayment.cash", "decorationPayment.bank", "decorationPayment.checkv", "decorationPayment.advance", "decorationPayment.coupon"]
            }
        },
        deleteDecorationPayment: {
            url: "deleteDecorationPayment.do"
        },
        collectDecorationPayment: {
            url: "collectDecorationPayment.do",
            type: "update",
            tranargs: {
                args: ["decorationPayment.cash", "decorationPayment.bank", "decorationPayment.checkv", "decorationPayment.advance", "decorationPayment.coupon"]
            }
        },
        settleDecorationPayment: {
            url: "settleDecorationPayment.do",
            type: "update"
        },
        withdrawDecorationPayment: {
            url: "withdrawDecorationPayment.do",
            type: "update"
        },
        refundDecorationPayment: {
            url: "refundDecorationPayment.do",
            type: "update",
            tranargs: {
                args: ["decorationPayment.cash", "decorationPayment.bank", "decorationPayment.checkv", "decorationPayment.advance", "decorationPayment.coupon"]
            }
        },
        refundDecorationPaymentForDesign: {
            url: "refundDecorationPaymentForDesign.do"
        },
        confirmDecorationPayment: {
            url: "confirmDecorationPayment.do"
        },
        affirmDecorationPayment: {
            url: "affirmDecorationPayment.do"
        },
        changeDecorationPaymentForTime: {
            url: "changeDecorationPaymentForTime.do"
        },
        exportDecorationPayment: {
            url: "exportDecorationPayment.do"
        },
        sendDecorationPayment: {
            url: "sendDecorationPayment.do"
        },
        pushDecorationPayment: {
            url: "pushDecorationPayment.do"
        },

        pageMaterialPayment: {
            url: "pageMaterialPayment.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["referMoney", "realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryMaterialPaymentByOrderId: {
            url: "queryMaterialPaymentByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "materialPayments",
                args: ["referMoney", "realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryMaterialPaymentByMid: {
            url: "queryMaterialPaymentByMid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "materialPayments",
                args: ["referMoney", "realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryMaterialPaymentForNotInitByMrId: {
            url: "queryMaterialPaymentForNotInitByMrId.do",
            type: "query",
            tranargs: [{
                result: "materialPayments",
                args: ["referMoney", "realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryMaterialReceiptByMrId: {
            url: "queryMaterialReceiptByMrId.do",
            type: "query",
            tranargs: [{
                result: "materialReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        amountMaterialPayment: {
            url: "amountMaterialPayment.do",
            type: "query",
            tranargs: [{
                result: "",
                args: ["amount"]
            }]
        },
        checkMaterialPayment: {
            url: "checkMaterialPayment.do"
        },
        addMaterialPaymentForDeposit: {
            url: "addMaterialPaymentForDeposit.do",
            type: "update",
            tranargs: {
                args: ["materialPayment.referMoney"],
                query: [{
                    result: "materialPayment",
                    args: ["referMoney"]
                }]
            }
        },
        addMaterialPaymentForFullpay: {
            url: "addMaterialPaymentForFullpay.do",
            type: "update",
            tranargs: {
                args: ["materialPayment.referMoney"],
                query: [{
                    result: "materialPayment",
                    args: ["referMoney"]
                }]
            }
        },
        cancelMaterialPaymentForDeposit: {
            url: "cancelMaterialPaymentForDeposit.do"
        },
        cancelMaterialPaymentForFullpay: {
            url: "cancelMaterialPaymentForFullpay.do"
        },
        collectMaterialPayment: {
            url: "collectMaterialPayment.do",
            type: "update",
            tranargs: {
                args: ["materialPayment.realMoney", "materialPayment.cash", "materialPayment.bank", "materialPayment.checkv", "materialPayment.advance", "materialPayment.coupon"]
            }
        },
        collectMaterialPayments: {
            url: "collectMaterialPayments.do",
            type: "update",
            tranargs: {
                args: ["materialReceipt.realMoney", "materialReceipt.cash", "materialReceipt.bank", "materialReceipt.checkv", "materialReceipt.advance", "materialReceipt.coupon"]
            }
        },
        updateMaterialPayment: {
            url: "updateMaterialPayment.do",
            type: "update",
            tranargs: {
                args: ["materialReceipt.realMoney", "materialReceipt.cash", "materialReceipt.bank", "materialReceipt.checkv", "materialReceipt.advance", "materialReceipt.coupon"]
            }
        },
        confirmMaterialPayment: {
            url: "confirmMaterialPayment.do"
        },
        refundMaterialPayment: {
            url: "refundMaterialPayment.do",
            type: "update",
            tranargs: {
                args: ["materialPayment.realMoney", "materialPayment.cash", "materialPayment.bank", "materialPayment.checkv", "materialPayment.advance", "materialPayment.coupon"]
            }
        },
        refundMaterialPaymentForDeposit: {
            url: "refundMaterialPaymentForDeposit.do"
        }, // 前台不需要传参
        refundMaterialPaymentForCoupon: {
            url: "refundMaterialPaymentForCoupon.do",
            type: "update",
            tranargs: {
                args: ["material.coupon"]
            }
        },
        changeMaterialPaymentForTime: {
            url: "changeMaterialPaymentForTime.do"
        },
        exportMaterialPayment: {
            url: "exportMaterialPayment.do"
        }, // export这种接口之后再注意下，目前页面功能没用, 所以没修改

        pageSalesPayment: {
            url: "pageSalesPayment.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["referMoney"]
            }, {
                result: "paging-data-salesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "paging-data-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        querySalesPaymentBySid: {
            url: "querySalesPaymentBySid.do",
            type: "query",
            tranargs: [{
                result: "salesPayments",
                args: ["referMoney"]
            }, {
                result: "salesPayments-salesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "salesPayments-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        querySalesPaymentForNotInitBySrid: {
            url: "querySalesPaymentForNotInitBySrid.do",
            type: "query",
            tranargs: [{
                result: "salesPayments",
                args: ["referMoney"]
            }, {
                result: "salesPayments-salesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "salesPayments-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        querySalesReceiptBySrId: {
            url: "querySalesReceiptBySrId.do",
            type: "query",
            tranargs: [{
                result: "salesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        querySalesPaymentByOrderId: {
            url: "querySalesPaymentByOrderId.do",
            type: "query",
            tranargs: [{
                result: "salesPayments",
                args: ["referMoney"]
            }, {
                result: "salesPayments-salesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "salesPayments-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        amountSalesPayment: {
            url: "amountSalesPayment.do",
            type: "query",
            tranargs: [{
                result: "",
                args: ["amount"]
            }]
        },
        addSalesPaymentForDeposit: {
            url: "addSalesPaymentForDeposit.do",
            type: "update",
            tranargs: {
                args: ["salesPayment.referMoney", "salesPayment.sales.cvalue"],
                query: [{
                    result: "salesPayment",
                    args: ["referMoney"]
                }]
            }
        },
        addSalesPaymentForFullpay: {
            url: "addSalesPaymentForFullpay.do",
            type: "update",
            tranargs: {
                args: ["salesPayment.referMoney"],
                query: [{
                    result: "salesPayment",
                    args: ["referMoney"]
                }]
            }
        },
        cancelSalesPaymentForDeposit: {
            url: "cancelSalesPaymentForDeposit.do"
        },
        cancelSalesPaymentForFullpay: {
            url: "cancelSalesPaymentForFullpay.do"
        },
        collectSalesPayment: {
            url: "collectSalesPayment.do",
            type: "update",
            tranargs: {
                args: ["salesPayment.referMoney", "salesReceipt.realMoney", "salesReceipt.cash", "salesReceipt.bank", "salesReceipt.checkv", "salesReceipt.advance", "salesReceipt.coupon"]
            }
        },
        collectSalesPayments: {
            url: "collectSalesPayments.do",
            type: "update",
            tranargs: {
                args: ["salesPayment.referMoney", "salesReceipt.referMoney", "salesReceipt.realMoney", "salesReceipt.cash", "salesReceipt.bank", "salesReceipt.checkv", "salesReceipt.advance", "salesReceipt.coupon"]
            }
        },
        confirmSalesPayment: {
            url: "confirmSalesPayment.do"
        },
        affirmSalesPayment: {
            url: "affirmSalesPayment.do"
        },
        settleSalesPayment: {
            url: "settleSalesPayment.do",
            type: "update"
        },
        withdrawSalesPayment: {
            url: "withdrawSalesPayment.do",
            type: "update"
        },
        refundSalesPayment: {
            url: "refundSalesPayment.do",
            type: "update",
            tranargs: {
                args: ["salesPayment.referMoney", "salesReceipt.realMoney", "salesReceipt.cash", "salesReceipt.bank", "salesReceipt.checkv", "salesReceipt.advance", "salesReceipt.coupon"]
            }
        },
        refundSalesPaymentForDeposit: {
            url: "refundSalesPaymentForDeposit.do"
        }, // 这里不需要传值
        refundSalesPaymentForCoupon: {
            url: "refundSalesPaymentForCoupon.do",
            type: "update",
            tranargs: {
                args: ["sales.coupon"]
            }
        },
        updateSalesPayment: {
            url: "updateSalesPayment.do",
            type: "update",
            tranargs: {
                args: ["salesPayment.referMoney", "salesReceipt.realMoney", "salesReceipt.cash", "salesReceipt.bank", "salesReceipt.checkv", "salesReceipt.advance", "salesReceipt.coupon"]
            }
        },
        sendSalesPayment: {
            url: "sendSalesPayment.do"
        },
        pushSalesPayment: {
            url: "pushSalesPayment.do"
        },

        makeServicePayment: {
            url: "makeServicePayment.do",
            type: "update",
            tranargs: {
                args: ["servicePayment.referMoney"]
            }
        },
        collectServicePayment: {
            url: "collectServicePayment.do",
            type: "update",
            tranargs: {
                args: ["servicePayment.referMoney", "serviceReceipt.realMoney", "serviceReceipt.cash", "serviceReceipt.bank", "serviceReceipt.checkv", "serviceReceipt.advance"]
            }
        },
        collectServicePaymentForService: {
            url: "collectServicePaymentForService.do",
            type: "update",
            tranargs: {
                args: ["servicePayment.referMoney", "serviceReceipt.realMoney", "serviceReceipt.cash", "serviceReceipt.bank", "serviceReceipt.checkv", "serviceReceipt.advance"]
            }
        },
        pageServicePayment: {
            url: "pageServicePayment.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["advanceMoney", "serviceMoney"]
            }, {
                result: "paging-data-serviceReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance"]
            }]
        },
        confirmServicePayment: {
            url: "confirmServicePayment.do"
        },
        refundServicePaymentForService: {
            url: "refundServicePaymentForService.do",
            type: "update",
            tranargs: {
                args: ["servicePayment.referMoney", "serviceReceipt.realMoney", "serviceReceipt.cash", "serviceReceipt.bank", "serviceReceipt.checkv", "serviceReceipt.advance"]
            }
        },
        sendServicePayment: {
            url: "sendServicePayment.do"
        },
        queryServicePaymentBySpid: {
            url: "queryServicePaymentBySpid.do",
            type: "query",
            tranargs: [{
                result: "servicePayment",
                args: ["advanceMoney", "serviceMoney", "referMoney"]
            }]
        },
        queryServiceReceiptBySrId: {
            url: "queryServiceReceiptBySrId.do",
            type: "query",
            tranargs: [{
                result: "serviceReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance"]
            }]
        },
        queryServicePaymentForNotInitBySrId: {
            url: "queryServicePaymentForNotInitBySrId.do",
            type: "query",
            tranargs: [{
                result: "servicePayments",
                args: ["advanceMoney", "serviceMoney", "referMoney"]
            }, {
                result: "servicePayments-serviceReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance"]
            }]
        },
        queryServicePaymentByOrderId: {
            url: "queryServicePaymentByOrderId.do",
            type: "query",
            tranargs: [{
                result: "servicePayments",
                args: ["advanceMoney", "serviceMoney", "referMoney"]
            }, {
                result: "servicePayments-serviceReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance"]
            }]
        },
        updateServicePayment: {
            url: "updateServicePayment.do",
            type: "update",
            tranargs: {
                args: ["servicePayment.referMoney", "serviceReceipt.cash", "serviceReceipt.cash", "serviceReceipt.bank", "serviceReceipt.checkv", "serviceReceipt.advance"]
            }
        },

        pageReceipt: {
            url: "pageReceipt.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: []
            }]
        },

        pageProxyPayment: {
            url: "pageProxyPayment.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["referMoney"]
            }, {
                result: "paging-data-proxyReceipt",
                args: ["realMoney", "cash", "bank", "checkv"]
            }]
        },
        queryProxyPayment: {
            url: "queryProxyPayment.do",
            type: "query",
            tranargs: [{
                result: "proxyPayment",
                args: ["referMoney"]
            }, {
                result: "proxyPayment-proxyReceipt",
                args: ["realMoney", "cash", "bank", "checkv"]
            }]
        },
        queryProxyReceiptByPrId: {
            url: "queryProxyReceiptByPrId.do",
            type: "query",
            tranargs: [{
                result: "proxyReceipt",
                args: ["realMoney", "cash", "bank", "checkv"]
            }]
        },
        addProxyPayment: {
            url: "addProxyPayment.do",
            type: "update",
            tranargs: {
                args: ["proxyPayment.referMoney"],
                query: [{
                    result: "proxyPayment",
                    args: ["referMoney"]
                }]
            }
        },
        collectProxyPayment: {
            url: "collectProxyPayment.do",
            type: "update",
            tranargs: {
                args: ["proxyPayment.referMoney", "proxyReceipt.cash", "proxyReceipt.bank", "proxyReceipt.checkv"]
            }
        },
        refundProxyPayment: {
            url: "refundProxyPayment.do",
            type: "update",
            tranargs: {
                args: ["proxyPayment.referMoney"],
                query: [{
                    result: "proxyPayment",
                    args: ["referMoney"]
                }]
            }
        },
        confirmProxyPayment: {
            url: "confirmProxyPayment.do"
        },
        cancelProxyPayment: {
            url: "cancelProxyPayment.do"
        },

        pagePaytran: {
            url: "pagePaytran.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money"]
            }]
        },
        queryPaytran: {
            url: "queryPaytran.do",
            type: "query",
            tranargs: [{
                result: "paytrans",
                args: ["money"]
            }]
        },
        queryPaytranByPtid: {
            url: "queryPaytranByPtid.do",
            type: "query",
            tranargs: [{
                result: "paytran",
                args: ["money"]
            }]
        },
        sendPaytran: {
            url: "sendPaytran.do"
        },
        addPaytran: {
            url: "addPaytran.do",
            type: "update",
            tranargs: {
                args: ["paytran.money"],
                query: [{
                    result: "paytran",
                    args: ["money"]
                }]
            }
        },
        checkPaytran: {
            url: "checkPaytran.do"
        }, // 无需要更改数值
        cancelPaytran: {
            url: "cancelPaytran.do"
        },
        deletePaytran: {
            url: "deletePaytran.do"
        },
        posPay: {
            url: "pospay.do"
        },
        codepay: {
            url: "codepay.do",
            type: "update",
            tranargs: {
                args: ["paytran.money"],
                query: [{
                    result: "paytran",
                    args: ["money"]
                }]
            }
        },

        pageActivityPayment: {
            url: "pageActivityPayment.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money", "cash", "bank", "coupon"]
            }]
        },
        queryActivityPaymentByNo: {
            url: "queryActivityPaymentByNo.do",
            type: "query",
            tranargs: [{
                result: "activityPayments",
                args: ["money"]
            }]
        },
        queryActivityPaymentByArid: {
            url: "queryActivityPaymentByArid.do",
            type: "query",
            tranargs: [{
                result: "activityPayments",
                args: ["money"]
            }]
        },
        createActivityPayment: {
            url: "createActivityPayment.do",
            type: "update",
            tranargs: {
                args: ["activityPayment.money"]
            }
        },
        collectActivityPayment: {
            url: "collectActivityPayment.do",
            type: "update",
            tranargs: {
                args: ["activityReceipt.cash", "activityReceipt.bank", "activityReceipt.coupon"]
            }
        },
        // deleteActivityPaymentId: {url: "deleteActivityPaymentId.do"},
        countActivityPayment: {
            url: "countActivityPayment.do"
        },
        queryActivityReceiptByArid: {
            url: "queryActivityReceiptByArid.do",
            type: "query",
            tranargs: [{
                result: "activityReceipt",
                args: ["cash", "bank", "coupon"]
            }]
        },

        queryPaymentFunction: {
            url: "queryPaymentFunction.do"
        },
        pagePaymentFunction: {
            url: "pagePaymentFunction.do"
        },
        addPaymentFunction: {
            url: "addPaymentFunction.do"
        },
        updatePaymentFunction: {
            url: "updatePaymentFunction.do"
        },
        deletePaymentFunction: {
            url: "deletePaymentFunction.do"
        },

        pageWallet: {
            url: "pageWallet.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance", "amount"]
            }]
        },
        queryWallet: {
            url: "queryWallet.do",
            type: "query",
            tranargs: [{
                result: "wallet",
                args: ["balance", "amount"]
            }]
        },
        applyWallet: {
            url: "applyWallet.do"
        },
        bindWallet: {
            url: "bindWallet.do"
        },
        updateWallet: {
            url: "updateWallet.do"
        },
        confirmWallet: {
            url: "confirmWallet.do"
        },
        freezeWallet: {
            url: "freezeWallet.do"
        },
        unfreezeWallet: {
            url: "unfreezeWallet.do"
        },
        consumeWallet: {
            url: "consumeWallet.do",
            type: "update",
            tranargs: {
                args: ["wallet.amount"]
            }
        },
        rechargeWallet: {
            url: "rechargeWallet.do",
            type: "update",
            tranargs: {
                args: ["wallet.amount"]
            }
        },
        withdrawWallet: {
            url: "withdrawWallet.do",
            type: "update",
            tranargs: {
                args: ["wallet.amount"]
            }
        },
        consentWallet: {
            url: "consentWallet.do"
        },
        transferWallet: {
            url: "transferWallet.do",
            type: "update",
            tranargs: {
                args: ["wallet.amount"]
            }
        },
        approveWallet: {
            url: "approveWallet.do"
        },

        queryWalletard: {
            url: "queryWalletard.do"
        },
        bindWalletard: {
            url: "bindWalletard.do"
        },
        confirmWalletard: {
            url: "confirmWalletard.do"
        },
        unbindWalletard: {
            url: "unbindWalletard.do"
        },
        deleteWalletard: {
            url: "deleteWalletard.do"
        },

        pageWalletran: {
            url: "pageWalletran.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["amount"]
            }]
        },
        queryWalletran: {
            url: "queryWalletran.do",
            type: "query",
            tranargs: [{
                result: "walletrans",
                args: ["amount"]
            }]
        },

        queryWalletres: {
            url: "queryWalletres.do"
        },
        addWalletres: {
            url: "addWalletres.do"
        },
        deleteWalletres: {
            url: "deleteWalletres.do"
        },

        pagePaymentContract: {
            url: "pagePaymentContract.do"
        },
        pollingPaymentContract: {
            url: "pollingPaymentContract.do"
        },
        queryPaymentContract: {
            url: "queryPaymentContract.do"
        },
        sendPaymentContractForAuth: {
            url: "sendPaymentContractForAuth.do"
        },
        sendPaymentContract: {
            url: "sendPaymentContract.do"
        },
        redirectPaymentContract: {
            url: "redirectPaymentContract.do"
        },
        viewPaymentContract: {
            url: "viewPaymentContract.do"
        },
        signPaymentContractForCompany: {
            url: "signPaymentContractForCompany.do"
        },
        signPaymentContractForCustomer: {
            url: "signPaymentContractForCustomer.do"
        },
        addPaymentContract: {
            url: "addPaymentContract.do"
        },
        affixPaymentContract: {
            url: "affixPaymentContract.do"
        },
        expirePaymentContract: {
            url: "expirePaymentContract.do"
        },
        filingPaymentContract: {
            url: "filingPaymentContract.do"
        },

        pageKingdeeRecord: {
            url: "pageKingdeeRecord.do"
        },
        addKingdeeRecord: {
            url: "addKingdeeRecord.do"
        },

        pageStatement: {
            url: "pageStatement.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["price", "fee", "rate"]
            }]
        },

        pageOalesPayment: {
            url: "pageOalesPayment.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["referMoney"]
            }, {
                result: "paging-data-oalesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "paging-data-oales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        queryOalesPaymentByOrderId: {
            url: "queryOalesPaymentByOrderId.do",
            type: "query",
            tranargs: [{
                result: "oalesPayments",
                args: ["referMoney"]
            }, {
                result: "oalesPayments-oalesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "oalesPayments-oales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        queryOalesPaymentByOid: {
            url: "queryOalesPaymentByOid.do",
            type: "query",
            tranargs: [{
                result: "oalesPayments",
                args: ["referMoney"]
            }, {
                result: "oalesPayments-oalesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "oalesPayments-oales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        queryOalesReceiptByOrId: {
            url: "queryOalesReceiptByOrId.do",
            type: "query",
            tranargs: [{
                result: "oalesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }]
        },
        queryOalesPaymentForNotInitByOrid: {
            url: "queryOalesPaymentForNotInitByOrid.do",
            type: "query",
            tranargs: [{
                result: "oalesPayments",
                args: ["referMoney"]
            }, {
                result: "oalesPayments-oalesReceipt",
                args: ["realMoney", "cash", "bank", "checkv", "installment", "accounts", "advance", "coupon"]
            }, {
                result: "oalesPayments-oales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        addOalesPayment: {
            url: "addOalesPayment.do",
            type: "update",
            tranargs: {
                args: ["oalesPayments.referMoney"],
                query: [{
                    result: "oalesPayments",
                    args: ["referMoney"]
                }]
            }
        },
        cancelOalesPayment: {
            url: "cancelOalesPayment.do"
        },
        collectOalesPayment: {
            url: "collectOalesPayment.do",
            type: "update",
            tranargs: {
                args: ["oalesReceipt.realMoney", "oalesReceipt.cash", "oalesReceipt.bank", "oalesReceipt.checkv", "oalesReceipt.advance", "oalesReceipt.coupon"]
            }
        },
        refundOalesPayment: {
            url: "refundOalesPayment.do",
            type: "update",
            tranargs: {
                args: ["oalesReceipt.realMoney", "oalesReceipt.cash", "oalesReceipt.bank", "oalesReceipt.checkv", "oalesReceipt.advance", "oalesReceipt.coupon"]
            }
        },
        updateOalesPayment: {
            url: "updateOalesPayment.do",
            type: "update",
            tranargs: {
                args: ["oalesReceipt.realMoney", "oalesReceipt.cash", "oalesReceipt.bank", "oalesReceipt.checkv", "oalesReceipt.advance", "oalesReceipt.coupon"]
            }
        },
        confirmOalesPayment: {
            url: "confirmOalesPayment.do"
        },
        alipay: {
            url: "alipay.do",
            type: "update",
            tranargs: {
                args: ["wxpay.paymentMoney"]
            }
        },
        updateKey: {
            url: "updateKey.do"
        }
    }
});

$.extend(tools, {
    advance: {
        info: function(content, orderId) {

            com.post(api.payment.queryAdvancePaymentByOrderId, {
                "advancePayment.decoration.orderId": orderId
            }, function(res) {

                com.showTip(content, "合同预付款:" + res.balanceAdvance + "<br\>主材预付款:" + res.materialAdvance, "bottom");
            });
        }
    }
});
;

/* ===== js/api/personel.js ===== */
$.extend(api.index, {
    userIndex: {
        url: "/views/personnel/user.html"
    },
    user4condition: {
        url: "/views/personnel/user4condition.html"
    },
    userViewIndex: {
        url: "/views/personnel/user4view.html"
    },
    userEditIndex: {
        url: '/views/personnel/user2edit.html'
    },
    userEdit: {
        url: "/views/personnel/userEdit.html"
    },
    userDetail: {
        url: "/views/personnel/userDetail.html"
    },
    userContractIndex: {
        url: "/views/personnel/userContract.html"
    },
    userContract4create: {
        url: "/views/personnel/userContract4create.html"
    },
    userExperienceIndex: {
        url: "/views/personnel/userExperience.html"
    },
    userPrint: {
        url: "/views/personnel/userPrint.html"
    },
    userOutputIndex: {
        url: "/views/personnel/user2export.html"
    },
    department4condition: {
        url: "/views/personnel/department4condition.html"
    },
    dutment: {
        url: "/views/personnel/dutment.html"
    },
    selectRecruitment: {
        url: "/views/personnel/selectRecruitment.html"
    },
    updateRecruitment: {
        url: "/views/personnel/updateRecruitment.html"
    },
    recruitmentEducation: {
        url: "/views/personnel/recruitmentEducation.html"
    },
    recruitmentOperation: {
        url: "/views/personnel/recruitmentOperation.html"
    },
    userContract: {
        url: "/views/personnel/userContract.html"
    },
    userEducation: {
        url: "/views/personnel/userEducation.html"
    },
    userOperation: {
        url: "/views/personnel/userOperation.html"
    },
    userExperience: {
        url: "/views/personnel/userExperience.html"
    },
    macontrol: {
        url: "/views/personnel/macontrol.html"
    },
    supplierContract4create: {
        url: "/views/personnel/supplierContract4create.html"
    },
    supplierContractBrand: {
        url: "/views/personnel/supplierContractBrand.html"
    },
    supplierContractService: {
        url: "/views/personnel/supplierContractService.html"
    },
    supplier4partner: {
        url: "/views/personnel/supplier4partner.html"
    },
    supplierContractGoods: {
        url: "/views/personnel/supplierContractGoods.html"
    },
    supplierSignet: {
        url: "/views/data/supplierSignet.html"
    },
    userPartnerIndex: {
        url: '/views/personnel/userPartner.html'
    },
    supplierContractBrand4detailIndex: {
        url: '/views/personnel/supplierContractBrand4detail.html'
    },
    departmentPartnerIndex: {
        url: '/views/personnel/departmentPartner.html'
    },

});

$.extend(api, {
    personel: {
        pageUser: {
            url: "pageUser.do",
            demo: true
        },
        pageUserInfo: {
            url: "pageUserInfo.do"
        },
        queryUserByLoginId: {
            url: "queryUserByLoginId.do"
        },
        pageUserByMid: {
            url: "pageUserByMid.do"
        },
        queryUserByUserId: {
            url: "queryUserByUserId.do",
            demo: true
        },
        queryUserInfoByUserId: {
            url: "queryUserInfoByUserId.do"
        },
        queryUserForSelfByUserId: {
            url: "queryUserForSelfByUserId.do",
            demo: true,
            server: "communion"
        },
        queryUserByOldUserId: {
            url: "queryUserByOldUserId.do"
        },
        queryUserByPinyin: {
            url: "queryUserByPinyin.do"
        },
        queryUserByUids: {
            url: "queryUserByUids.do"
        },
        queryUserPrefer: {
            url: "queryUserPrefer.do",
            server: "communion"
        },
        queryUserPrefers: {
            url: "queryUserPrefers.do",
            server: "communion"
        },
        addUser: {
            url: "addUser.do",
            server: "communion"
        },
        updateUserForBaseInfo: {
            url: "updateUserForBaseInfo.do",
            server: "communion"
        },
        updateUser: {
            url: "updateUser.do",
            server: "communion"
        },
        updateUserForProfile: {
            url: "updateUserForProfile.do",
            server: "communion"
        },

        updateUserForAdvance: {
            url: "updateUserForAdvance.do",
            server: "communion"
        },
        updateUserForPhoto: {
            url: "updateUserForPhoto.do",
            server: "communion"
        },
        updateUserPrefer: {
            url: "updateUserPrefer.do",
            server: "communion"
        },
        quitUser: {
            url: "quitUser.do",
            server: "communion"
        },
        tranUser: {
            url: "tranUser.do",
            server: "communion"
        },
        resetPassword: {
            url: "resetPassword.do",
            server: "communion"
        },
        changePassword: {
            url: "changePassword.do",
            server: "communion"
        },
        defaultPassword: {
            url: "defaultPassword.do",
            server: "communion"
        },
        deleteUserByIds: {
            url: "deleteUserByIds.do",
            server: "communion"
        },

        queryUserPartner: {
            url: "queryUserPartner.do",
        },
        addUserPartner: {
            url: "addUserPartner.do",
            server: "communion"
        },
        deleteUserPartner: {
            url: "deleteUserPartner.do",
            server: "communion"
        },

        queryDepartmentPartner: {
            url: "queryDepartmentPartner.do",
        },
        addDepartmentPartner: {
            url: "addDepartmentPartner.do",
            server: "communion"
        },
        deleteDepartmentPartner: {
            url: "deleteDepartmentPartner.do",
            server: "communion"
        },
        deleteSupplierContractGoods: {
            url: "deleteSupplierContractGoods.do"
        },
        pageUserContractByUserId: {
            url: "pageUserContractByUserId.do"
        },
        addUserContract: {
            url: "addUserContract.do",
            server: "communion"
        },
        updateUserContract: {
            url: "updateUserContract.do",
            server: "communion"
        },
        deleteUserContract: {
            url: "deleteUserContract.do",
            server: "communion"
        },
        queryUserContract: {
            url: "queryUserContract.do"
        },

        querySupplierContract: {
            url: "querySupplierContract.do"
        },
        querySupplierContractById: {
            url: "querySupplierContractById.do"
        },
        viewSupplierContract: {
            url: "viewSupplierContract.do"
        },
        signSupplierContractForCompany: {
            url: "signSupplierContractForCompany.do",
            server: "communion",
        },
        signSupplierContractForSupplier: {
            url: "signSupplierContractForSupplier.do",
            server: "communion",
        },
        affixSupplierContract: {
            url: "affixSupplierContract.do",
            server: "communion",
        },
        expireSupplierContract: {
            url: "expireSupplierContract.do",
            server: "communion",
        },
        filingSupplierContract: {
            url: "filingSupplierContract.do",
            server: "communion",
        },
        addSupplierContract: {
            url: "addSupplierContract.do",
            server: "communion",
        },
        makeSupplierContract: {
            url: "makeSupplierContract.do",
            server: "communion",
        },
        updateSupplierContract: {
            url: "updateSupplierContract.do",
            server: "communion",
        },
        deleteSupplierContract: {
            url: "deleteSupplierContract.do",
            server: "communion",
        },

        pageSupplierContractBrand: {
            url: "pageSupplierContractBrand.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["cvalue", "breakpay"]
            }, {
                result: "paging-data-supplierContractCategorys",
                args: ["cvalue", "breakpay"]
            }]
        },
        querySupplierContractBrand: {
            url: "querySupplierContractBrand.do",
            type: "query",
            tranargs: [{
                result: "supplierContractBrand",
                args: ["cvalue", "breakpay"]
            }]
        },
        addSupplierContractBrand: {
            url: "addSupplierContractBrand.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["supplierContractBrand.cvalue", "supplierContractBrand.breakpay"]
            }
        },
        updateSupplierContractBrand: {
            url: "updateSupplierContractBrand.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["supplierContractBrand.cvalue", "supplierContractBrand.breakpay"]
            }
        },
        deleteSupplierContractBrand: {
            url: "deleteSupplierContractBrand.do",
            server: "communion"
        },

        querySupplierContractServiceBySid: {
            url: "querySupplierContractServiceBySid.do",
        },
        addSupplierContractService: {
            url: "addSupplierContractService.do",
            server: "communion"
        },
        deleteSupplierContractService: {
            url: "deleteSupplierContractService.do",
            server: "communion"
        },

        querySupplierContractProduct: {
            url: "querySupplierContractProduct.do",
            type: "query",
            tranargs: [{
                result: "supplierContractProducts",
                args: ["cvalue", "breakpay"]
            }]
        },
        querySupplierContractProductByScid: {
            url: "querySupplierContractProductByScid.do",
            type: "query",
            tranargs: [{
                result: "supplierContractProducts",
                args: ["cvalue", "breakpay"]
            }]
        },
        addSupplierContractProduct: {
            url: "addSupplierContractProduct.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["supplierContractProduct.cvalue", "supplierContractProduct.breakpay"]
            }
        },
        deleteSupplierContractProduct: {
            url: "deleteSupplierContractProduct.do",
            server: "communion"
        },

        querySupplierContractCategory: {
            url: "querySupplierContractCategory.do",
            type: "query",
            tranargs: [{
                result: "supplierContractCategorys",
                args: ["cvalue", "breakpay"]
            }]
        },
        addSupplierContractCategory: {
            url: "addSupplierContractCategory.do",
            server: "communion",
            type: "update",
            tranargs: {
                args: ["supplierContractCategory.cvalue", "supplierContractCategory.breakpay"]
            }
        },
        deleteSupplierContractCategory: {
            url: "deleteSupplierContractCategory.do",
            server: "communion"
        },

        pageSupplierContractGoods: {
            url: "pageSupplierContractGoods.do"
        },
        querySupplierContractGoods: {
            url: "querySupplierContractGoods.do"
        },
        addSupplierContractGoods: {
            url: "addSupplierContractGoods.do",
            server: "communion"
        },
        addSupplierContractGoods: {
            url: "addSupplierContractGoods.do",
            server: "communion"
        },

        queryUserEducation: {
            url: "queryUserEducation.do"
        },
        addUserEducation: {
            url: "addUserEducation.do",
            server: "communion"
        },
        updateUserEducation: {
            url: "updateUserEducation.do",
            server: "communion"
        },
        deleteUserEducation: {
            url: "deleteUserEducation.do",
            server: "communion"
        },

        queryUserLabelByUid: {
            url: "queryUserLabelByUid.do"
        },
        queryUserOperation: {
            url: "queryUserOperation.do"
        },
        addUserOperation: {
            url: "addUserOperation.do",
            server: "communion"
        },
        updateUserOperation: {
            url: "updateUserOperation.do",
            server: "communion"
        },
        deleteUserOperation: {
            url: "deleteUserOperation.do",
            server: "communion"
        },

        queryUserExperienceByUid: {
            url: "queryUserExperienceByUid.do"
        },

        pageUserSalary: {
            url: "pageUserSalary.do"
        },
        pageUserSalaryByUserId: {
            url: "pageUserSalaryByUserId.do"
        },
        addUserSalary: {
            url: "addUserSalary.do"
        },
        updateUserSalary: {
            url: "updateUserSalary.do"
        },
        deleteUserSalary: {
            url: "deleteUserSalary.do"
        },

        queryUserCompany: {
            url: "queryUserCompany.do"
        },
        queryUserCompanyForSelf: {
            url: "queryUserCompanyForSelf.do"
        },
        updateUserCompany: {
            url: "updateUserCompany.do",
            server: "communion"
        },

        queryUserDepartment: {
            url: "queryUserDepartment.do"
        },
        updateUserDepartment: {
            url: "updateUserDepartment.do"
        },

        PageUserRequire: {
            url: "pageUserRequire.do"
        },
        addUserRequire: {
            url: "addUserRequire.do",
            server: "communion"
        },
        approveUserRequire: {
            url: "approveUserRequire.do",
            server: "communion"
        },
        finishUserRequire: {
            url: "finishUserRequire.do",
            server: "communion"
        },
        refuseUserRequire: {
            url: "refuseUserRequire.do",
            server: "communion"
        },

        pagePerformance: {
            url: "pagePerformance.do"
        },
        addPreformance: {
            url: "addPreformance.do",
            server: "communion"
        },

        pageSupplier: {
            url: "pageSupplier.do"
        },
        querySupplierByPinyin: {
            url: "querySupplierByPinyin.do"
        },
        addSupplier: {
            url: "addSupplier.do",
            server: "communion"
        },
        updateSupplier: {
            url: "updateSupplier.do",
            server: "communion"
        },

        pageInstorer: {
            url: "pageInstorer.do"
        },
        queryInstorerByPinyin: {
            url: "queryInstorerByPinyin.do"
        },
        addInstorer: {
            url: "addInstorer.do",
            server: "communion"
        },
        updateInstorer: {
            url: "updateInstorer.do",
            server: "communion"
        },

        pageWorker: {
            url: "pageWorker.do"
        },
        addWorker: {
            url: "addWorker.do",
            server: "communion"
        },
        updateWorker: {
            url: "updateWorker.do",
            server: "communion"
        },

        queryMacontrol: {
            url: "queryMacontrol.do"
        },
        checkMacontrol: {
            url: "checkMacontrol.do",
            server: "communion"
        },
        addMacontrol: {
            url: "addMacontrol.do",
            server: "communion"
        },
        deleteMacontrol: {
            url: "deleteMacontrol.do",
            server: "communion"
        },
        queryAttendance: {
            url: "queryAttendance.do"
        },
        reportAttendance: {
            url: "reportAttendance.do"
        },

        queryDutmentByDeid: {
            url: "queryDutmentByDeid.do"
        },
        queryDutmentByDuid: {
            url: "queryDutmentByDuid.do"
        },
        addDutment: {
            url: "addDutment.do",
            server: "communion"
        },
        updateDutment: {
            url: "updateDutment.do",
            server: "communion"
        },
        deleteDutment: {
            url: "deleteDutment.do",
            server: "communion"
        },
        updateUserExperience: {
            url: "updateUserExperience.do",
            server: "communion"
        },

        pageAvenger: {
            url: "pageAvenger.do"
        },
        queryAvengerByPinyin: {
            url: "queryAvengerByPinyin.do"
        },

        pageMerchant: {
            url: "pageMerchant.do"
        },
        queryMerchantByPinyin: {
            url: "queryMerchantByPinyin.do"
        },

        pageRecruitment: {
            url: "pageRecruitment.do"
        },
        addRecruitment: {
            url: "addRecruitment.do"
        },
        queryRecruitmentByRid: {
            url: "queryRecruitmentByRid.do"
        },
        checkRecruitment: {
            url: "checkRecruitment.do"
        },
        updateRecruitment: {
            url: "updateRecruitment.do"
        },
        updateRecruitmentForStatus: {
            url: "updateRecruitmentForStatus.do"
        },
        entryRecruitment: {
            url: "entryRecruitment.do"
        },
        cancelRecruitment: {
            url: "cancelRecruitment.do"
        },

        addRecruitmentEducation: {
            url: "addRecruitmentEducation.do"
        },
        queryRecruitmentEducation: {
            url: "queryRecruitmentEducation.do"
        },
        updateRecruitmentEducation: {
            url: "updateRecruitmentEducation.do"
        },
        deleteRecruitmentEducation: {
            url: "deleteRecruitmentEducation.do"
        },

        addRecruitmentOperation: {
            url: "addRecruitmentOperation.do"
        },
        queryRecruitmentOperation: {
            url: "queryRecruitmentOperation.do"
        },
        updateRecruitmentOperation: {
            url: "updateRecruitmentOperation.do"
        },
        deleteRecruitmentOperation: {
            url: "deleteRecruitmentOperation.do"
        },

        queryUserRole: {
            url: "queryUserRole.do"
        },
        updateUserRole: {
            url: "updateUserRole.do",
            server: "communion"
        },

        registUser: {
            url: "registUser.do",
            server: "communion"
        },
        resetUser: {
            url: "resetUser.do",
            server: "communion"
        },
        authUser: {
            url: "authUser.do",
            server: "communion"
        },
        confirmUser: {
            url: "confirmUser.do",
            server: "communion"
        },
        signateUser: {
            url: "signateUser.do",
            server: "communion"
        },

        sendUserContractForAuth: {
            url: "sendUserContractForAuth.do"
        },
        sendUserContract: {
            url: "sendUserContract.do"
        },
        redirectUserContract: {
            url: "redirectUserContract.do"
        },
        viewUserContract: {
            url: "viewUserContract.do"
        },
        signUserContractForCompany: {
            url: "signUserContractForCompany.do",
            server: "communion"
        },
        signUserContractForUser: {
            url: "signUserContractForUser.do",
            server: "communion"
        },
        affixUserContract: {
            url: "affixUserContract.do",
            server: "communion"
        },
        expireUserContract: {
            url: "expireUserContract.do",
            server: "communion"
        },
        filingUserContract: {
            url: "filingUserContract.do",
            server: "communion"
        },
        queryUserFunction: {
            url: "queryUserFunction.do"
        },

    }
});

$.extend(tools, {
    personel: {
        info: function(content, userId) {

            com.post(api.personel.queryUserByUserId, {
                "user.userId": userId
            }, function(res) {

                var user = res.user;

                com.showTip(content, "编号:" + user.userId + "<br\>姓名:" + user.currentName + "<br\>部门:" + user.dept.name, "bottom");
            });
        }
    }
});
;

/* ===== js/api/quotation.js ===== */
$.extend(api.index, {
    functionAreaIndex: {
        url: "/views/quotation/functionArea.html"
    },
    quotationAssignConfigIndex: {
        url: "/views/quotation/quotationAssignConfig.html"
    },
    quotationItemIndex: {
        url: "/views/quotation/quotationItem.html"
    },
    quotationVersionIndex: {
        url: "/views/quotation/quotationVersion.html"
    },
    systemDefineItemIndex: {
        url: "/views/quotation/systemDefineItem.html"
    },

    quotationIndex: {
        url: "/views/quotation/quotationIndex.html"
    },
    quotationDetailIndex: {
        url: "/views/quotation/quotationDetail.html"
    },
    quotationPartIndex: {
        url: "/views/quotation/quotationPart.html"
    },
    auotationPartIndex: {
        url: "/views/quotation/auotationPart.html"
    },
    quotationWholeIndex: {
        url: "/views/quotation/quotationWhole.html"
    },
    quotationOutputIndex: {
        url: "/views/quotation/quotationOutput.html"
    },
    normriceItemIndex: {
        url: "/views/quotation/normriceItem.html"
    },
    normChangeRecordIndex: {
        url: "/views/quotation/normtionChangeRecord.html"
    },

    ruotationIndex: {
        url: "/views/quotation/ruotationIndex.html"
    },
    ruotationPartIndex: {
        url: "/views/quotation/ruotationPart.html"
    },

    addReduceIndex: {
        url: "/views/quotation/addReduceIndex.html"
    },
    addReducePartIndex: {
        url: "/views/quotation/addReducePart.html"
    },
    addReduceOutputIndex: {
        url: "/views/quotation/addReduceOutput.html"
    },

    extensionIndex: {
        url: "/views/quotation/extensionIndex.html"
    },
    extensionPartIndex: {
        url: "/views/quotation/extensionPart.html"
    },

    quotetionIndex: {
        url: "/views/quotation/quotetionIndex.html"
    },
    quotetionPartIndex: {
        url: "/views/quotation/quotetionPart.html"
    },
    quotetionCompareIndex: {
        url: "/views/quotation/quotetionCompare.html"
    },

    selectionIndex: {
        url: "/views/quotation/selectionIndex.html"
    },
    selectionPartIndex: {
        url: "/views/quotation/selectionPart.html"
    },
    selectionItemIndex: {
        url: "/views/quotation/selectionItem.html"
    },
    selectionOutputIndex: {
        url: "/views/quotation/selectionOutput.html"
    },

    protationIndex: {
        url: "/views/quotation/protationIndex.html"
    },
    protationPart: {
        url: "/views/quotation/protationPart.html"
    },
    protationOutputIndex: {
        url: "/views/quotation/protationOutput.html"
    },

    normIndex: {
        url: "/views/quotation/normtionIndex.html"
    },
    normPart: {
        url: "/views/quotation/normtionPart.html"
    },
    normSplit: {
        url: "/views/quotation/normtionSplit.html"
    },

    qeasure4detailIndex: {
        url: "/views/quotation/qeasure4detail.html"
    },

    // 预算分配管理相关页面
    quotationAssignUserRuleIndex: {
        url: "/views/quotation/quotationAssignUserRule.html"
    },
    quotationAssignUserRuleItemIndex: {
        url: "/views/quotation/quotationAssignUserRuleItem.html"
    },

    quotationAssignRequestIndex: {
        url: "/views/quotation/quotationAssignRequest.html"
    },
    quotationAssignRequestSelfIndex: {
        url: "/views/quotation/quotationAssignRequest.html?mode=self"
    },
    quotationAssignRequestBudgetIndex: {
        url: "/views/quotation/quotationAssignRequest.html?type=budget"
    },
    quotationAssignRequestDesignIndex: {
        url: "/views/quotation/quotationAssignRequest.html?type=design"
    },
    quotationAssignConfigIndex: {
        url: "/views/quotation/quotationAssignConfig.html"
    },
    quotationAssignRecordIndex: {
        url: "/views/quotation/quotationAssignRecord.html"
    },

    quotationProfileIndex: {
        url: "/views/quotation/quotationProfile.html"
    },
    quotationProfile4detailIndex: {
        url: "/views/quotation/quotationProfile4detail.html"
    },
    quotationAssignTalkIndex: {
        url: "/views/quotation/quotationAssignTalk.html"
    }
});

$.extend(api, {
    quotation: {

        queryQuotationClassification: {
            url: "queryQuotationClassification.do",
            demo: true
        },
        queryQuotationBigCategory: {
            url: "queryQuotationBigCategory.do",
            demo: true
        },
        queryQuotationSmallCategory: {
            url: "queryQuotationSmallCategory.do",
            demo: true
        },
        queryQuotationType: {
            url: "queryQuotationType.do",
            demo: true
        },
        queryQuotationFunction: {
            url: "queryQuotationFunction.do"
        },
        pageQuotationFunction: {
            url: "pageQuotationFunction.do"
        },
        addQuotationFunction: {
            url: "addQuotationFunction.do"
        },
        updateQuotationFunction: {
            url: "updateQuotationFunction.do"
        },
        deleteQuotationFunction: {
            url: "deleteQuotationFunction.do"
        },

        pageQuotationVersion: {
            url: "pageQuotationVersion.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["trafficRate", "manageRate", "taxRate"]
            }]
        },
        queryQuotationVersion: {
            url: "queryQuotationVersion.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "quotationVersions",
                args: ["trafficRate", "manageRate", "taxRate"]
            }]
        },
        queryQuotationVersionByVersionId: {
            url: "queryQuotationVersionByVersionId.do",
            type: "query",
            tranargs: [{
                result: "quotationVersion",
                args: ["trafficRate", "manageRate", "taxRate"]
            }]
        },
        addQuotationVersion: {
            url: "addQuotationVersion.do",
            type: "update",
            tranargs: {
                args: ["quotationVersion.trafficRate", "quotationVersion.manageRate", "quotationVersion.taxRate"]
            }
        },
        updateQuotationVersion: {
            url: "updateQuotationVersion.do",
            type: "update",
            tranargs: {
                args: ["quotationVersion.trafficRate", "quotationVersion.manageRate", "quotationVersion.taxRate"]
            }
        },
        updateQuotationForStatus: {
            url: "updateQuotationForStatus.do"
        },
        updateQuotationForTime: {
            url: "updateQuotationForTime.do"
        },
        updateQuotationVersionForDefault: {
            url: "updateQuotationVersionForDefault.do"
        },
        updateQuotationVersionForStatus: {
            url: "updateQuotationVersionForStatus.do"
        },

        pageFunctionArea: {
            url: "pageFunctionArea.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total"]
            }]
        },
        queryFunctionAreaByIdAVersionId: {
            url: "queryFunctionAreaByIdAVersionId.do",
            type: "query",
            tranargs: [{
                result: "functionArea",
                args: ["total"]
            }]
        },
        queryFunctionAreaByVersionId: {
            url: "queryFunctionAreaByVersionId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "functionArea",
                args: ["total"]
            }]
        },
        addFunctionArea: {
            url: "addFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["functionArea.total"]
            }
        },
        updateFunctionArea: {
            url: "updateFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["functionArea.total"]
            }
        },
        updateFunctionAreaForStatus: {
            url: "updateFunctionAreaForStatus.do"
        },
        deleteFunctionArea: {
            url: "deleteFunctionArea.do"
        },

        pageFunctionAreaType: {
            url: "pageFunctionAreaType.do",
            type: "query"
        },
        queryFunctionAreaType: {
            url: "queryFunctionAreaType.do",
            type: "query"
        },
        addFunctionAreaType: {
            url: "addFunctionAreaType.do",
            type: "update"
        },
        updateFunctionAreaType: {
            url: "updateFunctionAreaType.do",
            type: "update"
        },
        updateFunctionAreaTypeForStatus: {
            url: "updateFunctionAreaTypeForStatus.do"
        },
        deleteFunctionAreaType: {
            url: "deleteFunctionAreaType.do"
        },

        queryFunctionAreaCategoryByFaid: {
            url: "queryFunctionAreaCategoryByFaid.do",
            type: "query"
        },
        queryFunctionAreaCategoryForQuotation: {
            url: "queryFunctionAreaCategoryForQuotation.do",
            type: "query"
        },
        queryFunctionAreaFormatByFacids: {
            url: "queryFunctionAreaFormatByFacids.do",
            type: "query"
        },
        addFunctionAreaCategory: {
            url: "addFunctionAreaCategory.do",
            type: "update"
        },
        deleteFunctionAreaCategory: {
            url: "deleteFunctionAreaCategory.do",
            type: "update"
        },
        addFunctionAreaFormat: {
            url: "addFunctionAreaFormat.do",
            type: "update"
        },
        updateFunctionAreaFormat: {
            url: "updateFunctionAreaFormat.do",
            type: "update"
        },
        deleteFunctionAreaFormat: {
            url: "deleteFunctionAreaFormat.do",
            type: "update"
        },

        queryFunctionAreaOtem: {
            url: "queryFunctionAreaOtem.do"
        },
        makeFunctionAreaOtem: {
            url: "makeFunctionAreaOtem.do"
        },

        pageQuotationCtem: {
            url: "pageQuotationCtem.do"
        },

        queryQuotationCtem: {
            url: "queryQuotationCtem.do"
        },

        addQuotationCtem: {
            url: "addQuotationCtem.do"
        },

        updateQuotationCtem: {
            url: "updateQuotationCtem.do"
        },

        updateQuotationCtemForStatus: {
            url: "updateQuotationCtemForStatus.do"
        },

        queryQuotationFormat: {
            url: "queryQuotationFormat.do",
            type: "query",
            tranargs: [{
                result: "quotationFormats",
                args: ["price", "addPrice", "subPrice", "achePrice"]
            }]
        },

        queryQuotationFormatByQcid: {
            url: "queryQuotationFormatByQcid.do",
            type: "query",
            tranargs: [{
                result: "quotationFormats",
                args: ["price", "addPrice", "subPrice", "achePrice"]
            }]
        },
        addQuotationFormat: {
            url: "addQuotationFormat.do",
            type: "update",
            tranargs: {
                args: ["quotationFormat.price", "quotationFormat.addPrice", "quotationFormat.subPrice", "quotationFormat.achePrice"]
            }
        },
        updateQuotationFormat: {
            url: "updateQuotationFormat.do",
            type: "update",
            tranargs: {
                args: ["quotationFormat.price", "quotationFormat.addPrice", "quotationFormat.subPrice", "quotationFormat.achePrice"]
            }
        },
        updateQuotationFormatForStatus: {
            url: "updateQuotationFormatForStatus.do",
            type: "update",
            tranargs: {
                args: ["quotationFormat.price"]
            }
        },
        deleteQuotationFormat: {
            url: "deleteQuotationFormat.do"
        },

        pageQuotationFormat: {
            url: "pageQuotationFormat.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["price", "addPrice", "subPrice", "achePrice"]
            }]
        },

        pageQuotationItem: {
            url: "pageQuotationItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }]
        },
        pageQuotationItemByVersionId: {
            url: "pageQuotationItemByVersionId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }]
        },
        pageQuotationItemForPrice: {
            url: "pageQuotationItemForPrice.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }]
        },
        queryQuotationItemByItemIdAVersionId: {
            url: "queryQuotationItemByItemIdAVersionId.do",
            type: "query",
            tranargs: [{
                result: "quotationItem",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }]
        },
        queryQuotationItemByQiid: {
            url: "queryQuotationItemByQiid.do",
            type: "query",
            tranargs: [{
                result: "quotationItem",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }]
        },
        queryQuotationItemForFormatByQiid: {
            url: "queryQuotationItemForFormatByQiid.do",
            type: "query",
            tranargs: [{
                result: "quotationItems",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }]
        },
        addQuotationItem: {
            url: "addQuotationItem.do",
            type: "update",
            tranargs: {
                args: ["quotationItem.addPrice", "quotationItem.unitPrice", "quotationItem.subPrice", "quotationItem.achePrice"]
            }
        },
        updateQuotationItem: {
            url: "updateQuotationItem.do",
            type: "update",
            tranargs: {
                args: ["quotationItem.addPrice", "quotationItem.unitPrice", "quotationItem.subPrice", "quotationItem.achePrice"]
            }
        },
        updateQuotationItemForStatus: {
            url: "updateQuotationItemForStatus.do"
        },
        updateQuotationItemForDiscount: {
            url: "updateQuotationItemForDiscount.do"
        },
        updateQuotationItemForImportant: {
            url: "updateQuotationItemForImportant.do"
        },
        updateQuotationItemForFormula: {
            url: "updateQuotationItemForFormula.do"
        },
        updateQuotationItemForCost: {
            url: "updateQuotationItemForCost.do",
            type: "update",
            tranargs: {
                args: ["quotationItem.cost", "quotationItem.achePrice"]
            }
        },
        updateQuotationItemForQfid: {
            url: "updateQuotationItemForQfid.do",
            type: "update"
        },

        queryQuotationRtemByQuotationId: {
            url: "queryQuotationRtemByQuotationId.do",
        },
        queryQuotationRtem: {
            url: "queryQuotationRtem.do",
            type: "query",
            tranargs: [{
                result: "quotationRtems-source",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }, {
                result: "quotationRtems-target",
                args: ["addPrice", "unitPrice", "subPrice", "cost", "achePrice"]
            }]
        },
        addQuotationRtem: {
            url: "addQuotationRtem.do",
        },
        deleteQuotationRtem: {
            url: "deleteQuotationRtem.do",
        },

        pageQuotationPrice: {
            url: "pageQuotationPrice.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["addPrice", "unitPrice", "subPrice"]
            }]
        },
        addQuotationPrice: {
            url: "addQuotationPrice.do",
            type: "update",
            tranargs: {
                args: ["quotationPrice.addPrice", "quotationPrice.unitPrice", "quotationPrice.subPrice"]
            }
        },
        updateQuotationPrice: {
            url: "updateQuotationPrice.do",
            type: "update",
            tranargs: {
                args: ["quotationPrice.addPrice", "quotationPrice.unitPrice", "quotationPrice.subPrice"]
            }
        },
        deleteQuotationPrice: {
            url: "deleteQuotationPrice.do"
        },

        queryQuotationPrefer: {
            url: "queryQuotationPrefer.do",
            type: "query",
            tranargs: [{
                result: "quotationPrefer",
                args: ["preferPrice", "managePrefer", "advancePrefer", "discount", "manageDiscount", "quotePrice", "quoteArea", "activityPrice", "activityProfit"]
            }]
        },
        updateQuotationPrefer: {
            url: "updateQuotationPrefer.do",
            type: "update",
            tranargs: {
                args: ["quotationPrefer.preferPrice", "quotationPrefer.managePrefer", "quotationPrefer.advancePrefer", "quotationPrefer.discount", "quotationPrefer.manageDiscount", "quotationPrefer.quotePrice", "quotationPrefer.quoteArea", "quotationPrefer.activityPrice", "quotationPrefer.activityProfit", "quotation.totalPrice", "quotation.taxPrice"]
            }
        },
        updateQuotationForInfo: {
            url: "updateQuotationForInfo.do",
        },

        pageQuotationLabel: {
            url: "pageQuotationLabel.do"
        },
        addQuotationLabel: {
            url: "addQuotationLabel.do"
        },
        updateQuotationLabel: {
            url: "updateQuotationLabel.do"
        },
        deleteQuotationLabel: {
            url: "deleteQuotationLabel.do"
        },

        pageQuotationRecord: {
            url: "pageQuotationRecord.do",
        },
        pageNormChangeRecord: {
            url: "pageNormChangeRecord.do",
            type: "query"
        },
        addQuotationRecord: {
            url: "addQuotationRecord.do",
        },

        queryFunctionAreaItemByFunctionAreaId: {
            url: "queryFunctionAreaItemByFunctionAreaId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "functionAreaItems-quotationItem",
                args: ["addPrice", "unitPrice", "subPrice", "achePrice"]
            }]
        },
        addFunctionAreaItem: {
            url: "addFunctionAreaItem.do"
        },
        deleteFunctionAreaItemByIds: {
            url: "deleteFunctionAreaItemByIds.do"
        },
        updateFunctionAreaItem: {
            url: "updateFunctionAreaItem.do"
        },
        updateFunctionAreaItemForSort: {
            url: "updateFunctionAreaItemForSort.do"
        },
        pageSystemDefineItem: {
            url: "pageSystemDefineItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["addPrice", "unitPrice", "subPrice"]
            }]
        },
        pageSystemDefineItemForEnable: {
            url: "pageSystemDefineItemForEnable.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["addPrice", "unitPrice", "subPrice"]
            }]
        },
        querySystemDefineItemByItemId: {
            url: "querySystemDefineItemByItemId.do",
            type: "query",
            tranargs: [{
                result: "systemDefineItem",
                args: ["addPrice", "unitPrice", "subPrice"]
            }]
        },
        addSystemDefineItem: {
            url: "addSystemDefineItem.do",
            type: "update",
            tranargs: {
                args: ["systemDefineItem.addPrice", "systemDefineItem.unitPrice", "systemDefineItem.subPrice"]
            }
        },
        updateSystemDefineItem: {
            url: "updateSystemDefineItem.do",
            type: "update",
            tranargs: {
                args: ["systemDefineItem.addPrice", "systemDefineItem.unitPrice", "systemDefineItem.subPrice"]
            }
        },
        updateSystemDefineItemForStatus: {
            url: "updateSystemDefineItemForStatus.do"
        },
        updateSystemDefineItemForDiscount: {
            url: "updateSystemDefineItemForDiscount.do"
        },
        deleteSystemDefineItem: {
            url: "deleteSystemDefineItem.do"
        },

        pageQuotationBigCategory: {
            url: "pageQuotationBigCategory.do"
        },
        pageQuotationType: {
            url: "pageQuotationType.do"
        },
        pageQuotationSmallCategory: {
            url: "pageQuotationSmallCategory.do"
        },
        pageQuotationClassification: {
            url: "pageQuotationClassification.do"
        },

        pagePresignProduce: {
            url: "pagePresignProduce.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["quotePrice", "quoteArea", "unitPrice", "discount", "discountt", "manageRate", "manageDiscount", "manageDiscountt", "taxRate", "costPrice", "profitRate", "preferPrice", "mostPrice", "costRate", "mostRate", "activityPrice"]
            }]
        },
        queryPresignProduce: {
            url: "queryPresignProduce.do",
            type: "query",
            tranargs: [{
                result: "presignProduces",
                args: ["quotePrice", "quoteArea", "unitPrice", "discount", "discountt", "manageRate", "manageDiscount", "manageDiscountt", "taxRate", "costPrice", "profitRate", "preferPrice", "mostPrice", "costRate", "mostRate", "activityPrice"]
            }]
        },
        queryPresignProduceByPpid: {
            url: "queryPresignProduceByPpid.do",
            type: "query",
            tranargs: [{
                result: "presignProduce",
                args: ["quotePrice", "quoteArea", "unitPrice", "discount", "discountt", "manageRate", "manageDiscount", "manageDiscountt", "taxRate", "costPrice", "profitRate", "preferPrice", "mostPrice", "costRate", "mostRate", "activityPrice"]
            }]
        },
        addPresignProduce: {
            url: "addPresignProduce.do",
            type: "update",
            tranargs: {
                args: ["presignProduce.quotePrice", "presignProduce.quoteArea", "presignProduce.unitPrice", "presignProduce.discount", "presignProduce.discountt", "presignProduce.manageRate", "presignProduce.manageDiscount", "presignProduce.manageDiscountt", "presignProduce.taxRate", "presignProduce.costPrice", "presignProduce.profitRate", "presignProduce.preferPrice", "presignProduce.mostPrice", "presignProduce.costRate", "presignProduce.mostRate", "presignProduce.activityPrice"]
            }
        },
        updatePresignProduce: {
            url: "updatePresignProduce.do",
            type: "update",
            tranargs: {
                args: ["presignProduce.quotePrice", "presignProduce.quoteArea", "presignProduce.unitPrice", "presignProduce.discount", "presignProduce.discountt", "presignProduce.manageRate", "presignProduce.manageDiscount", "presignProduce.manageDiscountt", "presignProduce.taxRate", "presignProduce.costPrice", "presignProduce.profitRate", "presignProduce.preferPrice", "presignProduce.mostPrice", "presignProduce.costRate", "presignProduce.mostRate", "presignProduce.activityPrice"]
            }
        },
        updatePresignProduceForStatus: {
            url: "updatePresignProduceForStatus.do"
        },

        pagePresignItem: {
            url: "pagePresignItem.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["basicNum", "price", "cost", "addPrice", "subPrice", "achePrice"]
            }]
        },
        pagePresignItemByPpid: {
            url: "pagePresignItemByPpid.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["basicNum", "price", "cost", "addPrice", "subPrice", "achePrice"]
            }, {
                result: "paging-data-presignProduce",
                args: ["quotePrice", "quoteArea", "unitPrice", "discount", "discountt", "manageRate", "manageDiscount", "manageDiscountt", "costPrice", "profitRate", "preferPrice", "mostPrice", "costRate", "mostRate"]
            }]
        },
        queryPresignItemByPiid: {
            url: "queryPresignItemByPiid.do",
            type: "query",
            tranargs: [{
                result: "presignItem",
                args: ["basicNum", "price", "cost", "addPrice", "subPrice", "achePrice"]
            }]
        },
        addPresignItem: {
            url: "addPresignItem.do",
            type: "update",
            tranargs: {
                args: ["presignItem.basicNum", "presignItem.price", "presignItem.cost", "presignItem.addPrice", "presignItem.subPrice", "presignItem.achePrice"]
            }
        },
        updatePresignItem: {
            url: "updatePresignItem.do",
            type: "update",
            tranargs: {
                args: ["presignItem.basicNum", "presignItem.price", "presignItem.cost", "presignItem.addPrice", "presignItem.subPrice", "presignItem.achePrice"]
            }
        },
        updatePresignItemForStatus: {
            url: "updatePresignItemForStatus.do"
        },
        deletePresignItem: {
            url: "deletePresignItem.do"
        },

        pagePresignPrice: {
            url: "pagePresignPrice.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["upperArea", "lowerArea", "price", "costPrice", "mostPrice", "activityPrice"]
            }]
        },
        queryPresignPrice: {
            url: "queryPresignPrice.do",
            type: "update",
            tranargs: {
                args: ["presignPrice.upperArea", "presignPrice.lowerArea", "presignPrice.price", "presignPrice.costPrice", "presignPrice.mostPrice", "presignPrice.activityPrice"],
                query: [{
                    result: "presignPrice",
                    args: ["upperArea", "lowerArea", "price", "costPrice", "mostPrice", "activityPrice"]
                }]
            },
        },
        addPresignPrice: {
            url: "addPresignPrice.do",
            type: "update",
            tranargs: {
                args: ["presignPrice.upperArea", "presignPrice.lowerArea", "presignPrice.price", "presignPrice.costPrice", "presignPrice.mostPrice", "presignPrice.activityPrice"]
            }
        },
        updatePresignPrice: {
            url: "updatePresignPrice.do",
            type: "update",
            tranargs: {
                args: ["presignPrice.upperArea", "presignPrice.lowerArea", "presignPrice.price", "presignPrice.costPrice", "presignPrice.mostPrice", "presignPrice.activityPrice"]
            }
        },
        updatePresignPriceForStatus: {
            url: "updatePresignPriceForStatus.do"
        },
        deletePresignPrice: {
            url: "deletePresignPrice.do"
        },

        queryPresignCost: {
            url: "queryPresignCost.do",
            type: "query",
            tranargs: [{
                result: "presignCosts",
                args: ["toplimit", "lowlimit", "costPrice"]
            }]
        },
        addPresignCost: {
            url: "addPresignCost.do",
            type: "update",
            tranargs: {
                args: ["presignCost.toplimit", "presignCost.lowlimit", "presignCost.costPrice"]
            }
        },
        deletePresignCost: {
            url: "deletePresignCost.do"
        },

        pageProtation: {
            url: "pageProtation.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["quotePrice", "quoteArea", "preferPrice", "managePrice", "manageDiscount", "taxPrice", "costPrice", "mostPrice", "totalCost", "totalProfit", "costRate", "mostRate", "manageRate", "taxRate", "profitRate", "discount", "unitPrice", "basicPrice", "comdPrice", "commPrice", "adddPrice", "addmPrice", "subdPrice", "submPrice", "subcPrice", "accdPrice", "accmPrice", "totalPrice", "manageProfit", "advanceProfit", "activityPrice", "activityProfit"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryProtationByOrderId: {
            url: "queryProtationByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "protations",
                args: ["quotePrice", "quoteArea", "preferPrice", "managePrice", "manageDiscount", "taxPrice", "costPrice", "mostPrice", "totalCost", "totalProfit", "costRate", "mostRate", "manageRate", "taxRate", "profitRate", "discount", "unitPrice", "basicPrice", "comdPrice", "commPrice", "adddPrice", "addmPrice", "subdPrice", "submPrice", "subcPrice", "accdPrice", "accmPrice", "totalPrice", "manageProfit", "advanceProfit", "activityPrice", "activityProfit"]
            }]
        },
        queryProtationForDefaultByOrderId: {
            url: "queryProtationForDefaultByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "protation",
                args: ["quotePrice", "quoteArea", "preferPrice", "managePrice", "manageDiscount", "taxPrice", "costPrice", "mostPrice", "totalCost", "totalProfit", "costRate", "mostRate", "manageRate", "taxRate", "profitRate", "discount", "unitPrice", "basicPrice", "comdPrice", "commPrice", "adddPrice", "addmPrice", "subdPrice", "submPrice", "subcPrice", "accdPrice", "accmPrice", "totalPrice", "manageProfit", "advanceProfit", "activityPrice", "activityProfit"]
            }]
        },
        queryProtationByPid: {
            url: "queryProtationByPid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "protation",
                args: ["quotePrice", "quoteArea", "preferPrice", "managePrice", "manageDiscount", "taxPrice", "costPrice", "mostPrice", "totalCost", "totalProfit", "costRate", "mostRate", "manageRate", "taxRate", "profitRate", "discount", "unitPrice", "basicPrice", "comdPrice", "commPrice", "adddPrice", "addmPrice", "subdPrice", "submPrice", "subcPrice", "accdPrice", "accmPrice", "totalPrice", "manageProfit", "advanceProfit", "activityPrice", "activityProfit"]
            }]
        },
        addProtation: {
            url: "addProtation.do",
            type: "update",
            tranargs: {
                args: ["protation.quotePrice", "protation.quoteArea", "protation.preferPrice", "protation.managePrice", "protation.manageDiscount", "protation.taxPrice", "protation.costPrice", "protation.mostPrice", "protation.totalCost", "protation.totalProfit", "protation.costRate", "protation.mostRate", "protation.manageRate", "protation.taxRate", "protation.profitRate", "protation.discount", "protation.unitPrice", "protation.basicPrice", "protation.comdPrice", "protation.commPrice", "protation.adddPrice", "protation.addmPrice", "protation.subdPrice", "protation.submPrice", "protation.subcPrice", "protation.accdPrice", "protation.accmPrice", "protation.totalPrice", "protation.manageProfit", "protation.advanceProfit", "protation.activityPrice", "protation.activityProfit"],
                query: [{
                    result: "protation",
                    args: ["quotePrice", "quoteArea", "preferPrice", "managePrice", "manageDiscount", "taxPrice", "costPrice", "mostPrice", "totalCost", "totalProfit", "costRate", "mostRate", "manageRate", "taxRate", "profitRate", "discount", "unitPrice", "basicPrice", "comdPrice", "commPrice", "adddPrice", "addmPrice", "subdPrice", "submPrice", "subcPrice", "accdPrice", "accmPrice", "totalPrice", "manageProfit", "advanceProfit", "activityPrice", "activityProfit"]
                }]
            }
        },
        updateProtation: {
            url: "updateProtation.do",
            type: "update",
            tranargs: {
                args: ["protation.quotePrice", "protation.quoteArea", "protation.preferPrice", "protation.managePrice", "protation.manageDiscount", "protation.taxPrice", "protation.costPrice", "protation.mostPrice", "protation.totalCost", "protation.totalProfit", "protation.costRate", "protation.mostRate", "protation.manageRate", "protation.taxRate", "protation.profitRate", "protation.discount", "protation.unitPrice", "protation.basicPrice", "protation.comdPrice", "protation.commPrice", "protation.adddPrice", "protation.addmPrice", "protation.subdPrice", "protation.submPrice", "protation.subcPrice", "protation.accdPrice", "protation.accmPrice", "protation.totalPrice", "protation.manageProfit", "protation.advanceProfit", "activityPrice", "activityProfit"]
            }
        },
        updateProtationForProfit: {
            url: "updateProtationForProfit.do",
            type: "update",
            tranargs: {
                args: ["protation.quotePrice", "protation.quoteArea", "protation.preferPrice", "protation.managePrice", "protation.manageDiscount", "protation.taxPrice", "protation.costPrice", "protation.mostPrice", "protation.totalCost", "protation.totalProfit", "protation.costRate", "protation.mostRate", "protation.manageRate", "protation.taxRate", "protation.profitRate", "protation.discount", "protation.unitPrice", "protation.basicPrice", "protation.comdPrice", "protation.commPrice", "protation.adddPrice", "protation.addmPrice", "protation.subdPrice", "protation.submPrice", "protation.subcPrice", "protation.accdPrice", "protation.accmPrice", "protation.totalPrice", "protation.manageProfit", "protation.advanceProfit", "protation.activityPrice", "protation.activityProfit"]
            }
        },
        updateProtationForAdvance: {
            url: "updateProtationForAdvance.do",
            type: "update",
            tranargs: {
                args: ["protation.quotePrice", "protation.quoteArea", "protation.preferPrice", "protation.managePrice", "protation.manageDiscount", "protation.taxPrice", "protation.costPrice", "protation.mostPrice", "protation.totalCost", "protation.totalProfit", "protation.costRate", "protation.mostRate", "protation.manageRate", "protation.taxRate", "protation.profitRate", "protation.discount", "protation.unitPrice", "protation.basicPrice", "protation.comdPrice", "protation.commPrice", "protation.adddPrice", "protation.addmPrice", "protation.subdPrice", "protation.submPrice", "protation.subcPrice", "protation.accdPrice", "protation.accmPrice", "protation.totalPrice", "protation.manageProfit", "protation.advanceProfit", "protation.activityPrice", "protation.activityProfit"]
            }
        },
        updateProtationForStatus: {
            url: "updateProtationForStatus.do"
        },
        changeProtationForDefault: {
            url: "changeProtationForDefault.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "protation",
                    args: ["quotePrice", "quoteArea", "preferPrice", "managePrice", "manageDiscount", "taxPrice", "costPrice", "mostPrice", "totalCost", "totalProfit", "costRate", "mostRate", "manageRate", "taxRate", "profitRate", "discount", "unitPrice", "basicPrice", "comdPrice", "commPrice", "adddPrice", "addmPrice", "subdPrice", "submPrice", "subcPrice", "accdPrice", "accmPrice", "totalPrice", "manageProfit", "advanceProfit", "activityPrice", "activityProfit"]
                }]
            }
        },
        deleteProtation: {
            url: "deleteProtation.do"
        },

        queryProtationItemByPid: {
            url: "queryProtationItemByPid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "protationItems",
                args: ["basicNum", "price", "num", "cost", "addPrice", "subPrice", "achePrice"]
            }]
        },
        updateProtationItem: {
            url: "updateProtationItem.do",
            type: "update",
            intercept: true,
            tranargs: {
                args: ["protation.quotePrice", "protation.quoteArea", "protation.preferPrice", "protation.managePrice", "protation.manageDiscount", "protation.taxPrice", "protation.costPrice", "protation.mostPrice", "protation.totalCost", "protation.totalProfit", "protation.costRate", "protation.mostRate", "protation.manageRate", "protation.taxRate", "protation.profitRate", "protation.discount", "protation.unitPrice", "protation.basicPrice", "protation.comdPrice", "protation.commPrice", "protation.adddPrice", "protation.addmPrice", "protation.subdPrice", "protation.submPrice", "protation.subcPrice", "protation.accdPrice", "protation.accmPrice", "protation.totalPrice", "protation.manageProfit", "protation.advanceProfit", "protation.activityPrice", "protation.activityProfit", "protationItem.basicNum", "protationItem.num", "protationItem.cost", "protationItem.price", "protationItem.addPrice", "protationItem.subPrice", "protationItem.achePrice"]
            }
        },
        deleteProtationItem: {
            url: "deleteProtationItem.do",
            type: "update",
            intercept: true,
            tranargs: {
                args: ["protation.quotePrice", "protation.quoteArea", "protation.preferPrice", "protation.managePrice", "protation.manageDiscount", "protation.taxPrice", "protation.costPrice", "protation.mostPrice", "protation.totalCost", "protation.totalProfit", "protation.costRate", "protation.mostRate", "protation.manageRate", "protation.taxRate", "protation.profitRate", "protation.discount", "protation.unitPrice", "protation.basicPrice", "protation.comdPrice", "protation.commPrice", "protation.adddPrice", "protation.addmPrice", "protation.subdPrice", "protation.submPrice", "protation.subcPrice", "protation.accdPrice", "protation.accmPrice", "protation.totalPrice", "protation.manageProfit", "protation.advanceProfit", "protation.activityPrice", "protation.activityProfit", "protationItem.basicNum", "protationItem.num", "protationItem.cost", "protationItem.price", "protationItem.addPrice", "protationItem.subPrice", "protationItem.achePrice"]
            }
        },
        lockProtation: {
            url: "lockProtation.do"
        },
        unlockProtation: {
            url: "unlockProtation.do"
        },

        queryProtationCost: {
            url: "queryProtationCost.do",
            type: "query",
            tranargs: [{
                result: "protationCosts",
                args: ["toplimit", "lowlimit", "costPrice"]
            }]
        },

        pageQuotation: {
            url: "pageQuotation.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "costPrice", "unachePrice", "consPrice", "comsPrice", "undisComPrice", "disComPrice", "taxPrice", "taxRate"]
            }, {
                result: "paging-data-decoration",
                args: ["notSalesmanRate"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryQuotationByOrderId: {
            url: "queryQuotationByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "quotations",
                args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "costPrice", "unachePrice", "consPrice", "comsPrice", "undisComPrice", "disComPrice", "notSalesmanRate", "taxPrice", "taxRate"]
            }]
        },
        queryQuotationForDefaultByOrderId: {
            url: "queryQuotationForDefaultByOrderId.do",
            demo: true,
            type: "query",
            validate: {
                "quotation.orderId": { required: true, pattern: /^\d{1,15}$/ }
            },
            tranargs: [{
                result: "quotation",
                args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "costPrice", "unachePrice", "consPrice", "comsPrice", "undisComPrice", "disComPrice", "notSalesmanRate", "taxPrice", "taxRate"]
            }]
        },
        queryQuotationById: {
            url: "queryQuotationById.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "quotation",
                args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "costPrice", "unachePrice", "consPrice", "comsPrice", "undisComPrice", "disComPrice", "notSalesmanRate", "taxPrice", "taxRate"]
            }]
        },
        queryQuotationForConfig: {
            url: "queryQuotationForConfig.do",
            demo: true
        },
        addQuotation: {
            url: "addQuotation.do"
        },
        updateQuotation: {
            url: "updateQuotation.do"
        },
        updateQuotationForAdvance: {
            url: "updateQuotationForAdvance.do",
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate"]
            }
        },
        updateQuotationForPrice: {
            url: "updateQuotationForPrice.do",
        },
        deleteQuotationById: {
            url: "deleteQuotationById.do"
        },
        replicaQuotation: {
            url: "replicaQuotation.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "quotation",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "costPrice", "unachePrice", "consPrice", "comsPrice", "undisComPrice", "disComPrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }]
            }
        },
        cloneQuotation: {
            url: "cloneQuotation.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "quotation",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "costPrice", "unachePrice", "consPrice", "comsPrice", "undisComPrice", "disComPrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }]
            }
        },
        copyQuotation: {
            url: "copyQuotation.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "quotation",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "costPrice", "unachePrice", "consPrice", "comsPrice", "undisComPrice", "disComPrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }]
            }
        },
        changeQuotationForDefault: {
            url: "changeQuotationForDefault.do",
        },
        lockQuotation: {
            url: "lockQuotation.do"
        },
        unlockQuotation: {
            url: "unlockQuotation.do"
        },
        submitQuotation: {
            url: "submitQuotation.do"
        },
        auditQuotation: {
            url: "auditQuotation.do"
        },
        finishQuotation: {
            url: "finishQuotation.do"
        },

        queryQuotationFunctionAreaForCommonByQuotationId: {
            url: "queryQuotationFunctionAreaForCommonByQuotationId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "quotationFunctionAreas",
                args: ["total"]
            }]
        },
        queryQuotationFunctionAreaByQuotationId: {
            url: "queryQuotationFunctionAreaByQuotationId.do",
            demo: true,
            type: "query",
            validate: {
                "quotation.qid": { required: true, pattern: /^\d{1,11}$/ }
            },
            tranargs: [{
                result: "quotationFunctionAreas",
                args: ["total"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaParam",
                args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaItems",
                args: ["unitPrice", "addPrice", "subPrice", "initNum", "num"]
            }],
            loading: {
                handle: true,
                content: "报价项加载中"
            },
        },
        addQuotationFunctionArea: {
            url: "addQuotationFunctionArea.do"
        },
        addQuotationFunctionAreaByFunctionAreaIds: {
            url: "addQuotationFunctionAreaByFunctionAreaIds.do",
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.taxRate", "quotation.taxPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotationFunctionAreas.quotationFunctionAreaParam.girth", "quotationFunctionAreas.quotationFunctionAreaParam.area", "quotationFunctionAreas.quotationFunctionAreaParam.height", "quotationFunctionAreas.quotationFunctionAreaParam.holeLength", "quotationFunctionAreas.quotationFunctionAreaParam.holeHeight", "quotationFunctionAreas.quotationFunctionAreaParam.windowLength", "quotationFunctionAreas.quotationFunctionAreaParam.windowHeight", "quotationFunctionAreas.quotationFunctionAreaParam.beamLength", "quotationFunctionAreas.quotationFunctionAreaParam.beamHeight", ],
                query: [{
                    result: "quotationFunctionAreas",
                    args: ["total"]
                }, {
                    result: "quotationFunctionAreas-quotationFunctionAreaParam",
                    args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
                }, {
                    result: "quotationFunctionAreas-quotationFunctionAreaItems",
                    args: ["unitPrice", "addPrice", "subPrice", "initNum", "num"]
                }]
            }
        },
        updateQuotationFunctionArea: {
            url: "updateQuotationFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate", "quotationFunctionArea.quotationFunctionAreaParam.girth", "quotationFunctionArea.quotationFunctionAreaParam.area", "quotationFunctionArea.quotationFunctionAreaParam.height", "quotationFunctionArea.quotationFunctionAreaParam.holeLength", "quotationFunctionArea.quotationFunctionAreaParam.holeHeight", "quotationFunctionArea.quotationFunctionAreaParam.windowLength", "quotationFunctionArea.quotationFunctionAreaParam.windowHeight", "quotationFunctionArea.quotationFunctionAreaParam.beamLength", "quotationFunctionArea.quotationFunctionAreaParam.beamHeight", ],
                query: [{
                    result: "quotation",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }, {
                    result: "quotationFunctionArea",
                    args: ["total"]
                }, {
                    result: "quotationFunctionArea-quotationFunctionAreaParam",
                    args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
                }]
            }
        },
        deleteQuotationFunctionArea: {
            url: "deleteQuotationFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate"]
            }
        },
        copyQuotationFunctionArea: {
            url: "copyQuotationFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate"],
                query: [{
                    result: "quotation",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "basePrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }, {
                    result: "quotationFunctionArea",
                    args: ["total"]
                }, {
                    result: "quotationFunctionArea-quotationFunctionAreaParam",
                    args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
                }, {
                    result: "quotationFunctionArea-quotationFunctionAreaItems",
                    args: ["unitPrice", "addPrice", "subPrice", "initNum", "num"]
                }]
            }
        },

        queryQuotationFunctionAreaItemByQuotationFunctionAreaId: {
            url: "queryQuotationFunctionAreaItemByQuotationFunctionAreaId.do",
            type: "query",
            tranargs: [{
                result: "quotationFunctionAreaItems",
                args: ["initNum", "num", "addPrice", "unitPrice", "subPrice"]
            }]
        },
        updateQuotationFunctionAreaItem: {
            url: "updateQuotationFunctionAreaItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate", "quotationFunctionAreaItem.initNum", "quotationFunctionAreaItem.num", "quotationFunctionAreaItem.addPrice", "quotationFunctionAreaItem.unitPrice", "quotationFunctionAreaItem.subPrice"],
                query: [{
                    result: "quotationFunctionAreaItem",
                    args: ["initNum", "num", "addPrice", "unitPrice", "subPrice"]
                }]
            }
        },
        updateQuotationFunctionAreaItemForSpec: {
            url: "updateQuotationFunctionAreaItemForSpec.do",
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate", "quotationFunctionAreaItem.addPrice", "quotationFunctionAreaItem.unitPrice", "quotationFunctionAreaItem.subPrice"]
            }
        },
        updateQuotationFunctionAreaItemForFormat: {
            url: "updateQuotationFunctionAreaItemForFormat.do",
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate", "quotationFunctionAreaItem.addPrice", "quotationFunctionAreaItem.unitPrice", "quotationFunctionAreaItem.subPrice"]
            }
        },
        updateQuotationFunctionAreaItemForIndex: {
            url: "updateQuotationFunctionAreaItemForIndex.do",
            intercept: true
        },
        updateQuotationFunctionAreaItemByQuotationIdAType: {
            url: "updateQuotationFunctionAreaItemByQuotationIdAType.do",
            type: "update",
            tranargs: {
                args: ["quotationFunctionAreaItem.unitPrice"]
            }
        },
        deleteQuotationFunctionAreaItem: {
            url: "deleteQuotationFunctionAreaItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["quotation.discount", "quotation.totalPrice", "quotation.undisPrice", "quotation.disPrice", "quotation.manageRate", "quotation.managePrice", "quotation.trafficRate", "quotation.trafficPrice", "quotation.basePrice", "quotation.costPrice", "quotation.unachePrice", "quotation.consPrice", "quotation.comsPrice", "quotation.undisComPrice", "quotation.disComPrice", "quotation.taxPrice", "quotation.taxRate"]
            }
        },

        pageRuotation: {
            url: "pageRuotation.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["totalPrice"]
            }, {
                result: "paging-data-decoration",
                args: ["notSalesmanRate"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryRuotationById: {
            url: "queryRuotationById.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ruotation",
                args: ["totalPrice", "computePrice", "adjustPrice", "contractPrice", "listPrice"]
            }]
        },
        queryRuotationByOrderId: {
            url: "queryRuotationByOrderId.do",
            type: "query",
            tranargs: [{
                result: "ruotation",
                args: ["totalPrice"]
            }]
        },
        addRuotation: {
            url: "addRuotation.do",
            type: "update",
            tranargs: {
                args: ["ruotation.totalPrice"],
            }
        },
        updateRuotation: {
            url: "updateRuotation.do",
            type: "update",
            tranargs: {
                args: ["ruotation.totalPrice", "ruotation.adjustPrice"],
            }
        },
        deleteRuotation: {
            url: "deleteRuotation.do"
        },
        obsoleteRuotation: {
            url: "obsoleteRuotation.do"
        },

        queryRuotationItem: {
            url: "queryRuotationItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ruotationItems",
                args: ["unitPrice", "addPrice", "subPrice", "initNum", "num"]
            }]
        },
        queryRuotationItemForCandidateByOrderId: {
            url: "queryRuotationItemForCandidateByOrderId.do",
            type: "query",
            tranargs: [{
                result: "ruotationItems",
                args: ["unitPrice", "addPrice", "subPrice", "initNum", "num"]
            }]
        },
        updateRuotationItem: {
            url: "updateRuotationItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["ruotation.totalPrice", "ruotationItem.unitPrice", "ruotationItem.addPrice", "ruotationItem.subPrice", "ruotationItem.initNum", "ruotationItem.num"],
                query: [{
                    result: "ruotationItem",
                    args: ["unitPrice", "addPrice", "subPrice", "initNum", "num"]
                }]
            }
        },
        updateRuotationItemForIndex: {
            url: "updateRuotationItemForIndex.do"
        },
        deleteRuotationItem: {
            url: "deleteRuotationItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["ruotation.totalPrice"]
            }
        },

        queryQuotationPicture: {
            url: "queryQuotationPicture.do"
        },
        addQuotationPicture: {
            url: "addQuotationPicture.do"
        },
        deleteQuotationPicture: {
            url: "deleteQuotationPicture.do"
        },

        pageExtension: {
            url: "pageExtension.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["undisPrice", "disPrice", "consPrice", "comsPrice", "total", "managePrice", "manageRate", "taxPrice", "taxRate"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        pageExtensionByOrderId: {
            url: "pageExtensionByOrderId.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["undisPrice", "disPrice", "consPrice", "comsPrice", "total", "managePrice", "manageRate", "taxPrice", "taxRate"]
            }]
        },
        queryExtensionByOrderId: {
            url: "queryExtensionByOrderId.do",
            type: "query",
            validate: {
                "extension.orderId": { required: true, pattern: /^\d{1,15}$/ }
            },
            tranargs: [{
                result: "extensions",
                args: ["undisPrice", "disPrice", "consPrice", "comsPrice", "total", "managePrice", "manageRate", "taxPrice", "taxRate"]
            }, {
                result: "extensions-extensionItems",
                args: ["addPrice", "unitPrice", "subPrice", "num"]
            }]
        },
        queryExtensionByEid: {
            url: "queryExtensionByEid.do",
            type: "query",
            tranargs: [{
                result: "extension",
                args: ["undisPrice", "disPrice", "consPrice", "comsPrice", "total", "managePrice", "manageRate", "taxPrice", "taxRate"]
            }, {
                result: "extension-extensionItems",
                args: ["addPrice", "unitPrice", "subPrice", "num"]
            }]
        },
        addExtension: {
            url: "addExtension.do"
        },
        updateExtension: {
            url: "updateExtension.do",
            intercept: true
        },
        updateExtensionForAdvance: {
            url: "updateExtensionForAdvance.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["extension.undisPrice", "extension.disPrice", "extension.consPrice", "extension.comsPrice", "extension.total", "extension.managePrice", "extension.manageRate", "extension.taxPrice", "extension.taxRate"]
            }
        },
        deleteExtension: {
            url: "deleteExtension.do",
            intercept: true
        },

        queryExtensionItemByEid: {
            url: "queryExtensionItemByEid.do",
            type: "query",
            tranargs: [{
                result: "extensionItems",
                args: ["addPrice", "unitPrice", "subPrice", "num", "initnum"]
            }]
        },
        queryExtensionItemByEids: {
            url: "queryExtensionItemByEids.do",
            type: "query",
            tranargs: [{
                result: "extensionItems",
                args: ["addPrice", "unitPrice", "subPrice", "num", "initnum"]
            }]
        },
        updateExtensionItem: {
            url: "updateExtensionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["extension.undisPrice", "extension.disPrice", "extension.consPrice", "extension.comsPrice", "extension.total", "extension.managePrice", "extension.manageRate", "extension.taxPrice", "extension.taxRate", "extensionItem.addPrice", "extensionItem.unitPrice", "extensionItem.subPrice", "extensionItem.num", "extensionItem.initnum"]
            }
        },
        upgradeExtensionItem: {
            url: "upgradeExtensionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["extensionItem.addPrice", "extensionItem.unitPrice", "extensionItem.subPrice", "extensionItem.num", "extensionItem.initnum"]
            }
        },
        deleteExtensionItem: {
            url: "deleteExtensionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["extension.undisPrice", "extension.disPrice", "extension.consPrice", "extension.comsPrice", "extension.total", "extension.managePrice", "extension.manageRate", "extension.taxPrice", "extension.taxRate"]
            }
        },

        queryQuotetion: {
            url: "queryQuotetion.do",
            type: "query",
            tranargs: [{
                result: "quotetions",
                args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "taxPrice", "taxRate"]
            }]
        },
        queryQuotetionByQid: {
            url: "queryQuotetionByQid.do",
            type: "query",
            tranargs: [{
                result: "quotetion",
                args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "taxPrice", "taxRate"]
            }]
        },
        queryQuotetionByNo: {
            url: "queryQuotetionByNo.do",
            type: "query",
            tranargs: [{
                result: "quotetion",
                args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "taxPrice", "taxRate"]
            }]
        },
        addQuotetion: {
            url: "addQuotetion.do"
        },
        updateQuotetion: {
            url: "updateQuotetion.do"
        },
        updateQuotetionForAdvance: {
            url: "updateQuotetionForAdvance.do",
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.basePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate"]
            }
        },
        deleteQuotetion: {
            url: "deleteQuotetion.do"
        },
        replicaQuotetion: {
            url: "replicaQuotetion.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "quotetion",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }]
            }
        },
        cloneQuotetion: {
            url: "cloneQuotetion.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "quotetion",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }]
            }
        },
        copyQuotetion: {
            url: "copyQuotetion.do",
            type: "update",
            tranargs: {
                args: [],
                query: [{
                    result: "quotetion",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }]
            }
        },

        queryQuotetionFunctionAreaByQid: {
            url: "queryQuotetionFunctionAreaByQid.do",
            type: "query",
            tranargs: [{
                result: "quotetionFunctionAreas-quotetionFunctionAreaItems",
                args: ["unitPrice", "addPrice", "subPrice", "num"]
            }, {
                result: "quotetionFunctionAreas-quotetionFunctionAreaParam",
                args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
            }]
        },
        addQuotetionFunctionArea: {
            url: "addQuotetionFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.basePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate", "quotetionFunctionAreas.quotetionFunctionAreaParam.girth", "quotetionFunctionAreas.quotetionFunctionAreaParam.area", "quotetionFunctionAreas.quotetionFunctionAreaParam.height", "quotetionFunctionAreas.quotetionFunctionAreaParam.holeLength", "quotetionFunctionAreas.quotetionFunctionAreaParam.holeHeight", "quotetionFunctionAreas.quotetionFunctionAreaParam.windowLength", "quotetionFunctionAreas.quotetionFunctionAreaParam.windowHeight", "quotetionFunctionAreas.quotetionFunctionAreaParam.beamLength", "quotetionFunctionAreas.quotetionFunctionAreaParam.beamHeight", ],
                query: [{
                    result: "quotetionFunctionAreas-quotetionFunctionAreaItems",
                    args: ["unitPrice", "addPrice", "subPrice", "num"]
                }, {
                    result: "quotetionFunctionAreas-quotetionFunctionAreaParam",
                    args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
                }]
            }
        },
        updateQuotetionFunctionArea: {
            url: "updateQuotetionFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.basePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate", "quotetionFunctionArea.quotetionFunctionAreaParam.girth", "quotetionFunctionArea.quotetionFunctionAreaParam.area", "quotetionFunctionArea.quotetionFunctionAreaParam.height", "quotetionFunctionArea.quotetionFunctionAreaParam.holeLength", "quotetionFunctionArea.quotetionFunctionAreaParam.holeHeight", "quotetionFunctionArea.quotetionFunctionAreaParam.windowLength", "quotetionFunctionArea.quotetionFunctionAreaParam.windowHeight", "quotetionFunctionArea.quotetionFunctionAreaParam.beamLength", "quotetionFunctionArea.quotetionFunctionAreaParam.beamHeight"],
                query: [{
                    result: "quotetion",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "taxPrice", "taxRate"]
                }, {
                    result: "quotetionFunctionArea",
                    args: ["total"]
                }, {
                    result: "quotetionFunctionArea-quotetionFunctionAreaParam",
                    args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
                }]
            }
        },
        deleteQuotetionFunctionArea: {
            url: "deleteQuotetionFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.basePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate"],
            }
        },
        copyQuotetionFunctionArea: {
            url: "copyQuotetionFunctionArea.do",
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.basePrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate"],
                query: [{
                    result: "quotetion",
                    args: ["discount", "totalPrice", "undisPrice", "disPrice", "manageRate", "managePrice", "trafficRate", "trafficPrice", "costPrice", "unachePrice", "basePrice", "consPrice", "comsPrice", "notSalesmanRate", "taxPrice", "taxRate"]
                }, {
                    result: "quotetionFunctionArea",
                    args: ["total"]
                }, {
                    result: "quotetionFunctionArea-quotetionFunctionAreaParam",
                    args: ["girth", "area", "height", "holeLength", "holeHeight", "windowLength", "windowHeight", "beamLength", "beamHeight"]
                }, {
                    result: "quotetionFunctionArea-quotetionFunctionAreaItems",
                    args: ["unitPrice", "addPrice", "subPrice", "initNum", "num"]
                }]
            }
        },

        updateQuotetionFunctionAreaItem: {
            url: "updateQuotetionFunctionAreaItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.basePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate", "quotetionFunctionAreaItem.unitPrice", "quotetionFunctionAreaItem.addPrice", "quotetionFunctionAreaItem.subPrice", "quotetionFunctionAreaItem.num"],
            }
        },
        updateQuotetionFunctionAreaItemForIndex: {
            url: "updateQuotetionFunctionAreaItemForIndex.do",
            intercept: true
        },
        updateQuotetionFunctionAreaItemForSpec: {
            url: "updateQuotetionFunctionAreaItemForSpec.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.basePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate", "quotetionFunctionAreaItem.unitPrice", "quotetionFunctionAreaItem.addPrice", "quotetionFunctionAreaItem.subPrice"],
            }
        },
        deleteQuotetionFunctionAreaItem: {
            url: "deleteQuotetionFunctionAreaItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["quotetion.discount", "quotetion.totalPrice", "quotetion.undisPrice", "quotetion.disPrice", "quotetion.manageRate", "quotetion.managePrice", "quotetion.trafficRate", "quotetion.trafficPrice", "quotetion.costPrice", "quotetion.unachePrice", "quotetion.basePrice", "quotetion.consPrice", "quotetion.comsPrice", "quotetion.taxPrice", "quotetion.taxRate"],
            }
        },
        // -------- 选材单 -------------------------
        pageSelection: {
            url: "pageSelection.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "quotationTotal", "extensionAddTotal", "extensionReduceTotal", "addReduceAddTotal", "addReduceMinusTotal"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        querySelectionByOrderId: {
            url: "querySelectionByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "selection",
                args: ["total", "quotationTotal", "extensionAddTotal", "extensionReduceTotal", "addReduceAddTotal", "addReduceMinusTotal"]
            }]
        },
        querySelectionByQid: {
            url: "querySelectionByQid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "selection",
                args: ["total", "quotationTotal", "extensionAddTotal", "extensionReduceTotal", "addReduceAddTotal", "addReduceMinusTotal"]
            }]
        },
        updateSelectionForAdvance: {
            url: "updateSelectionForAdvance.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selection.total", "selection.quotationTotal", "selection.extensionAddTotal", "selection.extensionReduceTotal", "selection.addReduceAddTotal", "selection.addReduceMinusTotal"],
            }
        },
        updateSelection: {
            url: "updateSelection.do"
        },
        addSelection: {
            url: "addSelection.do"
        },
        sendSelection: {
            url: "sendSelection.do"
        },
        affirmSelection: {
            url: "affirmSelection.do"
        },
        lockSelection: {
            url: "lockSelection.do"
        },
        unlockSelection: {
            url: "unlockSelection.do"
        },
        resetSelection: {
            url: "resetSelection.do"
        },
        // -------- 选材项 -------------------------
        pageSelectionItem: {
            url: "pageSelectionItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        pageSelectionItemForSupplier: {
            url: "pageSelectionItemForSupplier.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        pageSelectionItemForEscorter: {
            url: "pageSelectionItemForEscorter.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        pageSelectionItemForAccount: {
            url: "pageSelectionItemForAccount.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        querySelectionItemByOrderId: {
            url: "querySelectionItemByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "selectionItems",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }]
        },
        querySelectionItem: {
            url: "querySelectionItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "selectionItems",
                args: ["num", "initNum", "refnum", "postprice", "preprice"]
            }]
        },
        collateSelectionItem: {
            url: "collateSelectionItem.do",
            type: "query"
        },
        addSelectionItem: {
            url: "addSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selection.total", "selection.quotationTotal", "selection.extensionAddTotal", "selection.extensionReduceTotal", "selection.addReduceAddTotal", "selection.addReduceMinusTotal", "selectionItem.initNum", "selectionItem.num", "selectionItem.postprice", "selectionItem.preprice", ],
                query: [{
                    result: "selectionItem",
                    args: ["num", "initNum", "refnum", "postprice", "preprice"]
                }]
            }
        },
        updateSelectionItem: {
            url: "updateSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selection.total", "selection.quotationTotal", "selection.extensionAddTotal", "selection.extensionReduceTotal", "selection.addReduceAddTotal", "selection.addReduceMinusTotal", "selectionItem.num"],
            }
        },
        updateSelectionItemForSupplier: {
            url: "updateSelectionItemForSupplier.do",
            intercept: true,
            type: "update"
        },
        refundSelectionItem: {
            url: "refundSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selectionItem.refnum"],
            }
        },
        addedSelectionItem: {
            url: "addedSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selectionItem.num"],
            }
        },
        tranSelectionItem: {
            url: "tranSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selectionItems.num"]
            }
        },
        checkSelectionItem: {
            url: "checkSelectionItem.do"
        },
        confirmSelectionItem: {
            url: "confirmSelectionItem.do"
        },
        finishSelectionItem: {
            url: "finishSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selectionItems.refnum"]
            }
        },
        reviewSelectionItem: {
            url: "reviewSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selectionItems.refnum"]
            }
        },
        balanceSelectionItem: {
            url: "balanceSelectionItem.do"
        },
        deleteSelectionItem: {
            url: "deleteSelectionItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["selection.total", "selection.quotationTotal", "selection.extensionAddTotal", "selection.extensionReduceTotal", "selection.addReduceAddTotal", "selection.addReduceMinusTotal"],
            }
        },
        cutoffSelectionItem: {
            url: "cutoffSelectionItem.do",
            intercept: true,
        },
        rejectSelectionItem: {
            url: "rejectSelectionItem.do"
        },
        accountSelectionItem: {
            url: "accountSelectionItem.do"
        },

        // -------- 定额 -------------------------
        pageNormtion: {
            url: "pageNormtion.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["moodTotal"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },
        queryNormtion: {
            url: "queryNormtion.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "normtion",
                args: ["moodTotal", "mriceTotal"]
            }]
        },
        makeNormtion: {
            url: "makeNormtion.do",
            type: "update",
            tranargs: {
                args: ["normoodItem.normnum", "normoodItem.storenum", "normriceItem.trannum", "normriceItem.salary", "normriceItem.num"]
            }
        },
        // 手动补建定额单(装修单没有定额单时)
        createNormtion: {
            url: "createNormtion.do"
        },
        // 整单只更新工费定额
        makeNormtionForNormrice: {
            url: "makeNormtionForNormrice.do"
        },
        // 整单只更新材料定额
        makeNormtionForNormood: {
            url: "makeNormtionForNormood.do"
        },
        // 整单只更新工时定额
        makeNormtionForNormtime: {
            url: "makeNormtionForNormtime.do"
        },
        makeNormtionForQuotation: {
            url: "makeNormtionForQuotation.do",
            type: "update",
            tranargs: {
                args: ["normoodItem.normnum", "normoodItem.storenum", "normriceItem.trannum", "normriceItem.salary", "normriceItem.num"]
            }
        },
        makeNormtionForExtension: {
            url: "makeNormtionForExtension.do",
            type: "update",
            tranargs: {
                args: ["normoodItem.normnum", "normoodItem.storenum", "normriceItem.trannum", "normriceItem.salary", "normriceItem.num"]
            }
        },
        makeNormtionForAddReduce: {
            url: "makeNormtionForAddReduce.do",
            type: "update",
            tranargs: {
                args: ["normoodItem.normnum", "normoodItem.storenum", "normriceItem.trannum", "normriceItem.salary", "normriceItem.num"]
            }
        },
        updateNormtionForStatus: {
            url: "updateNormtionForStatus.do"
        },
        // 拆单锁定(进入拆单页自动调用) / 回退拆单(强权限)
        splitNormtion: {
            url: "splitNormtion.do"
        },
        unsplitNormtion: {
            url: "unsplitNormtion.do"
        },

        queryNormoodItem: {
            url: "queryNormoodItem.do",
            type: "query",
            tranargs: [{
                result: "normoodItems",
                args: ["normnum", "storenum"]
            }]
        },
        amountNormoodItem: {
            url: "amountNormoodItem.do",
            type: "query",
            tranargs: [{
                result: "normoodItem",
                args: ["normnum", "storenum", "amount"]
            }]
        },
        lockNormtion: {
            url: "lockNormtion.do"
        },
        unlockNormtion: {
            url: "unlockNormtion.do"
        },
        queryNormtionLockStatus: {
            url: "queryNormtionLockStatus.do"
        },
        addNormoodItem: {
            url: "addNormoodItem.do",
            type: "update",
            tranargs: {
                args: ["normoodItems.normnum", "normoodItems.storenum"],
                query: [{
                    result: "normoodItems",
                    args: ["normnum", "storenum"]
                }]
            }
        },
        deleteNormoodItem: {
            url: "deleteNormoodItem.do",
            intercept: true
        },

        queryNormriceItem: {
            url: "queryNormriceItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "normriceItems",
                args: ["trannum", "salary", "num"]
            }]
        },
        addNormriceItem: {
            url: "addNormriceItem.do",
            type: "update",
            tranargs: {
                args: ["normriceItem.trannum", "normriceItem.salary", "normriceItem.num"],
                query: [{
                    result: "normriceItem",
                    args: ["trannum", "salary", "num"]
                }]
            },
        },
        deleteNormriceItem: {
            url: "deleteNormriceItem.do",
            intercept: true
        },
        confirmNormriceItem: {
            url: "confirmNormriceItem.do",
            type: "update"
        },
        rejectNormriceItem: {
            url: "rejectNormriceItem.do"
        },

        // 项目确认(normtionSplit 页面): 来源项目全组定额明细 INIT->CONFIRMED, 确认后才计入工费/辅料
        confirmNormtionSource: {
            url: "confirmNormtionSource.do",
            type: "update"
        },

        confirmNormtionItem: {
            url: "confirmNormtionItem.do"
        },

        // 功能区确认(normtionSplit 页面): 功能区内全部来源项目定额明细批量确认
        confirmNormtionArea: {
            url: "confirmNormtionArea.do",
            type: "update"
        },

        queryNormriceItemByType: {
            url: "queryNormriceItemByType.do",
            type: "query",
            tranargs: [{
                result: "normriceItems",
                args: ["trannum", "salary", "num"]
            }]
        },

        queryNormoodItemByType: {
            url: "queryNormoodItemByType.do",
            type: "query",
            tranargs: [{
                result: "normoodItems",
                args: ["normnum", "storenum"]
            }]
        },

        queryNormtimeItem: {
            url: "queryNormtimeItem.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "normtimeItems",
                args: ["trannum", "workdays", "num"]
            }]
        },
        addNormtimeItem: {
            url: "addNormtimeItem.do",
            type: "update",
            tranargs: {
                args: ["normtimeItem.trannum", "normtimeItem.workdays", "normtimeItem.num"],
                query: [{
                    result: "normtimeItem",
                    args: ["trannum", "workdays", "num"]
                }]
            },
        },
        deleteNormtimeItem: {
            url: "deleteNormtimeItem.do",
            intercept: true
        },

        updateNormriceItemForNum: {
            url: "updateNormriceItemForNum.do",
            type: "update",
            tranargs: {
                args: ["normriceItem.num"]
            }
        },
        updateNormoodItemForNum: {
            url: "updateNormoodItemForNum.do",
            type: "update",
            tranargs: {
                args: ["normoodItem.normnum", "normoodItem.storenum"]
            }
        },
        updateNormtimeItemForNum: {
            url: "updateNormtimeItemForNum.do",
            type: "update",
            tranargs: {
                args: ["normtimeItem.num"]
            }
        },

        queryQuotationNormood: {
            url: "queryQuotationNormood.do",
            type: "query",
            tranargs: [{
                result: "quotationFunctionAreas-quotationFunctionAreaItems",
                args: ["unitPrice", "initNum", "num"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaItems-normood",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaItems-normood-noods",
                args: ["selling", "balance"]
            }],
            loading: {
                handle: true,
                content: "报价定额信息加载中"
            }
        },
        queryExtensionNormood: {
            url: "queryExtensionNormood.do",
            type: "query",
            tranargs: [{
                result: "extensions-extensionItems",
                args: ["addPrice", "unitPrice", "subPrice", "num", "initnum"]
            }, {
                result: "extensions-extensionItems-normood",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "extensions-extensionItems-normood-noods",
                args: ["selling", "balance"]
            }],
            loading: {
                handle: true,
                content: "扩展定额信息加载中"
            }
        },
        queryAddReduceNormood: {
            url: "queryAddReduceNormood.do",
            type: "query",
            tranargs: [{
                result: "addReduces-addReduceItems",
                args: ["unitPrice", "initnum", "num"]
            }, {
                result: "addReduces-addReduceItems-normood",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "addReduces-addReduceItems-normood-noods",
                args: ["selling", "balance"]
            }],
            loading: {
                handle: true,
                content: "增减定额信息加载中"
            }
        },
        queryQuotationNormrice: {
            url: "queryQuotationNormrice.do",
            type: "query",
            tranargs: [{
                result: "quotationFunctionAreas-quotationFunctionAreaItems",
                args: ["unitPrice", "initNum", "num"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaItems-normrice",
                args: ["trannum", "salary"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaItems-normrice-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },
        queryExtensionNormrice: {
            url: "queryExtensionNormrice.do",
            type: "query",
            tranargs: [{
                result: "extensions-extensionItems",
                args: ["unitPrice", "initnum", "num"]
            }, {
                result: "extensions-extensionItems-normrice",
                args: ["trannum", "salary"]
            }, {
                result: "extensions-extensionItems-normrice-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },
        queryAddReduceNormrice: {
            url: "queryAddReduceNormrice.do",
            type: "query",
            tranargs: [{
                result: "addReduces-addReduceItems",
                args: ["unitPrice", "initnum", "num"]
            }, {
                result: "addReduces-addReduceItems-normrice",
                args: ["trannum", "salary"]
            }, {
                result: "addReduces-addReduceItems-normrice-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },

        queryQuotationNormtime: {
            url: "queryQuotationNormtime.do",
            type: "query",
            tranargs: [{
                result: "quotationFunctionAreas-quotationFunctionAreaItems",
                args: ["unitPrice", "initNum", "num"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaItems-normtime",
                args: ["trannum", "workdays"]
            }, {
                result: "quotationFunctionAreas-quotationFunctionAreaItems-normtime-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },
        queryExtensionNormtime: {
            url: "queryExtensionNormtime.do",
            type: "query",
            tranargs: [{
                result: "extensions-extensionItems",
                args: ["addPrice", "unitPrice", "subPrice", "num", "initnum"]
            }, {
                result: "extensions-extensionItems-normtime",
                args: ["trannum", "workdays"]
            }, {
                result: "extensions-extensionItems-normtime-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },
        queryAddReduceNormtime: {
            url: "queryAddReduceNormtime.do",
            type: "query",
            tranargs: [{
                result: "addReduces-addReduceItems",
                args: ["unitPrice", "initnum", "num"]
            }, {
                result: "addReduces-addReduceItems-normtime",
                args: ["trannum", "workdays"]
            }, {
                result: "addReduces-addReduceItems-normtime-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },

        amountQuotationNormood: {
            url: "amountQuotationNormood.do",
            type: "query",
            tranargs: [{
                result: "normoods",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "normoods-noods",
                args: ["selling", "balance"]
            }],
            loading: {
                handle: true,
            }
        },
        amountExtensionNormood: {
            url: "amountExtensionNormood.do",
            type: "query",
            tranargs: [{
                result: "normoods",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "normoods-noods",
                args: ["selling", "balance"]
            }],
            loading: {
                handle: true,
            }
        },
        amountAddReduceNormood: {
            url: "amountAddReduceNormood.do",
            type: "query",
            tranargs: [{
                result: "normoods",
                args: ["normnum", "storenum", "price"]
            }, {
                result: "normoods-noods",
                args: ["selling", "balance"]
            }],
            loading: {
                handle: true,
            }
        },
        amountQuotationNormrice: {
            url: "amountQuotationNormrice.do",
            type: "query",
            tranargs: [{
                result: "normrices",
                args: ["trannum", "salary", "amount", "stuff", "num"]
            }, {
                result: "normrices-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },
        amountExtensionNormrice: {
            url: "amountExtensionNormrice.do",
            type: "query",
            tranargs: [{
                result: "normrices",
                args: ["trannum", "salary", "amount", "stuff", "num"]
            }, {
                result: "normrices-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },
        amountAddReduceNormrice: {
            url: "amountAddReduceNormrice.do",
            type: "query",
            tranargs: [{
                result: "normrices",
                args: ["trannum", "salary", "amount", "stuff", "num"]
            }, {
                result: "normrices-constructionNode",
                args: ["precheck", "postcheck", "stacheck", "fincheck"]
            }],
            loading: {
                handle: true,
            }
        },

        pageQeasure: {
            url: "pageQeasure.do",
            type: "query",
        },
        queryQeasureByOrderId: {
            url: "queryQeasureByOrderId.do",
            type: "query",
        },
        queryQeasureByQmid: {
            url: "queryQeasureByQmid.do",
            type: "query",
        },
        makeQeasure: {
            url: "makeQeasure.do",
        },
        handleQeasure: {
            url: "handleQeasure.do",
        },
        deleteQeasure: {
            url: "deleteQeasure.do",
        },

        queryQeasureFunctionArea: {
            url: "queryQeasureFunctionArea.do",
            type: "query",
        },
        queryQeasureFunctionAreaByQmfaId: {
            url: "queryQeasureFunctionAreaByQmfaId.do",
            type: "query",
        },
        makeQeasureFunctionArea: {
            url: "makeQeasureFunctionArea.do",
        },
        handleQeasureFunctionArea: {
            url: "handleQeasureFunctionArea.do",
        },
        deleteQeasureFunctionArea: {
            url: "deleteQeasureFunctionArea.do",
        },

        // -------- 预算分配管理 -------------------------
        // 预算员规则管理

        // 预算员规则明细
        queryQuotationAssignUserRuleItem: {
            url: "queryQuotationAssignUserRuleItem.do",
            type: "query",
            tranargs: [{
                result: "quotationAssignUserRuleItems",
                args: ["company", "department"]
            }]
        },

        // 根据公司/部门/装修类型查询可分配预算员
        queryQuotationAssignUserRuleForAvailable: {
            url: "queryQuotationAssignUserRuleForAvailable.do",
            type: "query",
            tranargs: [{
                result: "quotationAssignUserRules",
                args: ["user"]
            }]
        },

        // 待分配队列管理

        // ==================== 分配请求管理接口 ====================

        pageQuotationAssignRequest: {
            url: "pageQuotationAssignRequest.do",
            demo: true
        },

        // 预算员自助查询（后端自动注入当前用户userId过滤）
        pageQuotationAssignRequestByUserId: {
            url: "pageQuotationAssignRequestByUserId.do"
        },

        queryQuotationAssignRequestById: {
            url: "queryQuotationAssignRequestById.do",
            demo: true,
            type: "query"
        },

        addQuotationAssignRequest: {
            url: "addQuotationAssignRequest.do",
            validate: {
                "quotationAssignRequest.orderId": { required: true },
                "quotationAssignRequest.company.cid": { required: true }
            }
        },

        updateQuotationAssignRequest: {
            url: "updateQuotationAssignRequest.do",
            validate: {
                "quotationAssignRequest.qarid": { required: true }
            }
        },

        deleteQuotationAssignRequest: {
            url: "deleteQuotationAssignRequest.do",
            validate: {
                "quotationAssignRequest.qarid": { required: true }
            }
        },

        // ==================== 分配沟通消息接口 ====================

        queryQuotationAssignTalkByOrderId: {
            url: "queryQuotationAssignTalkByOrderId.do",
            result: "quotationAssignTalks"
        },

        sendQuotationAssignTalk: {
            url: "sendQuotationAssignTalk.do",
            result: "quotationAssignTalk"
        },

        // ==================== 分配记录管理接口 ====================

        pageQuotationAssignRecord: {
            url: "pageQuotationAssignRecord.do",
            demo: true
        },

        queryQuotationAssignRecordById: {
            url: "queryQuotationAssignRecordById.do",
            type: "query"
        },

        queryQuotationAssignRecordByOrderId: {
            url: "queryQuotationAssignRecordByOrderId.do",
        },

        // ==================== 预算员分配配置接口 ====================

        pageQuotationAssignConfig: {
            url: "pageQuotationAssignConfig.do",
        },

        queryQuotationAssignConfigById: {
            url: "queryQuotationAssignConfigById.do",
            type: "query"
        },

        addQuotationAssignConfig: {
            url: "addQuotationAssignConfig.do"
        },

        updateQuotationAssignConfig: {
            url: "updateQuotationAssignConfig.do"
        },

        deleteQuotationAssignConfig: {
            url: "deleteQuotationAssignConfig.do"
        },

        updateQuotationAssignConfigForStatus: {
            url: "updateQuotationAssignConfigForStatus.do"
        },

        updateQuotationAssignConfigForAssign: {
            url: "updateQuotationAssignConfigForAssign.do"
        },

        // ==================== 预算员规则管理接口 ====================

        pageQuotationAssignUserRule: {
            url: "pageQuotationAssignUserRule.do",
        },

        queryQuotationAssignUserRuleById: {
            url: "queryQuotationAssignUserRuleById.do",
            type: "query"
        },

        addQuotationAssignUserRule: {
            url: "addQuotationAssignUserRule.do"
        },

        updateQuotationAssignUserRule: {
            url: "updateQuotationAssignUserRule.do"
        },

        deleteQuotationAssignUserRule: {
            url: "deleteQuotationAssignUserRule.do"
        },

        updateQuotationAssignUserRuleForStatus: {
            url: "updateQuotationAssignUserRuleForStatus.do"
        },

        pageQuotationAssignUserRuleForSummary: {
            url: "pageQuotationAssignUserRuleForSummary.do"
        },

        syncQuotationAssignUserRuleStatus: {
            url: "syncQuotationAssignUserRuleStatus.do"
        },

        // ==================== 预算员规则明细（Item）管理接口 ====================

        pageQuotationAssignUserRuleItem: {
            url: "pageQuotationAssignUserRuleItem.do",
        },

        addQuotationAssignUserRuleItem: {
            url: "addQuotationAssignUserRuleItem.do"
        },

        updateQuotationAssignUserRuleItem: {
            url: "updateQuotationAssignUserRuleItem.do"
        },

        deleteQuotationAssignUserRuleItem: {
            url: "deleteQuotationAssignUserRuleItem.do"
        },

        addQuotationAssignUserRuleItemForRule: {
            url: "addQuotationAssignUserRuleItemForRule.do"
        },

        // 分配操作

        // 入待分配队列（按 orderId 自动补全维度，写 PENDING 记录，独立事务）
        addQuotationAssignRequestForAuto: {
            url: "addQuotationAssignRequestForAuto.do",
            validate: {
                "quotationAssign.orderId": { required: true }
            }
        },

        // 正向自动分配（消费队列中该 orderId 的 PENDING 记录，尝试立即分配）
        autoQuotationAssign: {
            url: "autoQuotationAssign.do"
        },

        manualQuotationAssign: {
            url: "manualQuotationAssign.do",
            validate: {
                "quotationAssign.orderId": { required: true },
                "quotationAssign.quoter.userId": { required: true }
            }
        },
        finishQuotationAssign: {
            url: "finishQuotationAssign.do",
            validate: {
                "quotationAssign.orderId": { required: true }
            }
        },
        reassignQuotationAssign: {
            url: "reassignQuotationAssign.do",
            validate: {
                "quotationAssign.orderId": { required: true },
                "quotationAssign.quoter.userId": { required: true }
            }
        },
        cancelQuotationAssign: {
            url: "cancelQuotationAssign.do",
            validate: {
                "quotationAssign.orderId": { required: true }
            }
        },
        transferQuotationAssign: {
            url: "transferQuotationAssign.do",
            validate: {
                "quotationAssign.orderId": { required: true },
                "quotationAssign.quoter.userId": { required: true }
            }
        },

        // -------- 增减项 -------------------------

        pageAddReduce: {
            url: "pageAddReduce.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "manageRate", "managePrice", "undisPrice", "disPrice", "uncalPrice", "calPrice", "consPrice", "comsPrice", "discount", "taxRate", "taxPrice", "accountDiscount", "accountManageDiscount", "accountTaxDiscount"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-decoration-house",
                args: ["buildArea", "freeArea", "innerArea", "totalArea"]
            }]
        },

        pageAddReduceByOrderId: {
            url: "pageAddReduceByOrderId.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "manageRate", "managePrice", "undisPrice", "disPrice", "uncalPrice", "calPrice", "consPrice", "comsPrice", "discount", "taxRate", "taxPrice", "accountDiscount", "accountManageDiscount", "accountTaxDiscount"]
            }]
        },
        queryAddReduceByOrderId: {
            url: "queryAddReduceByOrderId.do",
            demo: true,
            type: "query",
            validate: {
                "addReduce.orderId": { required: true, pattern: /^\d{1,15}$/ }
            },
            tranargs: [{
                result: "addReduces",
                args: ["total", "manageRate", "managePrice", "undisPrice", "disPrice", "uncalPrice", "calPrice", "consPrice", "comsPrice", "discount", "taxRate", "taxPrice", "accountDiscount", "accountManageDiscount", "accountTaxDiscount"]
            }, {
                result: "addReduces-addReduceItems",
                args: ["addPrice", "unitPrice", "subPrice", "num"]
            }]
        },
        queryAddReduceForPayedByOrderId: {
            url: "queryAddReduceForPayedByOrderId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "addReduces",
                args: ["total", "manageRate", "managePrice", "undisPrice", "disPrice", "uncalPrice", "calPrice", "consPrice", "comsPrice", "discount", "taxRate", "taxPrice", "accountDiscount", "accountManageDiscount", "accountTaxDiscount"]
            }, {
                result: "addReduces-addReduceItems",
                args: ["addPrice", "unitPrice", "subPrice", "num"]
            }]
        },
        queryAddReduceByArid: {
            url: "queryAddReduceByArid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "addReduce",
                args: ["total", "manageRate", "managePrice", "undisPrice", "disPrice", "uncalPrice", "calPrice", "consPrice", "comsPrice", "discount", "taxRate", "taxPrice", "accountDiscount", "accountManageDiscount", "accountTaxDiscount"]
            }, {
                result: "addReduce-addReduceItems",
                args: ["addPrice", "unitPrice", "subPrice", "num"]
            }]
        },
        queryAddReduceByDpid: {
            url: "queryAddReduceByDpid.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "addReduce",
                args: ["total", "manageRate", "managePrice", "undisPrice", "disPrice", "uncalPrice", "calPrice", "consPrice", "comsPrice", "discount", "taxRate", "taxPrice", "accountDiscount", "accountManageDiscount", "accountTaxDiscount"]
            }, {
                result: "addReduce-addReduceItems",
                args: ["addPrice", "unitPrice", "subPrice", "num"]
            }]
        },
        addAddReduce: {
            url: "addAddReduce.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["addReduce.total", "addReduce.manageRate", "addReduce.managePrice", "addReduce.undisPrice", "addReduce.disPrice", "addReduce.uncalPrice", "addReduce.calPrice", "addReduce.consPrice", "addReduce.comsPrice", "addReduce.discount", "addReduce.taxRate", "addReduce.taxPrice", "addReduce.accountDiscount", "addReduce.accountManageDiscount", "addReduce.accountTaxDiscount"],
            }
        },
        updateAddReduce: {
            url: "updateAddReduce.do",
            type: "update",
            tranargs: {
                args: ["addReduce.total", "addReduce.manageRate", "addReduce.managePrice", "addReduce.undisPrice", "addReduce.disPrice", "addReduce.uncalPrice", "addReduce.calPrice", "addReduce.consPrice", "addReduce.comsPrice", "addReduce.discount", "addReduce.taxRate", "addReduce.taxPrice", "addReduce.accountDiscount", "addReduce.accountManageDiscount", "addReduce.accountTaxDiscount"],
            }
        },
        updateAddReduceForAdvance: {
            url: "updateAddReduceForAdvance.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["addReduce.total", "addReduce.manageRate", "addReduce.managePrice", "addReduce.undisPrice", "addReduce.disPrice", "addReduce.uncalPrice", "addReduce.calPrice", "addReduce.consPrice", "addReduce.comsPrice", "addReduce.discount", "addReduce.taxRate", "addReduce.taxPrice", "addReduce.accountDiscount", "addReduce.accountManageDiscount", "addReduce.accountTaxDiscount"],
            }
        },
        updateAddReduceForAccount: {
            url: "updateAddReduceForAccount.do",
            type: "update",
            tranargs: {
                args: ["addReduce.accountDiscount", "addReduce.accountManageDiscount", "addReduce.accountTaxDiscount"],
            }
        },
        openAddReduceForSalary: {
            url: "openAddReduceForSalary.do",
            type: "update"
        },
        rejectAddReduceForSalary: {
            url: "rejectAddReduceForSalary.do",
            type: "update"
        },
        submitAddReduce: {
            url: "submitAddReduce.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["addReduces.total"],
            }
        },
        cancelAddReduce: {
            url: "cancelAddReduce.do"
        },
        unpayAddReduce: {
            url: "unpayAddReduce.do"
        },
        confirmAddReduce: {
            url: "confirmAddReduce.do"
        },
        affirmAddReduce: {
            url: "affirmAddReduce.do"
        },
        sendAddReduce: {
            url: "sendAddReduce.do"
        },
        deleteAddReduce: {
            url: "deleteAddReduce.do",
            intercept: true
        },

        queryAddReduceItemByAddReduceId: {
            url: "queryAddReduceItemByAddReduceId.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "addReduceItems",
                args: ["addPrice", "unitPrice", "subPrice", "num", "initnum"]
            }]
        },

        queryAddReduceItemByAddReduceIds: {
            url: "queryAddReduceItemByAddReduceIds.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "addReduceItems",
                args: ["addPrice", "unitPrice", "subPrice", "num", "initnum"]
            }]
        },
        updateAddReduceItem: {
            url: "updateAddReduceItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["addReduce.total", "addReduce.manageRate", "addReduce.managePrice", "addReduce.undisPrice", "addReduce.disPrice", "addReduce.uncalPrice", "addReduce.calPrice", "addReduce.consPrice", "addReduce.comsPrice", "addReduce.discount", "addReduceItem.addPrice", "addReduceItem.unitPrice", "addReduceItem.subPrice", "addReduceItem.num", "addReduceItem.initnum", "addReduce.taxRate", "addReduce.taxPrice"],
            }
        },
        updateAddReduceItemForFormat: {
            url: "updateAddReduceItemForFormat.do",
            type: "update",
            tranargs: {
                args: ["addReduce.total", "addReduce.manageRate", "addReduce.managePrice", "addReduce.undisPrice", "addReduce.disPrice", "addReduce.uncalPrice", "addReduce.calPrice", "addReduce.consPrice", "addReduce.comsPrice", "addReduce.discount", "addReduce.taxRate", "addReduce.taxPrice"]
            }
        },
        updateAddReduceItemForAdvance: {
            url: "updateAddReduceItemForAdvance.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["addReduce.total", "addReduce.manageRate", "addReduce.managePrice", "addReduce.undisPrice", "addReduce.disPrice", "addReduce.uncalPrice", "addReduce.calPrice", "addReduce.consPrice", "addReduce.comsPrice", "addReduce.discount", "addReduce.taxRate", "addReduce.taxPrice"],
            }
        },
        updateAddReduceItemForIndex: {
            url: "updateAddReduceItemForIndex.do",
            intercept: true
        },
        deleteAddReduceItem: {
            url: "deleteAddReduceItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["addReduce.total", "addReduce.manageRate", "addReduce.managePrice", "addReduce.undisPrice", "addReduce.disPrice", "addReduce.uncalPrice", "addReduce.calPrice", "addReduce.consPrice", "addReduce.comsPrice", "addReduce.discount", "addReduce.taxRate", "addReduce.taxPrice"],
            }
        },

        // -------- 报价配置 -------------------------

        pageQuotationProfile: {
            url: "pageQuotationProfile.do"
        },
        queryQuotationProfileByQid: {
            url: "queryQuotationProfileByQid.do"
        },
        queryQuotationProfileByOrderId: {
            url: "queryQuotationProfileByOrderId.do"
        },
        queryQuotationProfileByQpid: {
            url: "queryQuotationProfileByQpid.do"
        },
        addQuotationProfile: {
            url: "addQuotationProfile.do"
        },
        makeQuotationProfile: {
            url: "makeQuotationProfile.do"
        },
        handleQuotationProfile: {
            url: "handleQuotationProfile.do"
        }
    }
});

$.extend(tools, {
    quotation: {
        version: function(content, no) {

            com.post(api.quotation.queryQuotationVersionByVersionId, {
                "quotationVersion.no": no
            }, function(res) {

                var quotationVersion = res.quotationVersion;

                com.showTip(content, "编号:" + quotationVersion.no + "<br\>版本名称:" + quotationVersion.name, "bottom");
            });
        }
    }
});
;

/* ===== js/api/report.js ===== */
$.extend(api.index, {
    reportBizDeptIndex: {
        url: "/views/report/reportBizDept.html"
    },
    reportDesignDeptIndex: {
        url: "/views/report/reportDesignDept.html"
    },
    reportBizRegionIndex: {
        url: "/views/report/reportBizRegion.html"
    },
    reportDesignRegionIndex: {
        url: "/views/report/reportDesignRegion.html"
    },
    materialDepartmentReportIndex: {
        url: "/views/report/materialDepartmentReport.html"
    },
    materialDesignReportIndex: {
        url: "/views/report/materialDesignReport.html"
    },
    materialMerchantReportIndex: {
        url: "/views/report/materialMerchantReport.html"
    },
    rankIndex: {
        url: "/views/report/rank.html"
    },
    decorationFunnelReportIndex: {
        url: "/views/report/decorationFunnelReport.html"
    },
    paymentReportIndex: {
        url: "/views/report/paymentReport.html"
    },
    fulfillmentReportIndex: {
        url: "/views/report/fulfillmentReport.html"
    },
    materialSalesReportIndex: {
        url: "/views/report/materialSalesReport.html"
    },
    customerReportIndex: {
        url: "/views/report/customerReport.html"
    },
    inventoryReportIndex: {
        url: "/views/report/inventoryReport.html"
    },
    approvalReportIndex: {
        url: "/views/report/approvalReport.html"
    },
    salaryReportIndex: {
        url: "/views/report/salaryReport.html"
    },
    orderPanoramaIndex: {
        url: "/views/report/orderPanorama.html"
    },
    fundsReportIndex: {
        url: "/views/report/fundsReport.html"
    }
});

$.extend(api, {
    report: {
        pagePutline: {
            url: "pagePutline.do",
        },
        queryRankForPlace: {
            url: "queryRankForPlace.do",
            demo: true,
        },

        queryHomeRankForTop: {
            url: "queryHomeRankForTop.do",
        },

        queryDecorationRank: {
            url: "queryDecorationRank.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ranks",
                args: ["rank", "sachi", "tachi"]
            }]
        },
        queryDecorationDepartmentRank: {
            url: "queryDecorationDepartmentRank.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ranks",
                args: ["rank", "sachi", "tachi"]
            }]
        },
        queryDecorationRegionRank: {
            url: "queryDecorationRegionRank.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ranks",
                args: ["rank", "sachi", "tachi"]
            }]
        },
        decorationRank: {
            url: "decorationRank.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ranks",
                args: ["rank", "sachi", "tachi"]
            }]
        },
        decorationDepartmentRank: {
            url: "decorationDepartmentRank.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ranks",
                args: ["rank", "sachi", "tachi"]
            }]
        },
        decorationRegionRank: {
            url: "decorationRegionRank.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "ranks",
                args: ["rank", "sachi", "tachi"]
            }]
        },

        queryMaterialDesignerRank: {
            url: "queryMaterialDesignerRank.do",
        },
        queryMaterialDesignerDepartmentRank: {
            url: "queryMaterialDesignerDepartmentRank.do",
        },
        queryMaterialDesignerRegionRank: {
            url: "queryMaterialDesignerRegionRank.do",
        },
        materialDesignerRank: {
            url: "materialDesignerRank.do",
            demo: true,
        },
        materialDesignerDepartmentRank: {
            url: "materialDesignerDepartmentRank.do",
            demo: true,
        },
        materialDesignerRegionRank: {
            url: "materialDesignerRegionRank.do",
            demo: true,
        },

        materialTypeReport: {
            url: "materialTypeReport.do",
            demo: true,
        },
        materialBrandReport: {
            url: "materialBrandReport.do",
            demo: true,
        },
        materialDepartmentReport: {
            url: "materialDepartmentReport.do",
            demo: true,
        },
        designerReport: {
            url: "designerReport.do",
        },
        designerDeportmentReport: {
            url: "designerDeportmentReport.do",
        },
        designerRegionReport: {
            url: "designerRegionReport.do",
        },
        countMaterialType: {
            url: "countMaterialType.do",
            demo: true,
        },
        countMaterialBrand: {
            url: "countMaterialBrand.do",
            demo: true,
        },
        countDesigner: {
            url: "countDesigner.do",
            demo: true,
        },
        countDesignerDepartment: {
            url: "countDesignerDepartment.do",
            demo: true,
        },
        countDesignerRegion: {
            url: "countDesignerRegion.do",
            demo: true,
        },

        reportCityCount: {
            url: "reportCityCount.do",
            demo: true,
        },
        queryDecoration7Construction: {
            url: "queryDecoration7Construction.do",
            demo: true,
        },
        queryDecoration7Achievement: {
            url: "queryDecoration7Achievement.do",
            type: "query",
            demo: true,
            tranargs: [{
                result: "paging-data",
                args: ["cs0", "cs1", "cs2", "cs3", "cs4", "cs5", "cs6", "cs7"]
            }],
        },
        querySales7Achievement: {
            url: "querySales7Achievement.do",
            type: "query",
            demo: true,
            tranargs: [{
                result: "paging-data",
                args: ["cs0", "cs1", "cs2", "cs3", "cs4", "cs5", "cs6", "cs7"]
            }],
        },
        queryUser7Achievement: {
            url: "queryUser7Achievement.do",
            type: "query",
            demo: true,
        },
        queryConstruction7Achievement: {
            url: "queryConstruction7Achievement.do",
        },
        queryApproval7Achievement: {
            url: "queryApproval7Achievement.do",
        },
        updateDecoration7Construction: {
            url: "updateDecoration7Construction.do",
            demo: true,
        },
        updateDecoration7Achievement: {
            url: "updateDecoration7Achievement.do",
            demo: true,
        },
        rankAddReduce: {
            url: "rankAddReduce.do",
            type: "query",
            tranargs: [{
                result: "addReduceRankVOs",
                args: ["total"]
            }],
        },

        // ---- 装修销售转化分析（analytics 子域，数据源 report.metric_decoration_daily）----
        queryDecorationFunnel: {
            url: "queryDecorationFunnel.do",
            demo: true,
        },
        queryDecorationStatusDist: {
            url: "queryDecorationStatusDist.do",
            demo: true,
        },
        queryDecorationSignTrend: {
            url: "queryDecorationSignTrend.do",
            demo: true,
        },
        queryDecorationTypeDist: {
            url: "queryDecorationTypeDist.do",
            demo: true,
        },
        refreshDecorationMetric: {
            url: "refreshDecorationMetric.do",
            demo: true,
        },

        // ---- 财务收款分析（数据源 report.metric_payment_daily）----
        queryPaymentTrend: {
            url: "queryPaymentTrend.do",
            demo: true,
        },
        queryPaymentTypeDist: {
            url: "queryPaymentTypeDist.do",
            demo: true,
        },
        refreshPaymentMetric: {
            url: "refreshPaymentMetric.do",
            demo: true,
        },

        // ---- D3 装修履约：施工指标（数据源 report.metric_construction_monthly）----
        queryConstructionStartFinishTrend: {
            url: "queryConstructionStartFinishTrend.do",
            demo: true,
        },
        queryConstructionPeriodTrend: {
            url: "queryConstructionPeriodTrend.do",
            demo: true,
        },
        queryConstructionOverdueDist: {
            url: "queryConstructionOverdueDist.do",
            demo: true,
        },
        refreshConstructionMetric: {
            url: "refreshConstructionMetric.do",
            demo: true,
        },

        // ---- D3 装修履约：报价偏差（数据源 report.metric_quotation_monthly）----
        queryQuotationSignTrend: {
            url: "queryQuotationSignTrend.do",
            demo: true,
        },
        refreshQuotationMetric: {
            url: "refreshQuotationMetric.do",
            demo: true,
        },

        // ---- D4 主材经营（数据源 report.metric_sales_monthly）----
        querySalesTrend: {
            url: "querySalesTrend.do",
            demo: true,
        },
        querySalesCategoryDist: {
            url: "querySalesCategoryDist.do",
            demo: true,
        },
        refreshSalesMetric: {
            url: "refreshSalesMetric.do",
            demo: true,
        },

        // ---- D1 营销获客：客源转化（数据源 report.metric_customer_monthly）----
        queryCustomerFunnelTrend: {
            url: "queryCustomerFunnelTrend.do",
            demo: true,
        },
        queryCustomerSourceDist: {
            url: "queryCustomerSourceDist.do",
            demo: true,
        },
        queryCustomerConvertTrend: {
            url: "queryCustomerConvertTrend.do",
            demo: true,
        },
        refreshCustomerMetric: {
            url: "refreshCustomerMetric.do",
            demo: true,
        },

        // ---- D6 仓储物流（数据源 report.metric_inventory_monthly）----
        queryInventoryInOutTrend: {
            url: "queryInventoryInOutTrend.do",
            demo: true,
        },
        queryInventoryTypeDist: {
            url: "queryInventoryTypeDist.do",
            demo: true,
        },
        refreshInventoryMetric: {
            url: "refreshInventoryMetric.do",
            demo: true,
        },

        // ---- D9 运营管理：审批效率（数据源 report.metric_approval_monthly）----
        queryApprovalTrend: {
            url: "queryApprovalTrend.do",
            demo: true,
        },
        queryApprovalTypeDist: {
            url: "queryApprovalTypeDist.do",
            demo: true,
        },
        refreshApprovalMetric: {
            url: "refreshApprovalMetric.do",
            demo: true,
        },

        // ---- D8 人力薪酬（数据源 report.metric_salary_monthly）----
        querySalaryMetricTrend: {
            url: "querySalaryMetricTrend.do",
            demo: true,
        },
        querySalaryWorkerTypeDist: {
            url: "querySalaryWorkerTypeDist.do",
            demo: true,
        },
        refreshSalaryMetric: {
            url: "refreshSalaryMetric.do",
            demo: true,
        },

        // ---- 阶段四·跨模块联动：一户全景穿透（实时查询，非汇总表）----
        queryOrderPanorama: {
            url: "queryOrderPanorama.do",
            demo: true,
        },

        // ---- 阶段四·跨模块联动：资金闭环（数据源 report.metric_funds_monthly）----
        queryFundsTrend: {
            url: "queryFundsTrend.do",
            demo: true,
        },
        refreshFundsMetric: {
            url: "refreshFundsMetric.do",
            demo: true,
        },

    }
});
;

/* ===== js/api/right.js ===== */
$.extend(api.index, {

});

$.extend(api, {
    right: {
        queryDecorationDesignDepartmentRightByUserId: {
            url: "queryDecorationDesignDepartmentRightByUserId.do",
            demo: true
        },
        queryDecorationSalesmanDepartmentRightByUserId: {
            url: "queryDecorationSalesmanDepartmentRightByUserId.do",
            demo: true
        },
        queryDecorationStatusRightByUserId: {
            url: "queryDecorationStatusRightByUserId.do",
            demo: true
        },

        updateDecorationDesignDepartmentRight: {
            url: "updateDecorationDesignDepartmentRight.do"
        },
        updateDecorationSalesmanDepartmentRight: {
            url: "updateDecorationSalesmanDepartmentRight.do"
        },
        updateDecorationStatusRight: {
            url: "updateDecorationStatusRight.do"
        },
        
        syncDecorationRight: {
            url: "syncDecorationRight.do"
        },

        queryRoleChainPageByRid: {
            url: "queryRoleChainPageByRid.do"
        },
        updateRoleChainPage: {
            url: "updateRoleChainPage.do"
        },

        queryBrandUserRightByUid: {
            url: "queryBrandUserRightByUid.do",
            demo: true
        },
        queryBrandUserRightForLogin: {
            url: "queryBrandUserRightForLogin.do",
            demo: true
        },
        updateBrandUserRight: {
            url: "updateBrandUserRight.do"
        },

        queryHouseSourceDepartmentRightByUserId: {
            url: "queryHouseSourceDepartmentRightByUserId.do"
        },
        updateHouseSourceDepartmentRight: {
            url: "updateHouseSourceDepartmentRight.do"
        },

        queryCustomerSourceDepartmentRightByUserId: {
            url: "queryCustomerSourceDepartmentRightByUserId.do"
        },
        updateCustomerSourceDepartmentRight: {
            url: "updateCustomerSourceDepartmentRight.do"
        },

        queryTaskUserRightByUserId: {
            url: "queryTaskUserRightByUserId.do"
        },
        updateTaskUserRight: {
            url: "updateTaskUserRight.do"
        },

        queryDecorationFunctionRightByName: {
            url: "queryDecorationFunctionRightByName.do"
        },
        updateDecorationFunctionRight: {
            url: "updateDecorationFunctionRight.do"
        },
        syncDecorationFunctionRight: {
            url: "syncDecorationFunctionRight.do"
        },

        queryProductionFunctionRightByName: {
            url: "queryProductionFunctionRightByName.do"
        },
        updateProductionFunctionRight: {
            url: "updateProductionFunctionRight.do"
        },

        queryPaymentFunctionRight: {
            url: "queryPaymentFunctionRight.do"
        },
        updatePaymentFunctionRight: {
            url: "updatePaymentFunctionRight.do"
        },

        querySalesFunctionRightByName: {
            url: "querySalesFunctionRightByName.do"
        },
        updateSalesFunctionRight: {
            url: "updateSalesFunctionRight.do"
        },

        queryConstructionFunctionRightByName: {
            url: "queryConstructionFunctionRightByName.do"
        },
        updateConstructionFunctionRight: {
            url: "updateConstructionFunctionRight.do"
        },
        syncConstructionFunctionRight: {
            url: "syncConstructionFunctionRight.do"
        },

        queryCustomerFunctionRight: {
            url: "queryCustomerFunctionRight.do"
        },
        updateCustomerFunctionRight: {
            url: "updateCustomerFunctionRight.do"
        },
        syncCustomerFunctionRight: {
            url: "syncCustomerFunctionRight.do"
        },

        querySalesDeliveryStatusRight: {
            url: "querySalesDeliveryStatusRight.do",
            type: "query",
            tranargs: [{
                result: "salesDeliveryStatusRights",
                args: ["crate"]
            }]
        },
        updateSalesDeliveryStatusRight: {
            url: "updateSalesDeliveryStatusRight.do",
            type: "update",
            tranargs: {
                args: ["salesDeliveryStatusRights.crate"]
            }
        },

        queryQuotationFunctionRight: {
            url: "queryQuotationFunctionRight.do"
        },
        updateQuotationFunctionRight: {
            url: "updateQuotationFunctionRight.do"
        },

        queryUserFunctionRight: {
            url: "queryUserFunctionRight.do"
        },
        updateUserFunctionRight: {
            url: "updateUserFunctionRight.do"
        },

        queryApprovalFunctionRight: {
            url: "queryApprovalFunctionRight.do"
        },
        updateApprovalFunctionRight: {
            url: "updateApprovalFunctionRight.do"
        },

        querySelectionItemStatusRight: {
            url: "querySelectionItemStatusRight.do"
        },
        updateSelectionItemStatusRight: {
            url: "updateSelectionItemStatusRight.do"
        },

    }
});
;

/* ===== js/api/salary.js ===== */
$.extend(api.index, {
    designerSalaryIndex: {
        url: "/views/salary/designerSalary.html"
    },
    designerBalanceSalaryIndex: {
        url: "/views/salary/designerBalanceSalary.html"
    },
    designerOutsideSalaryIndex: {
        url: "/views/salary/designerOutsideSalary.html"
    },
    designerDeductSalaryIndex: {
        url: "/views/salary/designerDeductSalary.html"
    },
    venderBalanceIndex: {
        url: "/views/salary/venderBalance.html"
    },
    workerSalaryIndex: {
        url: "/views/salary/workerSalary.html"
    },
    workerBaseSalaryScheduleIndex: {
        url: "/views/salary/workerBaseSalarySchedule.html"
    },
    workerBaseSalaryScheduleDetailIndex: {
        url: "/views/salary/workerBaseSalaryScheduleDetail.html"
    },
    workerDeductSalaryScheduleDetailIndex: {
        url: "/views/salary/workerDeductSalaryScheduleDetail.html"
    },
    workerBaseSalaryIndex: {
        url: "/views/salary/workerBaseSalary.html"
    },
    workerDeductSalaryIndex: {
        url: "/views/salary/workerDeductSalary.html"
    },
    workerDetailIndex: {
        url: "/views/salary/workerDetail.html"
    },
});

$.extend(api, {
    salary: {

        pageWorkerSalary: {
            url: "pageWorkerSalary.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money", "deposit", "salary"],
            }, {
                result: "paging-data-decoration-house",
                args: ["totalArea"],
            }]
        },
        pageWorkerSalaryByUserId: {
            url: "pageWorkerSalaryByUserId.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money", "deposit", "salary"]
            }]
        },
        queryWorkerSalary: {
            url: "queryWorkerSalary.do",
            type: "query",
            tranargs: [{
                result: "workerSalarys",
                args: ["money", "deposit", "salary"]
            }]
        },
        queryWorkerSalaryByWsid: {
            url: "queryWorkerSalaryByWsid.do",
            type: "query",
            tranargs: [{
                result: "workerSalary",
                args: ["money", "deposit", "salary"]
            }]
        },
        queryWorkerSalaryByOrderId: {
            url: "queryWorkerSalaryByOrderId.do",
            type: "query",
            tranargs: [{
                result: "workerSalarys",
                args: ["money", "deposit", "salary"]
            }]
        },
        addWorkerSalary: {
            url: "addWorkerSalary.do",
            type: "update",
            tranargs: {
                args: ["workerSalary.money"]
            }
        },
        updateWorkerSalary: {
            url: "updateWorkerSalary.do",
            type: "update",
            tranargs: {
                args: ["workerSalary.money"]
            }
        },
        cutWorkerSalary: {
            url: "cutWorkerSalary.do",
            type: "update",
            tranargs: {
                args: ["workerSalary.money"]
            }
        },
        tranWorkerSalary: {
            url: "tranWorkerSalary.do",
            type: "update",
            tranargs: {
                args: ["workerSalary.money"]
            }
        },
        payWorkerSalary: {
            url: "payWorkerSalary.do",
            type: "update",
            tranargs: {
                args: ["workerSalary.money"]
            }
        },
        adoptWorkerSalary: {
            url: "adoptWorkerSalary.do"
        },
        rejectWorkerSalary: {
            url: "rejectWorkerSalary.do"
        },
        checkWsorkerSalary: {
            url: "checkWsorkerSalary.do"
        },
        deleteWorkerSalary: {
            url: "deleteWorkerSalary.do"
        },
        batchImportWorkerSalary: {
            url: "batchImportWorkerSalary.do"
        },
        importWorkerSalary: {
            url: "importWorkerSalary.do"
        },
        sendWorkerSalary: {
            url: "sendWorkerSalary.do"
        },
        cancelWorkerSalary: {
            url: "cancelWorkerSalary.do"
        },
        batchWorkerSalary: {
            url: "batchWorkerSalary.do"
        },
        adoptWorkerSalaryForTimeRange: {
            url: "adoptWorkerSalaryForTimeRange.do"
        },

        pageDesignerSalary: {
            url: "pageDesignerSalary.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["designerSalary.money"]
            }]
        },
        addDesignerSalary: {
            url: "addDesignerSalary.do",
            type: "update",
            tranargs: {
                args: ["designerSalary.money"]
            }
        },
        updateDesignerSalary: {
            url: "updateDesignerSalary.do",
            type: "update",
            tranargs: {
                args: ["designerSalary.money"]
            }
        },
        adoptDesignerSalary: {
            url: "adoptDesignerSalary.do"
        },
        rejectDesignerSalary: {
            url: "rejectDesignerSalary.do"
        },
        deleteDesignerSalary: {
            url: "deleteDesignerSalary.do"
        },

        pageWorkerBalance: {
            url: "pageWorkerBalance.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["deposit", "salary", "toplimit"]
            }]
        },
        updateWorkerBalance: {
            url: "updateWorkerBalance.do",
            type: "update",
            tranargs: {
                args: ["workerBalance.toplimit"]
            }
        },
        addWorkerBalance: {
            url: "addWorkerBalance.do"
        },
        collectWorkerDeposit: {
            url: "collectWorkerDeposit.do",
            type: "update",
            tranargs: {
                args: ["workerSalary.money"]
            }
        },
        drawWorkerDeposit: {
            url: "drawWorkerDeposit.do",
            type: "update",
            tranargs: {
                args: ["workerSalary.money"]
            }
        },

        pageSalary: {
            url: "pageSalary.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money"]
            }]
        },
        addSalary: {
            url: "addSalary.do",
            type: "update",
            tranargs: {
                args: ["salary.money"]
            }
        },
        passSalary: {
            url: "passSalary.do"
        },
        rejectSalary: {
            url: "rejectSalary.do"
        },
        cancelSalary: {
            url: "cancelSalary.do"
        },

        pageWithhold: {
            url: "pageWithhold.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money"]
            }]
        },
        queryWithhold: {
            url: "queryWithhold.do",
            type: "query",
            tranargs: [{
                result: "withholds",
                args: ["money"]
            }]
        },
        addWithhold: {
            url: "addWithhold.do",
            type: "update",
            tranargs: {
                args: ["withhold.money"]
            }
        },
        updateWithholdForStatus: {
            url: "updateWithholdForStatus.do"
        },

        querySalaryDrawing: {
            url: "querySalaryDrawing.do"
        },

        addSalaryDrawing: {
            url: "addSalaryDrawing.do",
            server: "salary",
            intercept: true
        },

        deleteSalaryDrawing: {
            url: "deleteSalaryDrawing.do",
            server: "salary"
        },

        pageDecorationSalary: {
            url: "pageDecorationSalary.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money", "rate"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, ]
        },

        pageMaterialSalary: {
            url: "pageMaterialSalary.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money", "rate"]
            }, {
                result: "paging-data-decoration",
                args: ["orderTotalPrice", "quotationPrice", "couponCut", "thingCut", "factPrice", "precontractPrice", "notSalesmanRate", "discount"]
            }, {
                result: "paging-data-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
    }
});
;

/* ===== js/api/system.js ===== */
$.extend(api.index, {
    cityIndex: {
        url: "/views/system/city.html"
    },
    cityProperIndex: {
        url: "/views/system/cityProper.html"
    },
    regionIndex: {
        url: "/views/system/region.html"
    },
    roleIndex: {
        url: "/views/system/role.html"
    },
    roleActionIndex: {
        url: "/views/system/roleRight.html"
    },
    subFunctionActionIndex: {
        url: "/views/system/subFunctionAction.html"
    },
    userProfile: {
        url: "/views/system/userProfile.html"
    },
    changePasswordIndex: {
        url: "/views/system/password2change.html"
    },
    resetPasswordIndex: {
        url: "/views/system/password2reset.html"
    },
    versionIndex: {
        url: "/version.html"
    },
    faqIndex: {
        url: "/faq.html"
    },
    homeIndex: {
        url: "/home-antv.html"
    },
    companyConfig: {
        url: "/views/system/companyConfig.html"
    },
    license: {
        url: "/license.html"
    },
    famewall: {
        url: "/famewall.html"
    },
    roleModule: {
        url: "/views/system/module4role.html"
    },
    userModule: {
        url: "/views/system/module4user.html"
    },
    cityProperPartnerIndex: {
        url: '/views/system/cityProperPartner.html'
    },
    company4paramsIndex: {
        url: '/views/system/company4params.html'
    }

});

$.extend(api, {
    system: {
        pageCity: {
            url: "pageCity.do",
            demo: true
        },
        queryCity: {
            url: "queryCity.do",
            demo: true
        },
        queryCityByCid: {
            url: "queryCityByCid.do"
        },
        queryCityByRid: {
            url: "queryCityByRid.do",
            demo: true
        },
        addCity: {
            url: "addCity.do",
            server: "communion"
        },
        updateCity: {
            url: "updateCity.do",
            server: "communion"
        },
        updateCityForPosition: {
            url: "updateCityForPosition.do",
            server: "communion"
        },

        deleteCity: {
            url: "deleteCity.do",
            server: "communion"
        },

        pageCityProper: {
            url: "pageCityProper.do",
            demo: true
        },
        queryCityProper: {
            url: "queryCityProper.do"
        },
        queryCityProperByCpid: {
            url: "queryCityProperByCpid.do"
        },
        queryCityProperByCid: {
            url: "queryCityProperByCid.do",
            demo: true
        },
        addCityProper: {
            url: "addCityProper.do",
            server: "communion"
        },
        updateCityProper: {
            url: "updateCityProper.do",
            server: "communion"
        },
        updateCityProperForPosition: {
            url: "updateCityProperForPosition.do",
            server: "communion"
        },
        deleteCityProper: {
            url: "deleteCityProper.do",
            server: "communion"
        },
        queryCityProperPartner: {
            url: "queryCityProperPartner.do",
        },
        addCityProperPartner: {
            url: "addCityProperPartner.do",
            server: "communion"
        },
        deleteCityProperPartner: {
            url: "deleteCityProperPartner.do",
            server: "communion"
        },

        pageRegion: {
            url: "pageRegion.do",
            demo: true
        },
        queryRegion: {
            url: "queryRegion.do",
            demo: true
        },
        queryRegionByRid: {
            url: "queryRegionByRid.do"
        },
        addRegion: {
            url: "addRegion.do",
            server: "communion"
        },
        updateRegion: {
            url: "updateRegion.do",
            server: "communion"
        },
        deleteRegion: {
            url: "deleteRegion.do",
            server: "communion"
        },

        pageRole: {
            url: "pageRole.do",
            demo: true
        },
        pageRoleByMid: {
            url: "pageRoleByMid.do",
            demo: true
        },
        queryRole: {
            url: "queryRole.do",
            demo: true
        },
        queryRoleById: {
            url: "queryRoleById.do"
        },
        queryRoleByName: {
            url: "queryRoleByName.do"
        },
        addRole: {
            url: "addRole.do",
            server: "communion"
        },
        updateRole: {
            url: "updateRole.do",
            server: "communion"
        },
        deleteRoleByRid: {
            url: "deleteRoleByRid.do",
            server: "communion"
        },

        pageModule: {
            url: "pageModule.do",
            demo: true
        },
        queryModule: {
            url: "queryModule.do",
            demo: true
        },
        queryModuleForLogin: {
            url: "queryModuleForLogin.do",
            demo: true
        },
        queryModuleForLink: {
            url: "queryModuleForLink.do",
            demo: true
        },
        queryModuleByUserId: {
            url: "queryModuleByUserId.do",
            demo: true
        },
        queryModuleByRid: {
            url: "queryModuleByRid.do",
            demo: true
        },
        queryModuleByFatherModule: {
            url: "queryModuleByFatherModule.do",
            demo: true
        },
        checkModule: {
            url: "checkModule.do",
            demo: true,
            intercept: true,
        },
        addModule: {
            url: "addModule.do",
            server: "communion"
        },
        updateModule: {
            url: "updateModule.do",
            server: "communion"
        },
        updateRoleModule: {
            url: "updateRoleModule.do",
            server: "communion",
            intercept: true,
        },
        updateRoleModuleByRid: {
            url: "updateRoleModuleByRid.do",
            server: "communion"
        },
        syncRoleModule: {
            url: "syncRoleModule.do",
            server: "communion",
        },
        deleteModule: {
            url: "deleteModule.do",
            server: "communion"
        },

        queryOperation: {
            url: "queryOperation.do",
            demo: true
        },
        pageOperation: {
            url: "pageOperation.do",
            demo: true
        },
        queryOperationForLogin: {
            url: "queryOperationForLogin.do",
            demo: true
        },
        queryOperationByUserId: {
            url: "queryOperationByUserId.do",
            demo: true
        },
        queryOperationByRid: {
            url: "queryOperationByRid.do",
            demo: true
        },
        addOperation: {
            url: "addOperation.do",
            server: "communion"
        },
        updateOpperation: {
            url: "updateOpperation.do",
            server: "communion"
        },
        updateRoleOperation: {
            url: "updateRoleOperation.do",
            server: "communion",
            intercept: true,
        },
        updateRoleOperationByRid: {
            url: "updateRoleOperationByRid.do",
            server: "communion"
        },
        updateRoleOperationByUserId: {
            url: "updateRoleOperationByUserId.do",
            server: "communion"
        },
        deleteOperation: {
            url: "deleteOperation.do",
            server: "communion"
        },
        deleteRoleOperation: {
            url: "deleteRoleOperation.do",
            server: "communion",
            intercept: true,
        },
        syncRoleOperation: {
            url: "syncRoleOperation.do",
            server: "communion",
        },

        queryFunctionByModuleId: {
            url: "queryFunctionByModuleId.do",
            demo: true
        },

        queryRoleRight: {
            url: "queryRoleRight.do",
            demo: true
        },
        updateRoleRight: {
            url: "updateRoleRight.do",
            server: "communion"
        },

        querySubFunctionByFunctionId: {
            url: "querySubFunctionByFunctionId.do",
            demo: true
        },
        querySubFunctionLikeName: {
            url: "querySubFunctionLikeName.do"
        },

        pageSubFunctionAction: {
            url: "pageSubFunctionAction.do",
            demo: true
        },
        querySubFunctionActionByName: {
            url: "querySubFunctionActionByName.do"
        },
        addSubFunctionAction: {
            url: "addSubFunctionAction.do",
            server: "communion"
        },
        updateSubFunctionAction: {
            url: "updateSubFunctionAction.do",
            server: "communion"
        },
        deleteSubFunctionAction: {
            url: "deleteSubFunctionAction.do",
            server: "communion"
        },

        pageApproveUser: {
            url: "pageApproveUser.do",
            demo: true
        },
        queryApproveUserForNameByType: {
            url: "queryApproveUserForNameByType.do"
        },
        addApproveUser: {
            url: "addApproveUser.do"
        },
        updateApproveUser: {
            url: "updateApproveUser.do"
        },
        deleteApproveUser: {
            url: "deleteApproveUser.do"
        },

        pageSystemConfig: {
            url: "pageSystemConfig.do"
        },
        querySystemConfigByCid: {
            url: "querySystemConfigByCid.do"
        },
        querySystemConfigByGroup: {
            url: "querySystemConfigByGroup.do"
        },
        querySystemConfigByKey: {
            url: "querySystemConfigByKey.do"
        },
        addSystemConfig: {
            url: "addSystemConfig.do",
            server: "communion"
        },
        deleteSystemConfig: {
            url: "deleteSystemConfig.do",
            server: "communion"
        },
        updateSystemConfig: {
            url: "updateSystemConfig.do",
            server: "communion"
        },

        pageDuty: {
            url: "pageDuty.do",
            demo: true
        },
        queryDuty: {
            url: "queryDuty.do"
        },
        addDuty: {
            url: "addDuty.do",
            server: "communion"
        },
        updateDuty: {
            url: "updateDuty.do",
            server: "communion"
        },
        updateDutyForStatus: {
            url: "updateDutyForStatus.do",
            server: "communion"
        },
        queryDutyByDtid: {
            url: "queryDutyByDtid.do"
        },
        queryDutyByName: {
            url: "queryDutyByName.do"
        },

        pageCompany: {
            url: "pageCompany.do",
            demo: true
        },
        queryCompany: {
            url: "queryCompany.do"
        },
        queryCompanyByCid: {
            url: "queryCompanyByCid.do"
        },
        addCompany: {
            url: "addCompany.do",
            server: "communion"
        },
        updateCompany: {
            url: "updateCompany.do",
            server: "communion"
        },
        updateCompanyForStatus: {
            url: "updateCompanyForStatus.do",
            server: "communion"
        },

        queryServer: {
            url: "queryServer.do",
            server: "communion"
        },

        pageOrganization: {
            url: "pageOrganization.do",
            server: "communion"
        },
        updateOrganization: {
            url: "updateOrganization.do",
            server: "communion"
        },
        updateOrganizationForStatus: {
            url: "updateOrganizationForStatus.do",
            server: "communion"
        },
        queryOrganization: {
            url: "queryOrganization.do"
        },
        addOrganization: {
            url: "addOrganization.do",
            server: "communion"
        },
        queryOperationForSelf: {
            url: "queryOperationForSelf.do"
        },
    }
});

$.extend(api, {
    upgrade: {

        pageUpgrade: {
            url: "pageUpgrade.do"
        },
        queryUpgrade: {
            url: "queryUpgrade.do"
        },
        matchUpgrade: {
            url: "matchUpgrade.do",
            intercept: true
        },
        addUpgrade: {
            url: "addUpgrade.do",
            server: "communion"
        },
        updateUpgradeForStatus: {
            url: "updateUpgradeForStatus.do",
            server: "communion"
        },
        deleteUpgrade: {
            url: "deleteUpgrade.do",
            server: "communion"
        },
        pageVersion: {
            url: "pageVersion.do"
        },
        queryVersion: {
            url: "queryVersion.do"
        },
        addVersion: {
            url: "addVersion.do",
            server: "communion"
        },
        updateVersion: {
            url: "updateVersion.do",
            server: "communion"
        },
        updateVersionForStatus: {
            url: "updateVersionForStatus.do",
            server: "communion"
        },
        deleteVersion: {
            url: "deleteVersion.do",
            server: "communion"
        },
        generatePostSignature: {
            url: "generatePostSignature.do"
        },
        getOssStsToken: {
            url: "getOssStsToken.do"
        },
        getProgressiveImage: {
            url: "getProgressiveImage.do"
        }
    }
});

$.extend(api, {
    home: {
        library: {
            url: "library",
            server: "library",
            intercept: true
        }
    }
});
;

/* ===== js/api/production.js ===== */

$.extend(api.index, {

	productionIndex : {
		url : "views/production/production.html"
	},
	productionPictureIndex : {
		url : "views/production/productionPicture.html"
	},
	productionSalesIndex : {
		url : "views/production/production2bind.html"
	},
	puotationIndex : {
		url : "views/production/puotation.html"
	},
	createPutationIndex : {
		url : "views/production/puotation2create.html"
	},
	addPuotationItemIndex : {
		url : "views/production/puotationItem2add.html"
	},
	puotationItemIndex : {
		url : "views/production/puotationItem.html"
	},
	outsourceIndex : {
		url : "views/production/outsource.html"
	},
	pageOutsourceIndex : {
		url : "views/production/outsource4view.html"
	},
	outsourceItemIndex : {
		url : "views/production/outsourceItem.html"
	},
	hardwareIndex : {
		url : "views/production/hardware.html"
	},
	hardwareCreateIndex : {
		url : "views/production/hardware2create.html"
	},
	hardwareItemIndex : {
		url : "views/production/hardwareItem.html"
	},
	productionPlanIndex : {
		url : "views/production/productionPlan.html"
	},
	productionPlanCreateIndex : {
		url : "views/production/productionPlan2create.html"
	},
	productionPlanItemIndex : {
		url : "views/production/productionPlanItem.html"
	},
	productionPlanDetailIndex : {
		url : "views/production/productionPlan4detail.html"
	},

});

$.extend(api.ds, {

});
$.extend(api,{production:{
	pageQuoteItem :{url:"pageQuoteItem.do",
		type: "query",
		tranargs: [{
			result:"paging-data",
			args:["unitprice"]
		}]},
	queryQuoteItemByPinyin : {url:"queryQuoteItemByPinyin.do",
		type: "query",
		tranargs: [{
			result:"quoteItems",
			args:["unitprice"]
		}]},
	addQuoteItem : {
		url:"addQuoteItem.do",
		type:"update",
		tranargs:{
			args: ["quoteItem.unitprice"]
		}},
	updateQuoteItem : {url :"updateQuoteItem.do",
		type:"update",
		tranargs:{
			args: ["quoteItem.unitprice"]
		}},
	updateQuoteItemForStatus : {url:"updateQuoteItemForStatus.do"},

	pageQuoteType:{url:"pageQuoteType.do"},
	queryQuoteType:{url:"queryQuoteType.do"},
	addQuoteType:{url:"addQuoteType.do"},
	updateQuoteType:{url:"updateQuoteType.do"},
	updateQuoteTypeForStatus:{url:"updateQuoteTypeForStatus.do"},

	pageWorkplan :{url:"pageWorkplan.do"},
	queryWorkplan :{url:"queryWorkplan.do"},
	queryWorkplanByWsid :{url:"queryWorkplanByWsid.do"},
	addWorkplan :{url:"addWorkplan.do"},
	updateWorkplan :{url:"updateWorkplan.do"},
	updateWorkplanForStatus :{url:"updateWorkplanForStatus.do"},

	pageWorkshop :{url:"pageWorkshop.do"},
	queryWorkshop : {url:"queryWorkshop.do"},
	addWorkshop : {url:"addWorkshop.do"},
	updateWorkshop : {url :"updateWorkshop.do"},
	updateWorkshopForStatus : {url:"updateWorkshopForStatus.do"},

	pageWorkflow: {url: "pageWorkflow.do"},
	queryWorkflow:{url:"queryWorkflow.do"},
	addWorkflow:{url:"addWorkflow.do"},
	updateWorkflow: {url: "updateWorkflow.do"},
	updateWorkflowForStatus:{url:"updateWorkflowForStatus.do"},
	queryWorkflowPlanByWfid:{url:"queryWorkflowPlanByWfid.do"},
	queryWorkflowPlanByWpid:{url:"queryWorkflowPlanByWpid.do"},
	updateWorkflowPlan:{url:"updateWorkflowPlan.do"},

	pageProduction:{url:"pageProduction.do",
		type: "query",
		tranargs: [{
			result: "paging-data",
			args: ["total","timeLimit"]
		}]
	},
	addProduction:{url:"addProduction.do",
		type: "update",
		tranargs: {
			args: ["production.total","production.timeLimit"]
		}
	},
	upholdProduction:{url:"upholdProduction.do",
		type: "update",
		tranargs: {
			args: ["production.total","production.timeLimit"]
		}
	},
	queryProductionByPno:{url:"queryProductionByPno.do"},

	addPuotation:{url:"addPuotation.do",
		type: "update",
		tranargs: {
			args: ["puotationItems.height", "puotationItems.num", "puotationItems.thick",
				"puotationItems.total", "puotationItems.unitPrice", "puotationItems.width",
				"puotation.discount","puotation.total"]
		}},
	addPuotationItem:{url:"addPuotationItem.do",
		type: "update",
		tranargs: {
			args: ["puotationItem.height", "puotationItem.num", "puotationItem.thick",
				"puotationItem.total", "puotationItem.unitPrice", "puotationItem.width"]
		}},
	queryPuotationItemByQid:{url:"queryPuotationItemByQid.do",
		type: "query",
		tranargs: [{
			result:"puotationItems",
			args:["height","num","thick","total","unitPrice","width"]
		}]},
	queryPuotationByPid:{url:"queryPuotationByPid.do",
		type: "query",
		tranargs: [{
			result:"puotations",
			args:["discount","total"]
		}]},
	updatePuotation:{url:"updatePuotation.do"},
	updatePuotationForAdvance:{url:"updatePuotationForAdvance.do",
		type: "update",
		tranargs: {
			args: ["puotation.discount", "puotation.total"]
		}},
	tranProduction:{url:"tranProduction.do"},
	updatePuotationForDefault:{url:"updatePuotationForDefault.do"},
	deletePuotation:{url:"deletePuotation.do"},
	deletePuotationItem:{url:"deletePuotationItem.do"},

	pageProductionPlan:{url:"pageProductionPlan.do",
		type: "query",
		tranargs: [{
			result: "paging-data",
			args: ["timeLimit"]
		}]
	},
	pageProductionPlanItemByPpid:{url:"pageProductionPlanItemByPpid.do",
		type: "query",
		tranargs: [{
			result: "paging-data",
			args: ["height","width","thick","unitprice","num","total"]
		}]
	},
	queryProductionPlanByPid:{url:"queryProductionPlanByPid.do",
		type: "query",
		tranargs: [{
			result: "productionPlans",
			args: ["timeLimit"]
		}]
	},
	queryProductionPlanByNo:{url:"queryProductionPlanByNo.do"},
	addProductionPlan:{url:"addProductionPlan.do",
		type: "update",
		tranargs: {
			args: [
				"productionPlan.timeLimit"
			]
		}
	},
	addProductionPlanItem:{url:"addProductionPlanItem.do",
		type: "update",
		tranargs: {
			args: [
				"productionPlanItem.height","productionPlanItem.width",
				"productionPlanItem.thick", "productionPlanItem.unitprice",
				"productionPlanItem.num","productionPlanItem.total"
			]
		}
	},
	addProductionWorkPlan:{url:"addProductionWorkPlan.do"},
	updateProductionPlan:{url:"updateProductionPlan.do"},
	updateProductionPlanForStatus:{url:"updateProductionPlanForStatus.do"},
	deleteProductionPlanItem:{url:"deleteProductionPlanItem.do"},

	pageHardware :{url:"pageHardware.do",
		type: "query",
		tranargs: [{
			result:"paging-data",
			args:["timeLimit"]
		}]},
	queryHardwareByPid :{url:"queryHardwareByPid.do",
		type: "query",
		tranargs: [{
			result:"hardwares",
			args:["timeLimit"]
		}]},
	addHardware :{url:"addHardware.do",
		type:"update",
		tranargs:{
			args: ["hardware.timeLimit"]
		}},
	updateHardware :{url:"updateHardware.do"},
	instoreHardware:{url:"instoreHardware.do"},
	finishHardware:{url:"finishHardware.do"},
	deleteHardware :{url:"deleteHardware.do"},
	pageHardwareItemByHid :{url:"pageHardwareItemByHid.do",
		type: "query",
		tranargs: [{
			result:"paging-data",
			args:["num","total","unitprice"]
		}]},
	addHardwareItem :{url:"addHardwareItem.do",
		type:"update",
		tranargs:{
			args: ["hardwareItems.num","hardwareItems.total","hardwareItems.unitprice"]
		}},
	deleteHardwareItem :{url:"deleteHardwareItem.do"},

	pageOutsource:{url:"pageOutsource.do",
		type: "query",
		tranargs: [{
			result:"paging-data",
			args:["timeLimit"]
		}]},
	pageOutsourceItemByOid:{url:"pageOutsourceItemByOid.do",
		type:"query",
		tranargs:[{
			result:"paging-data",
			args: ["width","height","thick","unitprice","num","total"]
		}]},
	addOutsource:{url:"addOutsource.do",
		type:"update",
		tranargs:{
			args: ["outsource.timeLimit"]
		}},
	addOutsourceItem:{
		url:"addOutsourceItem.do",
		type:"update",
		tranargs:{
			args: ["outsourceItems.width","outsourceItems.height","outsourceItems.thick",
				"outsourceItems.unitprice","outsourceItems.num","outsourceItems.total"]
		}},
	queryOutsourceByPid:{url:"queryOutsourceByPid.do",
		type: "query",
		tranargs: [{
			result:"outsources",
			args:["timeLimit"]
		}]},
	pageOutsourceForSupplier:{url:"pageOutsourceForSupplier.do",
		type: "query",
		tranargs: [{
			result:"paging-data",
			args:["timeLimit"]
		}]},
	updateOutsource:{url:"updateOutsource.do",
		type:"update",
		tranargs:{
			args: ["outsource.timeLimit"]
		}},
	receiptOutsource:{url:"receiptOutsource.do"},
	confirmOutsource:{url:"confirmOutsource.do"},
	finishOutsource:{url:"finishOutsource.do"},
	deleteOutsource:{url:"deleteOutsource.do"},
	deleteOutsourceItem:{url:"deleteOutsourceItem.do"},
	deleteProductionWorkPlan :{url:"deleteProductionWorkPlan.do"},

	pageTranpack:{url:"pageTranpack.do"},
	queryTranpackByPid:{url:"queryTranpackByPid.do"},
	packTranpackForOutsource:{url:"packTranpackForOutsource.do"},
	packTranpackForHardware:{url:"packTranpackForHardware.do"},
	packTranpackForPlan:{url:"packTranpackForPlan.do"},
	instoreTranpack:{url:"instoreTranpack.do"},
	planTranPack:{url:"planTranPack.do"},
	tranTranpack:{url:"tranTranpack.do"},
	mountTranpack:{url:"mountTranpack.do"},
	completeTranpack:{url:"completeTranpack.do"},
	lossTranpack:{url:"lossTranpack.do"},
	queryProductionPictureByPid:{url:"queryProductionPictureByPid.do"},
	addProductionPicture:{url:"addProductionPicture.do"},
	deleteProductionPicture:{url:"deleteProductionPicture.do"},

	queryProductionSalesByPid:{url:"queryProductionSalesByPid.do"},
	bindProductionSales:{url:"bindProductionSales.do"},
	queryProductionUserWorkFlowByPwfid:{url:"queryProductionUserWorkFlowByPwfid.do"},
	queryProductionWorkPlanByPpid : {url:"queryProductionWorkPlanByPpid.do"},
	queryProductionWorkFlowByPwpid : {url : "queryProductionWorkFlowByPwpid.do"},
	queryProductionWorkFlowByPwpidAWfid : {url : "queryProductionWorkFlowByPwpidAWfid.do"},
	operateProductionWorkFlow : {url : "operateProductionWorkFlow.do"},
	queryProductionUserWorkFlowsByPwfid:{url:"queryProductionUserWorkFlowsByPwfid.do"},
	updateProduction: {url: "updateProduction.do"},
	updateProductionForAdvance: {url: "updateProductionForAdvance.do",
		type: "update",
		tranargs: {
			args: ["production.timeLimit"]
		}
	},
	designProduction: {url: "designProduction.do"},
	splitProduction: {url: "splitProduction.do"},
	instoreProduction: {url: "instoreProduction.do"},
	planProduction: {url: "planProduction.do"},
	mountProduction: {url: "mountProduction.do"},
	finishProduction: {url: "finishProduction.do"},
	terminalProduction: {url: "terminalProduction.do"},
	finishProductionPlan: {url: "finishProductionPlan.do"},
	finishProductionWorkPlan: {url: "finishProductionWorkPlan.do"},
	queryProductionFunction: {url: "queryProductionFunction.do"},
    queryProductionFunctionByName: {url: "queryProductionFunctionByName.do"},
}});
;

/* ===== js/api/ds.js ===== */
$.extend(api, {
    ds: {
        approval: {
            url: "ds/approval.json",
            demo: true,
            cache: "jsonapproval"
        },
        balance: {
            url: "ds/balance.json",
            demo: true,
            cache: "jsonbalance"
        },
        construction: {
            url: "ds/construction.json",
            demo: true,
            cache: "jsonconstruction"
        },
        decoration: {
            url: "ds/decoration.json",
            demo: true,
            cache: "jsondecoration"
        },
        department: {
            url: "ds/department.json",
            demo: true,
            cache: "jsondepartment"
        },
        information: {
            url: "ds/information.json",
            demo: true,
            cache: "jsoninformation"
        },
        payment: {
            url: "ds/payment.json",
            demo: true,
            cache: "jsonpayment"
        },
        personel: {
            url: "ds/personel.json",
            demo: true,
            cache: "jsonpersonel"
        },
        salary: {
            url: "ds/salary.json",
            demo: true,
            cache: "jsonsalary"
        },
        data: {
            url: "ds/data.json",
            demo: true,
            cache: "jsondata"
        },
        quotation: {
            url: "ds/quotation.json",
            demo: true,
            cache: "jsonquotation"
        },
        building: {
            url: "ds/building.json",
            demo: true,
            cache: "jsonbuilding"
        },
        production: {
            url: "ds/production.json",
            demo: true,
            cache: "jsonproduction"
        },
        store: {
            url: "ds/store.json",
            demo: true,
            cache: "jsonstore"
        },
        market: {
            url: "ds/market.json",
            demo: true,
            cache: "jsonmarket"
        },
        sales: {
            url: "ds/sales.json",
            demo: true,
            cache: "jsonsales"
        },
        help: {
            url: "ds/help.json",
            demo: true,
            cache: "jsonhelp"
        },
        system: {
            url: "ds/system.json",
            demo: true,
            cache: "jsonsystem"
        },
        material: {
            url: "ds/material.json",
            demo: true,
            cache: "jsonmaterial"
        },
        customer: {
            url: "ds/customer.json",
            demo: true,
            cache: "jsoncustomer"
        }
    }
});
;

/* ===== js/api/building.js ===== */
$.extend(api.index, {
    building: {
        url: "/views/building/building.html"
    },
    buildingSchedule: {
        url: "/views/building/buildingSchedule.html"
    },
    houseSource: {
        url: "/views/building/houseSource.html"
    },
    houseSourceAdvance: {
        url: "/views/building/houseSourceAdvance.html"
    },
    houseSourcePool: {
        url: "/views/building/houseSourcePool.html"
    },
    houseSourceQuery: {
        url: "/views/building/houseSourceQuery.html"
    },
    buildingCustomer: {
        url: "/views/building/buildingCustomer.html"
    },
    houseSourceDetail: {
        url: "/views/building/houseSourceDetail.html"
    },
    buildingRecord: {
        url: "/views/building/buildingRecord.html"
    },
});

$.extend(api, {
    building: {
        pageBuildingHouse: {
            url: "pageBuildingHouse.do"
        },
        pageBuildingHouseForFollower: {
            url: "pageBuildingHouseForFollower.do"
        },
        pageBuildingHouseForAdvance: {
            url: "pageBuildingHouseForAdvance.do"
        },
        queryBuildingHouseByHsid: {
            url: "queryBuildingHouseByHsid.do"
        },
        queryBuildingHouseByNo: {
            url: "queryBuildingHouseByNo.do"
        },
        checkBuildingHouse: {
            url: "checkBuildingHouse.do"
        },
        addBuildingHouse: {
            url: "addBuildingHouse.do"
        },
        takeBuildingHouse: {
            url: "takeBuildingHouse.do"
        },
        updateBuildingHouse: {
            url: "updateBuildingHouse.do"
        },
        updateBuildingHouseForBelong: {
            url: "updateBuildingHouseForBelong.do"
        },
        updateBuildingHouseForKeyer: {
            url: "updateBuildingHouseForKeyer.do"
        },
        updateBuildingHouseForStatus: {
            url: "updateBuildingHouseForStatus.do"
        },
        updateBuildingHouseForPath: {
            url: "updateBuildingHouseForPath.do"
        },

        pageBuildingCustomer: {
            url: "pageBuildingCustomer.do"
        },
        queryBuildingCustomerByCsid: {
            url: "queryBuildingCustomerByCsid.do"
        },
        queryBuildingCustomerByNo: {
            url: "queryBuildingCustomerByNo.do"
        },
        checkBuildingCustomer: {
            url: "checkBuildingCustomer.do"
        },
        addBuildingCustomer: {
            url: "addBuildingCustomer.do"
        },
        updateBuildingCustomer: {
            url: "updateBuildingCustomer.do"
        },
        updateBuildingCustomerForStatus: {
            url: "updateBuildingCustomerForStatus.do"
        },

        pageBuilding: {
            url: "pageBuilding.do"
        },
        queryBuildingByBid: {
            url: "queryBuildingByBid.do"
        },
        bindBuilding: {
            url: "bindBuilding.do"
        },
        unbindBuilding: {
            url: "unbindBuilding.do"
        },
        updateBuildingForBalanceStatus: {
            url: "updateBuildingForBalanceStatus.do"
        },

        queryBuildingDrawing: {
            url: "queryBuildingDrawing.do"
        },
        addBuildingDrawing: {
            url: "addBuildingDrawing.do",
            intercept: true
        },
        deleteBuildingDrawing: {
            url: "deleteBuildingDrawing.do"
        },

        pageBuildingNode: {
            url: "pageBuildingNode.do"
        },
        queryBuildingNodeByType: {
            url: "queryBuildingNodeByType.do"
        },
        addBuildingNode: {
            url: "addBuildingNode.do"
        },
        updateBuildingNode: {
            url: "updateBuildingNode.do"
        },
        updateBuildingNodeForStatus: {
            url: "updateBuildingNodeForStatus.do"
        },

        queryBuildingScheduleByBid: {
            url: "queryBuildingScheduleByBid.do"
        },
        nextBuildingSchedule: {
            url: "nextBuildingSchedule.do"
        },
        updateBuildingSchedule: {
            url: "updateBuildingSchedule.do"
        },
        updateBuildingScheduleForStatus: {
            url: "updateBuildingScheduleForStatus.do"
        },
        resetBuildingSchedule: {
            url: "resetBuildingSchedule.do"
        },

        queryBuildingRecord: {
            url: "queryBuildingRecord.do"
        },
        addBuildingRecord: {
            url: "addBuildingRecord.do"
        },

    }
});
;

/* ===== js/api/communion.js ===== */
$.extend(api.index, {
    designRegionIndex: {
        url: "/views/department/designRegion.html"
    },
    businessRegionIndex: {
        url: "/views/department/businessRegion.html"
    },
    designDeptIndex: {
        url: "/views/department/designDept.html"
    },
    businessDeptIndex: {
        url: "/views/department/businessDept.html"
    },
    materialDeptIndex: {
        url: "/views/department/materialDept.html"
    },
    engineeringDeptIndex: {
        url: "/views/department/engineeringDept.html"
    },
    dutyDeptIndex: {
        url: "/views/department/dutyDept.html"
    },
    departmentTree: {
        url: "/views/department/departmentTree.html"
    }
});

$.extend(api, {
    communion: {

        pageDepartment: {
            url: "pageDepartment.do",
            demo: true
        },
        queryDepartment: {
            url: "queryDepartment.do",
            demo: true
        },
        queryDepartmentByDid: {
            url: "queryDepartmentByDid.do"
        },
        queryDepartmentByNo: {
            url: "queryDepartmentByNo.do"
        },
        queryDepartmentByName: {
            url: "queryDepartmentByName.do"
        },
        addDepartment: {
            url: "addDepartment.do",
            server: "communion"
        },
        updateDepartment: {
            url: "updateDepartment.do",
            server: "communion"
        },
        updateDepartmentForStatus: {
            url: "updateDepartmentForStatus.do",
            server: "communion"
        },

        addDepartmentType: {
            url: "addDepartmentType.do",
            server: "communion"
        },
        queryDepartmentType: {
            url: "queryDepartmentType.do"
        },
        queryDepartmentByDtid: {
            url: "queryDepartmentByDtid.do"
        },
        pageDepartmentType: {
            url: "pageDepartmentType.do",
            demo: true
        },

        queryDataDrawing: {
            url: "queryDataDrawing.do"
        },
        addDataDrawing: {
            url: "addDataDrawing.do",
            server: "communion",
            intercept: true
        },
        deleteDataDrawing: {
            url: "deleteDataDrawing.do",
            server: "communion"
        },
        queryBrandSupplier: {
            url: "queryBrandSupplier.do"
        },
        addBrandSupplier: {
            url: "addBrandSupplier.do"
        },
        deleteBrandSupplier: {
            url: "deleteBrandSupplier.do"
        },
        queryBrandInstorer: {
            url: "queryBrandInstorer.do"
        },
        addBrandInstorer: {
            url: "addBrandInstorer.do"
        },
        deleteBrandInstorer: {
            url: "deleteBrandInstorer.do"
        },

        pageServiceNode: {
            url: "pageServiceNode.do"
        },
        addServiceNode: {
            url: "addServiceNode.do"
        },
        updateServiceNode: {
            url: "updateServiceNode.do"
        },
        updateServiceNodeForStatus: {
            url: "updateServiceNodeForStatus.do"
        },

        // 客户账户(银行) api 6条
        queryCustomerAccount: {
            url: "queryCustomerAccount.do",
            server: "communion"
        },
        queryDefaultCustomerAccount: {
            url: "queryDefaultCustomerAccount.do",
            server: "communion"
        },
        addCustomerAccount: {
            url: "addCustomerAccount.do",
            server: "communion"
        },
        updateCustomerAccount: {
            url: "updateCustomerAccount.do",
            server: "communion"
        },
        deleteCustomerAccount: {
            url: "deleteCustomerAccount.do",
            server: "communion"
        },
        setDefaultCustomerAccount: {
            url: "setDefaultCustomerAccount.do",
            server: "communion"
        },

        // 任务
        pageTask: {
            url: "pageTask.do"
        },
        queryTask: {
            url: "queryTask.do"
        },
        queryTaskByRid: {
            url: "queryTaskByRid.do"
        },
        queryTaskForSelf: {
            url: "queryTaskForSelf.do"
        },
        addTask: {
            url: "addTask.do",
            server: "communion"
        },
        updateTask: {
            url: "updateTask.do",
            server: "communion"
        },
        updateTaskForStatus: {
            url: "updateTaskForStatus.do",
            server: "communion"
        },
        updateTaskForIsShow: {
            url: "updateTaskForIsShow.do",
            server: "communion"
        },
        updateRoleTask: {
            url: "updateRoleTask.do",
            server: "communion",
            intercept: true
        },
        deleteRoleTask: {
            url: "deleteRoleTask.do",
            server: "communion",
            intercept: true
        },
        syncRoleTask: {
            url: "syncRoleTask.do",
            server: "communion"
        },

        pageTaskParam: {
            url: "pageTaskParam.do"
        },
        queryTaskParam: {
            url: "queryTaskParam.do"
        },
        addTaskParam: {
            url: "addTaskParam.do",
            server: "communion"
        },
        updateTaskParam: {
            url: "updateTaskParam.do",
            server: "communion"
        },
        updateTaskParamForStatus: {
            url: "updateTaskParamForStatus.do",
            server: "communion"
        },
        deleteTaskParam: {
            url: "deleteTaskParam.do",
            server: "communion"
        },

        pageCustomerRecord: {
            url: "pageCustomerRecord.do",
            server: "communion"
        },
        queryCustomerRecord: {
            url: "queryCustomerRecord.do"
        },
        addCustomerRecord: {
            url: "addCustomerRecord.do"
        },

        pageGoodsPool: {
            url: "pageGoodsPool.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryGoodsPool: {
            url: "queryGoodsPool.do",
            type: "query",
            tranargs: [{
                result: "goodsPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryGoodsPoolByNo: {
            url: "queryGoodsPoolByNo.do",
            type: "query",
            tranargs: [{
                result: "goodsPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryGoodsPoolByName: {
            url: "queryGoodsPoolByName.do",
            type: "query",
            tranargs: [{
                result: "goodsPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryGoodsPoolByAtid: {
            url: "queryGoodsPoolByAtid.do",
            type: "query",
            tranargs: [{
                result: "goodsPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryGoodsPoolByBarcode: {
            url: "queryGoodsPoolByBarcode.do",
            type: "query",
            tranargs: [{
                result: "goodsPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryGoodsPoolByGpid: {
            url: "queryGoodsByGpid.do",
            type: "query",
            tranargs: [{
                result: "goodsPool",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        addGoodsPool: {
            url: "addGoodsPool.do",
            type: "update",
            tranargs: {
                args: ["goodsPool.purchase", "goodsPool.selling", "goodsPool.confine", "goodsPool.pieceNum"]
            },
            server: "communion"
        },
        batchAddFromPool: {
            url: "batchAddFromPool.do",
            server: "communion"
        },
        updateGoodsPool: {
            url: "updateGoodsPool.do",
            type: "update",
            tranargs: {
                args: ["goodsPool.purchase", "goodsPool.selling", "goodsPool.confine", "goodsPool.pieceNum"]
            },
            server: "communion"
        },
        updateGoodsPoolForStatus: {
            url: "updateGoodsPoolForStatus.do",
            server: "communion"
        },

        pageColorPool: {
            url: "pageColorPool.do",
            type: "query",
            tranargs: [{
                result: "paging-data-goodPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },

        queryColorPoolByGpid: {
            url: "queryColorPoolByGpid.do",
            type: "query",
            tranargs: [{
                result: "goodPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryColorPoolForEnableByGpid: {
            url: "queryColorPoolForEnableByGpid.do",
            type: "query",
            tranargs: [{
                result: "goodPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        addColorPool: {
            url: "addColorPool.do",
            type: "update",
            tranargs: {
                args: ["goodPools.purchase", "goodPools.selling", "goodPools.confine", "goodPools.pieceNum"]
            },
            server: "communion"
        },
        updateColorPoolForStatus: {
            url: "updateColorPoolForStatus.do",
            server: "communion"
        },

        pageFormatPool: {
            url: "pageFormatPool.do",
            type: "query",
            tranargs: [{
                result: "paging-data-goodsPool",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },

        queryFormatPoolByGpid: {
            url: "queryFormatPoolByGpid.do",
            type: "query",
            tranargs: [{
                result: "goodPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryFormatPoolForEnableByGpid: {
            url: "queryFormatPoolForEnableByGpid.do",
            type: "query",
            tranargs: [{
                result: "goodPools",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        addFormatPool: {
            url: "addFormatPool.do",
            type: "update",
            tranargs: {
                args: ["goodPools.purchase", "goodPools.selling", "goodPools.confine", "goodPools.pieceNum"]
            },
            server: "communion"
        },
        updateFormatPoolForStatus: {
            url: "updateFormatPoolForStatus.do",
            server: "communion"
        },

        pagePricePool: {
            url: "pagePricePool.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["purchase", "selling", "confine", "cvalue"]
            }, {
                result: "paging-data-goods",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },

        queryPricePoolByGpid: {
            url: "queryPricePoolByGpid.do",
            type: "query",
            tranargs: [{
                result: "pricePools",
                args: ["purchase", "selling", "confine", "cvalue"]
            }, {
                result: "pricePools-goodsPool",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        queryPricePoolByPpid: {
            url: "queryPricePoolByPpid.do",
            type: "query",
            tranargs: [{
                result: "pricePool",
                args: ["purchase", "selling", "confine", "cvalue"]
            }, {
                result: "pricePool-goodsPool",
                args: ["purchase", "selling", "confine", "pieceNum"]
            }]
        },
        addPricePool: {
            url: "addPricePool.do",
            type: "update",
            tranargs: {
                args: ["pricePool.purchase", "pricePool.selling", "pricePool.confine", "pricePool.cvalue"]
            },
            server: "communion"
        },
        updatePricePoolForStatus: {
            url: "updatePricePoolForStatus.do",
            server: "communion"
        },
        deletePricePool: {
            url: "deletePricePool.do",
            server: "communion"
        }
    }
});

$.extend(tools, {
    communion: {
        assistance: function(keyword) {

            var assistance = null;

            com.post(api.data.queryAssistanceByKeyword, {
                "assistance.keyword": keyword
            }, function(res) {

                assistance = res.assistance;
            }, null, false);

            com.post(api.data.queryAssistanceItem, {
                "assistance.aid": assistance.aid
            }, function(res) {

                var container = $('<div></div>');
                var oneDiv = $('<div class="panel-group accordion-style1 accordion-style2"></div>').appendTo(container);
                var twoDiv = $('<div class="panel panel-default"></div>').appendTo(oneDiv);

                $.each(res.assistanceItems, function(i, v) {

                    var fourDiv = $('<div class="panel-heading"></div>').appendTo(twoDiv);
                    var aTag = $('<div data-toggle="collapse in" class="accordion-toggle"></a>').appendTo(fourDiv);
                    var iTag = $('<span></span>').html((i + 1) + ". " + v.title).appendTo(aTag);

                    var sixDiv = $('<div class="panel-body no-border"></div>').appendTo(twoDiv);

                    var sevenDiv = $('<div class=""></div>').appendTo(sixDiv);
                    var eightDiv = $('<div class="clearfix timeline-item"></div>').appendTo(sevenDiv);
                    var nineDiv = $('<div class="col-xs-9 pull-left"></div>').appendTo(eightDiv);
                    var content = $('<h3"></h3>').html(v.content).appendTo(nineDiv);
                    var tenDiv = $('<div class="col-xs-3 pull-right draw""></div>').appendTo(eightDiv);

                    $.each(v.drawings, function(i, value) {

                        var img = $('<img class="photo" style="margin-left: 3px;" width="45" />').appendTo(tenDiv);
                        com.showImg(img, value.drawingUrl, 40, 40, '', null, 0);

                    });
                });

                layer.open({
                    type: 1,
                    title: assistance.title,
                    area: ["40%", ($(window).height() * 0.84 < 750 ? $(window).height() * 0.84 : 750) + "px"],
                    maxmin: false,
                    move: false,
                    zIndex: 5000,
                    content: '<div class="help-content">' + container.html() + '</div>'
                });

                com.popup4photos($(".help-content .draw"));

            });
        }
    },
    department: {
        info: function(content, did) {

            com.post(api.communion.queryDepartmentByDid, {
                "dept.did": did
            }, function(res) {

                var department = res.dept;

                com.showTip(content, "编号:" + department.no + "<br\>名称:" + department.name + "<br\>上级:" + department.fatherDept.name, "bottom");
            });
        }
    }
});
;

/* ===== js/api/customer.js ===== */
$.extend(api.index, {
    vustomer: {
        url: "/views/customer/vustomer.html"
    },
    vrecord: {
        url: "/views/customer/vrecord.html"
    },
    vscoreRecord: {
        url: "/views/customer/vscoreRecord.html"
    },
    vustomerAdvance: {
        url: "/views/customer/vustomerAdvance.html"
    },
    serviceTeam: {
        url: "/views/customer/serviceTeam.html"
    },
    repair: {
        url: "/views/customer/repair.html"
    },
    repairPay: {
        url: "/views/customer/repairPay.html"
    },
    complaint: {
        url: "/views/customer/complaint.html"
    },
    serviceTeam4user: {
        url: "/views/customer/serviceTeam4user.html"
    },
    customerOriginRecord: {
        url: "/views/customer/customerOrigineRecord.html"
    },
    customerUserRuleItem: {
        url: "/views/customer/customerUserRuleItem.html"
    },
    feedRecord: {
        url: "/views/customer/feedbackRecord.html"
    },
    feedComplaint: {
        url: "/views/customer/feedbackComplaint.html"
    },
    feedbackGuarantee: {
        url: "/views/customer/feedbackGuarantee.html"
    },
    customerCompanyRule: {
        url: "/views/customer/customerCompanyRule.html"
    },
    customerCityProperRule: {
        url: "/views/customer/customerCityProperRule.html"
    },
    customerprofile: {
        url: "/views/customer/customerProfile.html"
    },
    customerProfile4detailIndex: {
        url: "/views/customer/customerProfile4detail.html"
    },
    feedbackGuarantee2edit: {
        url: "/views/customer/feedbackGuarantee2edit.html"
    },
    customerAfterSales: {
        url: "/views/customer/customerAfterSales.html"
    },
});

$.extend(api, {
    customer: {
        pageVustomer: {
            url: "pageVustomer.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["contractPrice"]
            }]
        },
        queryVustomerByUnionId: {
            url: "queryVustomerByUnionId.do",
            type: "query",
            tranargs: [{
                result: "vustomers",
                args: ["contractPrice"]
            }]
        },
        addVustomer: {
            url: "addVustomer.do",
            type: "update",
            tranargs: {
                args: ["vustomer.contractPrice"]
            }
        },
        updateVustomer: {
            url: "updateVustomer.do",
            type: "update",
            tranargs: {
                args: ["vustomer.contractPrice"]
            }
        },
        deleteVustomer: {
            url: "deleteVustomer.do"
        },
        pageVrecord: {
            url: "pageVrecord.do"
        },
        queryVrecordByVid: {
            url: "queryVrecordByVid.do"
        },
        addVrecord: {
            url: "addVrecord.do"
        },

        pageCustomerOrigin: {
            url: "pageCustomerOrigin.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        pageCustomerOriginForAdvance: {
            url: "pageCustomerOriginForAdvance.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        queryCustomerOriginByCsid: {
            url: "queryCustomerOriginByCsid.do",
            type: "query",
            tranargs: [{
                result: "customerOrigin",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        addCustomerOrigin: {
            url: "addCustomerOrigin.do",
            type: "update",
            tranargs: {
                args: ["customerOrigin.buildArea", "customerOrigin.freeArea", "customerOrigin.totalArea", "customerOrigin.innerArea"]
            }
        },
        updateCustomerOrigin: {
            url: "updateCustomerOrigin.do",
            type: "update",
            tranargs: {
                args: ["customerOrigin.buildArea", "customerOrigin.freeArea", "customerOrigin.totalArea", "customerOrigin.innerArea"]
            }
        },
        updateCustomerOriginForBelonger: {
            url: "updateCustomerOriginForBelonger.do"
        },
        freeCustomerOrigin: {
            url: "freeCustomerOrigin.do"
        },
        takeCustomerOrigin: {
            url: "takeCustomerOrigin.do"
        },
        bindCustomerOrigin: {
            url: "bindCustomerOrigin.do"
        },
        commitCustomerOrigin: {
            url: "commitCustomerOrigin.do"
        },
        confirmCustomerOrigin: {
            url: "confirmCustomerOrigin.do"
        },
        cancelCustomerOrigin: {
            url: "cancelCustomerOrigin.do"
        },
        approveCustomerOrigin: {
            url: "approveCustomerOrigin.do"
        },
        tranCustomerOrigin: {
            url: "tranCustomerOrigin.do"
        },

        queryCustomerOriginRecord: {
            url: "queryCustomerOriginRecord.do"
        },
        addCustomerOriginRecord: {
            url: "addCustomerOriginRecord.do"
        },

        queryCustomerFunction: {
            url: "queryCustomerFunction.do"
        },
        pageCustomerFunction: {
            url: "pageCustomerFunction.do"
        },
        addCustomerFunction: {
            url: "addCustomerFunction.do"
        },
        updateCustomerFunction: {
            url: "updateCustomerFunction.do"
        },
        deleteCustomerFunction: {
            url: "deleteCustomerFunction.do"
        },

        pageCustomerCompanyRule: {
            url: "pageCustomerCompanyRule.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["uppval", "lowval"]
            }]
        },
        queryCustomerCompanyRule: {
            url: "queryCustomerCompanyRule.do",
            type: "update",
            tranargs: {
                args: ["customerCompanyRule.uppval", "customerUserRuleItem.lowval"],
                query: [{
                    result: "customerCompanyRules",
                    args: ["uppval", "lowval"]
                }]
            }
        },
        addCustomerCompanyRule: {
            url: "addCustomerCompanyRule.do",
            type: "update",
            tranargs: {
                args: ["customerCompanyRule.uppval", "customerCompanyRule.lowval"]
            }
        },
        deleteCustomerCompanyRule: {
            url: "deleteCustomerCompanyRule.do",
            type: "update",
            tranargs: {
                args: ["customerCompanyRule.uppval", "customerCompanyRule.lowval"]
            }
        },

        pageCustomerCityProperRule: {
            url: "pageCustomerCityProperRule.do",
            type: "query"
        },
        queryCustomerCityProperRule: {
            url: "queryCustomerCityProperRule.do",
            type: "query"
        },
        addCustomerCityProperRule: {
            url: "addCustomerCityProperRule.do",
        },
        deleteCustomerCityProperRule: {
            url: "deleteCustomerCityProperRule.do",
        },
        updateCustomerCityProperRule: {
            url: "updateCustomerCityProperRule.do",
        },

        pageCustomerProtectRule: {
            url: "pageCustomerProtectRule.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["uppval", "lowval", "days"]
            }]
        },
        queryCustomerProtectRule: {
            url: "queryCustomerProtectRule.do",
            type: "query",
            tranargs: [{
                result: "customerProtectRules",
                args: ["uppval", "lowval", "days"]
            }]
        },
        checkCustomerProtectRule: {
            url: "checkCustomerProtectRule.do",
            type: "query",
            tranargs: [{
                result: "customerProtectRule",
                args: ["uppval", "lowval", "days"]
            }]
        },
        addCustomerProtectRule: {
            url: "addCustomerProtectRule.do",
            type: "update",
            tranargs: {
                args: ["customerProtectRule.uppval", "customerProtectRule.lowval", "customerProtectRule.days"]
            }
        },
        deleteCustomerProtectRule: {
            url: "deleteCustomerProtectRule.do"
        },

        pageCustomerDeptRule: {
            url: "pageCustomerDeptRule.do"
        },
        queryCustomerDeptRuleByDid: {
            url: "queryCustomerDeptRuleByDid.do"
        },
        queryCustomerDeptRuleByDbid: {
            url: "queryCustomerDeptRuleByDbid.do"
        },
        addCustomerDeptRule: {
            url: "addCustomerDeptRule.do"
        },
        deleteCustomerDeptRule: {
            url: "deleteCustomerDeptRule.do"
        },

        pageCustomerUserRule: {
            url: "pageCustomerUserRule.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["measureNum", "contractNum", "contractPrice", "materialPrice", "designPrice", "predisPrice", "score", "rank", "chance", "surplus", "polling"]
            }]
        },
        queryCustomerUserRule: {
            url: "queryCustomerUserRule.do",
            type: "query",
            tranargs: [{
                result: "customerUserRule",
                args: ["measureNum", "contractNum", "contractPrice", "materialPrice", "designPrice", "predisPrice", "score", "rank", "chance", "surplus", "polling"]
            }]
        },
        queryCustomerUserRuleByPinyin: {
            url: "queryCustomerUserRuleByPinyin.do",
            type: "query"
        },
        addCustomerUserRule: {
            url: "addCustomerUserRule.do",
            type: "update",
            tranargs: {
                args: ["customerUserRule.measureNum", "customerUserRule.contractNum", "customerUserRule.contractPrice", "customerUserRule.materialPrice", "customerUserRule.designPrice", "customerUserRule.predisPrice", "customerUserRule.score", "customerUserRule.rank", "customerUserRule.chance", "customerUserRule.surplus", "customerUserRule.polling"],
                query: [{
                    result: "customerUserRule",
                    args: ["measureNum", "contractNum", "contractPrice", "materialPrice", "designPrice", "predisPrice", "score", "rank", "chance", "surplus", "polling"]
                }]
            }
        },
        updateCustomerUserRule: {
            url: "updateCustomerUserRule.do",
            type: "update",
            tranargs: {
                args: ["customerUserRule.measureNum", "customerUserRule.contractNum", "customerUserRule.contractPrice", "customerUserRule.materialPrice", "customerUserRule.designPrice", "customerUserRule.predisPrice", "customerUserRule.score", "customerUserRule.rank", "customerUserRule.chance", "customerUserRule.surplus", "customerUserRule.polling"]
            }
        },
        updateCustomerUserRuleForStatus: {
            url: "updateCustomerUserRuleForStatus.do",
            type: "update",
            tranargs: {
                args: ["customerUserRule.measureNum", "customerUserRule.contractNum", "customerUserRule.contractPrice", "customerUserRule.materialPrice", "customerUserRule.designPrice", "customerUserRule.predisPrice", "customerUserRule.score", "customerUserRule.rank", "customerUserRule.chance", "customerUserRule.surplus", "customerUserRule.polling"]
            }
        },
        updateCustomerUserRuleForAdvance: {
            url: "updateCustomerUserRuleForAdvance.do",
            type: "update",
            tranargs: {
                args: ["customerUserRule.measureNum", "customerUserRule.contractNum", "customerUserRule.contractPrice", "customerUserRule.materialPrice", "customerUserRule.designPrice", "customerUserRule.predisPrice", "customerUserRule.score", "customerUserRule.rank", "customerUserRule.chance", "customerUserRule.surplus", "customerUserRule.polling"]
            }
        },
        disableCustomerUserRule: {
            url: "disableCustomerUserRule.do"
        },
        disableCustomerUserRuleByCurid: {
            url: "disableCustomerUserRuleByCurid.do"
        },

        queryCustomerUserRuleItem: {
            url: "queryCustomerUserRuleItem.do",
            type: "query",
            tranargs: [{
                result: "customerUserRuleItems",
                args: ["uppval", "lowval", "chance"]
            }]
        },
        addCustomerUserRuleItem: {
            url: "addCustomerUserRuleItem.do",
            type: "update",
            tranargs: {
                args: ["customerUserRuleItem.uppval", "customerUserRuleItem.lowval", "customerUserRuleItem.chance"],
                query: [{
                    result: "customerUserRuleItem",
                    args: ["uppval", "lowval", "chance"]
                }]
            }
        },
        deleteCustomerUserRuleItem: {
            url: "deleteCustomerUserRuleItem.do"
        },
        queryCustomerUserRuleItemByPinyin: {
            url: "queryCustomerUserRuleItemByPinyin.do",
            type: "query"
        },

        pageCustomerSource: {
            url: "pageCustomerSource.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        queryCustomerSource: {
            url: "queryCustomerSource.do",
            type: "query",
            tranargs: [{
                result: "customerSource",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        addCustomerSource: {
            url: "addCustomerSource.do",
            type: "update",
            tranargs: {
                args: ["customerSource.buildArea", "customerSource.freeArea", "customerSource.totalArea", "customerSource.innerArea"],
                query: [{
                    result: "customerSource",
                    args: ["buildArea", "freeArea", "totalArea", "innerArea"]
                }]
            }
        },
        updateCustomerSource: {
            url: "updateCustomerSource.do",
            type: "update",
            tranargs: {
                args: ["customerSource.buildArea", "customerSource.freeArea", "customerSource.totalArea", "customerSource.innerArea"],
                query: [{
                    result: "customerSource",
                    args: ["buildArea", "freeArea", "totalArea", "innerArea"]
                }]
            }
        },
        updateCustomerSourceForStatus: {
            url: "updateCustomerSourceForStatus.do"
        },
        updateCustomerSourceForCustomer: {
            url: "updateCustomerSourceForCustomer.do"
        },
        updateCustomerSourceForHouse: {
            url: "updateCustomerSourceForHouse.do"
        },
        issueCustomerSource: {
            url: "issueCustomerSource.do"
        },
        pageCustomerSourceRecord: {
            url: "pageCustomerSourceRecord.do"
        },
        queryCustomerSourceRecord: {
            url: "queryCustomerSourceRecord.do"
        },

        pageCustomerNotice: {
            url: "pageCustomerNotice.do"
        },

        pageCustomerChance: {
            url: "pageCustomerChance.do",
            type: "query",
            tranargs: [{
                result: "paging-data-source",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }, {
                result: "paging-data-source-house",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        queryCustomerChanceByCcid: {
            url: "queryCustomerChanceByCcid.do",
            type: "query",
            tranargs: [{
                result: "source",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }, {
                result: "paging-data-source-house",
                args: ["buildArea", "freeArea", "totalArea", "innerArea"]
            }]
        },
        updateCustomerChance: {
            url: "updateCustomerChance.do"
        },
        issueCustomerChance: {
            url: "issueCustomerChance.do"
        },
        disableCustomerChance: {
            url: "disableCustomerChance.do"
        },
        sendCustomerChance: {
            url: "sendCustomerChance.do"
        },
        confirmCustomerChance: {
            url: "confirmCustomerChance.do"
        },
        affirmCustomerChance: {
            url: "affirmCustomerChance.do"
        },
        changeCustomerChance: {
            url: "changeCustomerChance.do"
        },
        readCustomerChance: {
            url: "readCustomerChance.do"
        },
        configCustomerChance: {
            url: "configCustomerChance.do"
        },
        fineCustomerChance: {
            url: "fineCustomerChance.do"
        },
        finishCustomerChance: {
            url: "finishCustomerChance.do"
        },
        uncheckCustomerChance: {
            url: "uncheckCustomerChance.do"
        },
        tranCustomerChance: {
            url: "tranCustomerChance.do"
        },
        approveCustomerChance: {
            url: "approveCustomerChance.do"
        },

        pageCustomerProfile: {
            url: "pageCustomerProfile.do"
        },
        queryCustomerProfileByOrderId: {
            url: "queryCustomerProfileByOrderId.do"
        },
        queryCustomerProfileByCid: {
            url: "queryCustomerProfileByCid.do"
        },
        queryCustomerProfileByCsid: {
            url: "queryCustomerProfileByCsid.do"
        },
        queryCustomerProfileByCpid: {
            url: "queryCustomerProfileByCpid.do"
        },
        addCustomerProfile: {
            url: "addCustomerProfile.do"
        },
        handleCustomerProfile: {
            url: "handleCustomerProfile.do"
        },
        makeCustomerProfile: {
            url: "makeCustomerProfile.do"
        },
        pageVustomerByUnionId: {
            url: "pageVustomerByUnionId.do"
        },
        buildVustomerNet: {
            url: "buildVustomerNet.do"
        },
        countVustomerNetByUnionId: {
            url: "countVustomerNetByUnionId.do"
        },
        countVustomerByUnionId: {
            url: "countVustomerByUnionId.do"
        },
        queryVscoreByUnionId: {
            url: "queryVscoreByUnionId.do"
        },
        pageVscoreRecordByUnionId: {
            url: "pageVscoreRecordByUnionId.do"
        },
        raiseVscore: {
            url: "raiseVscore.do"
        },
        pickupVscore: {
            url: "pickupVscore.do"
        },
        updateVscoreRecordForStatus: {
            url: "updateVscoreRecordForStatus.do"
        },

        pageVustomerForAdvance: {
            url: "pageVustomerForAdvance.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["contractPrice"]
            }]
        },
        pageVustomerForCommunion: {
            url: "pageVustomerForCommunion.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["contractPrice"]
            }]
        },
        freeVustomer: {
            url: "freeVustomer.do"
        },
        takeVustomer: {
            url: "takeVustomer.do"
        },
        updateVustomerForBelonger: {
            url: "updateVustomerForBelonger.do"
        },

        addVuser: {
            url: "addVuser.do"
        },
        queryVuser: {
            url: "queryVuser.do"
        },

        // 公众号
        queryCusConstructer: {
            url: "queryCusConstructer.do"
        },
        queryCusConstruction: {
            url: "queryCusConstruction.do"
        },

        queryCusDecoration: {
            url: "queryCusDecoration.do"
        },
        queryCusDecorationByOrderId: {
            url: "queryCusDecorationByOrderId.do"
        },
        queryCusDecorationUser: {
            url: "queryCusDecorationUser.do"
        },
        bindingCusDecoration: {
            url: "bindingCusDecoration.do"
        },
        queryCusDecorationForDefault: {
            url: "queryCusDecorationForDefault.do"
        },

        queryCusTalking: {
            url: "queryCusTalking.do"
        },

        updateCusDecorationForDefault: {
            url: "updateCusDecorationForDefault.do"
        },

        pageSurvey: {
            url: "pageSurvey.do"
        },
        querySurveyByOrderId: {
            url: "querySurveyByOrderId.do"
        },
        querySurveyBySid: {
            url: "querySurveyBySid.do"
        },
        makeSurvey: {
            url: "makeSurvey.do"
        },
        handleSurvey: {
            url: "handleSurvey.do"
        },
        sendSurvey: {
            url: "sendSurvey.do"
        },
        finishSurvey: {
            url: "finishSurvey.do"
        },

        pageEmember: {
            url: "pageEmember.do"
        },
        queryEmember: {
            url: "queryEmember.do"
        },
        addEmember: {
            url: "addEmember.do"
        },
        deleteEmember: {
            url: "deleteEmember.do"
        },

        pageFeedback: {
            url: "pageFeedback.do"
        },
        addFeedback: {
            url: "addFeedback.do"
        },
        finishFeedback: {
            url: "finishFeedback.do"
        },
        receiveFeedback: {
            url: "receiveFeedback.do"
        },
        queryFeedbackBackVisit: {
            url: "queryFeedbackBackVisit.do"
        },
        addFeedbackBackVisit: {
            url: "addFeedbackBackVisit.do"
        },
        queryFeedbackRecord: {
            url: "queryFeedbackRecord.do"
        },
        addFeedbackRecord: {
            url: "addFeedbackRecord.do"
        },
        queryFeedbackComplaintProblem: {
            url: "queryFeedbackComplaintProblem.do"
        },
        queryFeedbackComplaint: {
            url: "queryFeedbackComplaint.do"
        },
        addFeedbackComplaint: {
            url: "addFeedbackComplaint.do"
        },
        updateFeedbackComplaint: {
            url: "updateFeedbackComplaint.do"
        },
        finishFeedbackComplaint: {
            url: "finishFeedbackComplaint.do"
        },
        queryFeedbackComplaintDept: {
            url: "queryFeedbackComplaintDept.do"
        },
        addFeedbackComplaintDept: {
            url: "addFeedbackComplaintDept.do",
        },
        updateFeedbackComplaintDept: {
            url: "updateFeedbackComplaintDept.do"
        },
        deleteFeedbackComplaintDept: {
            url: "deleteFeedbackComplaintDept.do"
        },
        queryFeedbackDrawing: {
            url: "queryFeedbackDrawing.do"
        },
        queryFeedbackDrawingBySid: {
            url: "queryFeedbackDrawingBySid.do"
        },
        addFeedbackDrawing: {
            url: "addFeedbackDrawing.do"
        },
        deleteFeedbackDrawing: {
            url: "deleteFeedbackDrawing.do"
        },
        updateFeedbackDrawing: {
            url: "updateFeedbackDrawing.do"
        },
        queryFeedbackGuarantee: {
            url: "queryFeedbackGuarantee.do"
        },
        queryFeedbackGuaranteeByFgid: {
            url: "queryFeedbackGuaranteeByFgid.do"
        },
        addFeedbackGuarantee: {
            url: "addFeedbackGuarantee.do"
        },
        updateFeedbackGuarantee: {
            url: "updateFeedbackGuarantee.do"
        },

        pageCustomerAfterSales: {
            url: "pageCustomerAfterSales.do"
        },
        queryCustomerAfterSalesByAsid: {
            url: "queryCustomerAfterSalesByAsid.do"
        },
        queryCustomerAfterSalesByOrderId: {
            url: "queryCustomerAfterSalesByOrderId.do"
        },
        queryCustomerAfterSalesByCid: {
            url: "queryCustomerAfterSalesByCid.do"
        },
        addCustomerAfterSales: {
            url: "addCustomerAfterSales.do"
        },
        receiveCustomerAfterSales: {
            url: "receiveCustomerAfterSales.do"
        },
        handleCustomerAfterSales: {
            url: "handleCustomerAfterSales.do"
        },
        dispatchCustomerAfterSales: {
            url: "dispatchCustomerAfterSales.do"
        },
        tranCustomerAfterSales: {
            url: "tranCustomerAfterSales.do"
        },
        holdCustomerAfterSales: {
            url: "holdCustomerAfterSales.do"
        },
        upgradeCustomerAfterSales: {
            url: "upgradeCustomerAfterSales.do"
        },
        finishCustomerAfterSales: {
            url: "finishCustomerAfterSales.do"
        },
        closeCustomerAfterSales: {
            url: "closeCustomerAfterSales.do"
        },
        cancelCustomerAfterSales: {
            url: "cancelCustomerAfterSales.do"
        },
        reopenCustomerAfterSales: {
            url: "reopenCustomerAfterSales.do"
        },
        queryCustomerAfterSalesRecord: {
            url: "queryCustomerAfterSalesRecord.do"
        },
        addCustomerAfterSalesRecord: {
            url: "addCustomerAfterSalesRecord.do"
        },
        queryCustomerAfterSalesRef: {
            url: "queryCustomerAfterSalesRef.do"
        },
        addCustomerAfterSalesRef: {
            url: "addCustomerAfterSalesRef.do"
        },
        pageGroup: {
            url: "pageGroup.do"
        },
        queryGroup: {
            url: "queryGroup.do"
        },
        updateGroup: {
            url: "updateGroup.do"
        },
        unbindGroup: {
            url: "unbindGroup.do"
        },
        bindGroup: {
            url: "bindGroup.do"
        },

        queryCusMaterialPayment: {
            url: "queryCusMaterialPayment.do"
        },
        queryCusDecorationPayment: {
            url: "queryCusDecorationPayment.do"
        },
        queryCusServicePayment: {
            url: "queryCusServicePayment.do"
        },
        queryCusSalesPayment: {
            url: "queryCusSalesPayment.do"
        },
        queryCusAdvance: {
            url: "queryCusAdvance.do"
        },
        queryCusPayment: {
            url: "queryCusPayment.do"
        },

        queryCusDecorationPicture: {
            url: "queryCusDecorationPicture.do"
        },
        queryCusConstructionDrawing: {
            url: "queryCusConstructionDrawing.do"
        },

        addDecorationCircle: {
            url: "addDecorationCircle.do"
        },
        pageConsultion: {
            url: "pageConsultion.do"
        },
        queryConsultionByOrderId: {
            url: "queryConsultionByOrderId.do"
        },
        addConsultion: {
            url: "addConsultion.do"
        },
        pageRevisit: {
            url: "pageRevisit.do"
        },
        queryRevisitByOrderId: {
            url: "queryRevisitByOrderId.do"
        },
        queryRevisitForAepair: {
            url: "queryRevisitForAepair.do"
        },
        queryRevisitForComplain: {
            url: "queryRevisitForComplain.do"
        },
        visitRevisit: {
            url: "visitRevisit.do"
        },

        pageComplain: {
            url: "pageComplain.do"
        },
        queryComplain: {
            url: "queryComplain.do"
        },
        queryComplainByOrderId: {
            url: "queryComplainByOrderId.do"
        },
        addComplain: {
            url: "addComplain.do"
        },
        finishComplain: {
            url: "finishComplain.do"
        },
        closeComplain: {
            url: "closeComplain.do"
        },
        queryComplaint: {
            url: "queryComplaint.do"
        },
        addComplaint: {
            url: "addComplaint.do"
        },
        finishComplaint: {
            url: "finishComplaint.do"
        },
        closeComplaint: {
            url: "closeComplaint.do"
        },
        queryComplack: {
            url: "queryComplack.do"
        },
        trackComplack: {
            url: "trackComplack.do"
        },

        pageAepair: {
            url: "pageAepair.do"
        },
        queryAepair: {
            url: "queryAepair.do"
        },
        queryAepairByOrderId: {
            url: "queryAepairByOrderId.do"
        },
        addAepair: {
            url: "addAepair.do"
        },
        updateAepair: {
            url: "updateAepair.do",
            type: "update",
            tranargs: {
                args: ["aepair.outlay"]
            }
        },
        receiveAepair: {
            url: "receiveAepair.do"
        },
        deliveAepair: {
            url: "deliveAepair.do"
        },
        tranAepair: {
            url: "tranAepair.do"
        },
        finishAepair: {
            url: "finishAepair.do"
        },
        closeAepair: {
            url: "closeAepair.do"
        },
        sendAepair: {
            url: "sendAepair.do"
        },

        queryRepair: {
            url: "queryRepair.do"
        },
        addRepair: {
            url: "addRepair.do"
        },
        keepRepair: {
            url: "keepRepair.do"
        },
        finishRepair: {
            url: "finishRepair.do"
        },

        queryRepairpay: {
            url: "queryRepairpay.do",
            type: "query",
            tranargs: [{
                result: "repairpays",
                args: ["money"]
            }]
        },
        addRepairpay: {
            url: "addRepairpay.do",
            type: "update",
            tranargs: {
                args: ["repairpay.money"]
            }
        },
        deleteRepairpay: {
            url: "deleteRepairpay.do"
        },

        pagePointAccount: {
            url: "pagePointAccount.do",
            type: "query",
            tranargs: [{
                result: "pointAccount",
                args: ["decorationPoint", "materialPoint", "operatePoint"]
            }]
        },
        queryPointAccount: {
            url: "queryPointAccount.do",
            type: "query",
            tranargs: [{
                result: "pointAccount",
                args: ["decorationPoint", "materialPoint", "operatePoint"]
            }]
        },
        queryPointRecord: {
            url: "queryPointRecord.do",
            type: "query",
            tranargs: [{
                result: "pointRecords",
                args: ["balance", "point"]
            }]
        },
        queryMemberPoint: {
            url: "queryMemberPoint.do",
            type: "query",
            tranargs: [{
                result: "memberPoints",
                args: ["decorationPoint", "freezeDecorationPoint", "materialPoint", "operatePoint"]
            }]
        },
        queryMemberPointDetail: {
            url: "queryMemberPointDetail.do",
            type: "query",
            tranargs: [{
                result: "decorationPointDetails",
                args: ["money", "point"]
            }, {
                result: "materialPointDetails",
                args: ["money", "point"]
            }, {
                result: "operatePointDetails",
                args: ["money", "point"]
            }]
        },
        createPointAccount: {
            url: "createPointAccount.do"
        },
        updatePointAccountForOperatePoint: {
            url: "updatePointAccountForOperatePoint.do",
            type: "update",
            tranargs: {
                args: ["pointAccount.operatePoint"]
            }
        },
        grantPoint: {
            url: "grantPoint.do",
            type: "update",
            tranargs: {
                args: ["pointAccount.decorationPoint", "pointAccount.materialPoint", "pointAccount.operatePoint"]
            }
        },
        consumePoint: {
            url: "consumePoint.do",
            type: "update",
            tranargs: {
                args: ["pointAccount.decorationPoint", "pointAccount.materialPoint", "pointAccount.operatePoint"]
            }
        },

        pageDroup: {
            url: "pageDroup.do"
        },
        queryDroup: {
            url: "queryDroup.do"
        },
        updateDroup: {
            url: "updateDroup.do"
        },
        deleteDroup: {
            url: "deleteDroup.do"
        },
        bindDroup: {
            url: "bindDroup.do"
        },

        pageConversation: {
            url: "pageConversation.do"
        },
        requestConversation: {
            url: "requestConversation.do"
        },
        responseConversation: {
            url: "responseConversation.do"
        },
        deleteConversation: {
            url: "deleteConversation.do"
        }

    }
});

$.extend(tools, {
    customer: {
        info: function(content, cid) {

            com.post(api.data.queryCustomerById, {
                "customer.cid": cid
            }, function(res) {

                var customer = res.customer;
                var type = constant.customer().customer.customerType.keys[customer.type];

                com.showTip(content, "姓名:" + customer.name + "<br\>地址:" + customer.address + "<br\>邮箱:" + customer.email + "<br\>客户类型:" + type, "bottom");
            });

        }
    }
});
;

/* ===== js/api/store.js ===== */
$.extend(api.index, {
	morders: {url: "/views/store/morderitem.html"},
	mordersitem: {url: "/views/store/morder.html"}
});

$.extend(api, {store: {
	queryAddressByUid: {url: "queryAddressByUid.do"},
	queryAddress: {url: "queryAddress.do"},
	addAddress: {url: "addAddress.do"},
	updateAddress: {url: "updateAddress.do"},
	updateAddressByAid: {url: "updateAddressByAid.do"},
	updateAddressForStatus: {url: "updateAddressForStatus.do"},
	
	pageCart: {url: "pageCart.do"},
	queryCartByUnionId: {url: "queryCartByUnionId.do"},
	addCart: {url: "addCart.do"},
	updateCart: {url: "updateCart.do"},
	clearCart: {url: "clearCart.do"},
	
	pageMbrand: {url: "pageMbrand.do"},
	queryMbrand: {url: "queryMbrand.do"},
	queryMbrandByName: {url: "queryMbrandByName.do"},
	addMbrand: {url: "addMbrand.do"},
	updateMbrand: {url: "updateMbrand.do"},
	updateMbrandForStatus: {url: "updateMbrandForStatus.do"},
	
	pageMcategory: {url: "pageMcategory.do"},
	queryMcategory: {url: "queryMcategory.do"},
	queryMcategoryForShow: {url: "queryMcategoryForShow.do"},
	addMcategory: {url: "addMcategory.do"},
	updateMcategory: {url: "updateMcategory.do"},
	updateMcategoryForShow: {url: "updateMcategoryForShow.do"},
	
	queryMcolorByGid: {url: "queryMcolorByGid.do"},
	queryMcolor: {url: "queryMcolor.do"},
	addMcolor: {url: "addMcolor.do"},
	updateMcolorForStatus: {url: "updateMcolorForStatus.do"},
	
	queryMformatByGid: {url: "queryMformatByGid.do"},
	queryMformat: {url: "queryMformat.do"},
	addMformat: {url: "addMformat.do"},
	updateMformatForStatus: {url: "updateMformatForStatus.do"},
	
	pageMgoods: {
	    url: "pageMgoods.do",
	    type: "query",
        tranargs: [{
            result: "paging-data",
            args: ["price"]
        }]
	},
	queryMgoods: {
	    url: "queryMgoods.do",
	    type: "query",
        tranargs: [{
            result: "mgoods",
            args: ["price"]
        }]
	},
	queryMgoodsByPinyin: {url: "queryMgoodsByPinyin.do"},
	addMgoods: {
	    url: "addMgoods.do",
	    type: "update",
        tranargs: {
            args: ["mgoods.price"]
        }
	},
	updateMgoods: {
	    url: "updateMgoods.do",
	    type: "update",
        tranargs: {
            args: ["mgoods.price"]
        }
	},
	updateMgoodsForDefaultImg: {url: "updateMgoodsForDefaultImg.do"},
	updateMgoodsForStatus: {url: "updateMgoodsForStatus.do"},

	pageMorder: {
	    url: "pageMorder.do",
	    type: "query",
        tranargs: [{
            result: "paging-data",
            args: ["total"]
        }]
	},
	queryMorderByUnionId: {
	    url: "queryMorderByUnionId.do",
	    type: "query",
        tranargs: [{
            result: "paging-data",
            args: ["total"]
        }]
	},
	addMorder: {
	    url: "addMorder.do",
	    type: "update",
        tranargs: {
            args: ["morder.total"]
        }
	},
	updateMorderForStatus: {url: "updateMorderForStatus.do"},
	deleteMorder: {url: "deleteMorder.do"},

	queryMorderItemByOid: {url: "queryMorderItemByOid.do"},

	queryMprice: {
	    url: "queryMprice.do",
	    type: "query",
        tranargs: [{
            result: "mprices",
            args: ["price"]
        }]
	},
	queryMpriceByGid: {
	    url: "queryMpriceByGid.do",
	    type: "query",
        tranargs: [{
            result: "mprices",
            args: ["price"]
        }]
	},
	queryMpriceByPinyin: {
	    url: "queryMpriceByPinyin.do",
	    type: "query",
        tranargs: [{
            result: "mprices",
            args: ["price"]
        }]
	},
	queryMpriceForShow: {
	    url: "queryMpriceForShow.do",
	    type: "query",
        tranargs: [{
            result: "mprices",
            args: ["price"]
        },{
			result: "mprices-mgoods",
			args: ["price"]
		}]
	},
	addMprice: {
	    url: "addMprice.do",
	    type: "update",
        tranargs: {
            args: ["mprice.price"]
        }
	},
	updateMpriceForStatus: {url: "updateMpriceForStatus.do"},

	pageMuser: {url: "pageMuser.do"},
	queryMuserByUnionId: {url: "queryMuserByUnionId.do"},
	saveMuser: {url: "saveMuser.do"},
	updateMuser: {url: "updateMuser.do"},

	queryPictureByGid: {url: "queryPictureByGid.do"},
	queryPicture: {url: "queryPicture.do"},
	addPicture: {url: "addPicture.do"},
	updatePictureForSort: {url: "updatePictureForSort.do"},
	deletePicture: {url: "deletePicture.do"},

	querySlide: {url: "querySlide.do"},
	querySlideForShow: {url: "querySlideForShow.do"},
	addSlide: {url: "addSlide.do"},
	updateSlide: {url: "updateSlide.do"},
	updateSlideForStatus: {url: "updateSlideForStatus.do"},

	addMpayment: {
	    url: "addMpayment.do",
	    type: "update",
        tranargs: {
            args: ["mpayment.totalPrice"]
        }
	},

	pageEvaluate: {url: "pageEvaluate.do"},
	addEvaluate: {url: "addEvaluate.do"},

	pageCoupon: {
	    url: "pageCoupon.do",
	    type: "query",
        tranargs: [{
            result: "paging-data",
            args: ["value"]
        }]
	},
	queryCouponByCid: {
	    url: "queryCouponByCid.do",
	    type: "query",
        tranargs: [{
            result: "coupons",
            args: ["value"]
        }]
	},
	addCoupon: {
	    url: "addCoupon.do",
	    type: "update",
        tranargs: {
            args: ["coupon.value"]
        }
	},
	updateCoupon: {
	    url: "updateCoupon.do",
	    type: "update",
        tranargs: {
            args: ["coupon.value"]
        }
	},
	updateCouponForStatus: {url: "updateCouponForStatus.do"},
	
	pageMuserCoupon: {url: "pageMuserCoupon.do"},
	queryMuserCouponByUnionId: {url: "queryMuserCouponByUnionId.do"},
	addMuserCoupon: {url: "addMuserCoupon.do"}
}});
;

/* ===== js/api/market.js ===== */
$.extend(api, {market: {
    queryEpictureByCid: {url: "queryEpictureByCid.do"},
    addEpicture: {url: "addEpicture.do", intercept: true},
    deleteEpicture: {url: "deleteEpicture.do"},

    pageEperson: {url: "pageEperson.do"},
    queryEpersonByEuid: {url: "queryEpersonByEuid.do"},
    queryEpersonByPinYin: {url: "queryEpersonByPinYin.do"},
    addEperson: {url: "addEperson.do"},
    updateEperson: {url: "updateEperson.do"},

    pageEcase: {url: "pageEcase.do"},
    queryEcaseByTypeAndStatus: {url: "queryEcaseByTypeAndStatus.do"},
    queryEcaseByCid: {url: "queryEcaseByCid.do"},
    addEcase: {url: "addEcase.do"},
    updateEcase: {url: "updateEcase.do"},
    updateEcaseForStatus: {url: "updateEcaseForStatus.do"},
    deleteEcase: {url: "deleteEcase.do"},

    pageEcustomer: {url: "pageEcustomer.do"},
    addEcustomer: {url: "addEcustomer.do"},

    pageMarketCampaign: {url: "pageMarketCampaign.do"},
    queryMarketCampaignForEnable: {url: "queryMarketCampaignForEnable.do"},
    addMarketCampaign: {url: "addMarketCampaign.do"},
    updateMarketCampaign: {url: "updateMarketCampaign.do"},
    publishMarketCampaign: {url: "publishMarketCampaign.do"},
    disableMarketCampaign: {url: "disableMarketCampaign.do"},

    pageMarketChannel: {url: "pageMarketChannel.do"},
    queryMarketChannelForEnable: {url: "queryMarketChannelForEnable.do"},
    addMarketChannel: {url: "addMarketChannel.do"},
    updateMarketChannel: {url: "updateMarketChannel.do"},
    disableMarketChannel: {url: "disableMarketChannel.do"},

    pageMarketSource: {url: "pageMarketSource.do"},
    addMarketSource: {url: "addMarketSource.do"},
    updateMarketSource: {url: "updateMarketSource.do"},
    disableMarketSource: {url: "disableMarketSource.do"},

    pageMarketInbound: {url: "pageMarketInbound.do"},
    queryMarketInboundByMiid: {url: "queryMarketInboundByMiid.do"},
    addMarketInbound: {url: "addMarketInbound.do", intercept: true},
    retryMarketInbound: {url: "retryMarketInbound.do"},
    queryMarketAttributionByCsid: {url: "queryMarketAttributionByCsid.do"},
    countMarketInboundForCampaign: {url: "countMarketInboundForCampaign.do"},
    countMarketInboundForChannel: {url: "countMarketInboundForChannel.do"},

    pageEcity: {url: "pageEcity.do"},
    queryEcity: {url: "queryEcity.do"},
    queryEcityByXandY: {url: "queryEcityByXandY.do"},
    queryEcityByPinYin: {url: "queryEcityByPinYin.do"},
    addEcity: {url: "addEcity.do"},
    updateEcity: {url: "updateEcity.do"},

    pageCard: {url: "pageCard.do"},
    updateCard: {url: "updateCard.do"},
    deleteCard: {url: "deleteCard.do"},
    queryCardPhotoByCaid: {url: "queryCardPhotoByCaid.do"},
    addCardPhoto: {url: "addCardPhoto.do"},
    deleteCardPhoto: {url: "deleteCardPhoto.do"},

    pageEopinions: {url: "pageEopinions.do"},
    queryEopinionsByType: {url: "queryEopinionsByType.do"},
    addEopinion: {url: "addEopinion.do"},
    updateEopinion: {url: "updateEopinion.do"},
    deleteEopinion: {url: "deleteEopinion.do"}
}});
;

/* ===== js/api/sales.js ===== */
$.extend(api.index, {
    querySalesIndex: {
        url: "views/sales/sales.html"
    },
    salesItemDetialIndex: {
        url: "views/sales/salesItem.html"
    },
    addSalesItemsIndex: {
        url: "views/sales/sales2add.html"
    },
    refundsItemDetialIndex: {
        url: "views/sales/salesRefundsItem.html"
    },
    salesCollectionIndex: {
        url: "views/sales/sales4payment.html"
    },
    salesPaymentReceiptIndex: {
        url: "/views/payment/salesPaymentReceipt.html"
    },
    salesPrintIndex: {
        url: "/views/sales/sales2print.html"
    },
    salesRefundsPrintIndex: {
        url: "/views/sales/salesRefunds2print.html"
    },
    salesActivityIndex: {
        url: "/views/sales/sales4activity.html"
    },
    salesSupplement: {
        url: "views/sales/sales2supple.html"
    },
    salesProfile2print: {
        url: "/views/sales/salesProfile2print.html"
    },
    oalesItemIndex: {
        url: "views/sales/oalesItem.html"
    },
    oalesRecordIndex: {
        url: "views/sales/oalesRecord.html"
    }
});

$.extend(api, {
    sales: {
        pageSales: {
            url: "pageSales.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        pageSalesForAdvance: {
            url: "pageSalesForAdvance.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        pageSalesForBalance: {
            url: "pageSalesForBalance.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        pageSalesForDompany: {
            url: "pageSalesForDompany.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        pageSalesForBalanceByDompany: {
            url: "pageSalesForBalanceByDompany.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        querySalesBySid: {
            url: "querySalesBySid.do",
            type: "query",
            validate: {
                "sales.sid": { required: true, pattern: /^\d{1,11}$/ }
            },
            tranargs: [{
                result: "sales",
                args: ["depositpay", "fullpay", "total", "amount", "maling", "venderMaling", "coupon"]
            }]
        },
        querySalesByNo: {
            url: "querySalesByNo.do"
        },
        amountSales: {
            url: "amountSales.do",
            type: "query",
            tranargs: [{
                result: "",
                args: ["amount"]
            }]
        },
        addSales: {
            url: "addSales.do",
            type: "update",
            tranargs: {
                args: ["sales.total", "sales.maling", "sales.coupon", "salesItems.purchase", "salesItems.selling", "salesItems.discount", "salesItems.disPrice", "salesItems.postDis", "salesItems.price", "salesItems.num", "salesItems.total", "salesItems.rawCvalue", "salesItems.cvalue"]
            }
        },
        updateSales: {
            url: "updateSales.do"
        },
        updateSalesForBelong: {
            url: "updateSalesForBelong.do"
        },
        updateSalesForCoupon: {
            url: "updateSalesForCoupon.do",
            type: "update",
            tranargs: {
                args: ["sales.coupon"]
            }
        },
        updateSalesForMaling: {
            url: "updateSalesForMaling.do",
            type: "update",
            tranargs: {
                args: ["sales.venderMaling"]
            }
        },
        querySalesForGrade: {
            url: "querySalesForGrade.do"
        },
        updateSalesForAdvance: {
            url: "updateSalesForAdvance.do"
        },
        unpaySales: {
            url: "unpaySales.do"
        },
        sendSales: {
            url: "sendSales.do"
        },
        affirmSales: {
            url: "affirmSales.do"
        },
        terminalSales: {
            url: "terminalSales.do"
        },
        finishSales: {
            url: "finishSales.do"
        },

        querySalesItemBySid: {
            url: "querySalesItemBySid.do",
            type: "query",
            tranargs: [{
                result: "salesItems",
                args: ["purchase", "selling", "discount", "disPrice", "postDis", "price", "num", "total", "rawCvalue", "cvalue", "punum", "xgnum", "trnum"]
            }]
        },
        querySalesItemBySids: {
            url: "querySalesItemBySids.do",
            type: "query",
            tranargs: [{
                result: "salesItems",
                args: ["purchase", "selling", "discount", "disPrice", "postDis", "price", "num", "total", "rawCvalue", "cvalue", "punum", "xgnum", "trnum"]
            }]
        },
        addSalesItem: {
            url: "addSalesItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["sales.total", "salesItem.purchase", "salesItem.selling", "salesItem.discount", "salesItem.disPrice", "salesItem.postDis", "salesItem.price", "salesItem.num", "salesItem.trnum", "salesItem.total", "salesItem.rawCvalue", "salesItem.cvalue"],
                query: [{
                    result: "salesItem",
                    args: ["disPrice", "discount", "num", "postDis", "price", "purchase", "rawCvalue", "selling", "total", "cvalue"]
                }]
            }
        },
        updateSalesItem: {
            url: "updateSalesItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["salesItem.num", "salesItem.total", "sales.total"],
                query: [{
                    result: "salesItem",
                    args: ["num", "total"]
                }]
            }
        },
        updateSalesItemForBalance: {
            url: "updateSalesItemForBalance.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["salesItem.cvalue"]
            }
        },
        deleteSalesItem: {
            url: "deleteSalesItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["sales.total", "salesItem.purchase", "salesItem.selling", "salesItem.discount", "salesItem.disPrice", "salesItem.postDis", "salesItem.price", "salesItem.num", "salesItem.total", "salesItem.rawCvalue", "salesItem.cvalue"]
            }
        },
        
        pageSalesRefunds: {
            url: "pageSalesRefunds.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total"]
            }]
        },
        querySalesRefundsBySid: {
            url: "querySalesRefundsBySid.do",
            type: "query",
            tranargs: [{
                result: "refundses",
                args: ["total"]
            }]
        },
        querySalesRefundsByRid: {
            url: "querySalesRefundsByRid.do",
            type: "query",
            tranargs: [{
                result: "refunds",
                args: ["total"]
            }]
        },
        querySalesRefundsItemBySid: {
            url: "querySalesRefundsItemBySid.do",
            type: "query",
            tranargs: [{
                result: "refundsItems",
                args: ["num", "total"]
            }, {
                result: "refundsItems-salesItem",
                args: ["purchase", "selling", "discount", "disPrice", "postDis", "price", "num", "total", "rawCvalue", "cvalue"]
            }]
        },
        querySalesRefundsItemByRid: {
            url: "querySalesRefundsItemByRid.do",
            type: "query",
            tranargs: [{
                result: "refundsItems",
                args: ["num", "total"]
            }, {
                result: "refundsItems-salesItem",
                args: ["purchase", "selling", "discount", "disPrice", "postDis", "price", "num", "total", "rawCvalue", "cvalue"]
            }]
        },
        sendSalesRefunds: {
            url: "sendSalesRefunds.do"
        },
        affirmSalesRefunds: {
            url: "affirmSalesRefunds.do"
        },
        
        pageOales: {
            url: "pageOales.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "award", "profit", "cost", "threshold"]
            }]
        },
        pageOalesForAccount: {
            url: "pageOalesForAccount.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "award", "profit", "cost", "threshold"]
            }]
        },
        queryOalesByOrderId: {
            url: "queryOalesByOrderId.do",
            type: "query",
            tranargs: [{
                result: "oaleses",
                args: ["total", "award", "profit", "cost", "threshold"]
            }]
        },
        addOales: {
            url: "addOales.do",
            type: "update",
            tranargs: {
                args: ["oales.total", "oales.cost", "oales.threshold"]
            }
        },
        updateOales: {
            url: "updateOales.do",
            type: "update",
            tranargs: {
                args: ["oales.total", "oales.award", "oales.profit", "oales.cost", "oales.threshold"]
            }
        },
        refundOales: {
            url: "refundOales.do",
            type: "update",
            tranargs: {
                args: ["oales.total", "oales.award", "oales.profit", "oales.cost"]
            }
        },
        scaleOales: {
            url: "scaleOales.do"
        },
        activityOales: {
            url: "activityOales.do"
        },
        deleteOales: {
            url: "deleteOales.do"
        },
        amountOales: {
            url: "amountOales.do",
            type: "query",
            tranargs: [{
                result: "",
                args: ["amount"]
            }]
        },
        abateOales: {
            url: "abateOales.do"
        },

        confirmOales: {
            url: "confirmOales.do"
        },
        submitOales: {
            url: "submitOales.do"
        },
        cancelOales: {
            url: "cancelOales.do"
        },

        rejectOales: {
            url: "rejectOales.do"
        },

        checkOales: {
            url: "checkOales.do"
        },

        finishOales: {
            url: "finishOales.do"
        },

        pageOalesPay: {
            url: "pageOalesPay.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["money"]
            }, {
                result: "paging-data-oales",
                args: ["total", "award", "profit", "cost", "threshold"]
            }]
        },
        queryOalesPay: {
            url: "queryOalesPay.do",
            type: "query",
            tranargs: [{
                result: "oalesPays",
                args: ["money"]
            }]
        },
        addOalesPay: {
            url: "addOalesPay.do",
            type: "update",
            tranargs: {
                args: ["oalesPay.money"]
            }
        },
        updateOalesPay: {
            url: "updateOalesPay.do",
            type: "update",
            tranargs: {
                args: ["oalesPay.money"]
            }
        },
        updateOalesPayForAdvance: {
            url: "updateOalesPayForAdvance.do"
        },
        deleteOalesPay: {
            url: "deleteOalesPay.do"
        },

        // ==================== OalesItem - 外销单项目明细 ====================
        pageOalesItem: {
            url: "pageOalesItem.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["price", "num", "total"]
            }]
        },
        queryOalesItem: {
            url: "queryOalesItem.do",
            type: "query",
            tranargs: [{
                result: "oalesItems",
                args: ["price", "num", "total"]
            }]
        },
        addOalesItem: {
            url: "addOalesItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["oales.total", "oalesItem.price", "oalesItem.num", "oalesItem.total"],
                query: [{
                    result: "oalesItem",
                    args: ["price", "num", "total"]
                }]
            }
        },
        deleteOalesItem: {
            url: "deleteOalesItem.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["oales.total"]
            }
        },
        pageOalesRecord: {
            url: "pageOalesRecord.do",
            result: "paging-data-oalesRecord"
        },
        queryOalesRecordByOid: {
            url: "queryOalesRecordByOid.do",
            result: "oalesRecords"
        },

        pageSalesBalance: {
            url: "pageSalesBalance.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }, {
                result: "paging-data-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },

        pageSalesBalanceForDompany: {
            url: "pageSalesBalanceForDompany.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }, {
                result: "paging-data-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },

        updateSalesBalanceForVBalance: {
            url: "updateSalesBalanceForVBalance.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["salesBalance.vbalance"]
            }
        },

        querySalesOperateBySid: {
            url: "querySalesOperateBySid.do",
            type: "query"
        },

        querySalesBalance: {
            url: "querySalesBalance.do",
            type: "query",
            tranargs: [{
                result: "salesBalances",
                args: ["balance", "pbalance", "total", "vbalance", "difference", "coupon", "allowance"]
            }, {
                result: "salesBalances-sales",
                args: ["total"]
            }]
        },

        querySalesBalanceByOrderId: {
            url: "querySalesBalanceByOrderId.do",
            type: "query",
            tranargs: [{
                result: "salesBalances",
                args: ["balance", "pbalance", "total", "vbalance", "difference", "coupon", "allowance"]
            }, {
                result: "salesBalances-sales",
                args: ["total"]
            }]
        },

        updateSalesBalanceForPBalance: {
            url: "updateSalesBalanceForPBalance.do",
            intercept: true,
            type: "update",
            tranargs: {
                args: ["salesBalance.pbalance"]
            }
        },

        rpreSalesBalance: {
            url: "rpreSalesBalance.do"
        },

        passSalesBalance: {
            url: "passSalesBalance.do"
        },
        preSalesBalance: {
            url: "preSalesBalance.do"
        },
        vpostSalesBalance: {
            url: "vpostSalesBalance.do"
        },
        postSalesBalance: {
            url: "postSalesBalance.do"
        },
        rejectSalesBalance: {
            url: "rejectSalesBalance.do"
        },
        querySalesBalanceItemBySbid: {
            url: "querySalesBalanceItemBySbid.do",
            type: "query",
            tranargs: [{
                result: "salesBalanceItems",
                args: ["cvalue", "num", "rawCvalue", "total"]
            }, {
                result: "salesBalanceItems-salesItem",
                args: ["cvalue", "disPrice", "discount", "num", "postDis", "price", "purchase", "rawCvalue", "selling", "total"]
            }]
        },

        addSalesActivityItem: {
            url: "addSalesActivityItem.do",
            type: "update",
            tranargs: {
                args: ["salesActivityItems.money", "salesActivityItems.num", "salesActivityItems.integral", "salesActivityItems.expendPrice", "salesActivityItems.discountPrice", "salesActivity.amount"]
            }
        },

        querySalesActivityItem: {
            url: "querySalesActivityItem.do",
            type: "query",
            tranargs: [{
                result: "salesActivityItems",
                args: ["money", "num", "integral", "expendPrice", "discountPrice"]
            }]
        },
        amountSalesActivity: {
            url: "amountSalesActivity.do"
        },
        amountSalesActivityForActivity: {
            url: "amountSalesActivityForActivity.do",
            type: "query",
            tranargs: [{
                result: "salesActivity",
                args: ["amount"]
            }]
        },
        amountSalesActivityForPayment: {
            url: "amountSalesActivityForPayment.do",
            type: "query",
            tranargs: [{
                result: "salesActivity",
                args: ["amount"]
            }]
        },

        updateSalesForActivity: {
            url: "updateSalesForActivity.do"
        },

        abateSalesActivityItem: {
            url: "abateSalesActivityItem.do"
        },
        receiveSalesActivityItem: {
            url: "receiveSalesActivityItem.do"
        },

        deliveSalesActivityItem: {
            url: "deliveSalesActivityItem.do"
        },
        unrefundSalesActivityItem: {
            url: "unrefundSalesActivityItem.do"
        },
        upgradeSalesActivityItem: {
            url: "upgradeSalesActivityItem.do"
        },
        refundSalesActivityItem: {
            url: "refundSalesActivityItem.do"
        },
        expendSalesActivityItem: {
            url: "expendSalesActivityItem.do",
            type: "update",
            tranargs: {
                args: ["salesActivityItem.expendPrice"]
            }
        },
        discountSalesActivityItem: {
            url: "discountSalesActivityItem.do",
            type: "update",
            tranargs: {
                args: ["salesActivityItem.discountPrice"]
            }
        },
        sendSalesActivityItem: {
            url: "sendSalesActivityItem.do"
        },
        affirmSalesActivityItem: {
            url: "affirmSalesActivityItem.do"
        },

        querySalesActivityRecord: {
            url: "querySalesActivityRecord.do",
            demo: true,
            type: "query",
            tranargs: [{
                result: "salesActivityRecords-salesActivityItem",
                args: ["money", "num", "integral", "expendPrice", "discountPrice"]
            }]
        },
        addSalesActivityRecord: {
            url: "addSalesActivityRecord.do"
        },

        pageSalesForPompany: {
            url: "pageSalesForPompany.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "interceptount", "venderMaling", "amount"]
            }]
        },

        pageSalesForBalanceByPompany: {
            url: "pageSalesForBalanceByPompany.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },

        pageSalesBalanceForPompany: {
            url: "pageSalesBalanceForPompany.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }, {
                result: "paging-data-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },

        pageSalesForSupplier: {
            url: "pageSalesForSupplier.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },

        pageSalesBalanceForSupplier: {
            url: "pageSalesBalanceForSupplier.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }, {
                result: "paging-data-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        pageSalesBalanceForCheck: {
            url: "pageSalesBalanceForCheck.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["balance", "difference", "total", "allowance", "vbalance", "pbalance", "coupon", "rate"]
            }, {
                result: "paging-data-sales",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        pageSalesByOrderId: {
            url: "pageSalesByOrderId.do",
            type: "query",
            tranargs: [{
                result: "paging-data",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        querySalesByOrderId: {
            url: "querySalesByOrderId.do",
            type: "query",
            tranargs: [{
                result: "saleses",
                args: ["total", "maling", "coupon", "depositpay", "fullpay", "amount", "venderMaling"]
            }]
        },
        advSalesBalance: {
            url: "advSalesBalance.do"
        },
        revSalesBalance: {
            url: "revSalesBalance.do"
        },
        pageSalesActivity: {
            url: "pageSalesActivity.do",
            type: "query",
            tranargs: [{
                result: "paging-data-sales",
                args: ["total", "fullpay", "depositpay", "amount", "maling", "coupon", "venderMaling"]
            }]
        },
        querySalesFunction: {
            url: "querySalesFunction.do"
        },
        querySalesFunctionByName: {
            url: "querySalesFunctionByName.do"
        },
        pageSalesFunction: {
            url: "pageSalesFunction.do"
        },
        addSalesFunction: {
            url: "addSalesFunction.do"
        },
        updateSalesFunction: {
            url: "updateSalesFunction.do"
        },
        deleteSalesFunction: {
            url: "deleteSalesFunction.do"
        },

        pageSalesDeliveryItem: {
            url: "pageSalesDeliveryItem.do",
            type: "query",
            tranargs: [{
                result: "paging-data-salesItem",
                args: ["initnum", "num", "trnum"]
            }]
        },
        pageSalesDeliveryItemForSupplier: {
            url: "pageSalesDeliveryItemForSupplier.do",
            type: "query",
            tranargs: [{
                result: "paging-data-salesItem",
                args: ["initnum", "num", "trnum"]
            }]
        },
        pageSalesDeliveryItemForInstorer: {
            url: "pageSalesDeliveryItemForInstorer.do",
            type: "query",
            tranargs: [{
                result: "paging-data-salesItem",
                args: ["initnum", "num", "trnum"]
            }]
        },
        querySalesDeliveryItem: {
            url: "querySalesDeliveryItem.do",
            type: "query",
            tranargs: [{
                result: "salesDeliveryItems-salesItem",
                args: ["initnum", "num", "trnum"]
            }]
        },
        tranSalesDeliveryItem: {
            url: "tranSalesDeliveryItem.do",
            type: "update",
            tranargs: {
                args: ["salesDeliveryItems.trnum"]
            }
        },
        checkSalesDeliveryItem: {
            url: "checkSalesDeliveryItem.do"
        },
        confirmSalesDeliveryItem: {
            url: "confirmSalesDeliveryItem.do"
        },
        finishSalesDeliveryItem: {
            url: "finishSalesDeliveryItem.do"
        },
        balanceSalesDeliveryItem: {
            url: "balanceSalesDeliveryItem.do"
        },
        deliveSalesDeliveryItem: {
            url: "deliveSalesDeliveryItem.do",
        },
        updateSalesDeliveryItem: {
            url: "updateSalesDeliveryItem.do",
        },
        deliveSalesDelivery: {
            url: "deliveSalesDelivery.do",
        },

        addSalesPicture: {
            url: "addSalesPicture.do",
            intercept: true
        },
        querySalesPicture: {
            url: "querySalesPicture.do"
        },
        deleteSalesPicture: {
            url: "deleteSalesPicture.do"
        },
        querySalesProfileByOrderId: {
            url: "querySalesProfileByOrderId.do"
        },
        handleSalesProfile: {
            url: "handleSalesProfile.do"
        },
        makeSalesProfile: {
            url: "makeSalesProfile.do"
        },
        addSalesProfileBrand: {
            url: "addSalesProfileBrand.do"
        },
        updateSalesProfileBrand: {
            url: "updateSalesProfileBrand.do"
        },
        querySalesPreFollowupByOrderId: {
            url: "querySalesPreFollowupByOrderId.do",
            type: "query"
        },
        countSalesPreFollowup: {
            url: "countSalesPreFollowup.do",
            type: "query"
        },
        addSalesPreFollowup: {
            url: "addSalesPreFollowup.do"
        },
        deleteSalesPreFollowup: {
            url: "deleteSalesPreFollowup.do"
        },
        querySalesPostFollowupBySid: {
            url: "querySalesPostFollowupBySid.do",
            type: "query"
        },
        countSalesPostFollowup: {
            url: "countSalesPostFollowup.do",
            type: "query"
        },
        addSalesPostFollowup: {
            url: "addSalesPostFollowup.do"
        },
        deleteSalesPostFollowup: {
            url: "deleteSalesPostFollowup.do"
        },
    }
});

$.extend(tools, {
    sales: {
        info: function(content, sid) {

            com.post(api.sales.querySalesBySid, {
                "sales.sid": sid
            }, function(res) {

                var sales = res.sales;

                var isAffirm = constant.sales().sales.isAffirm.keys[sales.isAffirm];

                com.showTip(content, "装修单号:" + sales.orderId + "<br\>销售单号:" + sales.no + "<br\>是否确认:" + isAffirm, "bottom");
            });
        }
    }
});
;
