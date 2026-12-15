import java.util.Scanner;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
public class main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mariadb://localhost:3306/BusBookingDB?allowPublicKeyRetrieval=true";
        String username = "bususer";
        String password = "YOUR_DATABASE_PASSWORD";
        Connection con = null;  
        try {
            con = DriverManager.getConnection(url, username, password);
           System.out.println("Database connected successfully!");
}       catch (SQLException e) {
           System.out.println("Connection failed: " + e.getMessage());
}

        System.out.println("BUS BOOKING MANAGEMENT SYSTEM");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. View Available Buses");
        System.out.println("4. Book Ticket");
        System.out.println("5. Cancel Ticket");
        System.out.println("6. Exit");
        System.out.println("7. View My Bookings");

        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
    String name;

    while (true) {
        System.out.print("Enter passenger name: ");
        name = sc.nextLine().trim();

        if (name.isEmpty() || !name.matches("[a-zA-Z ]+")) {
            System.out.println("Invalid name! Enter letters only.");
        } else {
            break;
        }
    }

    String email;

    while (true) {
        System.out.print("Enter your email: ");
        email = sc.nextLine().trim();

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            System.out.println("Invalid email! Try again.");
        } else {
            break;
        }
    }

    System.out.print("Enter your password: ");
    String pass = sc.nextLine();

    try {
        String checkSQL = "SELECT email FROM passengers WHERE email = ?";
        PreparedStatement checkPS = con.prepareStatement(checkSQL);
        checkPS.setString(1, email);
        ResultSet checkRS = checkPS.executeQuery();

        if (checkRS.next()) {
            System.out.println("Email already registered! Please login.");
        } else {
            String sql = "INSERT INTO passengers (passenger_name, email, password) VALUES (?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, pass);

            ps.executeUpdate();
            System.out.println("Registration successful!");
        }

    } catch (SQLException e) {
        System.out.println("Registration failed: " + e.getMessage());
    }
}
       else if (choice == 2) {
        System.out.print("Enter your email: ");
        String email = sc.nextLine();

        System.out.print("Enter your password: ");
        String pass = sc.nextLine();

        String sql = "SELECT * FROM passengers WHERE email = ? AND password = ?";

    try {
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, email);
        ps.setString(2, pass);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("Login successful! Welcome " +
                    rs.getString("passenger_name"));
        } else {
            System.out.println("Invalid email or password.");
        }

    } catch (SQLException e) {
        System.out.println("Login failed: " + e.getMessage());
    }
}
        else if (choice == 3) {

    try {
        String query = "SELECT * FROM buses";

        java.sql.Statement stmt = con.createStatement();
        java.sql.ResultSet rs = stmt.executeQuery(query);

        System.out.println("\nAVAILABLE BUSES");

        while (rs.next()) {
            System.out.println("Bus ID: " + rs.getInt("bus_id"));
            System.out.println("Bus Name: " + rs.getString("bus_name"));
            System.out.println("From: " + rs.getString("source"));
            System.out.println("To: " + rs.getString("destination"));
            System.out.println("Available Seats: " + rs.getInt("available_seats"));
            System.out.println("Fare: Rs." + rs.getDouble("fare"));
            System.out.println("----------------------");
        }

        rs.close();
        stmt.close();

    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
    }
}
       else if (choice == 4) {
    System.out.print("Enter your email: ");
    String email = sc.nextLine();

    System.out.print("Enter Bus ID: ");
    int busId = sc.nextInt();

    int seats;

while (true) {
    System.out.print("Enter number of seats: ");

    if (sc.hasNextInt()) {
        seats = sc.nextInt();
        sc.nextLine();

        if (seats > 0) {
            break;
        } else {
            System.out.println("Please enter at least 1 seat.");
        }
    } else {
        System.out.println("Invalid input! Enter a number.");
        sc.nextLine();
    }
}
    sc.nextLine();

    try {
        String passengerSQL = "SELECT passenger_name FROM passengers WHERE email = ?";
        PreparedStatement passengerPS = con.prepareStatement(passengerSQL);
        passengerPS.setString(1, email);
        ResultSet passengerRS = passengerPS.executeQuery();

        if (!passengerRS.next()) {
            System.out.println("Please register first!");
        } else {
            String passengerName = passengerRS.getString("passenger_name");

           
            String busSQL = "SELECT * FROM buses WHERE bus_id = ?";
            PreparedStatement busPS = con.prepareStatement(busSQL);
            busPS.setInt(1, busId);
            ResultSet busRS = busPS.executeQuery();

            if (!busRS.next()) {
                System.out.println("Invalid Bus ID!");
            } else {
                int availableSeats = busRS.getInt("available_seats");
                double fare = busRS.getDouble("fare");

                if (seats <= 0 || seats > availableSeats) {
                    System.out.println("Not enough seats available!");
                } else {
                    double totalFare = seats * fare;

                    
                    String bookingSQL = "INSERT INTO bookings " +
                        "(passenger_name, bus_id, seats_booked, total_fare) " +
                        "VALUES (?, ?, ?, ?)";

                    PreparedStatement bookingPS =
    con.prepareStatement(bookingSQL, Statement.RETURN_GENERATED_KEYS);

                    bookingPS.setString(1, passengerName);
                    bookingPS.setInt(2, busId);
                    bookingPS.setInt(3, seats);
                    bookingPS.setDouble(4, totalFare);

                    bookingPS.executeUpdate();

                    ResultSet generatedKeys = bookingPS.getGeneratedKeys();

                    int bookingId = 0;

                    if (generatedKeys.next()) {
                       bookingId = generatedKeys.getInt(1);
                    
                   }
                    
                    String updateSQL =
                        "UPDATE buses SET available_seats = available_seats - ? WHERE bus_id = ?";

                    PreparedStatement updatePS =
                        con.prepareStatement(updateSQL);

                    updatePS.setInt(1, seats);
                    updatePS.setInt(2, busId);
                    updatePS.executeUpdate();

                    int remainingSeats = availableSeats - seats;
System.out.println("Remaining available seats: " + remainingSeats);

                    System.out.println("Ticket booked successfully!");
                    System.out.println("Your Booking ID: " + bookingId);
                    System.out.println("Passenger: " + passengerName);
                    System.out.println("Seats booked: " + seats);
                    System.out.println("Total fare: Rs. " + totalFare);
                }
            }
        }

    } catch (SQLException e) {
        System.out.println("Booking failed: " + e.getMessage());
    }
}
        else if (choice == 5) {
           System.out.print("Enter Booking ID: ");
           int bookingId = sc.nextInt();
           sc.nextLine();

    try {
       
        String sql = "SELECT bus_id, seats_booked FROM bookings WHERE booking_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, bookingId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int busId = rs.getInt("bus_id");
            int seats = rs.getInt("seats_booked");

            
            String updateSQL =
                "UPDATE buses SET available_seats = available_seats + ? WHERE bus_id = ?";

            PreparedStatement updatePS = con.prepareStatement(updateSQL);
            updatePS.setInt(1, seats);
            updatePS.setInt(2, busId);
            updatePS.executeUpdate();

            
            String deleteSQL = "DELETE FROM bookings WHERE booking_id = ?";
            PreparedStatement deletePS = con.prepareStatement(deleteSQL);
            deletePS.setInt(1, bookingId);
            deletePS.executeUpdate();

            System.out.println("Ticket cancelled successfully!");

        } else {
            System.out.println("Booking ID not found!");
        }

    } catch (SQLException e) {
        System.out.println("Cancellation failed: " + e.getMessage());
    }
}
        else if (choice == 6) {
            System.out.println("Thank you!");
        } 
        else if (choice == 7) {
    System.out.print("Enter your email: ");
    String email = sc.nextLine();

    String sql = "SELECT booking_id, passenger_name, bus_id, seats_booked, total_fare, booking_date " +
                 "FROM bookings WHERE passenger_name = " +
                 "(SELECT passenger_name FROM passengers WHERE email = ?)";

    try {
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        boolean found = false;

        while (rs.next()) {
            found = true;

            System.out.println("\nBooking ID: " + rs.getInt("booking_id"));
            System.out.println("Passenger: " + rs.getString("passenger_name"));
            System.out.println("Bus ID: " + rs.getInt("bus_id"));
            System.out.println("Seats: " + rs.getInt("seats_booked"));
            System.out.println("Total Fare: Rs. " + rs.getDouble("total_fare"));
            System.out.println("Booking Date: " + rs.getTimestamp("booking_date"));
        }

        if (!found) {
            System.out.println("No bookings found!");
        }

    } catch (SQLException e) {
        System.out.println("Error: " + e.getMessage());
    }
}
        else {
            System.out.println("Invalid Choice");
        }

         sc.close();
    }
}