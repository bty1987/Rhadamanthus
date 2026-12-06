package com.fanglin.esign.service.impl;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.communion.dao.CustomerDao;
import com.fanglin.communion.po.CustomerPO;
import com.fanglin.data.common.dao.SignetDao;
import com.fanglin.data.po.SignetPO;
import com.fanglin.decoration.dao.DecorationContractDao;
import com.fanglin.decoration.po.DecorationContractPO;
import com.fanglin.elecsign.enums.ElecsignProvider;
import com.fanglin.elecsign.po.ElecsignAuthPO;
import com.fanglin.elecsign.router.ElecsignRouter;
import com.fanglin.esign.service.ESignCallbackService;
import com.fanglin.utils.DateUtil;

/**
 * e签宝回调业务实现 —— 逻辑自 ESignAuthCallbackAction 原样迁移(含容错语义), 见接口注释。
 *
 * <p>
 * ⚠️ authCallback 的机构分支在事务内做 identity-info 网络调用(e签宝取 orgId), 违背"事务内避免网络调用"
 * 的理想形态——回调低频且放量前零流量, 主问题是"无事务必炸", 网络调用出事务的拆分(编程式事务)留待放量评估。
 */
@Service("esignCallbackService")
public class ESignCallbackServiceImpl implements ESignCallbackService {

	@Autowired
	private SignetDao signetDao;

	@Autowired
	private CustomerDao customerDao;

	@Autowired
	private com.fanglin.elecsign.dao.ElecsignAuthDao elecsignAuthDao;

	@Autowired
	private ElecsignRouter elecsignRouter;

	@Autowired
	private DecorationContractDao decorationContractDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String authCallback(String authAction, String flowId, String psnId) {

		if (flowId == null || flowId.trim().isEmpty()) {
			return "no authFlowId";
		}

		SignetPO signetPO = signetDao.querySignetByToken(flowId);

		if (signetPO == null) {
			return "signet not found";
		}

		// 认证通过
		if ("SIGN_FLOW_PASS".equals(authAction)) {
			try {
				// 机构分支: identity-info 取 orgId 写回 + 状态推进(对齐人工 confirmSignet); ⚠️事务内网络调用, 见类注释
				elecsignRouter.route(signetPO.getProvider(), signetPO.getCompany()).company(signetPO);
				signetPO.setStatus(SignetPO.STATUS_CONFIRM_INT);
				signetDao.update(signetPO);
			} catch (Exception e) {
				// 回调内失败不阻断应答, 人工确认兜底
			}
		}

		// 个人认证回调: psnId 在 psnInfo 里, 按 token(authFlowId) 反查认证行写回 signno + 状态推进;
		// 行查不到(未迁入/新表未建)回退 customer.token 反查——双写保持 customer 兼容视图
		if (psnId != null && !psnId.trim().isEmpty()) {

			ElecsignAuthPO authPO = null;

			try {
				authPO = elecsignAuthDao.queryElecsignAuthByToken(flowId);
			} catch (Exception e) {
				// 兜底: 新表不可用, 走 customer 回查
			}

			if (authPO != null) {
				authPO.setSignno(psnId);
				authPO.setStatus(ElecsignAuthPO.STATUS_AUTH_INT);

				try {
					elecsignAuthDao.update(authPO);

					// customer 双写(最近一次认证视图), 行侧为准; get须Long装箱(PO主键Long,int装箱Integer报wrong type)
					CustomerPO synced = customerDao.get((long) authPO.getCid());
					if (synced != null) {
						synced.setProvider((short) 2);
						synced.setSignno(psnId);
						if (synced.getStatus() == CustomerPO.STATUS_INIT_INT) synced.setStatus(CustomerPO.STATUS_AUTH_INT);
						customerDao.update(synced);
					}

					return "success";
				} catch (Exception e) {
					// 行更新失败落 customer 兜底
				}
			}

			CustomerPO customerPO = customerDao.queryCustomerByToken(flowId);

			if (customerPO != null) {
				customerPO.setSignno(psnId);
				// 回调必然来自e签宝, provider幂等兜底(防数据修正后命名空间错位)
				customerPO.setProvider((short) 2);
				customerPO.setStatus(CustomerPO.STATUS_AUTH_INT);
				customerDao.update(customerPO);
			}
		}

		return "success";
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String signFlowComplete(String signFlowId, String signFlowStatus) {

		if (signFlowId == null || signFlowId.trim().isEmpty()) {
			return "no signFlowId";
		}

		// 完结子状态: 2完成/3撤销/5过期/7拒签; 参数缺失按完成处理(action 已表明是完结回调)
		if (signFlowStatus != null && !"2".equals(signFlowStatus.trim())) {
			return "skip flowStatus=" + signFlowStatus;
		}

		try {
			List<DecorationContractPO> contractPOs = decorationContractDao.queryDecorationContractByFlowId(ElecsignProvider.ESIGN.code(), signFlowId);

			if (contractPOs == null || contractPOs.isEmpty()) {
				return "contract not found";
			}

			DecorationContractPO contractPO = contractPOs.get(0);

			if (contractPO.getStatus() == DecorationContractPO.STATUS_VALID_INT) {
				contractPO.setStatus(DecorationContractPO.STATUS_SIGN_INT);
				contractPO.setCussignTime(DateUtil.getDateToTimestamp(new Date()));
				decorationContractDao.update(contractPO);
			}
		} catch (Exception e) {
			// 回调内失败不阻断应答(200即应答成功), 人工确认兜底
		}

		return "success";
	}

}
