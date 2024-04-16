package jp.co.mayekawa.labor.mapper.mykri;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;

/**
 * 労務費集計表Mapper。
 */
@Transactional(transactionManager = "txManager3")
@Mapper
public interface MykriRumSyuMapper extends RumSyuMapperImpl {
}
