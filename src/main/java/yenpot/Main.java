
package yenpot;

import yenpot.data.DatabaseConfig;
import yenpot.data.DatabaseMigration;

public class Main {

    public static void main(String[] args) {

        System.out.println("Starting YenPot...");

        DatabaseConfig databaseConfig = new DatabaseConfig();

        DatabaseMigration.migrate(databaseConfig);

        System.out.println("YenPot is ready!");
    }
}
