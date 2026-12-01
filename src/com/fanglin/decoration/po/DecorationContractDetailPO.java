package com.fanglin.decoration.po;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fanglin.decoration.vo.DecorationContractDetailVO;
import com.fanglin.utils.BeanUtil;

/**
 * 合同注入数据留档(1:1伴生表, dcid关联decorationcontract):
 * 模板生成合同时服务端最终注入内容快照, 键值段敏感槽位ENC(V1:)加密, 流程上下文键(_flow_*)已剥离;
 * 重制合同覆盖旧留档(同dcid删旧插新), dcrid保留自增主键为1:N版本链演化留空间
 */
@Entity
@Table(name = "decorationcontractdetail", catalog = "decoration")
public class DecorationContractDetailPO implements Serializable {

	private static final long serialVersionUID = 1L;

	private long dcrid;

	private long dcid;

	private String dataContent;

	private String tableContent;

	private Timestamp createTime;

	public DecorationContractDetailPO() {
		super();
	}

	public DecorationContractDetailPO(long dcid) {
		super();
		this.dcid = dcid;
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "dcrid")
	public long getDcrid() {
		return dcrid;
	}

	public void setDcrid(long dcrid) {
		this.dcrid = dcrid;
	}

	@Column(name = "dcid")
	public long getDcid() {
		return dcid;
	}

	public void setDcid(long dcid) {
		this.dcid = dcid;
	}

	@Column(name = "dataContent", columnDefinition = "LONGTEXT")
	public String getDataContent() {
		return dataContent;
	}

	public void setDataContent(String dataContent) {
		this.dataContent = dataContent;
	}

	@Column(name = "tableContent", columnDefinition = "LONGTEXT")
	public String getTableContent() {
		return tableContent;
	}

	public void setTableContent(String tableContent) {
		this.tableContent = tableContent;
	}

	@Column(name = "createTime")
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public DecorationContractDetailVO ptv() {
		return ptv(new DecorationContractDetailVO());
	}

	public DecorationContractDetailVO ptv(DecorationContractDetailVO vo) {
		BeanUtil.copyProperties(this, vo);
		return vo;
	}

}
