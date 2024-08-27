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
import jp.co.mayekawa.labor.mapper.labor.MykBatchResultDetailMapper;
import jp.co.mayekawa.labor.mapper.labor.RumSyuMapper;
import jp.co.mayekawa.labor.model.labor.RumSyu;
import jp.co.mayekawa.labor.model.master.TConstOrd;
import jp.co.mayekawa.labor.service.LaborService;

@Component
@StepScope
public class LaborTasklet extends BaseLaborTasklet {

	/**
	 * ロガー
	 */
	private final Logger logger = LoggerFactory.getLogger(this.getClass().getName());

	/**
	 * 労務費集計表取込サービス
	 */
	@Autowired
	private LaborService laborService;

	/**
	 * 労務費集計表Mapper
	 */
	@Autowired
	private RumSyuMapper rumSyuMapper;

	/**
	 * バッチ結果明細Mapper
	 */
	@Autowired
	private MykBatchResultDetailMapper batchResultDetailMapper;

	@Override
	protected BatchResultDetailMapperImpl getBatchResultDetailMapper() {
		return this.batchResultDetailMapper;
	}

	@Override
	protected String getConfigValue(String key) {
		return laborService.getConfigValue(key);
	}

	@Override
	protected RumSyuMapperImpl getRumSyuMapper() {
		return this.rumSyuMapper;
	}

	@Override
	protected RumSyu setRumSyuPrjInfo(RumSyu rumSyu, Map<String, TConstOrd> kojJcuDataViewMap) throws IncorrProjectException {

		if (!kojJcuDataViewMap.containsKey(rumSyu.getKojJcuDataKey())) {
			// プロジェクトがみつからなかった場合は、ファイルの読込を中止する
			throw new IncorrProjectException(String.format("プロジェクトに関する情報が取得できないので、読込を中止しました。　PJ番号：%s, 受注番号：%s, 受注行番号：%s",
					rumSyu.getPrjctno(), rumSyu.getJcuno(), rumSyu.getJcugyono()), super.getFile());
		}

		TConstOrd kojJcuDataView = kojJcuDataViewMap.get(rumSyu.getKojJcuDataKey());
		if (StringUtils.isEmpty(rumSyu.getJcuno()) && StringUtils.isEmpty(rumSyu.getJcugyono())) {
			// 受注番号と行番号両方空だった場合
			if (StringUtils.equals("0", kojJcuDataView.getPrjcttyp())) {
				throw new IncorrProjectException(
						String.format("間接PJですが、プロジェクト情報が直接になっているので、読込を中止しました。　PJ番号：%s, 受注番号：%s, 受注行番号：%s",
								rumSyu.getPrjctno(), rumSyu.getJcuno(), rumSyu.getJcugyono()),
						super.getFile());
			}
		}

		rumSyu.setPrjcttyp(kojJcuDataView.getPrjcttyp()); // プロジェクト区分
		rumSyu.setHiyoftnbmncd(kojJcuDataView.getO7ConstordUrgbmncd()); // 費用負担部門コード

		return rumSyu;
	}

	@Override
	protected Logger getLogger() {
		return this.logger;
	}

	@Override
	protected void checkInputCorrelation(RumSyu rumSyu) throws IncorrProjectException {
		// プロジェクト区分と、作業区分の組み合わせをチェックする
		if (StringUtils.equals("0", rumSyu.getPrjcttyp()) && StringUtils.equals("SG000", rumSyu.getSgyotyp2())) {
			// プロジェクト区分 = "0"(直接PJ)、かつ、作業区分2 = "SG000"の場合
			throw new IncorrProjectException(String.format("直接JPの場合、実行予算コード:SG000 は指定できません。　PJ番号：%s, 受注番号：%s, 受注行番号：%s",
					rumSyu.getPrjctno(), rumSyu.getJcuno(), rumSyu.getJcugyono()), super.getFile());
		}
	}
}
