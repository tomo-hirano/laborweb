package jp.co.mayekawa.labor.mapper.labor;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.ConfigMapperImpl;

/**
 * 設定Mapper。
 */
@Transactional(transactionManager = "txManager1")
@Mapper
public interface MykConfigMapper extends ConfigMapperImpl {
}
