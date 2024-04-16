package jp.co.mayekawa.labor.mapper.mykri;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.transaction.annotation.Transactional;

import jp.co.mayekawa.labor.mapper.impl.ConfigMapperImpl;

/**
 * 設定Mapper。
 */
@Transactional(transactionManager = "txManager3")
@Mapper
public interface MykriConfigMapper extends ConfigMapperImpl {
}
