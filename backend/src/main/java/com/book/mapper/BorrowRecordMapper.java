package com.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    @Select("SELECT DATE_FORMAT(borrow_time, '%Y-%m') as month, COUNT(*) as count " +
            "FROM borrow_record " +
            "WHERE borrow_time >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY DATE_FORMAT(borrow_time, '%Y-%m') " +
            "ORDER BY month")
    List<Map<String, Object>> selectMonthlyBorrows();

    @Select("SELECT u.username, u.real_name as realName, COUNT(*) as borrowCount " +
            "FROM borrow_record br " +
            "INNER JOIN sys_user u ON br.user_id = u.id " +
            "GROUP BY br.user_id, u.username, u.real_name " +
            "ORDER BY borrowCount DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectActiveUsers(@Param("limit") Integer limit);
}
