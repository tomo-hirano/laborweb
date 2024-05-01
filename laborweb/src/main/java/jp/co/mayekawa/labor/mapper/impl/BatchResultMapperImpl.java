package jp.co.mayekawa.labor.mapper.impl;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.RowBounds;

import jp.co.mayekawa.labor.model.labor.MykBatchResult;

/**
 * バッチ結果Mapperインターフェース。
 */
public interface BatchResultMapperImpl {

	/**
	 * 登録処理。
	 * 
	 * @param mykBatchResult バッチ結果
	 * @return 登録件数
	 */
	int insert(MykBatchResult mykBatchResult);

	/**
	 * Job実行後更新処理。
	 * 
	 * @param mykBatchResult バッチ結果
	 * @return 更新件数
	 */
	int updateAfterJob(MykBatchResult mykBatchResult);

	/**
	 * 検索処理。
	 * 
	 * @param map 検索条件
	 * @return 検索結果
	 */
	List<MykBatchResult> select(Map<String, ?> map, RowBounds rowBounds);

	/**
	 * CSV DL判定件数取得処理。
	 * 
	 * @param map 検索条件
	 * @return 件数取得
	 */
	long countDownloadableResult(String kkiym);

	/**
	 * 件数取得処理。
	 * 
	 * @param map 検索条件
	 * @return 件数取得
	 */
	long count(Map<String, ?> map);

	/**
	 * 検索処理。
	 * 
	 * @param map 検索条件
	 * @return 検索結果
	 */
	MykBatchResult selectOne(Long jobExecutionId);
}
