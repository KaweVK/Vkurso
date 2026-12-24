package com.kawevk.vkurso.shared.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.net.URI;

@Configuration
@EnableConfigurationProperties(DataSourceProperties.class)
public class DatabaseConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.hikari")
    public HikariDataSource dataSource(DataSourceProperties properties) {
        String configuredUrl = properties.getUrl();

        if (isPostgresUri(configuredUrl)) {
            URI databaseUri = URI.create(configuredUrl);
            String userInfo = databaseUri.getUserInfo();

            if (userInfo == null || !userInfo.contains(":")) {
                throw new IllegalArgumentException(
                        "DATABASE_URL deve conter usuário e senha no formato postgres://usuario:senha@host:porta/banco"
                );
            }

            int separator = userInfo.indexOf(':');
            properties.setUsername(userInfo.substring(0, separator));
            properties.setPassword(userInfo.substring(separator + 1));
            properties.setUrl(toJdbcUrl(databaseUri));
        }

        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    private boolean isPostgresUri(String url) {
        return url != null
                && (url.startsWith("postgres://") || url.startsWith("postgresql://"));
    }

    private String toJdbcUrl(URI databaseUri) {
        String host = databaseUri.getHost();
        if (host == null) {
            throw new IllegalArgumentException("DATABASE_URL não contém um host válido");
        }

        String jdbcHost = host.contains(":") ? "[" + host + "]" : host;
        String port = databaseUri.getPort() == -1 ? "" : ":" + databaseUri.getPort();
        String path = databaseUri.getRawPath() == null ? "/" : databaseUri.getRawPath();
        String query = databaseUri.getRawQuery() == null ? "" : "?" + databaseUri.getRawQuery();

        return "jdbc:postgresql://" + jdbcHost + port + path + query;
    }
}
