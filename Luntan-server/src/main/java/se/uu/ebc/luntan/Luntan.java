package se.uu.ebc.luntan;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;

import org.springframework.core.env.Environment;

import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.ldap.repository.config.EnableLdapRepositories;


import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.context.annotation.Configuration;


import org.springframework.transaction.annotation.EnableTransactionManagement;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.RedirectView;

import se.uu.ebc.luntan.security.AuditorAwareImpl;
import se.uu.ebc.luntan.security.LuntanMethodSecurityConfig;
import se.uu.ebc.luntan.security.LuntanSecurityConfig;
import lombok.extern.slf4j.Slf4j;

@CrossOrigin(origins = "http://localhost:1841")
@EnableLdapRepositories(basePackages = "se.uu.ebc.ldap")
@EnableScheduling
@EnableTransactionManagement
@EnableAsync
@RestController("/")
@Slf4j
@SpringBootApplication
@Configuration
// @EnableWebMvc //Disable this and file upload will not work; enable and static will not work.
//@ComponentScan(basePackages = {"se.uu.ebc.luntan.service","se.uu.ebc.luntan.web","se.uu.ebc.luntan.security"})
//@EnableAutoConfiguration
//@EnableJpaAuditing(auditorAwareRef="auditorProvider")
//@Import({StaticResourceConfiguration.class, LuntanSecurityConfig.class, LuntanMethodSecurityConfig.class})
//@PropertySource("classpath:application.properties")
public class Luntan extends SpringBootServletInitializer { /* Deploying to Tomcat container */

	private static String trustPath = System.getenv("JAVA_HOME") + "/jre/lib/security/cacerts";

//	private final String BASE_DN = "";
//	private final String BASE_DN = "cn=People,dc=uu,dc=se";

    @Autowired
    private Environment env;

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(Luntan.class);
    }


	@Bean
	public InternalResourceViewResolver defaultViewResolver() {
		return new InternalResourceViewResolver();
	}



	@Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }


/*
    @Bean
    public LdapContextSource contextSource() {
        LdapContextSource contextSource = new LdapContextSource();
        contextSource.setUrl("ldap://ldap.katalog.uu.se");
        contextSource.setBase(BASE_DN);

        return contextSource;
    }
 */

	@Bean
	public LdapContextSource contextSource() {
		LdapContextSource contextSource = new LdapContextSource();

		contextSource.setUrl(env.getRequiredProperty("ldap.urls"));

		contextSource.setBase(
		  env.getRequiredProperty("ldap.partitionSuffix"));

		contextSource.setUserDn(
		  env.getRequiredProperty("ldap.principal"));
		contextSource.setPassword(
		  env.getRequiredProperty("ldap.password"));

		return contextSource;
	}

    @Bean
    public LdapTemplate ldapTemplate() {
        return new LdapTemplate(contextSource());
    }



	public static void main(String[] args) throws Exception {
		SpringApplication.run(Luntan.class, args);
	}


/*
	@Bean
	public CommonsMultipartResolver multipartResolver() {
		CommonsMultipartResolver resolver=new CommonsMultipartResolver();
		resolver.setDefaultEncoding("utf-8");
		return resolver;
	}
 */


	@RequestMapping("/")
	public RedirectView directToIndex()
	{
    	RedirectView redirectView = new RedirectView();
    	redirectView.setUrl("index.html");
    	return redirectView;
	}



}
