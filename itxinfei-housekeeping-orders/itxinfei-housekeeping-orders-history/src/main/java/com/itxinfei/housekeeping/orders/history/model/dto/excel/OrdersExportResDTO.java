package com.itxinfei.housekeeping.orders.history.model.dto.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ContentFontStyle;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.alibaba.excel.enums.poi.VerticalAlignmentEnum;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运营端订单明细导出行（OP-ORD-005）。
 * 时间字段在 Service 层格式化为字符串，避免 EasyExcel 日期格式差异。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@ContentStyle(verticalAlignment = VerticalAlignmentEnum.CENTER, horizontalAlignment = HorizontalAlignmentEnum.CENTER)
@ContentFontStyle(fontName = "Noto Sans SC", fontHeightInPoints = 11)
public class OrdersExportResDTO {

    @ExcelProperty(value = "订单号", index = 0)
    private Long id;

    @ExcelProperty(value = "下单时间", index = 1)
    private String placeOrderTime;

    @ExcelProperty(value = "城市编码", index = 2)
    private String cityCode;

    @ExcelProperty(value = "服务项", index = 3)
    private String serveItemName;

    @ExcelProperty(value = "数量", index = 4)
    private Integer purNum;

    @ExcelProperty(value = "原价(元)", index = 5)
    private BigDecimal totalAmount;

    @ExcelProperty(value = "优惠(元)", index = 6)
    private BigDecimal discountAmount;

    @ExcelProperty(value = "实付(元)", index = 7)
    private BigDecimal realPayAmount;

    @ExcelProperty(value = "订单状态", index = 8)
    private String ordersStatus;

    @ExcelProperty(value = "服务者类型", index = 9)
    private String serveProviderType;

    @ExcelProperty(value = "服务者id", index = 10)
    private Long serveProviderId;

    @ExcelProperty(value = "预约时间", index = 11)
    private String serveStartTime;

    @ExcelProperty(value = "开始时间", index = 12)
    private String realServeStartTime;

    @ExcelProperty(value = "完成时间", index = 13)
    private String realServeEndTime;

    @ExcelProperty(value = "取消原因", index = 14)
    private String cancelReason;

    @ExcelProperty(value = "退款状态", index = 15)
    private String refundStatus;
}
