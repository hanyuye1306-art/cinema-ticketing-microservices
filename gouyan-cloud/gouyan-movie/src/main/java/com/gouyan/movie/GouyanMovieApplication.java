package com.gouyan.movie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.hystrix.EnableHystrix;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.anji.captcha", "com.gouyan"})
@EnableHystrix
public class GouyanMovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(GouyanMovieApplication.class, args);
    }

}
