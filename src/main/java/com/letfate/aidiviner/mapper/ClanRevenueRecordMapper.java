package com.letfate.aidiviner.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.letfate.aidiviner.entity.database.ClanRevenueRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ClanRevenueRecordMapper extends BaseMapper<ClanRevenueRecord> {
    
    /**
     * 根据族长ID分页查询收入记录
     */
    Page<ClanRevenueRecord> selectRevenueRecordsByLeaderId(
            Page<ClanRevenueRecord> page, 
            @Param("clanLeaderId") Integer clanLeaderId
    );
    
    /**
     * 计算族长的总收入
     */
    Double calculateTotalRevenueByLeaderId(@Param("clanLeaderId") Integer clanLeaderId);
}
