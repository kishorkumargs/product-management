package com.example.Servlets;


import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class CustomersCleaner {

    public static int cleanAndInsert(InputStream csvStream) throws Exception {

        BufferedReader br = new BufferedReader(new InputStreamReader(csvStream));
        Connection con = DBUtil.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO customers (name, email) VALUES (?, ?)"
        );

        int inserted = 0;
        br.readLine(); // skip header

        String line;
        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");

            if (data.length != 2) continue;

            String name = data[0].trim();
            String email = data[1].trim();

            if (name.isEmpty() || email.isEmpty()) continue;
            if (!email.contains("@")) continue;

            try {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.executeUpdate();
                inserted++;
            } catch (Exception ignored) {
                // duplicate email → skip
            }
        }

        ps.close();
        con.close();
        return inserted;
    }
}
