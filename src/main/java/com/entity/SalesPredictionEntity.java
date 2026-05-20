package com.entity;

import java.io.Serializable;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.baomidou.mybatisplus.enums.IdType;

/**
 * 销售预测
 */
@TableName("sales_prediction")
public class SalesPredictionEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private java.sql.Date analysisDate;

    private String periodType;

    private Float predictedValue;

    private Float actualValue;

    private Float mape;

    private String modelParams;

    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public java.sql.Date getAnalysisDate() {
        return analysisDate;
    }

    public void setAnalysisDate(java.sql.Date analysisDate) {
        this.analysisDate = analysisDate;
    }

    public String getPeriodType() {
        return periodType;
    }

    public void setPeriodType(String periodType) {
        this.periodType = periodType;
    }

    public Float getPredictedValue() {
        return predictedValue;
    }

    public void setPredictedValue(Float predictedValue) {
        this.predictedValue = predictedValue;
    }

    public Float getActualValue() {
        return actualValue;
    }

    public void setActualValue(Float actualValue) {
        this.actualValue = actualValue;
    }

    public Float getMape() {
        return mape;
    }

    public void setMape(Float mape) {
        this.mape = mape;
    }

    public String getModelParams() {
        return modelParams;
    }

    public void setModelParams(String modelParams) {
        this.modelParams = modelParams;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
