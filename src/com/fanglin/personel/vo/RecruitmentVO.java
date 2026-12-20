package com.fanglin.personel.vo;

import java.io.Serializable;
import java.sql.Timestamp;

import org.apache.struts2.json.annotations.JSON;

public class RecruitmentVO implements Serializable {

	private static final long serialVersionUID = -3459232664793776704L;

	private Long rid;

	private String name;

	private String identity;

	private String nation;

	private String place;

	private Integer weight;

	private Integer height;

	private Short employWay;

	private Short householdType;

	private Short political;

	private Short education;

	private String phone;

	private String wechat;

	private String qq;

	private String address;

	private String nativePlace;

	private String hometownPlace;

	private String specialty;

	private String emergencyMan;

	private String emergencyPhone;

	private Short isMarried;

	private Short isBirth;

	private Short isHouse;

	private Short isCar;

	private Short isHouseLoan;

	private Short isCarLoan;

	private Short isCarID;

	private Short isPassID;

	private Short isHMID;

	private Short isTWID;

	private Short isContract;

	private Short isSnsurance;

	private Short isFire;

	private Short isCnsurance;

	private Short isCompete;

	private Short isTrain;

	private Short isCriminal;

	private Short isDisease;

	private Short status;

	private String photoPath;

	private String identityPathF;

	private String identityPathB;

	private Timestamp createTime;

	private String createUser;

	private Integer companyId;

	private String duty;

	public Long getRid() {
		return rid;
	}

	public void setRid(Long rid) {
		this.rid = rid;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getIdentity() {
		return identity;
	}

	public void setIdentity(String identity) {
		this.identity = identity;
	}

	public String getNation() {
		return nation;
	}

	public void setNation(String nation) {
		this.nation = nation;
	}

	public String getPlace() {
		return place;
	}

	public void setPlace(String place) {
		this.place = place;
	}

	public Integer getWeight() {
		return weight;
	}

	public void setWeight(Integer weight) {
		this.weight = weight;
	}

	public Integer getHeight() {
		return height;
	}

	public void setHeight(Integer height) {
		this.height = height;
	}

	public Short getEmployWay() {
		return employWay;
	}

	public void setEmployWay(Short employWay) {
		this.employWay = employWay;
	}

	public Short getHouseholdType() {
		return householdType;
	}

	public void setHouseholdType(Short householdType) {
		this.householdType = householdType;
	}

	public Short getPolitical() {
		return political;
	}

	public void setPolitical(Short political) {
		this.political = political;
	}

	public Short getEducation() {
		return education;
	}

	public void setEducation(Short education) {
		this.education = education;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getWechat() {
		return wechat;
	}

	public void setWechat(String wechat) {
		this.wechat = wechat;
	}

	public String getQq() {
		return qq;
	}

	public void setQq(String qq) {
		this.qq = qq;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getNativePlace() {
		return nativePlace;
	}

	public void setNativePlace(String nativePlace) {
		this.nativePlace = nativePlace;
	}

	public String getHometownPlace() {
		return hometownPlace;
	}

	public void setHometownPlace(String hometownPlace) {
		this.hometownPlace = hometownPlace;
	}

	public String getSpecialty() {
		return specialty;
	}

	public void setSpecialty(String specialty) {
		this.specialty = specialty;
	}

	public String getEmergencyMan() {
		return emergencyMan;
	}

	public void setEmergencyMan(String emergencyMan) {
		this.emergencyMan = emergencyMan;
	}

	public String getEmergencyPhone() {
		return emergencyPhone;
	}

	public void setEmergencyPhone(String emergencyPhone) {
		this.emergencyPhone = emergencyPhone;
	}

	public Short getIsMarried() {
		return isMarried;
	}

	public void setIsMarried(Short isMarried) {
		this.isMarried = isMarried;
	}

	public Short getIsBirth() {
		return isBirth;
	}

	public void setIsBirth(Short isBirth) {
		this.isBirth = isBirth;
	}

	public Short getIsHouse() {
		return isHouse;
	}

	public void setIsHouse(Short isHouse) {
		this.isHouse = isHouse;
	}

	public Short getIsCar() {
		return isCar;
	}

	public void setIsCar(Short isCar) {
		this.isCar = isCar;
	}

	public Short getIsHouseLoan() {
		return isHouseLoan;
	}

	public void setIsHouseLoan(Short isHouseLoan) {
		this.isHouseLoan = isHouseLoan;
	}

	public Short getIsCarLoan() {
		return isCarLoan;
	}

	public void setIsCarLoan(Short isCarLoan) {
		this.isCarLoan = isCarLoan;
	}

	public Short getIsCarID() {
		return isCarID;
	}

	public void setIsCarID(Short isCarID) {
		this.isCarID = isCarID;
	}

	public Short getIsPassID() {
		return isPassID;
	}

	public void setIsPassID(Short isPassID) {
		this.isPassID = isPassID;
	}

	public Short getIsHMID() {
		return isHMID;
	}

	public void setIsHMID(Short isHMID) {
		this.isHMID = isHMID;
	}

	public Short getIsTWID() {
		return isTWID;
	}

	public void setIsTWID(Short isTWID) {
		this.isTWID = isTWID;
	}

	public Short getIsContract() {
		return isContract;
	}

	public void setIsContract(Short isContract) {
		this.isContract = isContract;
	}

	public Short getIsSnsurance() {
		return isSnsurance;
	}

	public void setIsSnsurance(Short isSnsurance) {
		this.isSnsurance = isSnsurance;
	}

	public Short getIsFire() {
		return isFire;
	}

	public void setIsFire(Short isFire) {
		this.isFire = isFire;
	}

	public Short getIsCnsurance() {
		return isCnsurance;
	}

	public void setIsCnsurance(Short isCnsurance) {
		this.isCnsurance = isCnsurance;
	}

	public Short getIsCompete() {
		return isCompete;
	}

	public void setIsCompete(Short isCompete) {
		this.isCompete = isCompete;
	}

	public Short getIsTrain() {
		return isTrain;
	}

	public void setIsTrain(Short isTrain) {
		this.isTrain = isTrain;
	}

	public Short getIsCriminal() {
		return isCriminal;
	}

	public void setIsCriminal(Short isCriminal) {
		this.isCriminal = isCriminal;
	}

	public Short getIsDisease() {
		return isDisease;
	}

	public void setIsDisease(Short isDisease) {
		this.isDisease = isDisease;
	}

	public Short getStatus() {
		return status;
	}

	public void setStatus(Short status) {
		this.status = status;
	}

	public String getPhotoPath() {
		return photoPath;
	}

	public void setPhotoPath(String photoPath) {
		this.photoPath = photoPath;
	}

	public String getIdentityPathF() {
		return identityPathF;
	}

	public void setIdentityPathF(String identityPathF) {
		this.identityPathF = identityPathF;
	}

	public String getIdentityPathB() {
		return identityPathB;
	}

	public void setIdentityPathB(String identityPathB) {
		this.identityPathB = identityPathB;
	}

	@JSON(format = "yyyy-MM-dd HH:mm:ss")
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public String getDuty() {
		return duty;
	}

	public void setDuty(String duty) {
		this.duty = duty;
	}
}
