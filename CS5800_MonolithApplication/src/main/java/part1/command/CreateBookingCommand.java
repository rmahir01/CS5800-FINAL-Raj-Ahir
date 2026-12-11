//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;
import java.util.Scanner;

public class CreateBookingCommand implements Command {

 private final Scanner s;
 private final EscapeRoomFacade f;

 public CreateBookingCommand(Scanner s, EscapeRoomFacade f) {
  this.s = s;
  this.f = f;
 }

 public void execute() {
  int r = Integer.parseInt(
          ConsoleUI.ask(s, "Room ID: ")
  );

  int t = Integer.parseInt(
          ConsoleUI.ask(s, "Team ID: ")
  );

  String date = ConsoleUI.ask(
          s, "Start (yyyy-MM-ddTHH:mm): "
  );

  int h = Integer.parseInt(
          ConsoleUI.ask(s, "Duration in hours: ")
  );

  var b = f.createBooking(r, t, date, h);

  System.out.printf(
          "Booking created. ID: %d | Status: %s | Price: $%.2f%n",
          b.getId(),
          b.getStatus(),
          b.getTotalPrice()
  );
 }
}