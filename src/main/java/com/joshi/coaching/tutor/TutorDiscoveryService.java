package com.joshi.coaching.tutor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TutorDiscoveryService {
    private final MongoTemplate mongo;
    private final TutorConnectSettingsService settings;

    public TutorDiscoveryService(MongoTemplate mongo, TutorConnectSettingsService settings) {
        this.mongo = mongo;
        this.settings = settings;
    }

    public List<TutorProfile> search(String subject, String grade, String mode,
                                     String city, String pinCode, String language, String location) {
        TutorConnectSettings cfg = settings.get();
        if (!cfg.isEnabled()) return List.of();

        List<Criteria> criteria = new ArrayList<>();
        criteria.add(Criteria.where("applicationStatus").is("APPROVED"));
        criteria.add(Criteria.where("registrationValidUntil").gt(Instant.now()));
        criteria.add(Criteria.where("identityVerificationStatus").is("VERIFIED"));
        if (cfg.isQualificationVerificationRequired()) {
            criteria.add(Criteria.where("qualificationVerificationStatus").is("VERIFIED"));
        }

        if (StringUtils.hasText(subject)) {
            String requested = subject.trim();
            List<Criteria> subjectMatches = new ArrayList<>();
            subjectMatches.add(Criteria.where("subjects").regex("^" + Pattern.quote(requested) + "$", "i"));
            if (requested.equalsIgnoreCase("Social Studies"))
                subjectMatches.add(Criteria.where("subjects").regex("^Social\\s+Science$", "i"));
            if (requested.equalsIgnoreCase("Social Science"))
                subjectMatches.add(Criteria.where("subjects").regex("^Social\\s+Studies$", "i"));
            criteria.add(new Criteria().orOperator(subjectMatches.toArray(new Criteria[0])));
        }

        if (StringUtils.hasText(grade)) {
            String requested = grade.trim();
            List<Criteria> gradeMatches = new ArrayList<>();
            gradeMatches.add(Criteria.where("grades").regex("^" + Pattern.quote(requested) + "$", "i"));
            Integer classNumber = extractClassNumber(requested);
            if (classNumber != null) {
                if (classNumber >= 1 && classNumber <= 5) gradeMatches.add(Criteria.where("grades").regex("^Class\\s*1\\s*[-–—]\\s*5$", "i"));
                else if (classNumber >= 6 && classNumber <= 8) gradeMatches.add(Criteria.where("grades").regex("^Class\\s*6\\s*[-–—]\\s*8$", "i"));
                else if (classNumber >= 9 && classNumber <= 10) gradeMatches.add(Criteria.where("grades").regex("^Class\\s*9\\s*[-–—]\\s*10$", "i"));
                else if (classNumber >= 11 && classNumber <= 12) gradeMatches.add(Criteria.where("grades").regex("^Class\\s*11\\s*[-–—]\\s*12$", "i"));
            }
            criteria.add(new Criteria().orOperator(gradeMatches.toArray(new Criteria[0])));
        }

        if (StringUtils.hasText(mode)) {
            String requestedMode = mode.trim().toUpperCase();
            if (requestedMode.equals("HOME") || requestedMode.equals("HOME_TUITION"))
                criteria.add(Criteria.where("teachingModes").in("HOME_TUITION"));
            else if (requestedMode.equals("ONLINE"))
                criteria.add(Criteria.where("teachingModes").in("ONLINE"));
            else if (!requestedMode.equals("BOTH") && !requestedMode.equals("ANY"))
                criteria.add(Criteria.where("teachingModes").in(requestedMode));
        }

        if (StringUtils.hasText(pinCode)) {
            String pin = pinCode.trim();
            if (!pin.matches("[0-9]{6}")) return List.of();
            criteria.add(Criteria.where("pinCode").is(pin));
        }

        if (StringUtils.hasText(city)) {
            criteria.add(Criteria.where("city").regex("^" + Pattern.quote(city.trim()) + "$", "i"));
        }

        if (StringUtils.hasText(location)) {
            // Allow entries such as "Bengaluru, Karnataka"; every supplied token
            // must match at least one of the tutor's public location fields.
            for (String part : location.split(",")) {
                if (!StringUtils.hasText(part)) continue;
                String term = Pattern.quote(part.trim());
                criteria.add(new Criteria().orOperator(
                    Criteria.where("city").regex(term, "i"),
                    Criteria.where("state").regex(term, "i"),
                    Criteria.where("addressLine").regex(term, "i")
                ));
            }
        }

        if (StringUtils.hasText(language)) {
            // Languages are stored as a comma-separated profile field; match a whole language token.
            String token = "(^|[,;]\\s*)" + Pattern.quote(language.trim()) + "([,;]\\s*|$)";
            criteria.add(Criteria.where("languages").regex(token, "i"));
        }

        Query query = new Query(new Criteria().andOperator(criteria.toArray(new Criteria[0]))).limit(100);
        return mongo.find(query, TutorProfile.class);
    }

    private Integer extractClassNumber(String value) {
        // Accept both "Class 4" and a bare numeric search such as "4".
        var matcher = Pattern.compile("(?i)^\\s*(?:class\\s*)?(\\d{1,2})\\s*$").matcher(value);
        if (!matcher.matches()) return null;
        int number = Integer.parseInt(matcher.group(1));
        return number >= 1 && number <= 12 ? number : null;
    }
}
