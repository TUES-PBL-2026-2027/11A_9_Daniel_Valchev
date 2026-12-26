
package yenpot.data;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseConfig() {
        Properties properties = new Properties();

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "application.properties was not found"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not load database configuration", e
            );
        }

        DriverManagerDataSource source =
                new DriverManagerDataSource();

        source.setDriverClassName(properties.getProperty("db.driver"));
        source.setUrl(properties.getProperty("db.url"));
        source.setUsername(properties.getProperty("db.username"));
        source.setPassword(properties.getProperty("db.password"));

        this.dataSource = source;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }
}
