package io.muzoo.ssc.gaugeit.web;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Same-origin bootstrap for session-bound CSRF; never embed this value in a URL. */
@RestController
public class CsrfController {
    public record CsrfView(String headerName, String token) {}

    @GetMapping(path = "/api/v1/auth/csrf", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CsrfView> csrf(CsrfToken csrf) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(new CsrfView(csrf.getHeaderName(), csrf.getToken()));
    }
}
