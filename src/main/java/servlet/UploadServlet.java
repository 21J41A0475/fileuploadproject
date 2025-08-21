package servlet;

import db.DBConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.*;
import java.sql.*;

@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2,  // 2MB
        maxFileSize = 1024 * 1024 * 10,       // 10MB
        maxRequestSize = 1024 * 1024 * 50)    // 50MB
public class UploadServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "uploads";

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String appPath = request.getServletContext().getRealPath("");
        String uploadPath = appPath + File.separator + UPLOAD_DIR;

        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdir();

        for (Part part : request.getParts()) {
            String originalFileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
            String filePath = uploadPath + File.separator + originalFileName;

            File file = new File(filePath);
            if (file.exists()) {
                String newName = System.currentTimeMillis() + "_" + originalFileName;
                filePath = uploadPath + File.separator + newName;
                originalFileName = newName;
            }

            part.write(filePath);

            try (Connection conn = DBConfig.getConnection()) {
                String sql = "INSERT INTO files (name, path) VALUES (?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, originalFileName);
                stmt.setString(2, filePath);
                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new ServletException("DB Error: " + e.getMessage());
            }
        }

        response.getWriter().println("File uploaded and saved to database successfully.");
    }
}
