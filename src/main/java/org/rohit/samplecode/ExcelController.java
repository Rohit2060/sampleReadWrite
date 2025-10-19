package org.rohit.samplecode;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/excel")
public class ExcelController {

    @PostMapping("/write")
    public ResponseEntity<?> write(@RequestBody WriteRequest req) {
        try {
            File f = new File(req.getFilePath());
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();

            ExcelUtil.writeData(req.getFilePath(), req.getSheetName(), req.getData());
            return ResponseEntity.ok("Wrote data to " + req.getFilePath());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/read")
    public ResponseEntity<?> read(@RequestParam String filePath, @RequestParam(required = false) String sheetName) {
        try {
            if (filePath == null || filePath.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("filePath is required");
            }

            File f = new File(filePath);
            if (!f.exists() || f.isDirectory()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found: " + filePath);
            }

            String lower = filePath.toLowerCase();
            if (!(lower.endsWith(".xlsx"))) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Unsupported file type. This API supports .xlsx files only.");
            }

            List<List<String>> data = ExcelUtil.readData(filePath, sheetName);

            Map<String, Object> resp = new HashMap<>();
            resp.put("fileName", f.getName());
            resp.put("path", f.getAbsolutePath());
            resp.put("rowCount", data == null ? 0 : data.size());
            resp.put("data", data);

            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/append")
    public ResponseEntity<?> append(@RequestBody AppendRequest req) {
        try {
            File f = new File(req.getFilePath());
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();

            ExcelUtil.appendRow(req.getFilePath(), req.getSheetName(), req.getRow());
            return ResponseEntity.ok("Appended row to " + req.getFilePath());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    // Simple health endpoint to verify the application is running after jar start
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
