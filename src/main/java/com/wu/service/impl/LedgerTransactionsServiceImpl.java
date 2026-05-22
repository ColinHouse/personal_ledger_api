package com.wu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wu.domain.LedgerTransactions;
import com.wu.mapper.LedgerTransactionsMapper;
import com.wu.service.LedgerTransactionsService;
import org.springframework.stereotype.Service;

/**
* @author wu
* @description 针对表【ledger_transactions(收支流水表)】的数据库操作Service实现
* @createDate 2026-05-22 23:46:46
*/
@Service
public class LedgerTransactionsServiceImpl extends ServiceImpl<LedgerTransactionsMapper, LedgerTransactions>
    implements LedgerTransactionsService {

}




