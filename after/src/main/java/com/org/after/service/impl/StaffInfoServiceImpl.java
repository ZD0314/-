package com.org.after.service.impl;

import com.org.after.entity.StaffInfo;
import com.org.after.mapper.StaffInfoMapper;
import com.org.after.service.IStaffInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 员工详细信息表 服务实现类
 * </p>
 *
 * @author zwj
 * @since 2025-12-04
 */
@Service
public class StaffInfoServiceImpl extends ServiceImpl<StaffInfoMapper, StaffInfo> implements IStaffInfoService {

}
