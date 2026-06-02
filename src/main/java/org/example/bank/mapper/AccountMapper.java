package org.example.bank.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.bank.entity.Account;

@Mapper
public interface AccountMapper {

    @Insert("INSERT INTO account(account_no, username, balance, status, created_time, updated_time) " +
            "VALUES(#{accountNo}, #{username}, #{balance}, #{status}, #{createdTime}, #{updatedTime})")
    int insert(Account account);

    @Select("SELECT id, account_no AS accountNo, username, balance, status, " +
            "created_time AS createdTime, updated_time AS updatedTime " +
            "FROM account WHERE account_no = #{accountNo}")
    Account selectByAccountNo(String accountNo);

    // 它的意思是：传进来一个 Account 对象，MyBatis 从这个对象里取出 balance、updatedTime、accountNo 这几个属性，然后执行更新语句。
    @Update("UPDATE account " +
            "SET balance = #{balance}, updated_time = #{updatedTime} " +
            "WHERE account_no = #{accountNo}")
    int updateBalanceByAccountNo(Account account);

    @Update("UPDATE account " +
            "SET status = #{status}, updated_time = #{updatedTime} " +
            "WHERE account_no = #{accountNo}")
    int updateStatusByAccountNo(Account account);
    // #{}是MyBatis的参数占位符，MyBatis会从我们传进去的account对象里取出对应属性值，然后填到SQL里
}