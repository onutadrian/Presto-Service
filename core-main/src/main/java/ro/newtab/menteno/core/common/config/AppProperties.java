package ro.newtab.menteno.core.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "application")
@Data
public class AppProperties {

    private Email email;
    private String webAppURL;
    private Settings settings;
    private Bucket bucket;

    @Data
    public static class Email {
        private String from;
        private String password;
        private String host;
        private String port;
    }

    @Data
    public static class Bucket {
        private String full;
        private String thumbnail;
    }

    @Data
    public static class Settings {
        private Integer maxProfileImageSize;
    }
}
