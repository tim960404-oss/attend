# 學生出缺勤記錄系統 (Attendance Tracker)

一個整合 Java 後端、SQLite 資料庫、網頁前端與 DM/ML + AI API 的全端應用系統。

## 系統架構

前端網頁 (HTML/CSS/JS) <--HTTP/JSON--> Spring Boot後端 (Controller/Service) <--JDBC--> SQLite資料庫

分析流程 (DM/ML + AI API):
AttendanceService.analyzeStudent() 計算缺席率、分類風險等級 (高風險/正常)
-> AiAdviceService.generateAdvice() 呼叫 Gemini API 生成建議文字
-> 回傳給前端顯示

## 技術棧

- 後端：Java 17 + Spring Boot 3 (RESTful API)
- 資料庫：SQLite (JDBC直接操作)
- 前端：純 HTML/CSS/JavaScript (fetch呼叫API)
- DM/ML：缺席率統計與風險分類 (規則式分類)
- AI API：Google Gemini API (生成式建議文字)

## API說明

- POST /api/attendance - 新增一筆出缺勤記錄
- GET /api/attendance - 取得全部記錄
- GET /api/attendance/{name}/analysis - 取得某學生缺席率分析 + AI建議

## 資料流向

1. 使用者在前端表單輸入姓名/日期/狀態，送出後呼叫 POST /api/attendance
2. Java後端透過JDBC將記錄寫入SQLite attendance表
3. 前端呼叫 GET /api/attendance 取得全部記錄並顯示表格
4. 使用者輸入姓名進行分析，呼叫 GET /api/attendance/{name}/analysis
5. 後端從SQLite讀取該生所有記錄，計算缺席率與風險等級 (DM/ML)
6. 將分析結果傳給Gemini API，生成給老師的建議文字 (AI API整合)
7. 完整分析結果(含AI建議)回傳前端顯示

## 本機執行方式

export GEMINI_API_KEY="你的Gemini API key"
mvn spring-boot:run

開啟瀏覽器訪問 http://localhost:8080

## 部署

本專案使用 Dockerfile 部署於 Render，環境變數 GEMINI_API_KEY 需在Render的環境變數設定中配置。
