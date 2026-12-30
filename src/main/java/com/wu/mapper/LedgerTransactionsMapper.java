package com.wu.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wu.domain.LedgerTransactions;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wu.dto.transactions.LedgerTransactionsQueryRequestDto;
import com.wu.vo.LedgerTransactionsVo;
import org.apache.ibatis.annotations.Param;

/**
* @author wu
* @description 针对表【ledger_transactions(收支流水表)】的数据库操作Mapper
* @createDate 2026-05-22 23:46:46
* @Entity com.wu.domain.LedgerTransactions
*/
public interface LedgerTransactionsMapper extends BaseMapper<LedgerTransactions> {

    IPage<LedgerTransactionsVo> selectTransactionPage(
            Page<LedgerTransactionsVo> page,
            @Param("userId") Long userId,
            @Param("query") LedgerTransactionsQueryRequestDto query);

    LedgerTransactionsVo selectTransactionDetail(
            @Param("id") Long id,
            @Param("userId") Long userId);

    Long countActiveByUserIdAndAccountId(
            @Param("userId") Long userId,
            @Param("accountId") Long accountId);

    Long countActiveByUserIdAndCategoryId(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId);
}




