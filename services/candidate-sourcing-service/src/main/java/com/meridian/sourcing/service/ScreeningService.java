package com.meridian.sourcing.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rule-based JD/resume match heuristic — ports ats-portal's ai-resume-match.ts /
 * jd-candidate-search.ts fallback path (keyword overlap + experience-years
 * comparison), not an LLM call. Local copy of pipeline-interview-service's
 * ScreeningService (Phase 7) — no shared library between services, per the
 * project's established convention.
 */
@Service
public class ScreeningService {

    private static final Pattern EXPERIENCE_PATTERN = Pattern.compile("(\\d+)\\s*\\+?\\s*years?", Pattern.CASE_INSENSITIVE);
    private static final Set<String> STOPWORDS = Set.of(
            "the", "and", "for", "with", "this", "that", "from", "have", "will",
            "our", "your", "their", "are", "was", "were", "you", "we"
    );

    public record ScreeningResult(int matchScore, String verdict, List<String> strengths, List<String> gaps) {
    }

    public ScreeningResult screen(String resumeText, String jdText) {
        Set<String> resumeTokens = tokenize(resumeText);
        Set<String> jdTokens = tokenize(jdText);

        Set<String> matched = new LinkedHashSet<>(jdTokens);
        matched.retainAll(resumeTokens);

        Set<String> missing = new LinkedHashSet<>(jdTokens);
        missing.removeAll(resumeTokens);

        double keywordOverlap = jdTokens.isEmpty() ? 0 : (double) matched.size() / jdTokens.size();
        int score = (int) Math.round(keywordOverlap * 80);

        Integer resumeYears = extractYears(resumeText);
        Integer jdYears = extractYears(jdText);

        List<String> strengths = new ArrayList<>();
        List<String> gaps = new ArrayList<>();

        if (jdYears != null && jdYears > 0) {
            if (resumeYears != null && resumeYears >= jdYears) {
                score += 20;
                strengths.add("Meets experience requirement (" + resumeYears + "+ years vs " + jdYears + " required)");
            } else if (resumeYears != null) {
                score += (int) Math.round(20.0 * resumeYears / jdYears);
                gaps.add("Below required experience (" + resumeYears + " years vs " + jdYears + " required)");
            } else {
                gaps.add("Could not confirm " + jdYears + "+ years of experience from resume text");
            }
        } else {
            score += 10;
        }

        score = Math.max(0, Math.min(100, score));

        if (!matched.isEmpty()) {
            strengths.add(0, "Matched skills: " + String.join(", ", limit(matched, 8)));
        }
        if (!missing.isEmpty()) {
            gaps.add(0, "Missing from resume: " + String.join(", ", limit(missing, 8)));
        }

        String verdict = score >= 75 ? "STRONG_MATCH" : score >= 50 ? "POSSIBLE_MATCH" : "WEAK_MATCH";

        return new ScreeningResult(score, verdict, strengths, gaps);
    }

    private Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return Set.of();
        }
        Set<String> tokens = new LinkedHashSet<>();
        for (String word : text.toLowerCase().split("[^a-z0-9+#]+")) {
            if (word.length() > 2 && !STOPWORDS.contains(word)) {
                tokens.add(word);
            }
        }
        return tokens;
    }

    private Integer extractYears(String text) {
        if (text == null) {
            return null;
        }
        Matcher matcher = EXPERIENCE_PATTERN.matcher(text);
        Integer max = null;
        while (matcher.find()) {
            int years = Integer.parseInt(matcher.group(1));
            if (max == null || years > max) {
                max = years;
            }
        }
        return max;
    }

    private List<String> limit(Set<String> set, int n) {
        return set.stream().limit(n).toList();
    }
}
