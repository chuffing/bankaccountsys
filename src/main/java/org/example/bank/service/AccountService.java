package org.example.bank.service;

import org.example.bank.dto.AmountRequest;
import org.example.bank.dto.CreateAccountRequest;
import org.example.bank.dto.TransferRequest;
import org.example.bank.vo.AccountVO;
import org.example.bank.vo.TransactionRecordVO;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountVO createAccount(CreateAccountRequest request);

    AccountVO getAccountByAccountNo(String accountNo);

    AccountVO deposit(String accountNo, AmountRequest amountRequest);

    AccountVO withdraw(String accountNo, AmountRequest amountRequest);

    List<TransactionRecordVO> getTransactionRecords(String accountNo);

    AccountVO transfer(TransferRequest request);

    AccountVO freezeAccount(String accountNo);

    AccountVO unfreezeAccount(String accountNo);
}