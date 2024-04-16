package jp.co.mayekawa.labor.mapper.mykri;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;

/**
 * 総研向けバッチ結果明細Mapper。
 */
@Transactional(transactionManager = "txManager3")
@Mapper
public interface MykriBatchResultDetailMapper extends BatchResultDetailMapperImpl {
}
