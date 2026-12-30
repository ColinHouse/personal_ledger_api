package com.wu.service;

import com.wu.domain.LedgerTransactions;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wu.dto.transactions.LedgerTransactionsCreateRequestDto;
import com.wu.dto.transactions.LedgerTransactionsQueryRequestDto;
import com.wu.dto.transactions.LedgerTransactionsUpdateRequestDto;
import com.wu.util.PageResult;
import com.wu.vo.LedgerTransactionsVo;

/**
* @author wu
* @description 针对表【ledger_transactions(收支流水表)】的数据库操作Service
* @createDate 2026-05-22 23:46:46
*/
public interface LedgerTransactionsService extends IService<LedgerTransactions> {

    PageResult<LedgerTransactionsVo> pageTransactions(Long userId, LedgerTransactionsQueryRequestDto request);

    LedgerTransactionsVo getTransaction(Long id, Long userId);

    Long createTransaction(Long userId, LedgerTransactionsCreateRequestDto request);

    void updateTransaction(Long id, Long userId, LedgerTransactionsUpdateRequestDto request);

    void deleteTransaction(Long id, Long userId);
}
