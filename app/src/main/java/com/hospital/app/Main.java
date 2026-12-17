package com.hospital.app;

import com.hospital.service.BookingService;

import java.util.Scanner;

/**
 * Standard CLI entry point for compiling and running with javac / java.
 * Compile from app/src/main/java:
 *   javac -d out com/hospital/exception/*.java com/hospital/model/*.java com/hospital/service/*.java com/hospital/app/*.java
 *   java -cp out com.hospital.app.Main
 */
public class Main {
    public static void main(String[] args) {
        BookingService bookingService = new BookingService();
        ConsoleSession session = new ConsoleSession(bookingService);

        System.out.println(session.getWelcomeBanner());
        Scanner scanner = new Scanner(System.in);

        while (!session.isExitRequested()) {
            System.out.print(session.getPromptText());
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine();
            String response = session.handleInput(line);
            if (!response.isEmpty()) {
                System.out.print(response);
            }
        }
        scanner.close();
    }
}
