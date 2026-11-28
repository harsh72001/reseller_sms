package com.hti.request;

import com.hti.enums.DomainType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Domain and IP choice (step 3 of sign-up)")
public class NetworkConfigRequest {

    @Schema(description = "DEFAULT = username.<platform domain>, CUSTOM = user's own domain", example = "DEFAULT")
    @NotNull(message = "Please choose a domain option")
    private DomainType domainType;

    @Schema(description = "Required only when domainType is CUSTOM", example = "sms.mycompany.com")
    @Size(max = 253, message = "Domain is too long")
    private String customDomain;

    @Schema(description = "ISO 3166-1 alpha-2 country code for the IP", example = "IN")
    @NotBlank(message = "Please choose an IP country")
    @Size(min = 2, max = 2, message = "Invalid country code")
    private String ipCountryCode;

    @Schema(description = "Number of IPs needed. IPs above the plan's included IPs are charged", example = "1")
    @NotNull(message = "Please enter the number of IPs")
    @Min(value = 1, message = "At least 1 IP is required")
    @Max(value = 20, message = "Maximum 20 IPs allowed")
    private Integer ipCount;
}
