package com.fanglin.data.material.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.material.dao.NoodsDao;
import com.fanglin.data.material.service.NoodsService;
import com.fanglin.common.po.CountingPO;
import com.fanglin.common.service.CountingService;
import com.fanglin.data.material.vo.NoodsVO;
import com.fanglin.data.po.NoodsPO;
import com.fanglin.quotation.dao.NormChangeRecordDao;
import com.fanglin.quotation.po.NormChangeRecordPO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.Paging;

@Service("noodsService")
@Transactional(readOnly = true)
public class NoodsServiceImpl implements NoodsService {

	@Autowired
	private NoodsDao noodsDao;

	@Autowired
	private NormChangeRecordDao normChangeRecordDao;

	@Autowired
	private CountingService countingService;

	@Override
	public void pageNoods(Paging paging, List<Filter> filters, int company) throws FLException {

		List<NoodsPO> noodsPOs = noodsDao.pageNoods(paging, filters, company);
		List<NoodsVO> noodsVOs = new ArrayList<NoodsVO>();

		NoodsVO noodsVO;

		for (NoodsPO noodsPO : noodsPOs) {

			noodsVO = new NoodsVO();

			BeanUtil.copyProperties(noodsPO, noodsVO);

			noodsVOs.add(noodsVO);
		}

		// 上级定材名称回填: 引用行(pnid>0)按pnid批量查集团行, 防循环单查
		List<Long> pnids = new ArrayList<Long>();

		for (NoodsVO item : noodsVOs) {
			if (item.getPnid() != null && item.getPnid() > 0) {
				pnids.add(item.getPnid());
			}
		}

		if (!pnids.isEmpty()) {

			Map<Long, NoodsPO> parents = new HashMap<Long, NoodsPO>();

			for (NoodsPO parentPO : noodsDao.queryNoodsByNids(pnids)) {
				parents.put(parentPO.getNid(), parentPO);
			}

			for (NoodsVO item : noodsVOs) {
				if (item.getPnid() != null && item.getPnid() > 0) {
					NoodsPO parentPO = parents.get(item.getPnid());

					// 上级定材已不存在时不回填, 不影响列表展示
					if (parentPO == null) continue;

					item.setParentName(parentPO.getName());
					item.setParentNo(parentPO.getNo());
				}
			}
		}

		paging.setData(noodsVOs);
	}

	@Override
	public NoodsVO queryNoods(NoodsVO noodsVO) throws FLException {

		NoodsPO noodsPO = noodsDao.get(noodsVO.getNid());
		noodsVO = new NoodsVO();

		BeanUtil.copyProperties(noodsPO, noodsVO);

		return noodsVO;
	}

	@Override
	public List<NoodsVO> queryNoodsByName(NoodsVO noodsVO, int company) {

		List<NoodsPO> noodsPOs = noodsDao.queryNoodsByName(noodsVO.getName(), 10, company);
		List<NoodsVO> noodsVOs = new ArrayList<NoodsVO>();

		for (NoodsPO noodsPO : noodsPOs) {

			noodsVO = new NoodsVO();

			BeanUtil.copyProperties(noodsPO, noodsVO);

			noodsVOs.add(noodsVO);
		}

		return noodsVOs;
	}

	@Override
	public List<NoodsVO> queryNoodsForGroup(NoodsVO noodsVO) {

		List<NoodsPO> noodsPOs = noodsDao.queryNoodsForGroup(noodsVO.getName(), 10);
		List<NoodsVO> noodsVOs = new ArrayList<NoodsVO>();

		for (NoodsPO noodsPO : noodsPOs) {

			NoodsVO noodsVO2 = new NoodsVO();

			BeanUtil.copyProperties(noodsPO, noodsVO2);

			noodsVOs.add(noodsVO2);
		}

		return noodsVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addNoods(NoodsVO noodsVO, int company) throws FLException {

		NoodsPO noodsPO = new NoodsPO();

		BeanUtil.copyProperties(noodsVO, noodsPO);

		// 编码发号(ND+6位流水, counting基准行已按MAX(nid)+1预置, 新号必大于全部存量编号)
		int count = countingService.queryCountingByTypeDate(CountingPO.TYPE_NOODS_INT, "0000", 0);

		noodsPO.setNo("ND" + FormatUtil.fillZero(count, "000000"));
		noodsPO.setStatus(NoodsPO.STATUS_ENABLE_INT);
		noodsPO.setCompany(company);

		noodsDao.save(noodsPO);

		BeanUtil.copyProperties(noodsPO, noodsVO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateNoods(NoodsVO noodsVO, String userId) throws FLException {

		NoodsPO noodsPO = noodsDao.get(noodsVO.getNid());

		if (noodsPO == null) {
			throw new FLException(130118, "定材不存在");
		}

		// 变更记录: 定材浮动额(先读旧值, surplus 变了才记)
		int oldSurplus = noodsPO.getSurplus();

		BeanUtil.copyProperties(noodsVO, noodsPO);

		noodsDao.update(noodsPO);

		if (noodsVO.getSurplus() != null && noodsVO.getSurplus() != oldSurplus) {
			normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NOODS_SURPLUS_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId)
					.refId(noodsPO.getNid()).refNo(noodsPO.getName())
					.before(String.format("浮动量: %d", oldSurplus)).after(String.format("浮动量: %d", noodsPO.getSurplus())));
		}

		return 0;
	}

	// 换绑前快照描述(集团行nid或"无")
	private String pnidDesc(Long pnid) {
		return pnid != null && pnid > 0 ? String.valueOf(pnid) : "无";
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int bindNoodsParent(NoodsVO noodsVO, String userId) throws FLException {

		NoodsPO noodsPO = noodsDao.get(noodsVO.getNid());

		if (noodsPO == null) {
			throw new FLException(130118, "定材不存在");
		}

		NoodsPO parentPO = noodsDao.get(noodsVO.getPnid());

		// 目标必须是启用状态的集团定材(company=0), 且不能绑自身
		if (parentPO == null || parentPO.getCompany() != 0 || parentPO.getStatus() != NoodsPO.STATUS_ENABLE_INT || parentPO.getNid() == noodsPO.getNid()) {
			throw new FLException(130119, "集团定材不存在或不可引用");
		}

		String before = "引用集团定材: " + pnidDesc(noodsPO.getPnid());

		// 换绑: pnid指向新集团行, 名称/售价/结算价刷新为集团快照, 浮动量保留
		noodsPO.setPnid(parentPO.getNid());
		noodsPO.setName(parentPO.getName());
		noodsPO.setSelling(parentPO.getSelling());
		noodsPO.setBalance(parentPO.getBalance());

		noodsDao.update(noodsPO);

		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NOODS_BIND_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId)
				.refId(noodsPO.getNid()).refNo(noodsPO.getNo() != null ? noodsPO.getNo() : noodsPO.getName())
				.before(before).after("引用集团定材: " + parentPO.getNid() + "(" + parentPO.getName() + ")"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateNoodsForStatus(NoodsVO noodsVO) throws FLException {

		NoodsPO noodsPO = noodsDao.get(noodsVO.getNid());

		if (noodsPO == null) {
			throw new FLException(130118, "定材不存在");
		}

		noodsPO.setStatus(noodsVO.getStatus());

		noodsDao.update(noodsPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateNoodsForCalc(NoodsVO noodsVO) throws FLException {

		NoodsPO noodsPO = noodsDao.get(noodsVO.getNid());

		if (noodsPO == null) {
			throw new FLException(130118, "定材不存在");
		}

		noodsPO.setCalc(noodsVO.getCalc());

		noodsDao.update(noodsPO);

		return 0;
	}

}
