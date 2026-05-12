package ru.finanalytics.marketdata.rating.service;

import org.springframework.stereotype.Service;

@Service
public class RatingNormalizeService {

    public String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        String value = raw.trim()
                .replace("(RU)", "")
                .replace(".ru", "")
                .replace(".RU", "")
                .replace("ru", "")
                .replace("RU", "")
                .trim()
                .toUpperCase()
                .replace(" ", "");

        return switch (value) {
            case "AAA" -> "AAA";
            case "AA+" -> "AA+";
            case "AA" -> "AA";
            case "AA-" -> "AA-";
            case "A+" -> "A+";
            case "A" -> "A";
            case "A-" -> "A-";
            case "BBB+" -> "BBB+";
            case "BBB" -> "BBB";
            case "BBB-" -> "BBB-";
            case "BB+" -> "BB+";
            case "BB" -> "BB";
            case "BB-" -> "BB-";
            case "B+" -> "B+";
            case "B" -> "B";
            case "B-" -> "B-";
            case "CCC" -> "CCC";
            case "CC" -> "CC";
            case "C" -> "C";
            case "D" -> "D";
            default -> null;
        };
    }

    public boolean isActive(String ratingStatus, String ratingAction) {
        String status = ratingStatus == null ? "" : ratingStatus.toUpperCase();
        String action = ratingAction == null ? "" : ratingAction.toUpperCase();

        if (action.contains("ОТЗЫВ") || action.contains("WITHDRAW")) {
            return false;
        }

        if (status.contains("ОТОЗВ") || status.contains("WITHDRAW")) {
            return false;
        }

        return true;
    }
}