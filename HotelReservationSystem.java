import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.Scanner;

public class HotelReservationSystem {
    public static void main(String[] args) throws SQLException, ClassNotFoundException, IOException, InterruptedException {
        Properties prop = new Properties();
        try (FileInputStream input = new FileInputStream("config.properties")) {
            prop.load(input);
        }
        String url = prop.getProperty("db.url");
        String username = prop.getProperty("db.user");
        String password = prop.getProperty("db.password");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver not found");
        }

        try (Connection connection = DriverManager.getConnection(url, username, password);
             Scanner scanner = new Scanner(System.in)) {

            while (true) {
                System.out.println();
                System.out.println("Welcome to the Hotel Reservation System");

                System.out.println("1. Reserve a Room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Details");
                System.out.println("4. Update Reservation");
                System.out.println("5. Remove Reservation");
                System.out.println("0. Exit");

                System.out.print("Enter your choice: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1 -> {
                        reserveRoom(connection, scanner);
                    }
                    case 2 -> {
                        // view reservations
                        viewReservations(connection);
                    }
                    case 3 -> {
                        // get room details
                        getRoomDetails(connection, scanner);
                    }
                    case 4 -> {
                        // update reservation
                        updateReservation(connection, scanner);
                    }
                    case 5 -> {
                        // remove reservation
                        removeReservation(connection, scanner);
                    }
                    case 0 -> {
                        exit();
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
    private static void reserveRoom(Connection connection, Scanner scanner){
        try {
            System.out.println("Enter guest name: ");
            String guestName = scanner.nextLine();

            System.out.println("Enter room number: ");
            int roomNumber = Integer.parseInt(scanner.nextLine());

            System.out.println("Enter Contact number: ");
            String contactNumber = scanner.nextLine();

            String sql = "INSERT INTO reservations (guest_name, room_number, contact_number) VALUES (?, ?, ?)";
            try (var preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(1, guestName);
                preparedStatement.setInt(2, roomNumber);
                preparedStatement.setString(3, contactNumber);

                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Room reserved successfully.");
                } else {
                    System.out.println("Failed to reserve room.");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
    private static void viewReservations(Connection connection) throws SQLException {
        // Implement logic to view reservations 
        String sql = "SELECT * FROM reservations";
        try (var statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(sql)) {
            System.out.println("Current Reservations:");
            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
            System.out.println("| Reservation ID | Customer Name   | Room Number   | Contact Number       | Reservation Date        |");
            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
            while (resultSet.next()) {
                int reservationId = resultSet.getInt("reservation_id");
                String customerName = resultSet.getString("guest_name");
                int roomNumber = resultSet.getInt("room_number");
                String contactNumber = resultSet.getString("contact_number");
                String reservationDate = resultSet.getString("reservation_date");

                System.out.printf("| %-14d | %-15s | %-13d | %-20s | %-23s |\n",
                        reservationId, customerName, roomNumber, contactNumber, reservationDate);
            }
            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
        }
    }
    private static void getRoomDetails(Connection connection, Scanner scanner) {
        try {
            System.out.println("Enter reservation ID: ");
            int reservationId = Integer.parseInt(scanner.nextLine());

            System.out.println("Guest name:");
            String guestName = scanner.nextLine();

            String sql = "SELECT room_number FROM reservations WHERE reservation_id = ? AND guest_name = ?";

            try (var preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setInt(1, reservationId);
                preparedStatement.setString(2, guestName);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        int roomNumber = resultSet.getInt("room_number");
                        System.out.println("Room number: " + roomNumber);
                    } else {
                        System.out.println("No reservation found for the given ID and guest name.");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
    private static void updateReservation(Connection connection, Scanner scanner) {
        // Implement logic to update reservation
        try {
            System.out.println("Enter the reservation ID to update: ");
            int reservationId = Integer.parseInt(scanner.nextLine());
            if(!reservationExists(connection, reservationId)) {
                System.out.println("Reservation with ID " + reservationId + " does not exist.");
                return;
            }
            System.out.println("Enter new guest name: ");
            String newGuestName = scanner.nextLine();
            System.out.println("Enter new room number: ");
            int newRoomNumber = Integer.parseInt(scanner.nextLine());
            System.out.println("Enter new contact number: ");
            String newContactNumber = scanner.nextLine();

            String sql = "UPDATE reservations SET guest_name = ?, room_number = ?, contact_number = ? WHERE reservation_id = ?";
            try (var preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(1, newGuestName);
                preparedStatement.setInt(2, newRoomNumber);
                preparedStatement.setString(3, newContactNumber);
                preparedStatement.setInt(4, reservationId);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Reservation updated successfully.");
                } else {
                    System.out.println("Failed to update reservation.");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
    private static void removeReservation(Connection connection, Scanner scanner) {
        // Implement logic to remove reservation
        try {
            System.out.println("Enter the reservation ID to remove: ");
            int reservationId = Integer.parseInt(scanner.nextLine());
            if(!reservationExists(connection, reservationId)) {
                System.out.println("Reservation with ID " + reservationId + " does not exist.");
                return;
            }
            String sql = "DELETE FROM reservations WHERE reservation_id = ?";
            try (var preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setInt(1, reservationId);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Reservation removed successfully.");
                } else {
                    System.out.println("Failed to remove reservation.");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private static boolean reservationExists(Connection connection, int reservationId) {
        try {
            String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = ?";

            try (var preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setInt(1, reservationId);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    return resultSet.next(); // If there's a result, the reservation exists
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false; // Handle database errors as needed
        }
    }
    public static void exit() throws InterruptedException {
        System.out.print("Exiting the Hotel Reservation System");
        int i = 5;
        while (i!= 0) {
            System.out.print(".");
            Thread.sleep(1000);
            i--;
        }
        System.out.println();
        System.out.println("Thank you for using the Hotel Reservation System.");
    }
}