package com.hti.service;

import com.hti.request.NetworkConfigRequest;
import com.hti.response.NetworkConfigResponse;

public interface NetworkConfigService {

    NetworkConfigResponse saveNetworkConfig(Long userId, NetworkConfigRequest request);

    NetworkConfigResponse getNetworkConfig(Long userId);
}
