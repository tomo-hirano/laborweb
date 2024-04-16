package jp.co.mayekawa.labor.mapper.labor;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;

/**
 * バッチ結果明細Mapper。
 */
@Transactional(transactionManager = "txManager1")
@Mapper
public interface MykBatchResultDetailMapper extends BatchResultDetailMapperImpl {
}
