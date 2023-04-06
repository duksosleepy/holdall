package com.xor.holdall.data.model;

import com.xor.holdall.data.model.restapiconnection.RestConnection;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Set;

public interface HasRestConnectionExternalData {

    public Set<RestConnectionExternalData> getRestConnectionData();

    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData);

    public default boolean haveDataForConnection(RestConnection connection, String columnId) {
        if (CollectionUtils.isNotEmpty(getRestConnectionData())) {
            Set<RestConnectionExternalData> connections = getRestConnectionData();
            for (RestConnectionExternalData connectionExternalData : connections) {
                if (Objects.equals(connectionExternalData.getConnection().getId(), connection.getId())) {
                    if (StringUtils.isNotBlank(connectionExternalData.getExternalData().get(columnId))) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public default void setExternalData(RestConnection connection, String columnId, String value) {
        RestConnectionExternalData found = null;
        if (CollectionUtils.isNotEmpty(getRestConnectionData())) {
            Set<RestConnectionExternalData> connections = getRestConnectionData();
            for (RestConnectionExternalData connectionExternalData : connections) {
                if (Objects.equals(connectionExternalData.getConnection().getId(), connection.getId())) {
                    found = connectionExternalData;
                }
            }
        }

        if (found == null) {
            found = new RestConnectionExternalData();
            found.setConnection(connection);
            getRestConnectionData().add(found);
        }

        found.getExternalData().put(columnId, value);
    }

    public default String getExternalData(RestConnection connection, String columnId) {
        if (CollectionUtils.isNotEmpty(getRestConnectionData())) {
            Set<RestConnectionExternalData> connections = getRestConnectionData();
            for (RestConnectionExternalData connectionExternalData : connections) {
                if (Objects.equals(connectionExternalData.getConnection().getId(), connection.getId())) {
                    return connectionExternalData.getExternalData().get(columnId);
                }
            }
        }

        return "";
    }

}
