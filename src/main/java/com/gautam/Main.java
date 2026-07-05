package com.gautam;

import com.gautam.config.WebConfig;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.io.File;

public class Main {

    public static void main(String[] args) throws LifecycleException {

        /*
         * =========================================================
         * 1. CREATE EMBEDDED TOMCAT SERVER
         * =========================================================
         */

        Tomcat tomcat = new Tomcat();

        // Configure Tomcat to run on port 8080
        tomcat.setPort(8080);

        /*
         * Forces Tomcat to create and initialize the HTTP Connector.
         *
         * The Connector is responsible for:
         *
         * Client
         *    |
         *    | HTTP Request
         *    v
         * Tomcat Connector (Port 8080)
         */
        tomcat.getConnector();


        /*
         * =========================================================
         * 2. CREATE WEB APPLICATION CONTEXT
         * =========================================================
         */

        /*
         * Empty context path means the application runs at:
         *
         * http://localhost:8080/
         *
         * If contextPath was "/app", the application would run at:
         *
         * http://localhost:8080/app/
         */
        String contextPath = "";


        /*
         * Tomcat requires a document base directory for the web app.
         *
         * Standard Maven web application directory:
         *
         * src/main/webapp
         */
        String docBase = new File("src/main/webapp")
                .getAbsolutePath();


        /*
         * Register the web application with Tomcat.
         */
        Context context = tomcat.addContext(
                contextPath,
                docBase
        );


        /*
         * =========================================================
         * 3. CREATE SPRING APPLICATION CONTEXT
         * =========================================================
         */

        /*
         * This is the Spring IoC Container.
         *
         * It manages:
         *
         * @Configuration
         * @Bean
         * @Component
         * @Service
         * @Repository
         * @Controller
         * @RestController
         */
        AnnotationConfigWebApplicationContext applicationContext =
                new AnnotationConfigWebApplicationContext();


        /*
         * Register our Java-based Spring configuration class.
         *
         * WebConfig is responsible for configuring Spring MVC
         * and component scanning.
         */
        applicationContext.register(WebConfig.class);


        /*
         * =========================================================
         * 4. CREATE DISPATCHER SERVLET
         * =========================================================
         */

        /*
         * DispatcherServlet is the Front Controller of Spring MVC.
         *
         * Every incoming request first reaches DispatcherServlet.
         *
         * Example:
         *
         * GET /users
         *
         * Client
         *    |
         *    v
         * Tomcat
         *    |
         *    v
         * DispatcherServlet
         *    |
         *    v
         * UserController
         */
        DispatcherServlet dispatcherServlet =
                new DispatcherServlet(applicationContext);


        /*
         * =========================================================
         * 5. REGISTER DISPATCHER SERVLET WITH TOMCAT
         * =========================================================
         */

        Tomcat.addServlet(
                context,
                "dispatcherServlet",
                dispatcherServlet
        );


        /*
         * Map requests to DispatcherServlet.
         *
         * "/" means Spring MVC handles application requests.
         *
         * Examples:
         *
         * /users
         * /users/1
         * /products
         * /orders
         */
        context.addServletMappingDecoded(
                "/",
                "dispatcherServlet"
        );


        /*
         * =========================================================
         * 6. START TOMCAT
         * =========================================================
         */

        tomcat.start();

        System.out.println(
                "Tomcat started on port: "
                        + tomcat.getConnector().getLocalPort()
        );


        /*
         * Keep the main thread alive.
         *
         * Without await(), the main() method would finish
         * and the application could terminate.
         */
        tomcat.getServer().await();
    }
}