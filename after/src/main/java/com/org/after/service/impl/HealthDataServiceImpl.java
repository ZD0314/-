package com.org.after.service.impl;

import com.org.after.entity.HealthData;
import com.org.after.mapper.HealthDataMapper;
import com.org.after.service.IHealthDataService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 健康体征数据表 服务实现类
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Service
public class HealthDataServiceImpl extends ServiceImpl<HealthDataMapper, HealthData> implements IHealthDataService {

}
