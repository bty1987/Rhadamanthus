package com.fanglin.system.po;

import static javax.persistence.GenerationType.IDENTITY;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "operation", catalog = "communion")
public class OperationPO implements java.io.Serializable {

	private static final long serialVersionUID = 6057537266407674722L;

	public static final String COLUMN_OPERATION_STR = "operation";

	public static final String COLUMN_STATUS_STR = "status";

	public static final String COLUMN_TYPE_STR = "type";

	public static final short STATUS_ENABLE_INT = 0;

	public static final short THROUGH_PASS_INT = 1;

	public static final short THROUGH_COMMON_INT = 2;

	public static final short THROUGH_DINGTALK_INT = 3;

	public static final short THROUGH_COMMUNION_INT = 4;

	/** 服务签名档位(2026-12-03 auth 升级方案 §3.3, P3 启用): AppId+HMAC 校验; 1-4 已被占用不得复用 */
	public static final short THROUGH_SERVICE_INT = 5;

	/** 写操作显式标记(2026-12-03 auth 升级方案 §3.4): 1=写(默认,宁严勿松,拦截器 authWriteGuard 开启后强制要求凭证) 0=只读 */
	public static final short WRITE_INT = 1;

	public static final short READONLY_INT = 0;

	public static final String COLUMN_WRITE_STR = "write";

	public static final short TYPE_CHECK_INT = 0;

	public static final short TYPE_PASS_INT = 1;

	public static final short SYSTEM_PLATFORM_INT = 1;

	// ===== Phase 5: 日志记录策略常量（三态语义）=====
	/** 不记录：与 AUTO 等价，语义上表示"运维主动关闭某接口的日志" */
	public static final short LOGFLAG_NONE_INT = 0;

	/** 始终记录：无条件写入 actionLog（敏感操作、关键写接口建议设为 1） */
	public static final short LOGFLAG_ALWAYS_INT = 1;

	/** 自动（默认）：不自动记录，仅当业务侧 ActionLogContext.bind 时才记录 */
	public static final short LOGFLAG_AUTO_INT = 2;

	public static final String COLUMN_LOGFLAG_STR = "logFlag";

	private int oid;

	private ModulePO module;

	private String name;

	private String operation;

	private short system;

	private short status;

	private short through;

	private short type;

	private short write = WRITE_INT;

	private short logFlag = LOGFLAG_AUTO_INT;

	public OperationPO() {
		super();
	}

	public OperationPO(int oid) {
		super();
		this.oid = oid;
	}

	public OperationPO(ModulePO module) {
		super();
		this.module = module;
	}

	public OperationPO(String operation, short system, short status, short through, short type) {
		super();
		this.name = operation;
		this.operation = operation;
		this.system = system;
		this.status = status;
		this.through = through;
		this.type = type;
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "oid")
	public int getOid() {
		return oid;
	}

	public void setOid(int oid) {
		this.oid = oid;
	}

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "moduleId", referencedColumnName = "mid")
	public ModulePO getModule() {
		return module;
	}

	public void setModule(ModulePO module) {
		this.module = module;
	}

	@Column(name = "name")
	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Column(name = "operation")
	public String getOperation() {
		return operation;
	}

	public void setOperation(String operation) {
		this.operation = operation;
	}

	@Column(name = "system")
	public short getSystem() {
		return system;
	}

	public void setSystem(short system) {
		this.system = system;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "through")
	public short getThrough() {
		return through;
	}

	public void setThrough(short through) {
		this.through = through;
	}

	@Column(name = "type")
	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Column(name = "`write`") // write 为 MySQL 保留字, 反引号令 Hibernate 生成 SQL 时加引号
	public short getWrite() {
		return write;
	}

	public void setWrite(short write) {
		this.write = write;
	}

	@Column(name = "logFlag")
	public short getLogFlag() {
		return logFlag;
	}

	public void setLogFlag(short logFlag) {
		this.logFlag = logFlag;
	}

}