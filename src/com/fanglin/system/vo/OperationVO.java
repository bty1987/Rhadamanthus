package com.fanglin.system.vo;

public class OperationVO implements java.io.Serializable {

	private static final long serialVersionUID = -6174194941685386010L;

	private Integer oid;

	private ModuleVO module;

	private String name;

	private String operation;

	private Short system;

	private Short through;

	private Short type;

	/** 写操作标记(1=写默认/0=只读, 2026-12-03 auth 方案 §3.4) */
	private Short write;

	private Short logFlag;

	public OperationVO(Integer oid) {
		super();
		this.oid = oid;
	}

	public OperationVO(String operation) {
		super();
		this.operation = operation;
	}

	public OperationVO(ModuleVO module) {
		super();
		this.module = module;
	}

	public OperationVO() {
		super();
	}

	public Integer getOid() {
		return oid;
	}

	public void setOid(Integer oid) {
		this.oid = oid;
	}

	public ModuleVO getModule() {
		return module;
	}

	public void setModule(ModuleVO module) {
		this.module = module;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getOperation() {
		return operation;
	}

	public void setOperation(String operation) {
		this.operation = operation;
	}

	public Short getSystem() {
		return system;
	}

	public void setSystem(Short system) {
		this.system = system;
	}

	public Short getThrough() {
		return through;
	}

	public void setThrough(Short through) {
		this.through = through;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

	public Short getLogFlag() {
		return logFlag;
	}

	public void setLogFlag(Short logFlag) {
		this.logFlag = logFlag;
	}

	public Short getWrite() {
		return write;
	}

	public void setWrite(Short write) {
		this.write = write;
	}

}