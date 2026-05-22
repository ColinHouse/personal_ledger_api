package com.wu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.Users;
import com.wu.mapper.UsersMapper;
import com.wu.service.UsersService;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【users(用户表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users>
    implements UsersService {

}




