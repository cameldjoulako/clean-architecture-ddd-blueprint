package com.company.billing.infrastructure.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Point de cablage du module. Avec Spring, les annotations @Service, @Repository
 * et @RestController suffisent generalement a l'auto-detection. Cette classe existe
 * pour centraliser une configuration explicite si le module grandit (beans manuels,
 * proprietes specifiques au module Billing, etc.).
 */
@Configuration
@ComponentScan(basePackages = "com.company.billing")
public class BillingModuleConfig {
}
