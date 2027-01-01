package com.itxinfei.housekeeping.orders.history.model.dto.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ContentFontStyle;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.alibaba.excel.enums.poi.VerticalAlignmentEnum;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运营端分组统计导出行（OP-DASH-003），与统计报表页面同口径。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@ContentStyle(verticalAlignment = VerticalAlignmentEnum.CENTER, horizontalAlignment = HorizontalAlignmentEnum.CENTER)
@ContentFontStyle(fontName = "Noto Sans SC", fontHeightInPoints = 11)
public class StatisticsGroupExportResDTO {

    @ExcelProperty(value = "分组", index = 0)
    private String dimensionName;

    @ExcelProperty(value = "下单量(笔)", index = 1)
    private Integer totalOrderNum;

    @ExcelProperty(value = "支付量(笔)", index = 2)
    private Integer payOrderNum;

    @ExcelProperty(value = "完成量(笔)", index = 3)
    private Integer finishOrderNum;

    @ExcelProperty(value = "取消量(笔)", index = 4)
    private Integer cancelOrderNum;

    @ExcelProperty(value = "退单率(%)", index = 5)
    private BigDecimal refundRate;

    @ExcelProperty(value = "GMV(元)", index = 6)
    private BigDecimal gmv;

    @ExcelProperty(value = "客单价(元)", index = 7)
    private BigDecimal avgPrice;

    @ExcelProperty(value = "平均接单(分钟)", index = 8)
    private BigDecimal avgAcceptMinutes;

    @ExcelProperty(value = "平均服务(分钟)", index = 9)
    private BigDecimal avgServeMinutes;
}
