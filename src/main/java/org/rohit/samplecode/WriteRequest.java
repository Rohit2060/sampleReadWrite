package org.rohit.samplecode;

import java.util.List;

public class WriteRequest {
    private String filePath;
    private String sheetName;
    private List<List<String>> data;

    public WriteRequest() {}

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getSheetName() { return sheetName; }
    public void setSheetName(String sheetName) { this.sheetName = sheetName; }

    public List<List<String>> getData() { return data; }
    public void setData(List<List<String>> data) { this.data = data; }
}

