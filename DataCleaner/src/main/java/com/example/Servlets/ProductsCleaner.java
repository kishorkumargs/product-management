package com.example.Servlets;

import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class ProductsCleaner {

    public static int cleanAndInsert(InputStream csvStream) throws Exception {

        BufferedReader br = new BufferedReader(new InputStreamReader(csvStream));
        String line;
        int inserted = 0;

        Connection con = DBUtil.getConnection();
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO products (product_name, price) VALUES (?, ?)"
        );

        br.readLine(); // skip header

        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");

            // DATA CLEANING RULES
            if (data.length != 2) continue;
            String name = data[0].trim();
            String priceStr = data[1].trim();

            if (name.isEmpty()) continue;

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (Exception e) {
                continue;
            }

            if (price <= 0) continue;

            // INSERT CLEAN DATA
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.executeUpdate();
            inserted++;
        }

        ps.close();
        con.close();
        return inserted;
    }
}