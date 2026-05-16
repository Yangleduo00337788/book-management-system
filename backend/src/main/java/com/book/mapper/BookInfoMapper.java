package com.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.entity.BookInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BookInfoMapper extends BaseMapper<BookInfo> {

    @Select("SELECT c.category_name as categoryName, COUNT(*) as count " +
            "FROM book_info b " +
            "LEFT JOIN book_category c ON b.category_id = c.id " +
            "WHERE b.deleted = 0 " +
            "GROUP BY b.category_id, c.category_name")
    List<Map<String, Object>> selectCategoryStats();

    @Select("SELECT b.title, b.author, b.borrowed_count as borrowedCount, b.rating " +
            "FROM book_info b " +
            "WHERE b.deleted = 0 " +
            "ORDER BY b.borrowed_count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectHotBooks(@Param("limit") Integer limit);
}
