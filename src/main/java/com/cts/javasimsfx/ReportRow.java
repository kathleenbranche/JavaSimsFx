package com.cts.javasimsfx;

public class ReportRow {
    private final String col1, col2, col3, col4, col5;

    public ReportRow(String a, String b, String c, String d, String e) {
        col1 = a;
        col2 = b;
        col3 = c;
        col4 = d;
        col5 = e;
    }

    public String getCol1() { return col1; }
    public String getCol2() { return col2; }
    public String getCol3() { return col3; }
    public String getCol4() { return col4; }
    public String getCol5() { return col5; }
}
