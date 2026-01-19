package ro.newtab.menteno.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MentenoCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(MentenoCoreApplication.class, args);
    }

}
