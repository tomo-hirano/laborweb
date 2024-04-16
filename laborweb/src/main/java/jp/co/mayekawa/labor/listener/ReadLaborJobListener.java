package jp.co.mayekawa.labor.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jp.co.mayekawa.labor.base.BaseReadLaborJobListener;
import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;
import jp.co.mayekawa.labor.mapper.labor.MykBatchResultMapper;

/**
 * 総研向け労務費集計表取込JobListener。
 */
@Component
public class ReadLaborJobListener extends BaseReadLaborJobListener {

	/**
	 * バッチ結果Mapper
	 */
	@Autowired
	MykBatchResultMapper mykBatchResultMapper;

	@Override
	protected BatchResultMapperImpl getBatchResultMapper() {
		return this.mykBatchResultMapper;
	}
}
