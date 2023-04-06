package com.xor.holdall.data.model.postal;

import com.xor.groundwork.commons.utils.CommonUtils;

import java.util.LinkedList;
import java.util.List;

public enum PostalState {
	JAMMU_AND_KASHMIR(1, PostalCountry.INDIA, "JK"),
	HIMACHAL_PRADESH(2, PostalCountry.INDIA, "HP"),
	PUNJAB(3, PostalCountry.INDIA, "PB"),
	CHANDIGARH(4, PostalCountry.INDIA, "CH"),
	UTTARAKHAND(5, PostalCountry.INDIA, "UK"),
	HARYANA(6, PostalCountry.INDIA, "HR"),
	DELHI(7, PostalCountry.INDIA, "DL"),
	RAJASTHAN(8, PostalCountry.INDIA, "RJ"),
	UTTAR_PRADESH(9, PostalCountry.INDIA, "UP"),
	BIHAR(10, PostalCountry.INDIA, "BR"),
	SIKKIM(11, PostalCountry.INDIA, "SK"),
	ARUNACHAL_PRADESH(12, PostalCountry.INDIA, "AR"),
	NAGALAND(13, PostalCountry.INDIA, "NL"),
	MANIPUR(14, PostalCountry.INDIA, "MN"),
	MIZORAM(15, PostalCountry.INDIA, "MZ"),
	TRIPURA(16, PostalCountry.INDIA, "TR"),
	MEGHALAYA(17, PostalCountry.INDIA, "ML"),
	ASSAM(18, PostalCountry.INDIA, "AS"),
	WEST_BENGAL(19, PostalCountry.INDIA, "WB"),
	JHARKHAND(20, PostalCountry.INDIA, "JH"),
	ODISHA(21, PostalCountry.INDIA, "OD"),
	CHATTISGARH(22, PostalCountry.INDIA, "CG"),
	CHHATTISGARH(22, PostalCountry.INDIA, "CG"),
	MADHYA_PRADESH(23, PostalCountry.INDIA, "MP"),
	GUJARAT(24, PostalCountry.INDIA, "GJ"),
	DAMAN_AND_DIU(25, PostalCountry.INDIA, "DD"),
	DADRA_AND_NAGAR_HAVELI(26, PostalCountry.INDIA, "DN"),
	MAHARASHTRA(27, PostalCountry.INDIA, "MH"),
	ANDHRA_PRADESH(28, PostalCountry.INDIA, "AD"),
	KARNATAKA(29, PostalCountry.INDIA, "KA"),
	GOA(30, PostalCountry.INDIA, "GA"),
	LAKSHWADEEP(31, PostalCountry.INDIA, "LD"),
	KERALA(32, PostalCountry.INDIA, "KL"),
	TAMIL_NADU(33, PostalCountry.INDIA, "TN"),
	PUDUCHERRY(34, PostalCountry.INDIA, "PY"),
	PONDICHERRY(34, PostalCountry.INDIA, "PY"),
	ANDAMAN_AND_NICOBAR_ISLANDS(35, PostalCountry.INDIA, "AN"),
	TELANGANA(36, PostalCountry.INDIA, "TS"),
	LADAKH(37, PostalCountry.INDIA, "LA");

	private final int stateCode;
	private final PostalCountry country;
	private static PostalState localState;
	private final String stateCodeStr;

	PostalState(int stateCode, PostalCountry country, String stateCodeStr) {
		this.stateCode = stateCode;
		this.country = country;
		this.stateCodeStr = stateCodeStr;
	}

	public static void setLocalState(PostalState localState) {
		localState = localState == null ? PostalState.MAHARASHTRA : localState;
		PostalState.localState = localState;
	}

	public static PostalState getLocalState() {
		return PostalState.localState;
	}

	public int getStateCode() {
		return stateCode;
	}

	public PostalCountry getCountry() {
		return country;
	}

	public String getStateCodeStr() {
		return stateCodeStr;
	}

	/**
	 * Gets a version of the enum identifier in a human friendly format.
	 *
	 * @return a human friendly version of the identifier
	 */
	public String getDisplayName() {
		return CommonUtils.upperCaseUnderscoreToHumanFriendly(name());
	}

	/**
	 * Gets a enum value for which {@link #getDisplayName()} returns the given
	 * string. Match is case-insensitive.
	 *
	 * @return the enum value with a matching display name
	 */
	public static PostalState forDisplayName(String displayName) {
		for (PostalState state : values()) {
			if (displayName.equalsIgnoreCase(state.getDisplayName())) {
				return state;
			}
		}
		return null;
	}

	public List<PostalState> getValuesForCountry(PostalCountry country) {
		LinkedList<PostalState> result = new LinkedList<>();
		for (PostalState postalState : values()) {
			if (postalState.getCountry().equals(country)) {
				result.add(postalState);
			}
		}

		return result;
	}

	@Override
	public String toString() {
		return getDisplayName() + "(" + getStateCode() + ")";
	}

	public boolean isLocalState() {
		return this.equals(localState);
	}
}
