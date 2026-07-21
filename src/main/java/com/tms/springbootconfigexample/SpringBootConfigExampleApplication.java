package com.tms.springbootconfigexample;

import com.tms.springbootconfigexample.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

// PHASE 6: @SpringBootApplication is itself sugar for THREE annotations:
//   @Configuration        - this class can declare @Bean methods
//   @ComponentScan        - scan this package + subpackages for @Component/@Service/@Repository/@Controller
//   @EnableAutoConfiguration - the "magic": scans the classpath and conditionally
//                              registers beans for whatever it finds (a DataSource
//                              because H2/Postgres drivers are on the classpath,
//                              a DispatcherServlet because spring-boot-starter-webmvc
//                              is present, etc). See config/CustomAutoConfiguration.java
//                              for how to hook into / override that decision-making,
//                              and the commented-out `exclude` example below.
@SpringBootApplication
// PHASE 2: registers AppProperties as a Spring bean so it can be @Autowired /
// constructor-injected anywhere. Needed because AppProperties is a plain
// record with @ConfigurationProperties - not a @Component itself - so Spring
// has no other way to discover it via component scanning.
@EnableConfigurationProperties(AppProperties.class)
public class SpringBootConfigExampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootConfigExampleApplication.class, args);
    }

    // PHASE 6 example: this is how you'd stop Boot from auto-configuring a
    // DataSource entirely (e.g. if you wanted to wire one up 100% by hand).
    // Left commented out because this project DOES want the auto-configured
    // JPA/DataSource beans (see domain/Product.java, repository/ProductRepository.java).
    //
    // @SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })

}
