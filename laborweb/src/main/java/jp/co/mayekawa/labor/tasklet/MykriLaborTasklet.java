package jp.co.mayekawa.labor.tasklet;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jp.co.mayekawa.labor.base.BaseLaborTasklet;
import jp.co.mayekawa.labor.exception.IncorrProjectException;
import jp.co.mayekawa.labor.mapper.impl.BatchResultDetailMapperImpl;
import jp.co.mayekawa.labor.mapper.impl.RumSyuMapperImpl;
import jp.co.mayekawa.labor.mapper.mykri.MykriBatchResultDetailMapper;
import jp.co.mayekawa.labor.mapper.mykri.MykriRumSyuMapper;
import jp.co.mayekawa.labor.model.labor.RumSyu;
import jp.co.mayekawa.labor.model.master.TConstOrd;
import jp.co.mayekawa.labor.service.MykriService;

@Component
@StepScope
public class MykriLaborTasklet extends BaseLaborTasklet {

	/**
	 * ロガー
	 */
	private final Logger logger = LoggerFactory.getLogger(this.getClass().getName());

	/**
	 * 労務費集計表取込サービス
	 */
	@Autowired
	private MykriService mykriService;

	/**
	 * 労務費集計表Mapper
	 */
	@Autowired
	private MykriRumSyuMapper rumSyuMapper;

	/**
	 * バッチ結果明細Mapper
	 */
	@Autowired
	private MykriBatchResultDetailMapper batchResultDetailMapper;

	@Override
	protected BatchResultDetailMapperImpl getBatchResultDetailMapper() {
		return this.batchResultDetailMapper;
	}

	@Override
	protected String getConfigValue(String key) {
		return this.mykriService.getConfigValue(key);
	}

	@Override
	protected RumSyuMapperImpl getRumSyuMapper() {
		return this.rumSyuMapper;
	}

	@Override
	protected RumSyu setRumSyuPrjInfo(RumSyu rumSyu, Map<String, TConstOrd> kojJcuDataViewMap) throws IncorrProjectException {
		rumSyu.setPrjcttyp(StringUtils.isEmpty(rumSyu.getJcuno()) && StringUtils.isEmpty(rumSyu.getJcugyono()) ? "1" : "0");	// プロジェクト区分
		return rumSyu;
	}

	@Override
	protected Logger getLogger() {
		return this.logger;
	}

	@Override
	protected void checkInputCorrelation(RumSyu rumSyu) throws IncorrProjectException {
		// 何もしない
	}
}
