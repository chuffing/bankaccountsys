package org.example.bank.service.impl;

import org.example.bank.dto.AmountRequest;
import org.example.bank.dto.CreateAccountRequest;
import org.example.bank.dto.TransferRequest;
import org.example.bank.entity.Account;
import org.example.bank.entity.TransactionRecord;
import org.example.bank.exception.BusinessException;
import org.example.bank.mapper.AccountMapper;
import org.example.bank.mapper.TransactionRecordMapper;
import org.example.bank.service.AccountService;
import org.example.bank.vo.AccountVO;
import org.example.bank.vo.TransactionRecordVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper;
    private final TransactionRecordMapper transactionRecordMapper;

    public AccountServiceImpl(AccountMapper accountMapper, TransactionRecordMapper transactionRecordMapper) {
        this.accountMapper = accountMapper;
        this.transactionRecordMapper = transactionRecordMapper;
    }

    @Override
    public AccountVO createAccount(CreateAccountRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }

        BigDecimal initialBalance = request.getInitialBalance();
        if (initialBalance == null) {
            initialBalance = BigDecimal.ZERO;
        }

        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("初始金额不能小于0");
        }

        Account account = new Account();
        account.setAccountNo(generateAccountNo());
        account.setUsername(request.getUsername());
        account.setBalance(initialBalance);
        account.setStatus(1);
        account.setCreatedTime(LocalDateTime.now());
        account.setUpdatedTime(LocalDateTime.now());

        accountMapper.insert(account);

        return toVO(account);
    }

    @Override
    public AccountVO getAccountByAccountNo(String accountNo) {
        Account account = accountMapper.selectByAccountNo(accountNo);

        if (account == null) {
            throw new BusinessException("账户不存在");
        }

        return toVO(account);
    }

    private String generateAccountNo() {
        return "AC" + System.currentTimeMillis();
    }

    private AccountVO toVO(Account account) {
        AccountVO vo = new AccountVO();
        vo.setAccountNo(account.getAccountNo());
        vo.setUsername(account.getUsername());
        vo.setBalance(account.getBalance());
        vo.setStatus(account.getStatus());
        return vo;
    }

    // 存款
    @Override
    public AccountVO deposit(String accountNo, AmountRequest request) {
        Account account = accountMapper.selectByAccountNo(accountNo);

        if (account == null) {
            throw new BusinessException("账户不存在");
        }

        if (!Integer.valueOf(1).equals(account.getStatus())) {
            throw new BusinessException("账户状态异常，不能存款");
        }

        BigDecimal amount = request.getAmount();

        if (amount == null) {
            throw new BusinessException("存款金额不能为空");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("存款金额必须大于0");
        }

        BigDecimal newBalance = account.getBalance().add(amount);

        account.setBalance(newBalance);
        account.setUpdatedTime(LocalDateTime.now());

        // 返回SQL语句执行完影响的行数
        int rows = accountMapper.updateBalanceByAccountNo(account);

        if (rows != 1) {
            throw new BusinessException("存款失败");
        }

        TransactionRecord record = buildTransactionRecord(
                account.getAccountNo(),
                null,
                "DEPOSIT",
                amount,
                newBalance,
                "存款"
        );

        transactionRecordMapper.insert(record);

        return toVO(account);
    }

    @Override
    public AccountVO withdraw(String accountNo, AmountRequest amountRequest) {
        Account account = accountMapper.selectByAccountNo(accountNo);

        if (account == null) {
            throw new BusinessException("账户不存在");
        }

        if (!Integer.valueOf(1).equals(account.getStatus())) {
            throw new BusinessException("账户状态异常，不能取款");
        }

        BigDecimal amount = amountRequest.getAmount();

        if (amount == null) {
            throw new BusinessException("取款金额不能为空");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("取款金额必须大于0");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);

        account.setBalance(newBalance);
        account.setUpdatedTime(LocalDateTime.now());

        int rows = accountMapper.updateBalanceByAccountNo(account);

        if (rows != 1) {
            throw new BusinessException("取款失败");
        }

        TransactionRecord record = buildTransactionRecord(
                account.getAccountNo(),
                null,
                "WITHDRAW",
                amount,
                newBalance,
                "取款"
        );

        transactionRecordMapper.insert(record);

        return toVO(account);
    }

    @Override
    public List<TransactionRecordVO> getTransactionRecords(String accountNo) {
        Account account = accountMapper.selectByAccountNo(accountNo);

        if (account == null) {
            throw new BusinessException("账户不存在");
        }

        List<TransactionRecord> records = transactionRecordMapper.selectByAccountNo(accountNo);

        List<TransactionRecordVO> voList = new ArrayList<>();

        for(TransactionRecord record : records) {
            voList.add(toTransactionRecordVO(record));
        }
        return voList;
    }

    @Override
    @Transactional
    public AccountVO transfer(TransferRequest request) {
        String fromAccountNo = request.getFromAccountNo();
        String toAccountNo = request.getToAccountNo();
        BigDecimal amount = request.getAmount();

        if (fromAccountNo == null || fromAccountNo.trim().isEmpty()) {
            throw new BusinessException("转出账号不能为空");
        }

        if (toAccountNo == null || toAccountNo.trim().isEmpty()) {
            throw new BusinessException("转入账号不能为空");
        }

        if (fromAccountNo.equals(toAccountNo)) {
            throw new BusinessException("转出账号和转入账号不能相同");
        }

        if (amount == null) {
            throw new BusinessException("转账金额不能为空");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("转账金额必须大于0");
        }

        Account fromAccount = accountMapper.selectByAccountNo(fromAccountNo);
        if (fromAccount == null) {
            throw new BusinessException("转出账户不存在");
        }

        Account toAccount = accountMapper.selectByAccountNo(toAccountNo);
        if (toAccount == null) {
            throw new BusinessException("转入账户不存在");
        }

        if(!Integer.valueOf(1).equals(fromAccount.getStatus())) {
            throw new BusinessException("转出账户状态异常，不能转账");
        }

        if(!Integer.valueOf(1).equals(toAccount.getStatus())) {
            throw new BusinessException("转入账户状态异常，不能转账");
        }

        if(fromAccount.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }

        BigDecimal fromNewBalance = fromAccount.getBalance().subtract(amount);
        BigDecimal toNewBalance = toAccount.getBalance().add(amount);

        fromAccount.setBalance(fromNewBalance);
        fromAccount.setUpdatedTime(LocalDateTime.now());

        toAccount.setBalance(toNewBalance);
        toAccount.setUpdatedTime(LocalDateTime.now());

        int fromRows = accountMapper.updateBalanceByAccountNo(fromAccount);
        int toRows = accountMapper.updateBalanceByAccountNo(toAccount);

        if(fromRows != 1 || toRows != 1) {
            throw new BusinessException("转账失败，账户余额更新异常");
        }  // 影响行数大于1

        TransactionRecord outRecord = buildTransactionRecord(
                fromAccount.getAccountNo(),
                toAccount.getAccountNo(),
                "TRANSFER_OUT",
                amount,
                fromNewBalance,
                "转账转出"
        );

        TransactionRecord inRecord = buildTransactionRecord(
                toAccount.getAccountNo(),
                fromAccount.getAccountNo(),
                "TRANSFER_IN",
                amount,
                toNewBalance,
                "转账转入"
        );

        int outRecordRows = transactionRecordMapper.insert(outRecord);
        int inRecordRows = transactionRecordMapper.insert(inRecord);

        if(outRecordRows != 1 || inRecordRows != 1) {
            throw new BusinessException("转账失败，交易流水生成异常");
        }

        return toVO(fromAccount);
    }

    @Override
    public AccountVO freezeAccount(String accountNo) {
        if(accountNo == null || accountNo.trim().isEmpty()) {
            throw new BusinessException("账号不能为空");
        }

        Account account = accountMapper.selectByAccountNo(accountNo);

        if(account == null) {
            throw new BusinessException("账户不存在");
        }

        if(Integer.valueOf(0).equals(account.getStatus())) {
            throw new BusinessException("账户已经被冻结");
        }

        account.setStatus(0);
        account.setUpdatedTime(LocalDateTime.now());

        int rows = accountMapper.updateStatusByAccountNo(account);

        if(rows != 1) {
            throw new BusinessException("冻结账户失败");
        }

        return toVO(account);
    }

    @Override
    public AccountVO unfreezeAccount(String accountNo) {
        if(accountNo == null || accountNo.trim().isEmpty()) {
            throw new BusinessException("账号不能为空");
        }

        Account account = accountMapper.selectByAccountNo(accountNo);

        if(account == null) {
            throw new BusinessException("账户不存在");
        }

        if(Integer.valueOf(1).equals(account.getStatus())) {
            throw new BusinessException("账户已经是正常状态");
        }

        account.setStatus(1);
        account.setUpdatedTime(LocalDateTime.now());

        int rows = accountMapper.updateStatusByAccountNo(account);

        if(rows != 1) {
            throw new BusinessException("冻结账户失败");
        }

        return toVO(account);
    }

    private String generateRecordNo() {
        return "TR" + System.currentTimeMillis()
                + UUID.randomUUID().toString().replace("-","").substring(0,8);
    }

    private TransactionRecord buildTransactionRecord(String accountNo,
                                                     String targetAccountNo,
                                                     String type,
                                                     BigDecimal amount,
                                                     BigDecimal balanceAfter,
                                                     String remark) {
        TransactionRecord record = new TransactionRecord();
        record.setRecordNo(generateRecordNo());
        record.setAccountNo(accountNo);
        record.setTargetAccountNo(targetAccountNo);
        record.setType(type);
        record.setAmount(amount);
        record.setBalanceAfter(balanceAfter);
        record.setRemark(remark);
        record.setCreatedTime(LocalDateTime.now());
        return record;
    }

    private TransactionRecordVO toTransactionRecordVO(TransactionRecord record) {
        TransactionRecordVO vo = new TransactionRecordVO();
        vo.setRecordNo(record.getRecordNo());
        vo.setAccountNo(record.getAccountNo());
        vo.setTargetAccountNo(record.getTargetAccountNo());
        vo.setType(record.getType());
        vo.setAmount(record.getAmount());
        vo.setBalanceAfter(record.getBalanceAfter());
        vo.setRemark(record.getRemark());
        vo.setCreatedTime(record.getCreatedTime());
        return vo;
    }
}