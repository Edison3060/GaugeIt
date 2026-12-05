package io.muzoo.ssc.gaugeit;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GaugeItApplication {
    @Bean
    Clock trendUtcClock() {
        return Clock.systemUTC();
    }

    public static void main(String[] args) {
        SpringApplication.run(GaugeItApplication.class, args);
    }
}
