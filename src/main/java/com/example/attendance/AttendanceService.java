package com.example.attendance;

import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Service
public class AttendanceService {

    private final Database db;

    // 缺席率超過此門檻視為「高風險」
    private static final double RISK_THRESHOLD = 0.3;

    public AttendanceService(Database db) {
        this.db = db;
    }

    // 新增一筆出缺勤記錄
    public AttendanceRecord addRecord(String name, String date, String status) {
        String sql = "INSERT INTO attendance (name, date, status) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, date);
            ps.setString(3, status);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            int id = 0;
            if (keys.next()) {
                id = keys.getInt(1);
            }
            return new AttendanceRecord(id, name, date, status);
        } catch (SQLException e) {
            throw new RuntimeException("新增記錄失敗", e);
        }
    }

    // 取得全部記錄
    public List<AttendanceRecord> getAllRecords() {
        String sql = "SELECT * FROM attendance ORDER BY id DESC";
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new AttendanceRecord(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("date"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查詢記錄失敗", e);
        }
        return list;
    }

    // DM/ML: 分析某學生的缺席率並分類風險等級
    public AnalysisResult analyzeStudent(String name) {
        String sql = "SELECT status FROM attendance WHERE name = ?";
        int total = 0;
        int absent = 0;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    total++;
                    if ("缺席".equals(rs.getString("status"))) {
                        absent++;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("分析失敗", e);
        }

        double rate = (total == 0) ? 0.0 : (double) absent / total;
        String riskLevel = (rate > RISK_THRESHOLD) ? "高風險" : "正常";

        return new AnalysisResult(name, total, absent, rate, riskLevel);
    }
}
