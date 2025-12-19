package com.example.Servlets;


import java.io.*;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;

public class OrderItemsCleaner {

    public static int cleanAndInsert(InputStream csvStream) throws Exception {

        BufferedReader br = new BufferedReader(new InputStreamReader(csvStream));
        Connection con = DBUtil.getConnection();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO order_items (order_id, product_id, quantity, item_price, item_date) VALUES (?, ?, ?, ?, ?)"
        );

        int inserted = 0;
        br.readLine();

        String line;
        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");
            if (d.length != 5) continue;

            try {
                ps.setInt(1, Integer.parseInt(d[0].trim()));
                ps.setInt(2, Integer.parseInt(d[1].trim()));
                ps.setInt(3, Integer.parseInt(d[2].trim()));
                ps.setDouble(4, Double.parseDouble(d[3].trim()));
                ps.setDate(5, Date.valueOf(d[4].trim()));

                ps.executeUpdate();
                inserted++;

            } catch (Exception ignored) {}
        }

        ps.close();
        con.close();
        return inserted;
    }
}