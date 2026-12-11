//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;
import java.util.Scanner;

public class ChangeBookingCommand implements Command {

 private final Scanner s;
 private final EscapeRoomFacade f;
 private final boolean confirm;

 public ChangeBookingCommand(
         Scanner s,
         EscapeRoomFacade f,
         boolean confirm
 ) {
  this.s = s;
  this.f = f;
  this.confirm = confirm;
 }

 public void execute() {
  int id = Integer.parseInt(
          ConsoleUI.ask(s, "Booking ID: ")
  );

  var b = confirm
          ? f.confirmBooking(id)
          : f.cancelBooking(id);

  System.out.println(
          "Booking #" + b.getId() +
                  " is now " + b.getStatus()
  );
 }
}