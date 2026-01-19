package ro.newtab.menteno.core.common.config;

import hr.ngs.templater.DocumentFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;

@Configuration
public class Config {
    @Value("${templater.email}")
    private String templaterEmail;
    @Value("${templater.license}")
    private String templaterLicense;

    @Bean
    public FreeMarkerConfigurer freeMarkerConfigurer() {
        FreeMarkerConfigurer freeMarkerConfigurer = new FreeMarkerConfigurer();
        freeMarkerConfigurer.setTemplateLoaderPath("classpath:/templates");
        freeMarkerConfigurer.setDefaultEncoding("UTF-8");
        return freeMarkerConfigurer;
    }

    @Bean
    public DocumentFactory documentFactory() {
        return hr.ngs.templater.Configuration.builder()
                .build(templaterEmail, templaterLicense);
    }
}
