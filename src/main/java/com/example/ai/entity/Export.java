package com.example.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("export")
public class Export {
    
//    @TableId(type = IdType.AUTO)
//    private Long id;
    
    @TableField("order_id")
    private String orderId;
    
    @TableField("amount_paid")
    private BigDecimal amountPaid;
    
    @TableField("remark")
    private String remark;
    
    @TableField("completion_time")
    private LocalDateTime completionTime;
}
