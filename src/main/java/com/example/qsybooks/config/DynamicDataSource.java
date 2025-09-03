package com.example.qsybooks.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
public class DynamicDataSource extends AbstractRoutingDataSource{

    @Override
    protected Object determineCurrentLookupKey() {
        // 从 DataSourceContextHolder 获取当前线程的数据源 key
        return DataSourceContextHolder.getDataSource();
    }
}
