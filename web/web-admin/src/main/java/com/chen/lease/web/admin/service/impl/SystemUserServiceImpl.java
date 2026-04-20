package com.chen.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.lease.model.entity.SystemPost;
import com.chen.lease.model.entity.SystemUser;
import com.chen.lease.web.admin.mapper.SystemPostMapper;
import com.chen.lease.web.admin.mapper.SystemUserMapper;
import com.chen.lease.web.admin.service.SystemUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chen.lease.web.admin.vo.system.user.SystemUserItemVo;
import com.chen.lease.web.admin.vo.system.user.SystemUserQueryVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liubo
 * @description 针对表【system_user(员工信息表)】的数据库操作Service实现
 * @createDate 2023-07-24 15:48:00
 */
@Service
public class SystemUserServiceImpl extends ServiceImpl<SystemUserMapper, SystemUser>
        implements SystemUserService {

    @Autowired
    private SystemUserMapper mapper;

    @Autowired
    private SystemPostMapper postMapper;

    /**
     * 根据条件分页查询后台用户列表
     * @param page
     * @param queryVo
     * @return
     */
    @Override
    public IPage<SystemUserItemVo> pageSystemUser(Page<SystemUserItemVo> page, SystemUserQueryVo queryVo) {
        return mapper.pageSystemUser(page,queryVo);
    }

    /**
     * 根据ID查询后台用户信息
     * @param id
     * @return
     */
    @Override
    public SystemUserItemVo getSystemUserById(Long id) {

        SystemUser systemUser = mapper.selectById(id);

        SystemPost systemPost = postMapper.selectById(systemUser.getPostId());

        SystemUserItemVo systemUserItemVo = new SystemUserItemVo();

        systemUserItemVo.setPostName(systemPost.getName());
        BeanUtils.copyProperties(systemUser,systemUserItemVo);

        return systemUserItemVo;
    }
}




