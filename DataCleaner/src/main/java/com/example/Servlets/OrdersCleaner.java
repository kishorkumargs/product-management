package com.example.Servlets;

import java.io.*;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;

public class OrdersCleaner {

    public static int cleanAndInsert(InputStream csvStream) throws Exception {

        BufferedReader br = new BufferedReader(new InputStreamReader(csvStream));
        Connection con = DBUtil.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO orders (customer_id, order_date) VALUES (?, ?)"
        );

        int inserted = 0;
        br.readLine();

        String line;
        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");
            if (d.length != 2) continue;

            try {
                int customerId = Integer.parseInt(d[0].trim());
                Date date = Date.valueOf(d[1].trim());

                ps.setInt(1, customerId);
                ps.setDate(2, date);
                ps.executeUpdate();
                inserted++;

            } catch (Exception ignored) {}
        }

        ps.close();
        con.close();
        return inserted;
    }
}