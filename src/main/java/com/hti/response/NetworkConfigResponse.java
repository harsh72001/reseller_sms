package com.hti.response;

import com.hti.enums.DomainType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Domain and IP choice of the user")
public class NetworkConfigResponse {
    private Long userId;
    private DomainType domainType;
    private String domainName;
    private String ipCountryCode;
    private Integer ipCount;
    @Schema(description = "IPs included in the selected plan")
    private Integer includedIps;
    @Schema(description = "IPs above the included IPs (charged extra)")
    private Integer extraIps;
}
