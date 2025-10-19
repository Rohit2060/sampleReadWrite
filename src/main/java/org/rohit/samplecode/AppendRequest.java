package org.rohit.samplecode;

import java.util.List;

public class AppendRequest {
    private String filePath;
    private String sheetName;
    private List<String> row;

    public AppendRequest() {}

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getSheetName() { return sheetName; }
    public void setSheetName(String sheetName) { this.sheetName = sheetName; }

    public List<String> getRow() { return row; }
    public void setRow(List<String> row) { this.row = row; }
}

