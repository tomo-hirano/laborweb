package jp.co.mayekawa.labor.mapper.mykri;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;

/**
 * 総研向けバッチ結果Mapper。
 */
@Transactional(transactionManager = "txManager3")
@Mapper
public interface MykriBatchResultMapper extends BatchResultMapperImpl {
}
