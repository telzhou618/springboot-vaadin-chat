package com.example.demo.ai;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.router.PageTitle;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@PageTitle("AI in Vaadin")
@SpringBootApplication
@Push
public class VaadinDemoApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(VaadinDemoApplication.class, args);
    }
}