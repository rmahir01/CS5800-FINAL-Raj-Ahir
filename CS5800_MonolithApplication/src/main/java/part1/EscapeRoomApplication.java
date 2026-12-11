//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1;

import part1.command.ConsoleUI;
import part1.data.DatabaseManager;

public class EscapeRoomApplication {

    public static void main(String[] args) {

        // Initialize the database
        DatabaseManager.getInstance();

        // Start the console application
        new ConsoleUI(new EscapeRoomFacade()).run();
    }
}