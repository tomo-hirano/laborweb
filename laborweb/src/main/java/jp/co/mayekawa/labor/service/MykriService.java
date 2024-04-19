package jp.co.mayekawa.labor.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jp.co.mayekawa.labor.base.BaseLaborService;
import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.BatchResultMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.ConfigMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;
import jp.co.mayekawa.labor.mapper.mykri.MykriBatchResultDetailMapper;
import jp.co.mayekawa.labor.mapper.mykri.MykriBatchResultMapper;
import jp.co.mayekawa.labor.mapper.mykri.MykriConfigMapper;
import jp.co.mayekawa.labor.mapper.mykri.MykriRumSyuMapper;

/**
 * 総研向け労務費集計表取込サービス。
 */
@Service
public class MykriService extends BaseLaborService {

	/**
	 * 設定Mapper
	 */
	@Autowired
	private MykriConfigMapper configMapper;

	/**
	 * 労務費集計表Mapper
	 */
	@Autowired
	private MykriRumSyuMapper rumSyuMapper;

	/**
	 * バッチ結果Mapper
	 */
	@Autowired
	private MykriBatchResultMapper batchResultMapper;

	/**
	 * バッチ結果明細Mapper
	 */
	@Autowired
	private MykriBatchResultDetailMapper batchResultDetailMapper;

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
		return "総研は年月毎にディレクトリを作成しています。<br/><span class=\"text-danger\">労務費集計表を取り込むディレクトリを選択</span>してください。";
	}
}
