
package yenpot.data;

import org.flywaydb.core.Flyway;

public class DatabaseMigration {

    public static void migrate(DatabaseConfig databaseConfig) {

        Flyway flyway = Flyway.configure()
                .dataSource(databaseConfig.getDataSource())
                .locations("classpath:db/migration")
                .load();

        flyway.migrate();

        System.out.println("Database migration completed successfully!");
    }
}
