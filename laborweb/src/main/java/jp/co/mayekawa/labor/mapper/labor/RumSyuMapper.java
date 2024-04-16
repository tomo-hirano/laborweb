package jp.co.mayekawa.labor.mapper.labor;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;

/**
 * 労務費集計表Mapper。
 */
@Transactional(transactionManager = "txManager1")
@Mapper
public interface RumSyuMapper extends RumSyuMapperImpl {
}
