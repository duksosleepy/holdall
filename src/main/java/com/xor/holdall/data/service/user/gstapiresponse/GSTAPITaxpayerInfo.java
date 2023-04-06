package com.xor.holdall.data.service.user.gstapiresponse;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.model.user.customer.business.CompanyAccountBusiness;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GSTAPITaxpayerInfo {
    private String stjCD;
    private String dty;
    private String lgnm;
    private String gstin;
    private String lstupdt;
    private String ctb;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate rgdt;

    private GSTAPIPradr pradr;
    private String tradeNam;
    private String sts;
    private String ctj;
    private String panNo;

    @JsonProperty("stjCd")
    public String getStjCD() {
        return stjCD;
    }

    @JsonProperty("stjCd")
    public void setStjCD(String value) {
        this.stjCD = value;
    }

    @JsonProperty("dty")
    public String getDty() {
        return dty;
    }

    @JsonProperty("dty")
    public void setDty(String value) {
        this.dty = value;
    }

    @JsonProperty("lgnm")
    public String getLgnm() {
        return lgnm;
    }

    @JsonProperty("lgnm")
    public void setLgnm(String value) {
        this.lgnm = value;
    }

    @JsonProperty("gstin")
    public String getGstin() {
        return gstin;
    }

    @JsonProperty("gstin")
    public void setGstin(String value) {
        this.gstin = value;
    }

    @JsonProperty("lstupdt")
    public String getLstupdt() {
        return lstupdt;
    }

    @JsonProperty("lstupdt")
    public void setLstupdt(String value) {
        this.lstupdt = value;
    }

    @JsonProperty("ctb")
    public String getCtb() {
        return ctb;
    }

    @JsonProperty("ctb")
    public void setCtb(String value) {
        this.ctb = value;
    }

    @JsonProperty("rgdt")
    public LocalDate getRgdt() {
        return rgdt;
    }

    @JsonProperty("rgdt")
    public void setRgdt(LocalDate value) {
        this.rgdt = value;
    }

    @JsonProperty("pradr")
    public GSTAPIPradr getPradr() {
        return pradr;
    }

    @JsonProperty("pradr")
    public void setPradr(GSTAPIPradr value) {
        this.pradr = value;
    }

    @JsonProperty("tradeNam")
    public String getTradeNam() {
        return tradeNam;
    }

    @JsonProperty("tradeNam")
    public void setTradeNam(String value) {
        this.tradeNam = value;
    }

    @JsonProperty("sts")
    public String getSts() {
        return sts;
    }

    @JsonProperty("sts")
    public void setSts(String value) {
        this.sts = value;
    }

    @JsonProperty("ctj")
    public String getCtj() {
        return ctj;
    }

    @JsonProperty("ctj")
    public void setCtj(String value) {
        this.ctj = value;
    }

    @JsonProperty("panNo")
    public String getPanNo() {
        return panNo;
    }

    @JsonProperty("panNo")
    public void setPanNo(String value) {
        this.panNo = value;
    }

    public Business convertToBusiness() {
        Business business = new Business();
        business.setApprovalStatus(ApprovalStatus.APPROVED);
        business.setBusinessName(getLgnm());
        business.setTradeName(getTradeNam());
        business.setDateOfIncorporation(getRgdt());
        business.setGstNo(getGstin());
        business.setPanNo(getPanNo());
        business.setBillingAddress(getPradr().getAddr().convertToPostalAddress(getTradeNam()));
        business.setStauts(getSts());

        return business;
    }

    public CompanyAccountBusiness convertToCompanyAccountBusiness() {
        CompanyAccountBusiness business = new CompanyAccountBusiness();
        business.setApprovalStatus(ApprovalStatus.APPROVED);
        business.setBusinessName(getLgnm());
        business.setTradeName(getTradeNam());
        business.setDateOfIncorporation(getRgdt());
        business.setGstNo(getGstin());
        business.setPanNo(getPanNo());
        business.setBillingAddress(getPradr().getAddr().convertToPostalAddress(getTradeNam()));
        business.setStauts(getSts());

        return business;
    }
}
