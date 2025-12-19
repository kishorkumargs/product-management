package com.example.Servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.InputStream;

@WebServlet("/upload-csv")
@MultipartConfig
public class UploadCSVServlet extends HttpServlet {

	private static final long serialVersionUID = -8522004219993010686L;
	
	private void setCors(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "http://localhost:3000");
        resp.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setHeader("Access-Control-Allow-Credentials", "true");
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setCors(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

	@Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            Part filePart = req.getPart("file");
            InputStream csvStream = filePart.getInputStream();
            String filename = filePart.getSubmittedFileName();
            if (filename == null || filename.isBlank()) {
                throw new IllegalArgumentException("No filename received");
            }

            filename = filename.toLowerCase(); 
            String table = null;

            if (filename.contains("customers")) table = "customers";
            else if (filename.contains("products")) table = "products";
            else if (filename.contains("order_items")) table = "order_items";
            else if (filename.contains("orders")) table = "orders";
            else throw new IllegalArgumentException("Unknown CSV type");

            int inserted = switch (table) {
	            case "customers" -> CustomersCleaner.cleanAndInsert(csvStream);
	            case "orders" -> OrdersCleaner.cleanAndInsert(csvStream);
	            case "products" -> ProductsCleaner.cleanAndInsert(csvStream);
	            case "order_items" -> OrderItemsCleaner.cleanAndInsert(csvStream);
	            default -> throw new IllegalArgumentException("Invalid table");
            };
            System.out.println("File received: " + filePart.getSubmittedFileName());
            System.out.println("File size: " + filePart.getSize());
            resp.setHeader("Access-Control-Allow-Origin", "http://localhost:3001");
            resp.setContentType("application/json");
            resp.getWriter().write(
                "{ \"status\": \"success\", \"inserted\": " + inserted + " }"
            );

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            resp.getWriter().write("{ \"status\": \"error\" }");
        }
    }
}
