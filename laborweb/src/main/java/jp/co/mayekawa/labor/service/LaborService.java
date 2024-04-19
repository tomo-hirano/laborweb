package jp.co.mayekawa.labor.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jp.co.mayekawa.labor.base.BaseLaborService;
import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.ConfigMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;
import jp.co.mayekawa.labor.mapper.labor.MykBatchResultDetailMapper;
import jp.co.mayekawa.labor.mapper.labor.MykBatchResultMapper;
import jp.co.mayekawa.labor.mapper.labor.MykConfigMapper;
import jp.co.mayekawa.labor.mapper.labor.RumSyuMapper;

/**
 * 労務費集計表取込サービス。
 */
@Service
public class LaborService extends BaseLaborService {

	/**
	 * 設定Mapper
	 */
	@Autowired
	private MykConfigMapper configMapper;

	/**
	 * 労務費集計表Mapper
	 */
	@Autowired
	private RumSyuMapper rumSyuMapper;

	/**
	 * バッチ結果Mapper
	 */
	@Autowired
	private MykBatchResultMapper batchResultMapper;

	/**
	 * バッチ結果明細Mapper
	 */
	@Autowired
	private MykBatchResultDetailMapper batchResultDetailMapper;

	@Override
	protected ConfigMapperImpl getConfigMapper() {
		return this.configMapper;
	}

	@Override
	protected BatchResultMapperImpl getBatchResultMapper() {
		return this.batchResultMapper;
	}

	@Override
	protected BatchResultDetailMapperImpl getBatchResultDetailMapper() {
		return this.batchResultDetailMapper;
	}

	@Override
	protected RumSyuMapperImpl getRumSyuMapper() {
		return this.rumSyuMapper;
	}

	@Override
	protected String getMessageToPath() {
		return "選択しない場合は、すべての事業所の労務費集計表を取り込みます。<br/><span class=\"text-danger\">労務費集計表を取り込む事業所を限定したい場合のみ</span>対象ディレクトリを選択してください。";
	}
}
