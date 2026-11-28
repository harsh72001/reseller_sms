package com.hti.service.impl;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hti.entity.ResellerUser;
import com.hti.entity.UserNetworkConfig;
import com.hti.entity.UserSubscription;
import com.hti.enums.DomainType;
import com.hti.enums.TransactionType;
import com.hti.enums.UserStatus;
import com.hti.exception.BadRequestException;
import com.hti.exception.InternalServerException;
import com.hti.exception.NotFoundException;
import com.hti.repository.PaymentTransactionRepository;
import com.hti.repository.ResellerUserRepository;
import com.hti.repository.UserNetworkConfigRepository;
import com.hti.repository.UserSubscriptionRepository;
import com.hti.request.NetworkConfigRequest;
import com.hti.response.NetworkConfigResponse;
import com.hti.service.NetworkConfigService;
import com.hti.util.OnboardingMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NetworkConfigServiceImpl implements NetworkConfigService {

	private static final Set<String> COUNTRY_CODES = Set.of(Locale.getISOCountries());
	private static final Pattern DOMAIN_PATTERN = Pattern
			.compile("^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,24}$");

	private final ResellerUserRepository userRepository;
	private final UserSubscriptionRepository subscriptionRepository;
	private final UserNetworkConfigRepository networkRepository;
	private final PaymentTransactionRepository paymentRepository;
	private final OnboardingMapper mapper;

	@Value("${domain:example.com}")
	private String platformDomain;

	@Override
	@Transactional
	public NetworkConfigResponse saveNetworkConfig(Long userId, NetworkConfigRequest request) {
		ResellerUser user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
		if (user.getStatus() != UserStatus.DRAFT) {
			throw new BadRequestException("Domain and IP can no longer be changed here");
		}
		UserSubscription sub = subscriptionRepository.findByUserId(userId)
				.orElseThrow(() -> new BadRequestException("Please select a plan first"));

		String country = request.getIpCountryCode().trim().toUpperCase();
		if (!COUNTRY_CODES.contains(country)) {
			throw new BadRequestException("Please choose a valid IP country");
		}

		String domainName = resolveDomain(user, request);
		if (networkRepository.existsByDomainNameAndUserIdNot(domainName, userId)) {
			throw new BadRequestException("This domain is already in use");
		}

		UserNetworkConfig net = networkRepository.findByUserId(userId)
				.orElseGet(() -> UserNetworkConfig.builder().userId(userId).build());
		net.setDomainType(request.getDomainType());
		net.setDomainName(domainName);
		net.setIpCountryCode(country);
		net.setIpCount(request.getIpCount());

		// IP count changes the amount, so an old unpaid payment must be recreated.
		paymentRepository.cancelPending(userId, TransactionType.NEW);

		try {
			return mapper.toNetworkResponse(networkRepository.save(net), sub.getIncludedIps());
		} catch (DataIntegrityViolationException e) {
			throw new BadRequestException("This domain is already in use");
		} catch (Exception e) {
			log.error("Failed to save network config for user {}", userId, e);
			throw new InternalServerException("Something went wrong. Please try again");
		}
	}

	@Override
	@Transactional(readOnly = true)
	public NetworkConfigResponse getNetworkConfig(Long userId) {
		if (!userRepository.existsById(userId)) {
			throw new NotFoundException("User not found");
		}
		UserNetworkConfig net = networkRepository.findByUserId(userId)
				.orElseThrow(() -> new NotFoundException("Domain and IP are not selected yet"));
		int includedIps = subscriptionRepository.findByUserId(userId).map(UserSubscription::getIncludedIps).orElse(0);
		return mapper.toNetworkResponse(net, includedIps);
	}

	// ------------------------------------------------------------------ helpers

	private String resolveDomain(ResellerUser user, NetworkConfigRequest request) {
		if (request.getDomainType() == DomainType.DEFAULT) {
			return mapper.defaultDomain(user.getUsername());
		}
		String custom = request.getCustomDomain() == null ? "" : request.getCustomDomain().trim().toLowerCase();
		if (custom.isEmpty()) {
			throw new BadRequestException("Please enter your domain");
		}
		if (!DOMAIN_PATTERN.matcher(custom).matches()) {
			throw new BadRequestException("Enter a valid domain, e.g. sms.mycompany.com");
		}
		String platform = platformDomain.toLowerCase();
		if (custom.equals(platform) || custom.endsWith("." + platform)) {
			throw new BadRequestException("Please use your own domain or choose the default domain");
		}
		return custom;
	}
}
