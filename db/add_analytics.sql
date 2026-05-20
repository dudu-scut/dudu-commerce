-- 数据分析与推荐系统 - 新增数据库表

-- 销售预测缓存表
CREATE TABLE IF NOT EXISTS sales_prediction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    analysis_date DATE NOT NULL COMMENT '预测日期',
    period_type VARCHAR(20) NOT NULL COMMENT '周期类型: day/week/month',
    predicted_value FLOAT COMMENT '预测值',
    actual_value FLOAT COMMENT '实际值（回填用）',
    mape FLOAT COMMENT '平均绝对百分比误差',
    model_params VARCHAR(500) COMMENT '模型参数JSON',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售预测结果';
