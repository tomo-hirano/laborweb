package jp.co.mayekawa.labor.mapper.labor;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;

/**
 * バッチ結果Mapper。
 */
@Transactional(transactionManager = "txManager1")
@Mapper
public interface MykBatchResultMapper extends BatchResultMapperImpl {
}
