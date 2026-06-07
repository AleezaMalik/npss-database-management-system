package project1DBapp;

import java.sql.*;
import java.sql.Date;
import java.util.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class NPSSproject1{
    // log in info to access sql
    private static final String URLDB = "jdbc:sqlserver://mali0037-sql-server.database.windows.net:1433;database=cs-dsa-4513-sql-db;encrypt=true;trustServerCertificate=false;loginTimeout=30;";
    private static final String USERNAME = "mali0037";
    private static final String PASSWORD = "Password321";

    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        
        try (Connection conn = DriverManager.getConnection(URLDB, USERNAME, PASSWORD)) {
            conn.setAutoCommit(true);
            int userchoice;
            do {
                printMenu();
                userchoice = readInt("Enter action: ");
                try {
                    switch (userchoice) {
                        case 1: query1(conn); break;
                        case 2: query2(conn); break;
                        case 3: query3(conn); break;
                        case 4: query4(conn); break;
                        case 5: query5(conn); break;
                        case 6: query6(conn); break;
                        case 7: query7(conn); break;
                        case 8: query8(conn); break;
                        case 9: query9(conn); break;
                        case 10: query10(conn); break;
                        case 11: query11(conn); break;
                        case 12: query12(conn); break;
                        case 13: query13(conn); break;
                        case 14: option14_updateResearcherSalary(conn); break;
                        case 15: query15(conn); break;
                        case 16: query16ree(conn); break;
                        case 17: query17(conn); break;
                        case 18: System.out.println("Quitting..."); break;
                        default: System.out.println("Invalid choice."); break;
                    }
                } catch (SQLException e) {
                    System.err.println("Error-SQL: " + e.getMessage());
                } catch (IOException e) {
                    System.err.println("Error-i/o: " + e.getMessage());
                }
            } while (userchoice != 18);
        } catch (SQLException ex) {
            System.err.println("Invalid: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            in.close();
        }
    }

    private static void printMenu() {
        System.out.println("\n=== NPSS DATABASE MENU ===");
        System.out.println("1  - Put in new visitor and associate with program(s)");
        System.out.println("2  - Put in a new ranger and assign to ranger team");
        System.out.println("3  - Put in a new ranger team and set its leader");
        System.out.println("4  - Put in a new donation from a donor");
        System.out.println("5  - Put in a researcher and associate with team(s)");
        System.out.println("6  - Put in a report issued from a ranger team to a researcher");
        System.out.println("7  - Put in a new park program for a park");
        System.out.println("8  - Retrieve emergency contacts for a person");
        System.out.println("9  - Retrieve visitors enrolled in a program");
        System.out.println("10 - Retrieve park programs for a park after a date");
        System.out.println("11 - Total and average donation amount in month from anonymous donors");
        System.out.println("12 - Retrieve rangers in a team with certifications & role");
        System.out.println("13 - List all individuals with contact info & subscription");
        System.out.println("14 - Increase salary of researchers overseeing >1 team by 3%");
        System.out.println("15 - Delete visitors with no enrolls and expired passes");
        System.out.println("16 - Import ranger teams from CSV");
        System.out.println("17 - Export mailing list to CSV");
        System.out.println("18 - End");
    }

  //reading helpers
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }
    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String s = in.nextLine().trim();
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer, try again.");
            }
        }
    }
    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String s = in.nextLine().trim();
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, try again.");
            }
        }
    }

    //put in visitor from person
    private static void query1(Connection conn) throws SQLException {
        System.out.println("Put in new visitor and then enroll in programs");
        int pid = readInt("Enter new person PID (int): ");
        String firstname = readLine("First name: ");
        String middleinitial = readLine("Middle initial (optional): ");
        String lastname = readLine("Last name: ");
        String idnumber = readLine("ID number: ");
        String dob = readLine("DOB (yyyy-mm-dd): ");
        String gender = readLine("Gender: ");
        String street = readLine("Street: ");
        String city = readLine("City: ");
        String state = readLine("State: ");
        String postal = readLine("Postal code: ");
        int subscribed = readInt("Subscribed to newsletter? 1=yes 0=no: ");

        // Insert Person
        String sqlPerson = "INSERT INTO Person (PID, first_name, middle_initial, last_name, id_number, date_of_birth, gender, street, city, state, postal_code, subscribed) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement p = conn.prepareStatement(sqlPerson)) {
            p.setInt(1, pid);
            p.setString(2, firstname);
            p.setString(3, middleinitial.isEmpty() ? null : middleinitial);
            p.setString(4, lastname);
            p.setString(5, idnumber);
            p.setDate(6, Date.valueOf(dob));
            p.setString(7, gender);
            p.setString(8, street);
            p.setString(9, city);
            p.setString(10, state);
            p.setString(11, postal);
            p.setInt(12, subscribed);
            p.executeUpdate();
            System.out.println("Inserted Person " + pid);
        }

        // Insert Visitor
        try (PreparedStatement p = conn.prepareStatement("INSERT INTO Visitor (PID) VALUES (?)")) {
            p.setInt(1, pid);
            p.executeUpdate();
            System.out.println("Inserted Visitor " + pid);
        }

        // Enroll in programs (loop)
        while (true) {
            String doEnroll = readLine("Enroll in a program? (y/n): ");
            if (!doEnroll.equalsIgnoreCase("y")) break;
            String parkId = readLine("  park_id (must already exist): ");
            String programName = readLine("  program_name (must already exist for that park): ");
            String visitDate = readLine("  visit_date (yyyy-mm-dd): ");
            String access = readLine("  accessibility needs (or 'None'): ");
            String sqlEnroll = "INSERT INTO enrolls (PID, park_id, program_name, visit_date, accessibility_needs) VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement p = conn.prepareStatement(sqlEnroll)) {
                p.setInt(1, pid);
                p.setString(2, parkId);
                p.setString(3, programName);
                p.setDate(4, Date.valueOf(visitDate));
                p.setString(5, access);
                p.executeUpdate();
                System.out.println("Enrolled " + pid + " into " + programName + " @ " + parkId);
            } catch (SQLException ex) {
                System.err.println("Failed to enroll: " + ex.getMessage());
            }
        }
    }

    //put in ranger by creating a new person
    private static void query2(Connection conn) throws SQLException {
        System.out.println("--- Insert new Ranger and assign to team ---");
        int pid = readInt("Enter person PID: ");
        // Ensure Person exists or insert
        if (!existsPerson(conn, pid)) {
            System.out.println("Person " + pid + " not found. Enter basic details to create:");
            String first = readLine("First name: ");
            String last = readLine("Last name: ");
            String idnumber = readLine("ID number: ");
            String dob = readLine("DOB (yyyy-mm-dd): ");
            String gender = readLine("Gender: ");
            String dummy = "INSERT INTO Person (PID, first_name, last_name, id_number, date_of_birth, gender) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement p = conn.prepareStatement(dummy)) {
                p.setInt(1, pid);
                p.setString(2, first);
                p.setString(3, last);
                p.setString(4, idnumber);
                p.setDate(5, Date.valueOf(dob));
                p.setString(6, gender);
                p.executeUpdate();
                System.out.println("Created Person " + pid);
            }
        }

        int teamId = readInt("Enter team_id to assign (must exist): ");
        String startDate = readLine("start_date (yyyy-mm-dd): ");
        String status = readLine("status (active/inactive): ");
        int leader = readInt("team leader? 1=yes 0=no: ");

        String sql = "INSERT INTO Ranger (PID, team_id, start_date, status, team_leader_status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setInt(1, pid);
            if (teamId == 0) p.setNull(2, Types.INTEGER);
            else p.setInt(2, teamId);
            p.setDate(3, Date.valueOf(startDate));
            p.setString(4, status);
            p.setInt(5, leader);
            p.executeUpdate();
            System.out.println("Inserted Ranger " + pid);
        }
    }

   
    private static void query3(Connection conn) throws SQLException {
        System.out.println("--- Create Ranger Team and set leader ---");
        int teamId = readInt("team_id: ");
        String area = readLine("area: ");
        String formation = readLine("formation_date (yyyy-mm-dd): ");

        try (PreparedStatement p = conn.prepareStatement("INSERT INTO RangerTeam (team_id, area, formation_date) VALUES (?, ?, ?)")) {
            p.setInt(1, teamId);
            p.setString(2, area);
            p.setDate(3, Date.valueOf(formation));
            p.executeUpdate();
            System.out.println("Created team " + teamId);
        }

        System.out.println("put in selected leader(or ensure exists).");
        int pid = readInt("leader PID: ");
        if (!existsPerson(conn, pid)) {
            String fname = readLine("First name: ");
            String lname = readLine("Last name: ");
            String idnumber = readLine("ID number: ");
            String birthday = readLine("DOB (yyyy-mm-dd): ");
            try (PreparedStatement p = conn.prepareStatement("INSERT INTO Person (PID, first_name, last_name, id_number, date_of_birth) VALUES (?, ?, ?, ?, ?)")) {
                p.setInt(1, pid);
                p.setString(2, fname);
                p.setString(3, lname);
                p.setString(4, idnumber);
                p.setDate(5, Date.valueOf(birthday));
                p.executeUpdate();
                System.out.println("the Created Person " + pid);
            }
        }

        // Insert into Ranger and mark leader
        try (PreparedStatement p = conn.prepareStatement("INSERT INTO Ranger (PID, team_id, start_date, status, team_leader_status) VALUES (?, ?, ?, ?, ?)")) {
            p.setInt(1, pid);
            p.setInt(2, teamId);
            String sd = readLine("start_date for Ranger (yyyy-mm-dd): ");
            p.setDate(3, Date.valueOf(sd));
            p.setString(4, "active");
            p.setInt(5, 1);
            p.executeUpdate();
            System.out.println("Inserted ranger leader " + pid + " into team " + teamId);
        }
    }

    //query 4
    private static void query4(Connection conn) throws SQLException {
        System.out.println(":---- Insert donation :----");
        int pid = readInt("Donor PID (person must exist): ");
        if (!existsPerson(conn, pid)) {
            System.out.println("No person of that id, create if wish by inserting new");
            return;
        }
        // ensure donor record exists
        if (!exisingdon(conn, pid)) {
            try (PreparedStatement p = conn.prepareStatement("INSERT INTO Donor (PID, anonymous_status) VALUES (?, ?)")) {
                int anon = readInt("Anonymous donor? 1=yes 0=no: ");
                p.setInt(1, pid);
                p.setInt(2, anon);
                p.executeUpdate();
                System.out.println("record created of " + pid);
            }
        }

        int donationId = readInt("donation_id (unique int): ");
        String date = readLine("date (yyyy-mm-dd) or press Enter for today: ");
        if (date.isEmpty()) date = LocalDate.now().toString();
        double amount = readDouble("amount: ");
        String campaign = readLine("campaignName (or blank): ");

        try (PreparedStatement p = conn.prepareStatement("INSERT INTO Donations (donation_id, date, donor_id, amount, campaignName) VALUES (?, ?, ?, ?, ?)")) {
            p.setInt(1, donationId);
            p.setDate(2, Date.valueOf(date));
            p.setInt(3, pid);
            p.setDouble(4, amount);
            p.setString(5, campaign.isEmpty() ? null : campaign);
            p.executeUpdate();
            System.out.println("Inserted donation " + donationId);
        }

        String payType = readLine("Payment type (cc/check): ");
        if (payType.equalsIgnoreCase("cc")) {
            String card = readLine("card_type: ");
            String last4 = readLine("last 4 digits: ");
            String exp = readLine("expiration date (yyyy-mm-dd): ");
            try (PreparedStatement p = conn.prepareStatement("INSERT INTO CCDonation (donation_id, card_type, four_digits, exp_date) VALUES (?, ?, ?, ?)")) {
                p.setInt(1, donationId);
                p.setString(2, card);
                p.setString(3, last4);
                p.setDate(4, Date.valueOf(exp));
                p.executeUpdate();
                System.out.println("Inserted credit card info for donation " + donationId);
            }
        } else if (payType.equalsIgnoreCase("check")) {
            String checkNo = readLine("check number: ");
            try (PreparedStatement p = conn.prepareStatement("INSERT INTO Checkdonation (donation_id, check_number) VALUES (?, ?)")) {
                p.setInt(1, donationId);
                p.setString(2, checkNo);
                p.executeUpdate();
                System.out.println("Inserted check donation " + donationId);
            }
        }
    }

    //query 5
    private static void query5(Connection conn) throws SQLException {
        System.out.println("put researcher and assign with ranger teams");
        int pid = readInt("Researcher PID (new): ");
        if (!existsPerson(conn, pid)) {
            String fn = readLine("First name: "); //finds lines in sql table
            String ln = readLine("Last name: ");
            String idnumber = readLine("ID number: ");
            String dob = readLine("DOB (yyyy-mm-dd): ");
            try (PreparedStatement p = conn.prepareStatement("INSERT INTO Person (PID, first_name, last_name, id_number, date_of_birth) VALUES (?, ?, ?, ?, ?)")) {
                p.setInt(1, pid);
                p.setString(2, fn);
                p.setString(3, ln);
                p.setString(4, idnumber);
                p.setDate(5, Date.valueOf(dob));
                p.executeUpdate();
                System.out.println("Created Person " + pid);
            }
        }
        String field = readLine("research field: ");
        String hire = readLine("hire_date (yyyy-mm-dd): ");
        double salary = readDouble("salary: ");
        try (PreparedStatement p = conn.prepareStatement("INSERT INTO Researcher (PID, field, hire_date, salary) VALUES (?, ?, ?, ?)")) {
            p.setInt(1, pid);
            p.setString(2, field);
            p.setDate(3, Date.valueOf(hire));
            p.setDouble(4, salary);
            p.executeUpdate();
            System.out.println("Inserted Researcher " + pid);
        }

        while (true) {
            String ans = readLine("Associate researcher with a team? (y/n): ");
            if (!ans.equalsIgnoreCase("y")) break;
            int teamId = readInt("team_id (must exist): ");
            String repDate = readLine("report date (yyyy-mm-dd): ");
            String summary = readLine("activity summary: ");
            try (PreparedStatement p = conn.prepareStatement("INSERT INTO Oversee (team_id, researcher_id, date_of_report, act_summary) VALUES (?, ?, ?, ?)")) {
                p.setInt(1, teamId);
                p.setInt(2, pid);
                p.setDate(3, Date.valueOf(repDate));
                p.setString(4, summary);
                p.executeUpdate();
                System.out.println("Associated researcher " + pid + " with team " + teamId);
            }
        }
    }

    //puts in report from ranger team
    private static void query6(Connection conn) throws SQLException {
        System.out.println("-----: Insert Team Report -:---");
        int teamId = readInt("team_id: ");
        int researcherId = readInt("researcher_id: ");
        String rdate = readLine("report date (yyyy-mm-dd): ");
        String summary = readLine("summary: ");
        try (PreparedStatement p = conn.prepareStatement("INSERT INTO Oversee (team_id, researcher_id, date_of_report, act_summary) VALUES (?, ?, ?, ?)")) {
            p.setInt(1, teamId);
            p.setInt(2, researcherId);
            p.setDate(3, Date.valueOf(rdate));
            p.setString(4, summary);
            p.executeUpdate();
            System.out.println("Inserted report for team " + teamId);
        }
    }

    //by reading ffrom azure insert a new programfor the park with sql string
    private static void query7(Connection conn) throws SQLException {
        System.out.println("--- Insert Park Program ---");
        String parkId = readLine("park_id (must exist): ");
        String name = readLine("program_name: ");
        String type = readLine("program_type: ");
        String start = readLine("start_date (yyyy-mm-dd): ");
        int dur = readInt("duration_hours: ");
        String sql = "INSERT INTO Program (park_id, program_name, program_type, start_date, duration_hours) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setString(1, parkId);
            p.setString(2, name);
            p.setString(3, type);
            p.setDate(4, Date.valueOf(start));
            p.setInt(5, dur);
            p.executeUpdate();
            System.out.println("Inserted program " + name + " for " + parkId);
        }
    }

    //get a registered persons registered contacts
    private static void query8(Connection conn) throws SQLException {
        int pid = readInt("Enter person PID: ");
        String sql = "SELECT contact_name, relationship, contact_num FROM Emergencycontact WHERE PID = ?";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setInt(1, pid);
            try (ResultSet rs = p.executeQuery()) {
                System.out.println("contact_name | relationship | phone");
                while (rs.next()) {
                    System.out.printf("%s | %s | %s%n", rs.getString(1), rs.getString(2), rs.getString(3));
                }
            }
        }
    }

    //are visitors
    private static void query9(Connection conn) throws SQLException {
        String park = readLine("park_id: ");
        String program = readLine("program_name: ");
        String sql = "SELECT p.PID, p.first_name, p.last_name, e.visit_date, e.accessibility_needs " +
                     "FROM enrolls e JOIN Person p ON p.PID = e.PID WHERE e.park_id = ? AND e.program_name = ?";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setString(1, park);
            p.setString(2, program);
            try (ResultSet rs = p.executeQuery()) {
                System.out.println("PID | name | visit_date | accessibility");
                while (rs.next()) {
                    System.out.printf("%d | %s %s | %s | %s%n", rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDate(4), rs.getString(5));
                }
            }
        }
    }

    
    private static void query10(Connection conn) throws SQLException {
        String park = readLine("park_id: ");
        String date = readLine("start after (yyyy-mm-dd): ");
        String sql = "SELECT program_name, program_type, start_date, duration_hours FROM Program WHERE park_id = ? AND start_date > ? ORDER BY start_date";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setString(1, park);
            p.setDate(2, Date.valueOf(date));
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("%s | %s | %s | %d hours%n", rs.getString(1), rs.getString(2), rs.getDate(3), rs.getInt(4));
                }
            }
        }
    }

    
       
    private static void query11(Connection conn) throws SQLException {
        int month = readInt("month (1-12): ");
        int year = readInt("year (yyyy): ");
        String sql = "SELECT SUM(d.amount) AS total_amount, AVG(d.amount) AS avg_amount " +
                     "FROM Donations d JOIN Donor dn ON dn.PID = d.donor_id " +
                     "WHERE dn.anonymous_status = 1 AND MONTH(d.date) = ? AND YEAR(d.date) = ? " +
                     "GROUP BY MONTH(d.date), YEAR(d.date) ORDER BY total_amount DESC";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setInt(1, month);
            p.setInt(2, year);
            try (ResultSet rs = p.executeQuery()) {
                System.out.println("totalamount | avgamount");
                while (rs.next()) {
                    System.out.printf("%.2f | %.2f%n", rs.getDouble(1), rs.getDouble(2));
                }
            }
        }
    }

    //ranger info query retreiving them with their info
 
    private static void query12(Connection conn) throws SQLException {
        int teamIdentification = readInt("team_id: ");
        String sql = "SELECT r.PID, p.first_name, p.last_name, r.service_years, " +
                     "CASE WHEN r.team_leader_status = 1 THEN 'Leader' ELSE 'Member' END AS role, " +
                     "STRING_AGG(c.cert_name, ', ') AS certifications " +
                     "FROM Ranger r JOIN Person p ON p.PID = r.PID " +
                     "LEFT JOIN owns o ON o.PID = r.PID LEFT JOIN Certification c ON c.cert_id = o.cert_id " +
                     "WHERE r.team_id = ? GROUP BY r.PID, p.first_name, p.last_name, r.service_years, r.team_leader_status";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setInt(1, teamIdentification);
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("%d | %s %s | years=%d | %s | certs=%s%n",
                        rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5), rs.getString(6));
                }
            }
        }
    }

    //subscribers listed and people who have put in contact info
    private static void query13(Connection conn) throws SQLException {
        String sql = "SELECT p.PID, p.first_name, p.last_name, p.id_number, p.subscribed, ph.phone_num, em.email " +
                     "FROM Person p LEFT JOIN phone ph ON ph.PID = p.PID LEFT JOIN emailofperson em ON em.PID = p.PID ORDER BY p.last_name";
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            System.out.println("PID | name | id_number | subscribed | phone | email");
            while (rs.next()) {
                System.out.printf("%d | %s %s | %s | %d | %s | %s%n",
                    rs.getInt("PID"), rs.getString("first_name"), rs.getString("last_name"),
                    rs.getString("id_number"), rs.getInt("subscribed"), rs.getString("phone_num"), rs.getString("email"));
            }
        }
    }

   //to increase researcher salary with given condition
    private static void option14_updateResearcherSalary(Connection conn) throws SQLException {
        String sql = "UPDATE Researcher SET salary = salary * 1.03 WHERE PID IN (SELECT researcher_id FROM Oversee GROUP BY researcher_id HAVING COUNT(DISTINCT team_id) > 1)";
        try (Statement s = conn.createStatement()) {
            int updated = s.executeUpdate(sql);
            System.out.println("Updated salaries for " + updated + " researcher(s).");
        }
    }

    //delete void visitors who arent enrolled or expired
    private static void query15(Connection conn) throws SQLException {
        System.out.println("Look at rows to delete:");
        String preview = "SELECT v.PID FROM Visitor v WHERE NOT EXISTS (SELECT 1 FROM enrolls e WHERE e.PID = v.PID) AND EXISTS (SELECT 1 FROM holds h JOIN Pass p ON p.pass_id = h.pass_id WHERE h.PID = v.PID AND p.expiration_date < GETDATE())";
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(preview)) {
            List<Integer> toDelete = new ArrayList<>();
            while (rs.next()) toDelete.add(rs.getInt(1));
            if (toDelete.isEmpty()) {
                System.out.println("No visitors can deleted.");
                return;
            }
            System.out.println("Will delete visitors: " + toDelete);
            String confirm = readLine("delete? (y/n): ");
            if (!confirm.equalsIgnoreCase("y")) {
                System.out.println("Cancelled.");
                return;
            }
            try (PreparedStatement p = conn.prepareStatement("DELETE FROM Visitor WHERE PID = ?")) {
                for (int pid : toDelete) {
                    p.setInt(1, pid);
                    p.executeUpdate();
                    System.out.println("visitor who's deleted " + pid);
                }
            }
        }
    }

    //query 16
    private static void query16ree(Connection conn) throws SQLException, IOException {
        String filename = readLine("Enter CSV for import (ranger) teams: ");
        File f = new File(filename);
        if (!f.exists()) { System.out.println("Failed unfound."); return; }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String header = br.readLine(); // skip header if present
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // split by comma - naive but OK for simple CSV
                String[] parts = line.split(",", -1);
                int tid = Integer.parseInt(parts[0].trim());
                String area = parts[1].trim();
                Date formation = Date.valueOf(parts[2].trim());
                try (PreparedStatement p = conn.prepareStatement("INSERT INTO RangerTeam (team_id, area, formation_date) VALUES (?, ?, ?)")) {
                    p.setInt(1, tid);
                    p.setString(2, area);
                    p.setDate(3, formation);
                    p.executeUpdate();
                    count++;
                } catch (SQLException ex) {
                    System.err.println("Failure " + tid + ": " + ex.getMessage());
                }
            }
            System.out.println("Put in " + count + " teams that are from " + filename);
        }
    }

    //query 17
     
    private static void query17(Connection conn) throws SQLException, IOException {
        String filename = readLine("Enter output CSV file path (will overwrite): ");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
             PreparedStatement p = conn.prepareStatement("SELECT first_name, last_name, street, city, state, postal_code FROM Person WHERE subscribed = 1");
             ResultSet rs = p.executeQuery()) {
            bw.write("first_name,last_name,street,city,state,postal_code\n");
            int count = 0;
            while (rs.next()) {
                bw.write(String.join(",",
                    safe(rs.getString(1)), safe(rs.getString(2)), safe(rs.getString(3)), safe(rs.getString(4)), safe(rs.getString(5)), safe(rs.getString(6))) + "\n");
                count++;
            }
            System.out.println("Exported " + count + " rows to " + filename);
        }
    }

    private static String safe(String s) { return s == null ? "" : s.replace(",", ""); }

    //check for person who exists and if existing donor
    private static boolean existsPerson(Connection conn, int pid) throws SQLException {
        try (PreparedStatement p = conn.prepareStatement("SELECT 1 FROM Person WHERE PID = ?")) {
            p.setInt(1, pid);
            try (ResultSet rs = p.executeQuery()) { return rs.next(); }
        }
    }
    private static boolean exisingdon(Connection conn, int pid) throws SQLException {
        try (PreparedStatement p = conn.prepareStatement("SELECT 1 FROM Donor WHERE PID = ?")) {
            p.setInt(1, pid);
            try (ResultSet rs = p.executeQuery()) { return rs.next(); }
        }
    }
} //


