package io.muzoo.ssc.gaugeit.report;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ResponseStatusException;

public record ReportQuarter(int year, int quarter) {
    public static ReportQuarter parse(MultiValueMap<String, String> selectors) {
        if (!selectors.keySet().equals(Set.of("year", "quarter"))
                || selectors.values().stream().anyMatch(values -> values.size() != 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        String year = selectors.getFirst("year");
        String quarter = selectors.getFirst("quarter");
        if (!year.matches("[1-9][0-9]{0,3}") || "9999".equals(year) || !quarter.matches("[1-4]")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return new ReportQuarter(Integer.parseInt(year), Integer.parseInt(quarter));
    }
}
