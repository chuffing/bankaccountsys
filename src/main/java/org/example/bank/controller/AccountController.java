package org.example.bank.controller;

import lombok.RequiredArgsConstructor;
import org.example.bank.annotation.RequireRole;
import org.example.bank.common.Result;
import org.example.bank.dto.AmountRequest;
import org.example.bank.dto.CreateAccountRequest;
import org.example.bank.dto.TransferRequest;
import org.example.bank.service.AccountService;
import org.example.bank.vo.AccountVO;
import org.example.bank.vo.TransactionRecordVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @RequireRole({"ADMIN", "TELLER"})
    @PostMapping
    public Result<AccountVO> createAccount(@RequestBody CreateAccountRequest request) {
        AccountVO accountVO = accountService.createAccount(request);
        return Result.success(accountVO);
    }

    @RequireRole({"ADMIN", "TELLER", "USER"})
    @GetMapping("/{accountNo}")
    public Result<AccountVO> getAccount(@PathVariable String accountNo) {
        AccountVO accountVO = accountService.getAccountByAccountNo(accountNo);
        return Result.success(accountVO);
    }

    @RequireRole({"ADMIN", "TELLER"})
    @PostMapping("/{accountNo}/deposit")
    public Result<AccountVO> deposit(@PathVariable String accountNo,
                                     @RequestBody AmountRequest request) {
        AccountVO accountVO = accountService.deposit(accountNo, request);
        return Result.success(accountVO);
    }

    @RequireRole({"ADMIN", "TELLER"})
    @PostMapping("/{accountNo}/withdraw")
    public Result<AccountVO> withdraw(@PathVariable String accountNo,
                                      @RequestBody AmountRequest request) {
        AccountVO accountVO = accountService.withdraw(accountNo, request);
        return Result.success(accountVO);
    }

    @RequireRole({"ADMIN", "TELLER", "USER"})
    @GetMapping("/{accountNo}/records")
    public Result<List<TransactionRecordVO>> getTransactionRecords(@PathVariable String accountNo) {
        List<TransactionRecordVO> records = accountService.getTransactionRecords(accountNo);
        return Result.success(records);
    }

    @RequireRole({"ADMIN", "TELLER"})
    @PostMapping("/transfer")
    public Result<AccountVO> transfer(@RequestBody TransferRequest request) {
        AccountVO accountVO = accountService.transfer(request);
        return Result.success(accountVO);
    }

    @RequireRole("ADMIN")
    @PostMapping("/{accountNo}/freeze")
    public Result<AccountVO> freeze(@PathVariable String accountNo) {
        AccountVO accountVO = accountService.freezeAccount(accountNo);
        return Result.success(accountVO);
    }

    @RequireRole("ADMIN")
    @PostMapping("/{accountNo}/unfreeze")
    public Result<AccountVO> unfreeze(@PathVariable String accountNo) {
        AccountVO accountVO = accountService.unfreezeAccount(accountNo);
        return Result.success(accountVO);
    }
}