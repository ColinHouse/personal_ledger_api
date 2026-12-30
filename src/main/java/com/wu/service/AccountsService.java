package com.wu.service;

import com.wu.domain.Accounts;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wu.dto.accounts.AccountsCreateRequestDto;
import com.wu.dto.accounts.AccountsUpdateRequestDto;
import com.wu.vo.AccountsVo;
import java.util.List;

/**
* @author wu
* @description 针对表【accounts(账户表)】的数据库操作Service
* @createDate 2026-05-22 23:46:46
*/
public interface AccountsService extends IService<Accounts> {

    List<AccountsVo> listAccounts(Long userId);

    AccountsVo getAccount(Long id, Long userId);

    AccountsVo createAccount(Long userId, AccountsCreateRequestDto request);

    AccountsVo updateAccount(Long id, Long userId, AccountsUpdateRequestDto request);

    void deleteAccount(Long id, Long userId);
}
