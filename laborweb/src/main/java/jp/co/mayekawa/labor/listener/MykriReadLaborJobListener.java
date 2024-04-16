package jp.co.mayekawa.labor.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jp.co.mayekawa.labor.base.BaseReadLaborJobListener;
import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;
import jp.co.mayekawa.labor.mapper.mykri.MykriBatchResultMapper;

/**
 * 労務費集計表取込JobListener。
 */
@Component
public class MykriReadLaborJobListener extends BaseReadLaborJobListener {

	/**
	 * バッチ結果Mapper
	 */
	@Autowired
	MykriBatchResultMapper mykriBatchResultMapper;

	@Override
	protected BatchResultMapperImpl getBatchResultMapper() {
		return this.mykriBatchResultMapper;
	}
}
