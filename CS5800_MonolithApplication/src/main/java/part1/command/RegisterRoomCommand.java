//CS5800 - FINAL - MONOLITH APPLICATION
//RAJ AHIR - 019330454

package part1.command;

import part1.EscapeRoomFacade;
import java.util.Scanner;

public class RegisterRoomCommand implements Command {

 private final Scanner s;
 private final EscapeRoomFacade f;

 public RegisterRoomCommand(Scanner s, EscapeRoomFacade f) {
  this.s = s;
  this.f = f;
 }

 public void execute() {
  String n = ConsoleUI.ask(s, "Room name: ");
  String d = ConsoleUI.ask(s, "Difficulty (Easy/Medium/Hard): ");
  double p = Double.parseDouble(
          ConsoleUI.ask(s, "Hourly price: ")
  );

  var r = f.registerRoom(n, d, p);

  System.out.println("Room registered. ID: " + r.id());
 }
}