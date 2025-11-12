package com.example.arkaproductapplication.config;

import org.springframework.boot.context.properties.ConfigurationProperties;


@ConfigurationProperties(prefix = "inventory")
public class InventoryProperties {
    
    private Integer lowStockThreshold = 10;
    private String lowStockCron = "0 0 6 ? * MON";
    private String reportsDir = "reports";

    public Integer getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(Integer lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
    public String getLowStockCron() { return lowStockCron; }
    public void setLowStockCron(String lowStockCron) { this.lowStockCron = lowStockCron; }
    public String getReportsDir() { return reportsDir; }
    public void setReportsDir(String reportsDir) { this.reportsDir = reportsDir; }
}
