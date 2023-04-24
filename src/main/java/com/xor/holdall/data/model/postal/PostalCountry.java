package com.xor.holdall.data.model.postal;

import com.xor.groundwork.commons.utils.CommonUtils;

public enum PostalCountry {
    INDIA("+91", "IN"),
    VIETNAM("+84", "VN");

    private final String communicationCountryCode;
    private final String countryCodeStr;

    PostalCountry(String communicationCountryCode, String countryCodeStr) {
        this.communicationCountryCode = communicationCountryCode;
        this.countryCodeStr = countryCodeStr;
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

    public String getCommunicationCountryCode() {
        return communicationCountryCode;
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

    @Override
    public String toString() {
        return getDisplayName();
    }

}
