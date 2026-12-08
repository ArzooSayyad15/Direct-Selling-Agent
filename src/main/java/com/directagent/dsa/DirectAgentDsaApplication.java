package com.directagent.dsa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class DirectAgentDsaApplication {

    private final Environment environment;

    public DirectAgentDsaApplication(Environment environment) {
        this.environment = environment;
    }

    public static void main(String[] args) {
        SpringApplication.run(DirectAgentDsaApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void printApplicationUrls() {
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8080"));
        System.out.println("\n==============================================================");
        System.out.println("  Direct Agent DSA is running!");
        System.out.println("  App Home  : http://localhost:" + port + "/");
        System.out.println("  Login URL : http://localhost:" + port + "/login.html");
        System.out.println("==============================================================\n");
    }
}