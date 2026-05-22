package com.wu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.Accounts;
import com.wu.mapper.AccountsMapper;
import com.wu.service.AccountsService;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【accounts(账户表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class AccountsServiceImpl extends ServiceImpl<AccountsMapper, Accounts>
    implements AccountsService {

}




