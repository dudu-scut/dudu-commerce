package com.service.impl;

import com.dao.SalesPredictionDao;
import com.entity.SalesPredictionEntity;
import com.service.SalesPredictionService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;

@Service("salesPredictionService")
public class SalesPredictionServiceImpl extends ServiceImpl<SalesPredictionDao, SalesPredictionEntity> implements SalesPredictionService {
}
