package com.asmj.marketplace.tutor;

import java.time.Instant;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TutorConnectSettingsService {
    private final TutorConnectSettingsRepository repository;
    public TutorConnectSettingsService(TutorConnectSettingsRepository repository) { this.repository = repository; }

    public TutorConnectSettings get() {
        return repository.findById("global").orElseGet(() -> repository.save(new TutorConnectSettings()));
    }


    public boolean isAiStudyHelpAllowed(String email) {
        if (!StringUtils.hasText(email)) return false;
        TutorConnectSettings current = get();
        if (!current.isEnabled() || !current.isAiStudyHelpEnabled()) return false;
        return Arrays.stream(current.getAiStudyHelpAllowedEmails() == null ? new String[0] : current.getAiStudyHelpAllowedEmails().split(","))
                .map(String::trim).anyMatch(value -> value.equalsIgnoreCase(email.trim()));
    }

    private String normalizeAllowedEmails(String raw) {
        if (!StringUtils.hasText(raw)) return "";
        return Arrays.stream(raw.split("[,;\\s]+"))
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .filter(StringUtils::hasText)
                .distinct()
                .peek(value -> {
                    if (!value.matches("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$"))
                        throw new IllegalArgumentException("Invalid Study Help access email: " + value);
                })
                .collect(Collectors.joining(","));
    }

    public TutorConnectSettings update(TutorConnectSettings input, String adminEmail) {
        if (input.getTeacherRegistrationFeePaise() < 0) throw new IllegalArgumentException("Registration fee cannot be negative.");
        if (input.getRegistrationValidityDays() < 1 || input.getRegistrationValidityDays() > 3650) throw new IllegalArgumentException("Registration validity must be between 1 and 3650 days.");
        if (!Double.isFinite(input.getDefaultMonthlyCommissionPercent()) || input.getDefaultMonthlyCommissionPercent() < 0 || input.getDefaultMonthlyCommissionPercent() > 100) throw new IllegalArgumentException("Commission must be between 0 and 100 percent.");
        if (input.getCommissionDueDay() < 1 || input.getCommissionDueDay() > 28) throw new IllegalArgumentException("Commission due day must be between 1 and 28.");
        if (input.getCommissionGraceDays() < 0 || input.getCommissionGraceDays() > 60) throw new IllegalArgumentException("Grace period must be between 0 and 60 days.");
        if (!input.isOnlinePaymentsEnabled() && !input.isDirectPaymentsEnabled()) throw new IllegalArgumentException("At least one tuition payment method must remain enabled.");
        TutorConnectSettings current = repository.findById("global").orElseGet(TutorConnectSettings::new);
        current.setEnabled(input.isEnabled());
        current.setAiStudyHelpEnabled(input.isAiStudyHelpEnabled());
        current.setAiStudyHelpAllowedEmails(normalizeAllowedEmails(input.getAiStudyHelpAllowedEmails()));
        current.setTeacherRegistrationFeePaise(input.getTeacherRegistrationFeePaise());
        current.setRegistrationValidityDays(input.getRegistrationValidityDays());
        current.setDefaultMonthlyCommissionPercent(input.getDefaultMonthlyCommissionPercent());
        current.setOnlinePaymentsEnabled(input.isOnlinePaymentsEnabled());
        current.setDirectPaymentsEnabled(input.isDirectPaymentsEnabled());
        current.setCommissionDueDay(input.getCommissionDueDay());
        current.setCommissionGraceDays(input.getCommissionGraceDays());
        current.setTutorApprovalRequired(input.isTutorApprovalRequired());
        current.setQualificationVerificationRequired(input.isQualificationVerificationRequired());
        if (StringUtils.hasText(input.getPolicyVersion())) current.setPolicyVersion(input.getPolicyVersion().trim());
        current.setUpdatedAt(Instant.now());
        current.setUpdatedBy(adminEmail);
        return repository.save(current);
    }
}
