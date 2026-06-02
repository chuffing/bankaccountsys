package org.example.bank.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.bank.entity.TransactionRecord;

import java.util.List;

@Mapper
public interface TransactionRecordMapper {

    // 不用自己写 TransactionRecordMapperImpl，因为 MyBatis 会根据注解里的 SQL 帮你完成真正的数据库操作。

    @Insert("INSERT INTO transaction_record(record_no, account_no, target_account_no, type, amount, balance_after, remark, created_time) " +
            "VALUES(#{recordNo}, #{accountNo}, #{targetAccountNo}, #{type}, #{amount}, #{balanceAfter}, #{remark}, #{createdTime})")
    int insert(TransactionRecord record);

    @Select("SELECT id, record_no AS recordNo, account_no AS accountNo, target_account_no AS targetAccountNo, " +
            "type, amount, balance_after AS balanceAfter, remark, created_time AS createdTime " +
            "FROM transaction_record WHERE account_no = #{accountNo} ORDER BY created_time DESC")
    List<TransactionRecord> selectByAccountNo(String accountNo);
}
