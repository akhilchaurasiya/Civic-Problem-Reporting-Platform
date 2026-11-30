package com.techm.cprp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyService {
    private static final Logger logger = LoggerFactory.getLogger(MyService.class);

    public void doSomething() {
        logger.info("Executing business logic...");
        logger.error("Something went wrong!", new RuntimeException("Test error"));
    }
}