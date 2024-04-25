package jp.co.mayekawa.labor.mapper.impl;

import java.util.List;

import org.apache.ibatis.session.RowBounds;

import jp.co.mayekawa.labor.model.labor.MykBatchResultDetail;

/**
 * バッチ結果明細Mapperインターフェース。
 */
public interface BatchResultDetailMapperImpl {

	/**
	 * 検索処理。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @return 検索結果
	 */
	List<MykBatchResultDetail> select(long jobExecutionId);

	/**
	 * 検索処理。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @return 検索結果
	 */
	List<MykBatchResultDetail> select(long jobExecutionId, RowBounds rowBounds);

	/**
	 * 件数取得処理。
	 * 
	 * @param jobExecutionId Job実行ID
	 * @return 件数
	 */
	long count(long jobExecutionId);

	/**
	 * エラーメッセージ件数取得処理。
	 * 
	 * @param mykBatchResultDetail バッチ結果明細
	 * @return エラーメッセージ件数
	 */
	int countErrorMessage(MykBatchResultDetail mykBatchResultDetail);

	/**
	 * 登録処理。
	 * 
	 * @param mykBatchResultDetail バッチ結果明細
	 * @return 登録件数
	 */
	int insert(MykBatchResultDetail mykBatchResultDetail);
}
