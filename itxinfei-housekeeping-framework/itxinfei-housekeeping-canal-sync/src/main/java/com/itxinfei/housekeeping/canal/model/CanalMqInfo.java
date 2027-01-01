package com.itxinfei.housekeeping.canal.model;

import com.itxinfei.housekeeping.canal.constants.OperateType;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author itxinfei（心飞为你飞）
 */
@Data
public class CanalMqInfo implements Serializable {

    private String database;
    private String table;
    private Boolean isDd1;
    private String type;
    private Long es;
    private Long ts;

    /**
     * 数据列表
     */
    private List<Map<String, Object>> data;

    public boolean getIsSave() {
        return !OperateType.DELETE.equals(type);
    }
}