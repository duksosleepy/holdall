package com.xor.holdall.data.model.postal;

import com.xor.groundwork.commons.utils.CommonUtils;

public enum PostalCountry {
	INDIA("+91", "IN");

	private final String communictionCountryCode;
	private final String countryCodeStr;

	PostalCountry(String communictionCountryCode, String countryCodeStr) {
		this.communictionCountryCode = communictionCountryCode;
		this.countryCodeStr = countryCodeStr;
	}

	public String getCommunictionCountryCode() {
		return communictionCountryCode;
	}

	public String getCountryCodeStr() {
		return countryCodeStr;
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
	public static PostalCountry forDisplayName(String displayName) {
		for (PostalCountry country : values()) {
			if (displayName.equalsIgnoreCase(country.getDisplayName())) {
				return country;
			}
		}
		return null;
	}

	@Override
	public String toString() {
		return getDisplayName();
	}

}
